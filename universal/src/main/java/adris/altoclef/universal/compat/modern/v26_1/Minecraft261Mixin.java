package adris.altoclef.compat.modern.v26_1;

/**
 * modern / 节点 26.1 专属宿主（altoclef-modern.mixins.json → "v26_1.Minecraft261Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无 @Mixin、无注入注解、不引用 MC 类型，壳纯 JDK 编译。
 *
 * 放行：nodeSegmentOf 得到 "v26_1"，与 RuntimeVersion.Node.V26_1.name()（"V26_1"）
 * equalsIgnoreCase 相等时放行；在 26.2/26.3 与全部 legacy 节点上精确拒绝。
 * 本节点 mojmap、非 remap loom、javaTarget=25（major 69），Baritone 1.18.0 self_build
 * （expected_mc=26.1.2），upstreamTask 待 Runner :fabric:tasks --all 判定后回填。
 */
public final class Minecraft261Mixin {

    private Minecraft261Mixin() {
    }
}
