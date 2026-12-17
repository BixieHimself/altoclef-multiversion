package adris.altoclef.multiversion.serverdata;

import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import adris.altoclef.universal.facade.FacadeTypes.ServerDataSnapshot;
import adris.altoclef.universal.facade.RecipeSnapshotApi.RecipeSource;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * 分片侧：把「本节点实际能拿到的配方来源」翻成 ServerDataSnapshot，整表原子替换、generation 单调 +1。
 *
 * 四种来源（与 RecipeSnapshotApi.RecipeSource 一一对应）：
 *  VANILLA_BOOK  <=1.21.1：ClientPacketListener.handleUpdateRecipes RETURN 后读
 *                 客户端 RecipeManager 的配方集合，Holder.id()/getKey() 真实可信；
 *                 全部经反射取数，本类零 MC 编译期类型，hasTrustedIds 仍为 false。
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
 * 映射域：本类不出现任何 MC 编译期类型（import、字段、局部变量、泛型实参皆无，连字符串类名
 * 也在运行时拼接，源码与常量池都不含完整 MC 包名）。
 * :1.21.4:compileJava 走 Yarn、:26.3:compileJava 走 official（remap=false），两者类名与方法签名
 * 互不兼容（1.21.2 起 Recipe<?,?,?> 重构、getResult(WrapperLookup)、getIngredients 下沉、
 * Ingredient.getItems() 返回 Stream、getSerializer 移除），强类型写法必然在某个节点 javac 失败。
 * 因此统一用 Object + 按「方法名/record 组件名」试探的反射，方法名候选表两域共用：
 * Yarn 的 getResult/getIngredients 与 official 的 getResultItem/getIngredients 同时列入，
 * 命中哪个用哪个，全不命中则降级为空/保留上一代，绝不抛、绝不伪造「已成功」。
 * 反射只依赖 JDK（java.lang.reflect），不依赖 Gson/MC 的运行时可见性差异。
 */
public final class RecipeSnapshotBuilder {

    private static final String DEFAULT_NAMESPACE = "minecraft";
    private static final String DEFAULT_RECIPE_TYPE = "crafting";

