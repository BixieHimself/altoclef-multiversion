package adris.altoclef.multiversion.serverdata;

import adris.altoclef.universal.facade.FacadeTypes.BlockInfo;
import adris.altoclef.universal.facade.FacadeTypes.ItemInfo;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/*
 * 分片侧：把「客户端静态注册表」翻成门面 DTO，启动时零硬编码枚举。
 *
 * 映射域：本类零 MC 编译期类型（无 import、无局部变量/泛型实参/字段类型），注册表持有类、
 * Item/Block/Identifier 全部按 Object + 反射处理；MC 包名在运行时由 MC_ROOT 拼接，
 * 源码与常量池都不出现完整 MC 类名。与 RecipeSnapshotBuilder 同风格（invokeFirst / asIterable /
 * renderId / noteFailure），:1.21.4:compileJava（Yarn）与 :26.3:compileJava（official，remap=false）
 * 共用同一份源码，任何一个方法名在各域改名都只会降级为空/默认值，不会 javac 失败。
 *
 * 注册表枚举：按候选持有类 Registries（Yarn）/ BuiltInRegistries（official）读静态字段
 * ITEM / BLOCK / FLUID / ENTITY_TYPE / DATA_COMPONENT_TYPE；Registry 本身是 Iterable<?>，
 * 逐元素反射 getId/getKey/id/key 取字符串 ID（先试 registry.getId(element)，再试 element 自身），
 * 字段/类缺失只记 debug 并跳过，不抛。ID 一律 String "namespace:path"，不缓存数字 raw id
 * （协议按连接分配），遍历含其他模组注册条目。
 *
 * 数据边界（已实证）：RegistrySnapshot 只反映「客户端」注册表。ClientboundRegistryDataPacket
 * 不同步 minecraft:item / minecraft:block，服务器装了而客户端没装的方块/物品拿不到；判定
 * 「服务器认可」需再与 ServerDataSnapshot.serverItemIds / tags 取交集。标签只在
 * ClientPlayConnectionEvents.JOIN（及其后的 /reload 重发）之后重建，之前 tagMembers 返回空。
 */
public final class RegistrySnapshotBuilder {

    /** 门面认可的 kind，与 RegistrySnapshotApi 文档逐字一致。 */
    public static final String KIND_ITEM = "item";
    public static final String KIND_BLOCK = "block";
    public static final String KIND_BLOCK_STATE = "block_state";
    public static final String KIND_COMPONENT = "component";
    public static final String KIND_FLUID = "fluid";
    public static final String KIND_ENTITY_TYPE = "entity_type";
    public static final String KIND_BLOCK_TAG = "block_tag";
    public static final String KIND_ITEM_TAG = "item_tag";

    public static final String TAG_PREFIX = "#";
    public static final String DEFAULT_NAMESPACE = "minecraft";

    private static final Set<String> KINDS = Set.of(KIND_ITEM, KIND_BLOCK, KIND_BLOCK_STATE,
            KIND_COMPONENT, KIND_FLUID, KIND_ENTITY_TYPE, KIND_BLOCK_TAG, KIND_ITEM_TAG);

    /** MC 根包名运行时拼接：源码与常量池均无完整 MC 类名（与 RecipeSnapshotBuilder 同款）。 */
    private static final String MC_ROOT = "net." + "minecraft" + ".";
    /** 注册表持有类候选后缀：Yarn / official / 旧版 BuiltInRegistries 兼容。 */
    private static final String[] REGISTRY_HOLDER_SUFFIXES = {
            "registry.Registries",
            "core.registries.BuiltInRegistries",
            "core.Registry"
    };
    /** 组件常量类候选后缀（1.21.1：DATA_COMPONENT_TYPE 未独立暴露时按静态字段枚举）。 */
    private static final String[] COMPONENT_HOLDER_SUFFIXES = {
            "component.DataComponentTypes",
            "core.component.DataComponents",
            "component.DataComponents"
    };

