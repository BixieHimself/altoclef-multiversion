package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.Pos;
import adris.altoclef.universal.facade.FacadeTypes.TextLine;

/**
 * 事件门面：把 29 个 mixin 的注入点收敛成核心订阅的少数事件。
 *
 * 核心要什么：EventBus.subscribe/publish/unsubscribe 目前被 ChunkSearchTask（ChunkLoadEvent）、
 * 聊天相关任务（ChatMessageEvent）、EntryMixin（TitleScreenEntryEvent）、
 * PlayerExtraController（BlockBreakingEvent / BlockPlaceEvent）使用；产出这些事件的正是
 * ClientTickMixin、LoadChunkMixin、ChatReadMixin、ClientOpenScreenMixin、ClientBlockBreakMixin、
 * ClientInteractWithBlockMixin、WorldBlockModifiedMixin、BlockModifiedByPlayerMixin、SlotClickMixin。
 * 分片内的 mixin 只负责「把版本差异的回调翻译成 emit(...)」，核心只认本接口。
 *
 * 订阅语义：同一 eventType 可多订阅者，回调在客户端 tick 线程同步派发；回调抛异常由分片
 * 捕获并记日志，不得中断 mixin 注入点（否则会把 MC 主循环打断）。subscribe 返回句柄，
 * 必须配对 unsubscribe（核心已有 EventBus.unsubscribe 的用法）。
 */
public interface EventApi {

    /** 注册回调，返回可传给 unsubscribe 的句柄（非 null）。 */
    <E> EventHandle subscribe(String eventType, java.util.function.Consumer<E> handler);

    void unsubscribe(EventHandle handle);

    /** 核心主动发事件（EventBus.publish 的等价物），用于核心内部状态广播。 */
    void publish(String eventType, Object payload);

    /** 事件类型常量：与分片 mixin 的 emit 字符串严格一致，改这里必须同步改分片。 */
    interface Events {
        String CLIENT_TICK = "client_tick";
        String CHUNK_LOAD = "chunk_load";
        String CHAT_MESSAGE = "chat_message";
        String TITLE_SCREEN_ENTRY = "title_screen_entry";
        String BLOCK_BREAKING = "block_breaking";
        String BLOCK_PLACE = "block_place";
        String BLOCK_MODIFIED = "block_modified";
        String SCREEN_OPENED = "screen_opened";
        String SCREEN_CLOSED = "screen_closed";
        String SLOT_CLICKED = "slot_clicked";
        String PLAYER_JOIN = "player_join";
        String GAME_DISCONNECT = "game_disconnect";

        /*
         * 服务器下发数据四类事件（分片 mixin emit 的字符串必须逐字一致）：
         *  RECIPES_UPDATED        ClientPacketListener.handleUpdateRecipes RETURN（十节点同名，method_11106）；
         *                         1.21.10+ 收到 fabric:recipe_sync 完整表时以更高 source 再发一次
         *  TAGS_UPDATED           ClientPacketListener.handleUpdateTags RETURN（configuration 阶段另有一次）
         *  REGISTRY_SNAPSHOT_READY 客户端 Registries.* 枚举完成（configuration 阶段，早于 play join）
         *  SERVER_MOD_DETECTED    minecraft:register channel 广播解析完 / JEI 探测收敛
         * 载荷类型分别为 FacadeTypes.ServerDataSnapshot、ServerDataSnapshot、
         * RegistrySnapshotApi.RegistrySnapshot、ServerModProbeApi.ProbeResult。
         */
        String RECIPES_UPDATED = "recipes_updated";
        String TAGS_UPDATED = "tags_updated";
        String REGISTRY_SNAPSHOT_READY = "registry_snapshot_ready";
        String SERVER_MOD_DETECTED = "server_mod_detected";
        /**
         * 第五类：服务端专有物品与本地替代物到达（自定义 payload 或运行期差集推断）。
         * 载荷为 FacadeTypes.ServerDataSnapshot；与标签包一致按整表替换推进 generation +1，
         * 但 recipes / tags / source 全部沿用上一代，只有 serverItemIds / itemFallback 变化。
         * 早期版本只更新 Store 不派发，导致核心索引永远看不到这批数据，故补上独立通道。
         */
        String SERVER_ITEMS_UPDATED = "server_items_updated";
    }

    /** 订阅句柄，只含 ID 与事件名，便于诊断「谁没退订」。 */
    record EventHandle(long id, String eventType) {
    }

    /** 常用载荷 DTO，替代核心里的 Event 子类对 MC 类型的持有。 */
    record ChunkLoadPayload(int chunkX, int chunkZ, String dimensionId) {
    }

    record ChatPayload(TextLine text, boolean isJson, String sender) {
    }

    record BlockBreakingPayload(Pos blockPos, double progress) {
    }

    record BlockPlacePayload(Pos blockPos, String blockId, boolean cancelled) {
    }

    record SlotClickPayload(int slotId, int button, String mode) {
    }

    /*
     * 以下四个类型化订阅只是 subscribe(Events.X, handler) 的糖，不改既有 subscribe/unsubscribe 签名，
     * 旧分片实现无需改动即可编译。返回的句柄与 subscribe 同源，可交给 unsubscribe 或
     * ServerDataListenerApi.unsubscribe。回调异常仍由分片在派发处捕获，绝不冒泡进 mixin 注入点。
     */
    default EventHandle onRecipesUpdated(java.util.function.Consumer<FacadeTypes.ServerDataSnapshot> handler) {
        return subscribe(Events.RECIPES_UPDATED, handler);
    }

    default EventHandle onTagsUpdated(java.util.function.Consumer<FacadeTypes.ServerDataSnapshot> handler) {
        return subscribe(Events.TAGS_UPDATED, handler);
    }

    default EventHandle onRegistrySnapshotReady(
            java.util.function.Consumer<RegistrySnapshotApi.RegistrySnapshot> handler) {
        return subscribe(Events.REGISTRY_SNAPSHOT_READY, handler);
    }

    default EventHandle onServerModDetected(
            java.util.function.Consumer<ServerModProbeApi.ProbeResult> handler) {
        return subscribe(Events.SERVER_MOD_DETECTED, handler);
    }
}
