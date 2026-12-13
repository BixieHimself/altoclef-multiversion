package adris.altoclef.mixins;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*
 * configuration 阶段的标签下发监听（play 阶段的 ServerTagSyncMixin 收不到这一批）。
 * 用 @Mixin(targets=字符串) 避免跨映射域类名编译期引用；两个域的类名由宏分支给出，
 * 注入方法只带 CallbackInfo，require=0：目标类/方法名不命中就静默跳过，不阻断启动。
 * 命中时只发一个"标签已到达"信号，由 ServerDataEvents 重采注册表/标签快照。
 *
 * 待 Runner 实证：各节点 configuration 监听器类名与 handleUpdateTags/onSynchronizeTags 方法名。
 */
//#if MC >= 26010
//$$ @Mixin(targets = "net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl", remap = false)
//#else
@Mixin(targets = "net.minecraft.client.network.ClientConfigurationPacketListenerImpl")
//#endif
public abstract class ServerConfigurationTagMixin {

    //#if MC >= 26010
    //$$ @Inject(method = "handleUpdateTags", at = @At("RETURN"), remap = false, require = 0)
    //$$ private void altoClefAfterConfigTags(CallbackInfo ci) {
    //$$     ServerDataEvents.registryRefresh();
    //$$ }
    //#else
    @Inject(method = "onSynchronizeTags", at = @At("RETURN"), require = 0)
    private void altoClefAfterConfigTags(CallbackInfo ci) {
        ServerDataEvents.registryRefresh();
    }
    //#endif
}
