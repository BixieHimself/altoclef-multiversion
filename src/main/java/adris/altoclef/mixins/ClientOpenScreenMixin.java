package adris.altoclef.mixins;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.ScreenOpenEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(MinecraftClient.class)
public final class ClientOpenScreenMixin {
    //#if MC >= 26030
    // 26.3: setScreenAndShow（TenorClef port-26.3-mixins-resolved），static_verified，待 :26.3:runClient 实证
    @Inject(
            method = "setScreenAndShow",
            at = @At("HEAD"),
            require = 0
    )
    //#else
    //$$ @Inject(
    //$$         method = "setScreen",
    //$$         at = @At("HEAD")
    //$$ )
    //#endif
    private void onScreenOpenBegin(@Nullable Screen screen, CallbackInfo ci) {
        EventBus.publish(new ScreenOpenEvent(screen, true));
    }

    //#if MC >= 26030
    // 26.3: setScreenAndShow（TenorClef port-26.3-mixins-resolved），static_verified，待 :26.3:runClient 实证
    @Inject(
            method = "setScreenAndShow",
            at = @At("TAIL"),
            require = 0
    )
    //#else
    //$$ @Inject(
    //$$         method = "setScreen",
    //$$         at = @At("TAIL")
    //$$ )
    //#endif
    private void onScreenOpenEnd(@Nullable Screen screen, CallbackInfo ci) {
        EventBus.publish(new ScreenOpenEvent(screen, false));
    }
}
