package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 来源优先级：整合 Belfegor 的 source priority 与 @craftaudit 机械式实证思路。
 *
 * Belfegor ARCHITECTURE.md 的优先级链：
 *   已在库存 → 恢复光标 → 附近掉落 → 已编目潜影盒 → 已知容器 → 采集/挖矿 → 合成/熔炼 → 失败/游走
 * 设计原则写得很直白："不重复工作；优先已知存储；保持库存事务安全；只有存储没有才去采集/合成。"
 * 其 whitepaper 的 @get anvil 4 例子给出期望的展开结果（124 铁锭），
 * 而 @craftaudit 强制走真实的库存/合成/容器路径并逐条记录 pass/fail，
 * 明确"不假装合成"（does not pretend craft inside a planner）。
 *
 * 本类把这条链固化为可查询的权重表与审计记录，供 SourceResolver 打分使用；
 * 不搬它的任务树、UI、AI advisor、战斗/建造链。许可证未逐字核实，按 UNVERIFIED 独立重写。
 */
public final class SourcePriority {

    public enum Stage {
        ALREADY_IN_INVENTORY(0, "已有库存"),
        CURSOR_RECOVERY(1, "光标恢复"),
        NEARBY_DROPS(2, "附近掉落物"),
        CATALOGUED_SHULKER(3, "已编目潜影盒"),
        KNOWN_CONTAINER(4, "已知容器/统一搜索结果"),
        GATHER_OR_MINE(5, "世界采集/挖矿"),
        SMELT_OR_DIGEST(6, "熔炼/处理"),
        CRAFT_PREREQUISITE(7, "合成前置"),
        ENTITY_DROP(8, "实体掉落"),
        STRUCTURE_LOOT(9, "结构容器战利品"),
        STRUCTURE_BLOCK(10, "结构本体方块（破坏性，重罚）"),
        FAIL_OR_WANDER(99, "失败/游走");

        public final int rank;
        public final String label;

        Stage(int rank, String label) {
            this.rank = rank;
            this.label = label;
        }
    }

    private SourcePriority() {
    }

    /** 把阶段序号映射成可加进 score 的惩罚；破坏性来源额外加罚，保证"宁可漏采不误挖"。 */
    public static double penalty(Stage stage, boolean destructive) {
        if (stage == null) return 100.0;
        double base = stage.rank * 0.35;
        if (destructive) base += 50.0;
        return base;
    }

    public static List<String> chain() {
        List<String> out = new ArrayList<>();
        for (Stage s : Stage.values()) out.add(s.rank + ":" + s.name() + "=" + s.label);
        return out;
    }

    /**
     * @craftaudit 式机械验证：给出目标、叶子原料合计、每个 pass/fail 原因。
     * 刻意不做"假装在规划器里合成"——只有真实来源层返回的 satisfied 才算 pass。
     */
    public static Map<String, Object> audit(String target, int requested,
                                            java.util.Set<String> satisfied,
                                            java.util.Set<String> missing) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("target", target);
        m.put("requested", requested);
        m.put("satisfied", satisfied == null ? 0 : satisfied.size());
        m.put("missing", missing == null ? 0 : missing.size());
        m.put("pass", missing == null || missing.isEmpty());
        m.put("method", "真实来源层回执，不在规划器内假装合成");
        List<String> reasons = new ArrayList<>();
        if (missing != null) {
            for (String id : missing) reasons.add("FAIL " + id + " 无可用来源");
        }
        m.put("reasons", reasons);
        return m;
    }

    /** 输出数量复核：对应 whitepaper 的 "Verify count / Recount the output"。 */
    public static boolean verifyCount(int actual, int requested) {
        return actual >= requested;
    }
}
