package adris.altoclef.multiversion.serverdata;

import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 一次性构建、原子替换、只读的目录视图。
 *
 * 优化前：hasItem 用 List.contains（O(n) 线性扫描注册表）；itemIds()/blockIds() 每次
 * Set.copyOf 全表复制；短名/前缀解析每次三重遍历全表并逐项 pathOf+toLowerCase；tab 补全
 * 每次合并五张全表。这些都在配方展开与命令补全的热循环里，复杂度是 O(n²) 且分配量爆炸。
 *
 * 优化后：快照/注册表换代时构建一次（O(n log n) 主要来自一次排序），之后
 *   - 精确命中 / 短名命中：O(1)（HashSet / byPath 倒排）
 *   - 前缀命中：O(log n + k)（有序数组二分定位区间，k 为命中数）
 *   - 全表读取：直接返回不可变视图，零复制
 *   - 配方按产物：预建不可变 List，零复制
 *
 * 视图完全不可变，读线程无锁；换代由 DynamicCatalogue 用 volatile 单次赋值完成，
 * 不存在"先 clear 再 putAll"这种读线程能看到空表的竞态窗口。
 * 纯 JDK，编译进分片，不接触 MC 对象，不写死任何 ID。
 */
public final class CatalogueView {

    /** 空视图：未同步时所有查询返回空，且不做任何分配。 */
    public static final CatalogueView EMPTY = new CatalogueView();

    private final long generation;
    private final Set<String> items;
    private final Set<String> blocks;
    private final Set<String> serverItems;
    private final Set<String> outputs;
    private final Set<String> tagIds;
    private final Set<String> candidates;
    /** 与 candidates 同源的不可变 List，供 tab 补全直接返回，零复制。 */
    private final List<String> candidateList;
    private final Map<String, List<String>> byPath;
    private final Map<String, List<String>> membersByTag;
    private final Map<String, List<RecipeEntry>> recipesByOutput;
    private final Map<String, RecipeEntry> recipesById;
    private final Map<String, Map<String, List<String>>> tags;
    private final String[] sortedCandidates;
    private final String[] sortedPaths;
    private final String[] pathOwners;
    /** 标签 path 前缀二分用：构造时一次排好，查询不再 toArray + sort。 */
    private final String[] sortedTagPaths;
    private final String[] tagPathOwners;

    private CatalogueView() {
        this.generation = 0L;
        this.items = Set.of();
        this.blocks = Set.of();
        this.serverItems = Set.of();
        this.outputs = Set.of();
        this.tagIds = Set.of();
        this.candidates = Set.of();
        this.candidateList = List.of();
        this.byPath = Map.of();
        this.membersByTag = Map.of();
        this.recipesByOutput = Map.of();
        this.recipesById = Map.of();
        this.tags = Map.of();
        this.sortedCandidates = new String[0];
        this.sortedPaths = new String[0];
        this.pathOwners = new String[0];
        this.sortedTagPaths = new String[0];
        this.tagPathOwners = new String[0];
    }

