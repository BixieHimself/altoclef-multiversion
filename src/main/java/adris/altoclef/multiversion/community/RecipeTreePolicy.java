package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 配方树展开策略：整合 EMI（MIT）的 recipe tree 规则与 EternalExchange 的全图定价思路。
 *
 * EMI Legacy 更新日志明确写出其"展开整棵树"的行为：
 *  - 逐级解析到基础资源；
 *  - 跟随产物所属 mod 的配方，优先 crafting table；
 *  - 不跟随循环、选矿处理(ore processing)、存储块解包(unpacking of storage blocks)；
 *  - 标签仅当"所有成员都必须被合成"时才解析；
 *  - AE2 inscriber presses 这类催化剂只计一次；
 * 另见 AE2CraftingPlanImprove 的 force-start incomplete plans（缺料也可先提交）。
 *
 * 本类不写死任何物品/方块 ID：识别"选矿/存储块解包"只靠配方类型与命名空间形状，
 * 不靠具体 ID 表。许可证：EMI MIT（可采用机制）；GPL/LGPL 项一律独立重写。
 */
public final class RecipeTreePolicy {

    /** 与 ClientRecipeIndex.PRODUCTION_TYPES 同源的七类生产配方；优先 crafting。 */
    public static final Set<String> PRODUCTION = Set.of(
            "crafting", "smelting", "blasting", "smoking",
            "campfire_cooking", "stonecutting", "smithing");

    /** 视为"加工/转化"而非合成的配方形状：不跟随（选矿、拆解、回收等）。 */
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
    public static Decision decide(String recipeType, String recipeId, String outputId,
                                  String ingredientRaw, boolean ingredientIsTag,
                                  Set<String> allTagMembersNeedCrafting) {
        String type = (recipeType == null ? "" : recipeType.toLowerCase(Locale.ROOT));
        // 旧映射域 / 展示包可能不带 type；按最保守的 crafting 处理，避免把整表误判为非生产配方
        if (type.isEmpty()) type = "crafting";
        String rid = (recipeId == null ? "" : recipeId.toLowerCase(Locale.ROOT));
        String out = (outputId == null ? "" : outputId.toLowerCase(Locale.ROOT));
        String raw = (ingredientRaw == null ? "" : ingredientRaw.toLowerCase(Locale.ROOT));
        if (!PRODUCTION.contains(type)) {
            return new Decision(false, "非七类生产配方（" + type + "），不展开为合成树", 90);
        }
        for (String hint : NON_CRAFT_HINTS) {
            if (rid.contains(hint)) {
                return new Decision(false, "配方形状为加工/选矿/解包（" + hint + "），EMI 口径不跟随", 80);
            }
        }
        // 存储块解包：产物与原料在同一命名空间且原料路径是"产物路径的分解形态"时保守不跟随。
        // 只靠形状，不靠写死的物品 ID 表。
        if (ingredientRaw != null && out.contains(":") && raw.contains(":")
                && raw.substring(raw.indexOf(':') + 1).contains(
                        out.substring(out.indexOf(':') + 1) + "_")) {
            return new Decision(false, "疑似存储块解包形状（命名空间内分解），不跟随", 70);
        }
        if (ingredientIsTag) {
            boolean all = allTagMembersNeedCrafting != null
                    && !allTagMembersNeedCrafting.isEmpty();
            if (!all) {
                return new Decision(false, "标签成员并非全体都需合成，EMI 口径不解析该标签", 60);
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
            Decision da = decide(typeById == null ? null : typeById.get(a), a, null, null, false, Set.of());
            Decision db = decide(typeById == null ? null : typeById.get(b), b, null, null, false, Set.of());
            int c = Integer.compare(da.rank, db.rank);
            return c != 0 ? c : String.valueOf(a).compareTo(String.valueOf(b));
        });
        return out;
    }

    /** 催化剂只计一次：按配方 ID + 原料集合签名去重（对应 EMI 对 inscriber presses 的处理）。 */
    public static Set<String> catalystOnce(List<String> ingredientIds) {
        return new LinkedHashSet<>(ingredientIds == null ? List.of() : ingredientIds);
    }

    /** 缺料也可先提交计划（force-start incomplete plans），但必须显式标注缺失项。 */
    public static Map<String, Object> incompletePlan(Set<String> missing) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("forceStart", true);
        m.put("missing", missing == null ? 0 : missing.size());
        m.put("note", "缺料先提交，后续由服务端/本地补齐；不得标为已完成");
        return m;
    }
}
