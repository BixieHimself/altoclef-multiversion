package adris.altoclef.universal.probe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 运行期配方探测：从客户端实际持有的配方容器里读取配方 ID 与原料集合，
 * 不写死任何配方，也不假设 1.21 的 Yarn 名或 26.x 的 official 名。
 *
 * 用户口径的分工：
 *  - vanilla 下发包（1.21.2+ 只有配方书条目与切石机集合，无配方本体/ID）；
 *  - fabric:recipe_sync（1.21.10+，服务端有对应 mod 时下发完整且 ID 可信的配方）；
 *  - 本类只做"本地容器兜底"：连接建立后把客户端已有的配方容器反射枚举出来，
 *    让离线保底 JSON 与在线数据能在同一个 generation 水位下覆盖合并。
 *
 * 容器由分片按运行时类名传入（candidates），本类不持有任何 net.minecraft 编译期引用。
 */
public final class RecipeProbe {

    /** 一条从运行期抽出的配方摘要；ingredients 只保留 ID 字符串，不含对象引用。 */
    public static final class Entry {
        public final String id;
        public final Set<String> ingredients;
        public final String group;

        Entry(String id, Set<String> ingredients, String group) {
            this.id = id;
            this.ingredients = Collections.unmodifiableSet(new LinkedHashSet<>(ingredients));
            this.group = group == null ? "" : group;
        }

        @Override
        public String toString() {
            return id + "(" + ingredients.size() + " ingredients, group=" + group + ")";
        }
    }

    public static final class Result {
        public final List<Entry> entries;
        public final boolean trustedIds;
        public final String source;
        public final Map<String, Object> diagnostics;

        Result(List<Entry> entries, boolean trustedIds, String source, Map<String, Object> diagnostics) {
            this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
            this.trustedIds = trustedIds;
            this.source = source;
            this.diagnostics = Collections.unmodifiableMap(new LinkedHashMap<>(diagnostics));
        }
    }

    private RecipeProbe() {
    }

    /**
     * 枚举一个"配方容器/管理器"实例。holder 为 null 时尝试类上的静态单例字段。
     * trustedIds 由调用方按来源决定（fabric:recipe_sync 为 true，本地容器兜底为 false）。
     */
    public static Result read(Object holder, boolean trustedIds, String... candidates) {
        Map<String, Object> diag = new LinkedHashMap<>();
        List<Entry> out = new ArrayList<>();
        if (candidates.length > 0) {
            Class<?> c = ReflectNames.findClass(candidates);
            diag.put("owner", c == null ? "none" : c.getName());
            if (c != null && holder == null) holder = staticSelf(c);
        }
        if (holder == null) {
            diag.put("reason", "no container instance");
            return new Result(out, false, "none", diag);
        }
        diag.put("holder", holder.getClass().getName());

        Object raw = firstCollectionMember(holder, diag);
        if (raw == null) {
            diag.put("reason", "no collection/map member on container");
            return new Result(out, false, holder.getClass().getName(), diag);
        }
        Iterable<?> it = toIterable(raw);
        Set<String> seen = new LinkedHashSet<>();
        for (Object recipe : it == null ? Collections.emptyList() : it) {
            String id = RegistryProbe.identifierOf(recipe);
            if (id == null || id.isEmpty() || !seen.add(id)) continue;
            Set<String> ingredients = ingredientsOf(recipe);
            String group = stringMember(recipe, "getGroup", "group");
            out.add(new Entry(id, ingredients, group));
        }
        diag.put("count", out.size());
        return new Result(out, trustedIds, holder.getClass().getName(), diag);
    }

