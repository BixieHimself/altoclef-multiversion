package adris.altoclef.universal.probe;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 运行期标签探测：从客户端实际持有的注册表里重建「标签 ID -> 成员 ID」。
 *
 * 用户口径：标签由服务端同步后重建，不写死任何方块/物品/标签 ID，也不假设 1.21 的 Yarn 名
 * 或 26.x 的 official 名。本类只按调用方给出的稳定字段名（ITEM/BLOCK/FLUID/ENTITY_TYPE）
 * 与方法名候选，在运行时反射发现容器；找不到的部分如实记入 diagnostics，绝不伪造标签。
 *
 * 纯 JDK，零 net.minecraft 编译期引用，因此可作为通用壳的一部分被所有节点复用。
 * 返回结构直接对齐 ServerDataEvents.tagsArrived 的入参：
 *   key = "block" / "item" / "fluid" / "entity_type"
 *   value = 「带 # 的标签 ID -> 成员 ID（不带 #）」
 */
public final class TagProbe {

    /** 稳定字段名（跨映射域一致，属协议层约定，不是手工映射推断）。 */
    public static final String[] DEFAULT_REGISTRY_FIELDS = {
            "ITEM", "BLOCK", "FLUID", "ENTITY_TYPE"
    };

    /** 标签容器访问方法名候选；各版本差异由逐个尝试吸收，不做版本分支硬编码。 */
    public static final String[] DEFAULT_TAG_ACCESSORS = {
            "getTags", "tags", "getTagMap", "getEntries", "getTagKeys",
            "streamTags", "getTagEntries", "getBindings"
    };

    /** 客户端 -> 注册表持有者的方法名候选。 */
    private static final String[] CLIENT_ACCESSORS = {
            "getRegistryManager", "getRegistries", "getDynamicRegistries",
            "getRegistryAccess", "getWorld", "getLevel"
    };

    /** 持有者 -> 注册表对象的方法名候选（字段取不到时的退化路径）。 */
    private static final String[] HOLDER_ACCESSORS = {
            "registryOrThrow", "getRegistry", "get", "registry", "getOrThrow"
    };

    public static final class Result {
        public final Map<String, Map<String, List<String>>> tagsByKind;
        public final Map<String, Object> diagnostics;

        Result(Map<String, Map<String, List<String>>> tagsByKind, Map<String, Object> diagnostics) {
            Map<String, Map<String, List<String>>> copy = new LinkedHashMap<>();
            for (Map.Entry<String, Map<String, List<String>>> e : tagsByKind.entrySet()) {
                Map<String, List<String>> inner = new LinkedHashMap<>();
                for (Map.Entry<String, List<String>> t : e.getValue().entrySet()) {
                    inner.put(t.getKey(), List.copyOf(t.getValue()));
                }
                copy.put(e.getKey(), Collections.unmodifiableMap(inner));
            }
            this.tagsByKind = Collections.unmodifiableMap(copy);
            this.diagnostics = Collections.unmodifiableMap(new LinkedHashMap<>(diagnostics));
        }

        public boolean isEmpty() {
            return tagsByKind.values().stream().allMatch(Map::isEmpty);
        }

        @Override
        public String toString() {
            int tags = 0;
            for (Map<String, List<String>> m : tagsByKind.values()) tags += m.size();
            return "TagProbe.Result{tags=" + tags + ", kinds=" + tagsByKind.keySet()
                    + ", diag=" + diagnostics + '}';
        }
    }

    private TagProbe() {
    }

