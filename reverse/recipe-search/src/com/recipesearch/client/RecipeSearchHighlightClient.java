/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.recipesearch.client.cache.ContainerCache;
import com.recipesearch.client.gui.RecipePickerScreen;
import com.recipesearch.client.gui.TrackedRecipesScreen;
import com.recipesearch.client.recipe.FullRecipeIndex;
import com.recipesearch.client.recipe.HoverResolver;
import com.recipesearch.client.recipe.HoveredRecipeTracker;
import com.recipesearch.client.recipe.RecipeIngredientExtractor;
import com.recipesearch.client.recipe.RecipeOption;
import com.recipesearch.client.recipe.SearchManager;
import com.recipesearch.client.recipe.TrackedRecipe;
import com.recipesearch.client.render.HighlightRenderer;
import com.recipesearch.client.render.SearchHud;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;

public class RecipeSearchHighlightClient
implements ClientModInitializer {
    public static final String MOD_ID = "recipe-search-highlight";
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register((Identifier)Identifier.fromNamespaceAndPath((String)"recipe-search-highlight", (String)"main"));
    public static KeyMapping addRecipeKey;
    public static KeyMapping openMenuKey;
    public static KeyMapping pauseAllKey;
    public static KeyMapping clearAllKey;
    private static boolean addWasDown;
    private static boolean menuWasDown;
    private static boolean pauseWasDown;
    private static boolean clearWasDown;

    public void onInitializeClient() {
        addRecipeKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.recipe-search-highlight.add", 90, CATEGORY));
        openMenuKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.recipe-search-highlight.open_menu", 344, CATEGORY));
        pauseAllKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.recipe-search-highlight.pause_all", 80, CATEGORY));
        clearAllKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.recipe-search-highlight.clear_all", 88, CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(RecipeSearchHighlightClient::onEndTick);
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"hint"), SearchHud::render);
        LevelRenderEvents.BEFORE_GIZMOS.register(HighlightRenderer::render);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FullRecipeIndex.invalidate());
        ResourceManagerHelper.get((PackType)PackType.CLIENT_RESOURCES).registerReloadListener((IdentifiableResourceReloadListener)new SimpleSynchronousResourceReloadListener(this){
            {
                Objects.requireNonNull(this$0);
            }

            public Identifier getFabricId() {
                return Identifier.fromNamespaceAndPath((String)RecipeSearchHighlightClient.MOD_ID, (String)"full_recipes");
            }

            public void onResourceManagerReload(ResourceManager resourceManager) {
                FullRecipeIndex.onResourcesReloaded();
            }
        });
    }

    private static void onEndTick(Minecraft client) {
        if (client.player == null || client.getWindow() == null) {
            return;
        }
        if (!RecipeSearchHighlightClient.allowKeybinds(client)) {
            addWasDown = RecipeSearchHighlightClient.isBoundKeyDown(client, addRecipeKey);
            menuWasDown = RecipeSearchHighlightClient.isBoundKeyDown(client, openMenuKey);
            pauseWasDown = RecipeSearchHighlightClient.isBoundKeyDown(client, pauseAllKey);
            clearWasDown = RecipeSearchHighlightClient.isBoundKeyDown(client, clearAllKey);
            ContainerCache.tick(client);
            HoveredRecipeTracker.tick();
            return;
        }
        boolean addDown = RecipeSearchHighlightClient.isBoundKeyDown(client, addRecipeKey);
        if (addDown && !addWasDown) {
            RecipeSearchHighlightClient.tryAddHoveredRecipe(client);
        }
        addWasDown = addDown;
        boolean menuDown = RecipeSearchHighlightClient.isBoundKeyDown(client, openMenuKey);
        if (menuDown && !menuWasDown) {
            RecipeSearchHighlightClient.toggleMenu(client);
        }
        menuWasDown = menuDown;
        boolean pauseDown = RecipeSearchHighlightClient.isBoundKeyDown(client, pauseAllKey);
        if (pauseDown && !pauseWasDown) {
            RecipeSearchHighlightClient.togglePauseAll(client);
        }
        pauseWasDown = pauseDown;
        boolean clearDown = RecipeSearchHighlightClient.isBoundKeyDown(client, clearAllKey);
        if (clearDown && !clearWasDown) {
            RecipeSearchHighlightClient.clearAll(client);
        }
        clearWasDown = clearDown;
        ContainerCache.tick(client);
        HoveredRecipeTracker.tick();
    }

    private static boolean allowKeybinds(Minecraft client) {
        Screen screen = client.gui.screen();
        if (screen == null) {
            return true;
        }
        if (screen instanceof AbstractContainerScreen) {
            return true;
        }
        return screen instanceof TrackedRecipesScreen || screen instanceof RecipePickerScreen;
    }

    private static boolean isBoundKeyDown(Minecraft client, KeyMapping mapping) {
        InputConstants.Key key = KeyMappingHelper.getBoundKeyOf((KeyMapping)mapping);
        if (key.getType() != InputConstants.Type.KEYSYM) {
            return false;
        }
        return InputConstants.isKeyDown((Window)client.getWindow(), (int)key.getValue());
    }

    private static void toggleMenu(Minecraft client) {
        if (client.gui.screen() instanceof TrackedRecipesScreen) {
            client.gui.setScreen(((TrackedRecipesScreen)client.gui.screen()).getParent());
            return;
        }
        if (client.gui.screen() instanceof RecipePickerScreen) {
            return;
        }
        if (client.gui.screen() == null || client.gui.screen() instanceof AbstractContainerScreen) {
            client.gui.setScreen((Screen)new TrackedRecipesScreen(client.gui.screen()));
        }
    }

    private static void togglePauseAll(Minecraft client) {
        SearchManager manager = SearchManager.get();
        if (manager.isEmpty()) {
            client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.nothing_to_pause"));
            return;
        }
        boolean resumed = manager.togglePauseAll();
        if (resumed) {
            client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.resumed"));
        } else {
            client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.paused"));
        }
    }

    private static void clearAll(Minecraft client) {
        if (SearchManager.get().isEmpty()) {
            client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.nothing_to_clear"));
            return;
        }
        SearchManager.get().clear();
        client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.cleared"));
        if (client.gui.screen() instanceof TrackedRecipesScreen) {
            client.gui.setScreen((Screen)new TrackedRecipesScreen(((TrackedRecipesScreen)client.gui.screen()).getParent()));
        }
    }

    public static void tryAddHoveredRecipe(Minecraft client) {
        if (client.player == null) {
            return;
        }
        if (client.gui.screen() instanceof RecipePickerScreen) {
            return;
        }
        HoverResolver.Resolved resolved = HoverResolver.resolveForAdd(client);
        if (resolved == null) {
            client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.none"));
            return;
        }
        ItemStack result = resolved.result().copy();
        if (resolved.recipeHover() != null) {
            RecipeIngredientExtractor.Extracted extracted = RecipeIngredientExtractor.extractFull(resolved.recipeHover());
            if (extracted.stacks().isEmpty()) {
                client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.none"));
                return;
            }
            RecipeSearchHighlightClient.addTracked(client, resolved.stableId(), result, extracted);
            return;
        }
        List<RecipeOption> options = RecipeIngredientExtractor.listOptions(result);
        if (options.isEmpty()) {
            client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.none"));
            return;
        }
        if (options.size() == 1) {
            RecipeOption only = options.get(0);
            RecipeSearchHighlightClient.addTracked(client, only.id(), result, new RecipeIngredientExtractor.Extracted(only.ingredients(), only.matchers()));
            return;
        }
        RecipeOption all = RecipeIngredientExtractor.allOption(result, options);
        client.gui.setScreen((Screen)new RecipePickerScreen(client.gui.screen(), result, options, all));
    }

    private static void addTracked(Minecraft client, String id, ItemStack result, RecipeIngredientExtractor.Extracted extracted) {
        TrackedRecipe tracked = new TrackedRecipe(id, result, extracted.stacks(), extracted.matchers());
        boolean added = SearchManager.get().addOrUpdate(tracked);
        if (added) {
            client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.added", (Object[])new Object[]{result.getHoverName(), extracted.stacks().size()}));
        } else {
            client.player.sendOverlayMessage((Component)Component.translatable((String)"recipe-search-highlight.chat.already", (Object[])new Object[]{result.getHoverName()}));
        }
    }
}

