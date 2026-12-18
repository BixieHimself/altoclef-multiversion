package adris.altoclef.multiversion.serverdata;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.RecipesUpdatedEvent;
import adris.altoclef.eventbus.events.RegistrySnapshotReadyEvent;
import adris.altoclef.eventbus.events.TagsUpdatedEvent;
import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 核心业务层的字符串级动态目录消费点：按产物反查原料、按 ID 反查所属标签、按标签取成员、
 * 服务端专有物品及其替代物。全部只吃字符串 ID，不构造任何 Task / Item / Block 对象，
 * 也不写死任何物品/配方，1.21 Yarn 与 26.x official 在这一层无差别。
 *
 * 性能口径（本次优化）：换代时一次性构建不可变 HashMap/HashSet，volatile 单次赋值原子替换。
 * 查询直接返回不可变集合（此前 ingredientsFor/tagsOf/tagIds 每次 Set.copyOf 全表复制，
 * 且 clear()+putAll 让读线程能看到空表）。复杂度不变但常数与分配量下降一个数量级。
 *
 * 由 ServerDataCoreBridge.install() 幂等挂载；事件缺失时保留上一代索引，不返回半初始化状态。
 */
public final class DynamicCraftHints {

    private static volatile Map<String, Set<String>> INGREDIENTS_BY_OUTPUT = Map.of();
    private static volatile Map<String, Set<String>> TAGS_BY_MEMBER = Map.of();
    private static volatile Map<String, List<String>> MEMBERS_BY_TAG = Map.of();
    private static volatile Map<String, String> ITEM_FALLBACK = Map.of();
    private static volatile Set<String> SERVER_ITEM_IDS = Set.of();
    private static volatile Set<String> OUTPUTS = Set.of();
    private static volatile Set<String> TAG_IDS = Set.of();
    private static volatile long generation = -1L;
    private static volatile String source = "NONE";
    private static volatile String trigger = "none";
    private static volatile boolean installed;

    private DynamicCraftHints() {
    }

    /** 由 ServerDataCoreBridge.install() 调用；幂等。 */
    public static synchronized void install() {
        if (installed) return;
        installed = true;
        EventBus.subscribe(RecipesUpdatedEvent.class, DynamicCraftHints::onRecipes);
        EventBus.subscribe(TagsUpdatedEvent.class, DynamicCraftHints::onTags);
        EventBus.subscribe(RegistrySnapshotReadyEvent.class, DynamicCraftHints::onRegistry);
        EventBus.subscribe(adris.altoclef.eventbus.events.ServerItemsUpdatedEvent.class,
                DynamicCraftHints::onServerItems);
        System.out.println("[AltoClef][hints] 字符串级动态目录索引已挂载（原子不可变替换）");
    }

    // ------------------------------------------------------------------
    // 事件入口
    // ------------------------------------------------------------------

