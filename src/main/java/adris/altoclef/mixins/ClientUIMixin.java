package adris.altoclef.mixins;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.ClientRenderEvent;
import adris.altoclef.multiversion.DrawContextWrapper;
import adris.altoclef.multiversion.Ver;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC >= 26030
// 26.3 大分叉：目标类 InGameHud → Hud，注入点 render → extractRenderState(GuiGraphicsExtractor, DeltaTracker, …)
// static_verified（方法名/类名），待 :26.3:runClient 实证；完整描述符与包路径须 javap MC 26.3 jar 后定稿，
// 本分支故意不写未核实类型，避免编造描述符导致 26.3:compileJava 失败；require=0 保证不注入也不崩
//$$ @Mixin(targets = "net.minecraft.client.gui.Hud", remap = false)
//#else
@Mixin(InGameHud.class)
//#endif
public final class ClientUIMixin {
    //#if MC >= 26030
    @Inject(
            method = "extractRenderState",
            at = @At("TAIL"),
            require = 0
    )
    // 26.3: 方法体待 javap 确认首参（GuiGraphicsExtractor）能否经 DrawContextWrapper 适配后补事件发布；
    // 当前空实现 = 26.3 上不发布 ClientRenderEvent（Chart/Overlay 渲染在 26.3 暂缺），runClient 后修正
    private void clientRender(CallbackInfo ci) {
    }
    //#else
    //$$ @Inject(
    //$$         method = "render",
    //$$         at = @At("TAIL")
    //$$ )
    //#if MC >= 12100
    //$$ private void clientRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
    //$$     EventBus.publish(new ClientRenderEvent(DrawContextWrapper.of(context), Ver.getTickDelta(tickCounter)));
    //$$ }
    //#else
    //#if MC >= 12001
    //$$ private void clientRender(DrawContext obj, float tickDelta, CallbackInfo ci) {
    //#else
    //$$ private void clientRender(MatrixStack obj, float tickDelta, CallbackInfo ci) {
    //#endif
    //$$    EventBus.publish(new ClientRenderEvent(DrawContextWrapper.of(obj), tickDelta));
    //$$ }
    //#endif
    //#endif


}
