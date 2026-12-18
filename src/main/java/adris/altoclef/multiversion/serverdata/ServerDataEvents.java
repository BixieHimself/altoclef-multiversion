package adris.altoclef.multiversion.serverdata;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;

import adris.altoclef.universal.facade.EventApi;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi;
import adris.altoclef.universal.facade.RegistrySnapshotApi;
import adris.altoclef.universal.facade.ServerModProbeApi;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/*
 * 分片侧事件入口：mixin 层只调用本类的 static 方法，本类负责「构建 DTO -> 提交 Store ->
 * 经 EventApi.publish(...) 发布」，mixin 里不出现任何门面/核心类型，便于 26.x remap = false 分支。
 *
 * 四类事件与 EventApi.Events 常量逐字对应：
 *   recipesArrived()    -> EventApi.Events.RECIPES_UPDATED     载荷 ServerDataSnapshot
 *   tagsArrived()       -> EventApi.Events.TAGS_UPDATED        载荷 ServerDataSnapshot
 *   registryReady()     -> EventApi.Events.REGISTRY_SNAPSHOT_READY 载荷 RegistrySnapshot
 *   jeiProbeFinished()  -> EventApi.Events.SERVER_MOD_DETECTED 载荷 ServerModProbeApi.ProbeResult
 * 另：disconnect() -> GAME_DISCONNECT（既有常量），connected() 只置位不发布。
 *
 * mixin 挂载约定（本路不写 mixin，交给 mixin 层）：
 *  - ClientPacketListener.handleUpdateRecipes(ClientboundUpdateRecipesPacket) @At("RETURN")
 *    -> ServerDataEvents.recipesArrived(recipeManagerOrPacket)
 *    十节点 Mojmap 方法名同名 handleUpdateRecipes（Intermediary method_11106）；1.21.1 的 Yarn 类名为
 *    ClientPlayNetHandler / UpdateRecipesPacket（无 Clientbound 前缀），1.21.2+ 为
 *    ClientPlayNetworkHandler / SynchronizeRecipesS2CPacket（Yarn）或
 *    ClientPacketListener / ClientboundUpdateRecipesPacket（official，@Mixin(remap = false)）。
 *  - ClientPacketListener.handleUpdateTags @At("RETURN") -> tagsArrived(...)；configuration 阶段
 *    ClientConfigurationPacketListenerImpl.handleUpdateTags 同样调用（此时 connected() 尚未发生，
 *    只存 DTO，不派发依赖世界的回调）。
 *  - configuration 阶段注册表就绪后 -> registryReady()。
 *  - ClientPlayConnectionEvents.JOIN 之后才认为标签可信；JOIN 前到达的标签先缓存，JOIN 时重放。
 *  - fabric:recipe_sync 的客户端 payload handler 解码完成后 -> fabricRecipesArrived(decoded)。
 *  - ClientPlayConnectionEvents.DISCONNECT -> disconnect()。
 *
 * 所有入口都吞掉 Throwable：mixin 注入点绝不允许被业务异常打断；失败经 Store.degrade 保留上一代。
 */
public final class ServerDataEvents {

    private static ServerDataSnapshotStore store;
    private static RegistrySnapshotBuilder registryBuilder;
    private static RecipeSnapshotBuilder recipeBuilder;
    private static EventApi eventApi;
    private static Map<String, Map<String, List<String>>> pendingTags;
    private static boolean joinSeen;

    private ServerDataEvents() {
    }

    /** 由分片 Adapter/初始化器安装一次；重复安装只替换引用，不重复订阅。 */
    public static synchronized void install(ServerDataSnapshotStore theStore,
                                            RegistrySnapshotBuilder theRegistryBuilder,
                                            RecipeSnapshotBuilder theRecipeBuilder,
                                            EventApi theEventApi) {
        store = theStore;
        registryBuilder = theRegistryBuilder;
        recipeBuilder = theRecipeBuilder;
        eventApi = theEventApi;
        pendingTags = null;
        joinSeen = false;
    }

    public static ServerDataSnapshotStore store() {
        return store;
    }

    public static boolean installed() {
        return store != null;
    }

