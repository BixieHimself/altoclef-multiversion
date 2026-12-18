package adris.altoclef.multiversion.acquire;

import adris.altoclef.multiversion.serverdata.DynamicCatalogue;
import adris.altoclef.multiversion.serverdata.DynamicCraftHints;
import adris.altoclef.multiversion.serverdata.DynamicItemResolver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 叶子来源解析：给一个 ID 与数量，列出"能从哪里拿到"的全部候选并排好序。
 *
 * 候选全部有出处，绝不凭空生成：
 *  - ENTITY_DROP：版本化实体战利品表（EntityDropIndex）；羊毛场景的主路径；
 *  - STRUCTURE_LOOT：版本化结构容器战利品表 + StructureIndex 的位置证据；取容器不破坏本体；
 *  - STRUCTURE_BLOCK：结构模板 palette 含该方块 + StructureProvenanceGuard 的坐标级判定；
 *    默认不采（防挖玩家房子），拒绝原因随候选一起返回；
 *  - WORLD_GATHER：运行期方块注册表命中，采世界中自然生成的方块，不进入结构包围盒；
 *  - CRAFT：由 RecipeGraph 展开出的合成节点，本类只给叶子，不重复给；
 *  - SERVER_ONLY / UNRESOLVED：DynamicItemResolver 的明确结论，作为不可执行候选收尾。
 *
 * 排序统一走 sortSources()：Source.score()（破坏性重罚、距离/置信度线性惩罚）
 * 再叠加 SourcePriority 的阶段惩罚。
 * "结构很近就去采、很远就杀羊"不是 if-else 写死，而是距离进入 score 后的自然结果。
 *
 * 纯 JDK，编译进分片。
 */
public final class SourceResolver {

    private final StructureProvenanceGuard guard;
    private final StructureIndex index;
    /** 统一结果事件喂进来的"世界里确实有这个东西"的证据：ID -> 最近水平距离。 */
    private final ConcurrentHashMap<String, Double> nearestKnown = new ConcurrentHashMap<>();
    /** ID -> 已知总数（服务端扫描 / 本地快照累计）。 */
    private final ConcurrentHashMap<String, Integer> knownCount = new ConcurrentHashMap<>();
    /** ID -> 证据来源种类数（多来源互相印证时提升可信度）。 */
    private final ConcurrentHashMap<String, Integer> evidenceKinds = new ConcurrentHashMap<>();

    public SourceResolver(StructureProvenanceGuard guard, StructureIndex index) {
        this.guard = guard;
        this.index = index;
    }

    private volatile int playerX;
    private volatile int playerZ;
    private volatile boolean playerKnown;

    /** 玩家坐标由分片反射桥喂入；没喂时不伪造距离，只记数量与证据种类。 */
    public void setPlayerPosition(int x, int z) {
        this.playerX = x;
        this.playerZ = z;
        this.playerKnown = true;
    }

    /**
     * 统一结果事件入口：无论数据来自服务端下发（服务端装了同类模组）还是客户端本地快照，
     * 都按同一套规则变成来源排序里的真实距离与证据强度。
     * 对应 WhereIsIt 的 OnResult.EVENT，本层不渲染、只喂规划器。
     */
    public void ingestSearchResults(Collection<SearchResult> results) {
        if (results == null || results.isEmpty()) return;
        for (SearchResult r : results) {
            String id = normalize(r.id());
            if (id.isEmpty()) continue;
            knownCount.merge(id, r.count(), Integer::sum);
            evidenceKinds.merge(id, 1, Integer::sum);
            if (playerKnown) {
                double d = r.horizontalDistanceTo(playerX, playerZ);
                nearestKnown.merge(id, d, Math::min);
            }
            // 服务端下发的结果同时作为结构容器战利品的位置证据（不破坏本体方块）
            if (r.via() == SearchResult.Via.SERVER_SCAN
                    || r.via() == SearchResult.Via.SERVER_COMMAND) {
                index.ingestTemplateOnly(r.viaId());
            }
        }
    }

    public double nearestKnownDistance(String id) {
        Double d = nearestKnown.get(normalize(id));
        return d == null ? -1 : d;
    }

    public int knownCountOf(String id) {
        Integer n = knownCount.get(normalize(id));
        return n == null ? 0 : n;
    }