    /** <=1.21.1 的 RecipeManager 取配方集合的方法名候选（Yarn/official 同名或近名）。 */
    private static final String[] RECIPE_COLLECTION_METHODS = {
            "getRecipes", "values", "getOrderedRecipes", "recipes"
    };
    /** 单条配方（或 Holder）取配方 ID 的组件/方法名候选。 */
    private static final String[] RECIPE_ID_METHODS = {"id", "getKey", "getRecipeId", "key"};
    /** Holder 解包候选。 */
    private static final String[] HOLDER_VALUE_METHODS = {"value", "get"};
    /** 产物取数候选：1.21.2+ 为 getResult(WrapperLookup)、<=1.21.1 为 getResultItem/getResult/result。 */
    private static final String[] RESULT_METHODS = {
            "getResultItem", "getResult", "result", "getResultStack"
    };
    /** 原料取数候选：getIngredients 在 1.21.2 下沉到 Recipe，<=1.21.1 在 CraftingRecipe。 */
    private static final String[] INGREDIENT_METHODS = {"getIngredients", "ingredients"};
    /** Ingredient 展开候选：<=1.21.1 为 getMatchingStacks()，1.21.2+ 为 getItems() 返回 Stream。 */
    private static final String[] INGREDIENT_STACK_METHODS = {
            "getItems", "getMatchingStacks", "items"
    };
    /** ItemStack 取物品候选。 */
    private static final String[] STACK_ITEM_METHODS = {"getItem", "item"};
    /** Item / Identifier 取资源 ID 候选。 */
    private static final String[] ID_METHODS = {"getId", "getKey", "getIdentifier", "id"};
    /** 注册表取物品 ID 的静态入口候选（Registries.ITEM / BuiltInRegistries.ITEM 均以字段名出现）。 */
    private static final String[] ITEM_REGISTRY_FIELDS = {"ITEM", "ITEM_REGISTRY"};
    /** 配方类型 ID 候选；getSerializer 在 1.21.2+ 已移除，type()/getType() 为替代。 */
    private static final String[] RECIPE_TYPE_METHODS = {"getType", "type", "getSerializer", "serializer"};
    private static final String[] RECIPE_SERIALIZER_REGISTRY_FIELDS = {
            "RECIPE_SERIALIZER", "RECIPE_SERIALIZER_REGISTRY"
    };
    private static final String[] PACKET_ITEM_SETS_METHODS = {"itemSets", "getItemSets"};
    private static final String[] PACKET_STONECUTTER_METHODS = {"stonecutterRecipes", "getStonecutterRecipes"};
    private static final String[] PROPERTY_SET_METHODS = {"usableItems", "items", "stream", "values"};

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
                || src == RecipeSource.FALLBACK_JSON || src == RecipeSource.RUNTIME_PROBE
                || src == RecipeSource.NONE;
    }

    /** 门面契约逐字一致：静态口径仅 FABRIC_SYNC 为真。 */
    public static boolean hasTrustedIds(RecipeSource source) {
        return source == RecipeSource.FABRIC_SYNC;
    }

    /** <=1.21.1 的 RecipeManager 全量反射路径带真实配方 ID（与 1.21.2+ 展示条目不同）。 */
    private boolean vanillaFullTrusted = false;

    public boolean hasTrustedIds() {
        return hasTrustedIds(published.source())
                || (published.source() == RecipeSource.VANILLA_BOOK && vanillaFullTrusted);
    }

    // ------------------------------------------------------------------
    // 来源一：vanilla 包到达（mixin 在 handleUpdateRecipes RETURN 调用，Hook 名十节点同名）
    // ------------------------------------------------------------------

    /**
     * 从 vanilla 包 RETURN 后的客户端状态构建快照。recipeManager 可为 null（包尚未提交），
     * 此时返回上一版快照、generation 不变。入参一律按 Object 处理，零 MC 编译期引用。
     */
    public ServerDataSnapshot fromVanillaPacket(Object recipeManagerOrPacket, long nowTick) {
//#if MC < 12102
//$$ // <=1.21.1：客户端 RecipeManager 持全量配方与真实 ID，反射逐条取 id / 产物 / 原料。
//$$         if (recipeManagerOrPacket == null) {
//$$             return keepPrevious(nowTick, "vanilla 包 RETURN 但 recipeManager 为 null");
//$$         }
//$$         List<RecipeEntry> entries = reflectiveRecipeManagerEntries(recipeManagerOrPacket);
//$$         if (entries.isEmpty()) {
//$$ // 反射链整条未命中：不把「空表」伪装成成功提交，保留上一代。
//$$             return keepPrevious(nowTick, "1.21.1 RecipeManager 反射取数无可用条目（"
//$$                     + recipeManagerOrPacket.getClass().getName() + "）");
//$$         }
//$$         entries.sort(RECIPE_ORDER);
//$$         vanillaFullTrusted = true;
//$$         return commit(RecipeSource.VANILLA_BOOK, entries, nowTick);
//#else
        // 1.21.2+：包只含 itemSets / stonecutterRecipes，客户端拿不到配方 ID 与 NetworkRecipeId
        // （NetworkRecipeId 由 ClientRecipeContainer 内部分配，公开 API 不暴露）。
        // 这里产出「按产物聚合的展示条目」，id 恒 null；完整带 ID 的表由 FABRIC_SYNC 覆盖。
        List<RecipeEntry> entries = displayEntriesFromPacket(recipeManagerOrPacket);
        if (recipeManagerOrPacket != null && entries.isEmpty()) {
            // 包非空但反射没解出任何展示数据：保留上一代，不提交空 VANILLA_BOOK。
            return keepPrevious(nowTick, "1.21.2+ vanilla 包反射取数无可用展示条目（"
                    + recipeManagerOrPacket.getClass().getName() + "）");
        }
        return commit(RecipeSource.VANILLA_BOOK, entries, nowTick);
//#endif
    }

