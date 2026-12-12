package adris.altoclef.mixins;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.ChunkLoadEvent;
import adris.altoclef.eventbus.events.ChunkUnloadEvent;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//#if MC <= 11701
//$$ import net.minecraft.world.biome.source.BiomeArray;
//#endif

import java.util.BitSet;
import java.util.function.Consumer;

@Mixin(ClientChunkManager.class)
public class LoadChunkMixin {

    /**
     * Loads a chunk from a packet and executes necessary actions.
     *
     * @param x        The x-coordinate of the chunk.
     * @param z        The z-coordinate of the chunk.
     * @param buf      The packet containing the chunk data.
     * @param nbt      The NBT compound of the chunk.
     * @param consumer A consumer for visiting block entities in the chunk.
     * @param ci       The callback info returnable object.
     */
    //#if MC >= 26030
    // 26.3 第四分支：改用 replaceWithPacketData（返回类型/参数表须 javap MC 26.3 定稿）
    // static_verified（方法名），待 :26.3:runClient 实证；不编造 26.3 描述符，故方法体只取返回值的既有通路
    @Inject(
            method = "replaceWithPacketData",
            at = @At("RETURN"),
            require = 0
    )
    private void onLoadChunk(CallbackInfoReturnable<WorldChunk> cir) {
        // Publish a ChunkLoadEvent with the return value of the method as the argument
        EventBus.publish(new ChunkLoadEvent(cir.getReturnValue()));
    }
    //#else
    //$$ @Inject(
    //$$         method = "loadChunkFromPacket",
    //$$         at = @At("RETURN")
    //$$ )
    //#if MC >= 11800
    //$$ private void onLoadChunk(int x, int z, PacketByteBuf buf, NbtCompound nbt, Consumer<net.minecraft.network.packet.s2c.play.ChunkData.BlockEntityVisitor> consumer, CallbackInfoReturnable<WorldChunk> cir) {
    //#elseif MC >= 11701
    //$$ private void onLoadChunk(int x, int z, net.minecraft.world.biome.source.BiomeArray biomes, PacketByteBuf buf, NbtCompound nbt, BitSet bitSet, CallbackInfoReturnable<WorldChunk> cir) {
    //#else
    //$$ private void onLoadChunk(int x, int z, BiomeArray biomes, PacketByteBuf buf, NbtCompound tag, int verticalStripBitmask, boolean complete, CallbackInfoReturnable<WorldChunk> cir) {
    //#endif
    //$$     // Publish a ChunkLoadEvent with the return value of the method as the argument
    //$$     EventBus.publish(new ChunkLoadEvent(cir.getReturnValue()));
    //$$ }
    //#endif

    /**
     * Publishes a ChunkUnloadEvent when a chunk is unloaded.
     *
     * @param pos The position of the unloaded chunk.
     * @param ci  The callback info object.
     */
    //#if MC >= 26030
    // 26.3: unload → drop，static_verified，待 :26.3:runClient 实证
    @Inject(
            method = "drop",
            at = @At("TAIL"),
            require = 0
    )
    //#else
    //$$ @Inject(
    //$$         method = "unload",
    //$$         at = @At("TAIL")
    //$$ )
    //#endif
    //#if MC >= 26030
    // 26.3 drop(ChunkPos) 候选；若 javap 显示无参/带 Level 参数，按实值改签名
    private void onChunkUnload(ChunkPos pos, CallbackInfo ci) {
        EventBus.publish(new ChunkUnloadEvent(pos));
    }
    //#else
    //#if MC > 12001
    //$$ private void onChunkUnload(ChunkPos pos, CallbackInfo ci) {
    //$$     EventBus.publish(new ChunkUnloadEvent(pos));
    //$$ }
    //#else
    //$$ private void onChunkUnload(int x, int z, CallbackInfo ci) {
    //$$     EventBus.publish(new ChunkUnloadEvent(new ChunkPos(x,z)));
    //$$ }
    //#endif
    //#endif
}
