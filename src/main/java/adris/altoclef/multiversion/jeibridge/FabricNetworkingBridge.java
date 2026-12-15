package adris.altoclef.multiversion.jeibridge;

import adris.altoclef.multiversion.serverdata.ServerDataCoreBridge;
import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 网络侧真实实现（不是接口占位）：反射调用 Fabric Networking / Fabric Loader API，
 * 完成三件事：
 *
 *  1) 注册 fabric:recipe_sync（1.21.10+ 的完整配方同步通道）接收器，解码成 RecipeEntry 后
 *     交给 ServerDataEvents.fabricRecipesArrived，这是 1.21.2+ 唯一能拿到可信配方 ID 的路径。
 *  2) 实现"虚拟 JEI 能力垫片"：先读服务端广播过的通道集合，只在广播里确有 jei:* 时才尝试
 *     注册 observe channel；registerGlobalReceiver 返回 false（真实 JEI 已占位）立即降级观察者。
 *     jei:* 六个通道里没有任何配方本体，本类不提供从 JEI 取配方的入口。
 *  3) 反射订阅 ClientPlayConnectionEvents 的 INIT/JOIN/DISCONNECT，驱动探测收敛、事件桥
 *     的阶段切换与断线清理；并反射读 FabricLoader.getAllMods() 判定本地是否装了 JEI。
 *
 * 为什么全反射：工程十节点跨 Yarn（1.21.1~1.21.10）、mojmap（1.21.11）、official（26.x）
 * 三个映射域，同一个 Fabric API 在不同档位的 payload 类型、handler 接口、ResourceLocation
 * 构造方式都不同；源码只认方法名与字符串 channel id，一份字节码在所有节点可编译、可加载。
 * 任何一步反射失败都降级并记日志，绝不阻断启动、不断线、不发作弊 payload。
 *
 * 待实机验证的反射链（在 Runner 上用 -Daltoclef.net.debug=true 打开详细日志）：
 * registerGlobalReceiver 的重载参数形状、PlayPayloadHandler vs ChannelHandler、
 * CustomPacketPayload.Type 的构造方式、Event.register 的接收入口、getReceivedChannels 是否存在。
 */
