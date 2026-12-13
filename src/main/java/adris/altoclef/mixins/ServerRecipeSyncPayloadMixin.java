package adris.altoclef.mixins;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/*
 * fabric:recipe_sync（Fabric API fabric-recipe-api-v1，PR #4926）完整配方接收器。
 *
 * 映射域分界：1.21.11 是 mojmap 节点、26.x 是 official，只有这两族能直接用
 * net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket 与
 * net.minecraft.client.multiplayer.ClientPacketListener；1.21.10 及更早是 Yarn 域，
 * 该通道的 Yarn 侧 payload 类名/解码格式待实证，本轮不编译（降级 VANILLA_BOOK）。
 *
 * 低节点保留一个无注入体的空 @Mixin 类：避免 preprocessor 产出「只有 package 声明的空文件」
 * 被 javac 21 当成 compact source file 报错，也保证十节点都有合法顶层类。
 *
 * 解码：payload 为 Fabric API 内部 record，用反射读 recipes()/entries()，逐条取
 * id / type / result / ingredients；解码失败保留上一代快照，不抛错、不断线。
 *
 * 待 javap/Runner 实证：1.21.11/26.x 的 handleCustomPayload 描述符、payload accessor 名、
 * fabric:recipe_sync 的 wire format 跨版本一致性。
 */
//#if MC >= 12111
//$$ //#if MC >= 26010
//$$ @Mixin(value = net.minecraft.client.multiplayer.ClientPacketListener.class, remap = false)
//$$ //#else
//$$ @Mixin(net.minecraft.client.multiplayer.ClientPacketListener.class)
//$$ //#endif
//$$ public abstract class ServerRecipeSyncPayloadMixin {
//$$
//$$     private static final String CHANNEL = "fabric:recipe_sync";
//$$
//$$     //#if MC >= 26010
//$$     @Inject(method = "handleCustomPayload", at = @At("HEAD"), remap = false)
//$$     private void altoClefOnRecipeSyncPayload(
//$$             net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket packet, CallbackInfo ci) {
//$$         ServerDataEvents.fabricRecipesArrived(decodeIfTarget(packet.payload()));
//$$     }
//$$     //#else
//$$     @Inject(method = "handleCustomPayload", at = @At("HEAD"))
//$$     private void altoClefOnRecipeSyncPayload(
//$$             net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket packet, CallbackInfo ci) {
//$$         ServerDataEvents.fabricRecipesArrived(decodeIfTarget(packet.payload()));
//$$     }
//$$     //#endif
//$$
//$$     private static List<RecipeEntry> decodeIfTarget(Object payload) {
//$$         if (payload == null) {
//$$             return List.of();
//$$         }
//$$         Object type = call(payload, "type");
//$$         Object id = type == null ? null : call(type, "id");
//$$         if (id == null || !CHANNEL.equals(String.valueOf(id))) {
//$$             return List.of();
//$$         }
//$$         return decode(payload);
//$$     }
//$$
//$$     /** 反射解码已合并的 recipe_sync payload -> 只含 JDK 类型的 RecipeEntry 列表。 */
//$$     private static List<RecipeEntry> decode(Object payload) {
//$$         List<RecipeEntry> out = new ArrayList<>();
//$$         if (payload == null) {
//$$             return out;
//$$         }
//$$         try {
//$$             Object recipes = null;
//$$             for (String m : new String[]{"recipes", "entries"}) {
//$$                 try {
//$$                     recipes = payload.getClass().getMethod(m).invoke(payload);
//$$                     break;
//$$                 } catch (NoSuchMethodException ignored) {
//$$                     // 试下一个 accessor
//$$                 }
//$$             }
//$$             if (!(recipes instanceof Iterable<?> it)) {
//$$                 return out;
//$$             }
//$$             for (Object entry : it) {
//$$                 RecipeEntry e = toEntry(entry);
//$$                 if (e != null && e.hasId()) {
//$$                     out.add(e);
//$$                 }
//$$             }
//$$         } catch (Throwable t) {
//$$             System.err.println("[AltoClef] fabric:recipe_sync 解码降级，保留上一代："
//$$                     + t.getClass().getSimpleName());
//$$         }
//$$         return List.copyOf(out);
//$$     }
//$$
//$$     private static RecipeEntry toEntry(Object entry) {
//$$         if (entry == null) {
//$$             return null;
//$$         }
//$$         try {
//$$             String id = str(entry, "id");
//$$             if (id == null || id.isEmpty()) {
//$$                 return null;
//$$             }
//$$             if (!id.contains(":")) {
//$$                 id = "minecraft:" + id;
//$$             }
//$$             String type = str(entry, "type");
//$$             Object result = call(entry, "result");
//$$             String outputId = result == null ? null : str(result, "id", "item");
//$$             int count = 1;
//$$             if (result != null) {
//$$                 Object c = call(result, "count");
//$$                 if (c instanceof Number n) {
//$$                     count = Math.max(1, n.intValue());
//$$                 }
//$$             }
//$$             List<String> ingredients = new ArrayList<>();
//$$             Object ings = call(entry, "ingredients");
//$$             if (ings instanceof Iterable<?> it) {
//$$                 for (Object ing : it) {
//$$                     String iid = ing instanceof String s ? s : str(ing, "id", "item", "tag");
//$$                     if (iid != null && !iid.isEmpty()) {
//$$                         ingredients.add(iid.startsWith("#") || iid.contains(":") ? iid : "minecraft:" + iid);
//$$                     }
//$$                 }
//$$             }
//$$             return new RecipeEntry(id, null, type == null ? "unknown" : type, List.copyOf(ingredients),
//$$                     outputId, count, "", List.of());
//$$         } catch (Throwable t) {
//$$             return null;
//$$         }
//$$     }
//$$
//$$     private static Object call(Object o, String... names) {
//$$         if (o == null) {
//$$             return null;
//$$         }
//$$         for (String n : names) {
//$$             try {
//$$                 return o.getClass().getMethod(n).invoke(o);
//$$             } catch (ReflectiveOperationException ignored) {
//$$                 // 试下一个名字
//$$             }
//$$         }
//$$         return null;
//$$     }
//$$
//$$     private static String str(Object o, String... names) {
//$$         Object v = call(o, names);
//$$         return v == null ? null : String.valueOf(v);
//$$     }
//$$ }
//#else
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
public abstract class ServerRecipeSyncPayloadMixin {
}
//#endif
