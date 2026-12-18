package adris.altoclef.multiversion.acquire;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 客户端本地全量配方索引：不依赖服务端下发、不依赖配方书解锁、不依赖任何写死 ID 表。
 *
 * 机制来源：对 Recipe Search Highlight（Modrinth recipe-search，uxine，MIT，26.2 Fabric）
 * 实际 jar 的逆向（CFR 反编译 FullRecipeIndex / RecipeIngredientExtractor / ItemNameSearch）：
 *  - FullRecipeIndex.ensureLocal：多人游戏里并非等服务端下发，而是用客户端 ResourceManager
 *    自己 new 一个 RecipeManager，反射 prepare(...) / apply(...) / finalizeRecipeLoading(...)
 *    把客户端资源包里的全量配方加载出来；单机则直接用 IntegratedServer 的 manager；
 *    资源重载用 epoch 失效，断线 invalidate。
 *  - isProductionRecipe：只取七类生产配方，其余忽略。
 *  - extractIngredients：原料走 recipe.placementInfo().ingredients()（Ingredient），
 *    Ingredient.items() 展开候选；结果走 display().result().resolveForStacks(context)。
 *  - recycles / signature：原料含产物本身的配方排除；同产物按原料集合签名去重。
 *  - ItemNameSearch：名称搜索遍历运行期物品注册表、限定"有生产配方的产物"、
 *    精确/前缀/子串三路打分。
 *
 * 本类只采用上述**处理方式**，交互与表现层一概不搬：没有按键、没有悬停追踪、没有赭石色
 * 高亮、没有地面掉落物/背包槽位/已打开箱子的缓存与渲染。所有 MC 类型按形状反射，
 * 零编译期引用、零手工映射表；产出统一为纯字符串的 RecipeEntry，回灌本仓既有的
 * 运行期目录 / RecipeGraph / 获取计划层。
 *
 * 许可证：该 jar 内 LICENSE_recipe-search-highlight 为 MIT，与本仓 MIT 兼容；
 * 但项目页未公开源码仓库，本类依据实际字节码反编译结论独立重写，未复制其源码。
 */
public final class ClientRecipeIndex {

    /** 生产配方类型白名单（类型 ID，不是物品 ID）；来自逆向的 isProductionRecipe 七类。 */
    public static final Set<String> PRODUCTION_TYPES = Set.of(
            "crafting", "smelting", "blasting", "smoking",
            "campfire_cooking", "stonecutting", "smithing");

    private static final String[] MC_CLIENT = {
            "net.minecraft.client.Minecraft", "net.minecraft.client.MinecraftClient"};
    private static final String[] RECIPE_MANAGER = {
            "net.minecraft.world.item.crafting.RecipeManager",
            "net.minecraft.recipe.RecipeManager"};
    private static final String[] ITEM_REGISTRY = {
            "net.minecraft.core.registries.BuiltInRegistries",
            "net.minecraft.registry.Registries"};

    private static final String[] EMPTY_IDS = new String[0];

    private static volatile int resourceEpoch;
    private static volatile int builtEpoch = -1;
    private static volatile List<RecipeEntry> indexed = List.of();
    /** 按 ID 排序的可合成产物数组，名称打分搜索直接扫描，无需每次建集合与排序。 */
    private static volatile String[] craftableSorted = EMPTY_IDS;
    /** 上一次发布的索引内容签名，内容未变则不重复发布快照。 */
    private static volatile String publishedSignature = "";
    private static volatile Map<String, Object> lastDiagnostics = new LinkedHashMap<>();
    private static volatile boolean reloadListenerInstalled;

    private ClientRecipeIndex() {
    }

    /** 由分片启动链在反射桥就绪后调用；失败只记诊断，绝不抛给游戏。 */
    public static synchronized void install(ClassLoader cl) {
        if (builtEpoch == resourceEpoch) {
            installReloadListener(cl);
            return;
        }
        probe(cl);
        installReloadListener(cl);
    }

    /** 资源重载 / 注册表刷新：epoch 前进后重建（对应 FullRecipeIndex.onResourcesReloaded）。 */
    public static void onResourcesReloaded() {
        resourceEpoch++;
        ReflectCache.clear();
        probe(ServerDataEvents.class.getClassLoader());
    }

    /** 断线：失效并清空索引，不跨服复用（对应 DISCONNECT -> invalidate）。 */
    public static void invalidate() {
        builtEpoch = -1;
        indexed = List.of();
        craftableSorted = EMPTY_IDS;
        publishedSignature = "";
        ReflectCache.clear();
    }

