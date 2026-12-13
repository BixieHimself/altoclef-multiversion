package adris.altoclef.mixins;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*
 * 服务器配方包监听：Hook = ClientPacketListener.handleUpdateRecipes(ClientboundUpdateRecipesPacket)
 * @At("RETURN")。十节点方法名同名（1.21.4 映射实证 handleUpdateRecipes / method_11106 /
 * onSynchronizeRecipes），所以 method 字符串不分宏；分支只切 @Mixin 目标与参数类的映射域。
 *
 * 映射域（与 build.gradle 的 useMojmap / unobfuscated 标志一致）：
 *  MC < 12111：源码写 official 名 net.minecraft.client.network.ClientPlayNetworkHandler +
 *    net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket，由 loom-remap + Yarn 映射
 *    就地重映射到 Intermediary（ClientPlayNetHandler / SynchronizeRecipesS2CPacket / class_2788），
 *    不需要 refmap 手维护；本仓既有 mixin（ClientPlayNetworkHandler、ClientConnection）即此风格。
 *  MC == 12111：useMojmap = true，同样的 official 名即编译/运行名，仍走常规 remap（loom 处理）。
 *  MC >= 26010：unobfuscated，@Mixin(remap = false)，official 名即运行名，无混淆无 refmap。
 *
 * RETURN 时包已提交：1.21.1 客户端 RecipeManager 持全量配方且 ID 可信 -> 传 getRecipeManager()；
 * 1.21.2+ 包为 record，只含 itemSets/stonecutterRecipes、配方 ID 服务端专有 -> 传 packet，
 * 由 RecipeSnapshotBuilder 产出 id=null 的展示条目；完整带 ID 表由 ServerRecipeSyncPayloadMixin
 * 收到的 fabric:recipe_sync（1.21.10+）覆盖。
 * 注入体只做「取对象 -> 调 ServerDataEvents 入口」，不 import 门面/核心类型、不写死物品/方块 ID；
 * DTO 构建、Store 提交与 EventApi.Events.RECIPES_UPDATED 发布全部在 ServerDataEvents 内完成。
 *
 * 待 javap/Runner 实证：
 *  - 1.21.5/.8/.10 的 method_11106 / class_2788 Intermediary 号（未逐一查映射 jar）；
 *  - 26.x 的 net.minecraft.client.multiplayer.ClientPacketListener 包段与 remap=false 组合
 *    （静态推断：official 名即运行名；若 Loader 报 target not found，改回默认 remap 并核对包段）；
 *  - 别的 mod @Overwrite 该方法时的注入顺序（保持默认 priority，RETURN 后重新读状态，不依赖局部变量）。
 */
//#if MC >= 26010
//$$ @Mixin(value = net.minecraft.client.multiplayer.ClientPacketListener.class, remap = false)
//#else
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
//#endif
public abstract class ServerRecipeSyncMixin {

    //#if MC >= 26010
    //$$ @Inject(method = "handleUpdateRecipes", at = @At("RETURN"))
    //$$ private void altoClefAfterUpdateRecipes(
    //$$         net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket packet, CallbackInfo ci) {
    //$$     // 26.x：客户端仅持 ClientRecipeContainer（展示数据），配方 ID 不可得。
    //$$     ServerDataEvents.recipesArrived(packet);
    //$$ }
    //#elseif MC < 12102
    //$$ // 1.21.1：RETURN 后 RecipeManager 已整体替换，读它可拿全量配方与真实 ID。
    //$$ @Inject(method = "handleUpdateRecipes", at = @At("RETURN"))
    //$$ private void altoClefAfterUpdateRecipes(
    //$$         net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket packet, CallbackInfo ci) {
    //$$     ServerDataEvents.recipesArrived(
    //$$             ((net.minecraft.client.network.ClientPlayNetworkHandler) (Object) this).getRecipeManager());
    //$$ }
    //#else
    // 1.21.3~1.21.11：包为 record（itemSets / stonecutterRecipes），ID 服务端专有。
    @Inject(method = "handleUpdateRecipes", at = @At("RETURN"))
    private void altoClefAfterUpdateRecipes(
            net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket packet, CallbackInfo ci) {
        ServerDataEvents.recipesArrived(packet);
    }
    //#endif
}
