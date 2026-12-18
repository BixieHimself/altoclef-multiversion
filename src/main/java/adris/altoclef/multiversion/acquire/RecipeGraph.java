package adris.altoclef.multiversion.acquire;

import adris.altoclef.multiversion.community.CommunityReferences;
import adris.altoclef.multiversion.community.CostLedger;
import adris.altoclef.multiversion.community.RecipeTreePolicy;
import adris.altoclef.multiversion.community.SccSolver;
import adris.altoclef.multiversion.community.StockPruner;
import adris.altoclef.multiversion.serverdata.DynamicCatalogue;
import adris.altoclef.multiversion.serverdata.DynamicCraftHints;
import adris.altoclef.multiversion.serverdata.DynamicItemResolver;
import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 配方依赖图：把「要 N 个 X」递归展开成原料需求树。
 *
 * 全部输入来自运行期快照（ServerDataSnapshot.recipes）与运行期标签索引，不写死任何配方。
 * 关键语义：
 *  - 1.21.2+ vanilla 包不含配方 ID，RecipeEntry.id() 允许为 null，排序时按 source 可信度降权，
 *    绝不伪造 ID；
 *  - 原料可以是单个 ID、带 # 的标签、或多候选数组（1.21.2+ 裸数组在 RecipeEntry 里
 *    以 unresolvedIngredients / ingredientIds 表达），标签/多候选用"或"关系处理；
 *  - 数量按 result.count 换算 craftTimes = ceil(需求 / 每次产出)，每个原料乘同样的次数；
 *  - 循环与深度有硬上限，截断处标 truncated，绝不无限展开；
 *  - 选配方时优先"原料已在目录里可解析 / 来源更可信 / 原料数更少"，不取第一个了事。
 *
 * 纯 JDK，编译进分片，不接触 MC 对象。
 */
public final class RecipeGraph {

    public static final int DEFAULT_MAX_DEPTH = 8;
    public static final int DEFAULT_MAX_NODES = 256;
    public static final int DEFAULT_MAX_ALTERNATIVES = 20;

    /** 一个原料槽位的候选集合（"或"关系）；空集表示完全无法解析。 */
    public static final class Alternatives {
        public final List<String> ids;
        /** 原始写法（标签 ID / 数组描述），用于诊断，不参与执行。 */
        public final String raw;

        Alternatives(String raw, List<String> ids) {
            this.raw = raw;
            this.ids = List.copyOf(ids);
        }

        @Override
        public String toString() {
            return raw + (ids.size() <= 1 ? "" : " -> " + ids.size() + " 选一");
        }
    }

    private final int maxDepth;
    private final int maxNodes;
    private final int maxAlternatives;
    private final List<String> warnings = new ArrayList<>();
    private final Map<String, Object> diagnostics = new LinkedHashMap<>();
    /**
     * 原料槽位解析缓存：优化前 chooseRecipe 的 ingredientScore 与 expandStep 会对同一个
     * 标签/数组描述反复 alternativesOf，多配方时接近指数级重复；现在同一代数据内只解析一次。
     */
    private final Map<String, Alternatives> altMemo = new HashMap<>();
    private long memoGeneration = Long.MIN_VALUE;
    private int nodes;
    private int truncatedCount;

    public RecipeGraph() {
        this(DEFAULT_MAX_DEPTH, DEFAULT_MAX_NODES, DEFAULT_MAX_ALTERNATIVES);
    }

    public RecipeGraph(int maxDepth, int maxNodes, int maxAlternatives) {
        this.maxDepth = Math.max(1, maxDepth);
        this.maxNodes = Math.max(1, maxNodes);
        this.maxAlternatives = Math.max(1, maxAlternatives);
    }

    public List<String> warnings() {
        return List.copyOf(warnings);
    }

    public Map<String, Object> diagnostics() {
        return new LinkedHashMap<>(diagnostics);
    }

