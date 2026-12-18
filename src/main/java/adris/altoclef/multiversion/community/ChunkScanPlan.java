package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 区块扫描 / 缓存规划：整合 Baritone FasterWorldScanner、CachedWorld、MineProcess、
 * Pathing features，以及 Wurst Search 的增量搜索器调度机制。
 *
 * 社区已有结论（DeepWiki 与 Baritone 文档）：
 *  - FasterWorldScanner 用 boolean[] 按调色板 ID 做 O(1) 命中，全局调色板另做一次映射；
 *    单区块扫描 O(n)，半径扫描 O(c×n/p)，调色板过滤只有 O(s)（s 通常 5–20）；
 *  - CachedWorld 把区块压成 2-bit（AIR/SOLID/WATER/AVOID），regionX = x>>9，
 *    chunkInRegion = (x>>4)&31，10 分钟自动保存，按玩家距离 prune，区块可过期；
 *  - MineProcess 维护 knownOreLocations / blacklist / anticipatedDrops，
 *    用 GoalComposite 把多个矿点合成一个目标；
 *  - Pathing features：增量代价回退选段、忽略小于 0.01 tick 的最小改进重传播、
 *    回溯代价偏好、blockBreakAdditionalPenalty 与 blocksToAvoidBreaking；
 *  - Wurst Search：每区块一个 ChunkSearcher + 线程池，按目标方块/维度差异与区块更新做增量替换，
 *    只读客户端已加载区块、不额外发包，覆盖上限就是渲染距离。
 *
 * 本类产出"扫描计划与缓存口径"的数据，不执行渲染/发包/寻路。
 * 许可证：Baritone / Wurst 为弱/强 copyleft，只采用机制并独立重写，未复制源码。
 */
public final class ChunkScanPlan {

    public static final int REGION_SHIFT = 9;
    public static final int CHUNK_IN_REGION_MASK = 31;
    public static final int CACHE_BITS = 16;
    public static final int CACHE_ENTRIES = 1 << CACHE_BITS;
    public static final long AUTOSAVE_INTERVAL_MS = 600_000L;
    public static final double MIN_IMPROVEMENT_TICKS = 0.01;
    public static final double BLOCK_BREAK_ADDITIONAL_PENALTY = 2.0;
    public static final int DEFAULT_REPACK_RANGE = 40;

    /** 2-bit 区块分类，对应 Baritone 内部表示。 */
    public enum Cell { AIR, SOLID, WATER, AVOID }

    public static final class Plan {
        public final int regionX;
        public final int regionZ;
        public final int chunkInRegionX;
        public final int chunkInRegionZ;
        public final int repackRange;
        public final boolean paletteFastPath;
        public final boolean destructive;

        Plan(int rx, int rz, int cx, int cz, int range, boolean fast, boolean destructive) {
            this.regionX = rx;
            this.regionZ = rz;
            this.chunkInRegionX = cx;
            this.chunkInRegionZ = cz;
            this.repackRange = range;
            this.paletteFastPath = fast;
            this.destructive = destructive;
        }
    }

    private ChunkScanPlan() {
    }

    public static int regionOf(int blockX) {
        return blockX >> REGION_SHIFT;
    }

    public static int chunkInRegion(int blockX) {
        return (blockX >> 4) & CHUNK_IN_REGION_MASK;
    }

    /** 调色板 boolean[] 快路径：把候选集合一次转成按 palette id 索引的表，遍历时 O(1) 命中。 */
    public static boolean[] paletteIndex(int paletteSize, Set<Integer> wantedIds) {
        boolean[] idx = new boolean[Math.max(0, paletteSize)];
        if (wantedIds == null) return idx;
        for (Integer id : wantedIds) {
            if (id != null && id >= 0 && id < idx.length) idx[id] = true;
        }
        return idx;
    }

    public static Plan plan(int playerX, int playerZ, int paletteSize,
                            boolean hasPalette, boolean allowBreak) {
        return new Plan(regionOf(playerX), regionOf(playerZ),
                chunkInRegion(playerX), chunkInRegion(playerZ),
                DEFAULT_REPACK_RANGE, hasPalette && paletteSize > 0, allowBreak);
    }

    /** 距离 prune：超过半径的 region 从 RAM 移除（对应 pruneRegionsFromRAM 的判定）。 */
    public static boolean shouldPrune(int regionX, int regionZ, int playerRegionX,
                                      int playerRegionZ, int maxRegions) {
        int d = Math.abs(regionX - playerRegionX) + Math.abs(regionZ - playerRegionZ);
        return d > Math.max(1, maxRegions);
    }

    /** 忽略收益低于阈值 0.01 tick 的重传播，避免"半毫秒优化"换来全图重算。 */
    public static boolean worthRepropagating(double improvementTicks) {
        return improvementTicks >= MIN_IMPROVEMENT_TICKS;
    }

    /**
     * Wurst 式增量替换：只对"目标/维度变了"或"区块更新了"的搜索器重建，
     * 其余保持；返回需要重建的区块键集合。
     */
    public static Set<String> incrementalReplacements(Set<String> activeChunks,
                                                       Set<String> updatedChunks,
                                                       boolean targetOrDimensionChanged) {
        Set<String> out = new LinkedHashSet<>();
        if (targetOrDimensionChanged) {
            out.addAll(activeChunks == null ? Set.of() : activeChunks);
        }
        if (updatedChunks != null) out.addAll(updatedChunks);
        return Set.copyOf(out);
    }

    /** MineProcess 式目标聚合：多个已知坐标合成一个"任一命中即可"的目标集。 */
    public static List<String> compositeGoals(List<String> knownLocations,
                                              Set<String> blacklist) {
        List<String> out = new ArrayList<>();
        for (String loc : knownLocations == null ? List.<String>of() : knownLocations) {
            if (blacklist != null && blacklist.contains(loc)) continue;
            out.add(loc);
        }
        return List.copyOf(out);
    }

    public static Map<String, Object> diagnose(Plan p, int paletteSize) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("region", p.regionX + "," + p.regionZ);
        m.put("chunkInRegion", p.chunkInRegionX + "," + p.chunkInRegionZ);
        m.put("repackRange", p.repackRange);
        m.put("paletteFastPath", p.paletteFastPath);
        m.put("paletteSize", paletteSize);
        m.put("cacheEntries", CACHE_ENTRIES);
        m.put("autosaveMs", AUTOSAVE_INTERVAL_MS);
        m.put("minImprovementTicks", MIN_IMPROVEMENT_TICKS);
        m.put("destructive", p.destructive);
        return m;
    }
}