    // ------------------------------------------------------------------
    // 生命周期
    // ------------------------------------------------------------------

    /** ClientPlayConnectionEvents.JOIN：标签此刻才可信，重放 JOIN 前缓存的标签包。 */
    public static void joined() {
        if (store == null) {
            return;
        }
        joinSeen = true;
        store.connected();
        if (pendingTags != null) {
            Map<String, Map<String, List<String>>> replay = pendingTags;
            pendingTags = null;
            tagsArrived(replay);
        }
        // 单机/局域网集成服务器共享注册表对象、play 阶段 update_tags 的 apply 被跳过：
        // JOIN 时主动重采一次本地注册表与标签（待 Runner 实测）。
        registryReady();
        // 进服后客户端才持有服务端同步的完整注册表/配方容器，按启动期同样的候选再采一次；
        // 采集失败只记日志，不覆盖在线真值，也不阻断 JOIN 回调。
        try {
            RuntimeCatalogueBridge.recapture();
        } catch (Throwable t) {
            log("JOIN 运行期目录重采失败", t);
        }
    }

    /** ClientPlayConnectionEvents.DISCONNECT：先清快照再发 GAME_DISCONNECT。 */
    public static void disconnect() {
        joinSeen = false;
        pendingTags = null;
        if (store == null) {
            return;
        }
        try {
            store.disconnect(recipeBuilder);
        } catch (Throwable t) {
            log("disconnect 失败", t);
        }
        publish(EventApi.Events.GAME_DISCONNECT, null);
    }

    // ------------------------------------------------------------------
    // 一、配方包到达
    // ------------------------------------------------------------------

    /**
     * handleUpdateRecipes RETURN 调用。payload 在 <=1.21.1 传 RecipeManager，
     * 1.21.2+ 传 packet（ClientboundUpdateRecipesPacket / SynchronizeRecipesS2CPacket）。
     * 本方法不 import 任何 MC 类型，mixin 侧直接把对象传进来即可。
     */
    public static void recipesArrived(Object recipeManagerOrPacket) {
        if (store == null || recipeBuilder == null) {
            return;
        }
        try {
            // 1.21.1 传 RecipeManager（全量、ID 可信）；1.21.2+ 传 packet（仅展示、id 为 null）。
            // 分支差异封装在 RecipeSnapshotBuilder.fromVanillaPacket 内，此处调用点十节点同形。
            ServerDataSnapshot snap = recipeBuilder.fromVanillaPacket(recipeManagerOrPacket, store.currentTick());
            if (snap != null && snap.generation() > store.generation()) {
                store.publishRecipes(snap);
            }
        } catch (Throwable t) {
            log("recipesArrived 失败，保留上一代快照", t);
        }
    }

    /** 离线保底清单加载完成：提交整表并发布 RECIPES_UPDATED，来源 FALLBACK_JSON（ID 不可信）。 */
    public static void fallbackArrived(ServerDataSnapshot snap) {
        if (store == null || snap == null || snap.generation() <= store.generation()) {
            return;
        }
        try {
            store.publishRecipes(snap);
            publish(EventApi.Events.RECIPES_UPDATED, snap);
        } catch (Throwable t) {
            log("fallbackArrived 失败，保留上一代快照", t);
        }
    }

    /**
     * fabric:recipe_sync（1.21.10+）解码完成：只接收已解码的 FacadeTypes.RecipeEntry，
     * 含真实配方 ID，覆盖 VANILLA_BOOK 展示表。刻意不提供任何接收 JEI DTO 的重载。
     */
    public static void fabricRecipesArrived(
            List<adris.altoclef.universal.facade.FacadeTypes.RecipeEntry> decoded) {
        if (store == null || recipeBuilder == null) {
            return;
        }
        try {
            ServerDataSnapshot snap = recipeBuilder.fromFabricSync(decoded, store.currentTick());
            if (snap != null && snap.generation() > store.generation()) {
                store.publishRecipes(snap);
            }
        } catch (Throwable t) {
            log("fabric:recipe_sync 提交失败，保留上一代快照", t);
        }
    }

