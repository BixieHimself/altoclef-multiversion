/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.mixin;

import com.recipesearch.client.recipe.SearchManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={AbstractContainerScreen.class})
public abstract class AbstractContainerScreenMixin {
    @Inject(method={"extractSlot"}, at={@At(value="HEAD")})
    private void recipeSearch$highlightMatchingSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (!SearchManager.get().isSearching() || !slot.isActive()) {
            return;
        }
        ItemStack stack = slot.getItem();
        if (stack.isEmpty() || !SearchManager.get().matchesStack(stack)) {
            return;
        }
        int x = slot.x;
        int y = slot.y;
        graphics.fill(x, y, x + 16, y + 16, -1427598310);
        graphics.fill(x - 1, y - 1, x + 17, y, -14249);
        graphics.fill(x - 1, y + 16, x + 17, y + 17, -14249);
        graphics.fill(x - 1, y - 1, x, y + 17, -14249);
        graphics.fill(x + 16, y - 1, x + 17, y + 17, -14249);
    }
}

