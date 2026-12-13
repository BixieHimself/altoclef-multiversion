package adris.altoclef.eventbus.events;

import adris.altoclef.universal.facade.RegistrySnapshotApi.RegistrySnapshot;

import java.util.List;
import java.util.Set;

/**
 * 客户端注册表快照就绪（configuration 阶段注册表包处理完 / ClientPlayConnectionEvents.JOIN
 * 重采）。由连接生命周期 mixin 调 ServerDataEvents.registryReady() 发布，
 * 事件名对应 EventApi.Events.REGISTRY_SNAPSHOT_READY。
 *
 * 注意语义边界：ClientboundRegistryDataPacket 不含 block/item，本快照的 item/block ID 来自
 * 客户端自身 BuiltInRegistries/Registries，服务器独有的方块物品类型无法由此获得，
 * 只能靠自定义 payload（ServerDataSnapshot.serverItemIds/itemFallback）补充。
 * RegistrySnapshot 有独立于 ServerDataSnapshot 的 generation。
 */
public final class RegistrySnapshotReadyEvent {

    public final RegistrySnapshot snapshot;
    public final long generation;
    public final long capturedTick;

    /** 触发源："configuration"、"join" 或 "refresh"。 */
    public final String source;

    public RegistrySnapshotReadyEvent(RegistrySnapshot snapshot, String source) {
        this.snapshot = snapshot == null ? RegistrySnapshot.empty() : snapshot;
        this.generation = this.snapshot.generation();
        this.capturedTick = this.snapshot.capturedTick();
        this.source = source == null ? "join" : source;
    }

    public RegistrySnapshotReadyEvent(RegistrySnapshot snapshot) {
        this(snapshot, "join");
    }

    public List<String> ids(String kind) {
        return snapshot.ids(kind);
    }

    public Set<String> componentTypeIds() {
        return snapshot.componentTypeIds();
    }
}
