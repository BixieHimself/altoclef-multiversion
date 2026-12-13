package adris.altoclef.multiversion.entity;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * LivingEntity 装备读取的跨版本反射兼容层。
 *
 * getEquippedItems()/getHandItems()/getItemsEquipped() 在不同 Yarn build 上改名或移除，
 * 核心源码（含 @Pattern 方法体）不能写死成员名。这里按名反射，缺失时退回
 * getEquippedStack(EquipmentSlot) 逐槽读取，返回类型统一为 List&lt;ItemStack&gt;。
 */
public final class EntityCompat {
    private EntityCompat() {}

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

    private static List<ItemStack> asStacks(Object v) {
        if (v instanceof Iterable<?> it) {
            List<ItemStack> out = new ArrayList<>();
            for (Object o : it) {
                if (o instanceof ItemStack s) out.add(s);
            }
            return out;
        }
        return new ArrayList<>();
    }

    private static List<ItemStack> fromSlots(Object entity, EquipmentSlot... slots) {
        List<ItemStack> out = new ArrayList<>();
        if (entity == null) return out;
        for (EquipmentSlot slot : slots) {
            for (Method m : entity.getClass().getMethods()) {
                if (!m.getName().equals("getEquippedStack") || m.getParameterCount() != 1) continue;
                try {
                    m.setAccessible(true);
                    Object r = m.invoke(entity, slot);
                    if (r instanceof ItemStack s) out.add(s);
                    break;
                } catch (Throwable ignored) {
                    // 下一候选
                }
            }
        }
        return out;
    }

    /** 全身装备：优先 getEquippedItems()/getItemsEquipped()，否则四护甲槽 + 双手槽。 */
    public static List<ItemStack> getEquippedItems(Object entity) {
        Object v = noArg(entity, "getEquippedItems", "getItemsEquipped");
        List<ItemStack> out = asStacks(v);
        if (!out.isEmpty()) return out;
        return fromSlots(entity, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST,
                EquipmentSlot.HEAD, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);
    }

    /** 手部物品：优先 getHandItems()，否则主手 + 副手槽。 */
    public static List<ItemStack> getHandItems(Object entity) {
        Object v = noArg(entity, "getHandItems");
        List<ItemStack> out = asStacks(v);
        if (!out.isEmpty()) return out;
        return fromSlots(entity, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);
    }
}
