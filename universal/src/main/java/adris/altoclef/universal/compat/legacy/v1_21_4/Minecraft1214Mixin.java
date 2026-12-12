package adris.altoclef.compat.legacy.v1_21_4;

/**
 * legacy / 节点 1.21.4 专属宿主（altoclef-legacy.mixins.json → "v1_21_4.Minecraft1214Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无注解、无 MC 引用，壳纯 JDK 编译。
 *
 * 放行：包段 v1_21_4 == Node.V1_21_4.name()（忽略大小写）时放行。
 * 本节点 intermediary + loom remap，javaTarget=21，Baritone 1.13.1+ac1 为 self_build
 * （MiranCZ/baritone_altoclef@1.21.4 补丁 4 份），故本宿主的真实注入点在补丁 Baritone 上
 * 同样由分片 preprocessor 展开，壳不感知补丁内容。
 */
public final class Minecraft1214Mixin {

    private Minecraft1214Mixin() {
    }
}
