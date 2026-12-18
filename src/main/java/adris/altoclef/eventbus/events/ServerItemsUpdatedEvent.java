package adris.altoclef.eventbus.events;

import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 服务端专有物品与本地替代物到达。
 *
 * 由 ServerDataSnapshotStore.publishServerItems 派发 SERVER_ITEMS_UPDATED 后，经
 * ServerDataCoreBridge 转成核心事件；载荷与 TagsUpdatedEvent 同为 ServerDataSnapshot，
 * generation 按整表替换语义 +1（与 TagsUpdatedEvent 一致），但 recipes / tags / source 沿用上一代，
 * 只有 serverItemIds / itemFallback 两个字段变化，因此订阅者不应把它当作新配方表。
 *
 * 只持有门面 DTO，不含任何 net.minecraft / baritone 类型；核心侧据此更新
 * DynamicCraftHints 的替代物索引，不需要认识网络线程或分片 ClassLoader。
 */
public final class ServerItemsUpdatedEvent {

    /** 最新快照（不可变），永不为 null。 */
    public final ServerDataSnapshot snapshot;

    /** 服务端专有物品 ID（已规范化），不可变。 */
    public final Set<String> serverItemIds;

    /** 本地替代物映射，不可变。 */
    public final Map<String, String> itemFallback;

    public ServerItemsUpdatedEvent(ServerDataSnapshot snapshot) {
        this.snapshot = snapshot == null ? ServerDataSnapshot.empty() : snapshot;
        this.serverItemIds = Collections.unmodifiableSet(
                new LinkedHashSet<>(this.snapshot.serverItemIds()));
        this.itemFallback = Map.copyOf(this.snapshot.itemFallback());
    }

    public boolean hasFallback(String id) {
        return id != null && itemFallback.containsKey(id);
    }

    @Override
    public String toString() {
        return "ServerItemsUpdatedEvent{ids=" + serverItemIds.size()
                + ", fallbacks=" + itemFallback.size() + '}';
    }
}