    /** 展开入口：返回不含来源候选的骨架（来源由 SourceResolver 二次填充）。 */
    public AcquisitionPlan.Step expand(String targetId, int count) {
        warnings.clear();
        diagnostics.clear();
        nodes = 0;
        truncatedCount = 0;
        RecipeSource src = DynamicCatalogue.source();
        diagnostics.put("recipeSource", src.name());
        diagnostics.put("recipeCount", DynamicCatalogue.recipes().size());
        diagnostics.put("trustedIds", src.hasTrustedIds());
        diagnostics.put("registryItems", DynamicCatalogue.itemIds().size());
        diagnostics.put("registryBlocks", DynamicCatalogue.blockIds().size());
        diagnostics.put("tagCount", DynamicCraftHints.tagIds().size());
        // 社区整合：AE2-Supergiant/AE2CraftingPlanImprove 的图 + SCC + memo 口径，
        // 一次性判明环的结构，不再只靠展开路径"截断"来掩盖递归配方。
        SccSolver.Result scc = new SccSolver(buildEdges(DynamicCatalogue.recipes())).solve();
        diagnostics.put("sccComponents", scc.components.size());
        diagnostics.put("sccCyclic", scc.cyclic.size());
        diagnostics.put("sccMemo", scc.memoSize);
        diagnostics.put("sccTruncated", scc.truncated);
        diagnostics.put("communityRefs", CommunityReferences.count());
        for (List<String> comp : scc.cyclic) {
            warnings.add("SCC 环成分量: " + comp);
        }

        AcquisitionPlan.Step root = expandStep(normalize(targetId), Math.max(1, count),
                new LinkedHashSet<>(), 0);
        diagnostics.put("nodes", nodes);
        diagnostics.put("truncated", truncatedCount);
        diagnostics.put("warnings", warnings.size());
        // minecraft-recipe-graph 的 plan/have 口径：叶子按已知来源剪枝，矿石作为终止节点
        StockPruner.Pruned pruned = StockPruner.prune(leafIds(root),
                DynamicCatalogue.view().candidates(), DynamicCraftHints.tagIds());
        diagnostics.put("shoppingList", StockPruner.shoppingList(pruned));
        diagnostics.put("prunedByStock", pruned.satisfied.size());
        diagnostics.put("oreTerminals", pruned.oreTerminals.size());
        diagnostics.put("reachabilityPenalty",
                StockPruner.reachabilityPenalty(DynamicCraftHints.tagIds()));
        return root;
    }

    /** 由运行期配方表建 SCC 有向图：产物 -> 原料候选（标签/数组按"或"展开为边）。 */
    private Map<String, java.util.Set<String>> buildEdges(List<RecipeEntry> recipes) {
        Map<String, java.util.Set<String>> edges = new java.util.HashMap<>();
        for (RecipeEntry e : recipes) {
            if (e == null || e.outputId() == null) continue;
            java.util.Set<String> next = edges.computeIfAbsent(normalize(e.outputId()),
                    k -> new LinkedHashSet<>());
            for (String raw : allSlots(e)) {
                for (String c : alternativesOf(raw).ids) {
                    if (!c.startsWith("#")) next.add(normalize(c));
                }
            }
        }
        return edges;
    }

    /** 收集叶子 ID（供剪枝与购物清单，不改动步骤树）。 */
    private static java.util.Set<String> leafIds(AcquisitionPlan.Step step) {
        java.util.Set<String> out = new LinkedHashSet<>();
        collectLeaves(step, out);
        return out;
    }

    private static void collectLeaves(AcquisitionPlan.Step step, java.util.Set<String> out) {
        if (step == null) return;
        if (step.children == null || step.children.isEmpty()) {
            if (step.id != null && !step.id.startsWith("<")) out.add(step.id);
            return;
        }
        for (AcquisitionPlan.Step c : step.children) collectLeaves(c, out);
    }

    // ------------------------------------------------------------------

    private AcquisitionPlan.Step expandStep(String id, int count, Set<String> path, int depth) {
        nodes++;
        boolean truncated = false;
        String note = "";
        if (depth >= maxDepth || nodes >= maxNodes) {
            truncatedCount++;
            warnings.add("展开深度/节点上限触顶，截断 " + id + "（depth=" + depth + " nodes=" + nodes + "）");
            return leaf(id, count, truncated, "深度或节点上限截断");
        }
        if (!path.add(id)) {
            truncatedCount++;
            warnings.add("配方循环检测: " + id + " 已在路径 " + path + "，停止递归");
            return leaf(id, count, true, "循环依赖，停止展开");
        }
        try {
            List<RecipeEntry> recipes = DynamicCatalogue.recipesFor(id);
            if (recipes.isEmpty()) {
                return leaf(id, count, false, noteForUnknown(id));
            }
            RecipeEntry chosen = chooseRecipe(recipes, path);
            if (chosen == null) {
                return leaf(id, count, false, "所有候选配方原料均无法解析");
            }
            int perCraft = Math.max(1, chosen.outputCount());
            // JEC 同形整数上取整（避免浮点），并由 CostLedger 统一硬上限与原料合计
            int times = CostLedger.multiplier(count, perCraft);
            CostLedger.Ledger ledger = CostLedger.settle(count, perCraft,
                    allSlots(chosen));
            diagnostics.put("costLedger", ledger.craftTimes);
            diagnostics.put("costSlots", ledger.slots);
            diagnostics.put("costTruncated", ledger.truncated);
            List<AcquisitionPlan.Step> children = new ArrayList<>();
            List<String> slots = new ArrayList<>(chosen.ingredientIds());
            slots.addAll(chosen.unresolvedIngredients());
            for (String raw : slots) {
                if (raw == null || raw.isEmpty()) continue;
                Alternatives alt = alternativesOf(raw);
                if (alt.ids.isEmpty()) {
                    warnings.add(id + " 的原料 " + raw + " 无运行期候选，无法展开");
                    children.add(leaf("<不可解析:" + raw + ">", times, true,
                            "原料槽位无候选（标签未同步或数组为空）"));
                    continue;
                }
                String pick = pickAlternative(alt, path);
                if (pick == null) {
                    children.add(leaf("<不可解析:" + raw + ">", times, true,
                            "所有候选都会造成循环或超出上限"));
                    continue;
                }
                children.add(expandStep(pick, times, path, depth + 1));
            }
            note = "配方 " + (chosen.id() == null ? "<无可信ID>" : chosen.id())
                    + " / " + times + " 次 / 每次 " + perCraft
                    + (chosen.type() == null ? "" : " / " + chosen.type());
            return new AcquisitionPlan.Step(id, count, chosen.id(), perCraft,
                    children, List.of(), truncated, note);
        } finally {
            path.remove(id);
        }
    }

