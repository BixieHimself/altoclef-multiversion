/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ContainerCache {
    private static final Map<BlockPos, Set<Item>> CACHE = new HashMap<BlockPos, Set<Item>>();
    private static BlockPos lastInteractedPos;
    private static final double HIGHLIGHT_EPS = 0.002;

    private ContainerCache() {
    }

    public static void setLastInteracted(BlockPos pos) {
        lastInteractedPos = pos == null ? null : pos.immutable();
    }

    public static BlockPos getLastInteracted() {
        return lastInteractedPos;
    }

    public static void tick(Minecraft client) {
        if (client.level == null) {
            CACHE.clear();
            lastInteractedPos = null;
            return;
        }
        ContainerCache.pruneInvalid(client);
        Screen screen = client.gui.screen();
        if (!(screen instanceof AbstractContainerScreen)) {
            return;
        }
        AbstractContainerScreen screen2 = (AbstractContainerScreen)screen;
        if (ContainerCache.isPlayerInventoryScreen(screen2)) {
            return;
        }
        BlockPos pos = ContainerCache.resolveContainerPos(client);
        if (pos == null) {
            return;
        }
        HashSet<Item> items = new HashSet<Item>();
        AbstractContainerMenu menu = screen2.getMenu();
        int playerInvStart = menu.slots.size() - 36;
        if (playerInvStart < 0) {
            playerInvStart = menu.slots.size();
        }
        for (int i = 0; i < playerInvStart && i < menu.slots.size(); ++i) {
            Slot slot = (Slot)menu.slots.get(i);
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;
            items.add(stack.getItem());
        }
        ContainerCache.putForContainer((Level)client.level, pos, items);
    }

    private static boolean isPlayerInventoryScreen(AbstractContainerScreen<?> screen) {
        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
            return true;
        }
        return screen.getMenu() instanceof InventoryMenu;
    }

    private static void putForContainer(Level level, BlockPos pos, Set<Item> items) {
        Set<Item> frozen = Set.copyOf(items);
        CACHE.put(pos.immutable(), frozen);
        BlockPos other = ContainerCache.connectedChestPos(level, pos);
        if (other != null) {
            CACHE.put(other.immutable(), frozen);
        }
    }

    public static BlockPos connectedChestPos(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty((Property)ChestBlock.TYPE)) {
            return null;
        }
        ChestType type = (ChestType)state.getValue((Property)ChestBlock.TYPE);
        if (type == ChestType.SINGLE) {
            return null;
        }
        Direction dir = ChestBlock.getConnectedDirection((BlockState)state);
        BlockPos other = pos.relative(dir);
        BlockState otherState = level.getBlockState(other);
        if (!otherState.hasProperty((Property)ChestBlock.TYPE) || otherState.getValue((Property)ChestBlock.TYPE) == ChestType.SINGLE) {
            return null;
        }
        return other;
    }

    private static void pruneInvalid(Minecraft client) {
        Iterator<Map.Entry<BlockPos, Set<Item>>> it = CACHE.entrySet().iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next().getKey();
            if (ContainerCache.isValidCachedContainer(client, pos)) continue;
            it.remove();
            if (!pos.equals((Object)lastInteractedPos)) continue;
            lastInteractedPos = null;
        }
    }

    private static boolean isValidCachedContainer(Minecraft client, BlockPos pos) {
        if (client.level == null || !client.level.isLoaded(pos)) {
            return false;
        }
        BlockState state = client.level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }
        BlockEntity be = client.level.getBlockEntity(pos);
        return be instanceof BaseContainerBlockEntity;
    }

    private static BlockPos resolveContainerPos(Minecraft client) {
        if (lastInteractedPos != null && ContainerCache.isValidCachedContainer(client, lastInteractedPos)) {
            return lastInteractedPos;
        }
        return null;
    }

    public static Set<BlockPos> positionsContaining(Set<Item> wanted) {
        HashSet<BlockPos> result = new HashSet<BlockPos>();
        if (wanted == null || wanted.isEmpty()) {
            return result;
        }
        Minecraft client = Minecraft.getInstance();
        block0: for (Map.Entry<BlockPos, Set<Item>> entry : CACHE.entrySet()) {
            BlockPos pos = entry.getKey();
            if (client.level != null && !ContainerCache.isValidCachedContainer(client, pos)) continue;
            for (Item item : entry.getValue()) {
                if (!wanted.contains(item)) continue;
                result.add(pos);
                continue block0;
            }
        }
        return result;
    }

    public static List<AABB> highlightBoxes(Level level, Set<BlockPos> positions) {
        HashSet<BlockPos> done = new HashSet<BlockPos>();
        ArrayList<AABB> boxes = new ArrayList<AABB>();
        for (BlockPos pos : positions) {
            BlockState state;
            if (!done.add(pos) || (state = level.getBlockState(pos)).isAir()) continue;
            BlockPos other = ContainerCache.connectedChestPos(level, pos);
            if (other != null) {
                done.add(other);
                AABB a = ContainerCache.shapeBounds(level, pos, state);
                AABB b = ContainerCache.shapeBounds(level, other, level.getBlockState(other));
                boxes.add(a.minmax(b).inflate(0.002));
                continue;
            }
            boxes.add(ContainerCache.shapeBounds(level, pos, state).inflate(0.002));
        }
        return boxes;
    }

    private static AABB shapeBounds(Level level, BlockPos pos, BlockState state) {
        VoxelShape shape = state.getCollisionShape((BlockGetter)level, pos);
        if (shape.isEmpty()) {
            shape = state.getShape((BlockGetter)level, pos);
        }
        if (shape.isEmpty()) {
            return new AABB(pos);
        }
        return shape.bounds().move(pos);
    }

    public static void remove(BlockPos pos) {
        CACHE.remove(pos);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(direction);
            if (!CACHE.containsKey(neighbor)) continue;
            Minecraft client = Minecraft.getInstance();
            if (client.level != null && ContainerCache.isValidCachedContainer(client, neighbor)) continue;
            CACHE.remove(neighbor);
        }
        if (pos.equals((Object)lastInteractedPos)) {
            lastInteractedPos = null;
        }
    }

    public static void clear() {
        CACHE.clear();
        lastInteractedPos = null;
    }
}

