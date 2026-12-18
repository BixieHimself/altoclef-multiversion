/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.compat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;

public final class RecipeViewerCompat {
    private static Boolean emiPresent;
    private static Boolean reiPresent;
    private static Boolean jeiPresent;
    private static Method emiGetHoveredStack;
    private static Method emiInteractionIsEmpty;
    private static Method emiInteractionGetStack;
    private static Method emiIngredientGetEmiStacks;
    private static Method emiStackGetItemStack;
    private static Method emiGetRecipeManager;
    private static Method emiGetRecipesByOutput;
    private static Method emiStackOfItemStack;
    private static Method emiRecipeGetInputs;
    private static Method emiRecipeGetOutputs;
    private static Method emiRecipeGetId;
    private static Method emiRecipeGetCategory;
    private static Method emiCategoryGetId;

    private RecipeViewerCompat() {
    }

    public static ItemStack getHoveredStack() {
        ItemStack emi = RecipeViewerCompat.getEmiHoveredStack();
        if (!emi.isEmpty()) {
            return emi;
        }
        ItemStack rei = RecipeViewerCompat.getReiHoveredStack();
        if (!rei.isEmpty()) {
            return rei;
        }
        return RecipeViewerCompat.getJeiHoveredStack();
    }

    public static List<ItemStack> getIngredientsForOutput(ItemStack result) {
        if (result == null || result.isEmpty()) {
            return List.of();
        }
        ArrayList<ItemStack> out = new ArrayList<ItemStack>();
        for (ListedRecipe recipe : RecipeViewerCompat.listEmiRecipesForOutput(result)) {
            out.addAll(recipe.ingredients());
        }
        return out;
    }

    public static List<ListedRecipe> listRecipesForOutput(ItemStack result) {
        if (result == null || result.isEmpty()) {
            return List.of();
        }
        return RecipeViewerCompat.listEmiRecipesForOutput(result);
    }

    private static boolean isEmiPresent() {
        if (emiPresent == null) {
            emiPresent = RecipeViewerCompat.classExists("dev.emi.emi.api.EmiApi");
        }
        return emiPresent;
    }

    private static boolean isReiPresent() {
        if (reiPresent == null) {
            reiPresent = RecipeViewerCompat.classExists("me.shedaniel.rei.api.client.REIRuntime");
        }
        return reiPresent;
    }

