package adris.altoclef.multiversion;
import adris.altoclef.multiversion.recipemanager.RecipeCompat;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Recipe;
import net.minecraft.world.World;

public class RecipeVer {



    public static ItemStack getOutput(Recipe<?> recipe, World world) {
        //#if MC >= 11904
        return RecipeCompat.resultStack(recipe, world);
        //#else
        //$$ return recipe.getOutput();
        //#endif
    }


}
