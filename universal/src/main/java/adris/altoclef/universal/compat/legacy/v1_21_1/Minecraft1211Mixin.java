package adris.altoclef.compat.legacy.v1_21_1;

/**
 * legacy / 节点 1.21.1 专属宿主（altoclef-legacy.mixins.json → "v1_21_1.Minecraft1211Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无 @Mixin、无注入注解、不引用 net.minecraft 类型，壳以 Java 21 纯 JDK 编译。
 *
 * 放行链：VersionMixinPlugin 绑定 legacy config（expectedPackage=adris.altoclef.compat.legacy.）
 * → 本类全名以该前缀开头 → nodeSegmentOf 得到 "v1_21_1" → 与
 * RuntimeVersion.Node.V1_21_1.name()（"V1_21_1"）equalsIgnoreCase 相等 → 放行；
 * 在 1.21.3/1.21.4/1.21.5/1.21.8/1.21.10/1.21.11 上节点段不等 → 精确拒绝。
 *
 * 本节点为 intermediary + loom remap（manifest: mapping=intermediary，javaTarget=21），
 * 分片取 :fabric:remapJar 产物，Baritone 1.11.3。
 */
public final class Minecraft1211Mixin {

    private Minecraft1211Mixin() {
    }
}
