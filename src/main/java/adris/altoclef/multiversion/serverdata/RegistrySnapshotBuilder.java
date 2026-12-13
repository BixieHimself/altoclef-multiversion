package adris.altoclef.multiversion.serverdata;

import adris.altoclef.universal.facade.FacadeTypes.BlockInfo;
import adris.altoclef.universal.facade.FacadeTypes.ItemInfo;
import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;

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
 * 映射域隔离（硬约束）：Yarn/Intermediary 分支（MC < 26010，含 1.21.11 的 mojmap 节点，Loom
 * 仍重映射到 Intermediary）与 official 分支（MC >= 26010，26.x 无 Yarn/Intermediary、Java 25）
 * 各自写全限定类名，绝不共用同一套类名字符串、绝不靠字符串拼接拼出类名。
 * 26.x 分支里的类在进入 mixin 时必须以 @Mixin(value = X.class, remap = false) 注入；本文件不含
 * mixin，只在此注明：ServerDataEvents 的 26.x 分支与后续 mixin 层一律 remap = false。
 *
 * 数据边界（已实证）：RegistrySnapshot 只反映「客户端」注册表。ClientboundRegistryDataPacket
 * 不同步 minecraft:item / minecraft:block，服务器装了而客户端没装的方块/物品拿不到；判定
 * 「服务器认可」需再与 ServerDataSnapshot.serverItemIds / tags 取交集。标签只在
 * ClientPlayConnectionEvents.JOIN（及其后的 /reload 重发）之后重建，之前 tagMembers 返回空。
 *
 * 不缓存任何数字 ID：raw id 在协议里按连接分配，缓存即错；全部以 String "namespace:path" 为准。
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
     * 全量重采：遍历 Registries.*（Yarn）/ BuiltInRegistries.*（official），含其他模组注册条目。
     * 返回 generation（+1）；任何单点失败由调用方吞掉并保留上一版 published（见 rebuildSafely）。
     */
    public RegistrySnapshot rebuild(long capturedTick) {
        Map<String, List<String>> idsByKind = new HashMap<>();
        Set<String> componentIds = new LinkedHashSet<>();

        // ------------------------------------------------------------------
        // Yarn / Intermediary 分支：MC <= 12111（1.21.1 ~ 1.21.11，1.21.11 为 officialMojangMappings
        // 经 Loom 重映射到 Intermediary，源码仍写 Yarn 名）。
        // ------------------------------------------------------------------
        // ------------------------------------------------------------------
        // Yarn / Intermediary 分支（MC < 26010）：Registries.ITEM/BLOCK/FLUID/ENTITY_TYPE。
        // ------------------------------------------------------------------
        //#if MC < 26010
        idsByKind.put(KIND_ITEM, sortedIds(net.minecraft.registry.Registries.ITEM.getIds()));
        idsByKind.put(KIND_BLOCK, sortedIds(net.minecraft.registry.Registries.BLOCK.getIds()));
        idsByKind.put(KIND_BLOCK_STATE, blockStateIdsYarn());
        idsByKind.put(KIND_FLUID, sortedIds(net.minecraft.registry.Registries.FLUID.getIds()));
        idsByKind.put(KIND_ENTITY_TYPE, sortedIds(net.minecraft.registry.Registries.ENTITY_TYPE.getIds()));
        //#if MC >= 12102
        // 1.21.2+：数据组件为独立注册表 DATA_COMPONENT_TYPE。
        for (net.minecraft.component.DataComponentType<?> type
                : net.minecraft.registry.Registries.DATA_COMPONENT_TYPE) {
            componentIds.add(idOf(net.minecraft.registry.Registries.DATA_COMPONENT_TYPE.getId(type)));
        }
        //#else
        //$$ // 1.21.1：DATA_COMPONENT_TYPE 尚未独立暴露，组件 ID 走反射枚举 DataComponentTypes 静态字段。
        //$$ componentIds.addAll(reflectComponentIds("net.minecraft.component.DataComponentTypes"));
        //#endif
        idsByKind.put(KIND_COMPONENT, List.copyOf(componentIds));
        //#else
        //$$ // ------------------------------------------------------------------
        //$$ // official 分支：26.1 / 26.2 / 26.3。无 Yarn、无 Intermediary、remap = false、Java 25。
        //$$ // 方块状态无独立注册表字段，由 BLOCK 的 StateManager 展开；DATA_COMPONENT_TYPE / FLUID /
        //$$ // ENTITY_TYPE 均为 BuiltInRegistries 静态字段（26.2/26.3 是否改名待 javap/Runner 实证）。
        //$$ // ------------------------------------------------------------------
        //$$ idsByKind.put(KIND_ITEM, sortedIds(net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()));
        //$$ idsByKind.put(KIND_BLOCK, sortedIds(net.minecraft.core.registries.BuiltInRegistries.BLOCK.keySet()));
        //$$ idsByKind.put(KIND_BLOCK_STATE, blockStateIdsOfficial());
        //$$ idsByKind.put(KIND_FLUID, sortedIds(net.minecraft.core.registries.BuiltInRegistries.FLUID.keySet()));
        //$$ idsByKind.put(KIND_ENTITY_TYPE,
        //$$         sortedIds(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.keySet()));
        //$$ for (net.minecraft.core.component.DataComponentType<?> type
        //$$         : net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE) {
        //$$     componentIds.add(idOf(net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type)));
        //$$ }
        //$$ idsByKind.put(KIND_COMPONENT, List.copyOf(componentIds));
        //#endif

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
            return published;
        }
    }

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
    // ------------------------------------------------------------------

    public ItemInfo resolveItem(String id) {
        String normalized = normalizeId(id);
        if (normalized == null || isTagId(normalized)) {
            return null;
        }
        //#if MC < 26010
        net.minecraft.item.Item item = net.minecraft.registry.Registries.ITEM.get(
                net.minecraft.util.Identifier.of(normalized));
        if (item == null || item == net.minecraft.item.Items.AIR) {
            return null;
        }
        return new ItemInfo(normalized, item.getTranslationKey(), item.getMaxCount(), componentIdsOfItemYarn(item));
        //#else
//$$         net.minecraft.world.item.Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
//$$                 net.minecraft.resources.ResourceLocation.parse(normalized));
//$$         if (item == null || item == net.minecraft.world.item.Items.AIR) {
//$$             return null;
//$$         }
//$$         return new ItemInfo(normalized, item.getDescriptionId(), item.getDefaultMaxStackSize(),
//$$                 componentIdsOfItemOfficial(item));
        //#endif
    }

    public BlockInfo resolveBlock(String id) {
        String normalized = normalizeId(id);
        if (normalized == null || isTagId(normalized)) {
            return null;
        }
        //#if MC < 26010
        net.minecraft.block.Block block = net.minecraft.registry.Registries.BLOCK.get(
                net.minecraft.util.Identifier.of(normalized));
        if (block == null) {
            return null;
        }
        List<String> props = new ArrayList<>();
        for (net.minecraft.state.property.Property<?> p : block.getDefaultState().getProperties()) {
            props.add(p.getName());
        }
        return new BlockInfo(normalized, block.getTranslationKey(), List.copyOf(props),
                block.getDefaultState().hasBlockEntity());
        //#else
//$$         net.minecraft.world.level.block.Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
//$$                 net.minecraft.resources.ResourceLocation.parse(normalized));
//$$         if (block == null) {
//$$             return null;
//$$         }
//$$         List<String> props = new ArrayList<>();
//$$         for (net.minecraft.world.level.block.state.properties.Property<?> p
//$$                 : block.defaultBlockState().getProperties()) {
//$$             props.add(p.getName());
//$$         }
//$$         return new BlockInfo(normalized, block.getDescriptionId(), List.copyOf(props),
//$$                 block.defaultBlockState().hasBlockEntity());
        //#endif
    }

    /** 某方块 ID 的全部状态属性串（如 "facing=north,waterlogged=false"），未知返回空列表。 */
    public List<String> blockStates(String blockId) {
        String normalized = normalizeId(blockId);
        if (normalized == null || isTagId(normalized)) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        //#if MC < 26010
        net.minecraft.block.Block block = net.minecraft.registry.Registries.BLOCK.get(
                net.minecraft.util.Identifier.of(normalized));
        if (block == null) {
            return List.of();
        }
        for (net.minecraft.block.BlockState state : block.getStateManager().getStates()) {
            out.add(formatStateYarn(state));
        }
        //#else
//$$         net.minecraft.world.level.block.Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
//$$                 net.minecraft.resources.ResourceLocation.parse(normalized));
//$$         if (block == null) {
//$$             return List.of();
//$$         }
//$$         for (net.minecraft.world.level.block.state.BlockState state : block.getStateDefinition().getPossibleStates()) {
//$$             out.add(formatStateOfficial(state));
//$$         }
        //#endif
        return List.copyOf(out);
    }

    // ------------------------------------------------------------------
    // 内部工具
    // ------------------------------------------------------------------

    private static List<String> sortedIds(Iterable<?> ids) {
        TreeSet<String> out = new TreeSet<>();
        for (Object id : ids) {
            out.add(idOf(id));
        }
        return List.copyOf(out);
    }

    private static String idOf(Object identifier) {
        return identifier == null ? "" : identifier.toString();
    }

    //#if MC < 26010
    private static List<String> blockStateIdsYarn() {
        TreeSet<String> out = new TreeSet<>();
        for (net.minecraft.block.Block block : net.minecraft.registry.Registries.BLOCK) {
            String blockId = idOf(net.minecraft.registry.Registries.BLOCK.getId(block));
            for (net.minecraft.block.BlockState state : block.getStateManager().getStates()) {
                String suffix = formatStateYarn(state);
                out.add(suffix.isEmpty() ? blockId : blockId + "[" + suffix + "]");
            }
        }
        return List.copyOf(out);
    }

    private static String formatStateYarn(net.minecraft.block.BlockState state) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<net.minecraft.state.property.Property<?>, Comparable<?>> e
                : state.getEntries().entrySet()) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(e.getKey().getName()).append('=').append(e.getValue());
        }
        return sb.toString();
    }

    private static List<String> componentIdsOfItemYarn(net.minecraft.item.Item item) {
        List<String> out = new ArrayList<>();
        //#if MC >= 12102
        for (net.minecraft.component.DataComponentType<?> type : item.getComponents().getTypes()) {
            String id = idOf(net.minecraft.registry.Registries.DATA_COMPONENT_TYPE.getId(type));
            if (!id.isEmpty()) {
                out.add(id);
            }
        }
        //#else
        //$$ // 1.21.1：组件未独立成注册表，返回空列表，由上层 reflectComponentIds 兜底。
        //#endif
        Collections.sort(out);
        return List.copyOf(out);
    }

    //#if MC < 12102
