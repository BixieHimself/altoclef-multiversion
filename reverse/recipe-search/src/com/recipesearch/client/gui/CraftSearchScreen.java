/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.gui;

import com.recipesearch.client.gui.RecipePickerScreen;
import com.recipesearch.client.gui.TrackedRecipesScreen;
import com.recipesearch.client.recipe.ItemNameSearch;
import com.recipesearch.client.recipe.RecipeIngredientExtractor;
import com.recipesearch.client.recipe.RecipeOption;
import com.recipesearch.client.recipe.SearchManager;
import com.recipesearch.client.recipe.TrackedRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class CraftSearchScreen
extends Screen {
    private static final int PANEL_WIDTH = 384;
    private static final int ROW_HEIGHT = 28;
    private static final int BTN_H = 20;
    private static final int GAP = 6;
    private static final int PAD = 8;
    private static final int ACTION_BTN_W = 90;
    private static final int TEXT_WHITE = -1;
    private static final int TEXT_GRAY = -3355444;
    private static final int ROW_BG = -871099372;
    private static final int MAX_RESULTS = 80;
    private final @Nullable Screen parent;
    private final List<ItemStack> results = new ArrayList<ItemStack>();
    private EditBox searchBox;
    private int scroll;
    private int listTop;
    private int listLeft;
    private String lastQuery = "";

    public CraftSearchScreen(@Nullable Screen parent) {
        super((Component)Component.translatable((String)"recipe-search-highlight.search.title"));
        this.parent = parent;
    }

    protected void init() {
        ItemNameSearch.invalidateCache();
        this.listLeft = (this.width - 384) / 2;
        this.listTop = 68;
        this.searchBox = new EditBox(this.font, this.listLeft, 36, 384, 20, (Component)Component.translatable((String)"recipe-search-highlight.search.hint"));
        this.searchBox.setMaxLength(64);
        this.searchBox.setValue(this.lastQuery);
        this.searchBox.setResponder(this::onQueryChanged);
        this.searchBox.setHint((Component)Component.translatable((String)"recipe-search-highlight.search.hint"));
        this.addRenderableWidget((GuiEventListener)this.searchBox);
        this.setInitialFocus((GuiEventListener)this.searchBox);
        int bottomY = this.height - 32;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.menu.close"), button -> this.onClose()).bounds(this.listLeft, bottomY, 384, 20).build());
        this.refreshResults(this.searchBox.getValue());
        this.addResultButtons();
    }

    private void onQueryChanged(String value) {
        this.lastQuery = value;
        this.scroll = 0;
        this.refreshResults(value);
        this.rebuildWidgets();
    }

    private void refreshResults(String query) {
        this.results.clear();
        this.results.addAll(ItemNameSearch.search(query, 80));
    }

    private int visibleRows() {
        return Math.max(1, (this.height - 130) / 28);
    }

    private void addResultButtons() {
        int start;
        int maxRows = this.visibleRows();
        this.scroll = start = Math.min(this.scroll, Math.max(0, this.results.size() - maxRows));
        int trackX = this.listLeft + 384 - 8 - 90;
        int btnYOffset = 4;
        for (int i = 0; i < maxRows && start + i < this.results.size(); ++i) {
            ItemStack stack = this.results.get(start + i);
            int rowY = this.listTop + i * 28;
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"recipe-search-highlight.search.track"), button -> this.trackItem(stack)).bounds(trackX, rowY + btnYOffset, 90, 20).build());
        }
    }

    private void trackItem(ItemStack stack) {
        if (this.minecraft == null || this.minecraft.player == null || stack.isEmpty()) {
            return;
        }
        List<RecipeOption> options = RecipeIngredientExtractor.listOptions(stack);
        if (options.isEmpty()) {
            this.minecraft.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.none"));
            return;
        }
        if (options.size() == 1) {
            RecipeOption only = options.get(0);
            TrackedRecipe tracked = new TrackedRecipe(only.id(), stack, only.ingredients(), only.matchers());
            boolean added = SearchManager.get().addOrUpdate(tracked);
            this.minecraft.player.sendOverlayMessage((Component)Component.translatable((String)(added ? "recipe-search-highlight.chat.added" : "recipe-search-highlight.chat.already"), (Object[])new Object[]{stack.getHoverName(), only.ingredients().size()}));
            this.minecraft.gui.setScreen((Screen)(this.parent instanceof TrackedRecipesScreen ? this.parent : new TrackedRecipesScreen(this.parent)));
            return;
        }
        RecipeOption all = RecipeIngredientExtractor.allOption(stack, options);
        Screen pickerParent = this.parent instanceof TrackedRecipesScreen ? this.parent : new TrackedRecipesScreen(this.parent);
        this.minecraft.gui.setScreen((Screen)new RecipePickerScreen(pickerParent, stack, options, all));
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxRows = this.visibleRows();
        int maxScroll = Math.max(0, this.results.size() - maxRows);
        if (maxScroll > 0) {
            this.scroll = Math.max(0, Math.min(maxScroll, this.scroll - (int)Math.signum(scrollY)));
            this.rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 14, -1);
        if (this.lastQuery.isBlank()) {
            graphics.centeredText(this.font, (Component)Component.translatable((String)"recipe-search-highlight.search.type_hint"), this.width / 2, this.listTop + 24, -3355444);
            return;
        }
        if (this.results.isEmpty()) {
            graphics.centeredText(this.font, (Component)Component.translatable((String)"recipe-search-highlight.search.empty"), this.width / 2, this.listTop + 24, -3355444);
            return;
        }
        int maxRows = this.visibleRows();
        int start = this.scroll;
        int contentRight = this.listLeft + 384 - 8 - 90 - 6;
        ItemStack hovered = ItemStack.EMPTY;
        for (int i = 0; i < maxRows && start + i < this.results.size(); ++i) {
            ItemStack stack = this.results.get(start + i);
            int rowY = this.listTop + i * 28;
            graphics.fill(this.listLeft, rowY, contentRight, rowY + 28 - 2, -871099372);
            graphics.item(stack, this.listLeft + 8, rowY + 5);
            graphics.itemDecorations(this.font, stack, this.listLeft + 8, rowY + 5);
            graphics.text(this.font, stack.getHoverName(), this.listLeft + 8 + 22, rowY + 9, -1, false);
            if (mouseX < this.listLeft + 8 || mouseX >= this.listLeft + 8 + 16 || mouseY < rowY + 5 || mouseY >= rowY + 21) continue;
            hovered = stack;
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

