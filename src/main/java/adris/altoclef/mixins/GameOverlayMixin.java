package adris.altoclef.mixins;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.GameOverlayEvent;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC >= 26030
// 26.3 目标类 InGameHud → Hud；方法名 setOverlayMessage 未变（N 线中置信、static_verified）
// 待 :26.3:runClient 实证，require=0 防止 26.3 上未注入即启动失败
//$$ @Mixin(targets = "net.minecraft.client.gui.Hud", remap = false)
//#else
@Mixin(InGameHud.class)
//#endif
public class GameOverlayMixin {

    //#if MC >= 26030
    @Inject(
            method = "setOverlayMessage",
            at = @At("HEAD"),
            require = 0
    )
    //#else
    //$$ @Inject(
    //$$         method = "setOverlayMessage",
    //$$         at = @At("HEAD")
    //$$ )
    //#endif
    public void onSetOverlayMessage(Text message, boolean tinted, CallbackInfo ci) {
        String text = message.getString();
        EventBus.publish(new GameOverlayEvent(text));
    }
}
