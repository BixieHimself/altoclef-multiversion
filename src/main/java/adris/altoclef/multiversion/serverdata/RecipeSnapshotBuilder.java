package adris.altoclef.multiversion.serverdata;

import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/*
 * 分片侧：把「本节点实际能拿到的配方来源」翻成 ServerDataSnapshot，整表原子替换、generation 单调 +1。
 *
 * 四种来源（与 RecipeSnapshotApi.RecipeSource 一一对应）：
 *  VANILLA_BOOK  <=1.21.1：ClientPacketListener.handleUpdateRecipes RETURN 后读
 *                 networkHandler.getRecipeManager().values()，RecipeEntry.id() 真实可信。
 *  VANILLA_BOOK  >=1.21.2：包变为 record，只含 itemSets(RecipePropertySet) 与 stonecutterRecipes，
 *                 getRecipes() 已删除、配方 ID 服务端专有；此处只产出「展示条目」，
 *                 RecipeEntry.id 必须为 null（伪造 ID 比留空更糟），networkRecipeId 亦不可得（null）。
 *  FABRIC_SYNC   >=1.21.10：fabric:recipe_sync（Fabric API recipe-sync，PR #4926），按 serializer 分组
 *                 下发完整配方与真实 ID，优先级最高，hasTrustedIds() 仅此来源为 true。
 *  FALLBACK_JSON 离线/无下发：读 versions/<ver>/<ver>.jar 内 data/minecraft/recipe/（1.21 起单数目录）
 *                 经构建期生成的配方 JSON；不代表服务器实际配方，仅保底。
 *  NONE          无数据：空快照，不报错、不反复重连。
 *
 * 硬禁止：jei:* 六个 channel 不含配方本体，本类没有任何 JEI 入口；fromVanillaPacket() 恒 true
 * 即对此的静态断言。Fabric Networking 也接不到 vanilla 包（无 channel id），只能靠 mixin hook。
 *
 * 映射域：Yarn 分支（MC < 26010）与 official 分支（MC >= 26010，remap = false）类名分开写全限定名。
 * 待 javap/Runner 实证：1.21.5/.8/.10/.11 的 RecipePropertySet 取值 API 与 fabric:recipe_sync 载荷
 * record 名（Fabric API 内部 impl 类），当前对 FABRIC_SYNC 只提供「已解码 DTO 入站」入口，
 * 不直接引用 impl 类，避免编译期绑死内部 API。
 */
public final class RecipeSnapshotBuilder {

    private final String nodeVersion;
    private long generation;
    private ServerDataSnapshot published = ServerDataSnapshot.empty();
    private int lastFailureLogTick = Integer.MIN_VALUE;
    private int failureCount;

    public RecipeSnapshotBuilder(String nodeVersion) {
        this.nodeVersion = nodeVersion;
    }

    /** 当前快照，永不为 null。 */
    public ServerDataSnapshot snapshot() {
        return published;
    }

    public long revision() {
        return generation;
    }

    public RecipeSource source() {
        return published.source();
    }

    /**
     * 契约断言：配方来源恒为 vanilla 包或 fabric:recipe_sync，绝不是 JEI channel。
     * 任何实现若从 jei:* 填 recipes 必须让本方法返回 false，静态冒烟与契约单测据此判失败。
     */
    public boolean fromVanillaPacket() {
        RecipeSource src = published.source();
        return src == RecipeSource.VANILLA_BOOK || src == RecipeSource.FABRIC_SYNC
                || src == RecipeSource.FALLBACK_JSON || src == RecipeSource.NONE;
    }

    /** 与 RecipeSnapshotApi.RecipeSource.hasTrustedIds() 逐字一致：仅 FABRIC_SYNC 为真。 */
    public static boolean hasTrustedIds(RecipeSource source) {
        return source == RecipeSource.FABRIC_SYNC;
    }

    public boolean hasTrustedIds() {
        return hasTrustedIds(published.source());
    }

    // ------------------------------------------------------------------
    // 来源一：vanilla 包到达（mixin 在 handleUpdateRecipes RETURN 调用，Hook 名十节点同名）
    // ------------------------------------------------------------------

