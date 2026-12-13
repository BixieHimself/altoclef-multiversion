package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.BlockRef;
import adris.altoclef.universal.facade.FacadeTypes.BuildSpec;
import adris.altoclef.universal.facade.FacadeTypes.GoalSpec;
import adris.altoclef.universal.facade.FacadeTypes.ItemRef;
import adris.altoclef.universal.facade.FacadeTypes.Pos;

import java.util.List;
import java.util.function.Predicate;

/**
 * 底座侧门面：AltoClef 对 Baritone「内部实现」的全部依赖，一个接口收口。
 *
 * 为什么需要它：核心不是只用 Baritone 的公开 API，而是直接摸内部——
 *   BaritoneAPI.getProvider().getPrimaryBaritone() / getBaritoneForPlayer()（AltoClef#getClientBaritone）、
 *   getCustomGoalProcess().setGoalAndPath(Goal...)（CustomBaritoneGoalTask / DestroyBlockTask /
 *     AbstractDoToEntityTask / InteractWithBlockTask）、
 *   getPathingBehavior() 的 isPathing/isSafeToCancel/requestPause/forceCancel/cancelEverything/
 *     ticksRemainingInSegment/getPath（MobDefenseChain、KillAura、各 *GoalTask）、
 *   getBuilderProcess() 的 isActive/build(name, schematic, target)/clearArea(from,to)/onLostControl
 *     （PlaceBlockTask、ClearRegionTask、DestroyBlockTask）、
 *   getExploreProcess()/getMineProcess().onLostControl()、
 *   AltoClefSettings.getInstance() 的 avoidBlockBreak/avoidBlockPlace/
 *     getForceSaveToolPredicates()/canWalkOnEndPortal/configurePlaceBucketButDontFall
 *     （AltoClef#onInitialize、BotBehaviour.State::applyState）。
 * 这些内部类在 1.21.x 与 26.x 之间字段/方法签名会变（26.3 的上游 Baritone 还自带 AltoClef hooks），
 * 所以壳只认本接口的 JDK 签名，真正的 Baritone 调用与反射兜底全部在分片内实现。
 *
 * 分片实现约定：
 *  - 任何 Baritone 未就绪（尚未 getPrimaryBaritone）时，读方法返回安全默认值，写方法抛
 *    IllegalStateException 并在消息里带节点名，禁止 NPE 冒泡到核心。
 *  - GoalSpec / BuildSpec 由分片翻译成对应节点的 Goal 系列与 BuilderProcess 调用；未知 kind 抛
 *    IllegalArgumentException（不要静默丢目标）。
 *  - 所有方法只在客户端 tick 线程调用。
 */
public interface BaritoneApi {

    // ------------------------------------------------------------------
    // 实例与生命周期
    // ------------------------------------------------------------------

    /** 核心要：等价 getPrimaryBaritone()（取不到再回退 getBaritoneForPlayer(player)），未就绪返回 false。 */
    boolean isReady();

    /** 核心要：切换/确认当前受控的 Baritone 实例（多玩家世界时 getBaritoneForPlayer 的语义）。 */
    void bindToCurrentPlayer();

    // ------------------------------------------------------------------
    // 目标设定：getCustomGoalProcess()
    // ------------------------------------------------------------------

    /** 核心要：setGoalAndPath(goal)，原子地替换目标并重算路径；goal 为 null 等同 clearGoal。 */
    void setGoalAndPath(GoalSpec goal);

    /** 核心要：只设目标不立即寻路（缓存目标，等 isSafeToCancel 再 setGoalAndPath）。 */
    void setGoal(GoalSpec goal);

    /** 核心要：读当前目标（用于「目标没变就不重设」的去重），无目标返回 null。 */
    GoalSpec currentGoal();

    /** 核心要：等价 CustomGoalProcess.onLostControl()，保留目标但释放控制权。 */
    void releaseGoalControl();

    /** 核心要：彻底清目标（任务 stop 时）。 */
    void clearGoal();

    // ------------------------------------------------------------------
    // 寻路行为：getPathingBehavior()
    // ------------------------------------------------------------------

    boolean isPathing();

    /** 核心要：isSafeToCancel()，MobDefense/KillAura 在打断寻路前必问。 */
    boolean isSafeToCancel();

    /** 核心要：requestPause()，临时让路给战斗/交互，之后会自动恢复。 */
    void requestPause();

    /** 核心要：forceCancel()，强行中断当前路径（InteractWithBlock/DestroyBlock 收尾）。 */
    void forceCancel();

