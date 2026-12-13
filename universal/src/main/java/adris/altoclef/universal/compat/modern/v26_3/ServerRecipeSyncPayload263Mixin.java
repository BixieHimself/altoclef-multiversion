package adris.altoclef.compat.modern.v26_3;

/**
 * modern 族宿主（altoclef-modern.mixins.json → client 数组登记名 "v26_3.ServerRecipeSyncPayload263Mixin"）。
 *
 * 职责：仅 26.3 节点：fabric:recipe_sync 接收（26.3 反编译 handleUpdateRecipes 实证，payload hook 待实证）。
 *
 * 真注入点由分片内 preprocessor 展开后的同名 mixin 提供（src/main/java/adris/altoclef/mixins/），
 * 本类仅作配置插件放行判定的宿主名：不带 @Mixin、不带任何注入注解、不引用 net.minecraft /
 * baritone 类型，保证壳以 Java 25、无 loom、纯 java 插件编译。
 *
 * 放行：节点段 v26_3 精确匹配 RuntimeVersion.Node（V26_3），其他节点由 VersionMixinPlugin.shouldApplyMixin 拒绝；跨族（legacy）包名一律拒绝。
 */
public final class ServerRecipeSyncPayload263Mixin {

    private ServerRecipeSyncPayload263Mixin() {
    }
}