    private static boolean isJeiPresent() {
        if (jeiPresent == null) {
            jeiPresent = RecipeViewerCompat.classExists("mezz.jei.common.Internal") || RecipeViewerCompat.classExists("mezz.jei.api.runtime.IJeiRuntime");
        }
        return jeiPresent;
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name, false, RecipeViewerCompat.class.getClassLoader());
            return true;
        }
        catch (Throwable t) {
            return false;
        }
    }

    private static ItemStack getEmiHoveredStack() {
        if (!RecipeViewerCompat.isEmiPresent()) {
            return ItemStack.EMPTY;
        }
        try {
            RecipeViewerCompat.ensureEmiHoverMethods();
            Object interaction = emiGetHoveredStack.invoke(null, Boolean.TRUE);
            if (interaction == null || Boolean.TRUE.equals(emiInteractionIsEmpty.invoke(interaction, new Object[0]))) {
                return ItemStack.EMPTY;
            }
            Object ingredient = emiInteractionGetStack.invoke(interaction, new Object[0]);
            return RecipeViewerCompat.firstItemStackFromEmiIngredient(ingredient);
        }
        catch (Throwable t) {
            return ItemStack.EMPTY;
        }
    }

    private static List<ListedRecipe> listEmiRecipesForOutput(ItemStack result) {
        if (!RecipeViewerCompat.isEmiPresent()) {
            return List.of();
        }
        try {
            RecipeViewerCompat.ensureEmiHoverMethods();
            RecipeViewerCompat.ensureEmiRecipeMethods();
            Object emiStack = emiStackOfItemStack.invoke(null, result);
            Object manager = emiGetRecipeManager.invoke(null, new Object[0]);
            Collection recipes = (Collection)emiGetRecipesByOutput.invoke(manager, emiStack);
            if (recipes == null || recipes.isEmpty()) {
                return List.of();
            }
            ArrayList<ListedRecipe> listed = new ArrayList<ListedRecipe>();
            int index = 0;
            for (Object recipe : recipes) {
                if (!RecipeViewerCompat.isRealProductionRecipe(recipe, result)) {
                    ++index;
                    continue;
                }
                List inputs = (List)emiRecipeGetInputs.invoke(recipe, new Object[0]);
                ArrayList<ItemStack> ingredients = new ArrayList<ItemStack>();
                boolean invalid = false;
                if (inputs != null) {
                    for (Object input : inputs) {
                        ItemStack stack = RecipeViewerCompat.firstItemStackFromEmiIngredient(input);
                        if (stack.isEmpty()) continue;
                        if (ItemStack.isSameItem((ItemStack)stack, (ItemStack)result)) {
                            invalid = true;
                            break;
                        }
                        ingredients.add(stack.copyWithCount(1));
                    }
                }
                if (invalid || ingredients.isEmpty()) {
                    ++index;
                    continue;
                }
                String id = "emi:" + index;
                try {
                    Object recipeId = emiRecipeGetId.invoke(recipe, new Object[0]);
                    if (recipeId != null) {
                        id = "emi:" + String.valueOf(recipeId);
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                listed.add(new ListedRecipe(id, ingredients));
                ++index;
            }
            return listed;
        }
        catch (Throwable t) {
            return List.of();
        }
    }

    private static boolean isRealProductionRecipe(Object recipe, ItemStack result) throws Exception {
        if (!RecipeViewerCompat.recipeOutputsMatch(recipe, result)) {
            return false;
        }
        Object category = emiRecipeGetCategory.invoke(recipe, new Object[0]);
        if (category == null) {
            return false;
        }
        Object categoryId = emiCategoryGetId.invoke(category, new Object[0]);
        if (categoryId == null) {
            return false;
        }
        return RecipeViewerCompat.isAllowedRecipeCategory(String.valueOf(categoryId));
    }

    private static boolean recipeOutputsMatch(Object recipe, ItemStack result) throws Exception {
        List outputs = (List)emiRecipeGetOutputs.invoke(recipe, new Object[0]);
        if (outputs == null || outputs.isEmpty()) {
            return false;
        }
        for (Object output : outputs) {
            ItemStack stack = RecipeViewerCompat.firstItemStackFromEmiIngredient(output);
            if (stack.isEmpty() || !ItemStack.isSameItem((ItemStack)stack, (ItemStack)result)) continue;
            return true;
        }
        return false;
    }

    private static boolean isAllowedRecipeCategory(String categoryId) {
        String id = categoryId.toLowerCase(Locale.ROOT);
        if (id.contains("uncraft") || id.contains("info") || id.contains("world") || id.contains(":tag")) {
            return false;
        }
        return id.endsWith(":crafting") || id.equals("crafting") || id.endsWith(":smelting") || id.endsWith(":blasting") || id.endsWith(":smoking") || id.endsWith(":campfire_cooking") || id.endsWith(":stonecutting") || id.contains("smithing");
    }

    private static ItemStack firstItemStackFromEmiIngredient(Object ingredient) throws Exception {
        ItemStack stack;
        if (ingredient == null) {
            return ItemStack.EMPTY;
        }
        List stacks = (List)emiIngredientGetEmiStacks.invoke(ingredient, new Object[0]);
        if (stacks == null || stacks.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Object emiStack = stacks.get(0);
        Object item = emiStackGetItemStack.invoke(emiStack, new Object[0]);
        if (item instanceof ItemStack && !(stack = (ItemStack)item).isEmpty()) {
            return stack;
        }
        return ItemStack.EMPTY;
    }

    private static void ensureEmiHoverMethods() throws Exception {
        if (emiGetHoveredStack != null) {
            return;
        }
        Class<?> api = Class.forName("dev.emi.emi.api.EmiApi");
        emiGetHoveredStack = api.getMethod("getHoveredStack", Boolean.TYPE);
        Class<?> interaction = Class.forName("dev.emi.emi.api.stack.EmiStackInteraction");
        emiInteractionIsEmpty = interaction.getMethod("isEmpty", new Class[0]);
        emiInteractionGetStack = interaction.getMethod("getStack", new Class[0]);
        Class<?> ingredient = Class.forName("dev.emi.emi.api.stack.EmiIngredient");
        emiIngredientGetEmiStacks = ingredient.getMethod("getEmiStacks", new Class[0]);
        Class<?> emiStack = Class.forName("dev.emi.emi.api.stack.EmiStack");
        emiStackGetItemStack = emiStack.getMethod("getItemStack", new Class[0]);
    }

    private static void ensureEmiRecipeMethods() throws Exception {
        if (emiGetRecipeManager != null) {
            return;
        }
        Class<?> api = Class.forName("dev.emi.emi.api.EmiApi");
        emiGetRecipeManager = api.getMethod("getRecipeManager", new Class[0]);
        Class<?> manager = Class.forName("dev.emi.emi.api.recipe.EmiRecipeManager");
        Class<?> emiStack = Class.forName("dev.emi.emi.api.stack.EmiStack");
        emiGetRecipesByOutput = manager.getMethod("getRecipesByOutput", emiStack);
        emiStackOfItemStack = emiStack.getMethod("of", ItemStack.class);
        Class<?> recipe = Class.forName("dev.emi.emi.api.recipe.EmiRecipe");
        emiRecipeGetInputs = recipe.getMethod("getInputs", new Class[0]);
        emiRecipeGetOutputs = recipe.getMethod("getOutputs", new Class[0]);
        emiRecipeGetId = recipe.getMethod("getId", new Class[0]);
        emiRecipeGetCategory = recipe.getMethod("getCategory", new Class[0]);
        Class<?> category = Class.forName("dev.emi.emi.api.recipe.EmiRecipeCategory");
        emiCategoryGetId = category.getMethod("getId", new Class[0]);
    }

    private static ItemStack getReiHoveredStack() {
        if (!RecipeViewerCompat.isReiPresent()) {
            return ItemStack.EMPTY;
        }
        try {
            ItemStack stack;
            Optional optional;
            Class<?> runtimeClass = Class.forName("me.shedaniel.rei.api.client.REIRuntime");
            Object runtime = runtimeClass.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object overlayOpt = runtimeClass.getMethod("getOverlay", new Class[0]).invoke(runtime, new Object[0]);
            if (!(overlayOpt instanceof Optional) || (optional = (Optional)overlayOpt).isEmpty()) {
                return ItemStack.EMPTY;
            }
            Object overlay = optional.get();
            Method getEntry = RecipeViewerCompat.findNoArgMethod(overlay.getClass(), "getFocusedEntry", "getEntryUnderMouse", "getFocusedStack");
            if (getEntry == null) {
                return ItemStack.EMPTY;
            }
            Object entry = getEntry.invoke(overlay, new Object[0]);
            if (entry instanceof Optional) {
                Optional entryOpt = (Optional)entry;
                if (entryOpt.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                entry = entryOpt.get();
            }
            if (entry == null) {
                return ItemStack.EMPTY;
            }
            Object value = entry.getClass().getMethod("getValue", new Class[0]).invoke(entry, new Object[0]);
            if (value instanceof ItemStack && !(stack = (ItemStack)value).isEmpty()) {
                return stack;
            }
            try {
                ItemStack stack2;
                Object cheated = entry.getClass().getMethod("cheats", new Class[0]).invoke(entry, new Object[0]);
                Object cheatedValue = cheated.getClass().getMethod("getValue", new Class[0]).invoke(cheated, new Object[0]);
                if (cheatedValue instanceof ItemStack && !(stack2 = (ItemStack)cheatedValue).isEmpty()) {
                    return stack2;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            return ItemStack.EMPTY;
        }
        catch (Throwable t) {
            return ItemStack.EMPTY;
        }
    }

    private static ItemStack getJeiHoveredStack() {
        if (!RecipeViewerCompat.isJeiPresent()) {
            return ItemStack.EMPTY;
        }
        try {
            Object runtime = null;
            try {
                Class<?> internal = Class.forName("mezz.jei.common.Internal");
                runtime = internal.getMethod("getRuntime", new Class[0]).invoke(null, new Object[0]);
            }
            catch (Throwable internal) {
                // empty catch block
            }
            if (runtime == null) {
                return ItemStack.EMPTY;
            }
            Object overlay = runtime.getClass().getMethod("getIngredientListOverlay", new Class[0]).invoke(runtime, new Object[0]);
            try {
                Object typed = overlay.getClass().getMethod("getIngredientUnderMouse", Class.class).invoke(overlay, ItemStack.class);
                ItemStack stack = RecipeViewerCompat.unwrapItemStack(typed);
                if (!stack.isEmpty()) {
                    return stack;
                }
            }
            catch (Throwable typed) {
                // empty catch block
            }
            Object under = overlay.getClass().getMethod("getIngredientUnderMouse", new Class[0]).invoke(overlay, new Object[0]);
            return RecipeViewerCompat.unwrapItemStack(under);
        }
        catch (Throwable t) {
            return ItemStack.EMPTY;
        }
    }

    private static ItemStack unwrapItemStack(Object value) {
        ItemStack stack;
        Object t;
        Optional opt;
        ItemStack stack2;
        if (value instanceof ItemStack && !(stack2 = (ItemStack)value).isEmpty()) {
            return stack2;
        }
        if (value instanceof Optional && (opt = (Optional)value).isPresent() && (t = opt.get()) instanceof ItemStack && !(stack = (ItemStack)t).isEmpty()) {
            return stack;
        }
        return ItemStack.EMPTY;
    }

    private static Method findNoArgMethod(Class<?> type, String ... names) {
        for (String name : names) {
            try {
                return type.getMethod(name, new Class[0]);
            }
            catch (NoSuchMethodException noSuchMethodException) {
            }
        }
        for (Method method : type.getMethods()) {
            for (String name : names) {
                if (!method.getName().equals(name) || method.getParameterCount() != 0) continue;
                return method;
            }
        }
        return null;
    }

    public record ListedRecipe(String id, List<ItemStack> ingredients) {
    }
}

