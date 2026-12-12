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
}