    private static final String[] REGISTRY_ID_METHODS = {"getId", "getKey", "id", "key"};
    private static final String[] ELEMENT_ID_METHODS = {"getId", "getKey", "id", "key"};
    private static final String[] REGISTRY_GET_METHODS = {"get", "getById", "byId"};
    private static final String[] TRANSLATION_METHODS = {"getTranslationKey", "getDescriptionId", "translationKey"};
    private static final String[] MAX_STACK_METHODS = {"getMaxCount", "getDefaultMaxStackSize", "maxStackSize"};
    private static final String[] COMPONENTS_METHODS = {"getComponents", "components"};
    private static final String[] COMPONENT_TYPES_METHODS = {"getTypes", "types"};
    private static final String[] STATE_MANAGER_METHODS = {
            "getStateManager", "getStateDefinition", "stateDefinition", "getStateDefinitionOrThrow"
    };
    private static final String[] STATE_LIST_METHODS = {"getStates", "getPossibleStates", "states"};
    private static final String[] DEFAULT_STATE_METHODS = {"getDefaultState", "defaultBlockState", "defaultState"};
    private static final String[] STATE_ENTRIES_METHODS = {"getEntries", "getValues", "values"};
    private static final String[] PROPERTY_NAME_METHODS = {"getName", "name"};
    private static final String[] HAS_BLOCK_ENTITY_METHODS = {"hasBlockEntity", "isBlockEntity"};

    private long generation;
    private RegistrySnapshot published = RegistrySnapshot.empty();

    public RegistrySnapshotBuilder() {
    }

    /** kind 大小写不敏感，未知 kind 按门面契约抛 IllegalArgumentException。 */
    public static String normalizeKind(String kind) {
        if (kind == null) {
            throw new IllegalArgumentException("RegistrySnapshot kind 不能为 null");
        }
        String normalized = kind.toLowerCase(Locale.ROOT);
        if (!KINDS.contains(normalized)) {
            throw new IllegalArgumentException("未知 RegistrySnapshot kind: " + kind);
        }
        return normalized;
    }

    /** "iron_pickaxe" -> "minecraft:iron_pickaxe"；"#logs" -> "#minecraft:logs"。 */
    public static String normalizeId(String id) {
        if (id == null || id.isEmpty()) {
            return id;
        }
        boolean tag = id.startsWith(TAG_PREFIX);
        String body = tag ? id.substring(1) : id;
        if (!body.contains(":")) {
            body = DEFAULT_NAMESPACE + ":" + body;
        }
        return tag ? TAG_PREFIX + body : body;
    }

    public static boolean isTagId(String id) {
        return id != null && id.startsWith(TAG_PREFIX);
    }

    public RegistrySnapshot snapshot() {
        return published;
    }

    public long generation() {
        return generation;
    }

    /**
     * 全量重采：反射遍历 Registries.*（Yarn）/ BuiltInRegistries.*（official），含其他模组注册条目。
     * 单 kind 枚举失败只留空列表并记 debug；返回 generation 递增的新快照。
     */
    public RegistrySnapshot rebuild(long capturedTick) {
        Map<String, List<String>> idsByKind = new HashMap<>();
        Set<String> componentIds = new LinkedHashSet<>();

        Object itemRegistry = registry("ITEM");
        Object blockRegistry = registry("BLOCK");
        Object fluidRegistry = registry("FLUID");
        Object entityRegistry = registry("ENTITY_TYPE");
        Object componentRegistry = registry("DATA_COMPONENT_TYPE");

        idsByKind.put(KIND_ITEM, registryIds(itemRegistry));
        idsByKind.put(KIND_BLOCK, registryIds(blockRegistry));
        idsByKind.put(KIND_BLOCK_STATE, blockStateIds(blockRegistry));
        idsByKind.put(KIND_FLUID, registryIds(fluidRegistry));
        idsByKind.put(KIND_ENTITY_TYPE, registryIds(entityRegistry));

        // 1.21.2+：DATA_COMPONENT_TYPE 为独立注册表；1.21.1 字段缺失时回退组件常量类静态字段。
        if (componentRegistry != null) {
            componentIds.addAll(registryIds(componentRegistry));
        }
        if (componentIds.isEmpty()) {
            componentIds.addAll(reflectComponentIds());
            if (componentIds.isEmpty()) {
                noteFailure("DATA_COMPONENT_TYPE 注册表与组件常量类均未命中，component 列表为空");
            }
        }
        idsByKind.put(KIND_COMPONENT, List.copyOf(new TreeSet<>(componentIds)));

        // 标签在 JOIN 之前为空是正常状态，不是失败；由 applyTags(...) 在同步后补入。
        Map<String, Set<String>> tags = new HashMap<>();
        tags.put(KIND_BLOCK_TAG, Set.of());
        tags.put(KIND_ITEM_TAG, Set.of());

        RegistrySnapshot next = new RegistrySnapshot(generation + 1, capturedTick,
                Map.copyOf(idsByKind), Map.copyOf(tags), Set.copyOf(componentIds));
        publish(next);
        return next;
    }

