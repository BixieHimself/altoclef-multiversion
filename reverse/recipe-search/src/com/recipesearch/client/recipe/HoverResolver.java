/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.recipe;

import com.recipesearch.client.compat.RecipeViewerCompat;
import com.recipesearch.client.mixin.AbstractContainerScreenAccessor;
import com.recipesearch.client.recipe.HoveredRecipeTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class HoverResolver {
    private HoverResolver() {
    }

    public static boolean hasHoverable(Minecraft client) {
        return !HoverResolver.getViewerOrSlotStack(client).isEmpty() || HoveredRecipeTracker.get() != null;
    }

    public static ItemStack getViewerOrSlotStack(Minecraft client) {
        ItemStack fromViewer = RecipeViewerCompat.getHoveredStack();
        if (!fromViewer.isEmpty()) {
            return fromViewer;
        }
        return HoverResolver.getHoveredSlotStack(client);
    }

    public static ItemStack getHoveredSlotStack(Minecraft client) {
        if (!(client.gui.screen() instanceof AbstractContainerScreen)) {
            return ItemStack.EMPTY;
        }
        Slot slot = ((AbstractContainerScreenAccessor)client.gui.screen()).getHoveredSlot();
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        return slot.getItem();
    }

    public static @Nullable Resolved resolveForAdd(Minecraft client) {
        ItemStack viewerOrSlot = HoverResolver.getViewerOrSlotStack(client);
        if (!viewerOrSlot.isEmpty()) {
            return Resolved.fromStack(viewerOrSlot);
        }
        HoveredRecipeTracker.HoverData recipe = HoveredRecipeTracker.get();
        if (recipe != null) {
            return Resolved.fromRecipe(recipe);
        }
        return null;
    }

    public record Resolved(ItemStack result, String stableId, @Nullable HoveredRecipeTracker.HoverData recipeHover) {
        public static Resolved fromStack(ItemStack stack) {
            ItemStack copy = stack.copyWithCount(1);
            String id = "item:" + String.valueOf(BuiltInRegistries.ITEM.getKey((Object)copy.getItem()));
            return new Resolved(copy, id, null);
        }

        public static Resolved fromRecipe(HoveredRecipeTracker.HoverData hover) {
            return new Resolved(hover.result().copy(), hover.stableId(), hover);
        }
    }
}

