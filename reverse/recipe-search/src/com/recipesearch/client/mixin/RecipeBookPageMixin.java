/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.mixin;

import com.recipesearch.client.mixin.RecipeBookPageAccessor;
import com.recipesearch.client.recipe.HoveredRecipeTracker;
import com.recipesearch.client.recipe.RecipeIngredientExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={RecipeBookPage.class})
public class RecipeBookPageMixin {
    @Inject(method={"extractRenderState"}, at={@At(value="TAIL")})
    private void recipeSearch$captureHover(GuiGraphicsExtractor graphics, int xo, int yo, int mouseX, int mouseY, float a, CallbackInfo ci) {
        RecipeButton hovered = ((RecipeBookPageAccessor)((Object)this)).getHoveredButton();
        if (hovered != null && hovered.visible) {
            HoveredRecipeTracker.setFromButton(hovered, RecipeIngredientExtractor.contextOrLevel());
        }
    }

    @Inject(method={"extractTooltip"}, at={@At(value="HEAD")})
    private void recipeSearch$keepHoverForTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        RecipeButton hovered = ((RecipeBookPageAccessor)((Object)this)).getHoveredButton();
        if (hovered != null && hovered.visible) {
            HoveredRecipeTracker.setFromButton(hovered, RecipeIngredientExtractor.contextOrLevel());
        }
    }
}

