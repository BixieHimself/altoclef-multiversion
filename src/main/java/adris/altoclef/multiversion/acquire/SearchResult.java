package adris.altoclef.multiversion.acquire;

/**
 * 一条「在世界的哪个位置有多少个什么东西」的结果，纯字符串与整数表达。
 *
 * 机制参考 JackFred2/WhereIsIt（LGPL-3.0-only）的 SearchResult / ClientboundResultsPacket：
 * 结果里带位置、物品细节与关联位置，客户端统一交给结果事件渲染。本项目不需要渲染实体，
 * 而是把结果喂回获取计划层的来源排序（真实距离、证据强度、容器战利品证据）。
 * 独立重写的纯 JDK 实现，未复制其源码。
 */
public final class SearchResult {

    public enum Via {
        /** 服务端扫描已加载区块内的容器后下发。 */
        SERVER_SCAN,
        /** 客户端自己打开容器时记下的快照。 */
        LOCAL_SNAPSHOT,
        /** 服务端定点下发的通用结果（对应 /whereis 式通道，id=-1）。 */
        SERVER_COMMAND,
        /** 运行期目录/注册表枚举得到的位置。 */
        RUNTIME_PROBE
    }

    private final String id;
    private final String dimension;
    private final int x;
    private final int y;
    private final int z;
    private final int count;
    private final String viaId;
    private final Via via;
    private final double confidence;
    private final long observedTick;
    private final boolean stale;

    public SearchResult(String id, String dimension, int x, int y, int z, int count,
                        String viaId, Via via, double confidence, long observedTick, boolean stale) {
        this.id = id == null ? "" : id;
        this.dimension = dimension == null || dimension.isBlank() ? "<dim>" : dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.count = Math.max(0, count);
        this.viaId = viaId == null ? "" : viaId;
        this.via = via == null ? Via.RUNTIME_PROBE : via;
        this.confidence = Math.max(0.0, Math.min(1.0, confidence));
        this.observedTick = observedTick;
        this.stale = stale;
    }

    public String id() {
        return id;
    }

    public String dimension() {
        return dimension;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int z() {
        return z;
    }

    public int count() {
        return count;
    }

    public String viaId() {
        return viaId;
    }

    public Via via() {
        return via;
    }

    public double confidence() {
        return confidence;
    }

    public long observedTick() {
        return observedTick;
    }

    public boolean stale() {
        return stale;
    }

    /** 与玩家的水平距离（Y 不参与，与 /locate 的距离口径一致）。 */
    public double horizontalDistanceTo(int px, int pz) {
        long dx = (long) x - px;
        long dz = (long) z - pz;
        return Math.sqrt((double) dx * dx + (double) dz * dz);
    }

    @Override
    public String toString() {
        return id + " x" + count + " @[" + x + "," + y + "," + z + "]"
                + (viaId.isEmpty() ? "" : " via=" + viaId) + " " + via
                + (stale ? " STALE" : "");
    }
}
