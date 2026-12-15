package adris.altoclef.mixins;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.ClientRenderEvent;
import adris.altoclef.multiversion.DrawContextWrapper;
import adris.altoclef.multiversion.Ver;
//#if MC < 26030
// 26.3 的 official 名域不使用这些 Yarn 类；未隔离的 import 会让 :26.3:compileJava 直接
// 报 "package does not exist"（其余通用类名的迁移由 preprocessor mapping 文件承担）。
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
//#endif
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
    // 26.3 大分叉：目标类 Hud，注入点 extractRenderState(GuiGraphicsExtractor, DeltaTracker, …)。
    // 在 javap 实证真实描述符前不写 @Inject：handler 签名不匹配的校验错误不受 require=0 保护，
    // 空实现 + 错签名是最差组合。26.3 暂不发布 ClientRenderEvent，实证后按真签名补回。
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
