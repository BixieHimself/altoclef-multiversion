/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.recipe;

import com.recipesearch.client.recipe.FullRecipeIndex;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public final class ItemNameSearch {
    private ItemNameSearch() {
    }

    public static void invalidateCache() {
        FullRecipeIndex.invalidate();
    }

    public static List<ItemStack> search(String query, int limit) {
        String q;
        String string = q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty() || limit <= 0) {
            return List.of();
        }
        Set<Item> craftable = FullRecipeIndex.craftableOutputItems();
        ArrayList<Scored> scored = new ArrayList<Scored>();
        for (Item item : BuiltInRegistries.ITEM) {
            String id;
            String path;
            if (item == Items.AIR || ItemNameSearch.isExcludedFromSearch(item) || !craftable.isEmpty() && !craftable.contains(item)) continue;
            ItemStack stack = new ItemStack((ItemLike)item);
            String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
            int score = ItemNameSearch.scoreMatch(q, name, path = (id = String.valueOf(BuiltInRegistries.ITEM.getKey((Object)item)).toLowerCase(Locale.ROOT)).contains(":") ? id.substring(id.indexOf(58) + 1) : id, id);
            if (score < 0) continue;
            scored.add(new Scored(stack, score, name));
        }
        scored.sort(Comparator.comparingInt(Scored::score).thenComparing(Scored::name));
        ArrayList<ItemStack> out = new ArrayList<ItemStack>(Math.min(limit, scored.size()));
        for (int i = 0; i < scored.size() && out.size() < limit; ++i) {
            out.add(((Scored)scored.get(i)).stack());
        }
        return out;
    }

    static boolean isExcludedFromSearch(Item item) {
        if (item == Items.AIR) {
            return true;
        }
        if (item == Items.COMMAND_BLOCK || item == Items.CHAIN_COMMAND_BLOCK || item == Items.REPEATING_COMMAND_BLOCK || item == Items.BARRIER || item == Items.STRUCTURE_BLOCK || item == Items.STRUCTURE_VOID || item == Items.JIGSAW || item == Items.LIGHT || item == Items.DEBUG_STICK || item == Items.KNOWLEDGE_BOOK || item == Items.SPAWNER || item == Items.TRIAL_SPAWNER || item == Items.VAULT || item == Items.BEDROCK || item == Items.END_PORTAL_FRAME || item == Items.DRAGON_EGG) {
            return true;
        }
        Identifier key = BuiltInRegistries.ITEM.getKey((Object)item);
        String path = key.getPath();
        if (path.endsWith("_spawn_egg") || path.contains("spawn_egg") || path.contains("command_block")) {
            return true;
        }
        return ItemNameSearch.isInCreativeTab(item, (ResourceKey<CreativeModeTab>)CreativeModeTabs.OP_BLOCKS) || ItemNameSearch.isInCreativeTab(item, (ResourceKey<CreativeModeTab>)CreativeModeTabs.SPAWN_EGGS);
    }

    private static boolean isInCreativeTab(Item item, ResourceKey<CreativeModeTab> tabKey) {
        try {
            CreativeModeTab tab = (CreativeModeTab)BuiltInRegistries.CREATIVE_MODE_TAB.getValue(tabKey);
            if (tab == null || !tab.hasAnyItems()) {
                return false;
            }
            return tab.contains(new ItemStack((ItemLike)item));
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    private static int scoreMatch(String query, String name, String path, String id) {
        if (name.equals(query) || path.equals(query) || id.equals(query)) {
            return 0;
        }
        if (name.startsWith(query) || path.startsWith(query)) {
            return 1;
        }
        if (name.contains(query) || path.contains(query) || id.contains(query)) {
            return 2;
        }
        return -1;
    }

    private record Scored(ItemStack stack, int score, String name) {
    }
}

