/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.recipe;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public record RecipeOption(String id, Component label, List<ItemStack> ingredients, List<Ingredient> matchers) {
    public RecipeOption {
        ingredients = List.copyOf(ingredients);
        matchers = List.copyOf(matchers);
    }
}

