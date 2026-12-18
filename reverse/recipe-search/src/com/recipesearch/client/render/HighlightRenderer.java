/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.render;

import com.recipesearch.client.cache.ContainerCache;
import com.recipesearch.client.recipe.SearchManager;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class HighlightRenderer {
    private static final int FILL = -1427598310;
    private static final int STROKE = -14249;
    private static final int ITEM_FILL = -1427070944;
    private static final int ITEM_STROKE = -9864;
    private static final double SEARCH_RANGE = 48.0;

    private HighlightRenderer() {
    }

    public static void render(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) {
            return;
        }
        Set<Item> wanted = SearchManager.get().activeItems();
        if (wanted.isEmpty()) {
            return;
        }
        float pulse = 0.75f + 0.25f * Mth.sin((double)((float)client.level.getGameTime() * 0.35f));
        int fill = HighlightRenderer.multiplyAlpha(-1427598310, pulse);
        int stroke = HighlightRenderer.multiplyAlpha(-14249, pulse);
        Set<BlockPos> positions = ContainerCache.positionsContaining(wanted);
        for (AABB box : ContainerCache.highlightBoxes((Level)client.level, positions)) {
            if (!box.intersects(client.player.getBoundingBox().inflate(48.0))) continue;
            Gizmos.cuboid((AABB)box, (GizmoStyle)GizmoStyle.strokeAndFill((int)stroke, (float)2.0f, (int)fill));
        }
        AABB search = client.player.getBoundingBox().inflate(48.0);
        for (ItemEntity entity : client.level.getEntitiesOfClass(ItemEntity.class, search)) {
            if (!SearchManager.get().matchesStack(entity.getItem())) continue;
            Gizmos.cuboid((AABB)entity.getBoundingBox(), (GizmoStyle)GizmoStyle.strokeAndFill((int)-9864, (float)2.0f, (int)-1427070944));
        }
    }

    private static int multiplyAlpha(int argb, float factor) {
        int a = Mth.clamp((int)((int)((float)(argb >>> 24 & 0xFF) * factor)), (int)40, (int)255);
        return a << 24 | argb & 0xFFFFFF;
    }
}

