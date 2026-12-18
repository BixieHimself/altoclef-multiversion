package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 库存剪枝：整合 minecraft-recipe-graph 的 plan/have 口径中本仓落地的部分。
 *
 *  - 展开整条配方链，在"世界里已知的原料"处停止（have 剪枝）；
 *  - 在"矿石"处停止——矿是去挖的，不是去合成的；用 ID 形状（ore / raw_ / deepslate_）
 *    作为信号，不写死具体矿名；
 *  - 输出稳定排序的购物清单。
 * 未落地：AE2 存档解析、DIM/region/*.mca 维度可达性证据、"一趟旅程"计价。
 *
 * have 必须由调用方传入真实证据集（SourceResolver.knownIds），不能拿补全候选全集冒充。
 * 许可证：上游仓库许可证未逐字核实，按 UNVERIFIED 口径只采用机制、独立重写。
 */
public final class StockPruner {

    public static final class Pruned {
        public final Set<String> satisfied;
        public final Set<String> needed;
        public final Set<String> oreTerminals;

        Pruned(Set<String> satisfied, Set<String> needed, Set<String> oreTerminals) {
            this.satisfied = satisfied;
            this.needed = needed;
            this.oreTerminals = oreTerminals;
        }
    }

    private StockPruner() {
    }

    /**
     * @param leafIds      展开到叶子的原料 ID
     * @param available    已知可用（库存 / 已编目容器 / 统一搜索结果命中）
     */
    public static Pruned prune(Set<String> leafIds, Set<String> available) {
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
        return new Pruned(Collections.unmodifiableSet(have), Collections.unmodifiableSet(need),
                Collections.unmodifiableSet(ores));
    }

    /** 矿石判定只看命名空间形状（ore / raw_ / deepslate 等），不写死具体矿名。 */
    public static boolean looksLikeOre(String id) {
        if (id == null) return false;
        String p = normalize(id);
        String path = p.contains(":") ? p.substring(p.indexOf(':') + 1) : p;
        return path.contains("ore") || path.startsWith("raw_") || path.startsWith("deepslate_")
                || path.endsWith("_ore");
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
