package adris.altoclef.multiversion.acquire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 「获得 N 个某 ID」的完整计划树，全部以字符串 ID 表达，不含任何 MC 对象。
 *
 * 设计口径（用户要求）：
 *  - 输入一个物品/方块 ID 与可选数量（不写数量默认 1）；
 *  - 先查运行期配方表，递归展开成原料需求；
 *  - 每个叶子给出「从哪里来」的候选（实体掉落 / 结构容器战利品 / 结构内方块 / 自然采集 / 合成），
 *    按距离、可信度、是否可能破坏玩家建筑综合排序；
 *  - 绝不写死物品、方块、结构、配方 ID，全部来自运行期目录与版本化数据包索引。
 *
 * 本类只是不可变数据模型与诊断渲染，不做世界交互；实际执行由后续任务桥接层负责。
 * 纯 JDK，编译进分片，任意线程可安全读取。
 */
public final class AcquisitionPlan {

    /** 叶子来源类型，顺序即默认优先级（越靠前越优先）。 */
    public enum SourceKind {
        /** 背包/容器里已有，不需要任何世界交互。 */
        INVENTORY,
        /** 击杀/剪取实体获得（如羊 -> 羊毛）。 */
        ENTITY_DROP,
        /** 结构内容器的战利品（不破坏结构本体）。 */
        STRUCTURE_LOOT,
        /** 合成（由子步骤提供原料）。 */
        CRAFT,
        /** 结构内自然生成的方块（需 provenance 判据通过，默认关闭）。 */
        STRUCTURE_BLOCK,
        /** 世界中自然生成的方块/可采集物。 */
        WORLD_GATHER,
        /** 服务端专有物品，只有 ID 无客户端对象，不能真正获得。 */
        SERVER_ONLY,
        /** 目录无此 ID 或尚未同步。 */
        UNRESOLVED
    }

    /** 一个来源候选：带距离、可信度、provenance 结论与拒绝原因。 */
    public static final class Source {
        public final SourceKind kind;
        /** 关联 ID：实体类型 / 结构 ID / 配方 ID / 方块 ID，无则 null。 */
        public final String via;
        /** 与玩家的水平距离；未知为 -1。 */
        public final double distance;
        /** 0..1，来源证据强度（精确结构标记=1，/locate 回包=0.8，模板推断=0.5，猜测=0）。 */
        public final double confidence;
        /** 是否允许破坏该处方块（保守默认 false）。 */
        public final boolean harvestAllowed;
        /** 被拒绝/降级的人话原因，未拒绝时为空串。 */
        public final String reason;
        /** 该候选每次能给出的数量估计，未知为 1。 */
        public final int yield;

        public Source(SourceKind kind, String via, double distance, double confidence,
                      boolean harvestAllowed, String reason, int yield) {
            this.kind = kind;
            this.via = via;
            this.distance = distance;
            this.confidence = confidence;
            this.harvestAllowed = harvestAllowed;
            this.reason = reason == null ? "" : reason;
            this.yield = Math.max(1, yield);
        }

        /** 排序分：越小越优先。破坏性来源加巨大惩罚，置信度低/距离远线性惩罚。 */
        public double score() {
            double s = kind.ordinal() * 100.0;
            if (kind == SourceKind.STRUCTURE_BLOCK) s += harvestAllowed ? 250.0 : 1_000_000.0;
            if (!reason.isEmpty()) s += 10_000.0;
            if (distance >= 0) s += distance * 0.02;
            s += (1.0 - Math.max(0.0, Math.min(1.0, confidence))) * 60.0;
            return s;
        }

        @Override
        public String toString() {
            return kind + (via == null ? "" : "(" + via + ")")
                    + (distance >= 0 ? " d=" + (long) distance : "")
                    + " conf=" + confidence
                    + (harvestAllowed ? " harvest" : "")
                    + (reason.isEmpty() ? "" : " [" + reason + "]");
        }
    }

    /** 计划节点：一个 ID 需求 + 其配方展开出的子需求 + 来源候选。 */
    public static final class Step {
        public final String id;
        public final int count;
        /** 若来自合成，记录配方 ID（可能 null，1.21.2+ vanilla 包不可信）。 */
        public final String recipeId;
        /** 合成一次产出几个；叶子为 0。 */
        public final int recipeOutputCount;
        /** 子需求（原料），叶子为空。 */
        public final List<Step> children;
        /** 来源候选，已按 score 升序排好。 */
        public final List<Source> sources;
        /** 是否因循环/深度上限被截断。 */
        public final boolean truncated;
        public final String note;