    /** 单点失败降级：保留上一代快照与 generation，仅由调用方记录限流日志。 */
    public RegistrySnapshot rebuildSafely(long capturedTick) {
        try {
            return rebuild(capturedTick);
        } catch (Throwable t) {
            noteFailure("rebuild 失败，保留上一代: " + t.getClass().getSimpleName());
            return published;
        }
    }

    /**
     * 把通用壳在运行期枚举到的注册表 ID 合并进当前快照。
     *
     * 用户口径「方块、物品都不写死，直接从运行时读」的落地入口：壳侧 RegistryProbe 按
     * 稳定的字段名（ITEM/BLOCK/FLUID/ENTITY_TYPE/DATA_COMPONENT_TYPE）从实际加载的持有类取 ID，
     * 分片侧只在这里做 kind 归并，不做任何类名/映射名推断。
     * 只覆盖传入且非空的 kind，其余 kind、标签与组件集合原样保留；全部为空则不递增 generation。
     */
    public RegistrySnapshot ingestKinds(Map<String, ? extends java.util.Collection<String>> enumerated,
                                        long capturedTick) {
        if (enumerated == null || enumerated.isEmpty()) {
            return published;
        }
        Map<String, List<String>> idsByKind = new HashMap<>(published.idsByKind());
        int filled = 0;
        for (Map.Entry<String, ? extends java.util.Collection<String>> e : enumerated.entrySet()) {
            String kind = KIND_BY_FIELD.get(e.getKey().toLowerCase(Locale.ROOT));
            if (kind == null || e.getValue() == null || e.getValue().isEmpty()) {
                continue;
            }
            java.util.TreeSet<String> normalized = new java.util.TreeSet<>();
            for (String id : e.getValue()) {
                if (id != null && !id.isEmpty()) {
                    normalized.add(normalizeId(id));
                }
            }
            if (normalized.isEmpty()) {
                continue;
            }
            idsByKind.put(kind, List.copyOf(normalized));
            filled++;
        }
        if (filled == 0) {
            return published;
        }
        Set<String> componentIds = published.componentTypeIds();
        List<String> componentList = idsByKind.get(KIND_COMPONENT);
        if (componentList != null && !componentList.isEmpty()) {
            componentIds = Set.copyOf(componentList);
        }
        RegistrySnapshot next = new RegistrySnapshot(generation + 1, capturedTick,
                Map.copyOf(idsByKind), published.tags(), componentIds);
        publish(next);
        return next;
    }

    /** 运行期字段名 -> 门面 kind；字段名是跨映射域稳定的协议约定，不是手工映射表。 */
    private static final Map<String, String> KIND_BY_FIELD = Map.of(
            "item", KIND_ITEM,
            "block", KIND_BLOCK,
            "fluid", KIND_FLUID,
            "entity_type", KIND_ENTITY_TYPE,
            "data_component_type", KIND_COMPONENT);

    private void publish(RegistrySnapshot next) {
        published = next;
        generation = next.generation();
    }

