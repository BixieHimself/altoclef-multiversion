package adris.altoclef.multiversion.serverdata;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.RecipesUpdatedEvent;
import adris.altoclef.eventbus.events.RegistrySnapshotReadyEvent;
import adris.altoclef.eventbus.events.ServerModDetectedEvent;
import adris.altoclef.eventbus.events.TagsUpdatedEvent;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;
import adris.altoclef.universal.facade.ServerModProbeApi.ProbeResult;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 动态数据层 -> 核心的唯一出口。
 *
 * 之前的问题：门面、快照、事件类写齐了，但核心（AltoClef / CraftingRecipeTracker /
 * JankCraftingRecipeMapping / ItemTarget 等）没有任何一处订阅，框架的数据到不了业务层，
 * 等于"核心仍在读自己写死的静态表"。本桥把 ServerDataEvents 的四类订阅转成核心
 * EventBus 上的四个事件，核心侧用既有 EventBus.subscribe 即可消费，不需要认识
 * 门面/分片/网络线程，也不写死任何物品、方块或配方 ID。
 *
 * 触发链：
 *   vanilla 配方包 / fabric:recipe_sync -> ServerDataEvents.recipesArrived/fabricRecipesArrived
 *     -> onRecipesUpdated      -> EventBus.publish(RecipesUpdatedEvent)
 *   标签包（configuration/play）      -> onTagsUpdated  -> EventBus.publish(TagsUpdatedEvent)
 *   注册表就绪/JOIN 重采             -> onRegistryReady -> EventBus.publish(RegistrySnapshotReadyEvent)
 *   JEI 能力探测收敛                 -> onServerModDetected -> EventBus.publish(ServerModDetectedEvent)
 *
 * 去重：同一 generation 只发一次，避免 JOIN 重放 + play 包重复触发缓存重建。
 * 失败：任何异常吞掉并记日志，绝不阻断游戏启动或网络线程。
 *
 * preprocessor：源码 = mainProject 1.21.4，不使用条件宏，十节点同一份字节码语义。
 */
public final class ServerDataCoreBridge {

    private static final AtomicLong LAST_RECIPES = new AtomicLong(-1);
    private static final AtomicLong LAST_TAGS = new AtomicLong(-1);
    private static final AtomicLong LAST_REGISTRY = new AtomicLong(-1);
    private static volatile boolean installed;
    private static volatile String phase = "configuration";

    private ServerDataCoreBridge() {
    }