    private AcquisitionPlan.Step leaf(String id, int count, boolean truncated, String note) {
        return new AcquisitionPlan.Step(id, count, null, 0,
                List.of(), List.of(), truncated, note);
    }

    /** 原料槽位 -> 候选 ID 列表：处理裸 ID、带 # 的标签、以及 "[a,b]" 形态的数组描述。 */
    public Alternatives alternativesOf(String raw) {
        long gen = DynamicCatalogue.view().generation();
        if (gen != memoGeneration) {
            altMemo.clear();
            memoGeneration = gen;
        }
        Alternatives hit = altMemo.get(raw);
        if (hit != null) return hit;
        Alternatives computed = computeAlternatives(raw);
        altMemo.put(raw, computed);
        return computed;
    }

    private Alternatives computeAlternatives(String raw) {
        String s = raw.trim();
        if (s.isEmpty()) return new Alternatives(raw, List.of());
        if (s.startsWith("#")) {
            List<String> members = DynamicCraftHints.membersOf(s);
            if (members.isEmpty()) {
                // 也试不带 kind 前缀的通用目录成员（DynamicCatalogue.members 的 item 族）
                for (String kind : new String[]{"item", "block"}) {
                    List<String> m = DynamicCatalogue.members(kind, s);
                    if (!m.isEmpty()) {
                        members = m;
                        break;
                    }
                }
            }
            return new Alternatives(raw, limit(members));
        }
        if (s.startsWith("[") && s.endsWith("]")) {
            List<String> out = new ArrayList<>();
            for (String p : s.substring(1, s.length() - 1).split("[,;]")) {
                String v = p.trim();
                if (v.isEmpty()) continue;
                if (v.startsWith("#")) {
                    List<String> members = DynamicCraftHints.membersOf(v);
                    if (members.isEmpty()) {
                        // 标签目录未同步时保留标签 ID 本身，由来源层标 UNRESOLVED，不伪造成员
                        out.add(normalize(v));
                    } else {
                        for (String m : members) out.add(normalize(m));
                    }
                } else {
                    out.add(normalize(v));
                }
            }
            return new Alternatives(raw, limit(out));
        }
        // 1.21.2+ 的裸 ID 直接进目录校验；目录未同步时仍保留为候选（后续 UNRESOLVED 判定）
        return new Alternatives(raw, List.of(normalize(s)));
    }

    /** 从"或"候选里挑最可能拿到的一个：目录可解析 > 已有配方 > 短名可解析 > 字母序。 */
    private String pickAlternative(Alternatives alt, Set<String> path) {
        List<String> ranked = new ArrayList<>(alt.ids);
        ranked.sort(Comparator
                .comparingInt((String c) -> path.contains(c) ? 1 : 0)
                .thenComparingInt(c -> DynamicCatalogue.hasItem(c) ? 0 : 1)
                .thenComparingInt(c -> DynamicCatalogue.recipesFor(c).isEmpty() ? 1 : 0)
                .thenComparing(c -> c));
        for (String c : ranked) {
            if (path.contains(c)) continue;
            DynamicItemResolver.Resolution r = DynamicItemResolver.resolve(c);
            if (r.status == DynamicItemResolver.Status.NOT_SYNCED
                    || r.status == DynamicItemResolver.Status.UNKNOWN) {
                // 目录未同步不等于不存在，保留为候选让来源层如实标注 UNRESOLVED
                return c;
            }
            return c;
        }
        return null;
    }