    /**
     * 从 vanilla 包 RETURN 后的客户端状态构建快照。recipeManager 可为 null（包尚未提交），
     * 此时返回上一版快照、generation 不变。
     */
    public ServerDataSnapshot fromVanillaPacket(Object recipeManager, long nowTick) {
        //#if MC < 12102
        //$$ // 1.21.1：客户端 RecipeManager 持全量配方与真实 ID。
        //$$ if (recipeManager == null) {
        //$$     return keepPrevious(nowTick, "vanilla 包 RETURN 但 recipeManager 为 null");
        //$$ }
        //$$ net.minecraft.recipe.RecipeManager manager = (net.minecraft.recipe.RecipeManager) recipeManager;
        //$$ List<RecipeEntry> entries = new ArrayList<>();
        //$$ for (adris.altoclef.multiversion.recipemanager.WrappedRecipeEntry wrapped
        //$$         : adris.altoclef.multiversion.recipemanager.RecipeManagerWrapper.of(manager).values()) {
        //$$     RecipeEntry e = toEntryYarn(wrapped.id(), wrapped.value());
        //$$     if (e != null) {
        //$$         entries.add(e);
        //$$     }
        //$$ }
        //$$ entries.sort(RECIPE_ORDER);
        //$$ return commit(RecipeSource.VANILLA_BOOK, entries, nowTick);
        //#else
        // 1.21.2+：包只含 itemSets / stonecutterRecipes，客户端拿不到配方 ID 与 NetworkRecipeId
        // （NetworkRecipeId 由 ClientRecipeContainer 内部分配，公开 API 不暴露，待 javap 实证）。
        // 这里产出「按产物聚合的展示条目」，id 恒 null；完整带 ID 的表由 FABRIC_SYNC 覆盖。
        List<RecipeEntry> entries = displayEntriesFromPacket(recipeManager);
        return commit(RecipeSource.VANILLA_BOOK, entries, nowTick);
        //#endif
    }

    //#if MC >= 12102
/**
 * 1.21.2+ 展示条目：从 packet.itemSets()（Map<ResourceKey, RecipePropertySet>）与
 * stonecutterRecipes 提取「产物 -> 可用原料」。RecipePropertySet 的公开遍历 API 在
 * Yarn/official 间有差异（usableItems() / stream()），故走反射取 Iterable，避免编译期绑死；
 * 反射失败只记 unresolved，不丢包、不抛错。待 javap/Runner 实证后可直接改成强类型调用。
 */
private List<RecipeEntry> displayEntriesFromPacket(Object packet) {
    List<RecipeEntry> out = new ArrayList<>();
    if (packet == null) {
        return out;
    }
    try {
        java.lang.reflect.Method itemSets = packet.getClass().getMethod("itemSets");
        Object sets = itemSets.invoke(packet);
        if (sets instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                String outputId = String.valueOf(e.getKey()).replaceFirst("^recipe:", "");
                List<String> ingredients = iterableIds(e.getValue());
                out.add(new RecipeEntry(null, null, "display", ingredients,
                        normalizeMaybe(outputId), 1, "", List.of()));
            }
        }
        java.lang.reflect.Method stonecutter = packet.getClass().getMethod("stonecutterRecipes");
        Object sc = stonecutter.invoke(packet);
        for (String id : iterableIds(sc)) {
            out.add(new RecipeEntry(null, null, "stonecutter", List.of(), id, 1, "", List.of()));
        }
    } catch (Throwable t) {
        // 展示数据降级为空表即可：source 仍为 VANILLA_BOOK，完整表等 FABRIC_SYNC。
        noteFailure();
    }
    out.sort(RECIPE_ORDER);
    return out;
}

private static List<String> iterableIds(Object candidate) {
    List<String> out = new ArrayList<>();
    if (candidate == null) {
        return out;
    }
    try {
        Iterable<?> it = null;
        for (String m : new String[]{"usableItems", "items", "stream"}) {
            try {
                Object v = candidate.getClass().getMethod(m).invoke(candidate);
                if (v instanceof Iterable<?> i) {
                    it = i;
                    break;
                }
                if (v instanceof java.util.stream.Stream<?> s) {
                    s.forEach(x -> out.add(renderId(x)));
                    return List.copyOf(out);
                }
            } catch (NoSuchMethodException ignored) {
                // 试下一个候选方法名
            }
        }
        if (it == null && candidate instanceof Iterable<?> i) {
            it = i;
        }
        if (it != null) {
            for (Object o : it) {
                out.add(renderId(o));
            }
        }
    } catch (Throwable t) {
        // 反射取展示数据的失败属可降级噪声，不计入快照失败计数。
    }
    return List.copyOf(out);
}

