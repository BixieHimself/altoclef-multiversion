package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;

import java.util.List;

/**
 * 配方快照门面：按"本节点实际能拿到的来源"提供配方，带 generation / revision 单调递增版本号。
 *
 * 来源与可得性（已经实证的协议边界，分片不得越过）：
 *  - VANILLA_BOOK：ClientPacketListener.handleUpdateRecipes(ClientboundUpdateRecipesPacket) RETURN。
 *    1.21.1 节点客户端 RecipeManager 仍持全量配方、ID 可信；1.21.2 起包只含 itemSets
 *    (RecipePropertySet) 与 stonecutterRecipes，配方 ID 为服务端专有、客户端只有 NetworkRecipeId，
 *    此来源下 RecipeEntry.id() 必须为 null（伪造 ID 比留空更糟）。
 *  - FABRIC_SYNC：fabric:recipe_sync（1.21.10+，Fabric API recipe-sync），含完整配方与真实 ID，
 *    优先级最高；1.21.1~1.21.8 节点没有该 channel，实现不得假装有。
 *  - FALLBACK_JSON：离线/未连接时读版本化生成的原版配方 JSON（versions/&lt;ver&gt;/&lt;ver&gt;.jar 内
 *    data/minecraft/recipe/，1.21 起为单数目录），仅作离线保底，不代表服务器实际配方。
 *  - NONE：无任何可用数据，快照只含标签与本地默认表，不报错、不反复重连。
 *
 * 硬断言：配方永不来自 jei:* channel（那六个 channel 不含配方本体），也永不来自 Fabric Networking
 * 接 vanilla 包（接不到，vanilla 包无 channel id）。任何分片实现若从 JEI channel 填 recipes，
 * 必须让 {@link #fromVanillaPacket()} 契约与静态冒烟失败。JEI 只是能力垫片，见 ServerModProbeApi。
 *
 * 更新语义：包到达后整表原子替换（revision++），不做增量合并，避免"旧配方指向新 Item"错配；
 * 解码失败/载荷超限时保留上一版快照、generation 与 revision 均不变，只记一次限流日志。
 * 断线时由 ServerDataListenerApi 触发 clear()，generation 不变但快照置空、source=NONE。
 */
public interface RecipeSnapshotApi {

    /** 当前服务器数据快照（含配方、标签、服务器物品 ID 与 fallback），未就绪时 generation=0。 */
    ServerDataSnapshot snapshot();

    /** 按产物物品 ID 查配方；产物 ID 未知或快照未就绪返回空列表。1.21.2+ 条目可能 id==null。 */
    List<RecipeEntry> byOutput(String outputItemId);

    /** 按配方 ID 查（仅 FABRIC_SYNC / 1.21.1 VANILLA_BOOK 有真实 ID），其余返回 null。 */
    RecipeEntry byId(String recipeId);

    /** 快照版本号，每次整表替换 +1；断线与解码失败不增。等价于 snapshot().generation()。 */
    long revision();

    /** 当前来源，未就绪为 NONE。 */
    RecipeSource source();

    /**
     * 断线/重连后是否仍可相信上一版快照。恒为 false 的实现是推荐做法：断线即失效。
     * 本方法名保留 D 方案口径，语义等同"最近一版是否来自 vanilla 包或更优来源且未失效"。
     */
    boolean fromVanillaPacket();

    /** 强制向服务端请求重同步（有 fabric:recipe_sync 时重发 serializer 注册；否则只能等 /reload）。 */
    void forceResync();

    /** 断线清理：置空快照、cheatGranted=false，generation/revision 保持不变，防跨服串数据。 */
    void clear();

    /** 配方来源枚举，顺序即可信度优先级。 */
    enum RecipeSource {
        NONE,
        FALLBACK_JSON,
        VANILLA_BOOK,
        FABRIC_SYNC,
        /** 客户端用本地资源管理器重建 RecipeManager 得到的全量配方表（RecipeHolder.id 真实）。 */
        LOCAL_INDEX,
        /** 通用壳在运行期从客户端配方容器反射枚举（本地兜底，ID 不保证可信）。 */
        RUNTIME_PROBE;

        /** 该来源下 RecipeEntry.id() 是否可信（非 null）。 */
        public boolean hasTrustedIds() {
            return this == FABRIC_SYNC || this == LOCAL_INDEX;
        }
    }
}
