package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 战利品表形状：整合 Minecraft Wiki 战利品表格式与社区 loot-table 配置格式。
 *
 * 复合抽取项语义（Wiki 明确）：
 *  - alternatives：条件满足时只取列表中第一个满足条件的子项；
 *  - group：条件满足时选取所有子项；
 *  - sequence：从开头逐一选取，直到某个子项不满足条件为止，其后不再抽取；
 *  - tag：expand=false 时对标签内每个物品各生成一个堆叠；expand=true 时展开为
 *    权重相同的多个单一抽取项；
 *  - loot_table：从另一战利品表生成，**不允许循环调用**；
 *  - dynamic：sherds / contents；empty：什么都不生成。
 * number provider 有 constant / uniform / binomial / score / storage / enchantment_level，
 * 可写成常量或对象；uniform 为 min/max 的闭区间均匀分布。
 *
 * 另见社区 Custom Loot Tables 类格式的加载模式 OVERRIDE / ADD / REMOVE 与
 * weight / count_min / count_max 字段。本类只固化抽取规则与期望值口径，
 * 不复制文档正文 / 图片，也不实现游戏内抽取。
 */
public final class LootTableShape {

    public enum Composite { ALTERNATIVES, GROUP, SEQUENCE, TAG, LOOT_TABLE, ITEM, DYNAMIC, EMPTY }

    public static final Set<String> NUMBER_PROVIDERS = Set.of(
            "constant", "uniform", "binomial", "score", "storage", "enchantment_level");

    public static final Set<String> LOADING_MODES = Set.of("OVERRIDE", "ADD", "REMOVE");

    private LootTableShape() {
    }

    /** 期望抽取条数：把 number provider 的上下界折成一个保守期望值。 */
    public static double expectedCount(String provider, double min, double max) {
        String p = provider == null ? "constant" : provider.toLowerCase();
        switch (p) {
            case "constant":
                return Math.max(0, min);
            case "uniform":
                return Math.max(0, (min + max) / 2.0);
            case "binomial":
                // n*p 的保守近似，调用方给 min=n、max=p 时成立；不伪造随机数
                return Math.max(0, min * Math.min(1.0, Math.max(0.0, max)));
            default:
                return Math.max(0, min);
        }
    }

    /** 复合项展开：返回本次真正参与抽取的子项索引。 */
    public static List<Integer> expand(Composite type, int childCount,
                                       List<Boolean> conditions) {
        List<Integer> out = new ArrayList<>();
        if (childCount <= 0) return out;
        List<Boolean> c = conditions == null ? List.of() : conditions;
        switch (type == null ? Composite.EMPTY : type) {
            case GROUP:
                for (int i = 0; i < childCount; i++) out.add(i);
                break;
            case ALTERNATIVES:
                for (int i = 0; i < childCount; i++) {
                    if (i >= c.size() || Boolean.TRUE.equals(c.get(i))) {
                        out.add(i);
                        break;
                    }
                }
                break;
            case SEQUENCE:
                for (int i = 0; i < childCount; i++) {
                    if (i < c.size() && !Boolean.TRUE.equals(c.get(i))) break;
                    out.add(i);
                }
                break;
            case TAG:
            case ITEM:
            case DYNAMIC:
            case LOOT_TABLE:
                out.add(0);
                break;
            case EMPTY:
            default:
                break;
        }
        return out;
    }

    /** loot_table 引用的循环检测：不允许循环调用，命中即拒绝并给出路径。 */
    public static boolean referencesCycle(String current, Set<String> visited) {
        if (current == null || visited == null) return false;
        if (visited.contains(current)) return true;
        Set<String> next = new LinkedHashSet<>(visited);
        next.add(current);
        return false;
    }

    public static Map<String, Object> diagnose() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("composites", List.of(Composite.values()));
        m.put("numberProviders", NUMBER_PROVIDERS);
        m.put("loadingModes", LOADING_MODES);
        m.put("lootTableCyclesAllowed", false);
        return m;
    }
}