    /**
     * 主入口：优先从注册表持有类的静态字段取注册表对象，失败再从客户端单例逐级找持有者。
     *
     * @param holderCandidates 注册表持有类候选（Yarn: Registries；official: BuiltInRegistries）
     * @param clientCandidates 客户端单例类候选（MinecraftClient / Minecraft）
     * @param registryFields   注册表字段名（默认 ITEM/BLOCK/FLUID/ENTITY_TYPE）
     * @param tagAccessors     标签容器访问方法名候选
     */
    public static Result enumerate(String[] holderCandidates, String[] clientCandidates,
                                   String[] registryFields, String[] tagAccessors) {
        Map<String, Object> diag = new LinkedHashMap<>();
        String[] fields = registryFields == null || registryFields.length == 0
                ? DEFAULT_REGISTRY_FIELDS : registryFields;
        String[] accessors = tagAccessors == null || tagAccessors.length == 0
                ? DEFAULT_TAG_ACCESSORS : tagAccessors;
        diag.put("fields", List.of(fields));
        diag.put("accessors", List.of(accessors));

        Map<String, Object> registries = new LinkedHashMap<>();
        Class<?> holder = holderCandidates == null ? null : ReflectNames.findClass(holderCandidates);
        if (holder != null) {
            diag.put("holder", holder.getName());
            for (String f : fields) {
                Object reg = staticField(holder, f);
                if (reg != null) registries.put(kindOf(f), reg);
            }
        } else {
            diag.put("holder", "none");
        }

        if (registries.isEmpty()) {
            Object client = clientSingleton(clientCandidates, diag);
            if (client != null) {
                for (String n : CLIENT_ACCESSORS) {
                    Object mgr = noArg(client, n);
                    if (mgr == null) continue;
                    diag.putIfAbsent("clientAccessor", n);
                    for (String f : fields) {
                        Object reg = registryFromHolder(mgr, f);
                        if (reg != null) registries.put(kindOf(f), reg);
                    }
                    if (!registries.isEmpty()) break;
                    // 有些形态下持有者本身就是标签容器集合，直接试一次
                    Map<String, List<String>> direct = tagsFrom(mgr, accessors, diag);
                    if (!direct.isEmpty()) {
                        registries.put("item", mgr);
                        diag.put("directHolder", true);
                    }
                }
            }
        }
        diag.put("registries", new ArrayList<>(registries.keySet()));

        Map<String, Map<String, List<String>>> byKind = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : registries.entrySet()) {
            Map<String, List<String>> tags = tagsFrom(e.getValue(), accessors, diag);
            byKind.put(e.getKey(), tags);
            diag.put("count@" + e.getKey(), tags.size());
        }
        if (byKind.isEmpty()) {
            diag.put("reason", "no tag container discovered");
        }
        return new Result(byKind, diag);
    }

    /** 字段名 -> ServerDataEvents 约定的 kind（小写；跨映射域稳定）。 */
    private static String kindOf(String field) {
        String f = field.toLowerCase(Locale.ROOT);
        if (f.contains("entity")) return "entity_type";
        if (f.contains("fluid")) return "fluid";
        if (f.contains("block")) return "block";
        return "item";
    }

    private static Object staticField(Class<?> owner, String name) {
        Class<?> c = owner;
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                if (Modifier.isStatic(f.getModifiers())) {
                    Object v = f.get(null);
                    if (v != null) return v;
                }
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
                continue;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                return null;
            }
            break;
        }
        return null;
    }

    private static Object clientSingleton(String[] candidates, Map<String, Object> diag) {
        if (candidates == null || candidates.length == 0) return null;
        Class<?> c = ReflectNames.findClass(candidates);
        if (c == null) {
            diag.put("client", "none");
            return null;
        }
        diag.put("client", c.getName());
        for (String n : new String[]{"getInstance", "getMinecraft", "instance"}) {
            try {
                Method m = c.getMethod(n);
                if (Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 0) {
                    Object v = m.invoke(null);
                    if (v != null) return v;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个入口
            }
        }
        return null;
    }

    /** 从注册表持有者按字段名/方法名取注册表对象。 */
    private static Object registryFromHolder(Object holder, String field) {
        Object v = staticField(holder.getClass(), field);
        if (v != null) return v;
        Class<?> c = holder.getClass();
        for (Method m : c.getMethods()) {
            if (m.getParameterCount() != 1 || m.getReturnType() == void.class) continue;
            if (!java.util.Set.of(HOLDER_ACCESSORS).contains(m.getName())) continue;
            // 参数是 registry key 类型，无法凭字符串构造时就跳过；这里只尝试单 String 参数。
            if (m.getParameterTypes()[0] != String.class) continue;
            try {
                Object got = m.invoke(holder, field);
                if (got != null) return got;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // 换下一个方法
            }
        }
        return null;
    }

    /**
     * 从注册表/持有者对象里提取「带 # 的标签 ID -> 成员 ID」。
     * 按方法名候选调无参方法，拿 Map / Iterable / 数组，再逐项解析。
     */
    private static Map<String, List<String>> tagsFrom(Object target, String[] accessors,
                                                     Map<String, Object> diag) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        if (target == null) return out;
        Class<?> c = target.getClass();
        for (String name : accessors) {
            Method m = noArgMethod(c, name);
            if (m == null || m.getReturnType() == void.class) continue;
            Object raw;
            try {
                raw = m.invoke(target);
            } catch (ReflectiveOperationException | RuntimeException e) {
                diag.put("error@" + name, String.valueOf(e));
                continue;
            }
            if (raw == null) continue;
            Map<String, List<String>> got = parseTags(raw);
            if (!got.isEmpty()) {
                out.putAll(got);
                diag.put("usedAccessor@" + c.getSimpleName(), name);
                break;
            }
        }
        if (out.isEmpty()) {
            // 对象本身可能是 Map/Iterable 形态的标签容器
            out.putAll(parseTags(target));
        }
        return out;
    }

    /** 把 Map / Iterable / 数组解析为 tagId -> 成员列表。 */
    private static Map<String, List<String>> parseTags(Object raw) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        if (raw instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                String id = tagIdOf(e.getKey());
                if (id == null) continue;
                out.put(id, membersOf(e.getValue()));
            }
            return out;
        }
        Iterable<?> it = asIterable(raw);
        if (it == null) return out;
        for (Object e : it) {
            String id = tagIdOf(e);
            if (id == null) continue;
            Object members = e;
            for (String n : new String[]{"getValues", "values", "getEntries", "getElements", "members"}) {
                Method m = noArgMethod(e.getClass(), n);
                if (m == null) continue;
                try {
                    Object v = m.invoke(e);
                    if (v != null) { members = v; break; }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // 换下一个方法
                }
            }
            out.put(id, membersOf(members == e ? null : members));
        }
        return out;
    }

    /** 标签 ID 一律带 # 前缀并补命名空间；无法识别为 ID 的元素返回 null（不伪造）。 */
    private static String tagIdOf(Object o) {
        String id = RegistryProbe.identifierOf(o);
        if (id == null || id.isEmpty()) return null;
        // identifierOf 不返回 Object.toString() 的伪 ID，故这里可放心使用
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        return "#" + body;
    }

    /** 成员集合只保留可识别的 ID 字符串，不带 # 前缀。 */
    private static List<String> membersOf(Object raw) {
        Set<String> ids = new LinkedHashSet<>();
        if (raw == null) return List.of();
        Iterable<?> it = asIterable(raw);
        if (it != null) {
            for (Object o : it) {
                String id = RegistryProbe.identifierOf(o);
                if (id == null || id.isEmpty()) continue;
                if (id.startsWith("#")) id = id.substring(1);
                if (!id.contains(":")) id = "minecraft:" + id;
                ids.add(id);
            }
        }
        return new ArrayList<>(ids);
    }

    private static Iterable<?> asIterable(Object raw) {
        if (raw instanceof Map<?, ?> m) return m.values();
        if (raw instanceof Iterable<?> i) return i;
        if (raw.getClass().isArray()) {
            List<Object> list = new ArrayList<>();
            for (int i = 0; i < Array.getLength(raw); i++) list.add(Array.get(raw, i));
            return list;
        }
        return null;
    }

    private static Method noArgMethod(Class<?> c, String name) {
        try {
            return c.getMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Object noArg(Object target, String name) {
        Method m = noArgMethod(target.getClass(), name);
        if (m == null || m.getReturnType() == void.class) return null;
        try {
            return m.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
