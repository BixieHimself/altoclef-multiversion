package adris.altoclef.multiversion;
import adris.altoclef.multiversion.recipemanager.RecipeCompat;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;

public class CraftingRecipeVer {


    @Pattern
    private static ItemStack getOutput(CraftingRecipe craftingRecipe) {
        //#if MC >= 11904
        return RecipeCompat.resultStack(craftingRecipe, null);
        //#else
        //$$ return craftingRecipe.getOutput();
        //#endif
    }

}
