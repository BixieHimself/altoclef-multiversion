package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 代价账本：整合 Just Enough Calculation 的扁平化算式与步骤优化机制。
 *
 * 上游 JEC 核心算式：multiplier = ceil(需求量/产出量) = (amountB + amountA - 1) / amountB，
 * 代价列表有合并、缩放与 1000 步硬上限；STEPS 模式用贪心重排 + 死胡同时逆序回退，
 * 背包槽位估算为 Σceil(数量/64)。本类只取算法，不取 GUI / 数学计算器 / 配方库。
 *
 * 与 RecipeGraph 的关系：RecipeGraph 决定"展开成什么树"，本类决定"每次合成几遍、
 * 原料总量多少、按什么顺序做、需要几个格子"，并把硬上限统一到一处。
 */
public final class CostLedger {

    public static final int MAX_STEPS = 1000;
    public static final int STACK_SIZE = 64;

    public static final class Ledger {
        public final Map<String, Integer> rawTotals;
        public final List<String> order;
        public final int craftTimes;
        public final int slots;
        public final boolean truncated;
        public final String note;

        Ledger(Map<String, Integer> rawTotals, List<String> order, int craftTimes,
               int slots, boolean truncated, String note) {
            this.rawTotals = rawTotals;
            this.order = order;
            this.craftTimes = craftTimes;
            this.slots = slots;
            this.truncated = truncated;
            this.note = note;
        }
    }

    private CostLedger() {
    }

    /** JEC 同形整数上取整，不引入浮点。 */
    public static int multiplier(int required, int perCraft) {
        int b = Math.max(1, perCraft);
        int a = Math.max(0, required);
        return (a + b - 1) / b;
    }

    /** 背包槽位估算：Σceil(数量/64)，与上游 STEPS 模式一致。 */
    public static int slotEstimate(Map<String, Integer> totals) {
        int slots = 0;
        if (totals == null) return 0;
        for (Integer n : totals.values()) {
            if (n == null || n <= 0) continue;
            slots += multiplier(n, STACK_SIZE);
        }
        return slots;
    }

    /** 合并同类项并整体缩放；超过上限时截断并标记，绝不静默溢出。 */
    public static Map<String, Integer> mergeAndScale(List<String> ingredients, int times) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        int steps = 0;
        for (String id : ingredients == null ? List.<String>of() : ingredients) {
            if (id == null || id.isEmpty()) continue;
            if (++steps > MAX_STEPS) break;
            totals.merge(id, 1, Integer::sum);
        }
        boolean truncated = steps > MAX_STEPS || ingredients != null && ingredients.size() > MAX_STEPS;
        int scale = Math.max(1, Math.min(times, MAX_STEPS));
        Map<String, Integer> scaled = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : totals.entrySet()) {
            scaled.put(e.getKey(), Math.min(MAX_STEPS, e.getValue() * scale));
        }
        if (truncated) scaled.put("<truncated>", 1);
        return Collections.unmodifiableMap(scaled);
    }

    /**
     * STEPS 贪心重排：优先做"原料已齐备"的步骤；死胡同时逆序回退一步再试。
     * available 为当前可用原料 ID 集合，steps 的元素是 (产物, 所需原料串) 的简化表示。
     */
    public static List<String> greedyOrder(List<String> stepIds, Map<String, Set<String>> stepNeeds,
                                           Set<String> available) {
        Set<String> have = new LinkedHashSet<>(available == null ? Set.of() : available);
        List<String> pending = new ArrayList<>(stepIds == null ? List.of() : stepIds);
        List<String> out = new ArrayList<>();
        boolean deadEnd = false;
        int guard = 0;
        while (!pending.isEmpty() && guard++ < MAX_STEPS) {
            String picked = null;
            for (String s : pending) {
                Set<String> need = stepNeeds == null ? Set.of()
                        : stepNeeds.getOrDefault(s, Set.of());
                if (have.containsAll(need)) {
                    picked = s;
                    break;
                }
            }
            if (picked == null) {
                deadEnd = true;
                // 逆序回退：把最后一个已排步骤退回待办，尝试恢复可解性
                if (!out.isEmpty()) {
                    String back = out.remove(out.size() - 1);
                    pending.add(0, back);
                    have.remove(back);
                    continue;
                }
                break;
            }
            pending.remove(picked);
            out.add(picked);
            have.add(picked);
        }
        if (deadEnd && !pending.isEmpty()) out.addAll(pending);
        return List.copyOf(out);
    }

    /** 一次性给展开层：次数、原料总量、执行顺序、槽位估算、是否截断。 */
    public static Ledger settle(int required, int perCraft, List<String> ingredients) {
        int times = multiplier(required, perCraft);
        Map<String, Integer> totals = mergeAndScale(ingredients, times);
        List<String> order = greedyOrder(new ArrayList<>(totals.keySet()), Map.of(), Set.of());
        boolean truncated = totals.containsKey("<truncated>") || times > MAX_STEPS;
        return new Ledger(totals, order, Math.min(times, MAX_STEPS),
                slotEstimate(totals), truncated,
                "JEC 算式 multiplier=(req+per-1)/per；STEPS 贪心重排 + 逆序回退；上限 " + MAX_STEPS);
    }
}