    /** 由 DynamicCatalogue 在换代时调用一次；全部索引从同一代 data/registry 自含构建。 */
    CatalogueView(long generation, ServerDataSnapshot data, RegistrySnapshot registry) {
        this.generation = generation;
        Set<String> it = new LinkedHashSet<>(registry.ids("item"));
        Set<String> bl = new LinkedHashSet<>(registry.ids("block"));
        Set<String> so = new LinkedHashSet<>(data.serverItemIds());
        this.items = Collections.unmodifiableSet(it);
        this.blocks = Collections.unmodifiableSet(bl);
        this.serverItems = Collections.unmodifiableSet(so);
        Set<String> outIds = new LinkedHashSet<>();
        for (RecipeEntry e : data.recipes()) {
            if (e != null && e.outputId() != null && !e.outputId().isEmpty()) {
                outIds.add(normalize(e.outputId().toLowerCase(Locale.ROOT)));
            }
        }
        this.outputs = Collections.unmodifiableSet(outIds);

        Map<String, List<String>> mt = new HashMap<>();
        Set<String> tids = new LinkedHashSet<>();
        for (Map.Entry<String, Map<String, List<String>>> kind : data.tags().entrySet()) {
            for (Map.Entry<String, List<String>> tag : kind.getValue().entrySet()) {
                String body = tag.getKey().toLowerCase(Locale.ROOT);
                if (body.startsWith("#")) body = body.substring(1);
                if (!body.contains(":")) body = "minecraft:" + body;
                String tid = "#" + body;
                tids.add(tid);
                List<String> mem = new ArrayList<>();
                for (String m : tag.getValue()) {
                    if (m != null && !m.isEmpty()) mem.add(normalize(m.toLowerCase(Locale.ROOT)));
                }
                mt.put(tid, mem);
            }
        }
        this.tagIds = Collections.unmodifiableSet(tids);
        Map<String, List<String>> frozenMembersForBuild = new HashMap<>(mt.size());
        for (Map.Entry<String, List<String>> e : mt.entrySet()) {
            frozenMembersForBuild.put(e.getKey(), List.copyOf(e.getValue()));
        }
        Map<String, List<String>> membersByTag = frozenMembersForBuild;

        // 候选全集：物品 + 方块 + 已知产物 + 服务端专有 + 标签，去重后一次成型
        Set<String> all = new LinkedHashSet<>(it.size() + bl.size() + so.size() + 64);
        all.addAll(it);
        all.addAll(bl);
        all.addAll(this.outputs);
        all.addAll(so);
        all.addAll(this.tagIds);
        this.candidates = Collections.unmodifiableSet(all);
        this.candidateList = List.copyOf(all);

        // 倒排：路径段 -> 规范化 ID；短名解析从"遍历全表"变成一次 Map.get
        Map<String, List<String>> paths = new HashMap<>();
        addToPathIndex(paths, it);
        addToPathIndex(paths, bl);
        addToPathIndex(paths, so);
        Map<String, List<String>> frozenPaths = new HashMap<>(paths.size());
        for (Map.Entry<String, List<String>> e : paths.entrySet()) {
            frozenPaths.put(e.getKey(), List.copyOf(e.getValue()));
        }
        this.byPath = Map.copyOf(frozenPaths);

        // 配方按产物 / 按 ID 一次建好，查询零复制
        Map<String, List<RecipeEntry>> byOut = new HashMap<>();
        Map<String, RecipeEntry> byId = new HashMap<>();
        for (RecipeEntry e : data.recipes()) {
            if (e == null) continue;
            if (e.hasId()) byId.put(e.id(), e);
            String out = e.outputId();
            if (out == null || out.isEmpty()) continue;
            byOut.computeIfAbsent(normalize(out), k -> new ArrayList<>(4)).add(e);
        }
        Map<String, List<RecipeEntry>> frozenOut = new HashMap<>(byOut.size());
        for (Map.Entry<String, List<RecipeEntry>> e : byOut.entrySet()) {
            frozenOut.put(e.getKey(), List.copyOf(e.getValue()));
        }
        this.recipesByOutput = Map.copyOf(frozenOut);
        this.recipesById = Map.copyOf(byId);

        Map<String, List<String>> frozenMembers = new HashMap<>();
        if (membersByTag != null) {
            for (Map.Entry<String, List<String>> e : membersByTag.entrySet()) {
                frozenMembers.put(e.getKey(), List.copyOf(e.getValue()));
            }
        }
        this.membersByTag = Map.copyOf(frozenMembers);
        this.tags = data.tags();

        // 前缀二分：有序候选数组 + 有序 path 数组（pathOwners[i] 对应 sortedPaths[i] 的 ID）
        this.sortedCandidates = all.toArray(new String[0]);
        Arrays.sort(this.sortedCandidates);
        int n = all.size();
        String[] ps = new String[n];
        String[] own = new String[n];
        int i = 0;
        for (String id : all) {
            ps[i] = pathOf(id).toLowerCase(Locale.ROOT);
            own[i] = id;
            i++;
        }
        // 按 path 排序但保持 owner 与之一一对应：先建索引再排序
        Integer[] order = new Integer[n];
        for (int k = 0; k < n; k++) order[k] = k;
        Arrays.sort(order, (a, b) -> ps[a].compareTo(ps[b]));
        this.sortedPaths = new String[n];
        this.pathOwners = new String[n];
        for (int k = 0; k < n; k++) {
            this.sortedPaths[k] = ps[order[k]];
            this.pathOwners[k] = own[order[k]];
        }

        int tn = this.tagIds.size();
        String[] tags = this.tagIds.toArray(new String[0]);
        String[] tps = new String[tn];
        for (int k = 0; k < tn; k++) tps[k] = pathOf(tags[k]).toLowerCase(Locale.ROOT);
        Integer[] torder = new Integer[tn];
        for (int k = 0; k < tn; k++) torder[k] = k;
        Arrays.sort(torder, (a, b) -> tps[a].compareTo(tps[b]));
        this.sortedTagPaths = new String[tn];
        this.tagPathOwners = new String[tn];
        for (int k = 0; k < tn; k++) {
            this.sortedTagPaths[k] = tps[torder[k]];
            this.tagPathOwners[k] = tags[torder[k]];
        }
    }

