package adris.altoclef.multiversion.serverdata;

import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;
import adris.altoclef.universal.facade.ServerDataListenerApi.DataHealth;
import adris.altoclef.universal.facade.ServerModProbeApi.ProbeResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/*
 * 分片侧：唯一持有「最新 ServerDataSnapshot」的容器，并提供订阅/退订与健康态。
 *
 * 与门面的映射（本类不 implements 门面接口，Adapter 由其他路补）：
 *  ServerDataListenerApi.latest()            -> latest()
 *  ServerDataListenerApi.onRecipesUpdated()  -> subscribeRecipes(Consumer<ServerDataSnapshot>)
 *  ServerDataListenerApi.onTagsUpdated()     -> subscribeTags(Consumer<ServerDataSnapshot>)
 *  ServerDataListenerApi.onRegistryReady()   -> subscribeRegistry(Consumer<RegistrySnapshot>)
 *  ServerDataListenerApi.onServerModDetected()-> subscribeProbe(Consumer<ProbeResult>)
 *  ServerDataListenerApi.onReady()/onDisconnect() -> subscribeReady(Runnable)/subscribeDisconnect(Runnable)
 *  ServerDataListenerApi.unsubscribe(handle) -> unsubscribe(handle)
 *  ServerDataListenerApi.health()            -> health()
 *  RecipeSnapshotApi.snapshot()/revision()/source()/byOutput()/byId()
 *                                           -> latest()/generation()/source()/byOutput()/byId()
 *  RegistrySnapshotApi.snapshot()            -> registrySnapshot()
 *
 * 失败语义（硬约束）：构建/解码/发布任一步失败都保留上一代快照，generation 不变，健康态转
 * DEGRADED；绝不把快照清空成 generation=0（只有显式 disconnect() 才清空，且 generation 保持）。
 * 订阅回调在客户端 tick 线程同步派发，单个回调抛异常被吞掉并记日志，绝不影响后续订阅者与 mixin。
 * 线程：latest()/health() 任意线程可读（volatile 发布不可变 DTO）；publish* 必须在客户端 tick 线程。
 */
public final class ServerDataSnapshotStore {

    private volatile ServerDataSnapshot latest = ServerDataSnapshot.empty();
    private volatile RegistrySnapshot registry = RegistrySnapshot.empty();
    private volatile ProbeResult probe = ProbeResult.unknown("尚未探测");
    private volatile DataHealth health = DataHealth.NOT_CONNECTED;
    private volatile boolean connected;
    private volatile boolean everReady;
    private volatile long lastSuccessTick = -1L;
    private volatile String lastDegradeReason = "";

    private final CopyOnWriteArrayList<Subscription> subscriptions = new CopyOnWriteArrayList<>();
    private long nextSubscriptionId = 1L;
    private long droppedCallbacks;

    /** 订阅通道，与 EventApi.Events 字符串一一对应。 */
    public enum Channel {
        RECIPES_UPDATED("recipes_updated"),
        TAGS_UPDATED("tags_updated"),
        REGISTRY_SNAPSHOT_READY("registry_snapshot_ready"),
        SERVER_MOD_DETECTED("server_mod_detected"),
        SERVER_ITEMS_UPDATED("server_items_updated"),
        READY("ready"),
        DISCONNECT("game_disconnect");

        private final String eventName;

        Channel(String eventName) {
            this.eventName = eventName;
        }

        public String eventName() {
            return eventName;
        }
    }

    /** 退订句柄：与 EventApi.EventHandle(long id, String eventType) 同形，Adapter 直接转换。 */
    public record Handle(long id, String eventType) {
    }

    private static final class Subscription {
        final Handle handle;
        final Channel channel;
        final Consumer<Object> callback;
        volatile boolean active = true;

        Subscription(Handle handle, Channel channel, Consumer<Object> callback) {
            this.handle = handle;
            this.channel = channel;
            this.callback = callback;
        }
    }

    public ServerDataSnapshotStore() {
    }

    // ------------------------------------------------------------------
    // 读
    // ------------------------------------------------------------------

