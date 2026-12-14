package adris.altoclef.multiversion;

import adris.altoclef.mixins.DrawableHelperInvoker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

public class DrawContextWrapper {


    //#if MC >= 12001
    public static DrawContextWrapper of(DrawContext context) {
        if (context == null) return null;
        return new DrawContextWrapper(context);
    }
    private final DrawContext context;

    private DrawContextWrapper(DrawContext context) {
        this.context = context;
    }
    //#else
    //$$ public static DrawContextWrapper of(MatrixStack matrices) {
    //$$    if (matrices == null) return null;
    //$$    return new DrawContextWrapper(matrices);
    //$$ }
    //$$
    //$$ private final MatrixStack matrices;
    //$$ private final DrawableHelper helper;
    //$$ private DrawContextWrapper(MatrixStack matrices) {
    //$$        this.matrices = matrices;
    //$$        this.helper = new DrawableHelper(){};
    //$$ }
    //#endif

    private Object renderLayer = null;

    /** 按名字与实参类型在运行时挑 DrawContext 方法；1.21.8 起 fill/line 的 RenderLayer 重载有变。 */
    private static boolean invokeDraw(Object ctx, String name, Object... args) {
        if (ctx == null) return false;
        for (Method m : ctx.getClass().getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
            Class<?>[] ps = m.getParameterTypes();
            boolean ok = true;
            for (int i = 0; i < ps.length; i++) {
                if (ps[i].isPrimitive()) {
                    Class<?> box = ps[i] == int.class ? Integer.class
                            : ps[i] == boolean.class ? Boolean.class
                            : ps[i] == float.class ? Float.class : Object.class;
                    if (args[i] == null || !box.isInstance(args[i])) { ok = false; break; }
                } else if (args[i] != null && !ps[i].isInstance(args[i])) { ok = false; break; }
            }
            if (!ok) continue;
            try {
                m.setAccessible(true);
                m.invoke(ctx, args);
                return true;
            } catch (Throwable ignored) {
                // 下一候选
            }
        }
        return false;
    }

    // used only 1.20.1 and later... can pass null in earlier versions
    public void setRenderLayer(Object renderLayer) {
        this.renderLayer = renderLayer;
    }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        //#if MC >= 12001
        if (!invokeDraw(context, "fill", renderLayer, x1, y1, x2, y2, color))
            invokeDraw(context, "fill", x1, y1, x2, y2, color);
        //#else
        //$$  DrawableHelper.fill(matrices, x1, y1, x2, y2, color);
        //#endif
    }

    public void drawHorizontalLine(int x1, int x2, int y, int color) {
        //#if MC >= 12001
        if (!invokeDraw(context, "drawHorizontalLine", renderLayer, x1, x2, y, color))
            invokeDraw(context, "drawHorizontalLine", x1, x2, y, color);
        //#else
        //$$ ((DrawableHelperInvoker) helper).invokeDrawHorizontalLine(matrices, x1, x2, y, color);
        //#endif
    }

    public void drawVerticalLine(int x, int y1, int y2, int color) {
        //#if MC >= 12001
        if (!invokeDraw(context, "drawVerticalLine", renderLayer, x, y1, y2, color))
            invokeDraw(context, "drawVerticalLine", x, y1, y2, color);
        //#else
        //$$ ((DrawableHelperInvoker) helper).invokeDrawVerticalLine(matrices, x, y1, y2, color);
        //#endif
    }

    public void drawText(TextRenderer textRenderer, @Nullable String text, int x, int y, int color, boolean shadow) {
        //#if MC >= 12001
        context.drawText(textRenderer,text,x,y,color,shadow);
        //#else
        //$$ if (shadow) {
        //$$    textRenderer.drawWithShadow(matrices, text,x,y,color);
        //$$ } else {
        //$$    textRenderer.draw(matrices, text,x,y,color);
        //$$ }
        //#endif
    }


    /** 取当前矩阵栈对象：1.21.8+ Yarn 为 Matrix3x2fStack，旧版为 MatrixStack，故只作 Object。 */
    private Object matricesRaw() {
        //#if MC >= 12001
        for (Method m : context.getClass().getMethods()) {
            if (m.getName().equals("getMatrices") && m.getParameterCount() == 0) {
                try { m.setAccessible(true); return m.invoke(context); } catch (Throwable ignored) { return null; }
            }
        }
        return null;
        //#else
        //$$ return matrices;
        //#endif
    }

    private static boolean matrixCall(Object stack, String name, Object... args) {
        if (stack == null) return false;
        for (Method m : stack.getClass().getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
            Class<?>[] ps = m.getParameterTypes();
            boolean ok = true;
            for (int i = 0; i < ps.length; i++) {
                if (ps[i].isPrimitive()) {
                    if (!(args[i] instanceof Float) && !(args[i] instanceof Integer)) { ok = false; break; }
                } else if (args[i] != null && !ps[i].isInstance(args[i])) { ok = false; break; }
            }
            if (!ok) continue;
            try { m.setAccessible(true); m.invoke(stack, args); return true; } catch (Throwable ignored) { }
        }
        return false;
    }

    public void pushMatrix() { matrixCall(matricesRaw(), "push"); }

    public void popMatrix() { matrixCall(matricesRaw(), "pop"); }

    /** MatrixStack#scale(float,float,float) / Matrix3x2fStack#scale(float,float) 都按实参数适配。 */
    public void scaleMatrix(float x, float y, float z) {
        Object stack = matricesRaw();
        if (matrixCall(stack, "scale", x, y, z)) return;
        matrixCall(stack, "scale", x, y);
    }

    public int getScaledWindowWidth() {
        //#if MC >= 12001
        return context.getScaledWindowWidth();
        //#else
        //$$ return MinecraftClient.getInstance().getWindow().getScaledWidth();
        //#endif
    }

    public int getScaledWindowHeight() {
        //#if MC >= 12001
        return context.getScaledWindowHeight();
        //#else
        //$$ return MinecraftClient.getInstance().getWindow().getScaledHeight();
        //#endif
    }


}
