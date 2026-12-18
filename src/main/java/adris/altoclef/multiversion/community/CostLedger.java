package adris.altoclef.multiversion.community;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 代价账本：整合 Just Enough Calculation 的扁平化算式。
 *
 * 上游 JEC 核心算式：multiplier = ceil(需求量/产出量) = (amountB + amountA - 1) / amountB，
 * 代价列表有合并、缩放与 1000 步硬上限，背包槽位估算为 Σceil(数量/64)。
 * 本类只取被 RecipeGraph 实际消费的算式，不取 GUI / 数学计算器 / 配方库。
 */
public final class CostLedger {

    public static final int MAX_STEPS = 1000;
    public static final int STACK_SIZE = 64;

    public static final class Ledger {
        public final int craftTimes;
        public final int slots;
        public final boolean truncated;

        Ledger(int craftTimes, int slots, boolean truncated) {
            this.craftTimes = craftTimes;
            this.slots = slots;
            this.truncated = truncated;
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

    /** 一次性给展开层：次数、槽位估算、是否截断。 */
    public static Ledger settle(int required, int perCraft, List<String> ingredients) {
        int times = multiplier(required, perCraft);
        Map<String, Integer> totals = mergeAndScale(ingredients, times);
        boolean truncated = totals.containsKey("<truncated>") || times > MAX_STEPS;
        return new Ledger(Math.min(times, MAX_STEPS), slotEstimate(totals), truncated);
    }
}
