package adris.altoclef.compat.modern.v26_2;

/**
 * modern / 节点 26.2 专属宿主（altoclef-modern.mixins.json → "v26_2.Minecraft262Mixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无注解、无 MC 引用，壳纯 JDK 编译。
 *
 * 放行：包段 v26_2 == Node.V26_2.name()（忽略大小写）时放行，26.1/26.3 与 legacy 全拒。
 * 本节点 mojmap、javaTarget=25，Baritone 1.19.0 self_build，upstreamTask 待判定回填。
 * 26.2 相对 26.1 的 API 漂移只影响分片内注入点，不影响本宿主名与放行规则。
 */
public final class Minecraft262Mixin {

    private Minecraft262Mixin() {
    }
}