    public ServerDataSnapshot latest() {
        return latest;
    }

    public long generation() {
        return latest.generation();
    }

    public RecipeSource source() {
        return latest.source();
    }

    public RegistrySnapshot registrySnapshot() {
        return registry;
    }

    public ProbeResult probeResult() {
        return probe;
    }

    public boolean isConnected() {
        return connected;
    }

    public boolean isEverReady() {
        return everReady;
    }

    public String lastDegradeReason() {
        return lastDegradeReason;
    }

    public long droppedCallbacks() {
        return droppedCallbacks;
    }

    public List<adris.altoclef.universal.facade.FacadeTypes.RecipeEntry> byOutput(String outputItemId) {
        return latest.recipesFor(outputItemId);
    }

    public adris.altoclef.universal.facade.FacadeTypes.RecipeEntry byId(String recipeId) {
        if (recipeId == null) {
            return null;
        }
        for (adris.altoclef.universal.facade.FacadeTypes.RecipeEntry r : latest.recipes()) {
            if (recipeId.equals(r.id())) {
                return r;
            }
        }
        return null;
    }

    /**
     * 健康态推导（不抛异常）：
     *  NOT_CONNECTED 未连接；PENDING 已连接但首版快照未到；FRESH 本 100 tick 内有成功更新；
     *  STALE 已断线或快照失效（核心应暂停依赖服务器数据的任务）；
     *  DEGRADED 连着但只拿到低可信来源（VANILLA_BOOK 展示数据 / FALLBACK_JSON），或最近一次更新失败
     *  已保留旧快照。FABRIC_SYNC 且有近期成功 -> FRESH。
     */
    public DataHealth health() {
        if (!connected) {
            return everReady ? DataHealth.STALE : DataHealth.NOT_CONNECTED;
        }
        if (latest.generation() <= 0L) {
            return DataHealth.PENDING;
        }
        if (!lastDegradeReason.isEmpty()) {
            return DataHealth.DEGRADED;
        }
        RecipeSource src = latest.source();
        if (src == RecipeSource.FABRIC_SYNC) {
            return recentSuccess() ? DataHealth.FRESH : DataHealth.STALE;
        }
        if (src == RecipeSource.VANILLA_BOOK) {
            // 1.21.1 的全量表带真实 ID，与 1.21.2+ 的展示条目（id 恒 null）不能一律判 DEGRADED。
            boolean trusted = latest.recipes().stream().anyMatch(r -> r.id() != null && !r.id().isEmpty());
            return trusted ? (recentSuccess() ? DataHealth.FRESH : DataHealth.STALE) : DataHealth.DEGRADED;
        }
        if (src == RecipeSource.FALLBACK_JSON || src == RecipeSource.RUNTIME_PROBE) {
            // 本地容器/离线 JSON 都是兜底：有数据但 ID 不可信，等在线来源覆盖。
            return DataHealth.DEGRADED;
        }
        return DataHealth.PENDING;
    }

    private boolean recentSuccess() {
        long now = currentTick();
        return lastSuccessTick >= 0L && now - lastSuccessTick <= 100L;
    }

    /** 由分片注入 tick 时钟（默认用 nanoTime/50 近似，仅用于健康态判定，不参与 DTO）。 */
    private LongSupplier tickSource = () -> System.nanoTime() / 50_000_000L;

    public interface LongSupplier {
        long getAsLong();
    }

    public void setTickSource(LongSupplier source) {
        this.tickSource = Objects.requireNonNull(source, "tickSource");
    }

    public long currentTick() {
        return tickSource.getAsLong();
    }

    // ------------------------------------------------------------------
    // 写：全部「先构建、成功后原子替换」，失败保留上一代
    // ------------------------------------------------------------------

    /** 连接建立（ClientPlayConnectionEvents.JOIN 之后调用）；不清快照，等包到达再整表替换。 */
    public void connected() {
        connected = true;
        lastDegradeReason = "";
        health = DataHealth.PENDING;
    }