    // ------------------------------------------------------------------
    // 二、标签包到达
    // ------------------------------------------------------------------

    /**
     * handleUpdateTags RETURN 调用。tagsByKind 的 key 为 "block"/"item"/"fluid"/"entity_type"，
     * value 为「带 # 的标签 ID -> 成员 ID（不带 #）」，由 mixin 从 TagPacket/UpdateTagsPacket 翻出。
     * JOIN 之前只缓存不发事件，避免核心在世界不可用时重建。
     */
    public static void tagsArrived(Map<String, Map<String, List<String>>> tagsByKind) {
        if (store == null || recipeBuilder == null) {
            return;
        }
        if (!joinSeen) {
            // Map.copyOf 只浅拷贝：内层 Map/List 仍指向 mixin 传进来的可变结构，
            // configuration 阶段若被后续 update_tags 复用/改写，JOIN 重放会读到错代数据。
            // 这里做逐层不可变深拷贝，保证重放的是到达时刻的快照。
            pendingTags = tagsByKind == null ? null : deepCopyTags(tagsByKind);
            return;
        }
        try {
            ServerDataSnapshot snap = store.publishTags(tagsByKind, recipeBuilder);
            if (registryBuilder != null && tagsByKind != null) {
                registryBuilder.applyTags(tagsByKind, store.currentTick());
                for (Map.Entry<String, Map<String, List<String>>> kind : tagsByKind.entrySet()) {
                    for (Map.Entry<String, List<String>> tag : kind.getValue().entrySet()) {
                        registryBuilder.putTagMembers(tag.getKey(), tag.getValue());
                    }
                }
                store.publishRegistry(registryBuilder.snapshot());
            }
            publish(EventApi.Events.TAGS_UPDATED, snap);
        } catch (Throwable t) {
            log("tagsArrived 失败，保留上一代快照", t);
        }
    }

    // ------------------------------------------------------------------
    // 三、注册表快照就绪
    // ------------------------------------------------------------------

    /** configuration 阶段注册表就绪 / JOIN 时重采：枚举 Registries.* 或 BuiltInRegistries.*。 */
    public static void registryReady() {
        if (store == null || registryBuilder == null) {
            return;
        }
        try {
            RegistrySnapshot snap = registryBuilder.rebuildSafely(store.currentTick());
            if (snap == null || snap.generation() <= store.registrySnapshot().generation()) {
                return;
            }
            store.publishRegistry(snap);
        } catch (Throwable t) {
            log("registryReady 失败，保留上一代注册表快照", t);
        }
    }

    /** 显式强制重采（/reload、ServerDataListenerApi.forceResync 的注册表部分）。 */
    public static void registryRefresh() {
        registryReady();
    }

    // ------------------------------------------------------------------
    // 四、JEI 能力探测完成
    // ------------------------------------------------------------------

    /**
     * minecraft:register channel 广播解析完 / JEI 探测收敛后调用。
     * 只更新 jeiPresent/cheatGranted 与 ProbeResult，配方来源不受影响（永不从 jei:* 取配方）。
     */
    public static void jeiProbeFinished(ServerModProbeApi.ProbeResult result) {
        if (store == null || recipeBuilder == null) {
            return;
        }
        try {
            ServerModProbeApi.ProbeResult effective = result == null
                    ? ServerModProbeApi.ProbeResult.unknown("探测回调为空") : result;
            store.publishProbe(effective, recipeBuilder);
            publish(EventApi.Events.SERVER_MOD_DETECTED, effective);
        } catch (Throwable t) {
            log("jeiProbeFinished 失败，保留上一代能力位", t);
        }
    }

    /** jei:cheat_permission 到达：只翻布尔位。 */
    public static void cheatPermission(boolean granted) {
        if (store == null || recipeBuilder == null) {
            return;
        }
        try {
            store.setCheatGranted(granted, recipeBuilder);
        } catch (Throwable t) {
            log("cheatPermission 失败", t);
        }
    }