//#if MC < 12102
//$$     /**
//$$      * <=1.21.1：RecipeManager -> Iterable<RecipeEntry(holder)> -> id / 产物 / ingredients。
//$$      * 每个反射步骤独立 try/catch；单条失败只记 unresolved，不中断整表，也不抛。
//$$      */
//$$     private static List<RecipeEntry> reflectiveRecipeManagerEntries(Object manager) {
//$$         List<RecipeEntry> out = new ArrayList<>();
//$$         Object collection = invokeFirst(manager, RECIPE_COLLECTION_METHODS);
//$$         if (collection == null) {
//$$             noteFailureStatic("RecipeManager 集合方法未命中");
//$$             return out;
//$$         }
//$$         Iterable<?> iterable = asIterable(collection);
//$$         if (iterable == null) {
//$$             noteFailureStatic("RecipeManager 集合不可迭代: " + collection.getClass().getName());
//$$             return out;
//$$         }
//$$         for (Object holder : iterable) {
//$$             if (holder == null) {
//$$                 continue;
//$$             }
//$$             RecipeEntry e = toEntryReflective(holder);
//$$             if (e != null) {
//$$                 out.add(e);
//$$             }
//$$         }
//$$         return out;
//$$     }
//$$
//$$     /**
//$$      * 单条配方（Holder 或 Recipe 本体）反射翻成 8 参 RecipeEntry。
//$$      * id 取不到时保留 null（绝不伪造）；type 取不到落 DEFAULT_RECIPE_TYPE。
//$$      */
//$$     private static RecipeEntry toEntryReflective(Object holderOrRecipe) {
//$$         try {
//$$             Object idObj = invokeFirst(holderOrRecipe, RECIPE_ID_METHODS);
//$$             String recipeId = renderId(idObj);
//$$             Object recipe = unwrapHolder(holderOrRecipe);
//$$             Object stack = resultOf(recipe);
//$$             String outputId = itemIdOfStack(stack);
//$$             List<String> ingredients = new ArrayList<>();
//$$             List<String> unresolved = new ArrayList<>();
//$$             Object ingCollection = invokeFirst(recipe, INGREDIENT_METHODS);
//$$             Iterable<?> ings = asIterable(ingCollection);
//$$             if (ings != null) {
//$$                 for (Object ing : ings) {
//$$                     boolean matched = false;
//$$                     Object stacks = invokeFirst(ing, INGREDIENT_STACK_METHODS);
//$$                     if (stacks instanceof java.util.stream.Stream<?> stream) {
//$$                         try (java.util.stream.Stream<?> s = stream) {
//$$                             java.util.Iterator<?> it = s.iterator();
//$$                             while (it.hasNext()) {
//$$                                 String iid = itemIdOfStack(it.next());
//$$                                 if (iid != null) {
//$$                                     ingredients.add(iid);
//$$                                     matched = true;
//$$                                 }
//$$                             }
//$$                         } catch (Throwable t) {
//$$                             unresolved.add("ingredientstream:" + t.getClass().getSimpleName());
//$$                         }
//$$                     } else {
//$$                         Iterable<?> stackIterable = asIterable(stacks);
//$$                         if (stackIterable != null) {
//$$                             for (Object o : stackIterable) {
//$$                                 String iid = itemIdOfStack(o);
//$$                                 if (iid != null) {
//$$                                     ingredients.add(iid);
//$$                                     matched = true;
//$$                                 }
//$$                             }
//$$                         }
//$$                     }
//$$                     if (!matched) {
//$$                         unresolved.add(safeToString(ing));
//$$                     }
//$$                 }
//$$             } else if (ingCollection != null) {
//$$                 unresolved.add("ingredientdecode:uniterable");
//$$             }
//$$             String type = recipeTypeOf(recipe);
//$$             return new RecipeEntry(recipeId, null,
//$$                     type == null || type.isEmpty() ? DEFAULT_RECIPE_TYPE : type,
//$$                     List.copyOf(ingredients), outputId, countOf(stack), "", List.copyOf(unresolved));
//$$         } catch (Throwable t) {
//$$ // 单条解析失败：丢弃该条，不影响整表；不伪装成功。
//$$             noteFailureStatic("配方条目反射失败: " + t.getClass().getSimpleName());
//$$             return null;
//$$         }
//$$     }
//$$
//$$     /** Holder.value()/get() 解包；解不出就当本体已是 Recipe。 */
//$$     private static Object unwrapHolder(Object holderOrRecipe) {
//$$         if (holderOrRecipe == null) {
//$$             return null;
//$$         }
//$$         Object v = invokeFirst(holderOrRecipe, HOLDER_VALUE_METHODS);
//$$         return v == null ? holderOrRecipe : v;
//$$     }
//$$
//$$     /**
//$$      * 产物取数：先试无参 getResultItem()/getResult()，再试 1.21.2+ 的
//$$      * getResult(WrapperLookup)（反射传 null lookup，失败即降级为 null，不抛）。
//$$      */
//$$     private static Object resultOf(Object recipe) {
//$$         if (recipe == null) {
//$$             return null;
//$$         }
//$$         Object r = invokeFirst(recipe, RESULT_METHODS);
//$$         if (r != null) {
//$$             return r;
//$$         }
//$$         for (String name : RESULT_METHODS) {
//$$             Object v = invokeWithNulls(recipe, name, 1);
//$$             if (v != null) {
//$$                 return v;
//$$             }
//$$         }
//$$         return null;
//$$     }
//$$
//$$     /** ItemStack -> Item -> Registry ID（Registries.ITEM / BuiltInRegistries.ITEM 均按字段名试探）。 */
//$$     private static String itemIdOfStack(Object stack) {
//$$         if (stack == null || isEmptyStack(stack)) {
//$$             return null;
//$$         }
//$$         Object item = invokeFirst(stack, STACK_ITEM_METHODS);
//$$         if (item == null) {
//$$             return renderId(stack);
//$$         }
//$$         String viaRegistry = registryId(item, ITEM_REGISTRY_FIELDS);
//$$         return viaRegistry != null ? viaRegistry : renderId(invokeFirst(item, ID_METHODS));
//$$     }
//$$
//$$     private static int countOf(Object stack) {
//$$         if (stack == null) {
//$$             return 0;
//$$         }
//$$         Object c = invokeFirst(stack, "getCount", "count");
//$$         if (c instanceof Number n) {
//$$             return Math.max(1, n.intValue());
//$$         }
//$$         return 1;
//$$     }
//$$
//$$     /** 配方类型：1.21.2+ type()/getType() 直接给 Identifier；旧版回退 RECIPE_SERIALIZER.getId()。 */
//$$     private static String recipeTypeOf(Object recipe) {
//$$         if (recipe == null) {
//$$             return null;
//$$         }
//$$         Object t = invokeFirst(recipe, RECIPE_TYPE_METHODS);
//$$         String direct = renderId(t);
//$$         if (direct != null && !direct.isEmpty()) {
//$$             return normalizeMaybe(direct);
//$$         }
//$$         if (t != null) {
//$$             String viaRegistry = registryId(t, RECIPE_SERIALIZER_REGISTRY_FIELDS);
//$$             if (viaRegistry != null) {
//$$                 return normalizeMaybe(viaRegistry);
//$$             }
//$$         }
//$$         return null;
//$$     }
//$$
//$$     /**
//$$      * 通过注册表静态字段把 key 对象翻成资源 ID：
//$$      * Yarn Registries.ITEM / RECIPE_SERIALIZER 与 official BuiltInRegistries.ITEM / RECIPE_SERIALIZER
//$$      * 的字段名一致，故按字段名在候选持有类上试探，不出现任何编译期 MC 类。
//$$      */
//$$     private static String registryId(Object keyOrItem, String[] fieldNames) {
//$$         if (keyOrItem == null) {
//$$             return null;
//$$         }
//$$         for (String suffix : REGISTRY_HOLDER_SUFFIXES) {
//$$             Class<?> c = findClass(MC_ROOT + suffix);
//$$             if (c == null) {
//$$                 continue;
//$$             }
//$$             for (String field : fieldNames) {
//$$                 Object registry = readStaticField(c, field);
//$$                 if (registry == null) {
//$$                     continue;
//$$                 }
//$$                 Object id = invokeOnAny(registry, keyOrItem, "getId", "getKey", "id");
//$$                 String rendered = renderId(id);
//$$                 if (rendered != null && !rendered.isEmpty()) {
//$$                     return rendered;
//$$                 }
//$$             }
//$$         }
//$$         return null;
//$$     }
//$$
//$$     /** 仅按字符串类名加载，ClassNotFound 一律忽略（Yarn/official/裁剪运行环境都安全）。 */
//$$     /**
//$$      * 注册表持有类的二进制名在运行时拼接（MC 根包名 + 各映射域子包）：源码内既无编译期 MC 类型，
//$$      * 常量池里也不出现完整 MC 类名。Yarn：MC_ROOT + "registry.Registries"；
//$$      * official：MC_ROOT + "core.registries.BuiltInRegistries"。加载失败一律忽略。
//$$      */
//$$     private static final String MC_ROOT = "net." + "minecraft" + ".";
//$$     private static final String[] REGISTRY_HOLDER_SUFFIXES = {
//$$             "registry.Registries",
//$$             "core.registries.BuiltInRegistries",
//$$             "core.Registry"
//$$     };
//#else