    /** 配方整表提交：成功则 generation 由 builder 单调 +1 并原子发布；snapshot 为 null 视为失败。 */
    public ServerDataSnapshot publishRecipes(ServerDataSnapshot snapshot) {
        if (snapshot == null) {
            degrade("配方快照为 null，保留上一代");
            return latest;
        }
        if (snapshot.generation() <= latest.generation() && latest.generation() > 0L) {
            degrade("配方 generation 未前进（" + snapshot.generation() + " <= " + latest.generation()
                    + "），保留上一代");
            return latest;
        }
        latest = snapshot;
        lastSuccessTick = currentTick();
        lastDegradeReason = "";
        health = snapshot.source() == RecipeSource.FABRIC_SYNC ? DataHealth.FRESH : DataHealth.DEGRADED;
        if (!everReady) {
            everReady = true;
            dispatch(Channel.READY, null);
        }
        dispatch(Channel.RECIPES_UPDATED, snapshot);
        return snapshot;
    }

    /** 标签包到达（JOIN 之后 / reload 重发）：整表替换 tags，保留 recipes 与其它字段。 */
    public ServerDataSnapshot publishTags(Map<String, Map<String, List<String>>> tags, RecipeSnapshotBuilder builder) {
        if (tags == null) {
            degrade("标签包解析为 null，保留上一代");
            return latest;
        }
        try {
            ServerDataSnapshot next = builder.withTags(tags, currentTick());
            latest = next;
            lastSuccessTick = currentTick();
            lastDegradeReason = "";
            dispatch(Channel.TAGS_UPDATED, next);
            return next;
        } catch (Throwable t) {
            degrade("标签提交异常（" + t.getClass().getSimpleName() + "），保留上一代");
            return latest;
        }
    }

    /** 注册表快照就绪（configuration 阶段）：独立 generation，不影响 ServerDataSnapshot.generation。 */
    public RegistrySnapshot publishRegistry(RegistrySnapshot snapshot) {
        if (snapshot == null) {
            degrade("注册表快照为 null，保留上一代");
            return registry;
        }
        registry = snapshot;
        dispatch(Channel.REGISTRY_SNAPSHOT_READY, snapshot);
        return snapshot;
    }

    /**JEI / 服务端模组探测完成：只更新能力位，不改配方来源。 */
    public ProbeResult publishProbe(ProbeResult result, RecipeSnapshotBuilder builder) {
        if (result == null) {
            degrade("探测结果为 null，保留上一代");
            return probe;
        }
        probe = result;
        boolean serverSide = result.status()
                == adris.altoclef.universal.facade.ServerModProbeApi.JeiStatus.PRESENT_SERVER_SIDE;
        try {
            ServerDataSnapshot next = builder.withJei(serverSide, latest.cheatGranted() && serverSide);
            latest = next;
        } catch (Throwable t) {
            degrade("JEI 能力位提交异常，保留上一代");
        }
        dispatch(Channel.SERVER_MOD_DETECTED, result);
        return result;
    }

    /** 服务端自定义 payload：服务器物品 ID 与替代物映射，绝不写 recipes。 */
    public ServerDataSnapshot publishServerItems(Set<String> serverItemIds, Map<String, String> itemFallback,
                                                 RecipeSnapshotBuilder builder) {
        try {
            ServerDataSnapshot next = builder.withServerItems(serverItemIds, itemFallback, currentTick());
            latest = next;
            lastSuccessTick = currentTick();
            // 必须派发：DynamicCatalogue / DynamicCraftHints 靠该通道更新服务端专有物品视图。
            // 早期版本只替换 latest，核心侧索引永远看不到这批数据（零派发的静默缺口）。
            dispatch(Channel.SERVER_ITEMS_UPDATED, next);
            return next;
        } catch (Throwable t) {
            degrade("服务器物品 payload 提交异常，保留上一代");
            return latest;
        }
    }

    /** cheat 权限变化（jei:cheat_permission），只翻布尔位，generation 不变。 */
    public void setCheatGranted(boolean granted, RecipeSnapshotBuilder builder) {
        try {
            latest = builder.withJei(latest.jeiPresent(), granted);
        } catch (Throwable t) {
            degrade("cheat 位提交异常，保留上一代");
        }
    }

