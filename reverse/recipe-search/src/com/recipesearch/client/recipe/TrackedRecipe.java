/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public final class TrackedRecipe {
    private final String id;
    private final ItemStack result;
    private final List<ItemStack> ingredients;
    private final List<Ingredient> ingredientMatchers;
    private boolean enabled = true;

    public TrackedRecipe(String id, ItemStack result, List<ItemStack> ingredients) {
        this(id, result, ingredients, List.of());
    }

    public TrackedRecipe(String id, ItemStack result, List<ItemStack> ingredients, List<Ingredient> ingredientMatchers) {
        this.id = id;
        this.result = result.copy();
        this.ingredients = new ArrayList<ItemStack>();
        for (ItemStack stack : ingredients) {
            if (stack.isEmpty()) continue;
            this.ingredients.add(stack.copy());
        }
        this.ingredientMatchers = List.copyOf(ingredientMatchers);
    }

    public String id() {
        return this.id;
    }

    public ItemStack result() {
        return this.result;
    }

    public List<ItemStack> ingredients() {
        return this.ingredients;
    }

    public List<Ingredient> ingredientsAsIngredients() {
        return this.ingredientMatchers;
    }

    public boolean enabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggleEnabled() {
        this.enabled = !this.enabled;
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (Ingredient ingredient : this.ingredientMatchers) {
            if (!ingredient.test(stack)) continue;
            return true;
        }
        for (ItemStack itemStack : this.ingredients) {
            if (!ItemStack.isSameItem((ItemStack)itemStack, (ItemStack)stack)) continue;
            return true;
        }
        return false;
    }
}

