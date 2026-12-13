package adris.altoclef.adapter.V1_21_10;

import adris.altoclef.adapter.AdapterBase;

/**
 * 节点 1.21.10 的分片入口，类名与壳 RuntimeVersion.Node.V1_21_10 逐字对应
 * （AdapterLoader 约定 adris.altoclef.adapter.<Node.name()>.Adapter）。
 *
 * public 无参构造 + public static void onInitialize()（壳优先匹配零参静态方法），
 * 另提供 public void onInitialize(Object runtime) 实例重载以兼容壳的旧 RuntimeVersion 契约。
 * 全部逻辑在 AdapterBase：建 Store/三个 Builder -> ServerDataEvents.install -> JEI 本地能力初始化
 * -> FacadeRegistry.install（反射）-> registryReady() 重采；任何异常在 AdapterBase 内吞掉并记日志。
 * 本类零 universal.* / net.minecraft.* 编译期引用，分片不依赖壳 jar。
 */
public final class Adapter {
    public static final String NODE_NAME = "V1_21_10";
    public static final String NODE_ID = "1.21.10";

    private static final AdapterBase BASE = new AdapterBase(NODE_NAME, NODE_ID);

    public Adapter() {
    }

    public static void onInitialize() {
        BASE.onInitialize();
    }

    /** 壳旧契约兼容重载：runtime 为壳的 RuntimeVersion 实例，按 Object 接收，零编译期耦合。 */
    public void onInitialize(Object runtime) {
        BASE.onInitialize(runtime);
    }

    public static AdapterBase base() {
        return BASE;
    }
}
