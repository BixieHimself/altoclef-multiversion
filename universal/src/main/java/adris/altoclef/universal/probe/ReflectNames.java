package adris.altoclef.universal.probe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 运行期名字解析：按候选名在真实类上查找类/方法/字段。
 *
 * 设计口径来自「核心不写死方块、物品、配方」：跨 1.21 的 Yarn 名与 26.x 的 official 名
 * 之间不做任何手工对照表（那类推断表会覆盖自动映射结果，且必然逐轮靠编译报错反推）。
 * 这里只按运行时实际存在的类去发现，找不到的名字如实记录为未命中，供 diagnose() 输出，
 * 不猜测、不静默返回一个"看起来能用"的替代。
 *
 * 纯 JDK，编译期不引用任何 net.minecraft 类，因此可作为通用壳的一部分被所有节点复用。
 */
public final class ReflectNames {

    public static final class Miss {
        public final String kind;
        public final String owner;
        public final String[] candidates;

        Miss(String kind, String owner, String[] candidates) {
            this.kind = kind;
            this.owner = owner;
            this.candidates = candidates.clone();
        }

        @Override
        public String toString() {
            return kind + "@" + owner + Arrays.toString(candidates);
        }
    }

    private static final Map<String, Class<?>> CLASS_CACHE = new ConcurrentHashMap<>();
    private static final List<Miss> MISSES = new ArrayList<>();

    private ReflectNames() {
    }

    /** 依次尝试候选全限定类名，返回第一个存在的类；全部落空返回 null 并登记未命中。 */
    public static Class<?> findClass(String... candidates) {
        Objects.requireNonNull(candidates, "candidates");
        for (String name : candidates) {
            if (name == null || name.isEmpty()) continue;
            Class<?> cached = CLASS_CACHE.get(name);
            if (cached != null) return cached;
            try {
                Class<?> c = Class.forName(name, false, ReflectNames.class.getClassLoader());
                CLASS_CACHE.put(name, c);
                return c;
            } catch (ClassNotFoundException | LinkageError ignored) {
                // 逐个候选尝试，落空是正常路径
            }
        }
        synchronized (MISSES) {
            MISSES.add(new Miss("class", "<classpath>", candidates));
        }
        return null;
    }

    /** 在指定类上按名字与方法签名找方法（含继承链 getMethods），参数个数一致即候选。 */
    public static Method findMethod(Class<?> owner, int argCount, String... names) {
        if (owner == null) return null;
        List<String> wanted = Arrays.asList(names);
        for (Method m : owner.getMethods()) {
            if (m.getParameterCount() != argCount) continue;
            if (wanted.contains(m.getName())) {
                return m;
            }
        }
        // getMethods 不含私有方法；对需要私有访问的场景再查 declared 方法（不 setAccessible）。
        for (String n : names) {
            try {
                Method m = owner.getDeclaredMethod(n, parameterTypesOf(owner, n, argCount));
                return m;
            } catch (NoSuchMethodException ignored) {
                // 无精确 descriptor 时跳过
            }
        }
        synchronized (MISSES) {
            MISSES.add(new Miss("method/" + argCount, owner.getName(), names));
        }
        return null;
    }

    /** 按参数个数从已声明方法里取 descriptor；仅用于 declaredMethod 精确查找。 */
    private static Class<?>[] parameterTypesOf(Class<?> owner, String name, int argCount) {
        for (Method m : owner.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == argCount) {
                return m.getParameterTypes();
            }
        }
        return new Class<?>[0];
    }

    public static Field findField(Class<?> owner, String... names) {
        if (owner == null) return null;
        for (String n : names) {
            try {
                return owner.getField(n);
            } catch (NoSuchFieldException ignored) {
                try {
                    return owner.getDeclaredField(n);
                } catch (NoSuchFieldException ignored2) {
                    // 继续下一个候选
                }
            }
        }
        synchronized (MISSES) {
            MISSES.add(new Miss("field", owner.getName(), names));
        }
        return null;
    }

    /** 调用无参静态/实例方法，包装异常为带类名的 IllegalStateException。 */
    public static Object invoke(Object target, Method m, Object... args) {
        if (m == null) {
            throw new IllegalStateException("ReflectNames.invoke 收到 null Method（候选名未命中，见 diagnose()）");
        }
        try {
            return m.invoke(Modifier.isStatic(m.getModifiers()) ? null : target, args);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("调用 " + m.getDeclaringClass().getName() + "#" + m.getName()
                    + " 失败: " + e, e);
        }
    }

    /** 读取字段，包装异常；字段不存在时给出明确错误。 */
    public static Object read(Object target, Field f) {
        if (f == null) {
            throw new IllegalStateException("ReflectNames.read 收到 null Field（候选名未命中，见 diagnose()）");
        }
        try {
            return f.get(Modifier.isStatic(f.getModifiers()) ? null : target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("读取 " + f.getDeclaringClass().getName() + "#" + f.getName()
                    + " 失败: " + e, e);
        }
    }

    /** 一行诊断：命中多少类、累计多少未命中，以及最近的未命中明细。 */
    public static Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("resolvedClasses", CLASS_CACHE.size());
        synchronized (MISSES) {
            out.put("missCount", MISSES.size());
            List<String> recent = new ArrayList<>();
            for (int i = Math.max(0, MISSES.size() - 12); i < MISSES.size(); i++) {
                recent.add(MISSES.get(i).toString());
            }
            out.put("recentMisses", recent);
        }
        out.put("resolvedNames", new ArrayList<>(CLASS_CACHE.keySet()));
        return out;
    }

    /** 单测/重装时清空缓存与未命中记录。 */
    public static void clear() {
        CLASS_CACHE.clear();
        synchronized (MISSES) {
            MISSES.clear();
        }
    }
}