    public static List<RecipeEntry> indexed() {
        return indexed;
    }

    public static Map<String, Object> diagnose() {
        return new LinkedHashMap<>(lastDiagnostics);
    }

    /**
     * 名称/ID 搜索：遍历运行期物品注册表，限定有生产配方的产物，
     * 按「完全相等 0 > 前缀 1 > 子串 2」打分（对应 ItemNameSearch.scoreMatch）。
     * 无写死别名表；显示名拿不到时退化为 ID path，绝不伪造本地化名。
     */
    public static List<String> searchByScore(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return List.of();
        String[] ids = craftableSorted;
        // 数组本身按 ID 有序，三桶按 score 顺序追加即得最终序，不需要再排序
        List<String> exact = new ArrayList<>();
        List<String> starts = new ArrayList<>();
        List<String> contains = new ArrayList<>();
        for (String id : ids) {
            String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
            int score = scoreMatch(q, path, path, id);
            if (score == 0) exact.add(id);
            else if (score == 1) starts.add(id);
            else if (score == 2) contains.add(id);
        }
        List<String> out = new ArrayList<>(exact.size() + starts.size() + contains.size());
        out.addAll(exact);
        out.addAll(starts);
        out.addAll(contains);
        return out;
    }

    private static int scoreMatch(String q, String name, String path, String id) {
        if (name.equals(q) || path.equals(q) || id.equals(q)) return 0;
        if (name.startsWith(q) || path.startsWith(q)) return 1;
        if (name.contains(q) || path.contains(q) || id.contains(q)) return 2;
        return -1;
    }

    /** 同产物多配方按原料集合签名去重（对应 RecipeIngredientExtractor.signature / putIfAbsent）。 */
    public static String signature(RecipeEntry e) {
        List<String> ids = new ArrayList<>(e.ingredientIds());
        ids.addAll(e.unresolvedIngredients());
        List<String> norm = new ArrayList<>();
        for (String s : ids) norm.add(normalize(s));
        norm.sort(String::compareTo);
        return String.join("|", norm);
    }

    /** 原料含产物本身的配方（对应 recycles / recyclesResult），获取计划层应排除。 */
    public static boolean recycles(RecipeEntry e) {
        String out = normalize(e.outputId());
        for (String raw : e.ingredientIds()) {
            for (String c : candidatesOf(raw)) {
                if (normalize(c).equals(out)) return true;
            }
        }
        return false;
    }

    private static List<String> candidatesOf(String raw) {
        List<String> out = new ArrayList<>();
        String s = raw == null ? "" : raw.trim();
        if (s.startsWith("[") && s.endsWith("]")) {
            for (String p : s.substring(1, s.length() - 1).split("[,;]")) {
                if (!p.trim().isEmpty()) out.add(p.trim());
            }
        } else if (!s.isEmpty()) {
            out.add(s);
        }
        return out;
    }

    // ------------------------------------------------------------------
    // 本地 RecipeManager 重建与全量枚举（纯反射）
    // ------------------------------------------------------------------