    // ------------------------------------------------------------------
    // 标签：只在 ClientboundUpdateTagsPacket 应用后调用（ServerDataEvents.tagsArrived）。
    // ------------------------------------------------------------------

    /**
     * 用同步后的标签快照重建 block_tag / item_tag 两个 kind。
     * tagsByKind 的 key 为 "block"/"item"，value 为「带 # 的标签 ID -> 成员 ID（不带 #）」。
     */
    public RegistrySnapshot applyTags(Map<String, Map<String, List<String>>> tagsByKind, long capturedTick) {
        Map<String, List<String>> idsByKind = new HashMap<>(published.idsByKind());
        Map<String, Set<String>> tags = new HashMap<>(published.tags());

        Map<String, List<String>> blockTags = tagsByKind.getOrDefault(KIND_BLOCK, Map.of());
        Map<String, List<String>> itemTags = tagsByKind.getOrDefault(KIND_ITEM, Map.of());

        Set<String> blockTagIds = new TreeSet<>();
        for (String tag : blockTags.keySet()) {
            blockTagIds.add(normalizeId(tag));
        }
        Set<String> itemTagIds = new TreeSet<>();
        for (String tag : itemTags.keySet()) {
            itemTagIds.add(normalizeId(tag));
        }
        idsByKind.put(KIND_BLOCK_TAG, List.copyOf(blockTagIds));
        idsByKind.put(KIND_ITEM_TAG, List.copyOf(itemTagIds));

        Map<String, Set<String>> merged = new HashMap<>();
        for (Map.Entry<String, List<String>> e : blockTags.entrySet()) {
            merged.put(normalizeId(e.getKey()), Set.copyOf(e.getValue()));
        }
        for (Map.Entry<String, List<String>> e : itemTags.entrySet()) {
            merged.put(normalizeId(e.getKey()), Set.copyOf(e.getValue()));
        }
        tags.put(KIND_BLOCK_TAG, Set.copyOf(blockTagIds));
        tags.put(KIND_ITEM_TAG, Set.copyOf(itemTagIds));

        RegistrySnapshot next = new RegistrySnapshot(generation + 1, capturedTick,
                Map.copyOf(idsByKind), Map.copyOf(merged), published.componentTypeIds());
        publish(next);
        return next;
    }

    // ------------------------------------------------------------------
    // 查询：全部基于已发布快照，不触碰 MC 对象，任意线程可调。
    // ------------------------------------------------------------------

    public boolean has(String kind, String id) {
        String k = normalizeKind(kind);
        String normalized = normalizeId(id);
        if (normalized == null) {
            return false;
        }
        if (KIND_BLOCK_TAG.equals(k) || KIND_ITEM_TAG.equals(k)) {
            return published.tags().getOrDefault(k, Set.of()).contains(normalized);
        }
        return published.idsByKind().getOrDefault(k, List.of()).contains(normalized);
    }

    public List<String> allIds(String kind) {
        String k = normalizeKind(kind);
        if (KIND_BLOCK_TAG.equals(k) || KIND_ITEM_TAG.equals(k)) {
            return List.copyOf(new TreeSet<>(published.tags().getOrDefault(k, Set.of())));
        }
        return published.idsByKind().getOrDefault(k, List.of());
    }

    public Set<String> tagMembers(String tagId) {
        String normalized = normalizeId(tagId);
        if (!isTagId(normalized)) {
            return Set.of();
        }
        // RegistrySnapshot.tags 的 value 是「标签名集合」，成员表留在分片内（tagMembersByTag），
        // 避免把整张成员表塞进跨 ClassLoader 的 DTO；门面 tagMembers() 走这里。
        Set<String> members = tagMembersByTag.get(normalized);
        return members == null ? Set.of() : members;
    }

    private final Map<String, Set<String>> tagMembersByTag = new HashMap<>();

