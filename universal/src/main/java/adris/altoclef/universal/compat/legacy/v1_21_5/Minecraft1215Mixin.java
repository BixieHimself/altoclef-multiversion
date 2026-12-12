package adris.altoclef.compat.legacy.v1_21_5;

/**
 * legacy / 节点 1.21.5 专属宿主（altoclef-legacy.mixins.json → "v1_21_5.Minecraft1215Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无注解、无 MC 引用，壳纯 JDK 编译。
 *
 * 放行：包段 v1_21_5 == Node.V1_21_5.name()（忽略大小写）时放行。
 * 本节点 intermediary + loom remap，javaTarget=21，Baritone 1.14.0。
 * 1.21.5 起 ClientConnection / Screen 相关签名与 1.21.1 有差异，差异只在分片内体现。
 */
public final class Minecraft1215Mixin {

    private Minecraft1215Mixin() {
    }
}
