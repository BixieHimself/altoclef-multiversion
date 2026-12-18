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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 核心业务层的字符串级动态目录消费点。
 *
 * 与 DynamicCatalogue 的分工：Catalogue 保存"最新一代快照与查询入口"，本类把快照进一步整理成
 * 任务层可直接用的索引——按产物反查原料、按 ID 反查所属标签、按标签取成员、服务端专有物品及
 * 其替代物。全部只吃字符串 ID，不构造任何 Task / Item / Block 对象，也不写死任何物品/配方，
 * 因此 1.21 的 Yarn 与 26.x 的 official 在这一层没有区别。
 *
 * 由 ServerDataCoreBridge.install() 幂等挂载；数据经核心 EventBus 的四类事件到达，
 * 与网络线程、分片 ClassLoader、门面实现完全解耦。事件缺失时保留上一代索引，不返回半初始化状态。
 *
 * 用途：@catalog 的 ingredients/tag/diag 子命令，以及后续 tasks/util 按运行期目录解析名称。
 * 本类不宣称替代 TaskCatalogue 里带 MC 对象的静态资源表；那是下一阶段按 ID -> Item 解析后的工作。
 */
public final class DynamicCraftHints {

    private static final Map<String, Set<String>> INGREDIENTS_BY_OUTPUT = new ConcurrentHashMap<>();
    private static final Map<String, Set<String>> TAGS_BY_MEMBER = new ConcurrentHashMap<>();
    private static final Map<String, List<String>> MEMBERS_BY_TAG = new ConcurrentHashMap<>();
    private static final Map<String, String> ITEM_FALLBACK = new ConcurrentHashMap<>();
    private static volatile Set<String> SERVER_ITEM_IDS = Set.of();
    private static volatile Set<String> OUTPUTS = Set.of();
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
        System.out.println("[AltoClef][hints] 字符串级动态目录索引已挂载");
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
        // 注册表就绪本身不改变配方索引；只记一次诊断水位，保持索引与快照同代。
        if (evt.snapshot.generation() > generation) {
            // 注册表 generation 与配方 generation 是各自单调的两套计数，不互相覆盖。
            // 这里只在日志层暴露，查询索引仍以 RecipesUpdatedEvent 的 generation 为准。
            System.out.println("[AltoClef][hints] 注册表快照 generation=" + evt.snapshot.generation()
                    + "（配方索引 generation=" + generation + "）");
        }
    }

    private static void rebuildRecipes(ServerDataSnapshot snap) {
        Map<String, Set<String>> byOutput = new ConcurrentHashMap<>();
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
        INGREDIENTS_BY_OUTPUT.clear();
        INGREDIENTS_BY_OUTPUT.putAll(byOutput);
        OUTPUTS = Collections.unmodifiableSet(new LinkedHashSet<>(outputs));
    }

    private static void rebuildTags(Map<String, Map<String, List<String>>> tagsByKind) {
        Map<String, Set<String>> byMember = new ConcurrentHashMap<>();
        Map<String, List<String>> membersByTag = new ConcurrentHashMap<>();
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
        TAGS_BY_MEMBER.clear();
        TAGS_BY_MEMBER.putAll(byMember);
        MEMBERS_BY_TAG.clear();
        MEMBERS_BY_TAG.putAll(membersByTag);
    }

    private static void rebuildServerItems(ServerDataSnapshot snap) {
        Set<String> ids = new LinkedHashSet<>();
        for (String s : snap.serverItemIds()) {
            if (s != null && !s.isEmpty()) ids.add(normalize(s));
        }
        SERVER_ITEM_IDS = Collections.unmodifiableSet(ids);
        Map<String, String> fb = new ConcurrentHashMap<>();
        for (Map.Entry<String, String> e : snap.itemFallback().entrySet()) {
            if (e.getKey() != null && !e.getKey().isEmpty() && e.getValue() != null) {
                fb.put(normalize(e.getKey()), normalize(e.getValue()));
            }
        }
        ITEM_FALLBACK.clear();
        ITEM_FALLBACK.putAll(fb);
    }

    // ------------------------------------------------------------------
    // 查询入口（任务层/命令层）
    // ------------------------------------------------------------------

    /** 某产物的全部已知原料（含标签 ID，带 # 前缀）。 */
    public static Set<String> ingredientsFor(String outputId) {
        if (outputId == null || outputId.isEmpty()) return Set.of();
        Set<String> v = INGREDIENTS_BY_OUTPUT.get(normalize(outputId));
        return v == null ? Set.of() : Set.copyOf(v);
    }

    /** 某物品/方块 ID 所属的标签集合（带 # 前缀）。 */
    public static Set<String> tagsOf(String id) {
        if (id == null || id.isEmpty()) return Set.of();
        Set<String> v = TAGS_BY_MEMBER.get(normalize(id));
        return v == null ? Set.of() : Set.copyOf(v);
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

    /** 已登记的标签 ID 全表（带 # 前缀），供命令补全与标签名消歧。 */
    public static Set<String> tagIds() {
        return Set.copyOf(MEMBERS_BY_TAG.keySet());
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
        INGREDIENTS_BY_OUTPUT.clear();
        TAGS_BY_MEMBER.clear();
        MEMBERS_BY_TAG.clear();
        ITEM_FALLBACK.clear();
        SERVER_ITEM_IDS = Set.of();
        OUTPUTS = Set.of();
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