    private static void addToPathIndex(Map<String, List<String>> idx, Set<String> ids) {
        for (String id : ids) {
            if (id == null || id.isEmpty()) continue;
            idx.computeIfAbsent(pathOf(id).toLowerCase(Locale.ROOT), k -> new ArrayList<>(2)).add(id);
        }
    }

    public long generation() {
        return generation;
    }

    public Set<String> items() {
        return items;
    }

    public Set<String> blocks() {
        return blocks;
    }

    public Set<String> serverItems() {
        return serverItems;
    }

    public Set<String> outputs() {
        return outputs;
    }

    public Set<String> tagIds() {
        return tagIds;
    }

    /** tab 补全全集：已去重、已不可变，调用方零复制。 */
    public Set<String> candidates() {
        return candidates;
    }

    public List<String> candidateList() {
        return candidateList;
    }

    public boolean hasItem(String normalized) {
        return items.contains(normalized) || serverItems.contains(normalized);
    }

    public boolean hasBlock(String normalized) {
        return blocks.contains(normalized);
    }

    public boolean hasServerItem(String normalized) {
        return serverItems.contains(normalized);
    }

    /** 短名/路径名倒排命中；未命中返回空表（零分配）。 */
    public List<String> byPath(String path) {
        if (path == null || path.isEmpty()) return List.of();
        return byPath.getOrDefault(path.toLowerCase(Locale.ROOT), List.of());
    }

    public List<RecipeEntry> recipesFor(String normalizedOutput) {
        if (normalizedOutput == null || normalizedOutput.isEmpty()) return List.of();
        return recipesByOutput.getOrDefault(normalizedOutput, List.of());
    }

    public RecipeEntry recipeById(String id) {
        return id == null ? null : recipesById.get(id);
    }

    public List<String> members(String tagId) {
        return membersByTag.getOrDefault(tagId, List.of());
    }

    public Map<String, Map<String, List<String>>> tags() {
        return tags;
    }

    /**
     * 前缀命中：在有序 ID 数组上二分定位 [lower, upper)，再合并按 path 排序数组的命中区间。
     * 复杂度 O(log n + k)，不再逐项 toLowerCase / pathOf 分配。
     */
    public List<String> prefixMatches(String prefix) {
        String p = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        if (p.isEmpty()) return List.copyOf(candidates);
        LinkedHashSet<String> out = new LinkedHashSet<>();
        int lo = lowerBound(sortedCandidates, p);
        for (int i = lo; i < sortedCandidates.length; i++) {
            String s = sortedCandidates[i];
            if (!s.startsWith(p)) break;
            out.add(s);
        }
        int plo = lowerBound(sortedPaths, p);
        for (int i = plo; i < sortedPaths.length; i++) {
            String s = sortedPaths[i];
            if (!s.startsWith(p)) break;
            out.add(pathOwners[i]);
        }
        return List.copyOf(out);
    }

    /** 标签名前缀命中（供 resolveTag，直接走有序标签数组二分）。 */
    public List<String> tagPrefixMatches(String pathPrefix) {
        String p = pathPrefix == null ? "" : pathPrefix.toLowerCase(Locale.ROOT);
        if (p.isEmpty()) return List.of();
        List<String> out = new ArrayList<>();
        int lo = lowerBound(sortedTagPaths, p);
        for (int i = lo; i < sortedTagPaths.length; i++) {
            String path = sortedTagPaths[i];
            if (!path.startsWith(p)) break;
            out.add(tagPathOwners[i]);
        }
        return List.copyOf(out);
    }

    public Map<String, Object> diagnose() {
        Map<String, Object> m = new HashMap<>();
        m.put("generation", generation);
        m.put("items", items.size());
        m.put("blocks", blocks.size());
        m.put("serverItems", serverItems.size());
        m.put("outputs", outputs.size());
        m.put("tagIds", tagIds.size());
        m.put("candidates", candidates.size());
        m.put("byPath", byPath.size());
        m.put("recipesByOutput", recipesByOutput.size());
        m.put("recipesById", recipesById.size());
        return m;
    }

    private static int lowerBound(String[] arr, String key) {
        int lo = 0, hi = arr.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (arr[mid].compareTo(key) < 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    private static String pathOf(String id) {
        String body = id.startsWith("#") ? id.substring(1) : id;
        int i = body.lastIndexOf(':');
        return i < 0 ? body : body.substring(i + 1);
    }

    private static String normalize(String id) {
        return id.contains(":") ? id : "minecraft:" + id;
    }
}