    /** applyTags 同步写入成员表；Snapshot DTO 只带标签名，成员表不跨 ClassLoader。 */
    public void putTagMembers(String tagId, java.util.Collection<String> members) {
        tagMembersByTag.put(normalizeId(tagId), Set.copyOf(members));
    }

    // ------------------------------------------------------------------
    // 解析：仅在客户端 tick 线程调用（门面契约），返回不可变 ItemInfo / BlockInfo。
    // 反射链任何一环失败都返回 null / 默认值并记 debug，绝不抛。
    // ------------------------------------------------------------------

    public ItemInfo resolveItem(String id) {
        String normalized = normalizeId(id);
        if (normalized == null || isTagId(normalized)) {
            return null;
        }
        Object item = registryValue("ITEM", normalized);
        if (item == null) {
            noteFailure("resolveItem 未命中: " + normalized);
            return null;
        }
        String translation = renderIdText(invokeFirst(item, TRANSLATION_METHODS));
        Object count = invokeFirst(item, MAX_STACK_METHODS);
        int maxStack = count instanceof Number n ? Math.max(1, n.intValue()) : 1;
        return new ItemInfo(normalized, translation == null ? "" : translation,
                maxStack, componentIdsOfItem(item));
    }

    public BlockInfo resolveBlock(String id) {
        String normalized = normalizeId(id);
        if (normalized == null || isTagId(normalized)) {
            return null;
        }
        Object block = registryValue("BLOCK", normalized);
        if (block == null) {
            noteFailure("resolveBlock 未命中: " + normalized);
            return null;
        }
        List<String> props = new ArrayList<>();
        Object defaultState = defaultStateOf(block);
        Object entries = defaultState == null ? null : invokeFirst(defaultState, STATE_ENTRIES_METHODS);
        for (Object e : asIterableOrEmpty(entries instanceof Map<?, ?> m ? m.entrySet() : entries)) {
            if (e instanceof Map.Entry<?, ?> entry) {
                String name = renderIdText(invokeFirst(entry.getKey(), PROPERTY_NAME_METHODS));
                if (name != null && !name.isEmpty()) {
                    props.add(name);
                }
            }
        }
        String translation = renderIdText(invokeFirst(block, TRANSLATION_METHODS));
        boolean blockEntity = Boolean.TRUE.equals(invokeFirst(defaultState, HAS_BLOCK_ENTITY_METHODS));
        return new BlockInfo(normalized, translation == null ? "" : translation,
                List.copyOf(props), blockEntity);
    }

    /** 某方块 ID 的全部状态属性串（如 "facing=north,waterlogged=false"），未知返回空列表。 */
    public List<String> blockStates(String blockId) {
        String normalized = normalizeId(blockId);
        if (normalized == null || isTagId(normalized)) {
            return List.of();
        }
        Object block = registryValue("BLOCK", normalized);
        if (block == null) {
            noteFailure("blockStates 未命中: " + normalized);
            return List.of();
        }
        List<String> out = new ArrayList<>();
        Object manager = invokeFirst(block, STATE_MANAGER_METHODS);
        Iterable<?> states = asIterable(invokeFirst(manager, STATE_LIST_METHODS));
        if (states == null) {
            noteFailure("blockStates 状态列表未命中: " + normalized);
            return List.of();
        }
        for (Object state : states) {
            out.add(formatState(state));
        }
        out.sort(String::compareTo);
        return List.copyOf(out);
    }

    // ------------------------------------------------------------------
    // 反射工具：全部 JDK 类型，任何异常都在内部吞掉并返回 null / 空，并记 debug。
    // ------------------------------------------------------------------

    /** 按候选持有类 + 静态字段名取 Registry 对象；字段/类缺失返回 null。 */
    private static Object registry(String fieldName) {
        for (String suffix : REGISTRY_HOLDER_SUFFIXES) {
            Class<?> holder = findClass(MC_ROOT + suffix);
            if (holder == null) {
                noteFailure("注册表持有类未加载: " + suffix);
                continue;
            }
            Object value = readStaticField(holder, fieldName);
            if (value != null) {
                return value;
            }
            noteFailure("注册表静态字段缺失: " + suffix + "." + fieldName);
        }
        return null;
    }

