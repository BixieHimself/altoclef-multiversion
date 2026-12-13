package adris.altoclef.mixins;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*
 * 连接生命周期：等价于 ClientPlayConnectionEvents.JOIN / DISCONNECT 的时序，但用 mixin 实现，
 * 以免依赖 Fabric API 事件注册时机（JOIN 事件在 onGameJoin 末尾派发，DISCONNECT 在清理前）。
 *
 * Hook（official 名，十节点同名，loom 重映射到 Intermediary）：
 *  ClientPlayNetworkHandler.onGameJoin(ClientboundGameProfilePacket)      @At("RETURN") -> joined()
 *  ClientPlayNetworkHandler.onDisconnected(Component / DisconnectionDetails) @At("HEAD") -> disconnect()
 * Yarn：onGameJoin(GameJoinS2CPacket) / onDisconnected(Text)；1.21.11 mojmap 与 26.x official
 * 名同 official，26.x 走 remap = false。
 *
 * joined() 内部：置 connected、重放 JOIN 前缓存的标签包、重采注册表快照并发布
 * REGISTRY_SNAPSHOT_READY（经 ServerDataEvents -> EventApi）；disconnect() 内部：清快照、
 * cheatGranted=false、发布 GAME_DISCONNECT。注入体不碰 MC 业务对象，不写死任何 ID。
 *
 * 待 javap/Runner 实证：
 *  - onDisconnected 的参数类型在 1.21.9+ 由 Component 改为 DisconnectionDetails（本注入不读参数，
 *    但描述符必须匹配）；若某节点签名不同，需按 MC >= 12109 另开宏分支换参数类（当前未实证，不预写）；
 *  - onGameJoin 在 1.21.2+ 是否仍为 ClientboundGameProfilePacket 入参（RETURN 注入不依赖局部变量）。
 */
//#if MC >= 26010
//$$ @Mixin(value = net.minecraft.client.multiplayer.ClientPacketListener.class, remap = false)
//#else
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
//#endif
public abstract class ServerConnectionLifecycleMixin {

    //#if MC >= 26010
    //$$ @Inject(method = "onGameJoin", at = @At("RETURN"))
    //$$ private void altoClefOnJoin(net.minecraft.network.protocol.game.ClientboundGameProfilePacket packet,
    //$$                             CallbackInfo ci) {
    //$$     ServerDataEvents.joined();
    //$$ }
    //$$
    //$$ @Inject(method = "onDisconnected", at = @At("HEAD"))
    //$$ private void altoClefOnDisconnect(net.minecraft.network.disconnection.DisconnectionDetails reason,
    //$$                                   CallbackInfo ci) {
    //$$     ServerDataEvents.disconnect();
    //$$ }
    //#else
    @Inject(method = "onGameJoin", at = @At("RETURN"))
    private void altoClefOnJoin(net.minecraft.network.protocol.game.ClientboundGameProfilePacket packet,
                                CallbackInfo ci) {
        ServerDataEvents.joined();
    }

    @Inject(method = "onDisconnected", at = @At("HEAD"))
    private void altoClefOnDisconnect(net.minecraft.network.chat.Component reason, CallbackInfo ci) {
        ServerDataEvents.disconnect();
    }
    //#endif
}
