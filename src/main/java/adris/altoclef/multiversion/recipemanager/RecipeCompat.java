package adris.altoclef.multiversion.recipemanager;

import adris.altoclef.multiversion.Ver;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * 1.21.2+ 配方系统重构后的兼容读取层。
 *
 * 事实：1.21.2 起 Recipe 不再有 getResult / getIngredients / getResult(RegistryManager)，
 * Ingredient 不再有 getMatchingStacks，客户端 RecipeManager 变成只有 property set 与 display 的接口，
 * 点击配方改走 NetworkRecipeId（整数），配方 ID 只在服务端存在。
 * 本类按真实类名/方法名在运行时读取，取不到的部分一律安全降级为空集合/EMPTY，
 * 完整配方数据由动态目录（服务器下发 + 离线保底）提供，不在核心里写死任何配方。
 */
public final class RecipeCompat {
    private RecipeCompat() {}

    private static Object noArg(Object target, String... names) {
        if (target == null) return null;
        for (String n : names) {
            try {
                Method m = target.getClass().getMethod(n);
                m.setAccessible(true);
                Object r = m.invoke(target);
                if (r != null) return r;
            } catch (Throwable ignored) {
                // 下一个候选
            }
        }
        return null;
    }

    private static Object field(Object target, String... names) {
        Class<?> c = target == null ? null : target.getClass();
        while (c != null) {
            for (String n : names) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField(n);
                    f.setAccessible(true);
                    return f.get(target);
                } catch (Throwable ignored) {
                    // 下一个候选
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    /** 产物：1.20.1- 的 getResult(RegistryWrapper)、getOutput()；1.21.2+ 无客户端产物对象，返回 EMPTY。 */
    public static ItemStack resultStack(Object recipe, World world) {
        if (recipe == null) return ItemStack.EMPTY;
        Object registries = noArg(world, "getRegistryManager");
        for (Method m : recipe.getClass().getMethods()) {
            if (!m.getName().equals("getResult") || m.getParameterCount() != 1) continue;
            try {
                m.setAccessible(true);
                Object r = m.invoke(recipe, registries);
                if (r instanceof ItemStack s) return s;
            } catch (Throwable ignored) {
                // 下一个候选
            }
        }
        Object out = noArg(recipe, "getOutput", "getResultStack", "result");
        if (out instanceof ItemStack s) return s;
        return ItemStack.EMPTY;
    }

    /** 原料：1.21.2+ 走 getIngredientPlacement().getIngredients()，旧版直接 getIngredients()。 */
    public static List<Ingredient> ingredients(Object recipe) {
        Object raw = noArg(recipe, "getIngredients");
        if (raw == null) {
            Object placement = noArg(recipe, "getIngredientPlacement");
            raw = noArg(placement, "getIngredients");
        }
        if (raw instanceof Collection<?> c) {
            List<Ingredient> out = new ArrayList<>();
            for (Object o : c) {
                if (o instanceof Optional<?> opt) o = opt.orElse(null);
                if (o instanceof Ingredient ing) out.add(ing);
            }
            return out;
        }
        return Collections.emptyList();
    }

    /** Ingredient#isEmpty() 仅部分 Yarn build 提供；缺失时按候选物品数组判断。 */
    public static boolean isEmpty(Ingredient ingredient) {
        if (ingredient == null) return true;
        Object v = noArg(ingredient, "isEmpty");
        if (v instanceof Boolean b) return b;
        return matchingStacks(ingredient).length == 0;
    }

    /** 原料候选物品：老版 getMatchingStacks()；1.21.2+ getMatchingItems() 返回条目流。 */
    public static ItemStack[] matchingStacks(Ingredient ingredient) {
        if (ingredient == null) return new ItemStack[0];
        Object raw = noArg(ingredient, "getMatchingStacks");
        if (raw instanceof ItemStack[] arr) return arr;
        if (raw instanceof Collection<?> c) {
            List<ItemStack> out = new ArrayList<>();
            for (Object o : c) {
                Item it = asItem(o);
                if (it != null) out.add(new ItemStack(it));
            }
            return out.toArray(new ItemStack[0]);
        }
        Object items = noArg(ingredient, "getMatchingItems");
        if (items instanceof Stream<?> s) {
            List<ItemStack> out = new ArrayList<>();
            try (Stream<?> stream = s) {
                java.util.Iterator<?> it = stream.iterator();
                while (it.hasNext()) {
                    Item item = asItem(it.next());
                    if (item != null) out.add(new ItemStack(item));
                }
            }
            return out.toArray(new ItemStack[0]);
        }
        return new ItemStack[0];
    }

    /** 把 Holder / RegistryEntry / Item / ItemStack 统一折成 Item。 */
    private static Item asItem(Object o) {
        if (o instanceof Item item) return item;
        if (o instanceof ItemStack stack) return stack.getItem();
        for (int i = 0; i < 2 && o != null; i++) {
            Object v = noArg(o, "value", "get");
            if (v instanceof Item item) return item;
            if (v == null || v == o) break;
            o = v;
        }
        return null;
    }

    /** RecipeManager.values() / sortedValues() / listAllOfType()，1.21.2+ 接口无这些方法则空集合。 */
    public static Collection<WrappedRecipeEntry> values(RecipeManager manager) {
        if (manager == null) return Collections.emptyList();
        Object raw = noArg(manager, "values", "sortedValues");
        if (raw instanceof Collection<?> c) {
            List<WrappedRecipeEntry> out = new ArrayList<>();
            for (Object entry : c) {
                Object id = noArg(entry, "id", "key", "getKey");
                Object value = noArg(entry, "value", "recipe", "getRecipe");
                Identifier identifier = asIdentifier(id);
                if (identifier != null && value instanceof net.minecraft.recipe.Recipe<?> r) {
                    out.add(new WrappedRecipeEntry(identifier, r));
                }
            }
            return out;
        }
        return Collections.emptyList();
    }

    private static Identifier asIdentifier(Object o) {
        if (o instanceof Identifier id) return id;
        Object v = noArg(o, "getValue", "value", "registry");
        return v instanceof Identifier id ? id : null;
    }

    /** 1.21.2+ 构造 RecipeEntry 需要 RegistryKey.of(RegistryKeys.RECIPE, id)；失败返回 null。 */
    public static Object asRecipeEntry(WrappedRecipeEntry entry) {
        if (entry == null) return null;
        try {
            Class<?> keyClass = Class.forName("net.minecraft.registry.RegistryKey");
            Class<?> keysClass = Class.forName("net.minecraft.registry.RegistryKeys");
            Object recipeKey = null;
            for (java.lang.reflect.Field f : keysClass.getFields()) {
                if (f.getName().equals("RECIPE")) { recipeKey = f.get(null); break; }
            }
            if (recipeKey == null) return null;
            Method of = keyClass.getMethod("of", keyClass, Identifier.class);
            Object key = of.invoke(null, recipeKey, entry.id());
            Class<?> entryClass = Class.forName("net.minecraft.recipe.RecipeEntry");
            Constructor<?> ctor = entryClass.getConstructor(keyClass, net.minecraft.recipe.Recipe.class);
            return ctor.newInstance(key, entry.value());
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** clickRecipe 在 1.21.2+ 收 NetworkRecipeId（整数包装），旧版收 RecipeEntry。 */
    public static boolean clickRecipe(Object controller, int syncId, WrappedRecipeEntry entry, boolean craftAll) {
        if (controller == null || entry == null) return false;
        for (Method m : controller.getClass().getMethods()) {
            if (!m.getName().equals("clickRecipe") || m.getParameterCount() != 3) continue;
            Class<?>[] ps = m.getParameterTypes();
            if (ps[0] != int.class && ps[0] != Integer.class) continue;
            Object arg;
            if (ps[1] == int.class || ps[1] == Integer.class) {
                // NetworkRecipeId 的整数索引由服务端下发，静态 Identifier 无法换算；不伪造。
                continue;
            } else {
                arg = asRecipeEntry(entry);
                if (arg == null || !ps[1].isInstance(arg)) continue;
            }
            try {
                m.setAccessible(true);
                m.invoke(controller, syncId, arg, craftAll);
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }
}
