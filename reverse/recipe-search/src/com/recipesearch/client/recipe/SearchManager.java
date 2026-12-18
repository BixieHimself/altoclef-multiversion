/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.recipe;

import com.recipesearch.client.recipe.TrackedRecipe;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public final class SearchManager {
    private static final SearchManager INSTANCE = new SearchManager();
    private final Map<String, TrackedRecipe> recipes = new LinkedHashMap<String, TrackedRecipe>();

    private SearchManager() {
    }

    public static SearchManager get() {
        return INSTANCE;
    }

    public boolean addOrUpdate(TrackedRecipe recipe) {
        if (this.recipes.containsKey(recipe.id())) {
            TrackedRecipe existing = this.recipes.get(recipe.id());
            existing.setEnabled(true);
            return false;
        }
        this.recipes.put(recipe.id(), recipe);
        return true;
    }

    public void remove(String id) {
        this.recipes.remove(id);
    }

    public void clear() {
        this.recipes.clear();
    }

    public boolean isEmpty() {
        return this.recipes.isEmpty();
    }

    public boolean togglePauseAll() {
        if (this.recipes.isEmpty()) {
            return false;
        }
        boolean anyEnabled = this.enabledCount() > 0;
        boolean enable = !anyEnabled;
        for (TrackedRecipe recipe : this.recipes.values()) {
            recipe.setEnabled(enable);
        }
        return enable;
    }

    public void setAllEnabled(boolean enabled) {
        for (TrackedRecipe recipe : this.recipes.values()) {
            recipe.setEnabled(enabled);
        }
    }

    public List<TrackedRecipe> all() {
        return List.copyOf(this.recipes.values());
    }

    public List<TrackedRecipe> enabled() {
        ArrayList<TrackedRecipe> list = new ArrayList<TrackedRecipe>();
        for (TrackedRecipe recipe : this.recipes.values()) {
            if (!recipe.enabled()) continue;
            list.add(recipe);
        }
        return list;
    }

    public Set<Item> activeItems() {
        HashSet items = new HashSet();
        for (TrackedRecipe recipe : this.recipes.values()) {
            if (!recipe.enabled()) continue;
            for (ItemStack stack : recipe.ingredients()) {
                if (stack.isEmpty()) continue;
                items.add(stack.getItem());
            }
            for (Ingredient ingredient : recipe.ingredientsAsIngredients()) {
                ingredient.items().forEach(holder -> items.add((Item)holder.value()));
            }
        }
        return items.isEmpty() ? Collections.emptySet() : items;
    }

    public boolean isSearching() {
        return !this.activeItems().isEmpty();
    }

    public boolean hasTracked() {
        return !this.recipes.isEmpty();
    }

    public boolean matchesStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        for (TrackedRecipe recipe : this.recipes.values()) {
            if (!recipe.enabled() || !recipe.matches(stack)) continue;
            return true;
        }
        return false;
    }

    public int enabledCount() {
        int count = 0;
        for (TrackedRecipe recipe : this.recipes.values()) {
            if (!recipe.enabled()) continue;
            ++count;
        }
        return count;
    }

    public int totalCount() {
        return this.recipes.size();
    }

    public static String newId() {
        return UUID.randomUUID().toString();
    }
}

