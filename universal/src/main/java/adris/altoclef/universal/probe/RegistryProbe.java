package adris.altoclef.universal.probe;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 运行期注册表枚举：不写死任何物品/方块 ID，也不假设任何映射域的类名。
 *
 * 用户口径：所有方块、物品、合成配方都不写死，直接从运行时拿。
 * 1.21 的 Yarn 与 26.x 的 official/非混淆在这层没有区别——都是通过反射从
 * 游戏实际加载的类里发现注册表与其键集合，因此同一份壳代码可在 1.21～26.3 复用。
 *
 * 发现策略（逐级、全部 fail-open 但记录诊断）：
 *  1) 在候选类上找返回 Iterable/Map/Collection 的无参静态或实例方法；
 *  2) 对 Iterable 逐元素反射提取 identifier/id/key 字符串；
 *  3) 对 Map 取 keySet；
 *  4) 任何一步取不到就返回空集合并登记 diagnostic，绝不抛异常中断启动。
 */
public final class RegistryProbe {

    /** 一次枚举的结果：ID 集合 + 采用的发现路径 + 诊断。 */
    public static final class Snapshot {
        public final Set<String> ids;
        public final String source;
        public final Map<String, Object> diagnostics;

        Snapshot(Set<String> ids, String source, Map<String, Object> diagnostics) {
            this.ids = Collections.unmodifiableSet(new LinkedHashSet<>(ids));
            this.source = source;
            this.diagnostics = Collections.unmodifiableMap(new LinkedHashMap<>(diagnostics));
        }

        public boolean isEmpty() {
            return ids.isEmpty();
        }

        @Override
        public String toString() {
            return "Snapshot{ids=" + ids.size() + ", source=" + source + ", diag=" + diagnostics + '}';
        }
    }

    private RegistryProbe() {
    }

