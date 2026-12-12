package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.BlockRef;
import adris.altoclef.universal.facade.FacadeTypes.BlockView;
import adris.altoclef.universal.facade.FacadeTypes.Box;
import adris.altoclef.universal.facade.FacadeTypes.Pos;

import java.util.List;

/**
 * 游戏侧门面：世界只读查询 + 客户端请求破坏的意图。
 *
 * 核心要什么：核心对 mod.getWorld() 的 141 处 getBlockState、getEntities、getChunk、
 * raycast、getDimension、getDifficulty，以及 WorldHelper / ChunkSearchTask 的区块与实体扫描。
 * 这些全部是「给坐标拿数据」，最适合压成 DTO；不返回 BlockState/World/Chunk/Entity。
 *
 * 线程与时机：所有方法只在客户端 tick 线程调用；分片若发现跨线程调用应抛 IllegalStateException
 * 而不是静默返回。区块未加载时 getBlock 返回 null，核心需自行当作「不可判定」处理。
 */
public interface WorldApi {

    /** 核心要：某坐标的方块（等价 getBlockState(pos).getBlock()），未加载区块返回 null。 */
    BlockView block(Pos pos);

    /** 核心要：批量取方块（Destruction/Placement 区域扫描），减少跨层往返。 */
    List<BlockView> blockRegion(Pos from, Pos to);

    /** 核心要：判断方块是否带某 tag（BlockTagVer 的语义），如 "minecraft:logs"。 */
    boolean isTagged(Pos pos, String tagId);

    /** 核心要：按 tag/注册名在半径内找最近方块，返回 null 表示没有（ResourceGoal 主路径）。 */
    Pos findClosest(Pos origin, int radius, String blockTag, Box searchBox);

    /** 核心要：区块是否已加载（ChunkSearchTask / LoadChunkMixin 的入口判定）。 */
    boolean isChunkLoaded(int chunkX, int chunkZ);

    /** 核心要：请求加载并保持某区块（Baritone 的 chunk 预取语义），返回是否已就绪。 */
    boolean ensureChunkLoaded(int chunkX, int chunkZ);

    /** 核心要：列出区域内实体，只回 id + 坐标 + 是否玩家，供 KillAura/DoToEntity 选目标。 */
    List<EntityView> entities(Box area, String entityIdOrTag);

    /** 核心要：从玩家视角射线命中方块/实体（InteractWithBlockTask 的 reach 判定）。 */
    HitResult raycast(double maxDistance);

    /** 核心要：难度（"easy"/"normal"/"hard"），WorldSurvivalChain 的饥饿阈值。 */
    String difficulty();

    /** 核心要：世界 tick（用于超时判定与 Baritone 的 tick 对齐）。 */
    long worldTick();

    /** 核心要：向客户端请求破坏某格（ClientBlockBreakMixin 的 progress 通道），真实破坏由 Baritone 执行。 */
    void requestBreak(Pos pos, boolean onlyIfReachable);

    /** 实体最小视图，分片从 EntityVer/LivingEntityVer 转换而来。 */
    record EntityView(String id, Pos blockPos, double x, double y, double z, boolean player, float health) {
    }

    /** 射线结果：kind 为 "block"/"entity"/"miss"。 */
    record HitResult(String kind, Pos blockPos, String entityId, double distance) {
        public static HitResult miss() {
            return new HitResult("miss", null, null, -1);
        }
    }
}
