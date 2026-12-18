package adris.altoclef.multiversion.community;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 强连通分量求解 + 分支 memo：整合 AE2CraftingPlanImprove / AE2-Supergiant 的规划机制。
 *
 * 上游结论（AE2CraftingPlanImprove README）：原生 AE2 算法在极端配方树上约 43 秒，
 * 改为「建图 + 局部 SCC 求解 + memo 复用」后首次约 80ms、缓存后 <20ms；AE2 官方指南亦明确
 * 朴素自动合成无法处理递归配方（如 1 redstone -> 2 redstone、smithing template）。
 *
 * 本仓此前 RecipeGraph 用 path 集合做循环检测，只能"截断"不能判定环的结构：
 * 同一批配方反复展开、多路径计划不稳定。这里把 recipe 图一次性建成有向图，
 * Tarjan 求 SCC，环内节点按编译期常量做一次局部求解并 memo，供展开层查询。
 *
 * 许可证：上游为 LGPL-3.0 系，本类只采用算法机制、独立重写，未复制其源码。
 * 纯 JDK、纯字符串 ID，不接触 MC / Baritone 编译期类型。
 */
public final class SccSolver {

    /** 一次局部求解的最大步数（对齐 JEC 的 1000 步硬上限，见 CostLedger）。 */
    public static final int MAX_LOCAL_STEPS = 1000;

    public static final class Result {
        public final List<List<String>> components;
        /** 含环的分量（size>1，或 size==1 且自环）。 */
        public final List<List<String>> cyclic;
        public final Map<String, Integer> componentOf;
        public final int memoSize;
        public final boolean truncated;

        Result(List<List<String>> components, List<List<String>> cyclic,
               Map<String, Integer> componentOf, int memoSize, boolean truncated) {
            this.components = components;
            this.cyclic = cyclic;
            this.componentOf = componentOf;
            this.memoSize = memoSize;
            this.truncated = truncated;
        }

        public boolean isCyclic(String id) {
            Integer c = componentOf.get(id);
            if (c == null) return false;
            for (List<String> comp : cyclic) {
                if (componentOf.getOrDefault(comp.get(0), -1) == c) return true;
            }
            return false;
        }
    }

    private final Map<String, Set<String>> graph;
    private final Map<String, Integer> memo = new HashMap<>();
    private final Map<String, Integer> index = new HashMap<>();
    private final Map<String, Integer> low = new HashMap<>();
    private final Deque<String> stack = new ArrayDeque<>();
    private final Set<String> onStack = new LinkedHashSet<>();
    private final List<List<String>> components = new ArrayList<>();
    private int counter;
    private int steps;
    private boolean truncated;

    /** edges: 产物 ID -> 其配方的原料候选 ID 集合（"或"关系已由调用方展开）。 */
    public SccSolver(Map<String, Set<String>> edges) {
        Map<String, Set<String>> copy = new HashMap<>();
        if (edges != null) {
            for (Map.Entry<String, Set<String>> e : edges.entrySet()) {
                copy.put(e.getKey(), new LinkedHashSet<>(e.getValue()));
            }
        }
        this.graph = Collections.unmodifiableMap(copy);
    }

    public Result solve() {
        for (String v : graph.keySet()) {
            if (!index.containsKey(v)) strongConnect(v);
        }
        List<List<String>> cyclic = new ArrayList<>();
        Map<String, Integer> componentOf = new HashMap<>();
        for (int i = 0; i < components.size(); i++) {
            List<String> comp = components.get(i);
            for (String id : comp) componentOf.put(id, i);
            boolean selfLoop = comp.size() == 1 && graph.getOrDefault(comp.get(0), Set.of())
                    .contains(comp.get(0));
            if (comp.size() > 1 || selfLoop) cyclic.add(comp);
        }
        // 环内节点做一次局部求解并 memo：等价于上游的 "local planning pass + memoize reusable results"
        for (List<String> comp : cyclic) {
            for (String id : comp) {
                if (steps >= MAX_LOCAL_STEPS) {
                    truncated = true;
                    break;
                }
                memo.computeIfAbsent(id, k -> localCost(k, new LinkedHashSet<>()));
                steps++;
            }
        }
        return new Result(List.copyOf(components), List.copyOf(cyclic),
                Map.copyOf(componentOf), memo.size(), truncated);
    }

    /** 局部代价：环内节点只算一次，遇到已在路径上的节点返回 1（不再递归），由 memo 复用。 */
    private int localCost(String id, Set<String> path) {
        Integer hit = memo.get(id);
        if (hit != null) return hit;
        if (!path.add(id)) return 1;
        int cost = 1;
        for (String next : graph.getOrDefault(id, Set.of())) {
            cost += localCost(next, path);
            if (cost > MAX_LOCAL_STEPS) break;
        }
        path.remove(id);
        int out = Math.min(cost, MAX_LOCAL_STEPS);
        memo.put(id, out);
        return out;
    }

    private void strongConnect(String v) {
        index.put(v, counter);
        low.put(v, counter);
        counter++;
        stack.push(v);
        onStack.add(v);
        for (String w : graph.getOrDefault(v, Set.of())) {
            if (!index.containsKey(w)) {
                strongConnect(w);
                low.put(v, Math.min(low.get(v), low.get(w)));
            } else if (onStack.contains(w)) {
                low.put(v, Math.min(low.get(v), index.get(w)));
            }
        }
        if (low.get(v).equals(index.get(v))) {
            List<String> comp = new ArrayList<>();
            String w;
            do {
                w = stack.pop();
                onStack.remove(w);
                comp.add(w);
            } while (!w.equals(v));
            components.add(List.copyOf(comp));
        }
    }

    public Map<String, Object> diagnose() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("graphNodes", graph.size());
        m.put("components", components.size());
        m.put("memo", memo.size());
        m.put("truncated", truncated);
        return m;
    }
}
