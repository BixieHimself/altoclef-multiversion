package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.EventApi.EventHandle;

/**
 * 服务器下发数据监听门面：订阅 recipe/tag/注册表/模组探测事件，取最新快照，失败按降级链走。
 *
 * 监听落点（分片 mixin 负责把 MC 回调翻译成 EventApi 事件，壳只认字符串事件名）：
 *  - ClientPacketListener.handleUpdateRecipes  RETURN  -> EventApi.Events.RECIPES_UPDATED
 *  - ClientPacketListener.handleUpdateTags      RETURN  -> EventApi.Events.TAGS_UPDATED
 *  - 客户端注册表在 configuration 阶段就绪后          -> EventApi.Events.REGISTRY_SNAPSHOT_READY
 *  - 服务端 channel 广播 / JEI 探测完成               -> EventApi.Events.SERVER_MOD_DETECTED
 *  - 断开连接                                        -> EventApi.Events.GAME_DISCONNECT（既有）
 * 十个节点 hook 名在 Mojmap 下完全一致（method_11106），需要分支的是包内容而不是 hook 名；
 * 26.x 用 official 名且 @Mixin(remap = false)（待 Runner 实测 1.21.5/.8/.10/.11 的 Intermediary 号）。
 *
 * 时序约束：包可能在世界可用之前到达，回调里只允许存 DTO，禁止触碰 MinecraftClient.world；
 * 核心在 AltoClef.inGame() 为真时才重建配方表。回调在客户端 tick 线程同步派发，异常由分片吞掉
 * 并记日志，绝不允许打断 mixin 注入点。
 *
 * 失败降级链（实现必须按序，不得抛错给调用方）：
 *  1) fabric:recipe_sync 解码成功        -> FABRIC_SYNC
 *  2) 否则 vanilla RETURN 触发           -> VANILLA_BOOK（1.21.2+ 仅展示数据、id 为 null）
 *  3) 都没有                            -> NONE（离线可再退 FALLBACK_JSON）
 *  4) 解码异常/超 1 MiB                 -> 保留上一版，generation 不变，限流日志
 *  5) 断线                              -> clear()，cheatGranted=false
 */
public interface ServerDataListenerApi {

    /** 最新已提交快照，未就绪返回 generation=0 的空快照，绝不返回 null、不阻塞等待网络。 */
    ServerDataSnapshot latest();

    /** 订阅配方更新，载荷为 ServerDataSnapshot（或 RecipeSnapshotApi 的快照视图）；返回可退订句柄。 */
    EventHandle onRecipesUpdated(java.util.function.Consumer<ServerDataSnapshot> handler);

    /** 订阅标签更新，载荷为 tags 映射（key=registry 种类，value=带 "#" 的标签到成员 ID 集合）。 */
    EventHandle onTagsUpdated(java.util.function.Consumer<ServerDataSnapshot> handler);

    /** 订阅客户端注册表快照就绪，载荷为 RegistrySnapshotApi.RegistrySnapshot。 */
    EventHandle onRegistryReady(java.util.function.Consumer<RegistrySnapshotApi.RegistrySnapshot> handler);

    /** 订阅服务器模组探测结果，载荷为 ServerModProbeApi.ProbeResult。 */
    EventHandle onServerModDetected(java.util.function.Consumer<ServerModProbeApi.ProbeResult> handler);

    /** 订阅就绪（首次快照齐备），等价于 onReady；用于核心延迟重建配方表。 */
    EventHandle onReady(Runnable handler);

    /** 订阅断线，断线时快照已先被清空再派发，避免回调读到跨服残留。 */
    EventHandle onDisconnect(Runnable handler);

    /** 退订句柄，等价于 EventApi.unsubscribe，便于核心只持有本门面。 */
    void unsubscribe(EventHandle handle);

    /** 请求重同步：优先 fabric:recipe_sync 重发，否则只能由服务端 /reload 触发（待 Runner 实测）。 */
    void forceResync();

    /** 当前连接的数据健康度，供 /altoclef diag recipes 输出，不抛异常。 */
    DataHealth health();

    /** 数据健康度：STALE 表示已断线或快照失效，核心应暂停依赖服务器数据的任务。 */
    enum DataHealth {
        NOT_CONNECTED,
        PENDING,
        FRESH,
        STALE,
        DEGRADED
    }
}