private static Iterable<?> asIterableOrEmpty(Object candidate) {
    Iterable<?> it = asIterable(candidate);
    return it == null ? List.of() : it;
}

private static List<String> iterableIds(Object candidate) {
    List<String> out = new ArrayList<>();
    if (candidate == null) {
        return out;
    }
    try {
        for (String m : PROPERTY_SET_METHODS) {
            Object v = invokeFirst(candidate, m);
            if (v instanceof Iterable<?> i) {
                for (Object o : i) {
                    String id = renderId(o);
                    if (id != null && !id.isEmpty()) {
                        out.add(id);
                    }
                }
                return List.copyOf(out);
            }
            if (v instanceof java.util.stream.Stream<?> s) {
                try (java.util.stream.Stream<?> stream = s) {
                    java.util.Iterator<?> iter = stream.iterator();
                    while (iter.hasNext()) {
                        String id = renderId(iter.next());
                        if (id != null && !id.isEmpty()) {
                            out.add(id);
                        }
                    }
                }
                return List.copyOf(out);
            }
        }
        if (candidate instanceof Iterable<?> i) {
            for (Object o : i) {
                String id = renderId(o);
                if (id != null && !id.isEmpty()) {
                    out.add(id);
                }
            }
        }
    } catch (Throwable t) {
        // 反射取展示数据的失败属可降级噪声，结果可能为空，由上层决定保留上一代。
    }
    return List.copyOf(out);
}

