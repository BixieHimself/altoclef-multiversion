package adris.altoclef.multiversion;


import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 物品「种类」判定的跨版本反射层，零 MC 编译期依赖（除 Item/Object 本身）。
 *
 * 背景：1.21.2+ Yarn 删除了 net.minecraft.item.ToolItem / ToolMaterials / Equipment，
 * 工具与可装备语义改由数据组件（tool / equippable）表达；旧节点仍用上述类。
 * 这里一律按类名字符串 Class.forName + isInstance 判定，类不存在时降级为
 * 反射读取 ItemStack 组件（components()/getComponents()）中是否含对应组件键。
 * 任何反射失败都只返回 false，不抛异常、不阻断启动。
 *
 * preprocessor：源码 = mainProject 1.21.4，本类不使用 //#if，各节点同一份字节码语义。
 */
public final class ItemKindVer {

    private ItemKindVer() {
    }

    /** Yarn 旧节点的可装备标记类，official 域为 net.minecraft.world.item.Equippable。 */
    private static final String[] EQUIPPABLE_CLASSES = {
            "net.minecraft.item.Equipment",
            "net.minecraft.item.equipment.Equipment",
            "net.minecraft.world.item.Equippable",
            "net.minecraft.world.item.equipment.Equippable"
    };

    /** Yarn 旧节点的工具类与接口，1.21.2+ 只剩数据组件。 */
    private static final String[] TOOL_CLASSES = {
            "net.minecraft.item.ToolItem",
            "net.minecraft.item.ToolItemInterface",
            "net.minecraft.item.MiningToolItem",
            "net.minecraft.world.item.ToolItem",
            "net.minecraft.world.item.DiggerItem"
    };

    private static final String[] COMPONENT_METHODS = {"components", "getComponents"};

    private static final String[] EQUIPPABLE_COMPONENT_FIELDS = {"EQUIPPABLE", "equippable"};
    private static final String[] TOOL_COMPONENT_FIELDS = {"TOOL", "MINING", "tool", "mining"};

    /** 类是否可被当前 ClassLoader 解析（解析失败即视为该节点不存在此类）。 */
    private static Class<?> tryLoad(String name) {
        try {
            return Class.forName(name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean matchesAny(Object item, String[] classNames) {
        if (item == null) return false;
        for (String name : classNames) {
            Class<?> clazz = tryLoad(name);
            if (clazz == null) continue;
            try {
                if (clazz.isInstance(item)) return true;
            } catch (Throwable ignored) {
                // 继续试下一个候选，不把反射失败当成成功
            }
        }
        return false;
    }

    /** 反射读取 item.components()/getComponents() 中是否持有给定组件键。 */
    private static boolean hasComponent(Object item, String[] fieldNames) {
        if (item == null) return false;
        Object components = null;
        for (String methodName : COMPONENT_METHODS) {
            try {
                Method m = item.getClass().getMethod(methodName);
                if (m.getParameterCount() == 0) {
                    components = m.invoke(item);
                    if (components != null) break;
                }
            } catch (Throwable ignored) {
                // 试下一个方法名
            }
        }
        if (components == null) return false;
        for (String fieldName : fieldNames) {
            try {
                Field f = components.getClass().getField(fieldName);
                Object value = f.get(null);
                if (value != null) return true;
            } catch (Throwable ignored) {
                // 试下一个字段名
            }
            try {
                Method m = components.getClass().getMethod(fieldName);
                if (m.getParameterCount() == 0 && m.invoke(components) != null) return true;
            } catch (Throwable ignored) {
                // 试下一个字段名
            }
        }
        return false;
    }

    /** 替代 {@code item instanceof Equipment}（含 Equippable）。 */
    public static boolean isEquipment(Object item) {
        return item != null && (matchesAny(item, EQUIPPABLE_CLASSES)
                || hasComponent(item, EQUIPPABLE_COMPONENT_FIELDS));
    }

    /** 替代 {@code item instanceof ToolItem}（含挖掘工具）。 */
    public static boolean isTool(Object item) {
        return item != null && (matchesAny(item, TOOL_CLASSES)
                || hasComponent(item, TOOL_COMPONENT_FIELDS));
    }

    /** ItemStack 便捷入口，调用侧无需先 getItem()。 */
    public static boolean isEquipment(net.minecraft.item.ItemStack stack) {
        return stack != null && !stack.isEmpty() && isEquipment(stack.getItem());
    }

    /** ItemStack 便捷入口，调用侧无需先 getItem()。 */
    public static boolean isTool(net.minecraft.item.ItemStack stack) {
        return stack != null && !stack.isEmpty() && isTool(stack.getItem());
    }
}
