package adris.altoclef.multiversion.serverdata;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.RecipesUpdatedEvent;
import adris.altoclef.eventbus.events.RegistrySnapshotReadyEvent;
import adris.altoclef.eventbus.events.TagsUpdatedEvent;
import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 核心可读的动态目录：把"不写死物品/方块/配方"落成一处可查询入口。
 *
 * 此前框架层（门面、快照、事件）齐了，但核心仍只能去读自己的静态字段；本类由
 * ServerDataCoreBridge.install() 挂载四类事件订阅，维护最新的物品/方块/标签/配方视图。
 * 业务消费点为 commands/CatalogueCommand（@catalog 查询），后续 tasks/util 可直接调用
 * {@link #recipesFor(String)} / {@link #hasItem(String)} / {@link #members(String, String)}，
 * 不再把 ID 写死在源码里。
 *
 * 数据来源层次（与调研结论一致）：
 *  - 物品/方块/状态/组件：客户端运行时注册表枚举（RegistrySnapshotReadyEvent），自动含其他 mod；
 *  - 标签：服务端同步后重建（TagsUpdatedEvent），带 # 前缀；
 *  - 配方：vanilla 下发包（1.21.2+ 只有展示数据、id 为 null）、fabric:recipe_sync（完整带 ID）、
 *    离线 JSON 保底（RecipesUpdatedEvent 的 source 字段区分）；
 *  - 服务器独有物品：ServerDataSnapshot.serverItemIds / itemFallback，由自定义 payload 补充。
 *
 * 所有字段用不可变快照或并发 Map 原子替换；读取无锁、写入只发生在事件回调（网络/主线程），
 * 事件缺失时保留上一代，绝不返回半初始化状态。
 *
 * preprocessor：源码 = mainProject 1.21.4，不使用条件宏，十节点同一份字节码语义。
 */
public final class DynamicCatalogue {

    private static volatile ServerDataSnapshot data = ServerDataSnapshot.empty();
    private static volatile RegistrySnapshot registry = RegistrySnapshot.empty();
    private static final Map<String, List<RecipeEntry>> BY_OUTPUT = new ConcurrentHashMap<>();
    private static final Map<String, RecipeEntry> BY_ID = new ConcurrentHashMap<>();
    private static volatile boolean installed;
    private static volatile long lastGeneration = -1L;

    private DynamicCatalogue() {
    }

    /** 由 ServerDataCoreBridge.install() 调用；幂等。 */
    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        EventBus.subscribe(RecipesUpdatedEvent.class, DynamicCatalogue::onRecipes);
        EventBus.subscribe(TagsUpdatedEvent.class, DynamicCatalogue::onTags);
        EventBus.subscribe(RegistrySnapshotReadyEvent.class, DynamicCatalogue::onRegistry);
        EventBus.subscribe(adris.altoclef.eventbus.events.ServerItemsUpdatedEvent.class,
                DynamicCatalogue::onServerItems);
        EventBus.subscribe(adris.altoclef.eventbus.events.ServerModDetectedEvent.class,
                evt -> System.out.println("[AltoClef][catalogue] 服务端能力=" + evt.jeiStatus
                        + " channels=" + evt.channels.size()));
        System.out.println("[AltoClef][catalogue] 动态目录已挂载（4 类事件）");
    }

    private static void onRecipes(RecipesUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null || evt.generation <= lastGeneration) {
            return;
        }
        lastGeneration = evt.generation;
        data = evt.snapshot;
        rebuildRecipeIndex(evt.snapshot);
    }

    private static void onTags(TagsUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null || evt.generation < lastGeneration) {
            return;
        }
        // 与 onRecipes 共用单一 generation 水位；且 data 换快照后必须重建索引，
        // 否则 recipes() 与 BY_OUTPUT/BY_ID 来自不同代快照（D4）。
        if (evt.generation > lastGeneration) {
            lastGeneration = evt.generation;
        }
        data = evt.snapshot;
        rebuildRecipeIndex(evt.snapshot);
    }

    /** 服务端专有物品单独到达：只换快照，不重建配方索引（generation 不变）。 */
    private static void onServerItems(adris.altoclef.eventbus.events.ServerItemsUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null) {
            return;
        }
        if (evt.snapshot.generation() < lastGeneration) {
            return;
        }
        data = evt.snapshot;
    }

    private static void onRegistry(RegistrySnapshotReadyEvent evt) {
        if (evt == null || evt.snapshot == null) {
            return;
        }
        registry = evt.snapshot;
    }

    private static void rebuildRecipeIndex(ServerDataSnapshot snap) {
        Map<String, List<RecipeEntry>> byOutput = new ConcurrentHashMap<>();
        Map<String, RecipeEntry> byId = new ConcurrentHashMap<>();
        for (RecipeEntry e : snap.recipes()) {
            if (e == null) {
                continue;
            }
            if (e.hasId()) {
                byId.put(e.id(), e);
            }
            String out = e.outputId();
            if (out != null && !out.isEmpty()) {
                byOutput.computeIfAbsent(normalize(out), k -> new ArrayList<>()).add(e);
            }
        }
        BY_OUTPUT.clear();
        BY_OUTPUT.putAll(byOutput);
        BY_ID.clear();
        BY_ID.putAll(byId);
    }

    private static String normalize(String id) {
        return id.contains(":") ? id : "minecraft:" + id;
    }

    // ------------------------------------------------------------------
    // 核心查询入口（全部只吃字符串 ID，不依赖任何 MC 类型）
    // ------------------------------------------------------------------

    public static List<RecipeEntry> recipesFor(String outputId) {
        if (outputId == null || outputId.isEmpty()) {
            return List.of();
        }
        List<RecipeEntry> v = BY_OUTPUT.get(normalize(outputId));
        return v == null ? List.of() : List.copyOf(v);
    }

    public static RecipeEntry recipeById(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static boolean hasItem(String id) {
        return id != null && (registry.ids("item").contains(normalize(id))
                || data.serverItemIds().contains(normalize(id)));
    }

    public static boolean hasBlock(String id) {
        return id != null && registry.ids("block").contains(normalize(id));
    }

    public static List<String> members(String kind, String tagId) {
        Map<String, List<String>> byTag = data.tags().get(kind);
        if (byTag == null) {
            return List.of();
        }
        String key = tagId == null ? "" : (tagId.startsWith("#") ? tagId : "#" + normalize(tagId));
        return byTag.getOrDefault(key, List.of());
    }

    public static Set<String> itemIds() {
        return Set.copyOf(registry.ids("item"));
    }

    public static Set<String> blockIds() {
        return Set.copyOf(registry.ids("block"));
    }

    public static List<RecipeEntry> recipes() {
        return data.recipes();
    }

    public static RecipeSource source() {
        return data.source();
    }

    public static boolean hasTrustedRecipeIds() {
        return data.source() == RecipeSource.FABRIC_SYNC;
    }

    public static ServerDataSnapshot snapshot() {
        return data;
    }

    public static RegistrySnapshot registry() {
        return registry;
    }

    /** 断线由 ServerDataCoreBridge.reset() 间接触发；这里显式提供清理，避免跨服串数据。 */
    public static void clear() {
        data = ServerDataSnapshot.empty();
        registry = RegistrySnapshot.empty();
        BY_OUTPUT.clear();
        BY_ID.clear();
        lastGeneration = -1L;
    }
}
