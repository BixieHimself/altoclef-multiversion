package adris.altoclef.eventbus.events;

import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;

/**
 * 服务器配方表整表替换完成。由 ClientPacketListener.handleUpdateRecipes 的 RETURN 注入点
 * （去 ServerDataEvents.recipesArrived）与 1.21.10+ 的 fabric:recipe_sync 接收器
 * （去 ServerDataEvents.fabricRecipesArrived）触发，事件名对应 EventApi.Events.RECIPES_UPDATED。
 *
 * 只持有门面 DTO，不含任何 net.minecraft / baritone 类型，核心侧可直接订阅并重建
 * CraftingRecipeTracker / JankCraftingRecipeMapping，无需触碰网络线程对象。
 * generation 即 ServerDataSnapshot.generation()，每次成功提交单调 +1；解码失败时
 * ServerDataEvents 不发本事件，generation 保持不变。
 */
public final class RecipesUpdatedEvent {

    /** 完整快照（不可变），永不为 null。 */
    public final ServerDataSnapshot snapshot;

    /** 与 snapshot.generation() 同值，便于订阅者快速判重。 */
    public final long generation;

    /** VANILLA_BOOK / FABRIC_SYNC / FALLBACK_JSON / RUNTIME_PROBE / NONE。 */
    public final RecipeSource source;

    /** 触发来源："vanilla" / "fabric:recipe_sync" / "fallback_json" / "runtime_probe" / "none"。 */
    public final String trigger;

    public RecipesUpdatedEvent(ServerDataSnapshot snapshot, String trigger) {
        this.snapshot = snapshot == null ? ServerDataSnapshot.empty() : snapshot;
        this.generation = this.snapshot.generation();
        this.source = this.snapshot.source();
        this.trigger = trigger == null ? "vanilla" : trigger;
    }

    public RecipesUpdatedEvent(ServerDataSnapshot snapshot) {
        this(snapshot, "vanilla");
    }

    /** 仅 FABRIC_SYNC 下配方 ID 可信（1.21.2+ vanilla 包不携带配方 ID）。 */
    public boolean hasTrustedIds() {
        return source == RecipeSource.FABRIC_SYNC;
    }
}