    private static synchronized void probe(ClassLoader cl) {
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("resourceEpoch", resourceEpoch);
        try {
            Object client = clientInstance(cl);
            if (client == null) {
                diag.put("error", "Minecraft 实例不可达");
                lastDiagnostics = diag;
                return;
            }
            Object manager = recipeManager(client, cl, diag);
            if (manager == null) {
                diag.put("error", "本地 RecipeManager 重建失败");
                lastDiagnostics = diag;
                return;
            }
            Object recipes = call(manager, "getRecipes");
            if (!(recipes instanceof Collection<?>)) {
                diag.put("error", "getRecipes 返回非集合");
                lastDiagnostics = diag;
                return;
            }
            Collection<?> holders = (Collection<?>) recipes;
            Object context = displayContext(client, cl);
            Object itemRegistry = registry(ITEM_REGISTRY, "ITEM", cl);
            Object typeRegistry = registry(ITEM_REGISTRY, "RECIPE_TYPE", cl);
            List<RecipeEntry> out = new ArrayList<>();
            Map<String, String> seen = new LinkedHashMap<>();
            int skippedType = 0, skippedRecycle = 0, skippedDup = 0, skippedNoOutput = 0;
            for (Object holder : holders) {
                if (holder == null) continue;
                Object recipe = call(holder, "value");
                if (recipe == null) continue;
                String type = typeIdOf(recipe, typeRegistry);
                if (!PRODUCTION_TYPES.contains(type)) {
                    skippedType++;
                    continue;
                }
                String recipeId = recipeIdOf(holder);
                String outputId = "";
                int outputCount = 1;
                List<String> result = resultOf(recipe, context, itemRegistry, cl);
                if (!result.isEmpty()) {
                    outputId = normalize(result.get(0));
                    outputCount = result.size() > 1 ? parseInt(result.get(1), 1) : 1;
                }
                if (outputId.isEmpty()) {
                    skippedNoOutput++;
                    continue;
                }
                List<String> slots = ingredientSlots(recipe, itemRegistry, cl);
                if (slots.isEmpty()) continue;
                RecipeEntry entry = new RecipeEntry(recipeId, null, type, slots,
                        outputId, Math.max(1, outputCount), "", List.of());
                // 自循环排除
                if (recycles(entry)) {
                    skippedRecycle++;
                    continue;
                }
                // 同产物按原料集合签名去重（不按配方 ID）
                String key = outputId + "#" + signature(entry);
                if (seen.putIfAbsent(key, recipeId) != null) {
                    skippedDup++;
                    continue;
                }
                out.add(entry);
            }
            indexed = List.copyOf(out);
            builtEpoch = resourceEpoch;
            Set<String> craftable = new LinkedHashSet<>();
            StringBuilder sig = new StringBuilder(out.size() * 24);
            for (RecipeEntry e : out) {
                craftable.add(normalize(e.outputId()));
                sig.append(e.outputId()).append('|').append(signature(e)).append(';');
            }
            String[] sorted = craftable.toArray(new String[0]);
            java.util.Arrays.sort(sorted);
            craftableSorted = sorted;
            diag.put("indexed", indexed.size());
            diag.put("craftable", sorted.length);
            diag.put("reflectCache", ReflectCache.diagnose());
            diag.put("communityRefs",
                    adris.altoclef.multiversion.community.CommunityReferences.count());
            diag.put("skippedNonProduction", skippedType);
            diag.put("skippedRecycles", skippedRecycle);
            diag.put("skippedDuplicateSignature", skippedDup);
            diag.put("skippedNoOutput", skippedNoOutput);
            diag.put("contextResolved", context != null);
            diag.put("source", "LOCAL_INDEX");
            lastDiagnostics = diag;
            publish();
        } catch (Throwable t) {
            diag.put("error", t.getClass().getSimpleName() + ": " + String.valueOf(t.getMessage()));
            lastDiagnostics = diag;
        }
    }

    /** 整表回灌运行期目录：保留 tags / serverItems / jei 等既有字段，generation 单调前进。 */
    private static void publish() {
        if (!ServerDataEvents.installed() || indexed.isEmpty()) return;
        var store = ServerDataEvents.store();
        if (store == null) return;
        // 内容未变则不重复构造快照（ServerDataSnapshot 构造会 Map.copyOf 整张标签表），
        // 也不重复推高 generation；只有本地索引真的换了一代才发布。
        String sig = Integer.toHexString(indexed.hashCode()) + ":" + craftableSorted.length;
        if (sig.equals(publishedSignature)) return;
        ServerDataSnapshot base = store.latest();
        ServerDataSnapshot next = new ServerDataSnapshot(
                base.generation() + 1, RecipeSource.LOCAL_INDEX, indexed,
                base.tags(), base.serverItemIds(), base.itemFallback(),
                base.jeiPresent(), base.cheatGranted());
        ServerDataEvents.fallbackArrived(next);
        publishedSignature = sig;
    }

