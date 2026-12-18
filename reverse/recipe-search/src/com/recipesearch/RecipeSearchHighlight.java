/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RecipeSearchHighlight
implements ModInitializer {
    public static final String MOD_ID = "recipe-search-highlight";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"recipe-search-highlight");

    public void onInitialize() {
        LOGGER.info("Recipe Search Highlight loaded");
    }
}

