package adris.altoclef.multiversion.acquire;

import adris.altoclef.multiversion.serverdata.DynamicCraftHints;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * 本地容器快照发起者：服务端没有装任何模组、不下发任何数据时，客户端依然可用的那半边。
 *
 * 机制参考 JackFred2/WhereIsIt 的 SearchInvoker 文档「could be asking the server or looking
 * through a local cache」，以及同类客户端-only 模组（Item Finder / Crafty Search / StashSight）
 * 的公开做法：客户端不扫描未打开过的容器、不向服务端索取，只记住自己打开容器时看到的
 * 内容与坐标，按 ID / 名称 / 标签匹配；快照按世界/服务器地址隔离，内容标"上次看到"，
 * 绝不冒充实时数据。
 *
 * 纯 JDK，编译进分片；容器屏幕打开的坐标与内容由分片反射桥通过 ingest() 喂入。
 */
public final class LocalSnapshotInvoker implements SearchInvoker.Invoker {

    public static final long STALE_AFTER_TICKS = 20L * 60L * 30L; // 30 分钟
    public static final int MAX_SNAPSHOTS = 10_000;

    private static final class Snapshot {
        final String worldKey;
        final String dimension;
        final int x, y, z;
        final Map<String, Integer> items;
        long tick;

        Snapshot(String worldKey, String dimension, int x, int y, int z,
                 Map<String, Integer> items, long tick) {
            this.worldKey = worldKey;
            this.dimension = dimension == null || dimension.isBlank() ? "<dim>" : dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.items = new LinkedHashMap<>(items);
            this.tick = tick;
        }
    }

    private final ConcurrentHashMap<String, Snapshot> snapshots = new ConcurrentHashMap<>();
    private volatile String worldKey = "<unknown>";
    private volatile long tick;
    private volatile long ingests;
    private volatile long hits;

    public LocalSnapshotInvoker() {
    }

    public void setWorldKey(String key) {
        this.worldKey = key == null || key.isBlank() ? "<unknown>" : key;
    }

    public void setTick(long tick) {
        this.tick = Math.max(this.tick, tick);
    }

    public String worldKey() {
        return worldKey;
    }

    /** 客户端打开容器时记下内容；同坐标同世界覆盖，不跨世界串数据。 */
    public boolean ingest(String dimension, int x, int y, int z, Map<String, Integer> items, long nowTick) {
        if (items == null || items.isEmpty()) return false;
        String key = key(dimension, x, y, z);
        if (snapshots.size() >= MAX_SNAPSHOTS && !snapshots.containsKey(key)) return false;
        setTick(nowTick);
        Map<String, Integer> norm = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : items.entrySet()) {
            if (e.getKey() == null || e.getValue() == null || e.getValue() <= 0) continue;
            norm.put(normalize(e.getKey()), e.getValue());
        }
        if (norm.isEmpty()) return false;
        snapshots.put(key, new Snapshot(worldKey, dimension, x, y, z, norm, nowTick));
        ingests++;
        return true;
    }

    /** 容器被破坏/替换时移除快照，避免把已经不存在的容器算作可用来源。 */
    public void forget(String dimension, int x, int y, int z) {
        snapshots.remove(key(dimension, x, y, z));
    }

    /** 断线：只切换世界归属，快照按 worldKey 保留（与 Item Finder 的 per-server 存储一致）。 */
    public void onDisconnect(String nextWorldKey) {
        setWorldKey(nextWorldKey);
    }

    /** 清掉当前世界的记忆（对应 /findforget 语义）。 */
    public void forgetWorld() {
        String wk = worldKey;
        snapshots.entrySet().removeIf(e -> wk.equals(e.getValue().worldKey));
    }

    @Override
    public boolean search(SearchRequest request, Consumer<Collection<SearchResult>> results) {
        if (request == null || !request.hasCriteria() || results == null) return false;
        List<SearchResult> out = new ArrayList<>();
        String wk = worldKey;
        long now = tick;
        for (Snapshot s : snapshots.values()) {
            if (!wk.equals(s.worldKey)) continue;
            boolean stale = now - s.tick > STALE_AFTER_TICKS;
            for (Map.Entry<String, Integer> e : s.items.entrySet()) {
                String id = e.getKey();
                Set<String> tags = DynamicCraftHints.tagsOf(id);
                if (!request.matches(id, tags, id)) continue;
                out.add(new SearchResult(id, s.dimension, s.x, s.y, s.z, e.getValue(),
                        s.dimension + "/" + s.x + "/" + s.y + "/" + s.z,
                        SearchResult.Via.LOCAL_SNAPSHOT, stale ? 0.35 : 0.7, s.tick, stale));
            }
        }
        hits += out.size();
        // 本地缓存永远"可发起"，即便一条都没命中：空结果也是有效结论，
        // 与 WhereIsIt 的 hasAnySucceeded 语义一致（发起成功 != 找到东西）。
        results.accept(out);
        return true;
    }

    public Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        int current = 0;
        for (Snapshot s : snapshots.values()) if (worldKey.equals(s.worldKey)) current++;
        out.put("worldKey", worldKey);
        out.put("snapshots", snapshots.size());
        out.put("currentWorld", current);
        out.put("ingests", ingests);
        out.put("hits", hits);
        out.put("tick", tick);
        return out;
    }

    private String key(String dimension, int x, int y, int z) {
        String d = dimension == null || dimension.isBlank() ? "<dim>" : dimension;
        return worldKey + "|" + d + "/" + x + "/" + y + "/" + z;
    }

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return "";
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        String n = body.toLowerCase(Locale.ROOT);
        return id.startsWith("#") ? "#" + n : n;
    }
}