//$$     private static List<String> reflectComponentIds(String className) {
//$$         List<String> out = new ArrayList<>();
//$$         try {
//$$             Class<?> cls = Class.forName(className);
//$$             for (java.lang.reflect.Field f : cls.getDeclaredFields()) {
//$$                 if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
//$$                         && net.minecraft.component.DataComponentType.class.isAssignableFrom(f.getType())) {
//$$                     out.add(f.getName().toLowerCase(Locale.ROOT));
//$$                 }
//$$             }
//$$         } catch (Throwable ignored) {
            // 反射失败不是致命错误：组件 ID 只作诊断信息，不影响 item/block 解析。
//$$         }
//$$         Collections.sort(out);
//$$         return List.copyOf(out);
//$$     }
    //#endif
    //#else
//$$     private static List<String> blockStateIdsOfficial() {
//$$         TreeSet<String> out = new TreeSet<>();
//$$         for (net.minecraft.world.level.block.Block block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
//$$             String blockId = idOf(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block));
//$$             for (net.minecraft.world.level.block.state.BlockState state
//$$                     : block.getStateDefinition().getPossibleStates()) {
//$$                 String suffix = formatStateOfficial(state);
//$$                 out.add(suffix.isEmpty() ? blockId : blockId + "[" + suffix + "]");
//$$             }
//$$         }
//$$         return List.copyOf(out);
//$$     }
//$$
//$$     private static String formatStateOfficial(net.minecraft.world.level.block.state.BlockState state) {
//$$         StringBuilder sb = new StringBuilder();
//$$         for (Map.Entry<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> e
//$$                 : state.getValues().entrySet()) {
//$$             if (sb.length() > 0) {
//$$                 sb.append(',');
//$$             }
//$$             sb.append(e.getKey().getName()).append('=').append(e.getValue());
//$$         }
//$$         return sb.toString();
//$$     }
//$$
//$$     private static List<String> componentIdsOfItemOfficial(net.minecraft.world.item.Item item) {
//$$         List<String> out = new ArrayList<>();
//$$         for (net.minecraft.core.component.DataComponentType<?> type : item.components().getTypes()) {
//$$             String id = idOf(net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type));
//$$             if (!id.isEmpty()) {
//$$                 out.add(id);
//$$             }
//$$         }
//$$         Collections.sort(out);
//$$         return List.copyOf(out);
//$$     }
    //#endif
}
