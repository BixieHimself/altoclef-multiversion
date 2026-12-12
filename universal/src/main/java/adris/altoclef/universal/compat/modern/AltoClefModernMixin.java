package adris.altoclef.compat.modern;

/**
 * modern 族通用宿主（altoclef-modern.mixins.json → client[0] = "AltoClefModernMixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 本类不带 @Mixin / 注入注解，不引用 net.minecraft、baritone、fabricmc、spongepowered 类型；
 * 壳以 Java 21 编译（major 65），modern 分片自身是 Java 25（major 69），由 Java 25 JVM 加载。
 *
 * 对应根工程 EntryMixin / ClientTickMixin 在 26.x 的形态：入口挂载与每 tick 驱动改为
 * mojmap 直编（非 remap loom，无 remapJar 任务），getRefMapperConfig() 在 modern 返回 null。
 * 1.21.11 虽然同为 mojmap，但属 legacy，绝不使用本宿主。
 *
 * 放行：无节点段 → VersionMixinPlugin 在 modern 族内放行；26.1/26.2/26.3 共用。
 */
public final class AltoClefModernMixin {

    private AltoClefModernMixin() {
    }
}