    /** 从一个候选"注册表/注册表键"类里枚举 ID。candidates 由分片按运行时类名传入。 */
    public static Snapshot enumerate(String... candidates) {
        Map<String, Object> diag = new LinkedHashMap<>();
        Class<?> c = ReflectNames.findClass(candidates);
        if (c == null) {
            diag.put("reason", "no candidate class resolved");
            return new Snapshot(Collections.emptySet(), "none", diag);
        }
        diag.put("owner", c.getName());
        Object holder = findStaticSelf(c);
        for (Method m : c.getMethods()) {
            if (m.getParameterCount() != 0 || !Modifier.isPublic(m.getModifiers())) continue;
            Class<?> rt = m.getReturnType();
            if (!Iterable.class.isAssignableFrom(rt) && !Map.class.isAssignableFrom(rt)
                    && !Collection.class.isAssignableFrom(rt) && !rt.isArray()) continue;
            Object target = Modifier.isStatic(m.getModifiers()) ? null : holder;
            if (!Modifier.isStatic(m.getModifiers()) && target == null) continue;
            try {
                Object raw = m.invoke(target);
                Set<String> ids = extractIds(raw);
                if (!ids.isEmpty()) {
                    diag.put("method", m.getName());
                    diag.put("count", ids.size());
                    return new Snapshot(ids, c.getName() + "#" + m.getName(), diag);
                }
                diag.put("emptyMethod", m.getName());
            } catch (ReflectiveOperationException | RuntimeException e) {
                diag.put("error@" + m.getName(), String.valueOf(e));
            }
        }
        // 静态字段兜底：注册表常以 public static final 字段暴露
        for (Field f : c.getFields()) {
            if (!Modifier.isStatic(f.getModifiers())) continue;
            Class<?> ft = f.getType();
            if (!Iterable.class.isAssignableFrom(ft) && !Map.class.isAssignableFrom(ft) && !ft.isArray()) continue;
            try {
                Set<String> ids = extractIds(f.get(null));
                if (!ids.isEmpty()) {
                    diag.put("field", f.getName());
                    diag.put("count", ids.size());
                    return new Snapshot(ids, c.getName() + "." + f.getName(), diag);
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                diag.put("error@" + f.getName(), String.valueOf(e));
            }
        }
        diag.put("reason", "no non-empty iterable/map/collection/array member");
        return new Snapshot(Collections.emptySet(), c.getName(), diag);
    }

    /**
     * 按"持有类 + 静态字段名"精确枚举多个注册表的 ID。
     *
     * 与 {@link #enumerate} 的模糊发现不同，这里要求调用方给出字段名（ITEM / BLOCK / FLUID /
     * ENTITY_TYPE / DATA_COMPONENT_TYPE），因为 1.21 的 Yarn 与 26.x 的 official 都把这些注册表
     * 挂成同名字段；字段名不是映射名，属于稳定的协议层约定，不是手工映射推断。
     * 返回 key 为字段名小写（item / block / fluid / entity_type / data_component_type），
     * value 为该注册表内元素的 ID 集合；任一字段缺失/不可读就记入 diagnostics，不放伪数据。
     */
    public static Map<String, Set<String>> enumerateFields(String[] holderCandidates, String[] fieldNames) {
        Map<String, Set<String>> byKind = new LinkedHashMap<>();
        Map<String, Object> diag = FIELD_DIAGNOSTICS;
        synchronized (FIELD_DIAGNOSTICS) {
            FIELD_DIAGNOSTICS.clear();
            diag.put("fields", List.of(fieldNames == null ? new String[0] : fieldNames));
        }
        if (holderCandidates == null || fieldNames == null) return byKind;
        Class<?> holder = ReflectNames.findClass(holderCandidates);
        if (holder == null) {
            synchronized (FIELD_DIAGNOSTICS) {
                FIELD_DIAGNOSTICS.put("reason", "no holder class resolved");
            }
            return byKind;
        }
        synchronized (FIELD_DIAGNOSTICS) {
            FIELD_DIAGNOSTICS.put("holder", holder.getName());
        }
        for (String field : fieldNames) {
            if (field == null || field.isEmpty()) continue;
            Class<?> c = holder;
            java.lang.reflect.Field f = null;
            while (c != null && f == null) {
                try {
                    f = c.getDeclaredField(field);
                } catch (NoSuchFieldException e) {
                    c = c.getSuperclass();
                }
            }
            if (f == null || !Modifier.isStatic(f.getModifiers())) {
                synchronized (FIELD_DIAGNOSTICS) {
                    FIELD_DIAGNOSTICS.put("missing@" + field, "no static field");
                }
                continue;
            }
            Object reg;
            try {
                reg = f.get(null);
            } catch (ReflectiveOperationException | RuntimeException e) {
                synchronized (FIELD_DIAGNOSTICS) {
                    FIELD_DIAGNOSTICS.put("error@" + field, String.valueOf(e));
                }
                continue;
            }
            Set<String> ids = registryIdsOf(reg);
            byKind.put(field.toLowerCase(java.util.Locale.ROOT), ids);
            synchronized (FIELD_DIAGNOSTICS) {
                FIELD_DIAGNOSTICS.put("count@" + field, ids.size());
            }
        }
        return byKind;
    }

    private static final Map<String, Object> FIELD_DIAGNOSTICS = new LinkedHashMap<>();

    /** 最近一次 enumerateFields 的诊断（字段名/持有类/各字段命中数/失败原因）。 */
    public static Map<String, Object> fieldDiagnostics() {
        synchronized (FIELD_DIAGNOSTICS) {
            return new LinkedHashMap<>(FIELD_DIAGNOSTICS);
        }
    }

    /** 从注册表对象里枚举元素 ID：先试常见无参集合方法，再退回 extractIds(注册表本身)。 */
    private static Set<String> registryIdsOf(Object reg) {
        if (reg == null) return Set.of();
        Set<String> ids = new LinkedHashSet<>();
        for (String n : new String[]{"keySet", "getIds", "getEntries", "stream", "values", "iterator"}) {
            Method m = firstNoArg(reg.getClass(), n);
            if (m == null || m.getReturnType() == void.class) continue;
            try {
                Object v = m.invoke(reg);
                Set<String> got = extractIds(v);
                if (!got.isEmpty()) {
                    ids.addAll(got);
                    break;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个方法
            }
        }
        if (ids.isEmpty()) {
            // 注册表本身可能是 Iterable<Map.Entry<K,V>>，extractIds 会逐元素取 identifier。
            ids.addAll(extractIds(reg));
        }
        return ids;
    }

    /** 尝试拿到类的静态自引用（单例注册表），拿不到返回 null。 */
    private static Object findStaticSelf(Class<?> c) {
        for (Field f : c.getFields()) {
            if (Modifier.isStatic(f.getModifiers()) && f.getType().isAssignableFrom(c)) {
                try {
                    Object v = f.get(null);
                    if (v != null) return v;
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // 换下一个字段
                }
            }
        }
        return null;
    }

    /** 从 Iterable / Map / 数组里提取字符串 ID，元素为复杂对象时再反射取 identifier。 */
    public static Set<String> extractIds(Object raw) {
        Set<String> out = new LinkedHashSet<>();
        if (raw == null) return out;
        Iterable<?> it = toIterable(raw);
        if (it == null) return out;
        for (Object e : it) {
            String id = identifierOf(e);
            if (id != null && !id.isEmpty()) out.add(id);
        }
        return out;
    }

    private static Iterable<?> toIterable(Object raw) {
        if (raw instanceof Map<?, ?> m) return m.keySet();
        if (raw instanceof Iterable<?> i) return i;
        if (raw instanceof Collection<?> c) return c;
        if (raw.getClass().isArray()) {
            List<Object> list = new ArrayList<>();
            int n = Array.getLength(raw);
            for (int i = 0; i < n; i++) list.add(Array.get(raw, i));
            return list;
        }
        return null;
    }

    /** 元素可能是 Identifier 对象、字符串、或持 identifier/id/key 字段的包装对象。 */
    public static String identifierOf(Object e) {
        if (e == null) return null;
        if (e instanceof CharSequence cs) return cs.toString();
        Class<?> c = e.getClass();
        // 不可用 Object.toString()：任意对象都会返回 "pkg.Class@hash" 形式的伪 ID。
        for (String n : new String[]{"asString", "getNamespace", "getValue", "getPath", "getAsString"}) {
            Method m = firstNoArg(c, n);
            if (m == null || m.getReturnType() == void.class) continue;
            try {
                Object v = m.invoke(e);
                if (v instanceof CharSequence s) return s.toString();
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个方法
            }
        }
        for (String n : new String[]{"identifier", "id", "key", "value", "path", "name"}) {
            Field f = findField(c, n);
            if (f == null) continue;
            try {
                Object v = f.get(e);
                if (v instanceof CharSequence s) return s.toString();
                if (v != null) return identifierOf(v);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个字段
            }
        }
        return null;
    }

    private static Method firstNoArg(Class<?> c, String name) {
        try {
            return c.getMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Field findField(Class<?> c, String name) {
        try {
            return c.getField(name);
        } catch (NoSuchFieldException e) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e2) {
                return null;
            }
        }
    }
}
