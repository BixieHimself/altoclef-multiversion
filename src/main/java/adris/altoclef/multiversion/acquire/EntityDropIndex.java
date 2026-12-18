package adris.altoclef.multiversion.acquire;

import adris.altoclef.multiversion.serverdata.DynamicCraftHints;
import adris.altoclef.multiversion.serverdata.DynamicItemResolver;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 实体掉落索引：从本版本 client.jar 的 loot_table/entities/ 抽取结果，回答"这东西能杀谁拿到"。
 *
 * 羊毛场景的关键：entities/sheep/&lt;color&gt;.json 的变体已归并为同一个 minecraft:sheep，
 * 因此"周围只有黑羊"不会导致找不到羊——黑羊和白毛羊是同一实体类型、不同战利品表变体。
 * 白色羊毛既可能由羊直接掉，也可能由「白染料 + 任意彩色羊毛」合成，两条路径由
 * RecipeGraph + SourceResolver 按当前可得性打分决定，不在本类里写死。
 *
 * 只给"可能的实体类型"，不承诺附近一定有该实体、不模拟掉落概率、不写死任何 ID。
 * 纯 JDK，编译进分片。
 */
public final class EntityDropIndex {

    public static final class Candidate {
        public final String entity;
        public final String lootTable;
        /** 该战利品表里所有可能的掉落物（诊断用，不代表必掉）。 */
        public final Set<String> items;
        public final double confidence;
        public final String note;

        Candidate(String entity, String lootTable, Set<String> items, double confidence, String note) {
            this.entity = entity;
            this.lootTable = lootTable;
            this.items = Set.copyOf(items);
            this.confidence = confidence;
            this.note = note;
        }

        @Override
        public String toString() {
            return entity + "(" + lootTable + ") conf=" + confidence + " " + note;
        }
    }

    private EntityDropIndex() {
    }

    /** 该物品可由哪些实体的战利品表获得。 */
    public static List<Candidate> sourcesFor(String itemId) {
        String id = normalize(itemId);
        List<Candidate> out = new ArrayList<>();
        for (VanillaDataPack.DropRow row : VanillaDataPack.get().entitiesDropping(id)) {
            out.add(new Candidate(row.entity, row.lootTable, row.items, 0.6,
                    "版本化实体战利品表证据；不承诺附近存在该实体或必定掉落"));
        }
        // 运行期标签（如 #minecraft:wool）展开后，每个成员的实体掉落也计入候选
        for (String tag : DynamicCraftHints.tagIds()) {
            List<String> members = DynamicCraftHints.membersOf(tag);
            if (members.isEmpty() || !members.contains(id)) continue;
            for (String member : members) {
                for (VanillaDataPack.DropRow row : VanillaDataPack.get().entitiesDropping(normalize(member))) {
                    out.add(new Candidate(row.entity, row.lootTable, row.items, 0.55,
                            "经运行期标签 " + tag + " 展开得到；同族成员可互为来源"));
                }
            }
            break;
        }
        return dedup(out);
    }

    /** 一组候选物品（"或"关系）共同可来自哪些实体，用于标签原料的批量决策。 */
    public static List<Candidate> sourcesForAnyOf(List<String> itemIds) {
        Map<String, Candidate> byEntity = new LinkedHashMap<>();
        if (itemIds != null) {
            for (String id : itemIds) {
                for (Candidate c : sourcesFor(id)) {
                    byEntity.putIfAbsent(c.entity + "|" + c.lootTable, c);
                }
            }
        }
        return new ArrayList<>(byEntity.values());
    }

    /** 当前目录里该 ID 是否至少有一个实体来源（用于配方选择的可得性打分）。 */
    public static double availability(String itemId) {
        List<Candidate> c = sourcesFor(itemId);
        if (c.isEmpty()) return 0.0;
        return Math.min(1.0, 0.4 + 0.1 * c.size());
    }

    /** 诊断：给出 ID 的解析结果、实体来源数、标签归属。 */
    public static Map<String, Object> diagnose(String itemId) {
        Map<String, Object> out = new LinkedHashMap<>();
        DynamicItemResolver.Resolution r = DynamicItemResolver.resolve(itemId);
        out.put("resolution", r.toString());
        out.put("entitySources", sourcesFor(itemId).size());
        out.put("tags", DynamicCraftHints.tagsOf(itemId));
        out.put("vanillaDataLoaded", VanillaDataPack.get().loaded());
        return out;
    }

    private static List<Candidate> dedup(List<Candidate> src) {
        Set<String> seen = new LinkedHashSet<>();
        List<Candidate> out = new ArrayList<>();
        for (Candidate c : src) {
            if (seen.add(c.entity + "|" + c.lootTable)) out.add(c);
        }
        return out;
    }

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return "";
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        return body.toLowerCase(java.util.Locale.ROOT);
    }
}
