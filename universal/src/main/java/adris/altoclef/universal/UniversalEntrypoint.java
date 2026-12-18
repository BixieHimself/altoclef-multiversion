package adris.altoclef.universal;

import net.fabricmc.api.ModInitializer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import adris.altoclef.universal.facade.FacadeRegistry;
import adris.altoclef.universal.probe.RecipeProbe;
import adris.altoclef.universal.probe.ReflectNames;
import adris.altoclef.universal.probe.RegistryProbe;
import adris.altoclef.universal.probe.TagProbe;

/**
 * 通用壳入口（fabric.mod.json entrypoints.main 指向本类）。
 *
 * 真实 implements ModInitializer：Fabric Loader 的 main entrypoint 会按 ModInitializer 类型适配，
 * 只提供同签名方法（duck-typing）在实机会被入口点容器拒绝。fabric-loader 由
 * universal/build.gradle.kts 的 compileOnly 提供，壳 jar 不打包它，也不参与 remap；
 * 0.15.11 ~ 0.19.5 各档位该接口名稳定。
 *
 * 启动链（任一步失败都抛异常终止，绝不静默降级、绝不加载第二个分片）：
 *   FabricLoader -> minecraft 版本串 -> RuntimeVersion.detect()（节点/族/Java）
 *     -> AdapterManifest.loadDefault() + requireCompatible()
 *     -> AdapterLoader.load(gameDir, rv, manifest)
 *     -> handle.initialize()（反射宽松匹配：onInitialize() -> onInitialize(Object) -> onInitialize(RuntimeVersion)）
 */
public final class UniversalEntrypoint implements ModInitializer {

    public UniversalEntrypoint() {
    }

    /** Fabric 调用的入口（ModInitializer#onInitialize）。 */
    @Override
    public void onInitialize() {
        RuntimeVersion rv;
        try {
            rv = RuntimeVersion.detect();
        } catch (RuntimeException e) {
            throw bootFailure("步骤 1/4 版本探测失败", e);
        }
        System.out.println("[AltoClef][shell] " + rv);
        if (rv.reusedNeighbor()) {
            // 明确告知「复用邻近产物」，不静默
            System.err.println("[AltoClef][shell] 警告：" + rv.note());
        }
        checkRuntimeJava(rv);

        AdapterManifest manifest;
        AdapterManifest.Entry entry;
        try {
            manifest = AdapterManifest.loadDefault();
            entry = manifest.requireCompatible(rv);
        } catch (RuntimeException e) {
            throw bootFailure("步骤 2/4 解析 adapters/manifest.json 或校验节点 " + rv.node().id() + " 失败", e);
        }
        System.out.println("[AltoClef][shell] 选中分片 " + entry
                + (entry.hasRealSha() ? "" : "（sha256 未回填，装载阶段会拒绝）"));

        Path gameDir = readGameDir();
        AdapterLoader.AdapterHandle handle;
        try {
            handle = AdapterLoader.load(gameDir, rv, manifest);
        } catch (RuntimeException e) {
            throw bootFailure("步骤 3/4 装载分片 " + rv.node().id() + " 失败", e);
        }
        System.out.println("[AltoClef][shell] 分片已隔离加载：" + handle.classLoader
                + "，解压目录=" + handle.extractDir);

        try {
            handle.initialize();
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw bootFailure("步骤 4/4 分片 " + rv.node().id() + " 的 onInitialize 抛出异常", cause);
        } catch (ReflectiveOperationException e) {
            throw bootFailure("步骤 4/4 调用分片 onInitialize 失败（契约：public 无参构造 + "
                    + "public static void onInitialize() 或 public void onInitialize(Object) 或 "
                    + "public void onInitialize(RuntimeVersion)；详见 cause）", e);
        }
        System.out.println("[AltoClef][shell] 初始化完成，族=" + rv.group().id()
                + "，节点=" + rv.node().id() + "，javaTarget=" + rv.javaTarget());
    }

    /** 启动前置检查：26.x 分片是 Java 25 class，Java 21 JVM 跑必然炸，提前给人话错误。 */
    private static void checkRuntimeJava(RuntimeVersion rv) {
        int current = Runtime.version().feature();
        if (rv.node().javaTarget() > current) {
            throw bootFailure("Java 版本不匹配：节点 " + rv.node().id() + "（族 " + rv.group().id()
                    + "）的分片编译目标为 Java " + rv.node().javaTarget() + "（class major "
                    + rv.javaTargetMajor() + "），当前 JVM 为 Java " + current
                    + "。26.1/26.2/26.3 请用 Java 25 启动；1.21.x 用 Java 21+ 即可。", null);
        }
    }

    /** 反射取 gameDir：FabricLoader.getInstance().getGameDir() -> Path。 */
    private static Path readGameDir() {
        try {
            Class<?> loader = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object instance = loader.getMethod("getInstance").invoke(null);
            Object p = loader.getMethod("getGameDir").invoke(instance);
            if (p instanceof Path path) {
                return path;
            }
            // 兜底：老版本返回 File
            return Path.of(String.valueOf(p));
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw bootFailure("无法通过 FabricLoader.getGameDir() 取得实例目录（分片解压根目录 "
                    + ".altoclef/adapters/<node>/ 需要它）", e);
        }
    }

