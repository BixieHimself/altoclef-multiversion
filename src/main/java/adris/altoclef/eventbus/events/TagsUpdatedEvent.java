package adris.altoclef.eventbus.events;

import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;

import java.util.List;
import java.util.Map;

/**
 * 服务器标签包同步完成。由 ClientPacketListener.handleUpdateTags 的 RETURN 注入点
 * （configuration 阶段与 play 阶段各一次）经 ServerDataEvents.tagsArrived 发布，
 * 事件名对应 EventApi.Events.TAGS_UPDATED；JOIN 之前到达的包由 ServerDataEvents 缓存，
 * JOIN 时重放后才真正发本事件。
 *
 * tags 的 key 为 registry 种类（"block"/"item"/"fluid"/"entity_type"），
 * 内层 key 带 "#" 前缀、value 为成员 ID（不带 "#"），与 ServerDataSnapshot.tags() 同形。
 */
public final class TagsUpdatedEvent {

    public final ServerDataSnapshot snapshot;
    public final long generation;

    /** 标签变更不改配方来源，保留当前 recipe source，便于订阅者判断整体数据可信度。 */
    public final RecipeSource source;

    /** 不可变的 block/item/fluid/entity_type -> tag -> members 映射。 */
    public final Map<String, Map<String, List<String>>> tags;

    /** 到达阶段："configuration" 或 "play"。 */
    public final String phase;

    public TagsUpdatedEvent(ServerDataSnapshot snapshot, String phase) {
        this.snapshot = snapshot == null ? ServerDataSnapshot.empty() : snapshot;
        this.generation = this.snapshot.generation();
        this.source = this.snapshot.source();
        this.tags = this.snapshot.tags();
        this.phase = phase == null ? "play" : phase;
    }

    public TagsUpdatedEvent(ServerDataSnapshot snapshot) {
        this(snapshot, "play");
    }

    public List<String> members(String kind, String tagId) {
        Map<String, List<String>> byTag = tags.get(kind);
        if (byTag == null) {
            return List.of();
        }
        return byTag.getOrDefault(tagId.startsWith("#") ? tagId : "#" + tagId, List.of());
    }
}
