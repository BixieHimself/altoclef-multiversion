/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.gui;

import com.recipesearch.client.KeybindTexts;
import com.recipesearch.client.RecipeSearchHighlightClient;
import com.recipesearch.client.gui.CraftSearchScreen;
import com.recipesearch.client.recipe.SearchManager;
import com.recipesearch.client.recipe.TrackedRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class TrackedRecipesScreen
extends Screen {
    private static final int PANEL_WIDTH = 384;
    private static final int ROW_HEIGHT = 52;
    private static final int BTN_H = 20;
    private static final int GAP = 6;
    private static final int PAD = 8;
    private static final int ACTION_BTN_W = 74;
    private static final int TEXT_WHITE = -1;
    private static final int TEXT_GRAY = -3355444;
    private static final int TEXT_GREEN = -8585318;
    private static final int TEXT_ORANGE = -21914;
    private static final int ROW_BG = -871099372;
    private final @Nullable Screen parent;
    private final List<TrackedRecipe> view = new ArrayList<TrackedRecipe>();
    private int scroll;
    private int listTop;
    private int listLeft;

    public TrackedRecipesScreen(@Nullable Screen parent) {
        super((Component)Component.translatable((String)"recipe-search-highlight.menu.title"));
        this.parent = parent;
    }

    public @Nullable Screen getParent() {
        return this.parent;
    }

    protected void init() {
        int start;
        this.refreshView();
        this.listLeft = (this.width - 384) / 2;
        this.listTop = 52;
        int topY = 24;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.menu.search"), button -> {
            if (this.minecraft != null) {
                this.minecraft.gui.setScreen((Screen)new CraftSearchScreen(this));
            }
        }).bounds(this.listLeft, topY, 384, 20).build());
        int bottomY = this.height - 32;
        int bottomBtnW = 124;
        int x0 = this.listLeft;
        int x1 = this.listLeft + bottomBtnW + 6;
        int x2 = this.listLeft + (bottomBtnW + 6) * 2;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.menu.pause_all"), button -> {
            SearchManager.get().togglePauseAll();
            this.rebuildWidgets();
        }).bounds(x0, bottomY, bottomBtnW, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.menu.clear_all"), button -> {
            SearchManager.get().clear();
            this.rebuildWidgets();
        }).bounds(x1, bottomY, bottomBtnW, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.menu.close"), button -> this.onClose()).bounds(x2, bottomY, bottomBtnW, 20).build());
        int maxRows = this.visibleRows();
        this.scroll = start = Math.min(this.scroll, Math.max(0, this.view.size() - maxRows));
        int actionsRight = this.listLeft + 384 - 8;
        int removeX = actionsRight - 74;
        int statusX = removeX - 6 - 74;
        int btnYOffset = 16;
        for (int i = 0; i < maxRows && start + i < this.view.size(); ++i) {
            TrackedRecipe recipe = this.view.get(start + i);
            int rowY = this.listTop + i * 52;
            int btnY = rowY + btnYOffset;
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)TrackedRecipesScreen.statusLabel(recipe), button -> {
                recipe.toggleEnabled();
                button.setMessage(TrackedRecipesScreen.statusLabel(recipe));
            }).bounds(statusX, btnY, 74, 20).build());
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.menu.remove"), button -> {
                SearchManager.get().remove(recipe.id());
                this.rebuildWidgets();
            }).bounds(removeX, btnY, 74, 20).build());
        }
    }

    private int visibleRows() {
        return Math.max(1, (this.height - 120) / 52);
    }

    private static Component statusLabel(TrackedRecipe recipe) {
        return recipe.enabled() ? Component.translatable((String)"recipe-search-highlight.menu.enabled") : Component.translatable((String)"recipe-search-highlight.menu.disabled");
    }

    private void refreshView() {
        this.view.clear();
        this.view.addAll(SearchManager.get().all());
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxRows = this.visibleRows();
        int maxScroll = Math.max(0, this.view.size() - maxRows);
        if (maxScroll > 0) {
            this.scroll = Math.max(0, Math.min(maxScroll, this.scroll - (int)Math.signum(scrollY)));
            this.rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 8, -1);
        if (this.view.isEmpty()) {
            graphics.centeredText(this.font, (Component)Component.translatable((String)"recipe-search-highlight.menu.empty", (Object[])new Object[]{KeybindTexts.of(RecipeSearchHighlightClient.addRecipeKey)}), this.width / 2, this.listTop + 36, -3355444);
            return;
        }
        int maxRows = this.visibleRows();
        int start = this.scroll;
        int contentRight = this.listLeft + 384 - 8 - 148 - 6 - 6;
        ItemStack hovered = ItemStack.EMPTY;
        block0: for (int i = 0; i < maxRows && start + i < this.view.size(); ++i) {
            TrackedRecipe recipe = this.view.get(start + i);
            int rowY = this.listTop + i * 52;
            graphics.fill(this.listLeft, rowY, contentRight, rowY + 52 - 6, -871099372);
            ItemStack result = recipe.result();
            graphics.item(result, this.listLeft + 8, rowY + 8);
            graphics.itemDecorations(this.font, result, this.listLeft + 8, rowY + 8);
            if (mouseX >= this.listLeft + 8 && mouseX < this.listLeft + 8 + 16 && mouseY >= rowY + 8 && mouseY < rowY + 24) {
                hovered = result;
            }
            graphics.text(this.font, result.getHoverName(), this.listLeft + 8 + 22, rowY + 6, -1, false);
            int infoColor = recipe.enabled() ? -8585318 : -21914;
            graphics.text(this.font, (Component)Component.translatable((String)"recipe-search-highlight.menu.ingredients", (Object[])new Object[]{recipe.ingredients().size()}), this.listLeft + 8 + 22, rowY + 17, infoColor, false);
            int iconX = this.listLeft + 8 + 22;
            int iconY = rowY + 30;
            int shown = 0;
            for (ItemStack ingredient : recipe.ingredients()) {
                if (iconX + 16 > contentRight - 4) {
                    graphics.text(this.font, (Component)Component.literal((String)"+"), iconX, iconY + 4, -3355444, false);
                    continue block0;
                }
                if (shown >= 12) {
                    graphics.text(this.font, (Component)Component.literal((String)"+"), iconX, iconY + 4, -3355444, false);
                    continue block0;
                }
                graphics.item(ingredient, iconX, iconY);
                if (mouseX >= iconX && mouseX < iconX + 16 && mouseY >= iconY && mouseY < iconY + 16) {
                    hovered = ingredient;
                }
                iconX += 18;
                ++shown;
            }
        }
        if (!hovered.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, hovered, mouseX, mouseY);
        }
    }

    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    public boolean isPauseScreen() {
        return false;
    }
}

