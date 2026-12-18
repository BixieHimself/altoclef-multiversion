/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.recipe;

import com.recipesearch.client.compat.RecipeViewerCompat;
import com.recipesearch.client.recipe.FullRecipeIndex;
import com.recipesearch.client.recipe.HoveredRecipeTracker;
import com.recipesearch.client.recipe.RecipeOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public final class RecipeIngredientExtractor {
    private RecipeIngredientExtractor() {
    }

    public static List<ItemStack> extract(HoveredRecipeTracker.HoverData hover) {
        return RecipeIngredientExtractor.extractFull(hover).stacks();
    }

    public static Extracted extractFull(HoveredRecipeTracker.HoverData hover) {
        ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
        ArrayList<Ingredient> matchers = new ArrayList<Ingredient>();
        if (hover.entry() != null) {
            Extracted fromEntry = RecipeIngredientExtractor.extractFromEntry(hover.entry(), hover.context());
            stacks.addAll(fromEntry.stacks());
            matchers.addAll(fromEntry.matchers());
        }
        List<ItemStack> deduped = RecipeIngredientExtractor.dedupe(stacks);
        return new Extracted(deduped, matchers);
    }

    public static List<RecipeOption> listOptions(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return List.of();
        }
        LinkedHashMap<String, RecipeOption> unique = new LinkedHashMap<String, RecipeOption>();
        int n = 1;
        for (FullRecipeIndex.Listed listed : FullRecipeIndex.listForOutput(stack)) {
            n = RecipeIngredientExtractor.putOption(unique, listed.id(), listed.ingredients(), listed.matchers(), n, stack);
        }
        for (RecipeViewerCompat.ListedRecipe listedRecipe : RecipeViewerCompat.listRecipesForOutput(stack)) {
            n = RecipeIngredientExtractor.putOption(unique, listedRecipe.id(), listedRecipe.ingredients(), List.of(), n, stack);
        }
        return new ArrayList<RecipeOption>(unique.values());
    }

    private static int putOption(Map<String, RecipeOption> unique, String id, List<ItemStack> rawIngredients, List<Ingredient> matchers, int index, ItemStack result) {
        List<ItemStack> ingredients = RecipeIngredientExtractor.dedupe(rawIngredients);
        if (ingredients.isEmpty() || RecipeIngredientExtractor.recyclesResult(ingredients, result)) {
            return index;
        }
        String signature = RecipeIngredientExtractor.signature(ingredients);
        unique.putIfAbsent(signature, new RecipeOption(id, RecipeIngredientExtractor.labelFor(ingredients, index), ingredients, matchers));
        return index + 1;
    }

    private static boolean recyclesResult(List<ItemStack> ingredients, ItemStack result) {
        for (ItemStack ingredient : ingredients) {
            if (!ItemStack.isSameItem((ItemStack)ingredient, (ItemStack)result)) continue;
            return true;
        }
        return false;
    }

    private static Extracted extractFromEntry(RecipeDisplayEntry entry, ContextMap context) {
        ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
        ArrayList<Ingredient> matchers = new ArrayList<Ingredient>();
        Optional requirements = entry.craftingRequirements();
        if (requirements.isPresent()) {
            for (Ingredient ingredient : (List)requirements.get()) {
                if (ingredient.isEmpty()) continue;
                matchers.add(ingredient);
                ingredient.items().findFirst().ifPresent(holder -> stacks.add(new ItemStack((ItemLike)holder.value())));
            }
        }
        if (stacks.isEmpty()) {
            stacks.addAll(RecipeIngredientExtractor.extractFromDisplay(entry.display(), context));
        }
        return new Extracted(RecipeIngredientExtractor.dedupe(stacks), matchers);
    }

    public static RecipeOption allOption(ItemStack result, List<RecipeOption> options) {
        ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
        ArrayList<Ingredient> matchers = new ArrayList<Ingredient>();
        for (RecipeOption option : options) {
            stacks.addAll(option.ingredients());
            matchers.addAll(option.matchers());
        }
        String itemKey = String.valueOf(BuiltInRegistries.ITEM.getKey((Object)result.getItem()));
        return new RecipeOption("item:" + itemKey + "#all", (Component)Component.translatable((String)"recipe-search-highlight.picker.all", (Object[])new Object[]{options.size()}), RecipeIngredientExtractor.dedupe(stacks), matchers);
    }

    public static Extracted fromStack(ItemStack stack) {
        List<RecipeOption> options = RecipeIngredientExtractor.listOptions(stack);
        if (options.isEmpty()) {
            return new Extracted(List.of(), List.of());
        }
        if (options.size() == 1) {
            RecipeOption only = options.get(0);
            return new Extracted(only.ingredients(), only.matchers());
        }
        RecipeOption all = RecipeIngredientExtractor.allOption(stack, options);
        return new Extracted(all.ingredients(), all.matchers());
    }

    private static Component labelFor(List<ItemStack> ingredients, int index) {
        MutableComponent names = Component.empty();
        int shown = 0;
        for (ItemStack ingredient : ingredients) {
            if (shown > 0) {
                names.append((Component)Component.literal((String)", "));
            }
            names.append(ingredient.getHoverName());
            if (++shown < 4 || ingredients.size() <= 4) continue;
            names.append((Component)Component.literal((String)"\u2026"));
            break;
        }
        return Component.translatable((String)"recipe-search-highlight.picker.recipe", (Object[])new Object[]{index, names});
    }

    private static String signature(List<ItemStack> ingredients) {
        return ingredients.stream().map(stack -> String.valueOf(BuiltInRegistries.ITEM.getKey((Object)stack.getItem()))).sorted().collect(Collectors.joining("|"));
    }

    private static List<ItemStack> extractFromDisplay(RecipeDisplay display, ContextMap context) {
        ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
        if (display instanceof ShapedCraftingRecipeDisplay) {
            ShapedCraftingRecipeDisplay shaped = (ShapedCraftingRecipeDisplay)display;
            for (SlotDisplay slot : shaped.ingredients()) {
                RecipeIngredientExtractor.addResolved(stacks, slot, context);
            }
        } else if (display instanceof ShapelessCraftingRecipeDisplay) {
            ShapelessCraftingRecipeDisplay shapeless = (ShapelessCraftingRecipeDisplay)display;
            for (SlotDisplay slot : shapeless.ingredients()) {
                RecipeIngredientExtractor.addResolved(stacks, slot, context);
            }
        } else if (display instanceof FurnaceRecipeDisplay) {
            FurnaceRecipeDisplay furnace = (FurnaceRecipeDisplay)display;
            RecipeIngredientExtractor.addResolved(stacks, furnace.ingredient(), context);
        }
        return stacks;
    }

    private static void addResolved(List<ItemStack> stacks, SlotDisplay slot, ContextMap context) {
        for (ItemStack stack : slot.resolveForStacks(context)) {
            if (stack.isEmpty()) continue;
            stacks.add(stack.copy());
            break;
        }
    }

    private static List<ItemStack> dedupe(List<ItemStack> stacks) {
        LinkedHashMap<String, ItemStack> map = new LinkedHashMap<String, ItemStack>();
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;
            String key = String.valueOf(BuiltInRegistries.ITEM.getKey((Object)stack.getItem()));
            map.putIfAbsent(key, stack.copyWithCount(1));
        }
        return new ArrayList<ItemStack>(map.values());
    }

    public static ContextMap contextOrLevel() {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            throw new IllegalStateException("No client level for recipe context");
        }
        return SlotDisplayContext.fromLevel((Level)client.level);
    }

    public record Extracted(List<ItemStack> stacks, List<Ingredient> matchers) {
    }
}

