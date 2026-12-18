/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.recipe;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.context.ContextMap;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public final class FullRecipeIndex {
    private static @Nullable RecipeManager localManager;
    private static @Nullable Set<Item> craftableOutputs;
    private static int localManagerEpoch;
    private static int resourceEpoch;

    private FullRecipeIndex() {
    }

    public static void invalidate() {
        localManager = null;
        craftableOutputs = null;
        localManagerEpoch = -1;
    }

    public static Collection<RecipeHolder<?>> allRecipes() {
        Minecraft client = Minecraft.getInstance();
        IntegratedServer server = client.getSingleplayerServer();
        if (server != null) {
            return server.getRecipeManager().getRecipes();
        }
        RecipeManager local = FullRecipeIndex.ensureLocal(client);
        return local != null ? local.getRecipes() : List.of();
    }

    public static Set<Item> craftableOutputItems() {
        if (craftableOutputs != null) {
            return craftableOutputs;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return Set.of();
        }
        ContextMap context = SlotDisplayContext.fromLevel((Level)client.level);
        HashSet<Item> out = new HashSet<Item>();
        for (RecipeHolder<?> holder : FullRecipeIndex.allRecipes()) {
            if (!FullRecipeIndex.isProductionRecipe(holder.value())) continue;
            for (ItemStack stack : FullRecipeIndex.resultStacks(holder.value(), context)) {
                if (stack.isEmpty()) continue;
                out.add(stack.getItem());
            }
        }
        craftableOutputs = Collections.unmodifiableSet(out);
        return craftableOutputs;
    }

    public static List<Listed> listForOutput(ItemStack wanted) {
        if (wanted == null || wanted.isEmpty()) {
            return List.of();
        }
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return List.of();
        }
        ContextMap context = SlotDisplayContext.fromLevel((Level)client.level);
        ArrayList<Listed> listed = new ArrayList<Listed>();
        for (RecipeHolder<?> holder : FullRecipeIndex.allRecipes()) {
            ExtractedIngredients extracted;
            Recipe recipe = holder.value();
            if (!FullRecipeIndex.isProductionRecipe(recipe) || !FullRecipeIndex.resultsMatch(recipe, context, wanted) || (extracted = FullRecipeIndex.extractIngredients(recipe)).stacks().isEmpty() || FullRecipeIndex.recycles(extracted.stacks(), wanted)) continue;
            listed.add(new Listed("recipe:" + String.valueOf(holder.id().identifier()), extracted.stacks(), extracted.matchers()));
        }
        return listed;
    }

    public static boolean isProductionRecipe(Recipe<?> recipe) {
        RecipeType type = recipe.getType();
        return type == RecipeType.CRAFTING || type == RecipeType.SMELTING || type == RecipeType.BLASTING || type == RecipeType.SMOKING || type == RecipeType.CAMPFIRE_COOKING || type == RecipeType.STONECUTTING || type == RecipeType.SMITHING;
    }

    private static boolean resultsMatch(Recipe<?> recipe, ContextMap context, ItemStack wanted) {
        for (ItemStack result : FullRecipeIndex.resultStacks(recipe, context)) {
            if (result.isEmpty() || !ItemStack.isSameItem((ItemStack)result, (ItemStack)wanted)) continue;
            return true;
        }
        return false;
    }

    private static List<ItemStack> resultStacks(Recipe<?> recipe, ContextMap context) {
        ArrayList<ItemStack> out = new ArrayList<ItemStack>();
        block0: for (RecipeDisplay display : recipe.display()) {
            for (ItemStack stack : display.result().resolveForStacks(context)) {
                if (stack.isEmpty()) continue;
                out.add(stack);
                continue block0;
            }
        }
        return out;
    }

    private static ExtractedIngredients extractIngredients(Recipe<?> recipe) {
        ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
        ArrayList<Ingredient> matchers = new ArrayList<Ingredient>();
        PlacementInfo placement = recipe.placementInfo();
        if (placement == null || placement.isImpossibleToPlace()) {
            return new ExtractedIngredients(List.of(), List.of());
        }
        for (Ingredient ingredient : placement.ingredients()) {
            if (ingredient == null || ingredient.isEmpty()) continue;
            matchers.add(ingredient);
            ingredient.items().findFirst().ifPresent(holder -> stacks.add(new ItemStack((ItemLike)holder.value())));
        }
        return new ExtractedIngredients(stacks, matchers);
    }

    private static boolean recycles(List<ItemStack> ingredients, ItemStack result) {
        for (ItemStack ingredient : ingredients) {
            if (!ItemStack.isSameItem((ItemStack)ingredient, (ItemStack)result)) continue;
            return true;
        }
        return false;
    }

    private static @Nullable RecipeManager ensureLocal(Minecraft client) {
        if (client.level == null) {
            return null;
        }
        int epoch = resourceEpoch;
        if (localManager != null && localManagerEpoch == epoch) {
            return localManager;
        }
        try {
            RecipeManager manager = new RecipeManager((HolderLookup.Provider)client.level.registryAccess());
            InactiveProfiler profiler = InactiveProfiler.INSTANCE;
            Method prepare = RecipeManager.class.getDeclaredMethod("prepare", ResourceManager.class, ProfilerFiller.class);
            prepare.setAccessible(true);
            Object map = prepare.invoke((Object)manager, client.getResourceManager(), profiler);
            Method apply = FullRecipeIndex.findApplyMethod();
            apply.setAccessible(true);
            apply.invoke((Object)manager, map, client.getResourceManager(), profiler);
            FeatureFlagSet features = client.level.enabledFeatures();
            manager.finalizeRecipeLoading(features);
            localManager = manager;
            localManagerEpoch = epoch;
            craftableOutputs = null;
            return manager;
        }
        catch (Throwable t) {
            localManager = null;
            return null;
        }
    }

    private static Method findApplyMethod() throws NoSuchMethodException {
        try {
            return RecipeManager.class.getDeclaredMethod("apply", RecipeMap.class, ResourceManager.class, ProfilerFiller.class);
        }
        catch (NoSuchMethodException ignored) {
            return RecipeManager.class.getDeclaredMethod("apply", Object.class, ResourceManager.class, ProfilerFiller.class);
        }
    }

    public static void onResourcesReloaded() {
        ++resourceEpoch;
        FullRecipeIndex.invalidate();
    }

    static {
        localManagerEpoch = -1;
    }

    private record ExtractedIngredients(List<ItemStack> stacks, List<Ingredient> matchers) {
    }

    public record Listed(String id, List<ItemStack> ingredients, List<Ingredient> matchers) {
    }
}

