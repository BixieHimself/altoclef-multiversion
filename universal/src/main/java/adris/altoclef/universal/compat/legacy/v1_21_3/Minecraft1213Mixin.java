package adris.altoclef.compat.legacy.v1_21_3;

/**
 * legacy / 节点 1.21.3 专属宿主（altoclef-legacy.mixins.json → "v1_21_3.Minecraft1213Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无注解、无 MC 引用，壳纯 JDK 编译。
 *
 * 放行：包段 v1_21_3 与 RuntimeVersion.Node.V1_21_3.name() 忽略大小写相等时放行，其余节点拒绝。
 * 本节点 intermediary + loom remap，javaTarget=21，Baritone 1.12.0（声明 MC 1.21.2/1.21.3）。
 */
public final class Minecraft1213Mixin {

    private Minecraft1213Mixin() {
    }
}
