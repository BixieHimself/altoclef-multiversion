package adris.altoclef.compat.legacy;

/**
 * legacy 族宿主（altoclef-legacy.mixins.json → client 数组登记名 "ServerTagSyncLegacyMixin"）。
 *
 * 职责：ClientPlayNetworkHandler.handleUpdateTags RETURN（onSynchronizeTags）；对应 ServerTagSyncMixin，标签按 registry 种类翻成 JDK Map。
 *
 * 真注入点由分片内 preprocessor 展开后的同名 mixin 提供（src/main/java/adris/altoclef/mixins/），
 * 本类仅作配置插件放行判定的宿主名：不带 @Mixin、不带任何注入注解、不引用 net.minecraft /
 * baritone 类型，保证壳以 Java 21、无 loom、纯 java 插件编译。
 *
 * 放行：无节点段，同族（legacy）内全部节点放行；跨族（modern）包名一律拒绝。
 */
public final class ServerTagSyncLegacyMixin {

    private ServerTagSyncLegacyMixin() {
    }
}