        Step(String id, int count, String recipeId, int recipeOutputCount,
             List<Step> children, List<Source> sources, boolean truncated, String note) {
            this.id = id;
            this.count = Math.max(0, count);
            this.recipeId = recipeId;
            this.recipeOutputCount = recipeOutputCount;
            this.children = Collections.unmodifiableList(new ArrayList<>(children));
            this.sources = Collections.unmodifiableList(new ArrayList<>(sources));
            this.truncated = truncated;
            this.note = note == null ? "" : note;
        }

        public boolean isLeaf() {
            return children.isEmpty();
        }

        public boolean executable() {
            if (sources.isEmpty()) return false;
            Source best = sources.get(0);
            if (best.kind == SourceKind.SERVER_ONLY || best.kind == SourceKind.UNRESOLVED) return false;
            if (best.kind == SourceKind.STRUCTURE_BLOCK && !best.harvestAllowed) return false;
            if (!isLeaf()) {
                for (Step c : children) if (!c.executable()) return false;
            }
            return true;
        }
    }

    private final Step root;
    private final long generation;
    private final String sourceName;
    private final List<String> warnings;
    private final Map<String, Object> diagnostics;

    AcquisitionPlan(Step root, long generation, String sourceName,
                    List<String> warnings, Map<String, Object> diagnostics) {
        this.root = root;
        this.generation = generation;
        this.sourceName = sourceName;
        this.warnings = List.copyOf(warnings);
        this.diagnostics = Collections.unmodifiableMap(new LinkedHashMap<>(diagnostics));
    }

    public Step root() {
        return root;
    }

    public long generation() {
        return generation;
    }

    public String sourceName() {
        return sourceName;
    }

    public List<String> warnings() {
        return warnings;
    }

    public Map<String, Object> diagnostics() {
        return diagnostics;
    }

    /** 人类可读的缩进树，供 @get / @acquire 打印，不产生副作用。 */
    public List<String> render() {
        List<String> out = new ArrayList<>();
        renderStep(root, 0, out);
        return out;
    }

    private static void renderStep(Step s, int depth, List<String> out) {
        StringBuilder sb = new StringBuilder();
        sb.append("  ".repeat(Math.max(0, depth)));
        sb.append(s.id).append(" x").append(s.count);
        if (s.recipeOutputCount > 0) {
            sb.append(" <- ").append(s.recipeId == null ? "<无可信配方ID>" : s.recipeId)
                    .append(" (每次 ").append(s.recipeOutputCount).append(")");
        }
        if (s.truncated) sb.append(" [展开截断]");
        if (!s.note.isEmpty()) sb.append(" // ").append(s.note);
        out.add(sb.toString());
        if (!s.sources.isEmpty()) {
            StringBuilder src = new StringBuilder();
            src.append("  ".repeat(Math.max(0, depth + 1))).append("来源: ");
            for (int i = 0; i < Math.min(3, s.sources.size()); i++) {
                if (i > 0) src.append(" | ");
                src.append(s.sources.get(i));
            }
            out.add(src.toString());
        }
        for (Step c : s.children) renderStep(c, depth + 1, out);
    }

    /** 扁平统计，供诊断命令与静态自检断言。 */
    public Map<String, Object> summary() {
        Map<String, Object> out = new LinkedHashMap<>(diagnostics);
        out.put("target", root.id);
        out.put("count", root.count);
        out.put("generation", generation);
        out.put("source", sourceName);
        out.put("executable", root.executable());
        out.put("warnings", warnings.size());
        int[] acc = {0, 0, 0};
        countSteps(root, acc);
        out.put("steps", acc[0]);
        out.put("leaves", acc[1]);
        out.put("craftSteps", acc[2]);
        return out;
    }

    private static void countSteps(Step s, int[] acc) {
        acc[0]++;
        if (s.isLeaf()) acc[1]++;
        else acc[2]++;
        for (Step c : s.children) countSteps(c, acc);
    }
}
