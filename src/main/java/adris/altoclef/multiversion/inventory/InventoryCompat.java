package adris.altoclef.multiversion.inventory;

import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PlayerInventory 的跨版本反射兼容层。
 *
 * 1.21.2+ 起 Yarn 对 PlayerInventory 的字段名/访问方法持续调整（offHand、armor、getArmorStack
 * 在部分 build 里改名或移除），而核心源码写于 1.19.x 直接引用这些成员。
 * 这里只依赖所有节点都存在的 ItemStack，按真实成员名在运行时读取，任一路径不存在则安全降级。
 */
public final class InventoryCompat {
    private InventoryCompat() {}

    private static Object field(Object target, String... names) {
        Class<?> c = target == null ? null : target.getClass();
        while (c != null) {
            for (String n : names) {
                try {
                    Field f = c.getDeclaredField(n);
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

    private static Object call(Object target, String name, Class<?>[] sig, Object... args) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(name, sig);
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object noArg(Object target, String... names) {
        if (target == null) return null;
        for (String n : names) {
            Object v = call(target, n, new Class<?>[0]);
            if (v != null) return v;
        }
        return null;
    }

    private static List<ItemStack> asStacks(Object v) {
        if (v instanceof List<?> l) {
            List<ItemStack> out = new ArrayList<>();
            for (Object o : l) {
                if (o instanceof ItemStack s) out.add(s);
            }
            return out;
        }
        return Collections.emptyList();
    }

    /** inv.main：主物品栏 36 格；无该字段时按 getStack(0..35) 兜底。 */
    public static List<ItemStack> main(Object inv) {
        List<ItemStack> v = asStacks(field(inv, "main"));
        if (!v.isEmpty()) return v;
        return stackRange(inv, 0, 36);
    }

    /** inv.armor：靴子/护腿/胸甲/头盔（index 0..3）；1.21.2+ 可能改名 equipment。 */
    public static List<ItemStack> armor(Object inv) {
        List<ItemStack> v = asStacks(field(inv, "armor", "equipment"));
        if (!v.isEmpty()) return v;
        return stackRange(inv, 36, 4);
    }

    /** inv.offHand：副手列表；无该字段时退化 getOffHandStack() 或槽位 40。 */
    public static List<ItemStack> offHand(Object inv) {
        List<ItemStack> v = asStacks(field(inv, "offHand", "offhand"));
        if (!v.isEmpty()) return v;
        Object n = noArg(inv, "getOffHandStack", "getOffhandStack");
        if (n instanceof ItemStack s) return Collections.singletonList(s);
        Object g = call(inv, "getStack", new Class<?>[]{int.class}, 40);
        if (g instanceof ItemStack s) return Collections.singletonList(s);
        return Collections.emptyList();
    }

    /** getArmorStack(index)：0=靴子 1=护腿 2=胸甲 3=头盔，与 inv.armor 顺序一致。 */
    public static ItemStack getArmorStack(Object inv, int index) {
        for (Method m : inv == null ? new Method[0] : inv.getClass().getMethods()) {
            if (!m.getName().equals("getArmorStack") || m.getParameterCount() != 1) continue;
            try {
                m.setAccessible(true);
                Object r = m.invoke(inv, index);
                if (r instanceof ItemStack s) return s;
            } catch (Throwable ignored) {
                // 下一候选
            }
        }
        List<ItemStack> a = armor(inv);
        if (index >= 0 && index < a.size()) return a.get(index);
        Object g = call(inv, "getStack", new Class<?>[]{int.class}, 36 + index);
        return g instanceof ItemStack s ? s : ItemStack.EMPTY;
    }

    /** selectedSlot：1.21.5 起为 private 字段，反射读字段或 getSelectedSlot()。 */
    public static int getSelectedSlot(Object inv) {
        Object v = field(inv, "selectedSlot");
        if (v instanceof Number n) return n.intValue();
        Object m = noArg(inv, "getSelectedSlot");
        return m instanceof Number n ? n.intValue() : 0;
    }

    /** 写 selectedSlot：反射写字段（private 可访问）或 setSelectedSlot(int)。 */
    public static void setSelectedSlot(Object inv, int slot) {
        Class<?> c = inv == null ? null : inv.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField("selectedSlot");
                f.setAccessible(true);
                f.set(inv, slot);
                return;
            } catch (Throwable ignored) {
                c = c.getSuperclass();
            }
        }
        for (Method m : inv == null ? new Method[0] : inv.getClass().getMethods()) {
            if (!m.getName().equals("setSelectedSlot") || m.getParameterCount() != 1) continue;
            try {
                m.setAccessible(true);
                m.invoke(inv, slot);
                return;
            } catch (Throwable ignored) {
                // 放弃
            }
        }
    }

    private static List<ItemStack> stackRange(Object inv, int start, int count) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = start; i < start + count; i++) {
            Object g = call(inv, "getStack", new Class<?>[]{int.class}, i);
            if (g instanceof ItemStack s) out.add(s);
        }
        return out;
    }
}
