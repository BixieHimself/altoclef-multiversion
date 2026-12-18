/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.mixin;

import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={RecipeBookPage.class})
public interface RecipeBookPageAccessor {
    @Accessor(value="hoveredButton")
    public @Nullable RecipeButton getHoveredButton();
}

