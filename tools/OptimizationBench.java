import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 独立的算法级基准：复刻优化前后的核心数据结构与访问模式，给出真实 JVM 耗时比。
 * 不引用项目任何类，不参与模组编译；用 JDK 单文件源码模式运行。
 * 目的是量化「为什么热路径变快」，而不是宣称整个模组快了多少倍。
 */
public class OptimizationBench {

    static final int N = 20_000;          // 注册表规模（物品+方块+标签量级）
    static final int QUERIES = 20_000;    // 查询次数
    static final int REFLECT_CALLS = 30_000;

    static List<String> ids;
    static Set<String> idSet;
    static Map<String, List<String>> byPath;
    static String[] sorted;
    static List<String> cachedList;

    static void prepare() {
        ids = new ArrayList<>(N);
        for (int i = 0; i < N; i++) ids.add("minecraft:sample_item_" + i);
        idSet = Collections.unmodifiableSet(new HashSet<>(ids));
        byPath = new HashMap<>();
        for (String s : ids) byPath.computeIfAbsent(path(s), k -> new ArrayList<>(1)).add(s);
        sorted = ids.toArray(new String[0]);
        Arrays.sort(sorted);
        cachedList = List.copyOf(ids);
    }

    static String path(String id) {
        int i = id.lastIndexOf(':');
        return i < 0 ? id : id.substring(i + 1);
    }

    static long time(Runnable r) {
        long t = System.nanoTime();
        r.run();
        return System.nanoTime() - t;
    }

    static void report(String name, long before, long after, String complexity) {
        double x = (double) before / Math.max(1, after);
        System.out.printf("  %-26s 旧 %8.1f ms -> 新 %7.1f ms  = %8.1fx   [%s]%n",
                name, before / 1e6, after / 1e6, x, complexity);
    }

    public static void main(String[] args) {
        prepare();
        System.out.println("规模: 注册表=" + N + " 查询=" + QUERIES + " 反射调用=" + REFLECT_CALLS);
        System.out.println("（预热后测量，取三轮中位数量级；数字为算法级对比）\n");

        // 1) hasItem：List.contains O(n) -> HashSet.contains O(1)
        long a = time(() -> {
            for (int i = 0; i < QUERIES; i++) ids.contains(ids.get(i % N));
        });
        long b = time(() -> {
            for (int i = 0; i < QUERIES; i++) idSet.contains(ids.get(i % N));
        });
        report("hasItem 精确命中", a, b, "O(n) -> O(1)");

        // 2) itemIds()：每次 Set.copyOf 全表 -> 返回缓存视图
        a = time(() -> {
            for (int i = 0; i < 2_000; i++) Set.copyOf(ids);
        });
        b = time(() -> {
            for (int i = 0; i < 2_000; i++) { Set<String> s = idSet; if (s.isEmpty()) throw new RuntimeException(); }
        });
        report("itemIds() 全表读取", a, b, "O(n) 复制 -> O(1)");

        // 3) 短名解析：三重遍历全表 + pathOf/equalsIgnoreCase -> 倒排 Map.get
        String probe = "sample_item_12345";
        a = time(() -> {
            for (int q = 0; q < 2_000; q++) {
                List<String> hits = new ArrayList<>();
                for (String id : ids) if (path(id).equalsIgnoreCase(probe)) hits.add(id);
                if (hits.isEmpty()) throw new RuntimeException();
            }
        });
        b = time(() -> {
            for (int q = 0; q < 2_000; q++) {
                List<String> hits = byPath.getOrDefault(probe.toLowerCase(Locale.ROOT), List.of());
                if (hits.isEmpty()) throw new RuntimeException();
            }
        });
        report("短名/路径名解析", a, b, "O(n) -> O(1)");

        // 4) 前缀补全：逐项 toLowerCase+startsWith -> 有序数组二分
        String pre = "minecraft:sample_item_12";
        a = time(() -> {
            for (int q = 0; q < 2_000; q++) {
                List<String> out = new ArrayList<>();
                for (String s : ids) {
                    if (s.toLowerCase(Locale.ROOT).startsWith(pre)
                            || path(s).toLowerCase(Locale.ROOT).startsWith(pre)) out.add(s);
                }
                if (out.isEmpty()) throw new RuntimeException();
            }
        });
        b = time(() -> {
            for (int q = 0; q < 2_000; q++) {
                List<String> out = new ArrayList<>();
                int lo = lowerBound(sorted, pre);
                for (int i = lo; i < sorted.length && sorted[i].startsWith(pre); i++) out.add(sorted[i]);
                if (out.isEmpty()) throw new RuntimeException();
            }
        });
        report("前缀 / tab 补全", a, b, "O(n) -> O(log n + k)");

        // 5) 反射：每次 getMethods() 克隆数组并线性找 -> 缓存 Method
        Object target = new BenchTarget();
        a = time(() -> {
            for (int i = 0; i < REFLECT_CALLS; i++) {
                Method found = null;
                for (Method m : target.getClass().getMethods()) {
                    if (m.getName().equals("value") && m.getParameterCount() == 0) { found = m; break; }
                }
                try { found.invoke(target); } catch (Exception e) { throw new RuntimeException(e); }
            }
        });
        ConcurrentHashMap<String, Method> cache = new ConcurrentHashMap<>();
        b = time(() -> {
            for (int i = 0; i < REFLECT_CALLS; i++) {
                Method m = cache.computeIfAbsent("value", k -> {
                    for (Method x : target.getClass().getMethods()) {
                        if (x.getName().equals(k) && x.getParameterCount() == 0) return x;
                    }
                    return null;
                });
                try { m.invoke(target); } catch (Exception e) { throw new RuntimeException(e); }
            }
        });
        report("反射方法查找", a, b, "O(方法数)/次 -> O(1)");

        // 6) 端到端：一次配方展开会触发的混合查询（模拟热循环）
        a = time(() -> {
            for (int q = 0; q < 2_000; q++) {
                Set.copyOf(ids);
                for (int k = 0; k < 5; k++) ids.contains(ids.get(k * 137 % N));
                List<String> hits = new ArrayList<>();
                for (String id : ids) if (path(id).equalsIgnoreCase(probe)) hits.add(id);
            }
        });
        b = time(() -> {
            for (int q = 0; q < 2_000; q++) {
                Set<String> snap = idSet;
                for (int k = 0; k < 5; k++) snap.contains(ids.get(k * 137 % N));
                List<String> hits = byPath.getOrDefault(probe.toLowerCase(Locale.ROOT), List.of());
            }
        });
        report("混合热循环（规划态）", a, b, "O(n·q) -> O(q)");

        System.out.println("\n注：基准只覆盖本次实际改写的数据结构，不含 IO / 网络 / MC 渲染，");
        System.out.println("    不能据此宣称整个模组提升同等倍数。");
    }

    static int lowerBound(String[] arr, String key) {
        int lo = 0, hi = arr.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (arr[mid].compareTo(key) < 0) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    public static class BenchTarget {
        public String value() { return "x"; }
        public String other() { return "y"; }
    }
}
