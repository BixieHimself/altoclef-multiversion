package adris.altoclef.multiversion.serverdata;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/*
 * 分片侧 ↔ 通用壳运行期目录桥。
 *
 * 用户口径：方块、物品、配方都不写死，直接从运行时读。壳侧用纯 JDK 反射从实际加载的类里
 * 枚举注册表 ID 与配方容器；本类通过反射调用壳的 UniversalEntrypoint.catalogSnapshot，把结果
 * 交回 ServerDataEvents.runtimeCatalogueArrived 合并进快照。
 *
 * 依赖边界：分片不依赖 universal.** 编译期类型（壳由 AdapterClassLoader parent-first 提供），
 * 因此这里只有字符串类名 + 标准 JDK 类型；返回的是 java.util.Map/List/Set/字符串，可安全跨
 * ClassLoader 传递。任何失败都记日志并保留上一代，绝不阻断启动、绝不写伪造数据。
 *
 * preprocessor：源码 = mainProject 1.21.4，不使用条件宏，十节点同一份语义；版本相关的类名
 * 候选由调用方（AdapterBase）按宏分支构造后传入。
 */
public final class RuntimeCatalogueBridge {

    private static final String SHELL_ENTRYPOINT = "adris.altoclef.universal.UniversalEntrypoint";

    private static final String[] REGISTRY_FIELDS = {
            "ITEM", "BLOCK", "FLUID", "ENTITY_TYPE", "DATA_COMPONENT_TYPE"
    };

    /** 标签容器访问方法名候选，与壳侧 TagProbe 的逐候选发现一致。 */
    private static final String[] TAG_ACCESSORS = {
            "getTags", "tags", "getTagMap", "getEntries", "getTagKeys",
            "streamTags", "getTagEntries", "getBindings"
    };

    /** 最近一次采集所用的候选，供 JOIN/重连后无参重采（进服后注册表与配方容器才完整）。 */
    private static volatile String[] lastRegistryHolders;
    private static volatile String[] lastRecipeContainers;
    private static volatile String[] lastClientCandidates;
    /** 最近一次采集的结构化诊断，供 @shelldiag / @catalog diag 直接读取（不触发新采集）。 */
    private static volatile Map<String, Object> lastDiagnostics = Map.of();

    private RuntimeCatalogueBridge() {
    }

    /** 稳定字段名（跨映射域一致），供诊断输出。 */
    public static String[] registryFields() {
        return REGISTRY_FIELDS.clone();
    }

