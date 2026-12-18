package adris.altoclef.multiversion.acquire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 结构来源判定守卫：回答"能不能挖眼前这个方块"，而不只是"附近有没有结构"。
 *
 * 联网调研结论（决定了这里的三层结构，不能靠猜）：
 *  - 现成方案存在：Protected Structures（Fabric，含 26.3 版）在 StructureStart.placeInChunk
 *    时给**由结构生成实际放置的每一个方块**打上结构 ID 标签，存 per-chunk bitmap，精确区分
 *    "旁边长得一样的玩家方块"；Structure Protection Utilities 同类但要求双端。二者都明确：
 *    安装前已生成的结构无法追溯标记。naturalgen / World Change Tracker 走"自然 vs 玩家放置"路线。
 *  - 纯客户端拿不到这套标记：Chunk Data 包只带 Heightmaps / 区块数据 / 方块实体，
 *    `structure_starts` 是服务端区块生成状态；StructureHolder.getStructureStarts 属于
 *    存档 region NBT / 服务端内存。结构模板 NBT（client.jar 内 data/minecraft/structure/）
 *    只描述"这类结构可能含哪些方块"，不是坐标级证明。
 *  - /locate structure 回包给最近结构 X/Z 与距离，但需权限等级 2，Y 为 ~。
 *  - Baritone 的 blocksToAvoidBreaking / blocksToDisallowBreaking 只能作二次保险：
 *    blocksToDisallowBreaking 影响的是行走路径规划，不管 builder/farming 的主动破坏，
 *    且社区长期报告该设置不生效。不能把"不挖玩家房子"托付给它。
 *
 * 因此三层策略（默认最保守）：
 *  L1 PRECISE：有逐方块精确标记 -> 允许采该坐标，confidence=1.0；
 *  L2 EVIDENCE：/locate 坐标 + 模板 palette + 包围盒内 + 无人工改动痕迹 + 显式开启
 *     allowStructureHarvest -> 允许，confidence<=0.8；否则只登记候选不采；
 *  L3 默认：结构本体方块一律不破坏，只取容器战利品 / 实体掉落 / 世界自然采集。
 *
 * 纯 JDK，编译进分片；坐标以 (dimension,x,y,z) 形式传入，避免跨映射域类名。
 */
public final class StructureProvenanceGuard {

    /** 判定结论。 */
    public static final class Verdict {
        public final boolean allowed;
        public final double confidence;
        public final String tier;
        public final String reason;

        Verdict(boolean allowed, double confidence, String tier, String reason) {
            this.allowed = allowed;
            this.confidence = confidence;
            this.tier = tier;
            this.reason = reason;
        }

        @Override
        public String toString() {
            return (allowed ? "ALLOW" : "DENY") + " " + tier
                    + " conf=" + confidence + (reason.isEmpty() ? "" : " [" + reason + "]");
        }
    }

    /** "结构很近"的距离阈值（水平方块数），可由命令/设置覆盖。 */
    public static final double DEFAULT_NEAR_DISTANCE = 384.0;

    private final StructureIndex index;
    private final VanillaDataPack data;
    private volatile boolean allowStructureHarvest;
    private volatile double nearDistance = DEFAULT_NEAR_DISTANCE;
    private volatile boolean preciseMarkersAvailable;
    private final List<String> decisions = Collections.synchronizedList(new ArrayList<>());
    /** 社区整合：Protected Structures 的逐方块结构 ID 标记 + 逐区块 bitmap 直接查表。 */
    private final adris.altoclef.multiversion.community.ProvenanceBitmap bitmap =
            new adris.altoclef.multiversion.community.ProvenanceBitmap();

    public StructureProvenanceGuard(StructureIndex index) {
        this.index = index;
        this.data = VanillaDataPack.get();
    }

    public void setAllowStructureHarvest(boolean v) {
        this.allowStructureHarvest = v;
    }

    public void setNearDistance(double v) {
        if (v > 0) this.nearDistance = v;
    }

    /** 服务端/单机装了精确标记模组并给出过标记时置 true（由分片桥经 payload 探测设置）。 */
    public void setPreciseMarkersAvailable(boolean v) {
        this.preciseMarkersAvailable = v;
        bitmap.setInstallTimeKnown(v);
    }

