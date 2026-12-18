package adris.altoclef.universal.facade;

import adris.altoclef.universal.AdapterLoader;
import adris.altoclef.universal.RuntimeVersion;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * 门面注册表：核心与分片之间唯一的取实例入口。
 *
 * 取法两种：
 *  1) 分片在 onInitialize 里调用 {@link #install(Adapter)}，之后核心用 {@link #player()} 等静态捷径；
 *  2) 核心直接 {@link #require(Class)} 按接口取，便于单测注入假实现。
 *
 * 失败策略一律 fail-closed：取不到不返回 null、不静默降级到「空实现」，而是抛带节点、
 * 族、预期类名的 IllegalStateException，并提示该分片缺哪个门面。这与 AdapterLoader /
 * AdapterManifest 的「绝不降级加载别的节点」口径一致。
 *
 * 线程：install 只在启动线程调用一次；之后只读，用 volatile 发布保证可见性。
 */
public final class FacadeRegistry {

    private static volatile Adapter CURRENT;
    private static volatile RuntimeVersion VERSION;

    private FacadeRegistry() {
    }

    /** 分片入口调用。重复 install 或节点不符都直接拒绝，防止两族分片同时挂上来。 */
    public static void install(Adapter adapter) {
        Objects.requireNonNull(adapter, "Adapter 为 null");
        RuntimeVersion rv = RuntimeVersion.detect();
        if (adapter.node() != rv.node()) {
            throw new IllegalStateException("分片声明节点 " + adapter.node().id() + "(" + adapter.node().group().id()
                    + ") 与运行期探测节点 " + rv.node().id() + "(" + rv.group().id()
                    + ") 不一致，拒绝注册门面。1.21.11 必须走 legacy 分片，26.x 必须走 modern 分片。");
        }
        Adapter prev = CURRENT;
        if (prev != null && prev != adapter) {
            throw new IllegalStateException("门面已被节点 " + prev.node().id()
                    + " 注册，拒绝注册第二个 Adapter（legacy/modern 不得共存于同一 JVM）。");
        }
        // 四个动态数据门面在 install 期只做告警，不硬失败：旧分片（尚未覆写四个 default getter）
        // 仍可正常启动，缺门面时由 require() 首次调用给出带节点/族/入口类名的清晰错误。
        checkFacade(adapter, RegistrySnapshotApi.class, adapter.registrySnapshot());
        checkFacade(adapter, RecipeSnapshotApi.class, adapter.recipeSnapshot());
        checkFacade(adapter, ServerDataListenerApi.class, adapter.serverDataListener());
        checkFacade(adapter, ServerModProbeApi.class, adapter.serverModProbe());
        VERSION = rv;
        CURRENT = adapter;
    }

    private static void checkFacade(Adapter a, Class<?> facadeType, Object impl) {
        if (impl == null || !facadeType.isInstance(impl)) {
            System.err.println("[altoclef-universal] 警告：分片 " + a.node().id() + "(" + a.node().group().id()
                    + ") 未提供 " + facadeType.getName() + " 实现；首次 require() 时报错。"
                    + "请补 Adapter." + getterNameOf(facadeType) + "()。");
        }
    }

    private static String getterNameOf(Class<?> facadeType) {
        if (facadeType == RegistrySnapshotApi.class) {
            return "registrySnapshot()";
        }
        if (facadeType == RecipeSnapshotApi.class) {
            return "recipeSnapshot()";
        }
        if (facadeType == ServerDataListenerApi.class) {
            return "serverDataListener()";
        }
        return "serverModProbe()";
    }

    /** 仅供本地单测：注入假实现并锁定版本，生产路径不要用。 */
    public static void installForTest(Adapter adapter, RuntimeVersion rv) {
        VERSION = rv;
        CURRENT = adapter;
    }

    /** 单测清理，生产代码不得调用。 */
    public static void clearForTest() {
        CURRENT = null;
        VERSION = null;
    }

    public static boolean isInstalled() {
        return CURRENT != null;
    }

    /** 壳诊断入口：只回报当前注册状态，不触发 install、不改任何状态。 */
    public static Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        Adapter a = CURRENT;
        out.put("installed", a != null);
        out.put("version", String.valueOf(VERSION));
        out.put("adapterClass", a == null ? "null" : a.getClass().getName());
        out.put("node", a == null ? "none" : a.node().id());
        return out;
    }

    public static Adapter adapter() {
        Adapter a = CURRENT;
        if (a == null) {
            AdapterLoader.AdapterHandle h = AdapterLoader.current();
            throw new IllegalStateException("门面未注册：分片 " + describeLoaded(h)
                    + " 尚未调用 FacadeRegistry.install(Adapter)，或分片入口类 "
                    + expectedAdapterClass() + " 未实现 adris.altoclef.universal.facade.Adapter。"
                    + "检查分片 onInitialize(RuntimeVersion) 是否执行到 install。");
        }
        return a;
    }

    public static RuntimeVersion version() {
        RuntimeVersion rv = VERSION;
        if (rv != null) {
            return rv;
        }
        AdapterLoader.AdapterHandle h = AdapterLoader.current();
        if (h != null) {
            return h.runtime;
        }
        return RuntimeVersion.detect();
    }

    /**
     * 按接口取门面实现。支持 PlayerApi/WorldApi/InventoryApi/BaritoneApi/EventApi/TextApi/Adapter。
     * 分片返回 null 时给出「哪个节点、哪个接口、哪个入口类」的完整错误，便于直接定位分片。
     */
    public static <T> T require(Class<T> facadeType) {
        Objects.requireNonNull(facadeType, "facadeType");
        if (!facadeType.isInterface()) {
            throw new IllegalArgumentException("FacadeRegistry 只接受门面接口，收到 " + facadeType.getName());
        }
        Adapter a = adapter();
        T impl;
        try {
            if (facadeType.isInstance(a)) {
                impl = facadeType.cast(a);
            } else if (facadeType == PlayerApi.class) {
                impl = facadeType.cast(a.player());
            } else if (facadeType == WorldApi.class) {
                impl = facadeType.cast(a.world());
            } else if (facadeType == InventoryApi.class) {
                impl = facadeType.cast(a.inventory());
            } else if (facadeType == BaritoneApi.class) {
                impl = facadeType.cast(a.baritone());
            } else if (facadeType == EventApi.class) {
                impl = facadeType.cast(a.events());
            } else if (facadeType == TextApi.class) {
                impl = facadeType.cast(a.text());
            } else if (facadeType == RegistrySnapshotApi.class) {
                impl = facadeType.cast(a.registrySnapshot());
            } else if (facadeType == RecipeSnapshotApi.class) {
                impl = facadeType.cast(a.recipeSnapshot());
            } else if (facadeType == ServerDataListenerApi.class) {
                impl = facadeType.cast(a.serverDataListener());
            } else if (facadeType == ServerModProbeApi.class) {
                impl = facadeType.cast(a.serverModProbe());
            } else if (facadeType == Adapter.class) {
                impl = facadeType.cast(a);
            } else {
                throw new IllegalArgumentException("非本壳定义的门面接口: " + facadeType.getName()
                        + "。壳只提供 PlayerApi/WorldApi/InventoryApi/BaritoneApi/EventApi/TextApi/"
                        + "RegistrySnapshotApi/RecipeSnapshotApi/ServerDataListenerApi/ServerModProbeApi。");
            }
        } catch (ClassCastException e) {
            throw new IllegalStateException("分片 " + a.node().id() + " 返回的 " + facadeType.getSimpleName()
                    + " 实现与壳持有的接口不是同一个 Class（常见于分片自带了门面接口副本）。"
                    + "分片必须依赖壳的 universal 包，不得打包 adris.altoclef.universal.facade.**。", e);
        }
        if (impl == null) {
            throw new IllegalStateException("分片 " + a.node().id() + "(" + a.node().group().id()
                    + ") 未提供 " + facadeType.getName() + " 实现（" + expectedAdapterClass()
                    + " 的对应 getter 返回了 null）。该节点的分片需补全此门面，壳不会用空实现顶替。");
        }
        return impl;
    }

    /** 静态捷径，等价于 require(PlayerApi.class)，核心高频调用点用这个。 */
    public static PlayerApi player() {
        return require(PlayerApi.class);
    }

    public static WorldApi world() {
        return require(WorldApi.class);
    }

    public static InventoryApi inventory() {
        return require(InventoryApi.class);
    }

    public static BaritoneApi baritone() {
        return require(BaritoneApi.class);
    }

    public static EventApi events() {
        return require(EventApi.class);
    }

    public static TextApi text() {
        return require(TextApi.class);
    }

    public static RegistrySnapshotApi registrySnapshot() {
        return require(RegistrySnapshotApi.class);
    }

    public static RecipeSnapshotApi recipes() {
        return require(RecipeSnapshotApi.class);
    }

    public static ServerDataListenerApi serverData() {
        return require(ServerDataListenerApi.class);
    }

    public static ServerModProbeApi serverMods() {
        return require(ServerModProbeApi.class);
    }

    /** 与 VersionMixinPlugin.nodeSegmentOf 同规则的诊断辅助：给宿主包段算出期望节点名。 */
    public static String expectedNodeSegment(String mixinClassName) {
        if (mixinClassName == null) {
            return null;
        }
        for (String p : mixinClassName.replace('/', '.').split("\\.")) {
            String low = p.toLowerCase(Locale.ROOT);
            if (low.matches("v\\d+_\\d+.*")) {
                return low;
            }
        }
        return null;
    }

    private static String expectedAdapterClass() {
        RuntimeVersion rv = version();
        return "adris.altoclef.adapter." + rv.node().name() + ".Adapter";
    }

    private static String describeLoaded(AdapterLoader.AdapterHandle h) {
        return h == null ? "<尚未装载分片>" : h.entry.file + "（节点 " + h.runtime.node().id()
                + "，族 " + h.runtime.group().id() + "）";
    }

    /** 一行诊断，供 UniversalEntrypoint.diagnose() 拼接，不触发装载。 */
    public static String diagnose() {
        Adapter a = CURRENT;
        if (a == null) {
            return "门面: 未注册（" + describeLoaded(AdapterLoader.current()) + "）";
        }
        return "门面: " + a.node().id() + "/" + a.node().group().id()
                + " player=" + yes(a.player() != null)
                + " world=" + yes(a.world() != null)
                + " inventory=" + yes(a.inventory() != null)
                + " baritone=" + yes(a.baritone() != null)
                + " events=" + yes(a.events() != null)
                + " text=" + yes(a.text() != null);
    }

    private static String yes(boolean b) {
        return b ? "ok" : "缺失";
    }
}
