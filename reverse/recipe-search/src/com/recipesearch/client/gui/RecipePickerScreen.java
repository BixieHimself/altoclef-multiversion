/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.gui;

import com.recipesearch.client.recipe.RecipeOption;
import com.recipesearch.client.recipe.SearchManager;
import com.recipesearch.client.recipe.TrackedRecipe;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class RecipePickerScreen
extends Screen {
    private static final int PANEL_WIDTH = 384;
    private static final int ROW_HEIGHT = 40;
    private static final int BTN_H = 20;
    private static final int GAP = 6;
    private static final int PAD = 8;
    private static final int ACTION_BTN_W = 90;
    private static final int TEXT_WHITE = -1;
    private static final int TEXT_GRAY = -3355444;
    private static final int ROW_BG = -871099372;
    private final @Nullable Screen parent;
    private final ItemStack result;
    private final List<RecipeOption> options;
    private final RecipeOption allOption;
    private int scroll;
    private int listTop;
    private int listLeft;

    public RecipePickerScreen(@Nullable Screen parent, ItemStack result, List<RecipeOption> options, RecipeOption allOption) {
        super((Component)Component.translatable((String)"recipe-search-highlight.picker.title"));
        this.parent = parent;
        this.result = result.copy();
        this.options = List.copyOf(options);
        this.allOption = allOption;
    }

    protected void init() {
        int start;
        this.listLeft = (this.width - 384) / 2;
        this.listTop = 60;
        int bottomY = this.height - 32;
        int half = 189;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.picker.track_all"), button -> this.track(this.allOption)).bounds(this.listLeft, bottomY, half, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.menu.close"), button -> this.onClose()).bounds(this.listLeft + half + 6, bottomY, half, 20).build());
        int maxRows = this.visibleRows();
        this.scroll = start = Math.min(this.scroll, Math.max(0, this.options.size() - maxRows));
        int trackX = this.listLeft + 384 - 8 - 90;
        int btnYOffset = 10;
        for (int i = 0; i < maxRows && start + i < this.options.size(); ++i) {
            RecipeOption option = this.options.get(start + i);
            int rowY = this.listTop + i * 40;
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.picker.track"), button -> this.track(option)).bounds(trackX, rowY + btnYOffset, 90, 20).build());
        }
    }

    private int visibleRows() {
        return Math.max(1, (this.height - 120) / 40);
    }

    private void track(RecipeOption option) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        TrackedRecipe tracked = new TrackedRecipe(option.id(), this.result, option.ingredients(), option.matchers());
        boolean added = SearchManager.get().addOrUpdate(tracked);
        if (added) {
            this.minecraft.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.added", (Object[])new Object[]{this.result.getHoverName(), option.ingredients().size()}));
        } else {
            this.minecraft.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.already", (Object[])new Object[]{this.result.getHoverName()}));
        }
        this.onClose();
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxRows = this.visibleRows();
        int maxScroll = Math.max(0, this.options.size() - maxRows);
        if (maxScroll > 0) {
            this.scroll = Math.max(0, Math.min(maxScroll, this.scroll - (int)Math.signum(scrollY)));
            this.rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 10, -1);
        graphics.item(this.result, this.width / 2 - 8, 26);
        graphics.itemDecorations(this.font, this.result, this.width / 2 - 8, 26);
        graphics.centeredText(this.font, (Component)Component.translatable((String)"recipe-search-highlight.picker.subtitle", (Object[])new Object[]{this.result.getHoverName(), this.options.size()}), this.width / 2, 46, -3355444);
        int maxRows = this.visibleRows();
        int start = this.scroll;
        int contentRight = this.listLeft + 384 - 8 - 90 - 6;
        block0: for (int i = 0; i < maxRows && start + i < this.options.size(); ++i) {
            RecipeOption option = this.options.get(start + i);
            int rowY = this.listTop + i * 40;
            graphics.fill(this.listLeft, rowY, contentRight, rowY + 40 - 6, -871099372);
            graphics.text(this.font, option.label(), this.listLeft + 8, rowY + 4, -1, false);
            int iconX = this.listLeft + 8;
            int shown = 0;
            for (ItemStack ingredient : option.ingredients()) {
                if (shown >= 10 || iconX + 16 > contentRight - 4) continue block0;
                graphics.item(ingredient, iconX, rowY + 18);
                iconX += 18;
                ++shown;
            }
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