    /** 结构生成那一刻逐方块打标：唯一能精确区分"结构本体"与"旁边长得一样的玩家方块"的证据。 */
    public void markStructureGenerated(String dimension, int x, int y, int z, String structureId) {
        int cx = x >> 4, cz = z >> 4;
        int local = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15);
        bitmap.markStructureBlock(dimension, cx, cz, local, structureId);
    }

    /** 玩家放置/破坏/区块更新过的坐标：一票否决。 */
    public void notePlayerTrace(String dimension, int x, int y, int z) {
        int cx = x >> 4, cz = z >> 4;
        int local = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15);
        bitmap.notePlayerTrace(dimension, cx, cz, local);
    }

    public boolean allowStructureHarvest() {
        return allowStructureHarvest;
    }

    public double nearDistance() {
        return nearDistance;
    }

    /**
     * 主判定：能否把 (dimension,x,y,z) 处的 blockId 当作"结构生成的方块"采走。
     */
    public Verdict mayHarvest(String blockId, String dimension, int x, int y, int z) {
        String id = normalize(blockId);
        if (!data.loaded()) {
            return deny("L3", "版本化结构模板索引未加载，无模板证据，默认不采结构方块");
        }
        if (PlayerBuildTracker.saturated() || PlayerBuildTracker.isTouched(dimension, x, y, z)) {
            return deny("L3", "坐标有人工改动痕迹（或痕迹集饱和），一票否决");
        }
        // L0：逐区块 bitmap 一次直接查表（Protected Structures 口径：无扫描、无 tick handler）
        int cx = x >> 4, cz = z >> 4;
        int local = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15);
        adris.altoclef.multiversion.community.ProvenanceBitmap.Verdict marked =
                bitmap.check(dimension, cx, cz, local);
        if (marked.vetoedByPlayerTrace) {
            return deny("L0", "逐方块位图命中但同区块有玩家痕迹：" + marked.reason);
        }
        if (marked.harvestable()) {
            VanillaDataPack.StructureRow row = data.structure(marked.structureId);
            if (row != null && row.blocks.contains(id)) {
                return allow("L0", 1.0, "逐方块结构生成标记命中 " + marked.structureId
                        + " + 模板 palette 命中（不误判玩家建筑）");
            }
            return deny("L0", "有逐方块标记但模板 palette 不含 " + id);
        }
        // L1：坐标级精确标记
        if (preciseMarkersAvailable) {
            for (StructureIndex.Location loc : index.locations()) {
                if (loc.evidence != StructureIndex.Evidence.PRECISE_MARKER) continue;
                if (!loc.inBox(x, y, z)) continue;
                VanillaDataPack.StructureRow row = data.structure(loc.structure);
                if (row == null || !row.blocks.contains(id)) {
                    return deny("L1", "精确标记的包围盒内，但模板 palette 不含 " + id);
                }
                return allow("L1", 1.0, "逐方块精确结构标记 + 模板 palette 命中");
            }
        }
        // L2：/locate + 模板 + 保守开关
        List<StructureIndex.Location> near = index.nearestContaining(id);
        if (near.isEmpty()) {
            return deny("L3", "无含该方块的结构位置证据（模板命中但无坐标）");
        }
        StructureIndex.Location best = near.get(0);
        double dist = best.distance;
        double conf = Math.min(0.8, best.evidence.confidence * data.templateConfidence(id) / 0.5);
        if (dist >= 0 && dist <= nearDistance) {
            if (!allowStructureHarvest) {
                return deny("L2", "结构很近(" + (long) dist + ")，但显式开关未开启："
                        + "客户端无法排除玩家建筑，默认不采结构本体方块");
            }
            if (conf < 0.5) {
                return deny("L2", "证据不足 conf=" + conf + "（模板/" + best.evidence + "）");
            }
            return allow("L2", conf, "/locate 回包 " + best + "，无人工痕迹，允许采集");
        }
        return deny("L3", "结构过远(" + (dist < 0 ? "未知" : (long) dist) + " > "
                + (long) nearDistance + ")，改走实体掉落/容器战利品/世界采集");
    }

    /**
     * 证据级判定：只有 /locate 给出的 X/Z（Y 为 ~）或模板证据时使用。
     * 没有精确 Y 与包围盒，因此不能走 L1 的逐方块标记路径；人工痕迹集饱和时整体否决。
     */
    public Verdict mayHarvestByEvidence(String blockId, String structureId,
                                        double distance, StructureIndex.Evidence evidence) {
        String id = normalize(blockId);
        if (!data.loaded()) return deny("L3", "版本化结构模板索引未加载，无模板证据");
        if (PlayerBuildTracker.saturated()) {
            return deny("L3", "人工痕迹集饱和，无法逐坐标排除玩家建筑，整体停采");
        }
        VanillaDataPack.StructureRow row = data.structure(normalize(structureId));
        if (row == null || !row.blocks.contains(id)) {
            return deny("L3", "结构模板 palette 不含 " + id + "，不能作为该结构的生成方块");
        }
        double conf = Math.min(0.8, evidence.confidence * data.templateConfidence(id) / 0.5);
        if (distance >= 0 && distance <= nearDistance) {
            if (!allowStructureHarvest) {
                return deny("L2", "结构很近(" + (long) distance + ")，但缺坐标级证明且开关未开启，"
                        + "默认不采结构本体方块");
            }
            if (conf < 0.5) return deny("L2", "证据不足 conf=" + conf);
            return allow("L2", conf, "/locate 回包 + 模板 palette + 无人工痕迹，允许采集");
        }
        return deny("L3", "结构过远(" + (distance < 0 ? "未知" : (long) distance) + " > "
                + (long) nearDistance + ")，改走实体掉落/容器战利品/世界采集");
    }

    /** 结构内容器战利品：不破坏任何方块，永远允许，只要位置有证据。 */
    public Verdict mayLootContainer(String structureId, String dimension, int x, int y, int z) {
        if (PlayerBuildTracker.isTouched(dimension, x, y, z)) {
            return deny("LOOT", "容器坐标有人工改动痕迹（可能是玩家箱子），不碰");
        }
        if (index.hasPosition(normalize(structureId))) {
            return allow("LOOT", 0.8, "结构位置已知，取容器战利品不破坏本体方块");
        }
        return allow("LOOT", data.loaded() ? 0.5 : 0.35,
                "未记录结构坐标，容器战利品仍按原版交互读取，不破坏方块");
    }

    /** 附近是否有"很近且模板含该方块"的结构，供来源排序用。 */
    public boolean nearStructureWith(String blockId) {
        List<StructureIndex.Location> near = index.nearestContaining(normalize(blockId));
        if (near.isEmpty()) return false;
        double d = near.get(0).distance;
        return d >= 0 && d <= nearDistance;
    }

    private Verdict allow(String tier, double confidence, String reason) {
        Verdict v = new Verdict(true, confidence, tier, reason);
        record(v);
        return v;
    }

    private Verdict deny(String tier, String reason) {
        Verdict v = new Verdict(false, 0.0, tier, reason);
        record(v);
        return v;
    }

    private void record(Verdict v) {
        decisions.add(v.toString());
        if (decisions.size() > 200) decisions.remove(0);
    }

    public Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("allowStructureHarvest", allowStructureHarvest);
        out.put("nearDistance", nearDistance);
        out.put("preciseMarkersAvailable", preciseMarkersAvailable);
        out.put("vanillaDataLoaded", data.loaded());
        out.put("knownLocations", index.locations().size());
        out.put("tracker", PlayerBuildTracker.diagnose());
        out.put("provenanceBitmap", bitmap.diagnose());
        out.put("servuxWire", adris.altoclef.multiversion.community.ServuxWire.diagnose());
        out.put("recentDecisions", new ArrayList<>(decisions));
        return out;
    }

    public void clear() {
        decisions.clear();
        bitmap.clear();
        PlayerBuildTracker.clear();
        index.clear();
        preciseMarkersAvailable = false;
    }

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return "";
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        return body.toLowerCase(java.util.Locale.ROOT);
    }
}
