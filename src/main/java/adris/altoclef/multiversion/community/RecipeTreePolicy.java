package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 配方树展开策略：整合 EMI（MIT）的 recipe tree 规则中本仓真正落地的部分。
 *
 * EMI Legacy 更新日志的"展开整棵树"行为里，本仓采用：
 *  - 只跟随七类生产配方，优先 crafting table；
 *  - 配方 ID 含选矿/加工/解包形状时不跟随（不跟随 ore processing / unpacking）；
 *  - 循环由 SccSolver 单独判明，不在本类重复截断。
 * 未落地：跟随产物所属 mod 的配方、标签"全体成员都需合成"才解析、催化剂只计一次。
 *
 * 本类不写死任何物品/方块 ID，只靠配方类型与 ID 形状判定。许可证：EMI MIT（可采用机制）。
 */
public final class RecipeTreePolicy {

    /** 与 ClientRecipeIndex.PRODUCTION_TYPES 同源的七类生产配方；优先 crafting。 */
    public static final Set<String> PRODUCTION = Set.of(
            "crafting", "smelting", "blasting", "smoking",
            "campfire_cooking", "stonecutting", "smithing");

    /** 视为"加工/转化"而非合成的配方 ID 形状：不跟随（选矿、拆解、回收等）。 */
    private static final List<String> NON_CRAFT_HINTS = List.of(
            "ore", "processing", "crushing", "milling", "washing", "purifying",
            "unpack", "decompress", "recycle", "salvage");

    public static final class Decision {
        public final boolean follow;
        public final String reason;
        public final int rank;

        Decision(boolean follow, String reason, int rank) {
            this.follow = follow;
            this.reason = reason;
            this.rank = rank;
        }

        @Override
        public String toString() {
            return (follow ? "FOLLOW " : "STOP ") + reason + " (rank=" + rank + ")";
        }
    }

    private RecipeTreePolicy() {
    }

    /** 是否跟随这条配方继续展开；rank 越小越优先（稳定排序用）。 */
    public static Decision decide(String recipeType, String recipeId) {
        String type = (recipeType == null ? "" : recipeType.toLowerCase(Locale.ROOT));
        // 旧映射域 / 展示包可能不带 type；按最保守的 crafting 处理，避免把整表误判为非生产配方
        if (type.isEmpty()) type = "crafting";
        String rid = (recipeId == null ? "" : recipeId.toLowerCase(Locale.ROOT));
        if (!PRODUCTION.contains(type)) {
            return new Decision(false, "非七类生产配方（" + type + "），不展开为合成树", 90);
        }
        for (String hint : NON_CRAFT_HINTS) {
            if (rid.contains(hint)) {
                return new Decision(false, "配方形状为加工/选矿/解包（" + hint + "），EMI 口径不跟随", 80);
            }
        }
        int rank = type.equals("crafting") ? 0
                : type.equals("smelting") || type.equals("blasting") || type.equals("smoking")
                || type.equals("campfire_cooking") ? 10
                : type.equals("stonecutting") ? 20 : 30;
        return new Decision(true, "生产配方 type=" + type + "，优先 crafting table", rank);
    }

    /** 多配方排序：crafting 优先、加工形状降权、配方 ID 稳定兜底。 */
    public static List<String> rankRecipeIds(List<String> ids, Map<String, String> typeById) {
        List<String> out = new ArrayList<>(ids == null ? List.of() : ids);
        out.sort((a, b) -> {
            Decision da = decide(typeById == null ? null : typeById.get(a), a);
            Decision db = decide(typeById == null ? null : typeById.get(b), b);
            int c = Integer.compare(da.rank, db.rank);
            return c != 0 ? c : String.valueOf(a).compareTo(String.valueOf(b));
        });
        return out;
    }
}
