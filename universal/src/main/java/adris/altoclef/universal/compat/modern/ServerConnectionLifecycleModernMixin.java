package adris.altoclef.compat.modern;

/**
 * modern 族宿主（altoclef-modern.mixins.json → client 数组登记名 "ServerConnectionLifecycleModernMixin"）。
 *
 * 职责：26.x：ClientPacketListener.onGameJoin / onDisconnected，@Mixin(remap = false)，official 名即运行名（待 Runner 实证）。
 *
 * 真注入点由分片内 preprocessor 展开后的同名 mixin 提供（src/main/java/adris/altoclef/mixins/），
 * 本类仅作配置插件放行判定的宿主名：不带 @Mixin、不带任何注入注解、不引用 net.minecraft /
 * baritone 类型，保证壳以 Java 25、无 loom、纯 java 插件编译。
 *
 * 放行：无节点段，同族（modern）内全部节点放行；跨族（legacy）包名一律拒绝。
 */
public final class ServerConnectionLifecycleModernMixin {

    private ServerConnectionLifecycleModernMixin() {
    }
}
