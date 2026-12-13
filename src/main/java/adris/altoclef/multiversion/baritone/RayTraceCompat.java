package adris.altoclef.multiversion.baritone;

import java.lang.reflect.Field;

/**
 * baritone.api.utils.RayTraceUtils#fluidHandling 的兼容层。
 *
 * 该静态字段由 Altoclef 的 baritone 补丁（0001）注入，官方 release / 上游直构 jar 里没有；
 * 核心源码直接读写它会在缺补丁的节点上编译失败。这里反射读写，字段缺失时退化为本地静态值，
 * 保持 BotBehaviour 的状态快照/恢复语义可用。
 */
public final class RayTraceCompat {
    private RayTraceCompat() {}

    private static final String CLASS_NAME = "baritone.api.utils.RayTraceUtils";
    private static Field cachedField;
    private static boolean checked;
    private static Object localValue;

    private static Field fluidField() {
        if (!checked) {
            checked = true;
            try {
                Class<?> c = Class.forName(CLASS_NAME);
                Field f = c.getDeclaredField("fluidHandling");
                f.setAccessible(true);
                cachedField = f;
            } catch (Throwable ignored) {
                cachedField = null;
            }
        }
        return cachedField;
    }

    public static Object getFluidHandling() {
        Field f = fluidField();
        if (f != null) {
            try {
                return f.get(null);
            } catch (Throwable ignored) {
                // 本地兜底
            }
        }
        return localValue;
    }

    public static void setFluidHandling(Object value) {
        localValue = value;
        Field f = fluidField();
        if (f != null) {
            try {
                f.set(null, value);
            } catch (Throwable ignored) {
                // 本地兜底已写入
            }
        }
    }
}
