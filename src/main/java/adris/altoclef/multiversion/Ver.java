package adris.altoclef.multiversion;

import net.minecraft.client.input.Input;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 主项目（1.21.4）与各预处理节点共用的反射兼容层。
 *
 * 目的：AltoClef 核心源码写于 1.19.x，1.21.2+ 的物品/配方/属性/输入 API 大面积改名或组件化。
 * 这里不写死物品表、配方表或属性值，而是在运行时按真实类名/方法名/组件名向当前游戏读取，
 * 任一路径不存在则安全降级；所有入口只引用 1.21.4 与各节点都存在的类型，源码经 preprocessor
 * 生成到 Mojmap/official 域时同样可编译。
 */
public final class Ver {
    private Ver() {}

    /** 按继承层次查 public + 非 public 方法，并做基本类型/装箱的宽松实参匹配。 */
    private static Method findMethod(Class<?> type, String name, Class<?>[] sig) {
        Class<?> c = type;
        while (c != null) {
            for (Method m : c.getDeclaredMethods()) {
                if (!m.getName().equals(name)) continue;
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length != sig.length) continue;
                boolean ok = true;
                for (int i = 0; i < ps.length; i++) {
                    if (ps[i].isAssignableFrom(sig[i])) continue;
                    boolean prim = ps[i].isPrimitive() && (sig[i] == Integer.class || sig[i] == Float.class
                            || sig[i] == Double.class || sig[i] == Long.class || sig[i] == Boolean.class);
                    if (sig[i].isPrimitive() && ps[i].isAssignableFrom(box(sig[i]))) continue;
                    if (!prim) { ok = false; break; }
                }
                if (ok) return m;
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static Class<?> box(Class<?> p) {
        if (p == int.class) return Integer.class;
        if (p == float.class) return Float.class;
        if (p == double.class) return Double.class;
        if (p == long.class) return Long.class;
        if (p == boolean.class) return Boolean.class;
        return p;
    }

    private static Object call(Object target, String name, Class<?>[] sig, Object... args) {
        if (target == null) return null;
        try {
            Method m = findMethod(target.getClass(), name, sig);
            if (m == null) return null;
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object noArg(Object target, String... names) {
        if (target == null) return null;
        Class<?>[] empty = new Class<?>[0];
        for (String n : names) {
            Object v = call(target, n, empty);
            if (v != null) return v;
        }
        return null;
    }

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

    private static double number(Object o, double fallback) {
        if (o instanceof Number n) return n.doubleValue();
        Object v = noArg(o, "value", "getAsDouble", "doubleValue");
        return v instanceof Number n ? n.doubleValue() : fallback;
    }

    /** RenderTickCounter 的 tick delta：1.21.5 起 getTickDelta(boolean) 改名，按名反射降级。 */
    public static float getTickDelta(Object counter) {
        Object v = call(counter, "getTickDelta", new Class<?>[]{boolean.class}, true);
        if (v instanceof Number n) return n.floatValue();
        v = noArg(counter, "getTickProgress", "getTickDelta", "getDelta", "getDeltaTicks");
        return v instanceof Number n ? n.floatValue() : 0f;
    }

    /** Entity 所在世界：1.21.10 起 getWorld() 改名为 getEntityWorld()/world 字段，按名反射。 */
    public static Object getEntityWorld(Object entity) {
        Object v = noArg(entity, "getEntityWorld", "getWorld", "getWorldNullable");
        if (v != null) return v;
        return field(entity, "world", "clientWorld", "level");
    }

    /** World#getTopYInclusive() 优先；老版本 getTopY() 无参；再退化 bottomY+height。 */
    public static int getTopY(World world) {
        Object inc = noArg(world, "getTopYInclusive");
        if (inc instanceof Number n) return n.intValue() + 1;
        Object old = noArg(world, "getTopY");
        if (old instanceof Number n) return n.intValue();
        Object bottom = noArg(world, "getBottomY");
        Object height = noArg(world, "getHeight");
        if (bottom instanceof Number b && height instanceof Number h) return b.intValue() + h.intValue();
        return 320;
    }

    /** ItemCooldownManager#isCoolingDown 在 1.21+ 收 ItemStack，旧版收 Item。 */
    public static boolean isCoolingDown(Object manager, Item item) {
        if (manager == null || item == null) return false;
        for (Method m : manager.getClass().getMethods()) {
            if (!m.getName().equals("isCoolingDown") || m.getParameterCount() != 1) continue;
            Class<?> p = m.getParameterTypes()[0];
            Object arg = ItemStack.class.isAssignableFrom(p) ? new ItemStack(item) : item;
            if (!p.isInstance(arg)) continue;
            try {
                m.setAccessible(true);
                Object r = m.invoke(manager, arg);
                if (r instanceof Boolean b) return b;
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    /** 目标域类名随 Yarn build 变化（1.21.5 起部分类在 mapping 里未命名），按类名/父类名宽松判定。 */
    public static boolean isSwordItem(Object o) {
        Class<?> c = o == null ? null : o.getClass();
        while (c != null && c != Object.class) {
            String n = c.getName();
            if (n.contains("SwordItem") || n.contains("ItemSword") || n.endsWith(".SwordItem")) return true;
            c = c.getSuperclass();
        }
        return false;
    }

    public static boolean isArmorItem(Object o) {
        Class<?> c = o == null ? null : o.getClass();
        while (c != null && c != Object.class) {
            String n = c.getName();
            if (n.contains("ArmorItem") || n.contains("ItemArmor")) return true;
            c = c.getSuperclass();
        }
        return false;
    }

    /** 攻击伤害：旧 SwordItem#getMaterial().getAttackDamage()、1.21+ 属性组件，逐级降级。 */
    public static float getAttackDamage(Item item) {
        if (item == null) return 0f;
        Object direct = noArg(item, "getAttackDamage");
        if (direct instanceof Number n) return n.floatValue();
        Object material = noArg(item, "getMaterial", "getToolMaterial");
        Object dmg = noArg(material, "getAttackDamage", "attackDamage");
        if (dmg instanceof Number n) return n.floatValue();
        try {
            Class<?> types = Class.forName("net.minecraft.component.DataComponentTypes");
            Object type = null;
            for (Field f : types.getFields()) {
                if (f.getName().equals("ATTRIBUTE_MODIFIERS") || f.getName().equals("ATTRIBUTE_MODIFIER")) {
                    type = f.get(null);
                    break;
                }
            }
            if (type != null) {
                ItemStack stack = new ItemStack(item);
                Object comp = call(stack, "get", new Class<?>[]{type.getClass().isInterface() ? type.getClass() : Class.forName("net.minecraft.component.DataComponentType")}, type);
                if (comp == null) {
                    for (Method m : stack.getClass().getMethods()) {
                        if (m.getName().equals("get") && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(type)) {
                            m.setAccessible(true);
                            comp = m.invoke(stack, type);
                            break;
                        }
                    }
                }
                Object mods = noArg(comp, "modifiers", "getModifiers");
                if (mods instanceof Iterable<?> it) {
                    for (Object entry : it) {
                        String attr = String.valueOf(field(entry, "attribute", "attributeEntry"));
                        if (!attr.toLowerCase(Locale.ROOT).contains("attack_damage")) continue;
                        Object mod = field(entry, "modifier", "value");
                        Object value = noArg(mod, "value");
                        if (value instanceof Number n) return n.floatValue();
                    }
                }
            }
        } catch (Throwable ignored) {
            // 组件路径不可用
        }
        return 0f;
    }

    /**
     * Entity#getPos / getEntityPos 跨映射域统一取位置对象，由调用方强转到本域 Vec3d 类型。
     * official 域下 position 可能是字段而非方法，故方法名候选之外再兜一层字段读取，
     * 避免任何节点上恒返回 null 后被强转调用方解引用 NPE。
     */
    public static Object getEntityPosVec(Entity entity) {
        Object v = noArg(entity, "getEntityPos", "getPos", "position", "getPosition");
        if (v != null) return v;
        return field(entity, "position", "pos");
    }

    /** ArmorItem 护甲槽位：1.21.2+ 的 EquipmentType 与旧 EquipmentSlot 都按名字映射。 */
    public static EquipmentSlot getEquipmentSlot(Item armor) {
        Object t = field(armor, "type", "equipmentType", "slotType");
        if (t == null) t = noArg(armor, "getEquipmentType", "getSlotType", "getType");
        String name = String.valueOf(t).toUpperCase(Locale.ROOT);
        for (EquipmentSlot s : EquipmentSlot.values()) {
            if (name.contains(s.name())) return s;
        }
        if (name.contains("HELMET")) return EquipmentSlot.HEAD;
        if (name.contains("CHEST")) return EquipmentSlot.CHEST;
        if (name.contains("LEGGING")) return EquipmentSlot.LEGS;
        if (name.contains("BOOT")) return EquipmentSlot.FEET;
        return EquipmentSlot.HEAD;
    }

    /** 护甲槽在玩家物品栏里的索引：头盔 3 / 胸甲 2 / 护腿 1 / 靴子 0。 */
    public static int getEntitySlotId(Item armor) {
        Object t = field(armor, "type", "equipmentType", "slotType");
        if (t == null) t = noArg(armor, "getEquipmentType", "getSlotType", "getType");
        Object id = noArg(t, "getEntitySlotId", "getEquipmentSlotId", "getSlotId");
        if (id instanceof Number n) return n.intValue();
        switch (getEquipmentSlot(armor)) {
            case HEAD: return 3;
            case CHEST: return 2;
            case LEGS: return 1;
            case FEET: return 0;
            default: return 0;
        }
    }

    /** Entity#isInvulnerableTo 在 1.21.2+ 增加 ServerWorld 首参。 */
    public static boolean isInvulnerableTo(PlayerEntity player, DamageSource src) {
        if (player == null || src == null) return false;
        for (Method m : player.getClass().getMethods()) {
            if (!m.getName().equals("isInvulnerableTo") || m.getParameterCount() < 1 || m.getParameterCount() > 2) continue;
            Class<?>[] ps = m.getParameterTypes();
            try {
                m.setAccessible(true);
                Object r;
                if (ps.length == 1 && ps[0].isInstance(src)) {
                    r = m.invoke(player, src);
                } else if (ps.length == 2 && ps[1].isInstance(src)) {
                    Object world = noArg(player, "getWorld", "getEntityWorld");
                    if (world == null || !ps[0].isInstance(world)) continue;
                    r = m.invoke(player, world, src);
                } else {
                    continue;
                }
                if (r instanceof Boolean b) return b;
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    /** Input#sneaking / pressingSneak / sneakKey.isPressed 三形态。 */
    public static boolean getSneaking(Input input) {
        Object v = field(input, "sneaking", "pressingSneak", "sneak");
        if (v instanceof Boolean b) return b;
        Object key = field(input, "sneakKey");
        Object pressed = noArg(key, "isPressed");
        return pressed instanceof Boolean b && b;
    }

    public static void setSneaking(Input input, boolean value) {
        Class<?> c = input == null ? null : input.getClass();
        while (c != null) {
            for (String n : new String[]{"sneaking", "pressingSneak", "sneak"}) {
                try {
                    Field f = c.getDeclaredField(n);
                    if (f.getType() != boolean.class && f.getType() != Boolean.class) continue;
                    f.setAccessible(true);
                    f.set(input, value);
                    return;
                } catch (Throwable ignored) {
                    // 下一个候选
                }
            }
            c = c.getSuperclass();
        }
    }

    /** ActionResult#shouldSwingHand 在 1.21+ 改名为 isAccepted 系。 */
    public static boolean shouldSwingHand(ActionResult result) {
        Object v = noArg(result, "shouldSwingHand", "isAccepted", "shouldSwing");
        return !(v instanceof Boolean b) || b;
    }

    /** ClientRecipeBook#contains 在 1.21.2+ 收网络配方 ID，旧版收 Identifier。 */
    public static boolean recipeBookContains(Object book, Identifier id) {
        if (book == null || id == null) return false;
        for (Method m : book.getClass().getMethods()) {
            if (!m.getName().equals("contains") || m.getParameterCount() != 1) continue;
            Class<?> p = m.getParameterTypes()[0];
            if (!Identifier.class.isAssignableFrom(p)) continue;
            try {
                m.setAccessible(true);
                Object r = m.invoke(book, id);
                if (r instanceof Boolean b) return b;
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    /** 燃料时长表：1.21.2+ 由注册表/组件提供，反射不到则空表（动态目录保底接管）。 */
    @SuppressWarnings("unchecked")
    public static Map<Item, Integer> fuelTimeMap() {
        try {
            Class<?> c = Class.forName("net.minecraft.block.entity.AbstractFurnaceBlockEntity");
            try {
                Method m = c.getMethod("createFuelTimeMap");
                m.setAccessible(true);
                Object r = m.invoke(null);
                if (r instanceof Map<?, ?> map) return (Map<Item, Integer>) map;
            } catch (Throwable ignored) {
                // 继续试静态字段
            }
            for (Field f : c.getDeclaredFields()) {
                if (!Map.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Object r = f.get(null);
                if (r instanceof Map<?, ?> map) return (Map<Item, Integer>) map;
            }
        } catch (Throwable ignored) {
            // 类不存在
        }
        return new HashMap<>();
    }
}
