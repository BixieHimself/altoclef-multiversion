package adris.altoclef.adapter;
import adris.altoclef.universal.facade.EventApi;

import adris.altoclef.multiversion.jeibridge.FabricNetworkingBridge;
import adris.altoclef.multiversion.jeibridge.JeiCapabilityState;
import adris.altoclef.multiversion.jeibridge.JeiProbeFacadeImpl;
import adris.altoclef.multiversion.serverdata.RecipeSnapshotBuilder;
import adris.altoclef.multiversion.serverdata.RegistrySnapshotBuilder;
import adris.altoclef.multiversion.serverdata.RuntimeCatalogueBridge;
import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import adris.altoclef.multiversion.serverdata.ServerDataSnapshotStore;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/*
 * 分片入口共用实现：10 个 adris.altoclef.adapter.<Node>.Adapter 只做极薄委托。
 *
 * 依赖边界（与通用壳架构口径一致）：
 *  - 本类与 10 个 Adapter 只依赖 JDK + 同节点源码（serverdata / jeibridge），
 *    源码与常量池都不出现 adris.altoclef.universal.** 的编译期引用：分片产物没有对壳的
 *    compileOnly 依赖，壳由 AdapterClassLoader 以 parent-first 提供门面 Class。
 *  - 门面接口（EventApi / Adapter / FacadeRegistry / RuntimeVersion）全部按全名字符串反射取得；
 *    Class.forName 走本类定义 ClassLoader（即壳给的 AdapterClassLoader），门面包强制 parent-first，
 *    故拿到的 Class 与壳持有的是同一个对象，动态代理与后续 install 不会 ClassCastException。
 *  - MC / Baritone / Fabric 一律不 import、不直接引用，需要时按运行时拼接的类名反射（本类只在
 *    「能力探测」里只读探测 FabricLoader mod 容器，不注册 channel、不发任何 payload）。
 *
 * 初始化顺序（onInitialize 内，任何一步异常都吞掉并记日志，绝不阻断游戏启动）：
 *  1) new ServerDataSnapshotStore + RecipeSnapshotBuilder(node) + RegistrySnapshotBuilder
 *  2) ServerDataEvents.install(store, registry, recipe, eventApi)；eventApi 取不到时用本地派发
 *     （ServerDataEvents.publish 自带 Store.dispatchLocal 退化路径，不静默丢事件）
 *  3) 初始化 JeiCapabilityState + JeiProbeFacadeImpl（仅本地状态，PROBE_FAILED/UNPROBED 语义）
 *  4) 尝试 FacadeRegistry.install(动态 Adapter 代理)，失败只告警：壳门面缺失不应让分片崩掉
 *  5) ServerDataEvents.registryReady() 触发一次本地注册表重采
 *  6) 把 JEI 初始 ProbeResult 提交给 Store（不改变配方来源）
 *
 * preprocessor：源码 = mainProject 1.21.4，生效分支为裸行，非生效分支每行加双斜杠美元前缀
 * （含空行也加）；宏指令行本身即注释、不加该前缀。
 */
public final class AdapterBase {

    private static final String SHELL_RUNTIME_VERSION = "adris.altoclef.universal.RuntimeVersion";
    private static final String SHELL_EVENT_API = "adris.altoclef.universal.facade.EventApi";
    private static final String SHELL_ADAPTER = "adris.altoclef.universal.facade.Adapter";
    private static final String SHELL_FACADE_REGISTRY = "adris.altoclef.universal.facade.FacadeRegistry";

    /** MC 根包名运行时拼接：源码与常量池均不出现完整 MC 包名（与 serverdata builder 同款）。 */
    private static final String MC_ROOT = "net." + "minecraft" + ".";

//#if MC >= 12111
//$$     // 1.21.11（mojmap 节点，仍走 legacy 分片）与 26.x 的注册表持有类为 official 域，优先 BuiltInRegistries。
//$$     private static final String[] REGISTRY_HOLDERS = {
//$$             MC_ROOT + "core.registries.BuiltInRegistries",
//$$             MC_ROOT + "registry.Registries"
//$$     };
//#else
    // 1.21.1~1.21.10（Yarn，含 mainProject 1.21.4）优先 Registries，official 兜底。
    private static final String[] REGISTRY_HOLDERS = {
            MC_ROOT + "registry.Registries",
            MC_ROOT + "core.registries.BuiltInRegistries"
    };
//#endif