    /** 单机直接复用 IntegratedServer 的 manager；多人用客户端资源管理器重建一份。 */
    private static Object recipeManager(Object client, ClassLoader cl, Map<String, Object> diag) {
        Object server = call(client, "getSingleplayerServer", "getIntegratedServer");
        if (server != null) {
            Object m = call(server, "getRecipeManager");
            if (m != null) {
                diag.put("manager", "integrated-server");
                return m;
            }
        }
        try {
            Class<?> mc = firstClass(RECIPE_MANAGER, cl);
            if (mc == null) return null;
            Object registries = call(client, "registryAccess", "getRegistryAccess");
            if (registries == null) {
                Object level = field(client, "level", "world");
                registries = call(level, "registryAccess", "getRegistryAccess");
            }
            if (registries == null) return null;
            Constructor<?> ctor = null;
            for (Constructor<?> c : mc.getDeclaredConstructors()) {
                if (c.getParameterCount() == 1
                        && c.getParameterTypes()[0].isInstance(registries)) {
                    ctor = c;
                    break;
                }
            }
            if (ctor == null) return null;
            ctor.setAccessible(true);
            Object manager = ctor.newInstance(registries);
            Object resources = call(client, "getResourceManager");
            if (resources == null) return null;
            Object profiler = inactiveProfiler(cl);
            Method prepare = declared(mc, "prepare", 2);
            Method apply = applyMethod(mc);
            if (prepare == null || apply == null || profiler == null) return null;
            prepare.setAccessible(true);
            Object prepared = prepare.invoke(manager, resources, profiler);
            apply.setAccessible(true);
            Class<?>[] ps = apply.getParameterTypes();
            Object[] args = new Object[ps.length];
            args[0] = prepared;
            for (int i = 1; i < ps.length; i++) args[i] = ps[i].isInstance(resources) ? resources : profiler;
            apply.invoke(manager, args);
            Object flags = flagsOf(client, cl);
            if (flags != null) callWith(manager, flags, "finalizeRecipeLoading");
            diag.put("manager", "local-reconstructed");
            return manager;
        } catch (Throwable t) {
            diag.put("localManagerError", t.getClass().getSimpleName());
            return null;
        }
    }

    private static Object inactiveProfiler(ClassLoader cl) {
        try {
            Class<?> c = Class.forName("net.minecraft.util.profiling.InactiveProfiler", true, cl);
            Object v = c.getField("INSTANCE").get(null);
            if (v != null) return v;
        } catch (Throwable ignored) {
            // 换构造
        }
        return null;
    }

    private static Method applyMethod(Class<?> mc) {
        for (Method m : mc.getDeclaredMethods()) {
            if (m.getName().equals("apply") && m.getParameterCount() >= 2) return m;
        }
        return null;
    }

    private static Object flagsOf(Object client, ClassLoader cl) {
        Object level = field(client, "level", "world");
        return call(level, "enabledFeatures", "getEnabledFeatures");
    }

    /** display().result().resolveForStacks(context) -> [物品 ID, 数量字符串]。 */
    private static List<String> resultOf(Object recipe, Object context, Object itemRegistry, ClassLoader cl) {
        List<String> out = new ArrayList<>();
        Object displays = call(recipe, "display", "displayEntries");
        if (displays instanceof Collection<?> && context != null) {
            for (Object d : (Collection<?>) displays) {
                Object result = call(d, "result");
                Object stacks = callWith(result, context, "resolveForStacks");
                if (stacks instanceof Collection<?>) {
                    for (Object s : (Collection<?>) stacks) {
                        String id = itemIdOf(s, itemRegistry, cl);
                        if (id.isEmpty()) continue;
                        out.add(id);
                        Object n = call(s, "getCount", "count");
                        out.add(String.valueOf(n instanceof Number ? ((Number) n).intValue() : 1));
                        return out;
                    }
                }
            }
        }
        // 兜底：老映射域直接读 recipe.result / getResultItem
        Object direct = call(recipe, "getResultItem", "result", "getOutput");
        String id = itemIdOf(direct, itemRegistry, cl);
        if (!id.isEmpty()) {
            out.add(id);
            out.add("1");
        }
        return out;
    }

    /** placementInfo().ingredients() 的 Ingredient.items() 展开；多候选写成 "[a,b]" 数组描述。 */
    private static List<String> ingredientSlots(Object recipe, Object itemRegistry, ClassLoader cl) {
        List<String> slots = new ArrayList<>();
        Object placement = call(recipe, "placementInfo", "getPlacementInfo");
        if (placement == null || Boolean.TRUE.equals(call(placement, "isImpossibleToPlace"))) return slots;
        Object ingredients = call(placement, "ingredients", "getIngredients");
        if (!(ingredients instanceof Collection<?>)) return slots;
        for (Object ing : (Collection<?>) ingredients) {
            if (ing == null || Boolean.TRUE.equals(call(ing, "isEmpty"))) continue;
            Object items = call(ing, "items", "getItems");
            List<String> ids = new ArrayList<>();
            if (items instanceof java.util.stream.Stream<?>) {
                java.util.stream.Stream<?> stream = (java.util.stream.Stream<?>) items;
                stream.forEach(h -> {
                    String id = itemIdOf(call(h, "value"), itemRegistry, cl);
                    if (!id.isEmpty()) ids.add(normalize(id));
                });
            } else if (items instanceof Collection<?>) {
                for (Object h : (Collection<?>) items) {
                    String id = itemIdOf(call(h, "value"), itemRegistry, cl);
                    if (!id.isEmpty()) ids.add(normalize(id));
                }
            }
            if (ids.isEmpty()) continue;
            if (ids.size() == 1) {
                slots.add(ids.get(0));
            } else {
                // 我们 RecipeGraph.alternativesOf 的 "[a,b]" 形态："或"关系
                slots.add("[" + String.join(",", ids) + "]");
            }
        }
        return slots;
    }

