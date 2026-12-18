package adris.altoclef.multiversion.serverdata;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.RecipesUpdatedEvent;
import adris.altoclef.eventbus.events.RegistrySnapshotReadyEvent;
import adris.altoclef.eventbus.events.TagsUpdatedEvent;
import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 核心可读的动态目录：把"不写死物品/方块/配方"落成一处可查询入口。
 *
 * 数据来源层次（与调研结论一致）：
 *  - 物品/方块/状态/组件：客户端运行时注册表枚举（RegistrySnapshotReadyEvent）；
 *  - 标签：服务端同步后重建（TagsUpdatedEvent），带 # 前缀；
 *  - 配方：vanilla 下发包 / fabric:recipe_sync / 客户端本地全量索引 / 离线 JSON 保底；
 *  - 服务器独有物品：ServerDataSnapshot.serverItemIds / itemFallback。
 *
 * 性能口径（本次优化）：换代时一次性构建 {@link CatalogueView}（倒排 + 有序前缀数组 +
 * 不可变配方索引），用 volatile 单次赋值原子替换。所有查询走视图，无锁、零全表复制：
 *   - hasItem/hasBlock：HashSet O(1)（此前 List.contains 为 O(n)）
 *   - itemIds()/blockIds()/recipesFor()：直接返回不可变集合（此前每次 Set/List.copyOf 全表）
 *   - 短名/前缀解析：倒排 O(1) / 有序数组二分 O(log n + k)
 * 且不再有 ConcurrentHashMap「clear 再 putAll」中间态，读线程不可能看到空索引。
 *
 * preprocessor：源码 = mainProject 1.21.4，不使用条件宏，十节点同一份字节码语义。
 */
public final class DynamicCatalogue {

    private static volatile ServerDataSnapshot data = ServerDataSnapshot.empty();
    private static volatile RegistrySnapshot registry = RegistrySnapshot.empty();
    private static volatile CatalogueView view = CatalogueView.EMPTY;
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
        System.out.println("[AltoClef][catalogue] 动态目录已挂载（4 类事件，原子视图索引）");
    }

    private static void onRecipes(RecipesUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null || evt.generation <= lastGeneration) {
            return;
        }
        lastGeneration = evt.generation;
        data = evt.snapshot;
        rebuildView();
    }

    private static void onTags(TagsUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null || evt.generation < lastGeneration) {
            return;
        }
        // 与 onRecipes 共用单一 generation 水位；换快照后必须整体重建视图，
        // 否则 recipes() 与按产物索引会来自不同代快照（D4）。
        if (evt.generation > lastGeneration) {
            lastGeneration = evt.generation;
        }
        data = evt.snapshot;
        rebuildView();
    }

    /** 服务端专有物品单独到达：generation 不变，但仍需重建视图以纳入新的 serverItemIds。 */
    private static void onServerItems(adris.altoclef.eventbus.events.ServerItemsUpdatedEvent evt) {
        if (evt == null || evt.snapshot == null) {
            return;
        }
        if (evt.snapshot.generation() < lastGeneration) {
            return;
        }
        data = evt.snapshot;
        rebuildView();
    }

    private static void onRegistry(RegistrySnapshotReadyEvent evt) {
        if (evt == null || evt.snapshot == null) {
            return;
        }
        registry = evt.snapshot;
        rebuildView();
    }

    /** 换代：一次构建、一次 volatile 赋值，读线程永远看到完整一致的一代索引。 */
    private static void rebuildView() {
        try {
            view = new CatalogueView(lastGeneration < 0 ? 0L : lastGeneration, data, registry);
        } catch (Throwable t) {
            // 构建失败保留上一代完整视图，绝不留半初始化状态
            System.out.println("[AltoClef][catalogue] 视图重建失败，保留上一代: " + t);
        }
    }

    /** 供解析器与命令层直接消费的只读视图。 */
    public static CatalogueView view() {
        return view;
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
        return view.recipesFor(normalize(outputId.toLowerCase(java.util.Locale.ROOT)));
    }

    public static RecipeEntry recipeById(String id) {
        return view.recipeById(id);
    }

    public static boolean hasItem(String id) {
        return id != null && view.hasItem(normalize(id.toLowerCase(java.util.Locale.ROOT)));
    }

    public static boolean hasBlock(String id) {
        return id != null && view.hasBlock(normalize(id.toLowerCase(java.util.Locale.ROOT)));
    }

    public static List<String> members(String kind, String tagId) {
        Map<String, List<String>> byTag = view.tags().get(kind);
        if (byTag == null) {
            return List.of();
        }
        String key = tagId == null ? "" : (tagId.startsWith("#") ? tagId : "#" + normalize(tagId));
        return byTag.getOrDefault(key, List.of());
    }

    /** 不可变视图，零复制。 */
    public static Set<String> itemIds() {
        return view.items();
    }

    /** 不可变视图，零复制。 */
    public static Set<String> blockIds() {
        return view.blocks();
    }

    public static List<RecipeEntry> recipes() {
        return data.recipes();
    }

    public static RecipeSource source() {
        return data.source();
    }

    public static boolean hasTrustedRecipeIds() {
        return data.source() == RecipeSource.FABRIC_SYNC || data.source() == RecipeSource.LOCAL_INDEX;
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
        view = CatalogueView.EMPTY;
        lastGeneration = -1L;
    }
}