    /** 核心要：cancelEverything()，连 calc/revalidate 一起停（PlaceBedAndSetSpawnTask）。 */
    void cancelEverything();

    /** 核心要：ticksRemainingInSegment()，AbstractDoToClosestObjectTask 估算剩余时间；无路径返回 -1。 */
    long ticksRemainingInSegment();

    /** 核心要：当前路径的节点序列（调试与 PreEquipItemChain 预判），无路径返回空表。 */
    List<Pos> currentPath();

    /** 核心要：当前计算/寻路状态串（"idle"/"calculating"/"pathing"/"paused"），仅用于日志与诊断。 */
    String pathingStatus();

    // ------------------------------------------------------------------
    // BuilderProcess 字段栈：getBuilderProcess()
    //
    // 核心并不直接摸 Baritone 的 fieldBuilder/fieldGoal 私有字段，而是需要「保存现场 ->
    // 跑建造/清区 -> 恢复现场」这组语义。分片负责用 BuilderProcess 的公开入口或反射读写
    // 这些私有字段；这里只暴露栈操作，避免壳知道字段名（各节点字段名不一致）。
    // ------------------------------------------------------------------

    /** 核心要：BuilderProcess.isActive()，PlaceBlockTask/ClearRegionTask 避免重复下发建造。 */
    boolean isBuilding();

    /** 核心要：build(name, schematic, target)，schematic 由分片从 BuildSpec.blocks() 构造。 */
    void build(BuildSpec spec);

    /** 核心要：clearArea(from, to)（ClearRegionTask）。 */
    void clearArea(Pos from, Pos to);

    /** 核心要：BuilderProcess.onLostControl()，建造任务让出控制权时调用。 */
    void releaseBuildControl();

    /** 核心要：把当前 BuilderProcess 内部状态（活动标记 + 目标 + 放弃集合）压栈，返回句柄。 */
    int pushBuilderState();

    /** 核心要：恢复 pushBuilderState() 保存的现场；句柄非法抛 IllegalArgumentException。 */
    void popBuilderState(int handle);

    /** 核心要：丢弃栈顶而不恢复（任务异常退出时防止栈泄漏）。 */
    void dropBuilderState(int handle);

    /** 核心要：当前压栈深度，供 BotBehaviour.State 与建造任务对账，检测 push/pop 不配对。 */
    int builderStateDepth();

    /** 核心要：其他 Process 的 onLostControl()（explore/mine），统一入口，process 取 explore/mine/await。 */
    void releaseProcessControl(String process);

    // ------------------------------------------------------------------
    // AltoClefSettings：baritone.altoclef.AltoClefSettings.getInstance()
    // ------------------------------------------------------------------

    /** 核心要：avoidBlockBreak(predicate) / avoidBlockPlace(predicate) 的注册与清空。 */
    void setAvoidBlockBreak(Predicate<BlockRef> predicate);

    void setAvoidBlockPlace(Predicate<BlockRef> predicate);

    /** 核心要：getForceSaveToolPredicates().add(...)（StorageHelper.shouldSaveStack）。 */
    void addForceSaveToolPredicate(Predicate<ItemRef> predicate);

    void clearForceSaveToolPredicates();

    /** 核心要：canWalkOnEndPortal(false)（AltoClef#onInitialize）。 */
    void canWalkOnEndPortal(boolean value);

    /** 核心要：configurePlaceBucketButDontFall(true)（PlaceObsidianBucketTask 前置）。 */
    void configurePlaceBucketButDontFall(boolean value);

    /** 核心要：BotBehaviour.State.applyState 对 Baritone Settings 的批量写入，键为设置名。 */
    void applySettings(java.util.Map<String, String> settings);

    /** 核心要：BotBehaviour.State.readExtraState 的反向读取，返回当前 AltoClefSettings 快照。 */
    ExtraSettings snapshotExtraSettings();

    /** AltoClefSettings 的可序列化快照，替代直接持有该单例（26.x 字段可能改名）。 */
    record ExtraSettings(boolean walkOnEndPortal, boolean placeBucketButDontFall,
                         int forceSaveToolPredicateCount, boolean avoidBlockBreakSet,
                         boolean avoidBlockPlaceSet, java.util.Map<String, String> rawSettings) {
        public ExtraSettings {
            rawSettings = rawSettings == null ? java.util.Map.of() : java.util.Map.copyOf(rawSettings);
        }
    }
}