    private static String itemIdOf(Object stackOrItem, Object itemRegistry, ClassLoader cl) {
        if (stackOrItem == null) return "";
        Object item = call(stackOrItem, "getItem", "item");
        if (item == null) item = stackOrItem;
        if (itemRegistry != null) {
            Object key = callWith(itemRegistry, item, "getKey");
            if (key != null) {
                String s = key.toString();
                if (s.contains(":")) return normalize(s);
            }
        }
        return "";
    }

    private static String typeIdOf(Object recipe, Object typeRegistry) {
        Object type = call(recipe, "getType", "getRecipeType");
        String s = "";
        if (typeRegistry != null && type != null) {
            Object key = callWith(typeRegistry, type, "getKey");
            if (key != null) s = key.toString();
        }
        if (s.isEmpty() && type != null) {
            // 注册表取不到时按 RecipeType 的静态字段名反查（字段名跨映射域稳定）
            for (String n : new String[]{"net.minecraft.world.item.crafting.RecipeType",
                    "net.minecraft.recipe.RecipeType"}) {
                try {
                    Class<?> c = Class.forName(n, true, recipe.getClass().getClassLoader());
                    for (java.lang.reflect.Field f : c.getFields()) {
                        if (!Modifier.isStatic(f.getModifiers())) continue;
                        Object v = f.get(null);
                        if (v != type) continue;
                        s = f.getName().toLowerCase(Locale.ROOT);
                        break;
                    }
                } catch (Throwable ignored) {
                    // 换映射域名
                }
                if (!s.isEmpty()) break;
            }
        }
        if (s.contains(":")) s = s.substring(s.indexOf(':') + 1);
        return s.toLowerCase(Locale.ROOT);
    }

    private static String recipeIdOf(Object holder) {
        Object id = call(holder, "id", "getId");
        if (id == null) return null;
        Object identifier = call(id, "identifier", "getIdentifier", "location");
        String s = String.valueOf(identifier == null ? id : identifier);
        return s.contains(":") ? s.toLowerCase(Locale.ROOT) : null;
    }

    private static Object displayContext(Object client, ClassLoader cl) {
        try {
            Class<?> c = Class.forName("net.minecraft.world.item.crafting.display.SlotDisplayContext", true, cl);
            Object level = field(client, "level", "world");
            for (Method m : c.getMethods()) {
                if (m.getName().equals("fromLevel") && m.getParameterCount() == 1) {
                    return m.invoke(null, level);
                }
            }
            for (Method m : c.getMethods()) {
                if ((m.getName().equals("fromLevel") || m.getName().equals("of"))
                        && m.getParameterCount() == 1 && Modifier.isStatic(m.getModifiers())) {
                    return m.invoke(null, level);
                }
            }
        } catch (Throwable ignored) {
            // 老映射域没有 display 概念，resultOf 会走 getResultItem 兜底
        }
        return null;
    }

    /** 资源重载失效钩子：反射注册 Fabric 的同步重载监听器（失败不影响主链）。 */
    private static void installReloadListener(ClassLoader cl) {
        if (reloadListenerInstalled) return;
        try {
            Class<?> helper = Class.forName(
                    "net.fabricmc.fabric.api.resource.ResourceManagerHelper", true, cl);
            Class<?> packType = Class.forName(
                    "net.minecraft.server.packs.PackType", true, cl);
            Object clientResources = null;
            for (Object c : packType.getEnumConstants()) {
                if (String.valueOf(c).equalsIgnoreCase("CLIENT_RESOURCES")) clientResources = c;
            }
            Method get = null;
            for (Method m : helper.getMethods()) {
                if (m.getName().equals("get") && m.getParameterCount() == 1) get = m;
            }
            if (get == null || clientResources == null) return;
            Object instance = get.invoke(null, clientResources);
            Class<?> listenerIface = Class.forName(
                    "net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener", true, cl);
            Method register = null;
            for (Method m : helper.getMethods()) {
                if (m.getName().equals("registerReloadListener") && m.getParameterCount() == 1) register = m;
            }
            if (register == null) return;
            InvocationHandler h = (proxy, method, args) -> {
                if (method.getName().contains("Reload") || method.getName().contains("reload")) {
                    onResourcesReloaded();
                }
                if (method.getName().equals("getFabricId")) {
                    return makeIdentifier(cl, "altoclef:local_recipe_index");
                }
                Class<?> rt = method.getReturnType();
                if (rt == boolean.class) return false;
                if (rt == int.class) return 0;
                if (rt == void.class) return null;
                return null;
            };
            Object listener = Proxy.newProxyInstance(cl, new Class<?>[]{listenerIface}, h);
            register.invoke(instance, listener);
            reloadListenerInstalled = true;
        } catch (Throwable ignored) {
            // 该加载器/版本没有对应资源 API 时，靠 ready / registryRefresh 触发 epoch 重建
        }
    }