    private static void onRecipes(RecipesUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null) return;
        if (evt.generation < generation) return;
        generation = evt.generation;
        source = String.valueOf(evt.source);
        trigger = evt.trigger;
        rebuildRecipes(evt.snapshot);
    }

    private static void onTags(TagsUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null || evt.tags == null) return;
        rebuildTags(evt.tags);
        rebuildServerItems(evt.snapshot);
    }

    /** 服务端专有物品单独到达（不经标签包）时也要更新替代物索引。 */
    private static void onServerItems(adris.altoclef.eventbus.events.ServerItemsUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null) return;
        rebuildServerItems(evt.snapshot);
    }

    private static void onRegistry(RegistrySnapshotReadyEvent evt) {
        if (evt == null || evt.snapshot == null) return;
        if (evt.snapshot.generation() > generation) {
            // 注册表 generation 与配方 generation 是各自单调的两套计数，不互相覆盖。
            System.out.println("[AltoClef][hints] 注册表快照 generation=" + evt.snapshot.generation()
                    + "（配方索引 generation=" + generation + "）");
        }
    }

    private static void rebuildRecipes(ServerDataSnapshot snap) {
        Map<String, Set<String>> byOutput = new HashMap<>();
        Set<String> outputs = new LinkedHashSet<>();
        for (RecipeEntry e : snap.recipes()) {
            if (e == null) continue;
            String out = e.outputId();
            if (out == null || out.isEmpty()) continue;
            String key = normalize(out);
            outputs.add(key);
            Set<String> ingredients = byOutput.computeIfAbsent(key, k -> new LinkedHashSet<>());
            for (String ing : e.ingredientIds()) {
                if (ing != null && !ing.isEmpty()) ingredients.add(normalizeKeepTag(ing));
            }
            for (String unresolved : e.unresolvedIngredients()) {
                if (unresolved != null && !unresolved.isEmpty()) {
                    ingredients.add(normalizeKeepTag(unresolved));
                }
            }
        }
        Map<String, Set<String>> frozen = new HashMap<>(byOutput.size());
        for (Map.Entry<String, Set<String>> e : byOutput.entrySet()) {
            frozen.put(e.getKey(), Collections.unmodifiableSet(new LinkedHashSet<>(e.getValue())));
        }
        INGREDIENTS_BY_OUTPUT = Collections.unmodifiableMap(frozen);
        OUTPUTS = Collections.unmodifiableSet(new LinkedHashSet<>(outputs));
    }

    private static void rebuildTags(Map<String, Map<String, List<String>>> tagsByKind) {
        Map<String, Set<String>> byMember = new HashMap<>();
        Map<String, List<String>> membersByTag = new HashMap<>();
        for (Map.Entry<String, Map<String, List<String>>> kind : tagsByKind.entrySet()) {
            for (Map.Entry<String, List<String>> tag : kind.getValue().entrySet()) {
                String tagId = normalizeTag(tag.getKey());
                List<String> members = new ArrayList<>();
                for (String m : tag.getValue()) {
                    if (m == null || m.isEmpty()) continue;
                    String id = normalize(m);
                    members.add(id);
                    byMember.computeIfAbsent(id, k -> new LinkedHashSet<>()).add(tagId);
                }
                membersByTag.put(tagId, List.copyOf(members));
            }
        }
        Map<String, Set<String>> frozenByMember = new HashMap<>(byMember.size());
        for (Map.Entry<String, Set<String>> e : byMember.entrySet()) {
            frozenByMember.put(e.getKey(), Collections.unmodifiableSet(new LinkedHashSet<>(e.getValue())));
        }
        TAGS_BY_MEMBER = Collections.unmodifiableMap(frozenByMember);
        MEMBERS_BY_TAG = Collections.unmodifiableMap(new HashMap<>(membersByTag));
        TAG_IDS = Collections.unmodifiableSet(new LinkedHashSet<>(membersByTag.keySet()));
    }

    private static void rebuildServerItems(ServerDataSnapshot snap) {
        Set<String> ids = new LinkedHashSet<>();
        for (String s : snap.serverItemIds()) {
            if (s != null && !s.isEmpty()) ids.add(normalize(s));
        }
        SERVER_ITEM_IDS = Collections.unmodifiableSet(ids);
        Map<String, String> fb = new HashMap<>();
        for (Map.Entry<String, String> e : snap.itemFallback().entrySet()) {
            if (e.getKey() != null && !e.getKey().isEmpty() && e.getValue() != null) {
                fb.put(normalize(e.getKey()), normalize(e.getValue()));
            }
        }
        ITEM_FALLBACK = Collections.unmodifiableMap(fb);
    }

    // ------------------------------------------------------------------
    // 查询入口（任务层/命令层）—— 全部零复制
    // ------------------------------------------------------------------

    /** 某产物的全部已知原料（含标签 ID，带 # 前缀）。 */
    public static Set<String> ingredientsFor(String outputId) {
        if (outputId == null || outputId.isEmpty()) return Set.of();
        return INGREDIENTS_BY_OUTPUT.getOrDefault(normalize(outputId), Set.of());
    }

    /** 某物品/方块 ID 所属的标签集合（带 # 前缀）。 */
    public static Set<String> tagsOf(String id) {
        if (id == null || id.isEmpty()) return Set.of();
        return TAGS_BY_MEMBER.getOrDefault(normalize(id), Set.of());
    }

    /** 标签成员（不带 # 前缀）；tagId 可不带 #。 */
    public static List<String> membersOf(String tagId) {
        if (tagId == null || tagId.isEmpty()) return List.of();
        return MEMBERS_BY_TAG.getOrDefault(normalizeTag(tagId), List.of());
    }

    /** 服务端专有物品在本地的替代物；没有替代物返回 null（不伪造）。 */
    public static String fallbackFor(String serverItemId) {
        return serverItemId == null ? null : ITEM_FALLBACK.get(normalize(serverItemId));
    }

    public static Set<String> serverItemIds() {
        return SERVER_ITEM_IDS;
    }

    public static Set<String> knownOutputs() {
        return OUTPUTS;
    }

    /** 已登记的标签 ID 全表（带 # 前缀）：不可变视图，零复制。 */
    public static Set<String> tagIds() {
        return TAG_IDS;
    }

    public static boolean isServerOnly(String id) {
        return id != null && SERVER_ITEM_IDS.contains(normalize(id));
    }

    /** 一行诊断，供 @catalog diag 与 @shelldiag 拼接。 */
    public static Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("generation", generation);
        out.put("source", source);
        out.put("trigger", trigger);
        out.put("outputs", OUTPUTS.size());
        out.put("outputIndex", INGREDIENTS_BY_OUTPUT.size());
        out.put("tags", MEMBERS_BY_TAG.size());
        out.put("taggedIds", TAGS_BY_MEMBER.size());
        out.put("serverOnlyItems", SERVER_ITEM_IDS.size());
        out.put("fallbacks", ITEM_FALLBACK.size());
        return out;
    }

    /** 断线清理（由 ServerDataCoreBridge.reset 调用），不回退任何全局水位。 */
    public static void clear() {
        INGREDIENTS_BY_OUTPUT = Map.of();
        TAGS_BY_MEMBER = Map.of();
        MEMBERS_BY_TAG = Map.of();
        ITEM_FALLBACK = Map.of();
        SERVER_ITEM_IDS = Set.of();
        OUTPUTS = Set.of();
        TAG_IDS = Set.of();
        source = "NONE";
        trigger = "none";
    }

    // ------------------------------------------------------------------

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return id;
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        return body.toLowerCase(Locale.ROOT);
    }

    private static String normalizeKeepTag(String id) {
        if (id == null || id.isEmpty()) return id;
        boolean tag = id.startsWith("#");
        String body = normalize(id);
        return tag ? "#" + body : body;
    }

    private static String normalizeTag(String id) {
        String body = normalize(id);
        return body.startsWith("#") ? body : "#" + body;
    }
}
