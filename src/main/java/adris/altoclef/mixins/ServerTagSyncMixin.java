package adris.altoclef.mixins;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * 服务器标签包监听：Hook = ClientPacketListener.handleUpdateTags(ClientboundUpdateTagsPacket)
 * @At("RETURN")（Yarn onSynchronizeTags / SynchronizeTagsS2CPacket）。映射域分支同
 * ServerRecipeSyncMixin：< 26010 写 official 名由 loom 重映射，>= 26010 用 remap = false。
 *
 * 标签包在 configuration 阶段与 play 阶段（/reload 后 PlayerList.reloadResources）各发一次；
 * 本 mixin 钩 play 阶段监听器，configuration 阶段的标签由 ServerDataEvents 的 JOIN 重采兜住
 * （ServerConnectionLifecycleMixin 的 onJoin -> ServerDataEvents.joined -> registryReady）。
 * JOIN 之前到达的 play 包由 ServerDataEvents 缓存，JOIN 时重放后才发 TAGS_UPDATED。
 *
 * 解析只做「TagKey/RegistryEntry -> "#namespace:path" -> 成员 ID」字符串化，不引用任何具体
 * TagKey 常量（不写死 #minecraft:wool），成员全部来自服务端包；取 tags 映射用反射兼容
 * Yarn/official/record accessor 差异（getTags()/tags()），失败退化为空 Map，不打断包处理。
 *
 * 待 javap/Runner 实证：
 *  - 1.21.5/.8/.10/.11 的 handleUpdateTags Intermediary 号与 RegistryEntry 的 toString 形状；
 *  - 26.x ClientPacketListener / ClientboundUpdateTagsPacket 包段与 remap=false（同配方 mixin）；
 *  - 单机集成服务器共享注册表、play 阶段 apply 被跳过时包内容可能为空，依赖 JOIN 重采路径。
 */
//#if MC >= 26010
//$$ @Mixin(value = net.minecraft.client.multiplayer.ClientPacketListener.class, remap = false)
//#else
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
//#endif
public abstract class ServerTagSyncMixin {

    //#if MC >= 26010
    //$$ @Inject(method = "handleUpdateTags", at = @At("RETURN"))
    //$$ private void altoClefAfterUpdateTags(
    //$$         net.minecraft.network.protocol.game.ClientboundUpdateTagsPacket packet, CallbackInfo ci) {
    //$$     ServerDataEvents.tagsArrived(readTags(packet));
    //$$ }
    //#else
    @Inject(method = "handleUpdateTags", at = @At("RETURN"))
    private void altoClefAfterUpdateTags(
            net.minecraft.network.protocol.game.ClientboundUpdateTagsPacket packet, CallbackInfo ci) {
        ServerDataEvents.tagsArrived(readTags(packet));
    }
    //#endif

    /** 把包内 tagsByRegistry 翻成 ServerDataEvents.tagsArrived 需要的 JDK Map（不可变、纯字符串）。 */
    private static Map<String, Map<String, List<String>>> readTags(Object packet) {
        Map<String, Map<String, List<String>>> out = new HashMap<>();
        if (packet == null) {
            return out;
        }
        try {
            Object byRegistry = null;
            for (String m : new String[]{"getTags", "tags"}) {
                try {
                    byRegistry = packet.getClass().getMethod(m).invoke(packet);
                    break;
                } catch (NoSuchMethodException ignored) {
                    // 试下一个 accessor 名
                }
            }
            if (!(byRegistry instanceof Map<?, ?> registries)) {
                return out;
            }
            for (Map.Entry<?, ?> reg : registries.entrySet()) {
                String kind = registryKind(reg.getKey());
                if (!(reg.getValue() instanceof Map<?, ?> tags)) {
                    continue;
                }
                Map<String, List<String>> kindMap = new LinkedHashMap<>();
                for (Map.Entry<?, ?> t : tags.entrySet()) {
                    String tagId = idOf(t.getKey(), true);
                    if (tagId.isEmpty()) {
                        continue;
                    }
                    List<String> members = new ArrayList<>();
                    if (t.getValue() instanceof Iterable<?> it) {
                        for (Object member : it) {
                            String id = idOf(member, false);
                            if (!id.isEmpty()) {
                                members.add(id);
                            }
                        }
                    }
                    kindMap.put(tagId, List.copyOf(members));
                }
                out.put(kind, Map.copyOf(kindMap));
            }
        } catch (Throwable t) {
            // 解析失败：返回已解析部分；空 Map 时 ServerDataEvents 保留上一代快照。
            System.err.println("[AltoClef] 标签包解析降级：" + t.getClass().getSimpleName());
        }
        return Map.copyOf(out);
    }

    /** RegistryKey 形如 "registry{minecraft:block}" / "minecraft:block"，取末段 namespace:path。 */
    private static String registryKind(Object key) {
        String s = idOf(key, false);
        int slash = s.lastIndexOf('/');
        if (slash >= 0) {
            s = s.substring(slash + 1);
        }
        return s.isEmpty() ? "unknown" : s;
    }

    /** TagKey / RegistryEntry / Identifier 统一取 "namespace:path"，tag 加 "#" 前缀。 */
    private static String idOf(Object o, boolean tag) {
        if (o == null) {
            return "";
        }
        String s = String.valueOf(o);
        int colon = s.indexOf(':');
        if (colon <= 0) {
            return "";
        }
        int start = Math.max(s.lastIndexOf('[', colon) + 1, s.lastIndexOf('=', colon) + 1);
        int end = s.length();
        for (char c : new char[]{']', ')', ',', '}'}) {
            int idx = s.indexOf(c, colon);
            if (idx > 0) {
                end = Math.min(end, idx);
            }
        }
        String id = s.substring(start, end).trim();
        if (id.isEmpty()) {
            return "";
        }
        return tag ? (id.startsWith("#") ? id : "#" + id) : id;
    }
}
