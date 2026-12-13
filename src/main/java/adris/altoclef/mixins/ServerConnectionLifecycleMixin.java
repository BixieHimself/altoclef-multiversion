package adris.altoclef.mixins;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JOIN/DISCONNECT 时序。注入方法只带 CallbackInfo，不声明参数类型，跨映射域可编译。 */
//#if MC >= 26010
//$$ @Mixin(value = net.minecraft.client.multiplayer.ClientPacketListener.class, remap = false)
//#else
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
//#endif
public abstract class ServerConnectionLifecycleMixin {

    //#if MC >= 26010
    //$$ @Inject(method = "onGameJoin", at = @At("RETURN"), remap = false, require = 0)
    //$$ private void altoClefOnJoin(CallbackInfo ci) {
    //$$     ServerDataEvents.joined();
    //$$ }
    //$$
    //$$ @Inject(method = "onDisconnected", at = @At("HEAD"), remap = false, require = 0)
    //$$ private void altoClefOnDisconnect(CallbackInfo ci) {
    //$$     ServerDataEvents.disconnect();
    //$$ }
    //#else
    @Inject(method = "onGameJoin", at = @At("RETURN"))
    private void altoClefOnJoin(CallbackInfo ci) {
        ServerDataEvents.joined();
    }

    @Inject(method = "onDisconnected", at = @At("HEAD"))
    private void altoClefOnDisconnect(CallbackInfo ci) {
        ServerDataEvents.disconnect();
    }
    //#endif
}
