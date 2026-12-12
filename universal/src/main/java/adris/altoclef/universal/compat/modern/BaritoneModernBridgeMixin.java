package adris.altoclef.compat.modern;

/**
 * modern 族通用宿主（altoclef-modern.mixins.json → client[1] = "BaritoneModernBridgeMixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 无注解、无 MC/Baritone/Fabric/Mixin 引用，壳纯 JDK 可编译。
 *
 * 对应 BaritoneApi 在 26.x 的落地：Baritone 为 self_build（26.1/26.2 自建，
 * 26.3 上游自带 AltoClef hooks），getPrimaryBaritone、CustomGoalProcess#setGoalAndPath、
 * PathingBehavior、BuilderProcess 字段栈（保存/恢复 fieldBuilder 与 goal 现场）、
 * AltoClefSettings 单例在 26.x 的包名与字段可见性可能与 1.21.x 不同，
 * 全部由本族分片内的反射描述符表 + preprocessor 展开处理，壳不持有任何签名常量。
 *
 * 放行：无节点段，modern 同族通用；在 legacy 节点上整个 altoclef-modern.mixins.json
 * 因 group 不匹配被 VersionMixinPlugin 全量停用。
 */
public final class BaritoneModernBridgeMixin {

    private BaritoneModernBridgeMixin() {
    }
}
