package adris.altoclef.compat.legacy;

/**
 * legacy 族通用宿主（altoclef-legacy.mixins.json → client[0] = "AltoClefLegacyMixin"）。
 *
 * 真注入点由分片内 preprocessor 展开后的 mixin 提供，本类仅作配置插件放行判定的宿主名。
 * 本类故意不带 @Mixin、不带任何注入注解、不引用 net.minecraft / baritone 类型，
 * 以保证壳能以 Java 21、无 loom、纯 java 插件编译（class major 65）。
 *
 * 对应根工程 src/main/java/adris/altoclef/mixins/EntryMixin 与 ClientTickMixin 的职责：
 * 主入口挂载、客户端每 tick 驱动 AltoClef.onClientTick()、标题屏进入事件（TitleScreenEntryEvent）。
 * 分片内展开形态：adris.altoclef.compat.legacy.AltoClefLegacyMixin（同名同类，带真实注解），
 * 由分片的 mixin config 与壳的 altoclef-legacy.mixins.json 共同指向；壳这份只保名不注入。
 *
 * 放行：无节点段 → VersionMixinPlugin.shouldApplyMixin 在同族（legacy）内一律放行；
 * 1.21.11 虽为 mojmap，但 RuntimeVersion.Node.V1_21_11.group() == LEGACY、javaTarget=21，
 * 本类同样走 legacy config，严禁按 mapping 误判为 modern。
 */
public final class AltoClefLegacyMixin {

    private AltoClefLegacyMixin() {
    }
}