    /**
     * 断线：快照置空、cheatGranted=false，generation/revision 保持不变（防跨服串数据），
     * 先置状态再派发 DISCONNECT，保证回调读到的是已清理的快照。
     */
    public ServerDataSnapshot disconnect(RecipeSnapshotBuilder builder) {
        connected = false;
        health = DataHealth.STALE;
        try {
            latest = builder == null ? ServerDataSnapshot.empty() : builder.clear();
        } catch (Throwable t) {
            latest = ServerDataSnapshot.empty();
        }
        probe = ProbeResult.unknown("断线后未重新探测");
        dispatch(Channel.DISCONNECT, null);
        return latest;
    }

    /** 显式标记失效（例如 /reload 期间收到不完整包）：不 clear，只把健康态降为 STALE。 */
    public void markStale(String why) {
        health = DataHealth.STALE;
        lastDegradeReason = why == null ? "快照失效" : why;
    }

    private void degrade(String reason) {
        lastDegradeReason = reason;
        health = connected ? DataHealth.DEGRADED : DataHealth.STALE;
        System.err.println("[serverdata] " + reason + "；health=" + health);
    }

    // ------------------------------------------------------------------
    // 订阅 / 退订
    // ------------------------------------------------------------------

    public Handle subscribeRecipes(Consumer<ServerDataSnapshot> handler) {
        return subscribe(Channel.RECIPES_UPDATED, handler);
    }

    public Handle subscribeTags(Consumer<ServerDataSnapshot> handler) {
        return subscribe(Channel.TAGS_UPDATED, handler);
    }

    public Handle subscribeRegistry(Consumer<RegistrySnapshot> handler) {
        return subscribe(Channel.REGISTRY_SNAPSHOT_READY, handler);
    }

    public Handle subscribeProbe(Consumer<ProbeResult> handler) {
        return subscribe(Channel.SERVER_MOD_DETECTED, handler);
    }

    public Handle subscribeReady(Runnable handler) {
        return subscribe(Channel.READY, ignored -> handler.run());
    }

    public Handle subscribeDisconnect(Runnable handler) {
        return subscribe(Channel.DISCONNECT, ignored -> handler.run());
    }

    public Handle subscribe(Channel channel, Consumer<?> handler) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(handler, "handler");
        long id = nextSubscriptionId++;
        Handle handle = new Handle(id, channel.eventName());
        subscriptions.add(new Subscription(handle, channel, (Consumer<Object>) handler));
        return handle;
    }

    public boolean unsubscribe(Handle handle) {
        if (handle == null) {
            return false;
        }
        for (Subscription s : subscriptions) {
            if (s.handle.equals(handle)) {
                s.active = false;
                return subscriptions.remove(s);
            }
        }
        return false;
    }

    public int subscriberCount(Channel channel) {
        int n = 0;
        for (Subscription s : subscriptions) {
            if (s.active && s.channel == channel) {
                n++;
            }
        }
        return n;
    }

    /** 断线时不销毁订阅（跨服复用），仅由核心显式退订；这里提供批量清理用于卸载。 */
    public void closeAll() {
        for (Subscription s : subscriptions) {
            s.active = false;
        }
        subscriptions.clear();
    }

    /** 公开派发入口：仅供 ServerDataEvents 在 EventApi 未安装时退化使用，不改任何状态。 */
    public void dispatchLocal(Channel channel, Object payload) {
        dispatch(channel, payload);
    }

    private void dispatch(Channel channel, Object payload) {
        for (Subscription s : subscriptions) {
            if (!s.active || s.channel != channel) {
                continue;
            }
            try {
                s.callback.accept(payload);
            } catch (Throwable t) {
                droppedCallbacks++;
                System.err.println("[serverdata] 订阅回调异常（" + channel.eventName() + "，handle="
                        + s.handle.id() + "）：" + t.getClass().getSimpleName() + "，已隔离，继续派发");
            }
        }
    }
}