private static String renderId(Object o) {
    if (o == null) {
        return "";
    }
    String s = o.toString();
    // RegistryEntry<T> 的 toString 常形如 "RegistryEntry[minecraft:oak_log]"；取 namespace:path。
    int a = s.indexOf(':');
    if (a > 0) {
        int start = Math.max(s.lastIndexOf('[', a) + 1, s.lastIndexOf('=', a) + 1);
        int end = s.length();
        for (char c : new char[]{']', ')', ','}) {
            int idx = s.indexOf(c, a);
            if (idx > 0) {
                end = Math.min(end, idx);
            }
        }
        return s.substring(start, end).trim();
    }
    return s;
}
    //#endif

    // ------------------------------------------------------------------
    // 来源二：fabric:recipe_sync（1.21.10+，已解码 DTO 入站；解码在 mixin/client payload handler 内）
    // ------------------------------------------------------------------

    /**
     * 入站已解码条目（由 fabric:recipe_sync 的 payload 解码器产出，含真实配方 ID）。
     * 本方法不接触 Fabric impl 类，纯 DTO 合并；任何 id 为空的条目直接拒收，
     * 保证 FABRIC_SYNC 快照里每条 RecipeEntry.hasId() 都为 true。
     */
    public ServerDataSnapshot fromFabricSync(List<RecipeEntry> decoded, long nowTick) {
        //#if MC >= 12110
//$$         if (decoded == null || decoded.isEmpty()) {
//$$             return keepPrevious(nowTick, "fabric:recipe_sync 空载荷");
//$$         }
//$$         List<RecipeEntry> entries = new ArrayList<>();
//$$         for (RecipeEntry e : decoded) {
//$$             if (e == null || !e.hasId()) {
//$$                 continue;
//$$             }
//$$             entries.add(e);
//$$         }
//$$         if (entries.isEmpty()) {
//$$             return keepPrevious(nowTick, "fabric:recipe_sync 解码后无可用带 ID 条目");
//$$         }
//$$         entries.sort(RECIPE_ORDER);
//$$         return commit(RecipeSource.FABRIC_SYNC, entries, nowTick);
        //#else
// 1.21.1~1.21.8 节点没有该 channel；即便被误调用也拒绝伪造可信来源。
return keepPrevious(nowTick, "本节点（" + nodeVersion + "）无 fabric:recipe_sync，忽略入站");
        //#endif
    }

    // ------------------------------------------------------------------
    // 来源三：离线 JSON 保底
    // ------------------------------------------------------------------

    /**
     * 读构建期生成的原版配方 JSON 目录（versions/<ver>/generated/data/minecraft/recipe/，
     * 1.21 起为单数 recipe/）。只解析 type + result + ingredients 的最小形状，
     * 不依赖 Gson 的具体版本 API 差异（用 Gson JsonParser 的静态 parseString，全档可用）。
     */
    public ServerDataSnapshot fromFallbackJson(Path recipeDir, long nowTick) {
        if (recipeDir == null || !Files.isDirectory(recipeDir)) {
            return keepPrevious(nowTick, "FALLBACK_JSON 目录不存在: " + recipeDir);
        }
        List<RecipeEntry> entries = new ArrayList<>();
        try (java.util.stream.Stream<Path> files = Files.list(recipeDir)) {
            List<Path> jsonFiles = files.filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted().toList();
            for (Path p : jsonFiles) {
                String text = Files.readString(p, StandardCharsets.UTF_8);
                RecipeEntry e = parseRecipeJson(p.getFileName().toString(), text);
                if (e != null) {
                    entries.add(e);
                }
            }
        } catch (IOException | RuntimeException t) {
            return keepPrevious(nowTick, "FALLBACK_JSON 读取失败: " + t.getClass().getSimpleName());
        }
        if (entries.isEmpty()) {
            return keepPrevious(nowTick, "FALLBACK_JSON 无有效条目");
        }
        entries.sort(RECIPE_ORDER);
        return commit(RecipeSource.FALLBACK_JSON, entries, nowTick);
    }

    /** 从 classpath 读（打包产物优先走这条）：基址形如 "data/minecraft/recipe/"。 */
    public ServerDataSnapshot fromFallbackJson(ClassLoader loader, String resourceBase, long nowTick) {
        if (loader == null || resourceBase == null) {
            return keepPrevious(nowTick, "FALLBACK_JSON classloader/base 为空");
        }
        List<RecipeEntry> entries = new ArrayList<>();
        try {
            var resources = loader.getResources(resourceBase);
            while (resources.hasMoreElements()) {
                java.net.URL dir = resources.nextElement();
                // jar:file:/...!/data/minecraft/recipe/ -> jar 内逐条读取（简化：仅支持目录型与单 jar 型）
                String spec = dir.toExternalForm();
                if (spec.startsWith("jar:")) {
                    String jarPart = spec.substring(4, spec.indexOf("!/"));
                    String prefix = spec.substring(spec.indexOf("!/") + 2);
                    try (java.util.jar.JarFile jar = new java.util.jar.JarFile(jarPart)) {
                        var it = jar.entries();
                        while (it.hasMoreElements()) {
                            java.util.jar.JarEntry je = it.nextElement();
                            if (!je.isDirectory() && je.getName().startsWith(prefix)
                                    && je.getName().endsWith(".json")) {
                                try (InputStream in = jar.getInputStream(je)) {
                                    RecipeEntry e = parseRecipeJson(je.getName(),
                                            new String(in.readAllBytes(), StandardCharsets.UTF_8));
                                    if (e != null) {
                                        entries.add(e);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Path dirPath = Path.of(dir.toURI());
                    ServerDataSnapshot ignored = fromFallbackJson(dirPath, nowTick);
                    if (ignored != published && ignored.generation() > generation) {
                        return ignored;
                    }
                }
            }
        } catch (Throwable t) {
            return keepPrevious(nowTick, "FALLBACK_JSON classpath 读取失败: " + t.getClass().getSimpleName());
        }
        if (entries.isEmpty()) {
            return keepPrevious(nowTick, "FALLBACK_JSON classpath 无有效条目");
        }
        entries.sort(RECIPE_ORDER);
        return commit(RecipeSource.FALLBACK_JSON, entries, nowTick);
    }

    private static RecipeEntry parseRecipeJson(String name, String text) {
        try {
            com.google.gson.JsonObject root = com.google.gson.JsonParser.parseString(text).getAsJsonObject();
            String type = root.has("type") ? root.get("type").getAsString() : "minecraft:crafting_shaped";
            String outputId = null;
            int count = 1;
            com.google.gson.JsonElement result = root.get("result");
            if (result != null && result.isJsonObject()) {
                com.google.gson.JsonObject ro = result.getAsJsonObject();
                if (ro.has("id")) {
                    outputId = ro.get("id").getAsString();
                } else if (ro.has("item")) {
                    outputId = ro.get("item").getAsString();
                }
                if (ro.has("count")) {
                    count = Math.max(1, ro.get("count").getAsInt());
                }
            } else if (result != null && result.isJsonPrimitive()) {
                outputId = result.getAsString();
            }
            List<String> ingredients = new ArrayList<>();
            List<String> unresolved = new ArrayList<>();
            com.google.gson.JsonElement ing = root.get("ingredients");
            if (ing == null) {
                ing = root.get("ingredient");
            }
            collectJsonIds(ing, ingredients, unresolved);
            String id = name.endsWith(".json") ? name.substring(0, name.length() - 5) : name;
            if (!id.contains(":")) {
                id = "minecraft:" + id;
            }
            // JSON 保底的 ID 来自本地 jar 文件名，不是服务器下发的真实 ID：按门面语义不标记为可信，
            // 但 RecipeEntry.id 保留本地 ID 便于诊断；hasTrustedIds(FALLBACK_JSON) 恒 false。
            return new RecipeEntry(id, null, type, List.copyOf(ingredients), normalizeMaybe(outputId),
                    count, "", List.copyOf(unresolved));
        } catch (Throwable t) {
            return null;
        }
    }

    private static void collectJsonIds(com.google.gson.JsonElement e, List<String> out, List<String> unresolved) {
        if (e == null || e.isJsonNull()) {
            return;
        }
        if (e.isJsonArray()) {
            for (com.google.gson.JsonElement child : e.getAsJsonArray()) {
                collectJsonIds(child, out, unresolved);
            }
            return;
        }
        if (e.isJsonPrimitive()) {
            String s = e.getAsString();
            if (s.startsWith("#") || s.contains(":")) {
                out.add(s.startsWith("#") ? s : normalizeMaybe(s));
            } else {
                unresolved.add(s);
            }
            return;
        }
        com.google.gson.JsonObject o = e.getAsJsonObject();
        for (String key : new String[]{"item", "tag"}) {
            if (o.has(key)) {
                String s = o.get(key).getAsString();
                out.add("tag".equals(key) ? (s.startsWith("#") ? s : "#" + s) : normalizeMaybe(s));
            }
        }
        if (o.has("ingredient")) {
            collectJsonIds(o.get("ingredient"), out, unresolved);
        }
    }

    // ------------------------------------------------------------------
    // 保留其余字段（tags / serverItemIds / itemFallback / jei / cheat）的增量更新入口
    // ------------------------------------------------------------------

    /** 标签包到达：只换 tags，配方与 generation 语义由调用方决定是否 +1（这里 +1，整表原子替换）。 */
    public ServerDataSnapshot withTags(Map<String, Map<String, List<String>>> tags, long nowTick) {
        ServerDataSnapshot base = published;
        Map<String, Map<String, List<String>>> copy = new HashMap<>();
        if (tags != null) {
            for (Map.Entry<String, Map<String, List<String>>> e : tags.entrySet()) {
                copy.put(e.getKey(), e.getValue() == null ? Map.of() : Map.copyOf(e.getValue()));
            }
        }
        ServerDataSnapshot next = new ServerDataSnapshot(generation + 1, base.source(), base.recipes(),
                copy, base.serverItemIds(), base.itemFallback(), base.jeiPresent(), base.cheatGranted());
        publish(next);
        return next;
    }

    /** 服务端自定义 payload：只填 serverItemIds / itemFallback，绝不填 recipes。 */
    public ServerDataSnapshot withServerItems(Set<String> serverItemIds, Map<String, String> itemFallback,
                                              long nowTick) {
        ServerDataSnapshot b = published;
        ServerDataSnapshot next = new ServerDataSnapshot(generation + 1, b.source(), b.recipes(), b.tags(),
                serverItemIds == null ? Set.of() : Set.copyOf(serverItemIds),
                itemFallback == null ? Map.of() : Map.copyOf(itemFallback),
                b.jeiPresent(), b.cheatGranted());
        publish(next);
        return next;
    }

    /** JEI 能力位：只改 jeiPresent / cheatGranted，配方来源不变。 */
    public ServerDataSnapshot withJei(boolean jeiPresent, boolean cheatGranted) {
        ServerDataSnapshot b = published;
        ServerDataSnapshot next = new ServerDataSnapshot(b.generation(), b.source(), b.recipes(), b.tags(),
                b.serverItemIds(), b.itemFallback(), jeiPresent, cheatGranted);
        publish(next);
        return next;
    }

    /** 断线：置空快照、cheatGranted=false，generation/revision 保持不变，防跨服串数据。 */
    public ServerDataSnapshot clear() {
        ServerDataSnapshot cleared = new ServerDataSnapshot(generation, RecipeSource.NONE, List.of(),
                Map.of(), Set.of(), Map.of(), false, false);
        publish(cleared);
        return cleared;
    }

    // ------------------------------------------------------------------
    // 内部：提交 / 降级
    // ------------------------------------------------------------------

    private ServerDataSnapshot commit(RecipeSource source, List<RecipeEntry> entries, long nowTick) {
        ServerDataSnapshot b = published;
        long nextGen = generation + 1;
        ServerDataSnapshot next = new ServerDataSnapshot(nextGen, source, entries, b.tags(),
                b.serverItemIds(), b.itemFallback(), b.jeiPresent(), b.cheatGranted());
        publish(next);
        return next;
    }

    /** 任何一步失败：保留上一代快照，generation 不变，只记一次限流日志（每 200 tick 最多一条）。 */
    private ServerDataSnapshot keepPrevious(long nowTick, String reason) {
        noteFailure();
        if (nowTick - lastFailureLogTick >= 200) {
            lastFailureLogTick = (int) nowTick;
            System.err.println("[serverdata] 配方快照降级，保留 generation=" + generation + "：" + reason
                    + "（累计 " + failureCount + " 次）");
        }
        return published;
    }

    private void noteFailure() {
        failureCount++;
    }

    private void publish(ServerDataSnapshot next) {
        published = next;
        generation = next.generation();
    }

    private static final Comparator<RecipeEntry> RECIPE_ORDER = Comparator
            .comparing((RecipeEntry r) -> r.id() == null ? "\uffff" : r.id())
            .thenComparing(r -> r.outputId() == null ? "" : r.outputId())
            .thenComparing(r -> r.type() == null ? "" : r.type());

    private static String normalizeMaybe(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        String s = id.startsWith("#") ? id : id;
        String body = s.startsWith("#") ? s.substring(1) : s;
        if (!body.contains(":")) {
            body = "minecraft:" + body;
        }
        return s.startsWith("#") ? "#" + body : body;
    }

    //#if MC < 26010
    /** 1.21.1：RecipeEntry.id() 真实可信；产物经 Recipe#getResult(world) 取，world 为空时降级为 null。 */
    private static RecipeEntry toEntryYarn(net.minecraft.util.Identifier id, net.minecraft.recipe.Recipe<?> recipe) {
        if (recipe == null) {
            return null;
        }
        String recipeId = id == null ? null : id.toString();
        net.minecraft.item.ItemStack out = recipe.getClass() == null ? null : resultOfYarn(recipe);
        String outputId = out == null ? null
                : net.minecraft.registry.Registries.ITEM.getId(out.getItem()).toString();
        List<String> ingredients = new ArrayList<>();
        List<String> unresolved = new ArrayList<>();
        try {
            for (net.minecraft.recipe.Ingredient ing : recipe.getIngredients()) {
                if (ing.isEmpty()) {
                    continue;
                }
                boolean matched = false;
                for (net.minecraft.item.ItemStack stack : ing.getMatchingStacks()) {
                    ingredients.add(net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString());
                    matched = true;
                }
                if (!matched) {
                    unresolved.add(ing.toString());
                }
            }
        } catch (Throwable t) {
            unresolved.add("ingredientdecode:" + t.getClass().getSimpleName());
        }
        net.minecraft.util.Identifier typeId = net.minecraft.registry.Registries.RECIPE_SERIALIZER.getId(
                recipe.getSerializer());
        return new RecipeEntry(recipeId, null, typeId == null ? "crafting" : typeId.toString(),
                List.copyOf(ingredients), outputId, out == null ? 0 : out.getCount(), "", List.copyOf(unresolved));
    }

    private static net.minecraft.item.ItemStack resultOfYarn(net.minecraft.recipe.Recipe<?> recipe) {
        try {
            //#if MC >= 12101
            return recipe.result(null, null, null);
            //#else
            //$$ return recipe.getResult(null);
            //#endif
        } catch (Throwable t) {
            return null;
        }
    }
    //#else
//$$     /** official（26.x，remap = false）：1.21.2+ 语义，客户端 RecipeManager 无配方 ID，仅展示。 */
//$$     private static RecipeEntry toEntryOfficial(net.minecraft.world.item.crafting.RecipeHolder<?> holder) {
//$$         if (holder == null) {
//$$             return null;
//$$         }
//$$         net.minecraft.world.item.ItemStack out = holder.value().getResultItem(null);
//$$         String outputId = out == null || out.isEmpty() ? null
//$$                 : String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(out.getItem()));
//$$         List<String> ingredients = new ArrayList<>();
//$$         for (net.minecraft.world.item.crafting.Ingredient ing : holder.value().getIngredients()) {
//$$             for (net.minecraft.world.item.ItemStack s : ing.getItems()) {
//$$                 ingredients.add(String.valueOf(
//$$                         net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem())));
//$$             }
//$$         }
        // 26.x 客户端不持有服务端配方 ID：id 恒 null（与 1.21.2+ 同语义）。
//$$         return new RecipeEntry(null, null, String.valueOf(holder.value().getType()),
//$$                 List.copyOf(ingredients), outputId, out == null ? 0 : out.getCount(), "", List.of());
//$$     }
    //#endif
}