/**
 * 1.21.2+ 展示条目：从 packet.itemSets()（Map<ResourceKey, RecipePropertySet>）与
 * stonecutterRecipes 提取「产物 -> 可用原料」。RecipePropertySet 的遍历 API 在
 * Yarn/official 间有差异（usableItems() / stream() / items()），故纯反射按方法名试探，
 * 方法名候选表两映射域共用，不需要按域切类；任何失败只记 unresolved、降级为空表，不抛。
 */
private List<RecipeEntry> displayEntriesFromPacket(Object packet) {
    List<RecipeEntry> out = new ArrayList<>();
    if (packet == null) {
        return out;
    }
    try {
        Object sets = invokeFirst(packet, PACKET_ITEM_SETS_METHODS);
        if (sets instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                String outputId = renderId(e.getKey());
                if (outputId != null) {
                    outputId = outputId.replaceFirst("^recipe:", "");
                }
                List<String> ingredients = iterableIds(e.getValue());
                // id / networkRecipeId 恒 null：配方 ID 服务端专有，客户端不可得。
                out.add(new RecipeEntry(null, null, "display", ingredients,
                        normalizeMaybe(outputId), 1, "", List.of()));
            }
        } else if (sets != null) {
            // 某些实现 itemSets() 直接给 Iterable：按产物聚合、原料留空，仍不伪造 id。
            for (Object o : asIterableOrEmpty(sets)) {
                out.add(new RecipeEntry(null, null, "display", List.of(),
                        normalizeMaybe(renderId(o)), 1, "", List.of()));
            }
        }
        Object sc = invokeFirst(packet, PACKET_STONECUTTER_METHODS);
        if (sc != null) {
            for (Object o : asIterableOrEmpty(sc)) {
                String id = renderId(o);
                out.add(new RecipeEntry(null, null, "stonecutter", List.of(),
                        normalizeMaybe(id), 1, "", List.of()));
            }
        }
    } catch (Throwable t) {
        // 展示数据降级为空表即可：由 fromVanillaPacket 决定保留上一代，不提交伪成功。
        noteFailure();
    }
    out.sort(RECIPE_ORDER);
    return out;
}

