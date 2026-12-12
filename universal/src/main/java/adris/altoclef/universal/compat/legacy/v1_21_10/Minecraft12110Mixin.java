package adris.altoclef.compat.legacy.v1_21_10;

/**
 * legacy / 节点 1.21.10 专属宿主（altoclef-legacy.mixins.json → "v1_21_10.Minecraft12110Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无注解、无 MC 引用，壳纯 JDK 编译。
 *
 * 放行：包段 v1_21_10 == Node.V1_21_10.name()（"V1_21_10"，忽略大小写）时放行。
 * 注意节点段是 v1_21_10（两位补丁号），不是 v1_21_1；nodeSegmentOf 的 v\d+_\d+.* 正则
 * 会完整取到 "v1_21_10"，不会截断，故与 1.21.1 宿主互不误放行。
 * 本节点 intermediary + loom remap，javaTarget=21，Baritone 1.16.0。
 */
public final class Minecraft12110Mixin {

    private Minecraft12110Mixin() {
    }
}
