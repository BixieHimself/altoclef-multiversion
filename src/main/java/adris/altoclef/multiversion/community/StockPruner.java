package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 库存剪枝与可到达性证据：整合 minecraft-recipe-graph 的 plan/have 口径。
 *
 * 上游 README 的关键取舍：
 *  - 展开整条配方链，但在"AE2 网络已有的原料"处停止（have 剪枝）；
 *  - 在"矿石"处停止——矿是去挖的，不是去合成的；用 pack 自己的 ore* 注册作为信号，
 *    使购物清单写成 "4 Sednanite Ore" 而不是一路展开到最小面值；
 *  - 用 DIM/region/*.mca 的存在作为"该维度真的去过/可到达"的证据，
 *    没去过的行星就按"一趟旅程"计价而不是按圆石计价。
 *
 * 本仓对应：剪枝来源为运行期目录与统一搜索结果（不是 AE2 存档），
 * 维度证据为 StructureIndex 的坐标证据与玩家所在世界；一律不写死物品 ID。
 * 许可证：上游仓库许可证未逐字核实，按 UNVERIFIED 口径只采用机制、独立重写。
 */
public final class StockPruner {

    public static final class Pruned {
        public final Set<String> satisfied;
        public final Set<String> needed;
        public final Set<String> oreTerminals;
        public final Map<String, Object> diagnostics;

        Pruned(Set<String> satisfied, Set<String> needed, Set<String> oreTerminals,
               Map<String, Object> diagnostics) {
            this.satisfied = satisfied;
            this.needed = needed;
            this.oreTerminals = oreTerminals;
            this.diagnostics = diagnostics;
        }
    }

    private StockPruner() {
    }

    /**
     * @param leafIds      展开到叶子的原料 ID
     * @param available    已知可用（库存 / 已编目容器 / 统一搜索结果命中）
     * @param dimensionEvidence 有真实坐标/区块证据的维度或命名空间；空表示无可达性证据
     */
    public static Pruned prune(Set<String> leafIds, Set<String> available,
                               Set<String> dimensionEvidence) {
        Set<String> have = new LinkedHashSet<>();
        Set<String> need = new LinkedHashSet<>();
        Set<String> ores = new LinkedHashSet<>();
        Set<String> avail = available == null ? Set.of() : available;
        for (String id : leafIds == null ? Set.<String>of() : leafIds) {
            if (id == null || id.isEmpty()) continue;
            String n = normalize(id);
            if (avail.contains(n)) {
                have.add(n);
                continue;
            }
            need.add(n);
            if (looksLikeOre(n)) ores.add(n);
        }
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("leaves", leafIds == null ? 0 : leafIds.size());
        diag.put("prunedByStock", have.size());
        diag.put("remaining", need.size());
        diag.put("oreTerminals", ores.size());
        diag.put("dimensionEvidence", dimensionEvidence == null ? 0 : dimensionEvidence.size());
        diag.put("unreachablePricedAsTrip", dimensionEvidence == null || dimensionEvidence.isEmpty());
        return new Pruned(Collections.unmodifiableSet(have), Collections.unmodifiableSet(need),
                Collections.unmodifiableSet(ores), diag);
    }

    /** 矿石判定只看命名空间形状（ore / raw_ / deepslate 等），不写死具体矿名。 */
    public static boolean looksLikeOre(String id) {
        if (id == null) return false;
        String p = normalize(id);
        String path = p.contains(":") ? p.substring(p.indexOf(':') + 1) : p;
        return path.contains("ore") || path.startsWith("raw_") || path.startsWith("deepslate_")
                || path.endsWith("_ore");
    }

    /** 无维度证据时按"一趟旅程"计价：返回有限惩罚而不是把原料价压到 0。 */
    public static double reachabilityPenalty(Set<String> dimensionEvidence) {
        return dimensionEvidence == null || dimensionEvidence.isEmpty() ? 1000.0 : 0.0;
    }

    /** 稳定排序的购物清单输出（对应上游 "shopping list"）。 */
    public static List<String> shoppingList(Pruned p) {
        List<String> out = new ArrayList<>(p.needed);
        out.sort(String::compareTo);
        return List.copyOf(out);
    }

    private static String normalize(String id) {
        String s = id.toLowerCase(Locale.ROOT);
        return s.contains(":") ? s : "minecraft:" + s;
    }
}