    /** 服务端自定义 payload：服务器物品 ID 与客户端替代物；注册表同步不含 block/item，只能走这里。 */
    public static void serverItemsArrived(Set<String> serverItemIds, Map<String, String> itemFallback) {
        if (store == null || recipeBuilder == null) {
            return;
        }
        try {
            store.publishServerItems(serverItemIds, itemFallback, recipeBuilder);
        } catch (Throwable t) {
            log("serverItemsArrived 失败，保留上一代", t);
        }
    }

    // ------------------------------------------------------------------
    // 五、通用壳运行期目录到达（不写死物品/方块/配方）
    // ------------------------------------------------------------------

    /**
     * 通用壳 {@code catalogSnapshot} 的结果回灌：把运行时枚举到的注册表 ID 与配方摘要
     * 合并进当前快照，来源标 RUNTIME_PROBE（兜底，ID 不可信），在线数据到达后按 generation 覆盖。
     *
     * 这里只做 Map/List 到 DTO 的翻译，不出现任何 MC 类名、不做映射名推断；
     * 任何结构异常都被吞掉并保留上一代，绝不阻断启动或覆盖在线真值。
     */
    @SuppressWarnings("unchecked")
    public static void runtimeCatalogueArrived(Map<String, Object> catalog) {
        if (store == null || catalog == null) {
            return;
        }
        try {
            Object ids = catalog.get("idsByKind");
            if (ids instanceof Map<?, ?> kinds && registryBuilder != null) {
                Map<String, java.util.Collection<String>> typed = new java.util.LinkedHashMap<>();
                for (Map.Entry<?, ?> e : kinds.entrySet()) {
                    if (!(e.getKey() instanceof String key) || !(e.getValue() instanceof java.util.Collection<?> col)) {
                        continue;
                    }
                    java.util.List<String> list = new java.util.ArrayList<>();
                    for (Object v : col) {
                        if (v instanceof CharSequence s && !s.isEmpty()) list.add(s.toString());
                    }
                    if (!list.isEmpty()) typed.put(key, list);
                }
                RegistrySnapshotApi.RegistrySnapshot reg = registryBuilder.ingestKinds(typed, store.currentTick());
                if (reg != null && reg.generation() > store.registrySnapshot().generation()) {
                    store.publishRegistry(reg);
                }
            }
            Object rows = catalog.get("recipes");
            if (rows instanceof java.util.List<?> list && recipeBuilder != null) {
                java.util.List<Map<String, Object>> typedRows = new java.util.ArrayList<>();
                for (Object row : list) {
                    if (row instanceof Map<?, ?> m) {
                        Map<String, Object> r = new java.util.LinkedHashMap<>();
                        for (Map.Entry<?, ?> e : m.entrySet()) {
                            if (e.getKey() instanceof String k) r.put(k, e.getValue());
                        }
                        typedRows.add(r);
                    }
                }
                ServerDataSnapshot snap = recipeBuilder.fromRuntimeRows(typedRows, store.currentTick());
                if (snap != null && snap.generation() > store.generation()) {
                    store.publishRecipes(snap);
                }
            }
            Object diag = catalog.get("registryDiagnostics");
            if (diag instanceof Map<?, ?> d) {
                log("运行期目录回灌完成：kinds=" + (ids instanceof Map<?, ?> m ? m.size() : 0)
                        + " recipes=" + (rows instanceof java.util.List<?> l ? l.size() : 0)
                        + " holder=" + d.get("holder"), null);
            }
        } catch (Throwable t) {
            log("runtimeCatalogueArrived 失败，保留上一代快照", t);
        }
    }

    // ------------------------------------------------------------------
    // 发布与便捷订阅
    // ------------------------------------------------------------------