    /**
     * 从客户端单例出发，按稳定的方法名定位"持有配方集合"的对象。
     *
     * 客户端入口类名在 1.21 的 Yarn 与 26.x 的 official 之间不同（MinecraftClient / Minecraft），
     * 因此由分片按运行时传入候选；方法名候选是协议级惯例，不是手工映射表。
     * 只做只读探测：找不到就返回 null，调用方按空结果记录诊断，绝不伪造容器。
     */
    public static Object resolveHolder(String[] clientCandidates) {
        if (clientCandidates == null || clientCandidates.length == 0) return null;
        Class<?> cc = ReflectNames.findClass(clientCandidates);
        if (cc == null) return null;
        Object client = null;
        for (String n : new String[]{"getInstance", "getMinecraft", "instance"}) {
            try {
                java.lang.reflect.Method m = cc.getMethod(n);
                if (java.lang.reflect.Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 0) {
                    client = m.invoke(null);
                    if (client != null) break;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个入口
            }
        }
        if (client == null) return null;
        for (Object base : new Object[]{client, firstHop(client)}) {
            if (base == null) continue;
            for (String n : new String[]{"getRecipeManager", "getRecipeBook", "getRecipes",
                    "getConnection", "getNetworkHandler", "getPacketListener", "getLevel", "getWorld"}) {
                try {
                    java.lang.reflect.Method m = base.getClass().getMethod(n);
                    if (m.getParameterCount() != 0 || m.getReturnType() == void.class) continue;
                    Object v = m.invoke(base);
                    if (v != null && firstCollectionMember(v, new LinkedHashMap<>()) != null) {
                        return v;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // 换下一个方法
                }
            }
        }
        return null;
    }

    /** 客户端 -> 世界/连接 的一跳（有些版本配方管理器挂在 world 或 connection 上）。 */
    private static Object firstHop(Object client) {
        for (String n : new String[]{"getWorld", "getLevel", "getConnection"}) {
            try {
                java.lang.reflect.Method m = client.getClass().getMethod(n);
                Object v = m.invoke(client);
                if (v != null) return v;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个方法
            }
        }
        return null;
    }

    private static Object firstCollectionMember(Object holder, Map<String, Object> diag) {
        Class<?> c = holder.getClass();
        for (Method m : c.getMethods()) {
            if (m.getParameterCount() != 0 || m.getReturnType() == void.class) continue;
            Class<?> rt = m.getReturnType();
            if (!Map.class.isAssignableFrom(rt) && !Iterable.class.isAssignableFrom(rt)
                    && !rt.isArray() && !CollectionMemberName(m.getName())) continue;
            try {
                Object v = m.invoke(holder);
                if (v != null && (v instanceof Map || v instanceof Iterable || v.getClass().isArray())) {
                    diag.put("method", m.getName());
                    return v;
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                diag.put("error@" + m.getName(), String.valueOf(e));
            }
        }
        for (Field f : c.getFields()) {
            if (!Modifier.isStatic(f.getModifiers())) continue;
            Class<?> ft = f.getType();
            if (!Map.class.isAssignableFrom(ft) && !Iterable.class.isAssignableFrom(ft)) continue;
            try {
                Object v = f.get(null);
                if (v != null) {
                    diag.put("field", f.getName());
                    return v;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个字段
            }
        }
        return null;
    }

    private static boolean CollectionMemberName(String n) {
        String low = n.toLowerCase(java.util.Locale.ROOT);
        return low.contains("recipe") || low.contains("collection") || low.contains("entries")
                || low.equals("values") || low.equals("getall");
    }

    private static Iterable<?> toIterable(Object raw) {
        if (raw instanceof Map<?, ?> m) return m.values();
        if (raw instanceof Iterable<?> i) return i;
        if (raw.getClass().isArray()) {
            List<Object> list = new ArrayList<>();
            for (int i = 0; i < java.lang.reflect.Array.getLength(raw); i++) {
                list.add(java.lang.reflect.Array.get(raw, i));
            }
            return list;
        }
        return null;
    }

    private static Set<String> ingredientsOf(Object recipe) {
        Set<String> out = new LinkedHashSet<>();
        if (recipe == null) return out;
        for (String n : new String[]{"getIngredients", "ingredients", "getInputs", "inputs"}) {
            try {
                Method m = recipe.getClass().getMethod(n);
                Object v = m.invoke(recipe);
                for (String id : RegistryProbe.extractIds(v)) {
                    if (!id.isEmpty()) out.add(id);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个候选
            }
        }
        return out;
    }

    private static String stringMember(Object o, String method, String field) {
        try {
            Method m = o.getClass().getMethod(method);
            Object v = m.invoke(o);
            if (v instanceof CharSequence s) return s.toString();
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // 落到字段
        }
        try {
            Field f = o.getClass().getDeclaredField(field);
            Object v = f.get(o);
            if (v instanceof CharSequence s) return s.toString();
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // 无 group 信息
        }
        return "";
    }

    private static Object staticSelf(Class<?> c) {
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
}
