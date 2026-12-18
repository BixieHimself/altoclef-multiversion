/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.recipe;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.jspecify.annotations.Nullable;

public final class HoveredRecipeTracker {
    private static final int KEEP_TICKS = 40;
    private static @Nullable HoverData current;
    private static int ticksRemaining;

    private HoveredRecipeTracker() {
    }

    public static void clear() {
        current = null;
        ticksRemaining = 0;
    }

    public static void tick() {
        if (ticksRemaining > 0 && --ticksRemaining == 0) {
            current = null;
        }
    }

    public static void setFromButton(RecipeButton button, ContextMap context) {
        if (button == null || !button.visible) {
            return;
        }
        try {
            List results;
            RecipeDisplayId id = button.getCurrentRecipe();
            if (id == null) {
                return;
            }
            RecipeCollection collection = button.getCollection();
            RecipeDisplayEntry entry = HoveredRecipeTracker.findEntry(collection, id);
            ItemStack result = button.getDisplayStack();
            if (entry != null && !(results = entry.resultItems(context)).isEmpty()) {
                result = (ItemStack)results.get(0);
            }
            if (result == null || result.isEmpty()) {
                return;
            }
            String itemId = String.valueOf(BuiltInRegistries.ITEM.getKey((Object)result.getItem()));
            current = new HoverData(id.index() + ":" + itemId, id, entry, result.copy(), context);
            ticksRemaining = 40;
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public static void setManual(String stableId, ItemStack result, @Nullable RecipeDisplayEntry entry, ContextMap context) {
        current = new HoverData(stableId, entry != null ? entry.id() : null, entry, result.copy(), context);
        ticksRemaining = 40;
    }

    public static @Nullable HoverData get() {
        return current;
    }

    private static @Nullable RecipeDisplayEntry findEntry(RecipeCollection collection, RecipeDisplayId id) {
        if (collection == null || id == null) {
            return null;
        }
        for (RecipeDisplayEntry entry : collection.getRecipes()) {
            if (!entry.id().equals((Object)id)) continue;
            return entry;
        }
        return null;
    }

    public record HoverData(String stableId, @Nullable RecipeDisplayId displayId, @Nullable RecipeDisplayEntry entry, ItemStack result, ContextMap context) {
    }
}