    /** 统一发布入口：EventApi 未安装时退化为 Store 内部派发，mixin 永远不需要判空。 */
    public static void publish(String eventType, Object payload) {
        if (eventApi != null) {
            try {
                eventApi.publish(eventType, payload);
                return;
            } catch (Throwable t) {
                log("EventApi.publish(" + eventType + ") 失败，退化本地派发", t);
            }
        }
        if (store == null) {
            return;
        }
        switch (eventType) {
            case EventApi.Events.RECIPES_UPDATED, EventApi.Events.TAGS_UPDATED -> localDispatch(
                    eventType.startsWith("recipes") ? ServerDataSnapshotStore.Channel.RECIPES_UPDATED
                            : ServerDataSnapshotStore.Channel.TAGS_UPDATED, payload);
            case EventApi.Events.REGISTRY_SNAPSHOT_READY ->
                    localDispatch(ServerDataSnapshotStore.Channel.REGISTRY_SNAPSHOT_READY, payload);
            case EventApi.Events.SERVER_MOD_DETECTED ->
                    localDispatch(ServerDataSnapshotStore.Channel.SERVER_MOD_DETECTED, payload);
            case EventApi.Events.SERVER_ITEMS_UPDATED ->
                    localDispatch(ServerDataSnapshotStore.Channel.SERVER_ITEMS_UPDATED, payload);
            case EventApi.Events.GAME_DISCONNECT -> localDispatch(
                    ServerDataSnapshotStore.Channel.DISCONNECT, null);
            default -> log("未知事件类型: " + eventType, null);
        }
    }

    /**
     * EventApi 未安装时的退化路径：直接走 Store 的公开派发（Store.publish* 自身已派发一次，
     * 这里只服务「mixin 手动 publish」的场景，不会重复派发已由 publish* 发出去的事件）。
     */
    private static void localDispatch(ServerDataSnapshotStore.Channel channel, Object payload) {
        if (store != null) {
            store.dispatchLocal(channel, payload);
        }
    }

    public static ServerDataSnapshotStore.Handle onRecipesUpdated(Consumer<ServerDataSnapshot> h) {
        return store == null ? null : store.subscribeRecipes(h);
    }

    public static ServerDataSnapshotStore.Handle onTagsUpdated(Consumer<ServerDataSnapshot> h) {
        return store == null ? null : store.subscribeTags(h);
    }

    public static ServerDataSnapshotStore.Handle onRegistryReady(Consumer<RegistrySnapshotApi.RegistrySnapshot> h) {
        return store == null ? null : store.subscribeRegistry(h);
    }

    public static ServerDataSnapshotStore.Handle onServerModDetected(Consumer<ServerModProbeApi.ProbeResult> h) {
        return store == null ? null : store.subscribeProbe(h);
    }

    public static ServerDataSnapshotStore.Handle onReady(Runnable h) {
        return store == null ? null : store.subscribeReady(h);
    }

    public static ServerDataSnapshotStore.Handle onDisconnect(Runnable h) {
        return store == null ? null : store.subscribeDisconnect(h);
    }

    /** 通用订阅：供新增通道（如 SERVER_ITEMS_UPDATED）直接挂回调，不必逐个加便捷方法。 */
    public static ServerDataSnapshotStore.Handle subscribe(
            ServerDataSnapshotStore.Channel channel, java.util.function.Consumer<Object> handler) {
        return store == null ? null : store.subscribe(channel, handler);
    }

    public static void unsubscribe(ServerDataSnapshotStore.Handle handle) {
        if (store != null) {
            store.unsubscribe(handle);
        }
    }

    /** tagsByKind 三层结构（kind -> tagId -> 成员列表）的不可变深拷贝。 */
    private static Map<String, Map<String, List<String>>> deepCopyTags(
            Map<String, Map<String, List<String>>> src) {
        Map<String, Map<String, List<String>>> out = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, Map<String, List<String>>> kind : src.entrySet()) {
            if (kind.getKey() == null || kind.getValue() == null) continue;
            Map<String, List<String>> inner = new java.util.LinkedHashMap<>();
            for (Map.Entry<String, List<String>> tag : kind.getValue().entrySet()) {
                if (tag.getKey() == null) continue;
                List<String> members = new java.util.ArrayList<>();
                if (tag.getValue() != null) {
                    for (String m : tag.getValue()) {
                        if (m != null) members.add(m);
                    }
                }
                inner.put(tag.getKey(), List.copyOf(members));
            }
            out.put(kind.getKey(), Map.copyOf(inner));
        }
        return Map.copyOf(out);
    }

    private static void log(String msg, Throwable t) {
        System.err.println("[serverdata] " + msg + (t == null ? "" : "：" + t.getClass().getSimpleName()));
    }
}
