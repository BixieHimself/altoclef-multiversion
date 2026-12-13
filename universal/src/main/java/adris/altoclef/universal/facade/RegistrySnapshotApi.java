package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.ItemInfo;
import adris.altoclef.universal.facade.FacadeTypes.BlockInfo;

import java.util.List;
import java.util.Set;

/**
 * 客户端注册表快照门面：运行时枚举物品/方块/方块状态/组件类型/标签，ID 一律字符串。
 *
 * 数据来源约定（分片实现必须遵守）：
 *  - 原版条目在启动时遍历 Registries.ITEM / Registries.BLOCK / Registries.BLOCK_STATE_PROVIDER
 *    / Registries.DATA_COMPONENT_TYPE 得到，零硬编码、零静态字段清单；分片不得手写 ID 表。
 *  - 标签来自客户端标签快照（ClientboundUpdateTagsPacket 应用后），带 "#" 前缀的 ID 表示标签，
 *    例如 "#minecraft:logs"；不带前缀的表示注册表条目的命名空间 ID。
 *  - ClientboundRegistryDataPacket 不含 block/item，服务器自定义方块/物品在客户端未装对应 mod
 *    时无法被恢复：has("item", "some_mod:custom") 只能反映客户端注册表，不代表服务器认可。
 *    判定"服务器内可用"需再与 RecipeSnapshotApi 的 serverItemIds 与标签快照取交集（待 Runner 实测）。
 *  - 单机/局域网集成服务器共享注册表对象，play 阶段 update_tags 的 apply 被跳过，此时应直接读
 *    本地注册表而不是等包（待 Runner 实测）。
 *
 * 线程：snapshot()/allIds() 可在任意线程调用，分片必须用不可变副本发布；resolve* 只在客户端 tick
 * 线程调用，跨线程调用由分片抛 IllegalStateException。本门面不抛"数据未就绪"异常，未就绪时
 * snapshot() 返回 generation=0 的空快照，has()/resolve* 返回 false/null。
 *
 * kind 取值（大小写不敏感，分片必须识别，未知 kind 抛 IllegalArgumentException）：
 *   item / block / block_state / component / fluid / entity_type / block_tag / item_tag
 */
public interface RegistrySnapshotApi {

    /** 当前不可变快照；未初始化时返回 generation=0 的空快照，绝不返回 null。 */
    RegistrySnapshot snapshot();

    /** 按字符串 ID 解析物品，未知 ID 返回 null；ID 可带 "minecraft:" 前缀，省略时按 minecraft 补全。 */
    ItemInfo resolveItem(String id);

    /** 按字符串 ID 解析方块，未知 ID 返回 null。 */
    BlockInfo resolveBlock(String id);

    /** 注册表是否含该条目/标签。带 "#" 的 id 走标签判断。 */
    boolean has(String kind, String id);

    /** 列出某 kind 的全部 ID（已排序且不可变）；标签 kind 返回带 "#" 前缀的 ID。 */
    List<String> allIds(String kind);

    /** 某方块 ID 拥有的全部状态属性串（如 "facing=north,waterlogged=false"），未知返回空列表。 */
    List<String> blockStates(String blockId);

    /** 某标签下的成员 ID（成员不带 "#"）；标签不存在返回空集合。 */
    Set<String> tagMembers(String tagId);

    /** 强制从当前客户端注册表重采一次，返回新 generation；用于 /reload 与断线重连后。 */
    long refresh();

    /** 注册表快照 DTO：idsByKind 的 key 即 kind，value 为已排序不可变 ID 列表。 */
    record RegistrySnapshot(long generation, long capturedTick,
                            java.util.Map<String, List<String>> idsByKind,
                            java.util.Map<String, Set<String>> tags,
                            Set<String> componentTypeIds) {
        public RegistrySnapshot {
            idsByKind = idsByKind == null ? java.util.Map.of()
                    : java.util.Map.copyOf(idsByKind);
            tags = tags == null ? java.util.Map.of() : java.util.Map.copyOf(tags);
            componentTypeIds = componentTypeIds == null ? java.util.Set.of()
                    : java.util.Set.copyOf(componentTypeIds);
        }

        public static RegistrySnapshot empty() {
            return new RegistrySnapshot(0L, -1L, java.util.Map.of(), java.util.Map.of(), java.util.Set.of());
        }

        public List<String> ids(String kind) {
            return idsByKind.getOrDefault(kind.toLowerCase(java.util.Locale.ROOT), List.of());
        }
    }
}
