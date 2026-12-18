package adris.altoclef.multiversion.acquire;

import adris.altoclef.multiversion.serverdata.DynamicCatalogue;
import adris.altoclef.multiversion.serverdata.DynamicItemResolver;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 「获得物品」大升级的总装：把运行期配方表、版本化数据包索引、结构证据、实体掉落、
 * 玩家建筑痕迹与来源排序拼成一份可执行性明确的计划树。
 *
 * 用户口径落地：
 *  - 输入 `<id> [数量]`，无数量默认 1；
 *  - 先查运行期配方表再递归展开原料（RecipeGraph），数量按每次产出换算；
 *  - 结构近且含目标方块 -> 来源排序自然偏向结构采集；结构远 -> 偏向实体掉落/容器战利品；
 *    但"结构本体方块"默认不挖，除非 provenance 给出坐标级证明且显式开关开启；
 *  - 白色羊毛只有黑羊时：配方 `white_dye + [15 色羊毛数组]`（1.21.2+ 裸数组写法）与
 *    `4x string` 都是运行时配方，选哪条由原料当前可得性打分决定，不写死任何分支；
 *  - 任何一步没有证据就如实标 UNRESOLVED / SERVER_ONLY，不伪造执行。
 *
 * 单例由分片启动链调用 install()；纯 JDK，编译进分片。
 */
public final class AcquisitionPlanner {

    private static volatile AcquisitionPlanner INSTANCE;

    private final StructureIndex index;
    private final StructureProvenanceGuard guard;
    private final SourceResolver resolver;
    private final RecipeGraph graph;
    private final SearchInvoker invoker;
    private final LocalSnapshotInvoker localSnapshots;

    private AcquisitionPlanner(ClassLoader shellLoader, String nodeId) {
        VanillaDataPack.load(shellLoader, nodeId);
        this.index = new StructureIndex();
        this.guard = new StructureProvenanceGuard(index);
        this.resolver = new SourceResolver(guard, index);
        this.graph = new RecipeGraph(RecipeGraph.DEFAULT_MAX_DEPTH,
                RecipeGraph.DEFAULT_MAX_NODES, RecipeGraph.DEFAULT_MAX_ALTERNATIVES);
        // 双路径搜索：服务端装了同类模组就走下发通道，没装就走本地容器快照；
        // 两条路的结果都经统一事件回灌到来源排序，不渲染、不向服务端索取额外数据。
        this.invoker = new SearchInvoker();
        this.localSnapshots = new LocalSnapshotInvoker();
        this.invoker.registerInvoker(localSnapshots);
        this.invoker.registerResultListener(resolver::ingestSearchResults);
    }

    /** 幂等安装：加载壳内 vanilla-data/index.json 并复位各索引。 */
    public static synchronized AcquisitionPlanner install(ClassLoader shellLoader, String nodeId) {
        if (INSTANCE == null) {
            INSTANCE = new AcquisitionPlanner(shellLoader, nodeId);
            System.out.println("[AltoClef][acquire] 获取计划层已安装: "
                    + INSTANCE.diagnose());
        }
        return INSTANCE;
    }

    public static AcquisitionPlanner get() {
        return INSTANCE;
    }

    public StructureIndex structures() {
        return index;
    }

    public StructureProvenanceGuard guard() {
        return guard;
    }

    public SourceResolver sources() {
        return resolver;
    }

    public SearchInvoker invoker() {
        return invoker;
    }

    public LocalSnapshotInvoker localSnapshots() {
        return localSnapshots;
    }

    /** 由反射网络桥按 canSend 结果设置：服务端能收自定义 payload 才启用服务端扫描路径。 */
    public void setServerChannelAvailable(boolean available) {
        invoker.setServerChannelAvailable(available);
    }

    /** 服务端回包入口：请求 id 配对或通用通道，统一进结果事件。 */
    public void onServerResults(long id, java.util.Collection<SearchResult> results, SearchRequest request) {
        invoker.onServerResults(id, results, request);
    }

    /**
     * 按运行期 ID 发起一次"世界里哪里有这个东西"的搜索。
     * 服务端有下发能力时由反射桥走服务端扫描，否则本地快照；结果异步回灌来源排序。
     */
    public boolean requestSearch(String rawId) {
        if (rawId == null || rawId.isBlank()) return false;
        SearchRequest req = rawId.trim().startsWith("#")
                ? SearchRequest.byTag(rawId) : SearchRequest.byId(rawId);
        return invoker.doSearch(req, null);
    }