    /**
     * 一次性采集并回灌。
     *
     * @param registryHolders   注册表持有类候选（Yarn: Registries；official: BuiltInRegistries）
     * @param recipeContainers  配方容器类候选（可为空数组，此时只靠 clientCandidates 自动定位）
     * @param clientCandidates  客户端单例类候选（MinecraftClient / Minecraft）
     * @param trustedIds        调用方是否确认 ID 可信；本地容器兜底恒传 false
     * @return 壳返回的诊断摘要（采集失败时含 "error" 键），供日志/诊断命令使用
     */
    public static Map<String, Object> captureAndPublish(String[] registryHolders,
                                                        String[] recipeContainers,
                                                        String[] clientCandidates,
                                                        boolean trustedIds) {
        lastRegistryHolders = registryHolders == null ? new String[0] : registryHolders.clone();
        lastRecipeContainers = recipeContainers == null ? new String[0] : recipeContainers.clone();
        lastClientCandidates = clientCandidates == null ? new String[0] : clientCandidates.clone();
        Map<String, Object> diag = new LinkedHashMap<>();
        try {
            Class<?> entry = Class.forName(SHELL_ENTRYPOINT, true,
                    RuntimeCatalogueBridge.class.getClassLoader());
            Method m = entry.getMethod("catalogSnapshot",
                    Object.class, boolean.class,
                    String[].class, String[].class, String[].class, String[].class, String[].class);
            Object raw = m.invoke(null, null, trustedIds,
                    registryHolders == null ? new String[0] : registryHolders,
                    REGISTRY_FIELDS,
                    recipeContainers == null ? new String[0] : recipeContainers,
                    clientCandidates == null ? new String[0] : clientCandidates,
                    TAG_ACCESSORS);
            if (!(raw instanceof Map<?, ?> map)) {
                diag.put("error", "壳返回非 Map: " + (raw == null ? "null" : raw.getClass().getName()));
                return diag;
            }
            Map<String, Object> catalog = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : map.entrySet()) {
                if (e.getKey() instanceof String k) catalog.put(k, e.getValue());
            }
            ServerDataEvents.runtimeCatalogueArrived(catalog);

            // 标签：JOIN 之前由 ServerDataEvents.tagsArrived 缓存为 pendingTags，joined() 重放；
            // JOIN 之后直接 publishTags 并触发 TAGS_UPDATED。不写死任何标签 ID。
            Object rawTags = catalog.get("tagsByKind");
            if (rawTags instanceof Map<?, ?> kinds) {
                Map<String, Map<String, java.util.List<String>>> typed = new LinkedHashMap<>();
                for (Map.Entry<?, ?> e : kinds.entrySet()) {
                    if (!(e.getKey() instanceof String kind)
                            || !(e.getValue() instanceof Map<?, ?> tags)) continue;
                    Map<String, java.util.List<String>> inner = new LinkedHashMap<>();
                    for (Map.Entry<?, ?> t : tags.entrySet()) {
                        if (!(t.getKey() instanceof String tag)
                                || !(t.getValue() instanceof java.util.Collection<?> members)) continue;
                        java.util.List<String> ids = new java.util.ArrayList<>();
                        for (Object v : members) {
                            if (v instanceof CharSequence s && !s.isEmpty()) ids.add(s.toString());
                        }
                        inner.put(tag, ids);
                    }
                    typed.put(kind, inner);
                }
                ServerDataEvents.tagsArrived(typed);
                diag.put("tagKinds", typed.size());
            }

            // 服务端专有物品：运行时求差集得到，替代物取同标签内本地存在的成员。
            Object rawIds = catalog.get("serverItemIds");
            Object rawFallback = catalog.get("itemFallback");
            java.util.Set<String> serverIds = new java.util.LinkedHashSet<>();
            if (rawIds instanceof java.util.Collection<?> col) {
                for (Object o : col) {
                    if (o instanceof CharSequence s && !s.isEmpty()) serverIds.add(s.toString());
                }
            }
            Map<String, String> fallback = new LinkedHashMap<>();
            if (rawFallback instanceof Map<?, ?> fm) {
                for (Map.Entry<?, ?> e : fm.entrySet()) {
                    if (e.getKey() instanceof CharSequence k && e.getValue() instanceof CharSequence v) {
                        fallback.put(k.toString(), v.toString());
                    }
                }
            }
            if (!serverIds.isEmpty() || !fallback.isEmpty()) {
                ServerDataEvents.serverItemsArrived(serverIds, fallback);
            }
            diag.put("serverItemIds", serverIds.size());
            diag.put("itemFallback", fallback.size());

            Object ids = catalog.get("idsByKind");
            Object recipes = catalog.get("recipes");
            diag.put("kinds", ids instanceof Map<?, ?> mm ? mm.size() : 0);
            diag.put("recipes", recipes instanceof java.util.List<?> l ? l.size() : 0);
            diag.put("registryDiagnostics", catalog.get("registryDiagnostics"));
            diag.put("tagDiagnostics", catalog.get("tagDiagnostics"));
            diag.put("recipeDiagnostics", catalog.get("recipeDiagnostics"));
            lastDiagnostics = java.util.Collections.unmodifiableMap(new LinkedHashMap<>(diag));
            return lastDiagnostics;
        } catch (ClassNotFoundException e) {
            diag.put("error", "壳入口不可用（非通用壳启动？）: " + e);
        } catch (NoSuchMethodException e) {
            diag.put("error", "壳 catalogSnapshot 签名不匹配: " + e);
        } catch (Throwable t) {
            diag.put("error", "运行期目录采集失败: " + t);
        }
        System.err.println("[serverdata][runtime-catalogue] " + diag);
        return diag;
    }

    /** 最近一次采集诊断（kinds / recipes / tagKinds / serverItemIds / 三份子诊断）。 */
    public static Map<String, Object> lastDiagnostics() {
        return lastDiagnostics;
    }

    /**
     * JOIN / 重连后重采：用最近一次 captureAndPublish 的候选再跑一遍。
     * 进服后客户端才持有服务端同步的完整注册表与配方容器，启动期那一次只是启动态快照。
     * 尚未采集过（lastRegistryHolders == null）时直接返回空诊断，不猜测候选。
     */
    public static Map<String, Object> recapture() {
        String[] holders = lastRegistryHolders;
        if (holders == null) {
            return Map.of("skipped", "尚无采集候选");
        }
        return captureAndPublish(holders, lastRecipeContainers, lastClientCandidates, false);
    }
}
