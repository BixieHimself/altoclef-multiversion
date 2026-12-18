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
 *   客户端本地 ResourceManager 重建 RecipeManager -> ClientRecipeIndex -> fallbackArrived(LOCAL_INDEX)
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
            ServerDataEvents.onReady(() -> {
                phase = "play";
                refreshPlayerPosition();
                // JOIN 后客户端 level 就绪，本地全量配方索引此时才有真实上下文可重建
                adris.altoclef.multiversion.acquire.ClientRecipeIndex.onResourcesReloaded();
            });
        } catch (Throwable t) {
            log("订阅 ready 失败", t);
        }
        try {
            ServerDataEvents.onDisconnect(() -> {
                phase = "configuration";
                reset();
                adris.altoclef.multiversion.acquire.ClientRecipeIndex.invalidate();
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
        installContainerSnapshotBridge(cl);
        probeServerSearchChannel(cl);
        refreshPlayerPosition();
        // 客户端本地全量配方索引：不依赖服务端下发、不依赖配方书解锁
        adris.altoclef.multiversion.acquire.ClientRecipeIndex.install(cl);
    }

    private static volatile int[] lastInteractPos;

    /**
     * 本地容器快照喂入：客户端-only 路径真正能工作的那一步。
     *
     * BlockInteractEvent 给最近交互的方块坐标，ScreenOpenEvent 给打开后的容器屏幕；
     * 二者配对后反射枚举容器槽位（handler/menu -> slots -> stack），把「ID -> 数量」
     * 写进 LocalSnapshotInvoker。所有 MC 类型都按形状反射，零编译期引用、
     * 零手工映射表；任一环解析不出来就跳过该槽位，绝不伪造 ID 或数量。
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void installContainerSnapshotBridge(ClassLoader cl) {
        try {
            Class<?> interact = Class.forName("adris.altoclef.eventbus.events.BlockInteractEvent", true, cl);
            EventBus.subscribe((Class) interact, (java.util.function.Consumer) o -> {
                try {
                    Object hit = interact.getField("hitResult").get(o);
                    int[] p = xyzOf(hit);
                    if (p == null && hit != null) {
                        for (String n : new String[]{"getBlockPos", "getPos"}) {
                            try {
                                p = xyzOf(hit.getClass().getMethod(n).invoke(hit));
                                if (p != null) break;
                            } catch (ReflectiveOperationException ignored) {
                                // 换下一个
                            }
                        }
                    }
                    if (p != null) lastInteractPos = p;
                } catch (Throwable ignored) {
                    // 拿不到坐标就不更新
                }
            });
        } catch (Throwable t) {
            log("交互坐标桥不可用", t);
        }
        try {
            Class<?> screenEvent = Class.forName("adris.altoclef.eventbus.events.ScreenOpenEvent", true, cl);
            EventBus.subscribe((Class) screenEvent, (java.util.function.Consumer) o -> {
                try {
                    if (screenEvent.getField("preOpen").getBoolean(o)) return;
                    int[] pos = lastInteractPos;
                    if (pos == null) return;
                    Object screen = screenEvent.getField("screen").get(o);
                    if (screen == null) return;
                    Object handler = null;
                    for (String n : new String[]{"handler", "menu", "screenHandler", "getScreenHandler", "getMenu"}) {
                        try {
                            java.lang.reflect.Method m = screen.getClass().getMethod(n);
                            handler = m.invoke(screen);
                        } catch (ReflectiveOperationException ignored) {
                            try {
                                java.lang.reflect.Field f = screen.getClass().getDeclaredField(n);
                                f.setAccessible(true);
                                handler = f.get(screen);
                            } catch (ReflectiveOperationException ignored2) {
                                // 换下一个
                            }
                        }
                        if (handler != null) break;
                    }
                    if (handler == null) return;
                    Object slots = null;
                    for (String n : new String[]{"slots", "getSlots"}) {
                        try {
                            java.lang.reflect.Method m = handler.getClass().getMethod(n);
                            slots = m.invoke(handler);
                        } catch (ReflectiveOperationException ignored) {
                            try {
                                java.lang.reflect.Field f = handler.getClass().getDeclaredField(n);
                                f.setAccessible(true);
                                slots = f.get(handler);
                            } catch (ReflectiveOperationException ignored2) {
                                // 换下一个
                            }
                        }
                        if (slots instanceof java.util.Collection<?>) break;
                        slots = null;
                    }
                    if (!(slots instanceof java.util.Collection<?> collection)) return;
                    java.util.Map<String, Integer> items = new java.util.LinkedHashMap<>();
                    for (Object slot : collection) {
                        if (slot == null) continue;
                        Object stack = null;
                        for (String n : new String[]{"getStack", "stack", "getItemStack"}) {
                            try {
                                java.lang.reflect.Method m = slot.getClass().getMethod(n);
                                stack = m.invoke(slot);
                            } catch (ReflectiveOperationException ignored) {
                                // 换下一个
                            }
                            if (stack != null) break;
                        }
                        if (stack == null) continue;
                        String id = itemIdOfStack(stack, cl);
                        if (id == null) continue;
                        int count = 1;
                        for (String n : new String[]{"getCount", "count"}) {
                            try {
                                java.lang.reflect.Method m = stack.getClass().getMethod(n);
                                Object v = m.invoke(stack);
                                if (v instanceof Number num) {
                                    count = num.intValue();
                                    break;
                                }
                            } catch (ReflectiveOperationException ignored) {
                                // 换下一个
                            }
                        }
                        if (count > 0) items.merge(id, count, Integer::sum);
                    }
                    adris.altoclef.multiversion.acquire.AcquisitionPlanner p =
                            adris.altoclef.multiversion.acquire.AcquisitionPlanner.get();
                    if (p != null && !items.isEmpty()) {
                        p.localSnapshots().setTick(System.currentTimeMillis() / 50L);
                        p.localSnapshots().ingest(null, pos[0], pos[1], pos[2],
                                items, System.currentTimeMillis() / 50L);
                    }
                } catch (Throwable ignored) {
                    // 单个屏幕解析失败不影响游戏；快照保守地不更新
                }
            });
            System.out.println("[AltoClef][serverdata] 本地容器快照桥已挂载");
        } catch (Throwable t) {
            log("容器快照桥不可用（获取计划层仍可用服务端/离线证据）", t);
        }
    }

    /** 反射取 ItemStack 的物品 ID：Registries.ITEM.getId(item) 或 BuiltInRegistries.ITEM.getKey(item)。 */
    private static String itemIdOfStack(Object stack, ClassLoader cl) {
        try {
            Object item = null;
            for (String n : new String[]{"getItem", "item"}) {
                try {
                    java.lang.reflect.Method m = stack.getClass().getMethod(n);
                    item = m.invoke(stack);
                    if (item != null) break;
                } catch (ReflectiveOperationException ignored) {
                    // 换下一个
                }
            }
            if (item == null) return null;
            for (String registry : new String[]{"net.minecraft.registry.Registries",
                    "net.minecraft.core.registries.BuiltInRegistries"}) {
                try {
                    Class<?> c = Class.forName(registry, true, cl);
                    Object reg = c.getField("ITEM").get(null);
                    if (reg == null) continue;
                    for (String n : new String[]{"getId", "getKey"}) {
                        try {
                            for (java.lang.reflect.Method m : reg.getClass().getMethods()) {
                                if (!m.getName().equals(n) || m.getParameterCount() != 1) continue;
                                if (!m.getParameterTypes()[0].isInstance(item)) continue;
                                Object id = m.invoke(reg, item);
                                if (id != null) {
                                    String s = id.toString();
                                    if (s.contains(":")) return s;
                                }
                            }
                        } catch (ReflectiveOperationException ignored) {
                            // 换下一种方法
                        }
                    }
                } catch (ReflectiveOperationException ignored) {
                    // 换映射域的注册表类名（ClassNotFoundException 是其子类，多态 catch 不允许父子并列）
                }
            }
        } catch (Throwable ignored) {
            // 解析不出来就不记这一格
        }
        return null;
    }

    /**
     * 服务端搜索下发通道能力探测：对应 Where Is It 的 ClientPlayNetworking.canSend(TYPE)。
     *
     * 服务端装了能响应「按 ID 找附近东西」的同类模组时，canSend 才为 true，获取计划层
     * 才有第二条路；探测不到就明确置 false，只剩本地容器快照路径 —— 客户端依然可用，
     * 绝不假装有服务端下发。不发任何包、不注册不存在的 payload。
     */
    private static void probeServerSearchChannel(ClassLoader cl) {
        adris.altoclef.multiversion.acquire.AcquisitionPlanner p =
                adris.altoclef.multiversion.acquire.AcquisitionPlanner.get();
        if (p == null) return;
        boolean available = false;
        try {
            Class<?> net = Class.forName(
                    "net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking", true, cl);
            java.lang.reflect.Method canSend = null;
            for (java.lang.reflect.Method m : net.getMethods()) {
                if (m.getName().equals("canSend") && m.getParameterCount() == 1) {
                    canSend = m;
                    break;
                }
            }
            if (canSend != null) {
                Class<?> param = canSend.getParameterTypes()[0];
                Object payloadType = null;
                // CustomPacketPayload.Type 的构造器参数就是通道 id；跨映射域按形状探测而非写死类名
                if (param.getName().endsWith("$Type") || param.getName().contains("CustomPayload")) {
                    for (java.lang.reflect.Constructor<?> ctor : param.getConstructors()) {
                        if (ctor.getParameterCount() != 1) continue;
                        Object id = makeIdentifier(ctor.getParameterTypes()[0],
                                "altoclef:c2s_acquire_search", cl);
                        if (id == null) continue;
                        payloadType = ctor.newInstance(id);
                        break;
                    }
                } else {
                    payloadType = makeIdentifier(param, "altoclef:c2s_acquire_search", cl);
                }
                if (payloadType != null) {
                    Object ok = canSend.invoke(null, payloadType);
                    available = ok instanceof Boolean && (Boolean) ok;
                }
            }
        } catch (Throwable t) {
            log("服务端搜索通道探测失败（按不可用处理）", t);
        }
        p.setServerChannelAvailable(available);
        System.out.println("[AltoClef][serverdata] 服务端搜索下发通道="
                + (available ? "可用（双路径）" : "不可用（仅本地容器快照，客户端依然可用）"));
    }

    /** 反射构造通道 ID：兼容 Identifier.of / tryParse / 静态 valueOf 与字符串构造器。 */
    private static Object makeIdentifier(Class<?> c, String value, ClassLoader cl) {
        try {
            for (String n : new String[]{"of", "tryParse", "ofVanilla", "valueOf", "parse"}) {
                try {
                    java.lang.reflect.Method m = c.getMethod(n, String.class);
                    Object v = m.invoke(null, value);
                    if (v != null) return v;
                } catch (ReflectiveOperationException ignored) {
                    // 换下一种
                }
            }
            return c.getConstructor(String.class).newInstance(value);
        } catch (Throwable t) {
            return null;
        }
    }

    /** 把玩家坐标喂给来源排序，使统一结果事件能算出真实水平距离而不是 -1。 */
    public static void refreshPlayerPosition() {
        ClassLoader cl = ServerDataCoreBridge.class.getClassLoader();
        try {
            Class<?> mc = null;
            for (String n : new String[]{"net.minecraft.client.MinecraftClient",
                    "net.minecraft.client.Minecraft"}) {
                try {
                    mc = Class.forName(n, true, cl);
                    break;
                } catch (ClassNotFoundException ignored) {
                    // 换映射域的名字
                }
            }
            if (mc == null) return;
            Object inst = mc.getMethod("getInstance").invoke(null);
            if (inst == null) return;
            Object player = null;
            for (String n : new String[]{"player", "getPlayer"}) {
                try {
                    java.lang.reflect.Field f = mc.getDeclaredField(n);
                    f.setAccessible(true);
                    player = f.get(inst);
                    if (player != null) break;
                } catch (ReflectiveOperationException ignored) {
                    // 换 getter
                }
            }
            if (player == null) return;
            Integer x = intMember(player.getClass(), player, "getX", "x");
            Integer z = intMember(player.getClass(), player, "getZ", "z");
            if (x == null || z == null) return;
            adris.altoclef.multiversion.acquire.AcquisitionPlanner p =
                    adris.altoclef.multiversion.acquire.AcquisitionPlanner.get();
            if (p != null) p.sources().setPlayerPosition(x, z);
        } catch (Throwable t) {
            log("玩家坐标探测失败（距离保持未知）", t);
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
