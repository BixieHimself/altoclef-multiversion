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
 * 1.21.10+ 才展开：fabric:recipe_sync（Fabric API fabric-recipe-api-v1，PR #4926）完整配方接收器。
 * 该 channel 在 1.21.9 及以下不存在，整类由 MC >= 12110 条件块包住，低节点展开为空文件。
 *
 * 实现方式选择：不直接 implements 新版 ClientPayloadHandler/registerLarge 接口（Fabric impl 的
 * payload record 与注册时机跨 1.21.10~26.3 有差异，且 build.gradle 未单独声明 recipe-api 模块），
 * 而是 mixin ClientPlayNetworkHandler.onCustomPayload / handleCustomPayload 的 HEAD，只在
 * channel id 等于 "fabric:recipe_sync" 时把 payload 交给解码器翻成 RecipeEntry DTO，
 * 再调 ServerDataEvents.fabricRecipesArrived(decoded)。非目标 channel 直接返回，零开销。
 * 这样既不抢 jei:* channel，也不依赖 Fabric Networking 接 vanilla 包（它接不到）。
 *
 * 解码：payload 为 Fabric API 内部 record（按 serializer 分组、与旧 vanilla 格式不同，
 * 超 1 MiB 由 FabricPacketSplitter 分片后到达本 hook 时已合并）。这里用反射读
 * recipes()/entries()，逐条取 id / type / result / ingredients，任何字段缺失或 id 为空的条目
 * 直接丢弃（ServerDataEvents + RecipeSnapshotBuilder 只会接受 hasId() 为 true 的条目）。
 * 解码失败保留上一代 VANILLA_BOOK 快照，generation 不变，不抛错、不断线。
 *
 * 待 javap/Runner 实证（未在实机验证）：
 *  - fabric:recipe_sync 的 payload 类全限定名与 accessor 名（1.21.10 首版 vs 26.x registerLarge 版
 *    wire format 是否一致），当前按方法名反射探测，实证后可改强类型；
 *  - 26.x 的 hook 名是否为 handleCustomPayload(CustomPayload) 且 remap=false；
 *  - 1.21.10/1.21.11 的 onCustomPayload 描述符（CustomPayload 接口 vs ClientboundCustomPayloadPacket）。
 */
//#if MC >= 12110
//#if MC >= 26010
//$$ @Mixin(value = net.minecraft.client.multiplayer.ClientPacketListener.class, remap = false)
//#else
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
//#endif
//$$ public abstract class ServerRecipeSyncPayloadMixin {

//$$     /** 与 Fabric API 的 channel id 逐字一致，不拼任何物品/方块 ID。 */
//$$     private static final String CHANNEL = "fabric:recipe_sync";

    //#if MC >= 26010
    //$$ @Inject(method = "handleCustomPayload", at = @At("HEAD"))
    //$$ private void altoClefOnRecipeSyncPayload(net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket packet,
    //$$                                           CallbackInfo ci) {
    //$$     Object payload = packet.payload();
    //$$     Object type = call(payload, "type");
    //$$     Object id = type == null ? null : call(type, "id");
    //$$     if (id == null || !CHANNEL.equals(String.valueOf(id))) {
    //$$         return;
    //$$     }
    //$$     // 不 cancel：JEI 等仍可消费同一 payload（与本类并行观察，不抢 channel）。
    //$$     ServerDataEvents.fabricRecipesArrived(decode(payload));
    //$$ }
    //#else
    @Inject(method = "onCustomPayload", at = @At("HEAD"))
    private void altoClefOnRecipeSyncPayload(
            net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket packet, CallbackInfo ci) {
        Object payload = packet.payload();
        Object type = call(payload, "type");
        Object id = type == null ? null : call(type, "id");
        if (id == null || !CHANNEL.equals(String.valueOf(id))) {
            return;
        }
        // 不 cancel：与 JEI 等并行观察同一 payload，不抢占 channel。
        ServerDataEvents.fabricRecipesArrived(decode(payload));
    }
    //#endif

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
                    // 试下一个 accessor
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

//$$     private static Object call(Object o, String... names) {
//$$         for (String n : names) {
//$$             try {
//$$                 return o.getClass().getMethod(n).invoke(o);
//$$             } catch (ReflectiveOperationException ignored) {
                // 试下一个名字
//$$             }
//$$         }
//$$         return null;
//$$     }

//$$     private static String str(Object o, String... names) {
//$$         Object v = call(o, names);
//$$         return v == null ? null : String.valueOf(v);
//$$     }
//$$ }
//#endif