    /** 由分片 AdapterBase 在 install 之后调用一次；幂等。 */
    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        try {
            DynamicCatalogue.install();
        } catch (Throwable t) {
            log("动态目录挂载失败", t);
        }
        try {
            DynamicCraftHints.install();
        } catch (Throwable t) {
            log("字符串级动态目录索引挂载失败", t);
        }
        try {
            ServerDataEvents.onRecipesUpdated(ServerDataCoreBridge::onRecipes);
        } catch (Throwable t) {
            log("订阅 recipes 失败", t);
        }
        try {
            ServerDataEvents.onTagsUpdated(ServerDataCoreBridge::onTags);
        } catch (Throwable t) {
            log("订阅 tags 失败", t);
        }
        try {
            ServerDataEvents.onRegistryReady(ServerDataCoreBridge::onRegistry);
        } catch (Throwable t) {
            log("订阅 registry 失败", t);
        }
        try {
            ServerDataEvents.onServerModDetected(ServerDataCoreBridge::onServerMod);
        } catch (Throwable t) {
            log("订阅 server-mod 失败", t);
        }
        try {
            ServerDataEvents.subscribe(
                    adris.altoclef.multiversion.serverdata.ServerDataSnapshotStore.Channel.SERVER_ITEMS_UPDATED,
                    ServerDataCoreBridge::onServerItems);
        } catch (Throwable t) {
            log("订阅 server-items 失败", t);
        }
        try {
            ServerDataEvents.onReady(() -> phase = "play");
        } catch (Throwable t) {
            log("订阅 ready 失败", t);
        }
        try {
            ServerDataEvents.onDisconnect(() -> {
                phase = "configuration";
                reset();
                try {
                    adris.altoclef.multiversion.acquire.AcquisitionPlanner p =
                            adris.altoclef.multiversion.acquire.AcquisitionPlanner.get();
                    if (p != null) p.onDisconnect();
                } catch (Throwable ignored) {
                    // 断线清理失败不阻断其余订阅
                }
            });
        } catch (Throwable t) {
            log("订阅 disconnect 失败", t);
        }
        try {
            installReflectionBridges();
        } catch (Throwable t) {
            log("反射事件桥安装失败（/locate 回包与玩家建筑痕迹将不更新）", t);
        }
        System.out.println("[AltoClef][serverdata] 核心事件桥已安装（4 类订阅 + 反射桥）");
    }

    private static void onRecipes(ServerDataSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        long gen = snapshot.generation();
        if (!claim(LAST_RECIPES, gen)) {
            return;
        }
        try {
            String trigger = switch (snapshot.source()) {
                case FABRIC_SYNC -> "fabric:recipe_sync";
                case FALLBACK_JSON -> "fallback_json";
                case RUNTIME_PROBE -> "runtime_probe";
                case VANILLA_BOOK -> "vanilla";
                case NONE -> "none";
            };
            EventBus.publish(new RecipesUpdatedEvent(snapshot, trigger));
        } catch (Throwable t) {
            log("发布 RecipesUpdatedEvent 失败", t);
        }
    }

    private static void onTags(ServerDataSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        if (!claim(LAST_TAGS, snapshot.generation())) {
            return;
        }
        try {
            EventBus.publish(new TagsUpdatedEvent(snapshot, joinedPhase()));
        } catch (Throwable t) {
            log("发布 TagsUpdatedEvent 失败", t);
        }
    }

    private static void onRegistry(RegistrySnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        if (!claim(LAST_REGISTRY, snapshot.generation())) {
            return;
        }
        try {
            EventBus.publish(new RegistrySnapshotReadyEvent(snapshot, "refresh"));
        } catch (Throwable t) {
            log("发布 RegistrySnapshotReadyEvent 失败", t);
        }
    }

    /** 服务端专有物品 / 替代物到达：只发核心事件，不改配方 generation 水位。 */
    private static void onServerItems(Object payload) {
        if (!(payload instanceof ServerDataSnapshot snap)) {
            return;
        }
        try {
            EventBus.publish(new adris.altoclef.eventbus.events.ServerItemsUpdatedEvent(snap));
        } catch (Throwable t) {
            log("发布 ServerItemsUpdatedEvent 失败", t);
        }
    }

    /**
     * 反射事件桥：把聊天回包（/locate）与玩家放置/破坏痕迹送进获取计划层。
     *
     * 不能直接 import ChatMessageEvent / BlockPlaceEvent：ChatMessageEvent 持有
     * net.minecraft.network.message.MessageType，26.x official 域没有这个类名；
     * 坐标对象在 Yarn 与 official 下字段名也不同。用 Class.forName + 方法名候选反射，
     * 事件类由当前节点自己的类加载器提供，零编译期 MC 引用、不需要手工映射表。
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void installReflectionBridges() {
        ClassLoader cl = ServerDataCoreBridge.class.getClassLoader();
        try {
            Class<?> chat = Class.forName("adris.altoclef.eventbus.events.ChatMessageEvent", true, cl);
            java.lang.reflect.Method content = chat.getMethod("messageContent");
            EventBus.subscribe((Class) chat, (java.util.function.Consumer) o -> {
                try {
                    Object text = content.invoke(o);
                    if (!(text instanceof CharSequence)) return;
                    adris.altoclef.multiversion.acquire.AcquisitionPlanner p =
                            adris.altoclef.multiversion.acquire.AcquisitionPlanner.get();
                    if (p != null) p.structures().ingestLocateReply(text.toString());
                } catch (Throwable ignored) {
                    // 单条聊天解析失败不影响游戏
                }
            });
            System.out.println("[AltoClef][serverdata] /locate 聊天回包桥已挂载");
        } catch (Throwable t) {
            log("聊天回包桥不可用", t);
        }
        for (String event : new String[]{"BlockPlaceEvent", "BlockBrokenEvent", "BlockBreakingEvent"}) {
            try {
                Class<?> c = Class.forName("adris.altoclef.eventbus.events." + event, true, cl);
                EventBus.subscribe((Class) c, (java.util.function.Consumer) o -> {
                    try {
                        int[] xyz = reflectPosition(o);
                        if (xyz != null) {
                            adris.altoclef.multiversion.acquire.PlayerBuildTracker.markTouched(
                                    null, xyz[0], xyz[1], xyz[2]);
                        }
                    } catch (Throwable ignored) {
                        // 坐标拿不到就跳过；provenance 按保守默认处理
                    }
                });
            } catch (Throwable t) {
                log("事件桥 " + event + " 不可用", t);
            }
        }
    }

    /** 从事件对象里按字段名候选取 (x,y,z)：兼容 BlockPos / Vec3i / 直接 int 字段。 */
    private static int[] reflectPosition(Object event) {
        Class<?> c = event.getClass();
        for (String m : new String[]{"getPos", "getBlockPos", "getPosition", "pos", "blockPos"}) {
            try {
                java.lang.reflect.Method mm = c.getMethod(m);
                int[] p = xyzOf(mm.invoke(event));
                if (p != null) return p;
            } catch (ReflectiveOperationException ignored) {
                // 换下一个方法
            }
        }
        Integer x = intField(c, event, "x"), y = intField(c, event, "y"), z = intField(c, event, "z");
        return x != null && y != null && z != null ? new int[]{x, y, z} : null;
    }

    private static int[] xyzOf(Object v) {
        if (v == null) return null;
        Class<?> c = v.getClass();
        Integer x = intMember(c, v, "getX", "x"), y = intMember(c, v, "getY", "y"),
                z = intMember(c, v, "getZ", "z");
        return x != null && y != null && z != null ? new int[]{x, y, z} : null;
    }

    private static Integer intMember(Class<?> c, Object o, String getter, String field) {
        try {
            java.lang.reflect.Method m = c.getMethod(getter);
            Object v = m.invoke(o);
            if (v instanceof Number n) return n.intValue();
        } catch (ReflectiveOperationException ignored) {
            // 退化到字段
        }
        return intField(c, o, field);
    }

    private static Integer intField(Class<?> c, Object o, String name) {
        try {
            java.lang.reflect.Field f = c.getDeclaredField(name);
            Object v = f.get(o);
            return v instanceof Number n ? n.intValue() : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static void onServerMod(ProbeResult probe) {
        try {
            EventBus.publish(new ServerModDetectedEvent(probe));
        } catch (Throwable t) {
            log("发布 ServerModDetectedEvent 失败", t);
        }
    }

    /**
     * 断线只清目录，不回退 generation 水位：同代快照重发不应被订阅者误判为新表。
     * 新会话由 Store 的 generation 单调推进区分，无需把 CAS 水位复位成 -1。
     */
    public static void reset() {
        try {
            DynamicCatalogue.clear();
        } catch (Throwable t) {
            log("动态目录清理失败", t);
        }
        try {
            DynamicCraftHints.clear();
        } catch (Throwable t) {
            log("字符串级索引清理失败", t);
        }
    }

    /** 单点原子比较：旧值等于 gen 视为已认领，否则原子换入 gen 并放行。 */
    private static boolean claim(AtomicLong last, long gen) {
        return last.compareAndExchange(gen, gen) != gen;
    }

    private static String joinedPhase() {
        return phase;
    }

    private static void log(String what, Throwable t) {
        System.err.println("[AltoClef][serverdata] " + what + "：" + t.getClass().getSimpleName()
                + (t.getMessage() == null ? "" : " " + t.getMessage()));
    }
}