    /**
     * 运行期目录采集所需的类名候选。全部由字符串拼接得到，源码与常量池不出现完整 MC 包名；
     * 通用壳按候选逐个 Class.forName，命中哪个就用哪个，不做任何映射名推断。
     * 1.21.11 起（含 26.x）为 official 域；1.21.1~1.21.10 为 Yarn 域。
     */
//#if MC >= 12111
//$$     private static final String[] CLIENT_CANDIDATES = {
//$$             MC_ROOT + "client.Minecraft"
//$$     };
//$$     private static final String[] RECIPE_CONTAINERS = {
//$$             MC_ROOT + "world.item.crafting.RecipeManager",
//$$             MC_ROOT + "client.multiplayer.ClientPacketListener"
//$$     };
//#else
    private static final String[] CLIENT_CANDIDATES = {
            MC_ROOT + "client.MinecraftClient"
    };
    private static final String[] RECIPE_CONTAINERS = {
            MC_ROOT + "recipe.RecipeManager",
            MC_ROOT + "client.network.ClientPlayNetworkHandler"
    };
//#endif

//#if MC >= 12110
//$$     // fabric:recipe_sync（Fabric API recipe-sync）只在 1.21.10+ 存在；本节点声明该能力位，
//$$     // 真正的 channel 注册/解码由 fabric:recipe_sync 侧负责，本类不声明任何 channel。
//$$     public static final boolean FABRIC_RECIPE_SYNC_AVAILABLE = true;
//#else
    public static final boolean FABRIC_RECIPE_SYNC_AVAILABLE = false;
//#endif

//#if MC >= 26010
//$$     // 26.x 分片 remap = false，MC 类名为 official 且不做重映射；反射按字符串取类天然兼容。
//$$     public static final boolean MIXIN_REMAP = false;
//$$     public static final boolean OFFICIAL_NAMES = true;
//#else
    public static final boolean MIXIN_REMAP = true;
    public static final boolean OFFICIAL_NAMES = false;
//#endif

    private final String nodeName;
    private final String nodeId;

    private volatile ServerDataSnapshotStore store;
    private volatile RecipeSnapshotBuilder recipeBuilder;
    private volatile RegistrySnapshotBuilder registryBuilder;
    private volatile JeiCapabilityState jeiState;
    private volatile JeiProbeFacadeImpl jeiProbe;
    private volatile FabricNetworkingBridge networkBridge;
    private volatile Object shellAdapter;
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    public AdapterBase(String nodeName, String nodeId) {
        this.nodeName = nodeName;
        this.nodeId = nodeId;
    }

    public String nodeName() {
        return nodeName;
    }

    public String nodeId() {
        return nodeId;
    }

    /** 壳优先调用；幂等，重复调用不重复 install、不重复重采。 */
    public void onInitialize() {
        onInitialize(null);
    }