    private static IllegalStateException bootFailure(String stage, Throwable cause) {
        String msg = "[AltoClef][通用壳] 启动失败 —— " + stage
                + "。不会降级到其他节点、不会加载第二份分片。"
                + (cause == null ? "" : " 原因: " + cause);
        System.err.println(msg);
        return cause == null ? new IllegalStateException(msg) : new IllegalStateException(msg, cause);
    }

    /** 供诊断 mod（/altoclef shell diag）调用，返回当前装载状态，不触发装载。 */
    public static String diagnose() {
        RuntimeVersion rv;
        try {
            rv = RuntimeVersion.detect();
        } catch (RuntimeException e) {
            return "版本探测失败: " + e;
        }
        AdapterLoader.AdapterHandle h = AdapterLoader.current();
        return rv + "\n已装载分片: " + (h == null ? "无" : h.entry + " @ " + h.extractDir)
                + "\n" + FacadeRegistry.diagnose()
                + "\n运行期名字解析: " + ReflectNames.diagnose();
    }

    /**
     * 供分片在 onInitialize 后回填：把运行期名字解析的命中/未命中挂进壳诊断，
     * 使 26.x 与 1.21.x 的符号差异可以在一次日志里看清，而不需要逐轮靠编译报错反推。
     */
    public static Map<String, Object> reflectionDiagnostics() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("runtime", RuntimeVersion.detect().toString());
        out.put("names", ReflectNames.diagnose());
        out.put("facade", FacadeRegistry.diagnose());
        return out;
    }

    /**
     * 运行期目录快照：按候选类名枚举注册表 ID，并从客户端配方容器抽配方摘要。
     * 候选名由分片按运行时拼接传入，壳自身不持有任何 MC 类名常量，也不写死物品/配方。
     * 供分片在 onInitialize 之后或诊断命令调用；返回纯字符串/集合，可安全跨 ClassLoader。
     */
    public static Map<String, Object> catalogSnapshot(Object recipeHolder, boolean trustedIds,
                                                      String[] registryHolderCandidates,
                                                      String[] registryFieldNames,
                                                      String[] recipeContainerCandidates,
                                                      String[] clientCandidates,
                                                      String[] tagAccessorNames) {
        if (recipeHolder == null) {
            recipeHolder = RecipeProbe.resolveHolder(clientCandidates);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, java.util.Set<String>> idsByKind =
                RegistryProbe.enumerateFields(registryHolderCandidates, registryFieldNames);
        out.put("idsByKind", idsByKind);
        out.put("registryDiagnostics", RegistryProbe.fieldDiagnostics());

        // 标签在服务端同步后重建：只按运行时发现的容器读，不写死任何标签 ID。
        TagProbe.Result tags = TagProbe.enumerate(registryHolderCandidates, clientCandidates,
                registryFieldNames, tagAccessorNames);
        out.put("tagsByKind", tags.tagsByKind);
        out.put("tagDiagnostics", tags.diagnostics);

        RecipeProbe.Result recipes = RecipeProbe.read(recipeHolder, trustedIds, recipeContainerCandidates);
        List<Map<String, Object>> rows = new java.util.ArrayList<>();
        for (RecipeProbe.Entry e : recipes.entries) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", e.id);
            row.put("group", e.group);
            row.put("ingredients", e.ingredients);
            rows.add(row);
        }
        out.put("recipes", rows);
        out.put("trustedIds", recipes.trustedIds);
        out.put("recipeSource", recipes.source);
        out.put("recipeDiagnostics", recipes.diagnostics);

        // 服务端专有物品推断：标签成员与配方原料里出现、但本地物品注册表里不存在的 ID。
        // 完全由运行时数据求差集得到，不写死任何 ID；替代物取同一标签内第一个本地存在的成员。
        java.util.Set<String> localItems = idsByKind.getOrDefault("item", java.util.Set.of());
        java.util.Set<String> referenced = new java.util.LinkedHashSet<>();
        for (Map<String, java.util.List<String>> kind : tags.tagsByKind.values()) {
            for (java.util.List<String> members : kind.values()) {
                referenced.addAll(members);
            }
        }
        for (RecipeProbe.Entry e : recipes.entries) {
            referenced.addAll(e.ingredients);
        }
        java.util.Set<String> serverItems = new java.util.LinkedHashSet<>(referenced);
        serverItems.removeAll(localItems);
        java.util.Map<String, String> fallback = new LinkedHashMap<>();
        for (String missing : serverItems) {
            for (Map<String, java.util.List<String>> kind : tags.tagsByKind.values()) {
                for (java.util.List<String> members : kind.values()) {
                    if (!members.contains(missing)) continue;
                    for (String candidate : members) {
                        if (localItems.contains(candidate)) {
                            fallback.putIfAbsent(missing, candidate);
                            break;
                        }
                    }
                }
            }
        }
        out.put("serverItemIds", serverItems);
        out.put("itemFallback", fallback);
        out.put("localItemCount", localItems.size());
        return out;
    }

    /** 仅用于本地单测（无 Fabric 环境）：传入版本串走完整解析，不装载。 */
    public static RuntimeVersion parseForTest(String mcVersion) {
        Method unused = null; // 保持 JDK-only，无反射依赖
        return RuntimeVersion.parse(mcVersion);
    }
}
