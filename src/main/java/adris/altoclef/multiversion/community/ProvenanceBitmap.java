package adris.altoclef.multiversion.community;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 逐方块来源位图：整合 Protected Structures / Structure Protection 与 Structural Safety 的核心判定。
 *
 * 社区给出的正是我们"别挖玩家房子"问题的答案：
 *  - 在 StructureStart.placeInChunk 给**每一个实际生成的方块**打上生成它的结构 ID，
 *    不是保护包围盒（否则会把旁边洞穴、地形、玩家建筑一起锁住）；
 *  - 状态存为 compact per-chunk bitmap，检查是一次直接查表，
 *    "no scanning, no lag"，没有 tick handler、没有世界扫描；
 *  - 玩家放置的方块即便紧挨着堡垒也不带标记，因此不会被误判为结构方块；
 *  - 安装前已生成的结构无法追溯（重要边界，不能假装能判）；
 *  - Structural Safety 补充：按结构 ID（可通配符）配置、审计日志行格式、服务端-only 模式。
 *
 * 本类维护 (chunkKey, 区块内序号) -> 结构 ID 的稀疏位图，并提供"玩家痕迹一票否决"。
 * 纯 JDK；不复制上游源码（其许可证未逐字核实，按 UNVERIFIED 处理）。
 */
public final class ProvenanceBitmap {

    /** 每区块 16×16×16 段的方块序号上限；用稀疏 Map 而非稠密数组，避免常驻内存。 */
    public static final int SECTION_VOLUME = 4096;

    public static final class Verdict {
        public final boolean structureGenerated;
        public final String structureId;
        public final boolean vetoedByPlayerTrace;
        public final String reason;

        Verdict(boolean generated, String id, boolean veto, String reason) {
            this.structureGenerated = generated;
            this.structureId = id;
            this.vetoedByPlayerTrace = veto;
            this.reason = reason;
        }

        public boolean harvestable() {
            return structureGenerated && !vetoedByPlayerTrace;
        }
    }

    private final Map<String, Map<Integer, String>> chunks = new HashMap<>();
    private final Map<String, Integer> playerTraces = new HashMap<>();
    private boolean installTimeKnown;
    private long structureBoxExpiryMs = 30_000L;

    /** 只有"结构生成那一刻"的标记才写入；installTimeKnown=false 表示无法追溯已有结构。 */
    public void markStructureBlock(String dimension, int chunkX, int chunkZ,
                                   int localIndex, String structureId) {
        if (!installTimeKnown || structureId == null || localIndex < 0) return;
        chunks.computeIfAbsent(key(dimension, chunkX, chunkZ), k -> new HashMap<>())
                .put(localIndex, structureId);
    }

    /** 玩家放置/破坏/区块增量更新过的坐标：一票否决，痕迹集满则整体停采。 */
    public void notePlayerTrace(String dimension, int chunkX, int chunkZ, int localIndex) {
        String k = key(dimension, chunkX, chunkZ);
        playerTraces.merge(k, 1, Integer::sum);
        Map<Integer, String> m = chunks.get(k);
        if (m != null) m.remove(localIndex);
    }

    public void setInstallTimeKnown(boolean v) {
        installTimeKnown = v;
    }

    public void setStructureBoxExpiryMs(long ms) {
        structureBoxExpiryMs = Math.max(1L, ms);
    }

    public long structureBoxExpiryMs() {
        return structureBoxExpiryMs;
    }

    /** 一次直接查表判定：无扫描、无 tick handler。 */
    public Verdict check(String dimension, int chunkX, int chunkZ, int localIndex) {
        String k = key(dimension, chunkX, chunkZ);
        Map<Integer, String> m = chunks.get(k);
        String id = m == null ? null : m.get(localIndex);
        boolean trace = playerTraces.getOrDefault(k, 0) > 0;
        if (id == null) {
            return new Verdict(false, null, trace,
                    trace ? "该区块有玩家痕迹，且不具结构生成标记" : "无逐方块结构生成标记（禁止采）");
        }
        if (trace) {
            return new Verdict(true, id, true, "同区块存在玩家痕迹，一票否决");
        }
        return new Verdict(true, id, false, "逐方块结构生成标记命中 " + id);
    }

    /** 结构包围盒证据的过期判定：Servux 默认 30 秒。 */
    public static boolean boxExpired(long capturedAtMs, long nowMs, long expiryMs) {
        return nowMs - capturedAtMs > Math.max(1L, expiryMs);
    }

    /** Structural Safety 风格的审计行：可 grep、可导日志分析。 */
    public static String auditLine(String action, String player, int x, int y, int z,
                                   String target, String structure) {
        return action + " player=" + player + " pos=" + x + "," + y + "," + z
                + " target=" + target + " structure=" + structure;
    }

    public void clear() {
        chunks.clear();
        playerTraces.clear();
    }

    public Map<String, Object> diagnose() {
        Map<String, Object> m = new LinkedHashMap<>();
        int marked = 0;
        for (Map<Integer, String> c : chunks.values()) marked += c.size();
        m.put("chunksWithMarks", chunks.size());
        m.put("markedBlocks", marked);
        m.put("chunksWithPlayerTraces", playerTraces.size());
        m.put("installTimeKnown", installTimeKnown);
        m.put("retroactiveImpossible", !installTimeKnown);
        m.put("boxExpiryMs", structureBoxExpiryMs);
        return m;
    }

    private static String key(String dimension, int cx, int cz) {
        return (dimension == null ? "?" : dimension) + ":" + cx + "," + cz;
    }
}
