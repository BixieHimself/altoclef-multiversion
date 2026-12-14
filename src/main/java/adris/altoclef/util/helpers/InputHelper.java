package adris.altoclef.util.helpers;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import java.lang.reflect.Method;

public class InputHelper {

    /** InputUtil.isKeyPressed 在 1.21.10+ 由 (long handle, int code) 改为 (Window, int code)，按实参反射适配。 */
    public static boolean isKeyPressed(int code) {
        Object window = MinecraftClient.getInstance().getWindow();
        for (Method m : InputUtil.class.getMethods()) {
            if (!m.getName().equals("isKeyPressed") || m.getParameterCount() != 2) continue;
            Class<?>[] ps = m.getParameterTypes();
            Object first = ps[0] == long.class || ps[0] == Long.class
                    ? Long.valueOf(handleOf(window)) : window;
            if (first == null || !ps[0].isPrimitive() && !ps[0].isInstance(first)) continue;
            if (ps[1] != int.class && ps[1] != Integer.class) continue;
            try {
                m.setAccessible(true);
                Object r = m.invoke(null, first, code);
                if (r instanceof Boolean b) return b;
            } catch (Throwable ignored) {
                // 下一候选
            }
        }
        return false;
    }

    private static long handleOf(Object window) {
        for (Method m : window.getClass().getMethods()) {
            if (m.getName().equals("getHandle") && m.getParameterCount() == 0) {
                try { m.setAccessible(true); Object v = m.invoke(window); if (v instanceof Number n) return n.longValue(); }
                catch (Throwable ignored) { }
            }
        }
        return 0L;
    }
}
