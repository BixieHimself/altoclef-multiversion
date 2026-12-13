package adris.altoclef.universal.facade;

import adris.altoclef.universal.RuntimeVersion;

/**
 * 分片入口契约：每个内嵌分片必须且只能提供一个实现类。
 *
 * 约定（与 AdapterLoader#instantiate 的反射代码逐字对应，改动需同步）：
 *  类名  adris.altoclef.adapter.&lt;Node.name()&gt;.Adapter
 *       例：adris.altoclef.adapter.V1_21_11.Adapter、adris.altoclef.adapter.V26_3.Adapter
 *  形态  public 无参构造 + public void onInitialize(RuntimeVersion)
 *  接口  实现本接口（AdapterLoader 只按类名反射加载，是否 implements 由 FacadeRegistry 校验）
 *
 * 分片实现要点：
 *  - onInitialize 里 new 出各门面的节点实现并注册到 FacadeRegistry（或直接由本类多实现），
 *    此时 MC/Baritone 类可能尚未初始化，禁止在构造里触碰游戏单例；延迟到首次 api() 调用。
 *  - 本接口由壳（parent ClassLoader）提供，分片不得自带同全名副本，否则 ClassCastException。
 *  - 门面实例必须与 RuntimeVersion.node() 一致；实现里应自检节点，不一致直接抛错。
 */
public interface Adapter {

    /** 分片初始化入口，由 UniversalEntrypoint 在壳完成版本探测与分片装载后调用一次。 */
    void onInitialize(RuntimeVersion runtime);

    /** 本分片服务的节点，便于 FacadeRegistry 做「装载节点 == 实现节点」校验。 */
    RuntimeVersion.Node node();

    PlayerApi player();

    WorldApi world();

    InventoryApi inventory();

    BaritoneApi baritone();

    EventApi events();

    TextApi text();

    /*
     * 动态注册表/配方四门面（W0+W1 契约）。刻意做成 default 抛错而非返回 null：
     *  - 旧分片源码不补 getter 也能编译通过，但 FacadeRegistry.require() 会拿到清晰错误而非 NPE；
     *  - W6 分片实现只需覆写这四个方法并在 onInitialize 里 new 出实现，无需改 AdapterLoader；
     *  - AdapterLoader.instantiate 仍只按类名反射 + getMethod("onInitialize", RuntimeVersion)，
     *    新增 default 方法不参与反射，约定不变（入口类 adris.altoclef.adapter.<Node>.Adapter）。
     * 生产路径必须由分片覆写；壳不为这四门面提供空实现或静默降级。
     */
    default RegistrySnapshotApi registrySnapshot() {
        throw missing("registrySnapshot()");
    }

    default RecipeSnapshotApi recipeSnapshot() {
        throw missing("recipeSnapshot()");
    }

    default ServerDataListenerApi serverDataListener() {
        throw missing("serverDataListener()");
    }

    default ServerModProbeApi serverModProbe() {
        throw missing("serverModProbe()");
    }

    private IllegalStateException missing(String getter) {
        RuntimeVersion.Node n = node();
        return new IllegalStateException("分片 " + n.id() + "(" + n.group().id() + ") 未实现 Adapter."
                + getter + "：请在 adris.altoclef.adapter." + n.name()
                + ".Adapter 覆写该 getter 并在 onInitialize(RuntimeVersion) 中实例化对应门面实现。"
                + "壳不会用空实现顶替（fail-closed）。");
    }
}
