package adris.altoclef.multiversion.acquire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 玩家/人工改动痕迹追踪：给"别挖玩家房子"提供客户端能拿到的那半边证据。
 *
 * 客户端确实看不到"这个方块是世界生成时放的"（Chunk Data 包没有结构起始点），但能看到
 * 之后发生的所有方块变化：自己的放置/破坏事件、服务端下发的区块增量更新（Block Update /
 * Multi Block Update / Section Block Update）。把观测期内发生过变化且非空气->空气的坐标
 * 全部标为"人工可能触碰过"，在 provenance 判定里一票否决结构内采集。
 *
 * 设计取舍：宁可漏采，不可误挖。标记只增不减（同一世界会话内），断线才整体清空。
 * 坐标用字符串 key（dimension/x/y/z）而非 MC 的 BlockPos 对象，避免 1.21 Yarn 与
 * 26.x official 的类名差异；由分片桥按各自映射域反射拿到坐标后调用 markTouched()。
 *
 * 纯 JDK，编译进分片，任意线程可调。
 */
public final class PlayerBuildTracker {

    private static final int MAX_TOUCHED = 20_000;
    private static final Set<String> TOUCHED = ConcurrentHashMap.newKeySet();
    private static final List<String> OVERFLOW_ORDER = Collections.synchronizedList(new ArrayList<>());
    private static volatile long marks;
    private static volatile long rejects;
    private static volatile String lastDimension = "";

    private PlayerBuildTracker() {
    }

    public static String key(String dimension, int x, int y, int z) {
        String d = dimension == null || dimension.isBlank() ? "<dim>" : dimension;
        lastDimension = d;
        return d + "/" + x + "/" + y + "/" + z;
    }

    /** 标记一个坐标被人工/玩家改动过；重复标记幂等。 */
    public static void markTouched(String dimension, int x, int y, int z) {
        String k = key(dimension, x, y, z);
        if (TOUCHED.contains(k)) return;
        if (TOUCHED.size() >= MAX_TOUCHED) {
            // 达到上限后退化为"全部拒绝"：宁可整体停采，也不能因为丢标记而误挖
            rejects++;
            return;
        }
        TOUCHED.add(k);
        OVERFLOW_ORDER.add(k);
        marks++;
    }

    /** 批量 ingest 区块增量更新（由分片桥把包内坐标逐条喂进来）。 */
    public static void ingestBlockUpdates(String dimension, int[] xyzTriples) {
        if (xyzTriples == null) return;
        for (int i = 0; i + 2 < xyzTriples.length; i += 3) {
            markTouched(dimension, xyzTriples[i], xyzTriples[i + 1], xyzTriples[i + 2]);
        }
    }

    public static boolean isTouched(String dimension, int x, int y, int z) {
        return saturated() || TOUCHED.contains(key(dimension, x, y, z));
    }

    /** 饱和后保守地认为任何坐标都可能被触碰过。 */
    public static boolean saturated() {
        return rejects > 0 || TOUCHED.size() >= MAX_TOUCHED;
    }

    public static void clear() {
        TOUCHED.clear();
        OVERFLOW_ORDER.clear();
        marks = 0;
        rejects = 0;
        lastDimension = "";
    }

    public static Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("touched", TOUCHED.size());
        out.put("marks", marks);
        out.put("rejects", rejects);
        out.put("saturated", saturated());
        out.put("lastDimension", lastDimension);
        return out;
    }
}
