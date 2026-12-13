package adris.altoclef.compat.legacy.v1_21_11;

/**
 * legacy 族宿主（altoclef-legacy.mixins.json → client 数组登记名 "v1_21_11.ServerRecipeSyncPayload12111Mixin"）。
 *
 * 职责：仅 1.21.11 节点展开（mojmap 但 group=LEGACY）：fabric:recipe_sync 接收，official 名即运行名，仍走 legacy config + refmap。
 *
 * 真注入点由分片内 preprocessor 展开后的同名 mixin 提供（src/main/java/adris/altoclef/mixins/），
 * 本类仅作配置插件放行判定的宿主名：不带 @Mixin、不带任何注入注解、不引用 net.minecraft /
 * baritone 类型，保证壳以 Java 21、无 loom、纯 java 插件编译。
 *
 * 放行：节点段 v1_21_11 精确匹配 RuntimeVersion.Node（V1_21_11），其他节点由 VersionMixinPlugin.shouldApplyMixin 拒绝；跨族（modern）包名一律拒绝。
 */
public final class ServerRecipeSyncPayload12111Mixin {

    private ServerRecipeSyncPayload12111Mixin() {
    }
}
