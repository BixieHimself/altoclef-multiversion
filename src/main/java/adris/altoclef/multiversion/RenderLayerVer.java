package adris.altoclef.multiversion;

import java.lang.reflect.Method;

/**
 * Gui overlay render layer 的跨版本反射读取层。
 * 1.21.2+ 起 RenderLayer 的静态工厂大面积改名为 RenderPipelines / RenderLayer 变体，
 * 写死 RenderLayer.getGuiOverlay() 会在较新 Yarn 节点编译失败（Runner 实证 1.21.8）。
 */
public class RenderLayerVer {

    /** 返回真实的 RenderLayer（作为 Object，避免编译期绑定具体类型），找不到则 null。 */
    public static Object getGuiOverlay() {
        String[] classes = {
                "net.minecraft.client.render.RenderLayer",
                "net.minecraft.client.render.RenderPipelines",
                "net.minecraft.client.render.RenderLayers"
        };
        String[] methods = {"getGuiOverlay", "getGuiOverlayLayer", "GUI_OVERLAY", "guiOverlay"};
        for (String cn : classes) {
            try {
                Class<?> c = Class.forName(cn);
                for (String mn : methods) {
                    try {
                        Method m = c.getMethod(mn);
                        m.setAccessible(true);
                        Object v = m.invoke(null);
                        if (v != null) return v;
                    } catch (Throwable ignored) {
                        // 下一候选
                    }
                    try {
                        java.lang.reflect.Field f = c.getField(mn);
                        f.setAccessible(true);
                        Object v = f.get(null);
                        if (v != null) return v;
                    } catch (Throwable ignored) {
                        // 下一候选
                    }
                }
            } catch (Throwable ignored) {
                // 下一候选类
            }
        }
        return null;
    }

}
