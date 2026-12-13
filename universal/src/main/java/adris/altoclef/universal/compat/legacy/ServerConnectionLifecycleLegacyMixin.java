package adris.altoclef.compat.legacy;

/**
 * legacy 族宿主（altoclef-legacy.mixins.json → client 数组登记名 "ServerConnectionLifecycleLegacyMixin"）。
 *
 * 职责：ClientPlayNetworkHandler.onGameJoin RETURN / onDisconnected HEAD；对应分片 src/.../mixins/ServerConnectionLifecycleMixin，JOIN 重放标签并重采注册表，DISCONNECT 清快照。
 *
 * 真注入点由分片内 preprocessor 展开后的同名 mixin 提供（src/main/java/adris/altoclef/mixins/），
 * 本类仅作配置插件放行判定的宿主名：不带 @Mixin、不带任何注入注解、不引用 net.minecraft /
 * baritone 类型，保证壳以 Java 21、无 loom、纯 java 插件编译。
 *
 * 放行：无节点段，同族（legacy）内全部节点放行；跨族（modern）包名一律拒绝。
 */
public final class ServerConnectionLifecycleLegacyMixin {

    private ServerConnectionLifecycleLegacyMixin() {
    }
}
