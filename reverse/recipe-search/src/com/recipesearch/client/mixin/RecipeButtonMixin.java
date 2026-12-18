/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.mixin;

import com.recipesearch.client.recipe.HoveredRecipeTracker;
import com.recipesearch.client.recipe.RecipeIngredientExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={RecipeButton.class})
public class RecipeButtonMixin {
    @Inject(method={"extractWidgetRenderState"}, at={@At(value="TAIL")})
    private void recipeSearch$captureHoveredButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        RecipeButton self = (RecipeButton)this;
        if (self.visible && self.isHovered()) {
            try {
                HoveredRecipeTracker.setFromButton(self, RecipeIngredientExtractor.contextOrLevel());
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }
}

