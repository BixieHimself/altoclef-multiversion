package adris.altoclef.mixins;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*
 * 服务器配方包到达信号。注入方法只带 CallbackInfo，不声明目标包类型，
 * 因此源码不依赖任何映射域专属的 packet 类；Yarn 分支只需目标类名与方法名正确。
 * 取数由 ServerDataEvents.recipesArrived(Object) 在分片内按节点自行解析（Object + 反射）。
 *
 * 待 javap/Runner 实证：Yarn 侧方法名 onSynchronizeRecipes、official 侧 handleUpdateRecipes；
 * 若某节点描述符不同，Mixin 会报 injection 失败（不静默吞）。
 */
//#if MC >= 26010
//$$ @Mixin(value = net.minecraft.client.multiplayer.ClientPacketListener.class, remap = false)
//#else
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
//#endif
public abstract class ServerRecipeSyncMixin {

    //#if MC >= 26010
    //$$ @Inject(method = "handleUpdateRecipes", at = @At("RETURN"), remap = false)
    //$$ private void altoClefAfterRecipes(CallbackInfo ci) {
    //$$     ServerDataEvents.recipesArrived(this);
    //$$ }
    //#else
    @Inject(method = "onSynchronizeRecipes", at = @At("RETURN"))
    private void altoClefAfterRecipes(CallbackInfo ci) {
        ServerDataEvents.recipesArrived(this);
    }
    //#endif
}
