package adris.altoclef.multiversion.acquire;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 反射元数据缓存：把"按形状找方法"的结果存起来，避免热循环里反复 getMethods()。
 *
 * 优化前：ClientRecipeIndex 每次 call() 都调 target.getClass().getMethods()，JDK 每次都会
 * 克隆一份完整方法数组；再线性遍历找同名同参数的方法。枚举几千条配方时，
 * 每条配方要十几次反射调用，复杂度是 O(配方数 × 类方法数) 且分配量巨大。
 *
 * 优化后：首次按 (Class, 方法名, 参数数, 实参类型) 解析一次并缓存 Method，
 * 之后直接 Method.invoke；getMethods() 只在缓存未命中时发生一次。
 * 负结果（找不到）也缓存，避免对每个 holder 重复扫全表找不存在的方法名。
 *
 * ClassLoader / 映射换代时由 ClientRecipeIndex.onResourcesReloaded / invalidate 调 clear()，
 * 绝不让旧 Method 跨 ClassLoader 复用。
 *
 * 纯 JDK，编译进分片，不接触 MC 编译期类型。
 */
public final class ReflectCache {

    private record Key(Class<?> owner, String name, int paramCount, Class<?> argType) {
    }

    private record FieldKey(Class<?> owner, String name) {
    }

    private record ClassKey(String name, ClassLoader loader) {
    }

    private static final Map<Key, Optional<Method>> METHODS = new ConcurrentHashMap<>();
    private static final Map<FieldKey, Optional<Field>> FIELDS = new ConcurrentHashMap<>();
    private static final Map<ClassKey, Optional<Class<?>>> CLASSES = new ConcurrentHashMap<>();
    private static volatile long hits;
    private static volatile long misses;

    private ReflectCache() {
    }

    /** 无参方法（按目标类 + 候选名依次试）；缓存每个候选名的解析结果。 */
    public static Method noArg(Class<?> owner, String name) {
        if (owner == null || name == null) return null;
        Key k = new Key(owner, name, 0, null);
        Optional<Method> cached = METHODS.get(k);
        if (cached != null) {
            hits++;
            return cached.orElse(null);
        }
        misses++;
        Method found = null;
        try {
            for (Method m : owner.getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == 0) {
                    found = m;
                    break;
                }
            }
        } catch (Throwable ignored) {
            // 安全限制下视为找不到
        }
        METHODS.putIfAbsent(k, Optional.ofNullable(found));
        return found;
    }

    /** 单参方法（按实参类型匹配可赋值重载）。 */
    public static Method oneArg(Class<?> owner, String name, Object arg) {
        if (owner == null || name == null || arg == null) return null;
        Key k = new Key(owner, name, 1, arg.getClass());
        Optional<Method> cached = METHODS.get(k);
        if (cached != null) {
            hits++;
            return cached.orElse(null);
        }
        misses++;
        Method found = null;
        try {
            for (Method m : owner.getMethods()) {
                if (!m.getName().equals(name) || m.getParameterCount() != 1) continue;
                if (m.getParameterTypes()[0].isInstance(arg)) {
                    found = m;
                    break;
                }
            }
        } catch (Throwable ignored) {
            // 换下一个候选名
        }
        METHODS.putIfAbsent(k, Optional.ofNullable(found));
        return found;
    }

    /** 静态方法（按名字与参数形状）。 */
    public static Method staticMethod(Class<?> owner, String name, int paramCount) {
        if (owner == null || name == null) return null;
        Key k = new Key(owner, name, paramCount, null);
        Optional<Method> cached = METHODS.get(k);
        if (cached != null) {
            hits++;
            return cached.orElse(null);
        }
        misses++;
        Method found = null;
        try {
            for (Method m : owner.getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == paramCount
                        && Modifier.isStatic(m.getModifiers())) {
                    found = m;
                    break;
                }
            }
        } catch (Throwable ignored) {
            // 换映射域名
        }
        METHODS.putIfAbsent(k, Optional.ofNullable(found));
        return found;
    }

    /** 声明字段（含私有）；缓存负结果。 */
    public static Field declaredField(Class<?> owner, String name) {
        if (owner == null || name == null) return null;
        FieldKey k = new FieldKey(owner, name);
        Optional<Field> cached = FIELDS.get(k);
        if (cached != null) {
            hits++;
            return cached.orElse(null);
        }
        misses++;
        Field found = null;
        try {
            found = owner.getDeclaredField(name);
            found.setAccessible(true);
        } catch (Throwable ignored) {
            // 换下一个候选名
        }
        FIELDS.putIfAbsent(k, Optional.ofNullable(found));
        return found;
    }

    /** 类查找（按 ClassLoader 隔离）；缓存负结果，避免每次 Class.forName 抛异常。 */
    public static Class<?> classFor(String name, ClassLoader loader) {
        if (name == null) return null;
        ClassKey k = new ClassKey(name, loader);
        Optional<Class<?>> cached = CLASSES.get(k);
        if (cached != null) {
            hits++;
            return cached.orElse(null);
        }
        misses++;
        Class<?> found = null;
        try {
            found = Class.forName(name, true, loader);
        } catch (Throwable ignored) {
            // 换映射域名
        }
        CLASSES.putIfAbsent(k, Optional.ofNullable(found));
        return found;
    }

    public static void clear() {
        METHODS.clear();
        FIELDS.clear();
        CLASSES.clear();
    }

    public static Map<String, Object> diagnose() {
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("methods", METHODS.size());
        out.put("fields", FIELDS.size());
        out.put("classes", CLASSES.size());
        out.put("hits", hits);
        out.put("misses", misses);
        out.put("hitRate", hits + misses == 0 ? 0.0 : (double) hits / (hits + misses));
        return out;
    }

    /** 供诊断打印形状，不参与热路径。 */
    static String describe(Class<?>... types) {
        return Arrays.toString(types);
    }
}
