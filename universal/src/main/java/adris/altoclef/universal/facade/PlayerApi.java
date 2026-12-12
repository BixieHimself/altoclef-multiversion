package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.BlockRef;
import adris.altoclef.universal.facade.FacadeTypes.ItemRef;
import adris.altoclef.universal.facade.FacadeTypes.PlayerState;
import adris.altoclef.universal.facade.FacadeTypes.Pos;

/**
 * 游戏侧门面：玩家自身的状态与「我能对自身做的动作」。
 *
 * 核心要什么：AltoClef.getPlayer() 那一族调用（getBlockPos/getX/getY/getZ、getYaw/getPitch、
 * getHealth/getAir/getMaxAir、isOnGround/isTouchingWater/isInLava/isOnFire/isBlocking、
 * getVelocity、swingHand、setYaw/setPitch、getItemCooldownManager、getAttackCooldownProgress）
 * 以及 PlayerExtraController 对转头/挥手/点击的写入。全部收敛成「读快照 + 少量意图指令」，
 * 分片内部才去碰 net.minecraft.client.player.LocalClientPlayer。
 *
 * 不做什么：不暴露 Player 实例、不暴露 Vec3/Hand/ItemCooldownManager 等 MC 类型；
 * 连续输入（移动/跳/潜行）由 BaritoneApi 与 InputState 承担，不在这里开后门。
 */
public interface PlayerApi {

    /** 核心要：每 tick 一次拿到玩家全部只读状态，避免逐字段跨层调用。 */
    PlayerState snapshot();

    /** 核心要：方块坐标（GetToBlock/Destroy/Place 任务的起点），等价于 getBlockPos()。 */
    Pos blockPos();

    /** 核心要：把视角设到指定 yaw/pitch（PlayerExtraController 的 lookAt 结果）。单位为度。 */
    void look(float yaw, float pitch);

    /** 核心要：平滑转向目标点，分片自行算 yaw/pitch 并处理角度环绕；返回是否已对准。 */
    boolean faceTowards(Pos target, float toleranceDegrees);

    /** 核心要：挥手（破坏/放置前的动画），hand 用 "main"/"off"。 */
    void swingHand(String hand);

    /** 核心要：单次左键/右键点击语义（InteractionManagerVer 的 clickBlock/useItem）。 */
    void click(String button);

    /** 核心要：按住/松开右键使用物品，直到 releaseUse()，用于吃食物与弓蓄力。 */
    void pressUse();

    void releaseUse();

    /** 核心要：选中的热bar槽（0-8），等价 inventory.selectedSlot 的写入方向。 */
    void selectHotbarSlot(int slot);

    int selectedHotbarSlot();

    /** 核心要：判断某物品是否仍在冷却（pre-equip / 吃食物前判定），毫秒余量，0 表示可用。 */
    long itemCooldownMillis(ItemRef item);

    /** 核心要：攻击冷却进度 0..1，决定 KillAura 能否再打一下。 */
    float attackCooldownProgress(float baseTicks);

    /** 核心要：当前主手/offhand 持物，供 PreEquipItemChain 与 KillAura 判定。 */
    ItemRef heldItem(String hand);

    /** 核心要：玩家是否背着某个方块（PlaceObsidianBucketTask 等的兜底判定）。 */
    boolean isHolding(BlockRef block);

    /** 核心要：玩家所在维度标识（"minecraft:overworld" 等），用于跨维度任务失效。 */
    String dimensionId();
}