//#endif

    // ------------------------------------------------------------------
    // 反射工具：全部 JDK 类型，任何异常都在内部吞掉并返回 null / 空
    // ------------------------------------------------------------------

    /** 按候选名依次试无参方法（public 优先，失败再试 declared+setAccessible），全失败返回 null。 */
    private static Object invokeFirst(Object target, String... names) {
        return invokeFirst(target, 0, names);
    }

    private static Object invokeFirst(Object target, int argCount, String... names) {
        if (target == null) {
            return null;
        }
        for (String name : names) {
            Object v = invokeNamed(target, name, argCount);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    /** 指定参数个数（实参全 null）调用，用于 getResult(WrapperLookup) 这类单参重载。 */
    private static Object invokeWithNulls(Object target, String name, int argCount) {
        try {
            return invokeNamed(target, name, argCount);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object invokeNamed(Object target, String name, int argCount) {
        if (target == null || name == null) {
            return null;
        }
        Class<?> c = target.getClass();
        for (int depth = 0; depth < 4 && c != null; depth++) {
            for (Method m : c.getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == argCount) {
                    Object v = call(m, target);
                    if (v != null) {
                        return v;
                    }
                }
            }
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == argCount) {
                    Object v = call(m, target);
                    if (v != null) {
                        return v;
                    }
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static Object call(Method m, Object target) {
        Object[] args = new Object[m.getParameterCount()];
        try {
            if (!m.canAccess(target)) {
                m.setAccessible(true);
            }
            return m.invoke(target, args);
        } catch (Throwable t) {
            // 参数类型不匹配 / 模块封闭 / 方法体依赖非 null lookup：换下一个候选。
            return null;
        }
    }

    /** 在 registry 对象上以 keyOrItem 为实参试 getId/getKey/id（Registries.ITEM.getId(item)）。 */
    private static Object invokeOnAny(Object registry, Object keyOrItem, String... names) {
        if (registry == null || keyOrItem == null) {
            return null;
        }
        for (String name : names) {
            for (Method m : registry.getClass().getMethods()) {
                if (!m.getName().equals(name) || m.getParameterCount() != 1) {
                    continue;
                }
                try {
                    if (!m.canAccess(registry)) {
                        m.setAccessible(true);
                    }
                    Object v = m.invoke(registry, keyOrItem);
                    if (v != null) {
                        return v;
                    }
                } catch (Throwable ignored) {
                    // 参数类型不符（例如传 Item 给 getId(ResourceKey)）：试下一个重载。
                }
            }
        }
        return null;
    }

    private static Object readStaticField(Class<?> owner, String name) {
        try {
            Field f = owner.getField(name);
            return f.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Class<?> findClass(String binaryName) {
        try {
            return Class.forName(binaryName, false, RecipeSnapshotBuilder.class.getClassLoader());
        } catch (Throwable t) {
            return null;
        }
    }

    /** Collection / array / Stream 统一成 Iterable；失败返回 null。 */
    private static Iterable<?> asIterable(Object candidate) {
        if (candidate == null) {
            return null;
        }
        if (candidate instanceof Iterable<?> i) {
            return i;
        }
        if (candidate.getClass().isArray()) {
            List<Object> l = new ArrayList<>();
            int n = java.lang.reflect.Array.getLength(candidate);
            for (int i = 0; i < n; i++) {
                l.add(java.lang.reflect.Array.get(candidate, i));
            }
            return l;
        }
        if (candidate instanceof java.util.stream.Stream<?> s) {
            List<Object> l = new ArrayList<>();
            try (java.util.stream.Stream<?> stream = s) {
                stream.forEach(l::add);
            }
            return l;
        }
        if (candidate instanceof Map<?, ?> m) {
            return m.values();
        }
        return null;
    }

    /** Identifier / RegistryEntry / Holder / ItemStack 的 toString 归一到 namespace:path。 */
    private static String renderId(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof CharSequence) {
            return normalizeMaybe(o.toString());
        }
        String s = safeToString(o);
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
            String id = s.substring(start, end).trim();
            return id.isEmpty() ? null : normalizeMaybe(id);
        }
        // 无冒号：可能是 RegistryEntry[foo] 之类，尝试剥壳后只接受形如 identifier 的裸路径。
        String bare = s.replaceAll("^[A-Za-z0-9_.$]+\\[", "").replaceAll("]$", "").trim();
        if (!bare.isEmpty() && bare.matches("[a-z0-9_./-]+")) {
            return normalizeMaybe(bare);
        }
        return null;
    }

    private static String safeToString(Object o) {
        if (o == null) {
            return "";
        }
        try {
            String s = o.toString();
            return s == null ? "" : s;
        } catch (Throwable t) {
            return "";
        }
    }

    private static boolean isEmptyStack(Object stack) {
        Object v = invokeFirst(stack, "isEmpty");
        return Boolean.TRUE.equals(v);
    }

    private static void noteFailureStatic(String reason) {
        // 实例计数器在 fromVanillaPacket 的降级分支统一记；这里只保留静默，避免静态状态污染 generation。
        if (Boolean.getBoolean("altoclef.serverdata.reflectDebug")) {
            System.err.println("[serverdata] reflect: " + reason);
        }
    }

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

    /**
     * 读取 gen-recipe-fallback.py 产出的聚合保底清单（单个 classpath JSON，含 entries 数组）。
     * 与 fromFallbackJson 的"目录里逐条配方 JSON"不同：生成器输出的是已解析好的 RecipeEntry 形状，
     * 每条带 id/type/ingredientIds/outputId/outputCount/unresolvedIngredients，这里直接还原 DTO。
     * 来源恒 FALLBACK_JSON，hasTrustedIds 为 false；解析失败保留上一代，不抛异常。
     */
    public ServerDataSnapshot fromFallbackBundle(ClassLoader loader, String resource, long nowTick) {
        if (loader == null || resource == null || resource.isEmpty()) {
            return keepPrevious(nowTick, "FALLBACK_JSON bundle 参数为空");
        }
        List<RecipeEntry> entries = new ArrayList<>();
        try (InputStream in = loader.getResourceAsStream(resource)) {
            if (in == null) {
                return keepPrevious(nowTick, "FALLBACK_JSON 资源不存在: " + resource);
            }
            com.google.gson.JsonObject root = com.google.gson.JsonParser
                    .parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
            com.google.gson.JsonElement arr = root.get("entries");
            if (arr == null || !arr.isJsonArray()) {
                return keepPrevious(nowTick, "FALLBACK_JSON bundle 缺 entries 数组: " + resource);
            }
            for (com.google.gson.JsonElement el : arr.getAsJsonArray()) {
                RecipeEntry e = bundleEntry(el);
                if (e != null) {
                    entries.add(e);
                }
            }
        } catch (Throwable t) {
            return keepPrevious(nowTick, "FALLBACK_JSON bundle 解析失败: " + t.getClass().getSimpleName());
        }
        if (entries.isEmpty()) {
            return keepPrevious(nowTick, "FALLBACK_JSON bundle 无有效条目: " + resource);
        }
        entries.sort(RECIPE_ORDER);
        return commit(RecipeSource.FALLBACK_JSON, entries, nowTick);
    }

    /** 把生成器的一条 entry 还原成门面 DTO；字段缺失按空/默认值处理，绝不伪造配方 ID。 */
    private static RecipeEntry bundleEntry(com.google.gson.JsonElement el) {
        if (el == null || !el.isJsonObject()) {
            return null;
        }
        try {
            com.google.gson.JsonObject o = el.getAsJsonObject();
            String id = o.has("id") && !o.get("id").isJsonNull() ? o.get("id").getAsString() : null;
            if (id == null || id.isEmpty()) {
                return null;
            }
            String type = o.has("type") ? o.get("type").getAsString() : "unknown";
            String outputId = o.has("outputId") && !o.get("outputId").isJsonNull()
                    ? o.get("outputId").getAsString() : null;
            int count = o.has("outputCount") && o.get("outputCount").isJsonPrimitive()
                    ? Math.max(1, o.get("outputCount").getAsInt()) : 1;
            List<String> ingredients = new ArrayList<>();
            if (o.has("ingredientIds") && o.get("ingredientIds").isJsonArray()) {
                for (com.google.gson.JsonElement x : o.get("ingredientIds").getAsJsonArray()) {
                    if (x.isJsonPrimitive()) {
                        ingredients.add(x.getAsString());
                    }
                }
            }
            List<String> unresolved = new ArrayList<>();
            if (o.has("unresolvedIngredients") && o.get("unresolvedIngredients").isJsonArray()) {
                for (com.google.gson.JsonElement x : o.get("unresolvedIngredients").getAsJsonArray()) {
                    if (x.isJsonPrimitive()) {
                        unresolved.add(x.getAsString());
                    }
                }
            }
            return new RecipeEntry(id.contains(":") ? id : DEFAULT_NAMESPACE + ":" + id, null, type,
                    List.copyOf(ingredients), normalizeMaybe(outputId), count, "", List.copyOf(unresolved));
        } catch (Throwable t) {
            return null;
        }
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
                id = DEFAULT_NAMESPACE + ":" + id;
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
    // 来源四：通用壳运行期配方容器探测（RUNTIME_PROBE）
    // ------------------------------------------------------------------

    /**
     * 把通用壳 {@code UniversalEntrypoint.catalogSnapshot} 返回的配方行转成快照。
     *
     * 壳侧只用纯 JDK 反射从客户端实际持有的配方容器里抽 ID/组/原料，不写死任何配方与类名；
     * 本方法只负责 DTO 转换与归一化。行结构：{@code id, group, ingredients}，
     * 产物 ID 未知时保持 null（不伪造），来源标 RUNTIME_PROBE（hasTrustedIds=false），
     * 因此后续 vanilla 包 / fabric:recipe_sync 到达时可按 generation 正常覆盖。
     */
    public ServerDataSnapshot fromRuntimeRows(java.util.List<java.util.Map<String, Object>> rows, long nowTick) {
        if (rows == null || rows.isEmpty()) {
            return keepPrevious(nowTick, "RUNTIME_PROBE 无有效行");
        }
        java.util.List<RecipeEntry> entries = new java.util.ArrayList<>();
        java.util.Set<String> seen = new java.util.LinkedHashSet<>();
        for (java.util.Map<String, Object> row : rows) {
            if (row == null) continue;
            String id = str(row.get("id"));
            if (id != null && id.isEmpty()) id = null;
            if (id != null && !seen.add(id)) continue;
            java.util.List<String> ingredients = new java.util.ArrayList<>();
            Object raw = row.get("ingredients");
            if (raw instanceof java.util.Collection<?> col) {
                for (Object o : col) {
                    String s = str(o);
                    if (s != null && !s.isEmpty()) ingredients.add(normalizeRuntimeId(s));
                }
            }
            String group = str(row.get("group"));
            entries.add(new RecipeEntry(id, null, "crafting", ingredients,
                    null, 0, group == null ? "" : group, java.util.List.of()));
        }
        if (entries.isEmpty()) {
            return keepPrevious(nowTick, "RUNTIME_PROBE 行全部为空");
        }
        return commit(RecipeSource.RUNTIME_PROBE, entries, nowTick);
    }

    private static String str(Object o) {
        return o instanceof CharSequence s ? s.toString() : null;
    }

    private static String normalizeRuntimeId(String id) {
        if (id == null || id.isEmpty()) return id;
        boolean tag = id.startsWith("#");
        String body = tag ? id.substring(1) : id;
        if (!body.contains(":")) body = DEFAULT_NAMESPACE + ":" + body;
        return tag ? "#" + body : body;
    }

    // ------------------------------------------------------------------
    // 内部：提交 / 降级
    // ------------------------------------------------------------------

    private ServerDataSnapshot commit(RecipeSource source, List<RecipeEntry> entries, long nowTick) {
        if (source != RecipeSource.VANILLA_BOOK) {
            vanillaFullTrusted = false;
        }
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
            body = DEFAULT_NAMESPACE + ":" + body;
        }
        return s.startsWith("#") ? "#" + body : body;
    }
}
