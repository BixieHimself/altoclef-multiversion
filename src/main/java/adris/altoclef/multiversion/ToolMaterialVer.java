package adris.altoclef.multiversion;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 工具材质 → 挖掘等级（WOOD/GOLD=0, STONE=1, IRON=2, DIAMOND=3, NETHERITE=4）。
 *
 * 1.21.2+ Yarn 删除 ToolItem / ToolMaterials，材质改为数据组件里的 ToolMaterial 实例，
 * 故这里不引用任何 MC 编译期类型：入参收 Object（Item 或 ItemStack 均可），
 * 反射尝试 getMaterial()/material()/getToolMaterial()，取不到再试 item.stack 组件路径。
 * 任何反射失败一律返回 -1（表示「未知等级」），绝不抛异常阻断启动。
 *
 * 注意：-1 参与比较时恒小于真实等级，与旧版「未知即不可比」语义一致，不会误判为更高级镐。
 * preprocessor：源码 = mainProject 1.21.4，不使用 //#if。
 */
public class ToolMaterialVer {

    private static final String[] MATERIAL_METHODS = {
            "getMaterial", "material", "getToolMaterial", "toolMaterial"
    };

    private static final String[] MATERIAL_FIELDS = {"material", "toolMaterial"};

    /** 单参 Object 入口：传 Item 或 ItemStack 都能编译，内部只做反射。 */
    public static int getMiningLevel(Object item) {
        if (item == null) return -1;
        Object material = readMaterial(item);
        if (material == null) return -1;
        return levelOf(material);
    }

    /** 从 Item / ItemStack / 已是材质对象本身里取材质，取不到返回 null。 */
    private static Object readMaterial(Object target) {
        // 传入的本身可能就是 ToolMaterial
        if (looksLikeMaterial(target)) return target;

        for (String name : MATERIAL_METHODS) {
            Object value = callNoArg(target, name);
            if (value != null) {
                if (looksLikeMaterial(value)) return value;
                // ItemStack.getToolMaterial() 之类直接给材质的情况已覆盖；
                // 若是 components() 容器则再往里挖一层
                Object nested = readMaterial(value);
                if (nested != null) return nested;
            }
        }
        for (String name : MATERIAL_FIELDS) {
            Object value = readField(target, name);
            if (value != null && looksLikeMaterial(value)) return value;
        }
        // 1.21.2+：材质藏在 data components 的 tool 组件里
        Object components = firstNonNull(callNoArg(target, "components"), callNoArg(target, "getComponents"));
        if (components != null) {
            for (String key : new String[]{"TOOL", "tool", "MINING", "mining"}) {
                Object component = readField(components, key);
                if (component == null) component = callNoArg(components, key);
                if (component == null) continue;
                Object material = readMaterial(component);
                if (material != null) return material;
            }
        }
        return null;
    }

    private static Object callNoArg(Object target, String name) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(name);
            if (m.getParameterCount() != 0) return null;
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object readField(Object target, String name) {
        if (target == null) return null;
        try {
            Field f = target.getClass().getField(name);
            return f.get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object firstNonNull(Object a, Object b) {
        return a != null ? a : b;
    }

    /** 粗略判定「这就是材质对象」：类名含 toolmaterial，或是我们认识的枚举常量持有者。 */
    private static boolean looksLikeMaterial(Object o) {
        if (o == null) return false;
        String cn = o.getClass().getName();
        return cn.contains("ToolMaterial") || cn.contains("toolmaterial");
    }

    /** 按材质 toString()/枚举名映射等级；未知材质返回 -1。 */
    private static int levelOf(Object material) {
        String name;
        try {
            name = String.valueOf(material);
        } catch (Throwable ignored) {
            return -1;
        }
        // ToolMaterial.toString() 在新版常形如 "ToolMaterial[blocks=..., speed=...]"，
        // 枚举常量则直接是 "WOOD"/"NETHERITE"，故同时看枚举名。
        String probe = name.toUpperCase(java.util.Locale.ROOT);
        if (material instanceof Enum<?> e) {
            probe = probe + "|" + e.name().toUpperCase(java.util.Locale.ROOT);
        }
        // 先判高阶，避免 "IRON" 之类的子串误命中
        if (probe.contains("NETHERITE")) return 4;
        if (probe.contains("DIAMOND")) return 3;
        if (probe.contains("IRON")) return 2;
        if (probe.contains("STONE")) return 1;
        if (probe.contains("WOOD") || probe.contains("GOLD")
                || probe.contains("BAMBOO") || probe.contains("LEATHER")) return 0;
        return -1;
    }
}
