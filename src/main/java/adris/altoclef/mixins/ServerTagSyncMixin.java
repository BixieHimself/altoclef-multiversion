package adris.altoclef.mixins;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* 标签同步到达 -> 重采注册表/标签快照。不声明 packet 类型，避免跨映射域类引用。 */
//#if MC >= 26010
//$$ @Mixin(value = net.minecraft.client.multiplayer.ClientPacketListener.class, remap = false)
//#else
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
//#endif
public abstract class ServerTagSyncMixin {

    //#if MC >= 26010
    //$$ @Inject(method = "handleUpdateTags", at = @At("RETURN"), remap = false)
    //$$ private void altoClefAfterTags(CallbackInfo ci) {
    //$$     ServerDataEvents.registryRefresh();
    //$$ }
    //#else
    @Inject(method = "onSynchronizeTags", at = @At("RETURN"))
    private void altoClefAfterTags(CallbackInfo ci) {
        ServerDataEvents.registryRefresh();
    }
    //#endif
}
