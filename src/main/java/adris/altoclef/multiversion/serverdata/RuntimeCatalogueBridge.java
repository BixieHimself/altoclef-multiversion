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

    /** 最近一次采集所用的候选，供 JOIN/重连后无参重采（进服后注册表与配方容器才完整）。 */
    private static volatile String[] lastRegistryHolders;
    private static volatile String[] lastRecipeContainers;
    private static volatile String[] lastClientCandidates;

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
                    String[].class, String[].class, String[].class, String[].class);
            Object raw = m.invoke(null, null, trustedIds,
                    registryHolders == null ? new String[0] : registryHolders,
                    REGISTRY_FIELDS,
                    recipeContainers == null ? new String[0] : recipeContainers,
                    clientCandidates == null ? new String[0] : clientCandidates);
            if (!(raw instanceof Map<?, ?> map)) {
                diag.put("error", "壳返回非 Map: " + (raw == null ? "null" : raw.getClass().getName()));
                return diag;
            }
            Map<String, Object> catalog = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : map.entrySet()) {
                if (e.getKey() instanceof String k) catalog.put(k, e.getValue());
            }
            ServerDataEvents.runtimeCatalogueArrived(catalog);
            Object ids = catalog.get("idsByKind");
            Object recipes = catalog.get("recipes");
            diag.put("kinds", ids instanceof Map<?, ?> mm ? mm.size() : 0);
            diag.put("recipes", recipes instanceof java.util.List<?> l ? l.size() : 0);
            diag.put("registryDiagnostics", catalog.get("registryDiagnostics"));
            diag.put("recipeDiagnostics", catalog.get("recipeDiagnostics"));
            return diag;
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
