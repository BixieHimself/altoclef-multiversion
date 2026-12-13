package adris.altoclef.multiversion;

import net.minecraft.block.Block;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.Registries;

public class BlockTagVer {


    public static boolean isWool(Block block) {
        //#if MC >= 11802
        return block.getDefaultState().isIn(BlockTags.WOOL);
        //#else
        //$$ return BlockTags.WOOL.contains(block);
        //#endif
    }

}