    /** "世界里确实有"的 ID 集合：库存剪枝唯一可信的 have 来源（不是补全候选全集）。 */
    public Set<String> knownIds() {
        return new java.util.LinkedHashSet<>(knownCount.keySet());
    }

    public void clearKnown() {
        nearestKnown.clear();
        knownCount.clear();
        evidenceKinds.clear();
    }

    /** 主入口：返回已按 score 升序排序的来源候选。 */
    public List<AcquisitionPlan.Source> resolve(String id, int count) {
        List<AcquisitionPlan.Source> out = new ArrayList<>();
        String norm = normalize(id);
        DynamicItemResolver.Resolution r = DynamicItemResolver.resolve(norm);

        // 1) 服务端专有物品：明确标注不可真正获得，但给出运行期推断的替代物线索
        if (r.status == DynamicItemResolver.Status.SERVER_ONLY
                || r.status == DynamicItemResolver.Status.SERVER_ONLY_NO_FALLBACK) {
            out.add(new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.SERVER_ONLY,
                    r.fallback, -1, 0.2, false,
                    r.fallback == null ? "服务端专有物品且无本地替代物"
                            : "服务端专有物品；本地替代物 " + r.fallback + " 由同标签成员推断",
                    1));
            return out;
        }
        if (r.status == DynamicItemResolver.Status.UNKNOWN
                || r.status == DynamicItemResolver.Status.NOT_SYNCED) {
            out.add(new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.UNRESOLVED,
                    null, -1, 0.0, false, r.note, 1));
            // 目录未同步时仍继续给版本化索引候选，便于离线诊断，但 confidence 压低
        }

        // 1.5) 统一结果事件带来的"世界里确实有这个东西"的证据（服务端下发或本地快照）
        int known = knownCountOf(norm);
        if (known > 0) {
            double d = nearestKnownDistance(norm);
            int kinds = evidenceKinds.getOrDefault(norm, 1);
            out.add(new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.INVENTORY,
                    "已知容器 x" + known, d, Math.min(0.95, 0.6 + 0.1 * kinds), false,
                    "来自统一搜索结果事件（服务端扫描 / 本地容器快照），不破坏任何方块",
                    Math.max(1, known)));
        }

        // 2) 实体掉落（含标签展开出的同族成员）
        for (EntityDropIndex.Candidate c : EntityDropIndex.sourcesFor(norm)) {
            out.add(new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.ENTITY_DROP,
                    c.entity, -1, c.confidence, false, c.note, 1));
        }

        // 3) 结构容器战利品：不破坏任何方块，只要版本化箱子战利品表里有该物品
        for (VanillaDataPack.ChestLootRow chest : VanillaDataPack.get().chestsContaining(norm)) {
            StructureProvenanceGuard.Verdict v = guard.mayLootContainer(
                    "minecraft:" + chest.family, null, 0, 0, 0);
            out.add(new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.STRUCTURE_LOOT,
                    chest.lootTable, -1, v.confidence, false,
                    v.allowed ? "版本化容器战利品表证据；取容器不破坏结构本体" : v.reason, 1));
        }

        // 4) 结构内方块：必须经过坐标级 provenance 判定；拒绝也保留为可诊断候选
        List<VanillaDataPack.StructureRow> structures =
                VanillaDataPack.get().structuresContaining(norm);
        List<StructureIndex.Location> positions = index.nearestContaining(norm);
        for (StructureIndex.Location loc : positions) {
            StructureProvenanceGuard.Verdict v;
            if (loc.evidence == StructureIndex.Evidence.PRECISE_MARKER && loc.boundingBox != null) {
                // 有包围盒时取盒心 Y 做坐标级判定（/locate 只给 X/Z 的场景不走这里）
                int y = (loc.boundingBox[1] + loc.boundingBox[4]) / 2;
                v = guard.mayHarvest(norm, null, loc.x, y, loc.z);
            } else {
                v = guard.mayHarvestByEvidence(norm, loc.structure, loc.distance, loc.evidence);
            }
            out.add(new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.STRUCTURE_BLOCK,
                    loc.structure, loc.distance, v.confidence, v.allowed,
                    v.allowed ? v.reason : v.reason + " (" + loc.evidence + ")", 1));
        }
        if (positions.isEmpty() && !structures.isEmpty()) {
            out.add(new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.STRUCTURE_BLOCK,
                    structures.get(0).structure, -1, VanillaDataPack.get().templateConfidence(norm),
                    false, "只有模板 palette 证据、无坐标证据，禁止采结构方块", 1));
        }

        // 5) 世界自然采集：运行期注册表命中即给候选，但明确不进入结构包围盒
        if (DynamicCatalogue.hasBlock(norm) || DynamicCatalogue.hasItem(norm)) {
            out.add(new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.WORLD_GATHER,
                    norm, -1, 0.4, false,
                    "运行期注册表命中；采世界自然生成/掉落物，不进入结构包围盒", 1));
        }

        sortSources(out);
        return out;
    }

    /** 唯一的来源排序口径：leaf 与合成节点都走这里，避免两处打分漂移。 */
    public void sortSources(List<AcquisitionPlan.Source> sources) {
        if (sources == null) return;
        // 社区整合：Belfegor source priority 阶段惩罚叠加在原有距离/置信度打分之上
        sources.sort(Comparator.comparingDouble((AcquisitionPlan.Source s) ->
                s.score() + adris.altoclef.multiversion.community.SourcePriority.penalty(
                        stageOf(s.kind))));
    }

    private static adris.altoclef.multiversion.community.SourcePriority.Stage stageOf(
            AcquisitionPlan.SourceKind kind) {
        if (kind == null) return adris.altoclef.multiversion.community.SourcePriority.Stage.FAIL_OR_WANDER;
        switch (kind) {
            case INVENTORY:
                return adris.altoclef.multiversion.community.SourcePriority.Stage.ALREADY_IN_INVENTORY;
            case ENTITY_DROP:
                return adris.altoclef.multiversion.community.SourcePriority.Stage.ENTITY_DROP;
            case STRUCTURE_LOOT:
                return adris.altoclef.multiversion.community.SourcePriority.Stage.STRUCTURE_LOOT;
            case STRUCTURE_BLOCK:
                return adris.altoclef.multiversion.community.SourcePriority.Stage.STRUCTURE_BLOCK;
            case WORLD_GATHER:
                return adris.altoclef.multiversion.community.SourcePriority.Stage.GATHER_OR_MINE;
            case CRAFT:
                return adris.altoclef.multiversion.community.SourcePriority.Stage.CRAFT_PREREQUISITE;
            default:
                return adris.altoclef.multiversion.community.SourcePriority.Stage.FAIL_OR_WANDER;
        }
    }

    /** 合成节点专用：给来源优先级最高、置信度随配方来源变化的 CRAFT 候选。 */
    public AcquisitionPlan.Source craftSource(String recipeId, String outputId) {
        double conf = DynamicCatalogue.source().hasTrustedIds() && recipeId != null ? 0.95 : 0.6;
        return new AcquisitionPlan.Source(AcquisitionPlan.SourceKind.CRAFT,
                recipeId, -1, conf, false,
                "运行期配方快照来源=" + DynamicCatalogue.source()
                        + (recipeId == null ? "（该来源不含可信配方 ID，不伪造）" : ""),
                1);
    }

    /** 诊断用：某 ID 的结构近远判定与守卫状态。 */
    public Map<String, Object> diagnose(String id) {
        Map<String, Object> out = new LinkedHashMap<>();
        String norm = normalize(id);
        out.put("id", norm);
        out.put("sources", resolve(norm, 1).size());
        out.put("nearStructure", guard.nearStructureWith(norm));
        out.put("entitySources", EntityDropIndex.sourcesFor(norm).size());
        out.put("chestLootTables", VanillaDataPack.get().chestsContaining(norm).size());
        out.put("structureFamilies", VanillaDataPack.get().structuresContaining(norm).size());
        out.put("tags", DynamicCraftHints.tagsOf(norm));
        out.put("knownContainerCount", knownCountOf(norm));
        out.put("knownContainerDistance", nearestKnownDistance(norm));
        out.put("playerKnown", playerKnown);
        out.putAll(guard.diagnose());
        return out;
    }

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return "";
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        return body.toLowerCase(java.util.Locale.ROOT);
    }
}