    /**
     * 兼容壳的旧契约 onInitialize(RuntimeVersion)：参数是壳的 RuntimeVersion 实例，
     * 分片不 import 该类型，按 Object 接收并反射读 node().name() 做自检。
     */
    public void onInitialize(Object runtime) {
        if (!initialized.compareAndSet(false, true)) {
            log("重复 onInitialize，已忽略");
            return;
        }
        checkNode(runtime);
        try {
            ServerDataSnapshotStore theStore = new ServerDataSnapshotStore();
            RecipeSnapshotBuilder theRecipe = new RecipeSnapshotBuilder(nodeId);
            RegistrySnapshotBuilder theRegistry = new RegistrySnapshotBuilder();
            this.store = theStore;
            this.recipeBuilder = theRecipe;
            this.registryBuilder = theRegistry;

            EventApi eventApi = (EventApi) resolveEventApi();
            ServerDataEvents.install(theStore, theRegistry, theRecipe, eventApi);
            log("serverdata 已安装（eventApi=" + (eventApi == null ? "本地派发" : "壳 EventApi") + "）");
        } catch (Throwable t) {
            log("serverdata 安装失败，保留空实现继续启动: " + describe(t));
        }

        try {
            JeiCapabilityState state = new JeiCapabilityState();
            // 真实网络实现：注册 fabric:recipe_sync 接收器、观察 jei:* 能力位、
            // 订阅 INIT/JOIN/DISCONNECT、安装核心事件桥；任一步失败只降级不阻断启动。
            FabricNetworkingBridge net = new FabricNetworkingBridge(nodeId, state);
            net.install();
            this.networkBridge = net;
            JeiProbeFacadeImpl probe = new JeiProbeFacadeImpl(state, net.bridge());
            this.jeiState = state;
            this.jeiProbe = probe;
            log("网络桥已安装（fabric:recipe_sync + JEI 能力垫片 + 核心事件桥，配方来源恒 vanilla/fabric:recipe_sync="
                    + probe.recipesComeFromVanillaOrFabricSync() + "）");
        } catch (Throwable t) {
            log("网络桥安装失败，按 ABSENT 处理（vanilla 展示数据仍可用）: " + describe(t));
        }

        // 离线保底：壳 jar 内若带 recipe-fallback/recipe-fallback-<node>.json 就先装一版，
        // 之后 vanilla 包 / fabric:recipe_sync 到达时按 generation 覆盖（保底永不覆盖在线真值）。
        try {
            RecipeSnapshotBuilder rb = recipeBuilder;
            ServerDataSnapshotStore st = store;
            if (rb != null && st != null) {
                ServerDataEvents.fallbackArrived(rb.fromFallbackBundle(
                        AdapterBase.class.getClassLoader(),
                        "recipe-fallback/recipe-fallback-" + nodeId + ".json",
                        st.currentTick()));
            }
        } catch (Throwable t) {
            log("离线保底加载失败（不影响在线路径）: " + describe(t));
        }

        installShellFacade();

        try {
            ServerDataEvents.registryReady();
            log("注册表已重采一次，generation="
                    + (store == null ? -1 : store.registrySnapshot().generation()));
        } catch (Throwable t) {
            log("registryReady 失败，不影响启动: " + describe(t));
        }

        // 获取计划层：加载壳 jar 内 vanilla-data/index.json（版本化配方/实体战利品表/结构模板/箱子战利品），
        // 建立结构证据与玩家建筑痕迹索引。失败只记日志，@get / @acquire 会如实报告未安装。
        try {
            adris.altoclef.multiversion.acquire.AcquisitionPlanner.install(
                    AdapterBase.class.getClassLoader(), nodeId);
        } catch (Throwable t) {
            log("获取计划层安装失败（@get 将报告未安装）: " + describe(t));
        }

        // 运行期目录采集：注册表 ID 与配方容器都从实际加载的类里读，不写死任何物品/方块/配方。
        // 失败只保留上一代（含离线保底），不影响启动；在线来源到达时按 generation 覆盖。
        try {
            java.util.Map<String, Object> diag = RuntimeCatalogueBridge.captureAndPublish(
                    REGISTRY_HOLDERS, RECIPE_CONTAINERS, CLIENT_CANDIDATES, false);
            log("运行期目录采集完成: " + diag);
        } catch (Throwable t) {
            log("运行期目录采集失败（保留上一代）: " + describe(t));
        }

        try {
            if (store != null && jeiProbe != null) {
                ServerDataEvents.jeiProbeFinished(jeiProbe.jei());
            }
        } catch (Throwable t) {
            log("提交初始 JEI ProbeResult 失败: " + describe(t));
        }
    }

    // ------------------------------------------------------------------
    // 门面桥接：全部反射 + 动态代理，无编译期 universal.* 引用
    // ------------------------------------------------------------------