    /** 主入口：把用户输入解析成规范化 ID 后生成完整计划。 */
    public AcquisitionPlan plan(String rawId, int count) {
        int want = count <= 0 ? 1 : count;
        DynamicItemResolver.Resolution r = DynamicItemResolver.resolve(rawId);
        String id = r.id == null || r.id.isEmpty() ? String.valueOf(rawId) : r.id;
        if (r.status == DynamicItemResolver.Status.UNIQUE_SHORT_NAME
                || r.status == DynamicItemResolver.Status.RESOLVED) {
            id = r.id;
        }

        List<String> warnings = new ArrayList<>();
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("input", rawId);
        diag.put("count", want);
        diag.put("resolution", r.status.name());
        diag.put("resolutionNote", r.note);
        diag.put("vanillaData", VanillaDataPack.get().diagnostics());
        diag.put("structureIndex", index.diagnostics());
        diag.put("provenance", guard.diagnose());

        AcquisitionPlan.Step skeleton;
        if (r.status == DynamicItemResolver.Status.SERVER_ONLY
                || r.status == DynamicItemResolver.Status.SERVER_ONLY_NO_FALLBACK) {
            skeleton = new AcquisitionPlan.Step(id, want, null, 0, List.of(), List.of(), false,
                    "服务端专有物品：运行期目录无客户端对象，不能合成/采集");
        } else {
            skeleton = graph.expand(id, want);
        }
        warnings.addAll(graph.warnings());
        diag.putAll(graph.diagnostics());

        AcquisitionPlan.Step filled = fill(skeleton);
        RecipeSource src = DynamicCatalogue.source();
        diag.put("executable", filled.executable());
        return new AcquisitionPlan(filled, DynamicCatalogue.snapshot().generation(),
                src.name(), warnings, diag);
    }

    /** 递归把骨架里的空 sources 填成有序候选（合成节点给 CRAFT，叶子给来源列表）。 */
    private AcquisitionPlan.Step fill(AcquisitionPlan.Step s) {
        List<AcquisitionPlan.Step> children = new ArrayList<>();
        for (AcquisitionPlan.Step c : s.children) children.add(fill(c));
        List<AcquisitionPlan.Source> sources;
        if (!s.children.isEmpty()) {
            sources = new ArrayList<>();
            sources.add(resolver.craftSource(s.recipeId, s.id));
            // 合成节点也可以直接由实体/结构来源拿到成品，作为备选一起排序
            sources.addAll(resolver.resolve(s.id, s.count));
            sources.sort(java.util.Comparator.comparingDouble(AcquisitionPlan.Source::score));
        } else {
            sources = resolver.resolve(s.id, s.count);
        }
        return new AcquisitionPlan.Step(s.id, s.count, s.recipeId, s.recipeOutputCount,
                children, sources, s.truncated, s.note);
    }

    /** 供命令层与 @shelldiag 打印的整体诊断。 */
    public Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("installed", INSTANCE != null);
        out.put("vanillaData", VanillaDataPack.get().diagnostics());
        out.put("structures", index.diagnostics());
        out.put("provenance", guard.diagnose());
        out.put("recipeSource", DynamicCatalogue.source().name());
        out.put("catalogueItems", DynamicCatalogue.itemIds().size());
        out.put("catalogueBlocks", DynamicCatalogue.blockIds().size());
        out.put("tags", adris.altoclef.multiversion.serverdata.DynamicCraftHints.tagIds().size());
        out.put("searchInvoker", invoker.diagnose());
        out.put("localSnapshots", localSnapshots.diagnose());
        out.put("community", adris.altoclef.multiversion.community.CommunityReferences.diagnose());
        out.put("searchApi", adris.altoclef.multiversion.community.SearchApiShape.diagnose());
        out.put("chunkScan", adris.altoclef.multiversion.community.ChunkScanPlan.diagnose(
                adris.altoclef.multiversion.community.ChunkScanPlan.plan(0, 0, 0, false, false), 0));
        out.put("lootShape", adris.altoclef.multiversion.community.LootTableShape.diagnose());
        out.put("commandShape", adris.altoclef.multiversion.community.CommandShape.diagnose());
        out.put("sourcePriority", adris.altoclef.multiversion.community.SourcePriority.chain());
        return out;
    }

    /** 断线：结构坐标与人工痕迹不跨服复用；配方/注册表快照由各自的 Store 清理。 */
    public void onDisconnect() {
        guard.clear();
        invoker.onDisconnect();
        resolver.clearKnown();
    }
}