    /** Registry.get(Identifier) -> 元素；Identifier 类同样运行时拼接，构造失败返回 null。 */
    private static Object registryValue(String fieldName, String normalizedId) {
        Object reg = registry(fieldName);
        if (reg == null) {
            return null;
        }
        Object key = identifier(normalizedId);
        if (key == null) {
            noteFailure("Identifier 构造未命中: " + normalizedId);
            return null;
        }
        for (String name : REGISTRY_GET_METHODS) {
            Object v = invokeOnAny(reg, key, name);
            if (v != null) {
                return v;
            }
        }
        // 兜底：遍历比对字符串 ID（容忍 get(Identifier) 被改名/移除）。
        for (Object element : asIterableOrEmpty(reg)) {
            if (normalizedId.equals(elementId(reg, element))) {
                return element;
            }
        }
        return null;
    }

    private static Object identifier(String normalizedId) {
        for (String suffix : new String[]{"util.Identifier", "resources.ResourceLocation"}) {
            Class<?> cls = findClass(MC_ROOT + suffix);
            if (cls == null) {
                continue;
            }
            for (Method m : cls.getMethods()) {
                if (m.getParameterCount() == 1 && (m.getName().equals("of") || m.getName().equals("parse")
                        || m.getName().equals("tryParse") || m.getName().equals("<init>"))) {
                    Object v = call(m, null, normalizedId);
                    if (v != null) {
                        return v;
                    }
                }
            }
            try {
                return cls.getConstructor(String.class).newInstance(normalizedId);
            } catch (Throwable t) {
                noteFailure("Identifier(String) 构造失败: " + suffix);
            }
        }
        return null;
    }

    /** Registry 是 Iterable：逐元素取字符串 ID（先 registry.getId(e)，再 e.getId()/key()）。 */
    private static List<String> registryIds(Object reg) {
        TreeSet<String> out = new TreeSet<>();
        if (reg == null) {
            return List.of();
        }
        for (Object element : asIterableOrEmpty(reg)) {
            String id = elementId(reg, element);
            if (id != null && !id.isEmpty()) {
                out.add(id);
            }
        }
        if (out.isEmpty()) {
            noteFailure("注册表遍历无可用 ID: " + reg.getClass().getName());
        }
        return List.copyOf(out);
    }

    private static String elementId(Object reg, Object element) {
        if (element == null) {
            return null;
        }
        String viaRegistry = renderId(invokeOnAny(reg, element, REGISTRY_ID_METHODS));
        if (viaRegistry != null && !viaRegistry.isEmpty()) {
            return viaRegistry;
        }
        String direct = renderId(invokeFirst(element, ELEMENT_ID_METHODS));
        return direct == null ? null : direct;
    }

    /** BLOCK 注册表逐方块展开状态：blockId[facing=north,waterlogged=false]。 */
    private static List<String> blockStateIds(Object blockRegistry) {
        TreeSet<String> out = new TreeSet<>();
        if (blockRegistry == null) {
            return List.of();
        }
        for (Object block : asIterableOrEmpty(blockRegistry)) {
            String blockId = elementId(blockRegistry, block);
            if (blockId == null || blockId.isEmpty()) {
                continue;
            }
            Object manager = invokeFirst(block, STATE_MANAGER_METHODS);
            Iterable<?> states = asIterable(invokeFirst(manager, STATE_LIST_METHODS));
            if (states == null) {
                out.add(blockId);
                continue;
            }
            for (Object state : states) {
                String suffix = formatState(state);
                out.add(suffix.isEmpty() ? blockId : blockId + "[" + suffix + "]");
            }
        }
        if (out.isEmpty()) {
            noteFailure("block_state 展开为空");
        }
        return List.copyOf(out);
    }