public final class FabricNetworkingBridge implements JeiNetworkBridge.ReceiverRegistrar,
        JeiNetworkBridge.LocalModProbe, JeiNetworkBridge.PayloadSender {

    /** Fabric API 的配方同步通道（PR #4926，1.21.10+；JEI 亦从此通道取完整配方）。 */
    public static final String CHANNEL_RECIPE_SYNC = "fabric:recipe_sync";
    /** 服务端在 play/configuration 阶段广播已注册通道的原版通道名。 */
    private static final String CHANNEL_REGISTER = "minecraft" + ":register";

    private static final String[] NETWORKING_CLASSES = {
            "net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking",
            "net.fabricmc.fabric.api.networking.v1.PlayerLookup"
    };
    private static final String[] CONNECTION_EVENTS = {
            "net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents"
    };
    private static final String[] ID_CLASSES = {
            "net.minecraft.resources.ResourceLocation",
            "net.minecraft.util.Identifier"
    };
    private static final String[] FABRIC_LOADER = {
            "net.fabricmc.loader.api.FabricLoader"
    };

    private static final boolean DEBUG = Boolean.getBoolean("altoclef.net.debug");

    private final String nodeId;
    private final JeiCapabilityState state;
    private final Set<String> registered = new LinkedHashSet<>();
    private final Set<String> advertised = new LinkedHashSet<>();
    private JeiNetworkBridge bridge;
    private boolean installed;

    public FabricNetworkingBridge(String nodeId, JeiCapabilityState state) {
        this.nodeId = nodeId == null ? "unknown" : nodeId;
        this.state = state == null ? new JeiCapabilityState() : state;
    }

    /** 由分片 AdapterBase 调用一次；所有子步骤独立降级。 */
    public synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        try {
            ServerDataCoreBridge.install();
        } catch (Throwable t) {
            log("核心事件桥安装失败", t);
        }
        collectAdvertised();
        registerLifecycleEvents();
        try {
            registerChannel(CHANNEL_RECIPE_SYNC, "recipe_sync");
        } catch (Throwable t) {
            log("fabric:recipe_sync 注册失败（降级为 vanilla 展示数据）", t);
        }
        try {
            bridge = new JeiNetworkBridge(nodeId, advertised, this, this, this);
            bridge.probeAndRegister();
        } catch (Throwable t) {
            log("JEI 能力探测失败", t);
            ServerDataEvents.jeiProbeFinished(state.fail("JEI 探测异常(" + t.getClass().getSimpleName() + ")"));
        }
        System.out.println("[AltoClef][net] node=" + nodeId + " 已注册通道=" + registered
                + " 广播通道数=" + advertised.size());
    }

    public JeiNetworkBridge bridge() {
        return bridge;
    }

    // ------------------------------------------------------------------
    // ReceiverRegistrar：真实 registerGlobalReceiver / unregisterGlobalReceiver
    // ------------------------------------------------------------------

    @Override
    public boolean register(String channel) {
        if (channel == null || channel.isEmpty()) {
            return false;
        }
        Class<?> net = firstClass(NETWORKING_CLASSES);
        if (net == null) {
            log("找不到 Fabric Networking 类，无法注册 " + channel, null);
            return false;
        }
        try {
            Object result = invokeRegister(net, channel, handlerFor(channel));
            boolean ok = !(result instanceof Boolean) || (Boolean) result;
            if (ok) {
                registered.add(channel);
            } else {
                debug(channel + " 已有 receiver（真实 JEI 或其它 mod 先注册），降级观察者");
            }
            return ok;
        } catch (Throwable t) {
            log("register " + channel + " 失败", t);
            return false;
        }
    }

    @Override
    public void unregister(String channel) {
        if (!registered.remove(channel)) {
            return;
        }
        Class<?> net = firstClass(NETWORKING_CLASSES);
        if (net == null) {
            return;
        }
        try {
            Object id = idOf(channel);
            for (Method m : net.getMethods()) {
                if (m.getName().equals("unregisterGlobalReceiver") && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].isInstance(id)) {
                    m.invoke(null, id);
                    return;
                }
            }
        } catch (Throwable t) {
            debug("unregister " + channel + " 失败：" + t.getClass().getSimpleName());
        }
    }

    /** 注册单个通道并记诊断标签；注册失败只降级，不抛到初始化线程。 */
    private void registerChannel(String channel, String tag) {
        boolean ok = register(channel);
        debug(tag + " -> " + channel + (ok ? " 已占位" : " 未占位（观察者/API 缺失）"));
    }

    /** 找到 registerGlobalReceiver 的可用重载，按参数形状构造 channel id 与 handler 代理。 */
    private Object invokeRegister(Class<?> net, String channel, InvocationHandler handler) throws Exception {
        Object id = idOf(channel);
        for (Method m : net.getMethods()) {
            if (!m.getName().equals("registerGlobalReceiver") || m.getParameterCount() != 2) {
                continue;
            }
            Class<?>[] p = m.getParameterTypes();
            if (!p[1].isInterface()) {
                continue;
            }
            Object first = firstArgument(p[0], id);
            if (first == null) {
                continue;
            }
            Object proxy = Proxy.newProxyInstance(p[1].getClassLoader(), new Class<?>[]{p[1]}, handler);
            return m.invoke(null, first, proxy);
        }
        throw new IllegalStateException("ClientPlayNetworking 无可用 registerGlobalReceiver 重载");
    }

    /** 1.21.2+ 需要 CustomPacketPayload.Type<T> 包装，旧版直接收 Identifier。 */
    private static Object firstArgument(Class<?> wanted, Object id) throws Exception {
        if (wanted.isInstance(id)) {
            return id;
        }
        if (wanted.getName().contains("Type") || wanted.getName().contains("PayloadType")) {
            try {
                return wanted.getConstructor(id.getClass()).newInstance(id);
            } catch (NoSuchMethodException ignored) {
                for (java.lang.reflect.Constructor<?> c : wanted.getConstructors()) {
                    if (c.getParameterCount() == 1 && c.getParameterTypes()[0].isInstance(id)) {
                        return c.newInstance(id);
                    }
                }
            }
        }
        return null;
    }

    /** 跨映射域构造 ResourceLocation / Identifier。 */
    private static Object idOf(String channel) throws Exception {
        Class<?> c = firstClass(ID_CLASSES);
        if (c == null) {
            throw new IllegalStateException("找不到 ResourceLocation/Identifier 类");
        }
        for (String m : new String[]{"parse", "of", "tryParse", "tryBuild"}) {
            try {
                Method mm = c.getMethod(m, String.class);
                Object v = mm.invoke(null, channel);
                if (v != null) {
                    return v;
                }
            } catch (NoSuchMethodException ignored) {
                // 试下一个
            }
        }
        try {
            return c.getConstructor(String.class).newInstance(channel);
        } catch (NoSuchMethodException ignored) {
            for (java.lang.reflect.Constructor<?> ctor : c.getConstructors()) {
                if (ctor.getParameterCount() == 2 && ctor.getParameterTypes()[0] == String.class
                        && ctor.getParameterTypes()[1] == String.class) {
                    String[] parts = channel.split(":", 2);
                    return ctor.newInstance(parts[0], parts.length > 1 ? parts[1] : "");
                }
            }
        }
        throw new IllegalStateException(c.getName() + " 无可用 id 构造方式");
    }

    /** 接收回调：只解析目标通道，不 cancel、不抢占、不回发作弊包。 */
    private InvocationHandler handlerFor(String channel) {
        return (proxy, method, args) -> {
            if (!"receive".equals(method.getName()) && !"handle".equals(method.getName())
                    && !"onPayload".equals(method.getName())) {
                return defaultValue(method.getReturnType());
            }
            Object payload = args == null || args.length == 0 ? null : args[0];
            try {
                if (CHANNEL_RECIPE_SYNC.equals(channel)) {
                    ServerDataEvents.fabricRecipesArrived(decodeRecipes(payload));
                } else if (JeiProtocol.CHANNEL_CHEAT_PERMISSION.equals(channel)) {
                    ServerDataEvents.cheatPermission(readBoolean(payload));
                } else if (JeiProtocol.CHANNEL_RECIPE_TRANSFER.equals(channel)) {
                    debug("观察 jei:recipe_transfer（不转发、不发作弊包）");
                } else if (CHANNEL_REGISTER.equals(channel)) {
                    collectAdvertisedFrom(payload);
                }
            } catch (Throwable t) {
                log("处理 " + channel + " payload 失败（保留上一代）", t);
            }
            return defaultValue(method.getReturnType());
        };
    }

    // ------------------------------------------------------------------
    // 服务端广播 / 本地 mod 容器
    // ------------------------------------------------------------------

    private void collectAdvertised() {
        Class<?> net = firstClass(NETWORKING_CLASSES);
        if (net == null) {
            return;
        }
        for (String m : new String[]{"getReceivedChannels", "getGlobalReceivers", "getSendableChannels"}) {
            try {
                Method mm = net.getMethod(m);
                Object v = mm.invoke(null);
                if (v instanceof Iterable<?> it) {
                    for (Object o : it) {
                        if (o != null) {
                            advertised.add(String.valueOf(o));
                        }
                    }
                }
                break;
            } catch (NoSuchMethodException ignored) {
                // 试下一个
            } catch (Throwable t) {
                debug("读广播通道 " + m + " 失败：" + t.getClass().getSimpleName());
            }
        }
        try {
            registerChannel(CHANNEL_REGISTER, "register-broadcast");
        } catch (Throwable t) {
            debug("minecraft:register 观察注册未成功：" + t.getClass().getSimpleName());
        }
    }

    private void collectAdvertisedFrom(Object payload) {
        try {
            Object v = call(payload, "channels", "getChannels", "ids");
            if (v instanceof Iterable<?> it) {
                for (Object o : it) {
                    if (o != null) {
                        advertised.add(String.valueOf(o));
                    }
                }
            } else if (v != null && v.getClass().isArray()) {
                int n = java.lang.reflect.Array.getLength(v);
                for (int i = 0; i < n; i++) {
                    Object o = java.lang.reflect.Array.get(v, i);
                    if (o != null) advertised.add(String.valueOf(o));
                }
            } else if (v instanceof java.util.Map<?, ?> map) {
                for (Object o : map.keySet()) {
                    if (o != null) advertised.add(String.valueOf(o));
                }
            } else if (payload != null) {
                // 旧实现用 String.valueOf(payload) 正则切分 toString() 猜 channel 名，
                // 会把不可信名字写进 advertised 并污染「服务端确有 JEI」判定。
                // 现在只记一条可观测日志并忽略，不把猜测当事实。
                debug("广播 payload 不是可结构化解析的通道集合（"
                        + payload.getClass().getName() + "），忽略；不以 toString 猜测 channel");
            }
            if (bridge != null && !advertised.isEmpty()) {
                bridge.probeAndRegister();
            }
        } catch (Throwable t) {
            debug("解析广播失败：" + t.getClass().getSimpleName());
        }
    }

    @Override
    public boolean present(String modId) {
        if (modId == null) {
            return false;
        }
        Class<?> c = firstClass(FABRIC_LOADER);
        if (c == null) {
            return false;
        }
        try {
            Object loader = c.getMethod("getInstance").invoke(null);
            Object mods = call(loader, "getAllMods", "getAllModsAsList");
            if (mods instanceof Iterable<?> it) {
                for (Object container : it) {
                    Object meta = call(container, "getMetadata");
                    Object id = call(meta, "getId");
                    if (modId.equals(String.valueOf(id))) {
                        return true;
                    }
                }
            }
        } catch (Throwable t) {
            debug("读本地 mod 容器失败：" + t.getClass().getSimpleName());
        }
        return false;
    }

    @Override
    public boolean send(String channel, byte[] payload) {
        // 设计性拒绝：本桥接不构造 CustomPacketPayload、不主动发包，恒返回 false。
        // PayloadSender 仅作预留契约；任何调用方必须在调用前就按 false 处理，不得留不可达分支。
        if (channel == null || !state.maySend()) {
            return false;
        }
        Class<?> net = firstClass(NETWORKING_CLASSES);
        if (net == null) {
            return false;
        }
        try {
            Object id = idOf(channel);
            for (Method m : net.getMethods()) {
                if (m.getName().equals("canSend") && m.getParameterCount() >= 1
                        && m.getParameterTypes()[0].isInstance(id)) {
                    Object ok = m.invoke(null, firstArgOnly(m, id));
                    if (ok instanceof Boolean && !((Boolean) ok)) {
                        return false;
                    }
                    break;
                }
            }
            debug("send 通道 " + channel + " 被设计性拒绝：本桥接不构造 payload、不发包");
            return false;
        } catch (Throwable t) {
            debug("send " + channel + " 失败：" + t.getClass().getSimpleName());
            return false;
        }
    }

    private static Object[] firstArgOnly(Method m, Object id) {
        Object[] a = new Object[m.getParameterCount()];
        a[0] = id;
        return a;
    }

    // ------------------------------------------------------------------
    // vanilla 配方输入源（纯反射，零 MC 编译期类型）
    // ------------------------------------------------------------------

    private static Object noArgReflect(Object target, String... names) {
        if (target == null) return null;
        for (String n : names) {
            try {
                java.lang.reflect.Method m = target.getClass().getMethod(n);
                m.setAccessible(true);
                Object v = m.invoke(target);
                if (v != null) return v;
            } catch (Throwable ignored) {
                // 下一候选
            }
        }
        return null;
    }

    /** JOIN 后从客户端连接反射取配方容器；任何一步缺失都只降级，不影响在线 fabric:recipe_sync 路径。 */
    private void pullVanillaRecipes() {
        try {
            Class<?> mc = firstClass("net.minecraft.client.MinecraftClient",
                    "net.minecraft.client.Minecraft");
            if (mc == null) return;
            java.lang.reflect.Method gi = mc.getMethod("getInstance");
            gi.setAccessible(true);
            Object client = gi.invoke(null);
            Object conn = noArgReflect(client, "getNetworkHandler", "getConnection",
                    "getClientPlayNetworkHandler", "getPacketListener");
            Object recipes = noArgReflect(conn, "getRecipeManager", "getRecipes", "getRecipeBook");
            if (recipes == null) recipes = noArgReflect(client, "getRecipeManager", "getRecipeBook");
            if (recipes != null) {
                ServerDataEvents.recipesArrived(recipes);
                debug("vanilla 配方容器已提交（" + recipes.getClass().getName() + "）");
            } else {
                debug("客户端未暴露配方容器，vanilla 路径降级；fabric:recipe_sync 与离线保底仍可用");
            }
        } catch (Throwable t) {
            debug("拉取 vanilla 配方容器失败：" + t.getClass().getSimpleName());
        }
    }

    // ------------------------------------------------------------------
    // 生命周期事件（反射 Event.register + 接口代理）
    // ------------------------------------------------------------------

    private void registerLifecycleEvents() {
        Class<?> ce = firstClass(CONNECTION_EVENTS);
        if (ce == null) {
            log("找不到 ClientPlayConnectionEvents，生命周期改由 mixin 兜底（require=0）", null);
            return;
        }
        registerEvent(ce, "INIT", () -> {
            collectAdvertised();
            if (bridge != null) {
                bridge.probeAndRegister();
            }
        });
        registerEvent(ce, "JOIN", () -> {
            ServerDataEvents.joined();
            // vanilla 下发包路径没有 mixin 注入点：JOIN 后从客户端网络处理器反射取
            // RecipeManager / 展示数据并交给 ServerDataEvents.recipesArrived，
            // 补上 RecipeSnapshotBuilder.fromVanillaPacket 的真实输入（失败只降级）。
            pullVanillaRecipes();
            ServerDataEvents.registryReady();
        });
        registerEvent(ce, "DISCONNECT", () -> {
            if (bridge != null) {
                bridge.disconnect();
            }
            ServerDataCoreBridge.reset();
            ServerDataEvents.disconnect();
        });
    }

    private void registerEvent(Class<?> events, String field, Runnable action) {
        try {
            java.lang.reflect.Field f = events.getField(field);
            Object event = f.get(null);
            Method register = null;
            for (Method m : event.getClass().getMethods()) {
                if (m.getName().equals("register") && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].isInterface()) {
                    register = m;
                    break;
                }
            }
            if (register == null) {
                return;
            }
            Class<?> listener = register.getParameterTypes()[0];
            Object proxy = Proxy.newProxyInstance(listener.getClassLoader(), new Class<?>[]{listener},
                    (p, m, a) -> {
                        try {
                            action.run();
                        } catch (Throwable t) {
                            log(field + " 回调失败", t);
                        }
                        return defaultValue(m.getReturnType());
                    });
            register.invoke(event, proxy);
            debug("已订阅 ClientPlayConnectionEvents." + field + " -> " + listener.getName());
        } catch (Throwable t) {
            debug("订阅 " + field + " 失败：" + t.getClass().getSimpleName());
        }
    }

    // ------------------------------------------------------------------
    // payload 解码：fabric:recipe_sync -> 只含 JDK 类型的 RecipeEntry
    // ------------------------------------------------------------------

    private static List<RecipeEntry> decodeRecipes(Object payload) {
        List<RecipeEntry> out = new ArrayList<>();
        if (payload == null) {
            return out;
        }
        try {
            Object rows = call(payload, "recipes", "entries", "getRecipes");
            if (!(rows instanceof Iterable<?> it)) {
                return out;
            }
            for (Object row : it) {
                RecipeEntry e = toEntry(row);
                if (e != null && e.hasId()) {
                    out.add(e);
                }
            }
        } catch (Throwable t) {
            log("fabric:recipe_sync 解码失败（保留上一代）", t);
        }
        return List.copyOf(out);
    }

    private static RecipeEntry toEntry(Object row) {
        if (row == null) {
            return null;
        }
        String id = str(row, "id", "key", "getKey");
        if (id == null || id.isEmpty()) {
            return null;
        }
        if (!id.contains(":")) {
            id = "minecraft:" + id;
        }
        String type = str(row, "type", "getType");
        Object result = call(row, "result", "getResult", "output");
        String outputId = result == null ? null : str(result, "id", "item", "getItem");
        int count = 1;
        if (result != null) {
            Object c = call(result, "count", "getCount");
            if (c instanceof Number n) {
                count = Math.max(1, n.intValue());
            }
        }
        List<String> ingredients = new ArrayList<>();
        Object ings = call(row, "ingredients", "getIngredients");
        if (ings instanceof Iterable<?> it) {
            for (Object ing : it) {
                String iid = ing instanceof String s ? s : str(ing, "id", "item", "tag");
                if (iid != null && !iid.isEmpty()) {
                    ingredients.add(iid.startsWith("#") || iid.contains(":") ? iid : "minecraft:" + iid);
                }
            }
        }
        return new RecipeEntry(id, null, type == null ? "unknown" : type, List.copyOf(ingredients),
                outputId, count, "", List.of());
    }

    private static boolean readBoolean(Object payload) {
        Object v = call(payload, "hasPermission", "granted", "allowed", "getPermission");
        return v instanceof Boolean b ? b : false;
    }

    // ------------------------------------------------------------------
    // 反射小工具
    // ------------------------------------------------------------------

    private static Class<?> firstClass(String... names) {
        for (String n : names) {
            try {
                return Class.forName(n);
            } catch (Throwable ignored) {
                // 试下一个候选
            }
        }
        return null;
    }

    private static Object call(Object o, String... names) {
        if (o == null) {
            return null;
        }
        for (String n : names) {
            try {
                return o.getClass().getMethod(n).invoke(o);
            } catch (ReflectiveOperationException ignored) {
                // 试下一个
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static String str(Object o, String... names) {
        Object v = call(o, names);
        return v == null ? null : String.valueOf(v);
    }

    private static Object defaultValue(Class<?> t) {
        if (!t.isPrimitive()) {
            return null;
        }
        if (t == boolean.class) {
            return false;
        }
        if (t == void.class) {
            return null;
        }
        if (t == int.class) {
            return 0;
        }
        if (t == long.class) {
            return 0L;
        }
        return null;
    }

    private static void debug(String s) {
        if (DEBUG) {
            System.out.println("[AltoClef][net] " + s);
        }
    }

    private static void log(String what, Throwable t) {
        System.err.println("[AltoClef][net] " + what + (t == null ? "" : "：" + t.getClass().getSimpleName()
                + (t.getMessage() == null ? "" : " " + t.getMessage())));
    }
}