    private static Object makeIdentifier(ClassLoader cl, String value) {
        for (String n : new String[]{"net.minecraft.resources.Identifier",
                "net.minecraft.util.Identifier"}) {
            try {
                Class<?> c = Class.forName(n, true, cl);
                for (String m : new String[]{"of", "tryParse", "parse", "ofVanilla"}) {
                    try {
                        Object v = c.getMethod(m, String.class).invoke(null, value);
                        if (v != null) return v;
                    } catch (ReflectiveOperationException ignored) {
                        // 换下一种
                    }
                }
                return c.getConstructor(String.class).newInstance(value);
            } catch (Throwable ignored) {
                // 换映射域名
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // 通用反射小工具（按形状，不按写死的类名分支）
    // ------------------------------------------------------------------

    private static Object clientInstance(ClassLoader cl) {
        Class<?> c = firstClass(MC_CLIENT, cl);
        if (c == null) return null;
        return callStatic(c, "getInstance", "getMinecraft");
    }

    private static Object registry(String[] names, String field, ClassLoader cl) {
        Class<?> c = firstClass(names, cl);
        if (c == null) return null;
        try {
            return c.getField(field).get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Class<?> firstClass(String[] names, ClassLoader cl) {
        for (String n : names) {
            Class<?> c = ReflectCache.classFor(n, cl);
            if (c != null) return c;
        }
        return null;
    }

    private static Method declared(Class<?> c, String name, int params) {
        // prepare/apply 这类非公开方法只在重建 manager 时调一次，无需进热缓存
        for (Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == params) return m;
        }
        return null;
    }

    private static Object call(Object target, String... names) {
        if (target == null) return null;
        return call(target, names, null);
    }

    /** 带一个参数的调用（按参数形状选重载）；名字候选独立，避免与 varargs 版混淆。 */
    private static Object callWith(Object target, Object arg, String... names) {
        if (target == null || arg == null) return null;
        Class<?> owner = target.getClass();
        for (String n : names) {
            Method m = ReflectCache.oneArg(owner, n, arg);
            if (m == null) continue;
            try {
                return m.invoke(target, arg);
            } catch (Throwable ignored) {
                // 换下一个候选名
            }
        }
        return null;
    }

    private static Object call(Object target, String[] names, Object arg) {
        if (target == null) return null;
        Class<?> owner = target.getClass();
        for (String n : names) {
            try {
                if (arg == null) {
                    Method m = ReflectCache.noArg(owner, n);
                    if (m != null) return m.invoke(target);
                } else {
                    Method m = ReflectCache.oneArg(owner, n, arg);
                    if (m != null) return m.invoke(target, arg);
                }
            } catch (Throwable ignored) {
                // 换下一个候选名
            }
        }
        return null;
    }

    private static Object callStatic(Class<?> c, String... names) {
        for (String n : names) {
            Method m = ReflectCache.staticMethod(c, n, 0);
            if (m == null) continue;
            try {
                return m.invoke(null);
            } catch (Throwable ignored) {
                // 换下一个
            }
        }
        return null;
    }

    private static Object field(Object target, String... names) {
        if (target == null) return null;
        Class<?> owner = target.getClass();
        for (String n : names) {
            java.lang.reflect.Field f = ReflectCache.declaredField(owner, n);
            if (f == null) continue;
            try {
                return f.get(target);
            } catch (Throwable ignored) {
                // 换下一个
            }
        }
        return null;
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Throwable t) {
            return def;
        }
    }

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return "";
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        String n = body.toLowerCase(Locale.ROOT);
        return id.startsWith("#") ? "#" + n : n;
    }
}
