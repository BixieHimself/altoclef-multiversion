package adris.altoclef.multiversion.recipemanager;

import net.minecraft.recipe.Recipe;
//#if MC>12001
//#endif
import net.minecraft.util.Identifier;

public record WrappedRecipeEntry(Identifier id, Recipe<?> value) {

    //#if MC>12001
    public Object asRecipe() {
        return RecipeCompat.asRecipeEntry(this);
    }
    //#else
    //$$ public Recipe<?> asRecipe(){
    //$$     return value;
    //$$ }
    //#endif

}
