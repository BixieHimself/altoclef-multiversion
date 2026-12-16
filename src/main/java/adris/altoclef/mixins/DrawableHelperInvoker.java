package adris.altoclef.mixins;

//#if MC < 26010
import net.minecraft.client.gui.DrawContext;
//#endif
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

// 26.1 起 GuiGraphics 改名为 GuiGraphicsExtractor（NeoForged 1.21.11->26.1 迁移说明），
// 而 Yarn 的 DrawContext 自动对齐到 official 的 GuiGraphics 后，在 26.x 的 remapped
// classpath 里找不到字节码（run 49835143941: Failed to find bytecode for
// net/minecraft/client/gui/GuiGraphics）。本接口的所有实际内容仅在 MC<=11904 生效，
// 26.x 完全不被 DrawContextWrapper 引用，故 26.x 不保留 @Mixin 目标类引用。
//#if MC < 26010
@Mixin(DrawContext.class)
//#endif
public interface DrawableHelperInvoker {

//#if MC <= 11904
    //$$ @Invoker("drawHorizontalLine")
    //$$ void invokeDrawHorizontalLine(MatrixStack matrices, int x1, int x2, int y, int color);
    //$$
    //$$ @Invoker("drawVerticalLine")
    //$$ void invokeDrawVerticalLine(MatrixStack matrices, int x, int y1, int y2, int color);
//#endif
}