    /** 同产物多配方：可信 ID、原料可解析率、原料数、配方类型稳定排序。 */
    private RecipeEntry chooseRecipe(List<RecipeEntry> recipes, Set<String> path) {
        List<RecipeEntry> sorted = new ArrayList<>(recipes);
        sorted.sort(Comparator
                .comparingInt((RecipeEntry e) -> e.id() == null ? 1 : 0)
                .thenComparingInt(e -> ingredientScore(e, path))
                .thenComparingInt(e -> e.ingredientIds().size() + e.unresolvedIngredients().size())
                .thenComparing(e -> String.valueOf(e.id())));
        // 逆向所得的两条真实约束：原料含产物本身的配方会形成无意义自循环；
        // 多配方按"原料集合签名"去重（而非按配方 ID），避免同一份原料需求被重复展开。
        List<RecipeEntry> candidates = new ArrayList<>();
        Set<String> seenSignatures = new LinkedHashSet<>();
        for (RecipeEntry e : sorted) {
            if (ClientRecipeIndex.recycles(e)) {
                warnings.add("跳过自循环配方: " + e.outputId());
                continue;
            }
            // EMI 配方树口径：加工/选矿/解包形状不跟随，标签只在全体成员都需合成时解析
            RecipeTreePolicy.Decision tree = RecipeTreePolicy.decide(
                    e.type(), e.id(), e.outputId(), null, false, Set.of());
            if (!tree.follow) {
                warnings.add("配方树策略不跟随: " + e.outputId() + " / " + tree.reason);
                continue;
            }
            if (!seenSignatures.add(ClientRecipeIndex.signature(e))) continue;
            candidates.add(e);
        }
        // EMI 的"优先 crafting table"再作一次稳定排序，并真正用于候选次序
        Map<String, String> typeById = new LinkedHashMap<>();
        Map<String, RecipeEntry> byId = new LinkedHashMap<>();
        for (RecipeEntry e : candidates) {
            String k = String.valueOf(e.id());
            typeById.put(k, e.type());
            byId.put(k, e);
        }
        List<String> ranked = RecipeTreePolicy.rankRecipeIds(new ArrayList<>(byId.keySet()), typeById);
        List<RecipeEntry> reordered = new ArrayList<>();
        for (String k : ranked) {
            RecipeEntry e = byId.remove(k);
            if (e != null) reordered.add(e);
        }
        reordered.addAll(byId.values());
        candidates = reordered;
        for (RecipeEntry e : candidates) {
            boolean any = false;
            for (String raw : allSlots(e)) {
                if (!alternativesOf(raw).ids.isEmpty()) {
                    any = true;
                    break;
                }
            }
            if (any) return e;
        }
        return null;
    }

    private int ingredientScore(RecipeEntry e, Set<String> path) {
        int bad = 0;
        for (String raw : allSlots(e)) {
            Alternatives a = alternativesOf(raw);
            if (a.ids.isEmpty()) {
                bad += 3;
                continue;
            }
            boolean resolvable = false;
            for (String c : a.ids) {
                if (!path.contains(c)
                        && (DynamicCatalogue.hasItem(c) || DynamicCatalogue.hasBlock(c)
                        || !DynamicCatalogue.recipesFor(c).isEmpty())) {
                    resolvable = true;
                    break;
                }
            }
            if (!resolvable) bad++;
        }
        return bad;
    }

    private static List<String> allSlots(RecipeEntry e) {
        List<String> out = new ArrayList<>(e.ingredientIds());
        out.addAll(e.unresolvedIngredients());
        return out;
    }

    private String noteForUnknown(String id) {
        DynamicItemResolver.Resolution r = DynamicItemResolver.resolve(id);
        if (r.status == DynamicItemResolver.Status.SERVER_ONLY
                || r.status == DynamicItemResolver.Status.SERVER_ONLY_NO_FALLBACK) {
            return "服务端专有物品，运行期目录无客户端对象，不能合成/采集";
        }
        if (!DynamicCatalogue.recipes().isEmpty()) {
            return "运行期配方表中无此产物，尝试直接采集/掉落";
        }
        return "配方目录尚未同步（未进服或 vanilla 包未到达）";
    }

    private List<String> limit(List<String> src) {
        if (src.size() <= maxAlternatives) return new ArrayList<>(src);
        warnings.add("候选数 " + src.size() + " 超过上限 " + maxAlternatives + "，只取前 " + maxAlternatives);
        return new ArrayList<>(src.subList(0, maxAlternatives));
    }

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return id;
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        String n = body.toLowerCase(Locale.ROOT);
        return id.startsWith("#") ? "#" + n : n;
    }
}
