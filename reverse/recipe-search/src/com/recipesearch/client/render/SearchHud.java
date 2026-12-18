/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.render;

import com.recipesearch.client.KeybindTexts;
import com.recipesearch.client.RecipeSearchHighlightClient;
import com.recipesearch.client.recipe.HoverResolver;
import com.recipesearch.client.recipe.SearchManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class SearchHud {
    private static final int TEXT_WHITE = -1;
    private static final int TEXT_CYAN = -6232065;
    private static final int TEXT_GRAY = -5592406;
    private static final int TEXT_ORANGE = -21914;

    private SearchHud() {
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        SearchManager manager;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        Font font = client.font;
        int y = 8;
        if (HoverResolver.hasHoverable(client)) {
            MutableComponent hint = Component.translatable((String)"recipe-search-highlight.hint.add", (Object[])new Object[]{KeybindTexts.of(RecipeSearchHighlightClient.addRecipeKey)});
            graphics.text(font, (Component)hint, 8, y, -1, true);
            y += 12;
        }
        if ((manager = SearchManager.get()).isSearching()) {
            MutableComponent active = Component.translatable((String)"recipe-search-highlight.hud.active", (Object[])new Object[]{manager.activeItems().size(), manager.enabledCount()});
            graphics.text(font, (Component)active, 8, y, -6232065, true);
            graphics.text(font, (Component)Component.translatable((String)"recipe-search-highlight.hud.cache_hint"), 8, y += 12, -5592406, true);
        } else if (manager.hasTracked()) {
            graphics.text(font, (Component)Component.translatable((String)"recipe-search-highlight.hud.paused", (Object[])new Object[]{manager.totalCount(), KeybindTexts.of(RecipeSearchHighlightClient.pauseAllKey)}), 8, y, -21914, true);
        }
    }
}