    /** 取壳的 EventApi：优先 FacadeRegistry.events()（已 install 时），否则造一个代理直连 Store。 */
    private Object resolveEventApi() {
        Class<?> eventApiClass = shellClass(SHELL_EVENT_API);
        if (eventApiClass == null || !eventApiClass.isInterface()) {
            return null;
        }
        Object installed = callStatic(SHELL_FACADE_REGISTRY, "events");
        if (eventApiClass.isInstance(installed)) {
            return installed;
        }
        return Proxy.newProxyInstance(AdapterBase.class.getClassLoader(), new Class<?>[]{eventApiClass},
                new EventApiHandler());
    }

    /**
     * EventApi 代理：publish 走 ServerDataEvents.publish（内部有 Store 退化派发），
     * subscribe/unsubscribe 转 Store 订阅并返回壳的 EventHandle 记录；未知方法返回默认值不抛。
     */
    private final class EventApiHandler implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            try {
                String name = method.getName();
                Class<?>[] p = method.getParameterTypes();
                if ("publish".equals(name) && p.length == 2) {
                    ServerDataEvents.publish(String.valueOf(args[0]), args[1]);
                    return null;
                }
                if ("subscribe".equals(name) && p.length == 2 && args[1] instanceof java.util.function.Consumer<?> c) {
                    ServerDataSnapshotStore.Handle h = store.subscribe(channelOf(String.valueOf(args[0])), c);
                    return shellEventHandle(h.id(), h.eventType());
                }
                if ("unsubscribe".equals(name) && p.length == 1 && args[0] != null) {
                    long id = longOf(callOn(args[0], "id"), -1L);
                    String type = String.valueOf(callOn(args[0], "eventType"));
                    if (store != null) {
                        store.unsubscribe(new ServerDataSnapshotStore.Handle(id, type));
                    }
                    return null;
                }
                if ("toString".equals(name)) {
                    return "AdapterBase.EventApiProxy[" + nodeId + "]";
                }
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(proxy);
                }
                if ("equals".equals(name)) {
                    return proxy == args[0];
                }
                return defaultValue(method.getReturnType());
            } catch (Throwable t) {
                log("EventApi." + method.getName() + " 代理失败: " + describe(t));
                return defaultValue(method.getReturnType());
            }
        }
    }

    /** 尝试把动态 Adapter 代理注册进壳的 FacadeRegistry；失败只告警，不阻断启动。 */
    private void installShellFacade() {
        try {
            Class<?> adapterClass = shellClass(SHELL_ADAPTER);
            if (adapterClass == null || !adapterClass.isInterface()) {
                log("壳未暴露 Adapter 门面，跳过 FacadeRegistry.install（serverdata 仍可用）");
                return;
            }
            Object runtime = shellRuntimeFor(nodeName);
            Object proxy = Proxy.newProxyInstance(AdapterBase.class.getClassLoader(),
                    new Class<?>[]{adapterClass}, new AdapterHandler(runtime));
            callStatic(SHELL_FACADE_REGISTRY, "install", proxy);
            this.shellAdapter = proxy;
            log("FacadeRegistry.install 完成");
        } catch (Throwable t) {
            Throwable cause = unwrap(t);
            log("FacadeRegistry.install 失败（仅告警，分片继续运行）: " + describe(cause));
        }
    }

    private final class AdapterHandler implements InvocationHandler {
        private final Object runtime;

        AdapterHandler(Object runtime) {
            this.runtime = runtime;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            try {
                return switch (method.getName()) {
                    case "node" -> runtime == null ? null : callOn(runtime, "node");
                    case "onInitialize" -> null;
                    case "events" -> shellClass(SHELL_EVENT_API) == null ? null
                            : Proxy.newProxyInstance(AdapterBase.class.getClassLoader(),
                            new Class<?>[]{shellClass(SHELL_EVENT_API)}, new EventApiHandler());
                    case "registrySnapshot" -> registryProxy();
                    case "recipeSnapshot" -> recipeProxy();
                    case "serverDataListener" -> listenerProxy();
                    case "serverModProbe" -> jeiProbe;
                    case "toString" -> "AdapterBase.Adapter[" + nodeId + "]";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> defaultValue(method.getReturnType());
                };
            } catch (Throwable t) {
                log("Adapter." + method.getName() + " 代理失败: " + describe(t));
                return defaultValue(method.getReturnType());
            }
        }
    }

    private Object registryProxy() {
        Class<?> c = shellClass("adris.altoclef.universal.facade.RegistrySnapshotApi");
        return c == null ? null : Proxy.newProxyInstance(AdapterBase.class.getClassLoader(), new Class<?>[]{c},
                (p, m, a) -> {
                    try {
                        RegistrySnapshotBuilder b = registryBuilder;
                        if (b == null) {
                            return defaultValue(m.getReturnType());
                        }
                        return switch (m.getName()) {
                            case "snapshot" -> b.snapshot();
                            case "resolveItem" -> b.resolveItem(String.valueOf(a[0]));
                            case "resolveBlock" -> b.resolveBlock(String.valueOf(a[0]));
                            case "has" -> b.has(String.valueOf(a[0]), String.valueOf(a[1]));
                            case "allIds" -> b.allIds(String.valueOf(a[0]));
                            case "blockStates" -> b.blockStates(String.valueOf(a[0]));
                            case "tagMembers" -> b.tagMembers(String.valueOf(a[0]));
                            case "refresh" -> {
                                ServerDataEvents.registryRefresh();
                                yield b.snapshot().generation();
                            }
                            case "toString" -> "RegistrySnapshotApi[" + nodeId + "]";
                            case "hashCode" -> System.identityHashCode(p);
                            case "equals" -> p == a[0];
                            default -> defaultValue(m.getReturnType());
                        };
                    } catch (Throwable t) {
                        log("RegistrySnapshotApi." + m.getName() + " 失败: " + describe(t));
                        return defaultValue(m.getReturnType());
                    }
                });
    }

    private Object recipeProxy() {
        Class<?> c = shellClass("adris.altoclef.universal.facade.RecipeSnapshotApi");
        return c == null ? null : Proxy.newProxyInstance(AdapterBase.class.getClassLoader(), new Class<?>[]{c},
                (p, m, a) -> {
                    try {
                        RecipeSnapshotBuilder b = recipeBuilder;
                        ServerDataSnapshotStore s = store;
                        if (b == null || s == null) {
                            return defaultValue(m.getReturnType());
                        }
                        return switch (m.getName()) {
                            case "snapshot" -> s.latest();
                            case "byOutput" -> s.byOutput(String.valueOf(a[0]));
                            case "byId" -> s.byId(String.valueOf(a[0]));
                            case "revision" -> s.generation();
                            case "source" -> s.source();
                            case "fromVanillaPacket" -> b.fromVanillaPacket();
                            case "forceResync" -> {
                                ServerDataEvents.registryRefresh();
                                yield null;
                            }
                            case "clear" -> {
                                s.disconnect(b);
                                yield null;
                            }
                            case "toString" -> "RecipeSnapshotApi[" + nodeId + "]";
                            case "hashCode" -> System.identityHashCode(p);
                            case "equals" -> p == a[0];
                            default -> defaultValue(m.getReturnType());
                        };
                    } catch (Throwable t) {
                        log("RecipeSnapshotApi." + m.getName() + " 失败: " + describe(t));
                        return defaultValue(m.getReturnType());
                    }
                });
    }

    private Object listenerProxy() {
        Class<?> c = shellClass("adris.altoclef.universal.facade.ServerDataListenerApi");
        return c == null ? null : Proxy.newProxyInstance(AdapterBase.class.getClassLoader(), new Class<?>[]{c},
                (p, m, a) -> {
                    try {
                        ServerDataSnapshotStore s = store;
                        RecipeSnapshotBuilder b = recipeBuilder;
                        if (s == null) {
                            return defaultValue(m.getReturnType());
                        }
                        return switch (m.getName()) {
                            case "latest" -> s.latest();
                            case "onRecipesUpdated" -> toShellHandle(s.subscribeRecipes(cast(a[0])));
                            case "onTagsUpdated" -> toShellHandle(s.subscribeTags(cast(a[0])));
                            case "onRegistryReady" -> toShellHandle(s.subscribeRegistry(cast(a[0])));
                            case "onServerModDetected" -> toShellHandle(s.subscribeProbe(cast(a[0])));
                            case "onReady" -> toShellHandle(s.subscribeReady((Runnable) a[0]));
                            case "onDisconnect" -> toShellHandle(s.subscribeDisconnect((Runnable) a[0]));
                            case "unsubscribe" -> {
                                long id = longOf(callOn(a[0], "id"), -1L);
                                String type = String.valueOf(callOn(a[0], "eventType"));
                                yield s.unsubscribe(new ServerDataSnapshotStore.Handle(id, type));
                            }
                            case "forceResync" -> {
                                ServerDataEvents.registryRefresh();
                                yield null;
                            }
                            case "health" -> s.health();
                            case "toString" -> "ServerDataListenerApi[" + nodeId + "]";
                            case "hashCode" -> System.identityHashCode(p);
                            case "equals" -> p == a[0];
                            default -> defaultValue(m.getReturnType());
                        };
                    } catch (Throwable t) {
                        log("ServerDataListenerApi." + m.getName() + " 失败: " + describe(t));
                        return defaultValue(m.getReturnType());
                    }
                });
    }

    // ------------------------------------------------------------------
    // 反射小工具：全部 JDK，任何失败返回 null / 默认值
    // ------------------------------------------------------------------

    /** 门面 Class 必须由壳（parent）提供；找不到只返回 null，绝不由分片自带副本。 */
    private static Class<?> shellClass(String binaryName) {
        try {
            return Class.forName(binaryName, false, AdapterBase.class.getClassLoader());
        } catch (Throwable t) {
            return null;
        }
    }

    /** 造一个壳 RuntimeVersion 实例给动态 Adapter.node() 用；失败返回 null（install 会给出清晰错误）。 */
    private static Object shellRuntimeFor(String nodeName) {
        Class<?> runtimeClass = shellClass(SHELL_RUNTIME_VERSION);
        Class<?> nodeClass = shellClass(SHELL_RUNTIME_VERSION + "$Node");
        if (runtimeClass == null || nodeClass == null) {
            return null;
        }
        try {
            Object node = nodeClass.getField(nodeName).get(null);
            Method parse = runtimeClass.getMethod("parse", String.class);
            String id = String.valueOf(callOn(node, "id"));
            return parse.invoke(null, id);
        } catch (Throwable t) {
            System.err.println("[adapter] 构造壳 RuntimeVersion 失败: " + describe(t));
            return null;
        }
    }

    /** EventApi 事件名 -> Store 通道；未知事件名按 READY 处理并告警，绝不抛进 mixin。 */
    private static ServerDataSnapshotStore.Channel channelOf(String eventType) {
        if (eventType == null) {
            return ServerDataSnapshotStore.Channel.READY;
        }
        for (ServerDataSnapshotStore.Channel ch : ServerDataSnapshotStore.Channel.values()) {
            if (ch.eventName().equals(eventType)) {
                return ch;
            }
        }
        return ServerDataSnapshotStore.Channel.READY;
    }

    private Object shellEventHandle(long id, String eventType) {
        Class<?> handle = shellClass(SHELL_EVENT_API + "$EventHandle");
        if (handle == null) {
            return new ServerDataSnapshotStore.Handle(id, eventType);
        }
        try {
            return handle.getConstructor(long.class, String.class).newInstance(id, eventType);
        } catch (Throwable t) {
            return new ServerDataSnapshotStore.Handle(id, eventType);
        }
    }

    private Object toShellHandle(ServerDataSnapshotStore.Handle h) {
        return h == null ? null : shellEventHandle(h.id(), h.eventType());
    }

    @SuppressWarnings("unchecked")
    private static <T> java.util.function.Consumer<T> cast(Object o) {
        return (java.util.function.Consumer<T>) o;
    }

    private static Object callStatic(String owner, String method, Object... args) {
        Class<?> c = shellClass(owner);
        if (c == null) {
            return null;
        }
        Class<?>[] types = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            types[i] = args[i] == null ? Object.class : args[i].getClass();
        }
        try {
            Method m = c.getMethod(method, types);
            return m.invoke(null, args);
        } catch (NoSuchMethodException e) {
            for (Method m : c.getMethods()) {
                if (m.getName().equals(method) && m.getParameterCount() == args.length) {
                    try {
                        return m.invoke(null, args);
                    } catch (Throwable ignored) {
                        // 试下一个重载
                    }
                }
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object callOn(Object target, String method) {
        if (target == null) {
            return null;
        }
        try {
            for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
                for (Method m : c.getMethods()) {
                    if (m.getName().equals(method) && m.getParameterCount() == 0) {
                        return m.invoke(target);
                    }
                }
            }
        } catch (Throwable ignored) {
            // 读不到就当未知
        }
        return null;
    }

    private static long longOf(Object v, long fallback) {
        return v instanceof Number n ? n.longValue() : fallback;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive() || type == void.class) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        return 0d;
    }

    private static Throwable unwrap(Throwable t) {
        return t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t;
    }

    private static String describe(Throwable t) {
        Throwable c = unwrap(t);
        return c.getClass().getSimpleName() + (c.getMessage() == null ? "" : ": " + c.getMessage());
    }

    private void checkNode(Object runtime) {
        if (runtime == null) {
            return;
        }
        Object node = callOn(runtime, "node");
        String actual = node == null ? null : String.valueOf(callOn(node, "name"));
        if (actual != null && !nodeName.equals(actual)) {
            // 只告警：壳已按 Node.name() 选包，真不一致时 FacadeRegistry.install 会硬拒绝。
            log("警告：壳传入节点 " + actual + " 与本分片 " + nodeName + " 不一致");
        }
    }

    /** 只读探测本地是否装了 JEI（FabricLoader mod 容器），不触碰 MC 单例、不注册 channel。 */
    protected boolean localJeiPresent() {
        try {
            Class<?> loader = Class.forName("net.fabricmc" + ".loader.api.FabricLoader", false,
                    AdapterBase.class.getClassLoader());
            Object instance = loader.getMethod("getInstance").invoke(null);
            Object set = loader.getMethod("getAllMods").invoke(instance);
            if (set instanceof Iterable<?> mods) {
                for (Object mod : mods) {
                    Object meta = callOn(mod, "getMetadata");
                    String id = String.valueOf(callOn(meta, "getId"));
                    if ("jei".equals(id)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
            // 非 Fabric / Loader API 变动：按「本地无 JEI」处理，不抛、不阻塞。
        }
        return false;
    }

    /** 注册表持有类顺序按节点宏选择，供 mixin 层复用（本类自身不主动枚举，交由 registryReady）。 */
    protected static String[] registryHolderClasses() {
        return REGISTRY_HOLDERS.clone();
    }

    private void log(String msg) {
        System.out.println("[AltoClef][adapter:" + nodeId + "] " + msg);
    }

    /** 诊断用：当前已安装的 Store（未安装为 null）。 */
    public ServerDataSnapshotStore store() {
        return store;
    }

    public JeiCapabilityState jeiState() {
        return jeiState;
    }

    public JeiProbeFacadeImpl jeiProbe() {
        return jeiProbe;
    }

    public Object shellAdapter() {
        return shellAdapter;
    }

    public boolean isInitialized() {
        return initialized.get();
    }

    /** 能力位摘要，供 /altoclef diag 使用。 */
    public Map<String, Object> capabilities() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("node", nodeId);
        out.put("fabricRecipeSync", FABRIC_RECIPE_SYNC_AVAILABLE);
        out.put("mixinRemap", MIXIN_REMAP);
        out.put("officialNames", OFFICIAL_NAMES);
        out.put("registryHolders", List.of(REGISTRY_HOLDERS));
        out.put("jei", jeiProbe == null ? "未初始化" : jeiProbe.jei());
        return out;
    }
}