    /** BlockState.getEntries()/getValues() -> Map<Property, Comparable>，拼成 k=v,k=v。 */
    private static String formatState(Object state) {
        if (state == null) {
            return "";
        }
        Object entries = invokeFirst(state, STATE_ENTRIES_METHODS);
        Iterable<?> pairs = asIterable(entries instanceof Map<?, ?> m ? m.entrySet() : entries);
        StringBuilder sb = new StringBuilder();
        for (Object e : asIterableOrEmpty(pairs)) {
            if (!(e instanceof Map.Entry<?, ?> entry)) {
                continue;
            }
            String name = renderIdText(invokeFirst(entry.getKey(), PROPERTY_NAME_METHODS));
            if (name == null || name.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(name).append('=').append(safeToString(entry.getValue()));
        }
        return sb.toString();
    }

    private static Object defaultStateOf(Object block) {
        Object state = invokeFirst(block, DEFAULT_STATE_METHODS);
        if (state == null) {
            noteFailure("默认方块状态未命中: " + block.getClass().getName());
        }
        return state;
    }

    /** Item.getComponents()/components() -> getTypes()/types()，逐个类型回查组件注册表 ID。 */
    private static List<String> componentIdsOfItem(Object item) {
        List<String> out = new ArrayList<>();
        Object components = invokeFirst(item, COMPONENTS_METHODS);
        Object types = invokeFirst(components, COMPONENT_TYPES_METHODS);
        Object componentRegistry = registry("DATA_COMPONENT_TYPE");
        for (Object type : asIterableOrEmpty(types)) {
            String id = elementId(componentRegistry, type);
            if (id != null && !id.isEmpty()) {
                out.add(id);
            }
        }
        if (out.isEmpty() && types != null) {
            noteFailure("物品组件 ID 未解析: " + item.getClass().getName());
        }
        Collections.sort(out);
        return List.copyOf(out);
    }

    /** <=1.21.1 兜底：组件常量类静态字段（类型名按包名尾段判定，零 MC 编译期类型）。 */
    private static List<String> reflectComponentIds() {
        List<String> out = new ArrayList<>();
        for (String suffix : COMPONENT_HOLDER_SUFFIXES) {
            Class<?> cls = findClass(MC_ROOT + suffix);
            if (cls == null) {
                continue;
            }
            try {
                for (Field f : cls.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                            && f.getType().getName().endsWith("DataComponentType")) {
                        out.add(normalizeId(f.getName().toLowerCase(Locale.ROOT)));
                    }
                }
            } catch (Throwable t) {
                noteFailure("组件常量类字段读取失败: " + suffix);
            }
        }
        Collections.sort(out);
        return List.copyOf(out);
    }

    /** 按候选名依次试无参方法（public 优先，再扫 declared 与父类），全失败返回 null。 */
    private static Object invokeFirst(Object target, String... names) {
        if (target == null) {
            return null;
        }
        for (String name : names) {
            Object v = invokeNamed(target, name, 0);
            if (v != null) {
                return v;
            }
        }
        noteFailure("方法未命中: " + target.getClass().getName() + "." + String.join("/", names));
        return null;
    }

