package adris.altoclef.mixins;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.BlockPlaceEvent;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public class WorldBlockModifiedMixin {

    @Unique
    private static boolean hasBlock(BlockState state, BlockPos pos) {
        return !state.isAir() && state.isSolidBlock(MinecraftClient.getInstance().world, pos);
    }

    //#if MC >= 26030
    // 26.3 候选：setBlocksDirty / onBlockStateChanged（N 线中置信、static_verified）
    // 两个候选各挂一条 require=0，runClient 日志断言实际命中哪一条后删掉另一条；待 :26.3:runClient 实证
    @Inject(
            method = "setBlocksDirty",
            at = @At("HEAD"),
            require = 0
    )
    //#else
    //$$ @Inject(
    //$$         method = "onBlockChanged",
    //$$         at = @At("HEAD")
    //$$ )
    //#endif
    public void onBlockWasChanged(BlockPos pos, BlockState oldBlock, BlockState newBlock, CallbackInfo ci) {
        if (!hasBlock(oldBlock, pos) && hasBlock(newBlock, pos)) {
            BlockPlaceEvent evt = new BlockPlaceEvent(pos, newBlock);
            EventBus.publish(evt);
        }
    }

    //#if MC >= 26030
    // 备选注入点 onBlockStateChanged（static_verified，待 :26.3:runClient 实证）
    @Inject(
            method = "onBlockStateChanged",
            at = @At("HEAD"),
            require = 0
    )
    private void onBlockStateChangedHook(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (hasBlock(state, pos)) {
            EventBus.publish(new BlockPlaceEvent(pos, state));
        }
    }
    //#endif

}