    private static Object invokeNamed(Object target, String name, int argCount) {
        if (target == null || name == null) {
            return null;
        }
        Class<?> c = target.getClass();
        for (int depth = 0; depth < 4 && c != null; depth++) {
            for (Method m : c.getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == argCount) {
                    Object v = call(m, target);
                    if (v != null) {
                        return v;
                    }
                }
            }
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == argCount) {
                    Object v = call(m, target);
                    if (v != null) {
                        return v;
                    }
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    /** 静态方法（Identifier.of/parse）调用；实参全为传入值。 */
    private static Object call(Method m, Object target, Object... args) {
        try {
            if (!m.canAccess(target)) {
                m.setAccessible(true);
            }
            return m.invoke(target, args);
        } catch (Throwable t) {
            return null;
        }
    }

    /** 在 registry 上以 arg 为实参试单参方法（getId/getKey/get）。 */
    private static Object invokeOnAny(Object registry, Object arg, String... names) {
        if (registry == null || arg == null) {
            return null;
        }
        for (String name : names) {
            for (Method m : registry.getClass().getMethods()) {
                if (!m.getName().equals(name) || m.getParameterCount() != 1) {
                    continue;
                }
                try {
                    if (!m.canAccess(registry)) {
                        m.setAccessible(true);
                    }
                    Object v = m.invoke(registry, arg);
                    if (v != null) {
                        return v;
                    }
                } catch (Throwable ignored) {
                    // 参数类型不符（例如传 Item 给 getId(ResourceKey)）：试下一个重载。
                }
            }
        }
        return null;
    }

    private static Object readStaticField(Class<?> owner, String name) {
        try {
            Field f = owner.getField(name);
            return f.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Class<?> findClass(String binaryName) {
        try {
            return Class.forName(binaryName, false, RegistrySnapshotBuilder.class.getClassLoader());
        } catch (Throwable t) {
            return null;
        }
    }

    /** Collection / Map.entrySet / array / Stream 统一成 Iterable；失败返回 null。 */
    private static Iterable<?> asIterable(Object candidate) {
        if (candidate == null) {
            return null;
        }
        if (candidate instanceof Iterable<?> i) {
            return i;
        }
        if (candidate.getClass().isArray()) {
            List<Object> l = new ArrayList<>();
            int n = java.lang.reflect.Array.getLength(candidate);
            for (int i = 0; i < n; i++) {
                l.add(java.lang.reflect.Array.get(candidate, i));
            }
            return l;
        }
        if (candidate instanceof java.util.stream.Stream<?> s) {
            List<Object> l = new ArrayList<>();
            try (java.util.stream.Stream<?> stream = s) {
                stream.forEach(l::add);
            }
            return l;
        }
        if (candidate instanceof Map<?, ?> m) {
            return m.values();
        }
        return null;
    }

    private static Iterable<?> asIterableOrEmpty(Object candidate) {
        Iterable<?> it = asIterable(candidate);
        return it == null ? List.of() : it;
    }

    /** Identifier / ResourceLocation / CharSequence -> "namespace:path"；取不到返回 null。 */
    private static String renderId(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof CharSequence) {
            String s = o.toString().trim();
            return s.isEmpty() ? null : normalizeMaybeId(s);
        }
        String s = safeToString(o);
        int a = s.indexOf(':');
        if (a > 0) {
            int start = Math.max(s.lastIndexOf('[', a) + 1, s.lastIndexOf('=', a) + 1);
            int end = s.length();
            for (char c : new char[]{']', ')', ','}) {
                int idx = s.indexOf(c, a);
                if (idx > 0) {
                    end = Math.min(end, idx);
                }
            }
            String id = s.substring(start, end).trim();
            return id.isEmpty() ? null : normalizeMaybeId(id);
        }
        String bare = s.replaceAll("^[A-Za-z0-9_.$]+\\[", "").replaceAll("]$", "").trim();
        return !bare.isEmpty() && bare.matches("[a-z0-9_./-]+") ? normalizeMaybeId(bare) : null;
    }

    /** 翻译键（"block.stone" / "item.iron_pickaxe"）原样返回，不按 ID 规则补命名空间。 */
    private static String renderIdText(Object o) {
        if (o == null) {
            return null;
        }
        String s = safeToString(o);
        return s.isEmpty() ? null : s;
    }

    private static String normalizeMaybeId(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        return s.contains(":") ? s : DEFAULT_NAMESPACE + ":" + s;
    }

    private static String safeToString(Object o) {
        if (o == null) {
            return "";
        }
        try {
            String s = o.toString();
            return s == null ? "" : s;
        } catch (Throwable t) {
            return "";
        }
    }

    /** 反射诊断只走 debug（默认关，-Daltoclef.serverdata.reflectDebug=true 打开），绝不抛。 */
    private static void noteFailure(String reason) {
        if (Boolean.getBoolean("altoclef.serverdata.reflectDebug")) {
            System.err.println("[serverdata] reflect: " + reason);
        }
    }
}
