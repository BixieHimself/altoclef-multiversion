package adris.altoclef.multiversion.jeibridge;

import adris.altoclef.multiversion.serverdata.ServerDataEvents;
import adris.altoclef.universal.facade.ServerModProbeApi.ProbeResult;

import java.util.Set;

/**
 * 虚拟 JEI 的网络侧实现：只注册 observe channel、只监听、默认不发任何 payload。
 *
 * 设计边界（A 路实证，不可绕过）：
 *  - JEI 自有 channel 只有六条（见 JeiProtocol），其中没有任何配方本体。1.21.2 起配方存于服务端，
 *    JEI 官方 FAQ 要求双端安装；客户端收到的是 vanilla ClientboundUpdateRecipesPacket（仅展示数据，
 *    1.21.2 起不再全量同步）与 fabric:recipe_sync（1.21.10+，JEI 已采用）。伪装 jei:* channel
 *    收不到任何配方，所以本类**不提供任何从 JEI 取配方的入口**，配方一律由 RecipeSnapshotBuilder /
 *    fabric:recipe_sync 回调进入 ServerDataEvents。
 *  - registerGlobalReceiver 在 channel 已有 handler 时返回 false 且不覆盖，先注册者获胜；
 *    返回 false 立即降级观察者（JeiCapabilityState.OBSERVER），不抢 channel、不发 payload。
 *  - 注册时机放在 ClientPlayConnectionEvents.INIT；与真实 JEI client init 的先后顺序待 Runner 实测。
 *  - 不写死任何物品/方块 ID；不 import jei.** / net.minecraft.item.Items 等编译期类。
 *
 * preprocessor 分支：
 *  - MC >= 12102：配方服务端化语义。此档 vanilla 包不再含完整配方，桥接只做能力位，
 *    配方可信来源切到 fabric:recipe_sync（>=12110）或离线 JSON 保底。
 *  - MC >= 12110：额外监听 fabric:recipe_sync 的存在性（只记"对端支持"能力位，解码交给 W2 的
 *    RecipeSnapshotBuilder.fromFabricSync，本类不解码、不产 RecipeEntry）。
 *  - MC >= 26010：official 名，Mixin/网络注册需 remap = false（本路不写 mixin， mixin 侧由 W2/W4
 *    的 JeiBridgeMixin 按同阈值切 remap；此处仅保留同名常量与注释，避免 remap 把字符串 channel 改坏）。
 *    channel 名是字符串常量、不参与 remap，legacy/modern 完全一致。
 */
public final class JeiNetworkBridge {

    /** 由分片在 ClientPlayConnectionEvents.INIT 注入：注册 receiver，返回 observe channel 是否全部抢占成功。 */
    public interface ReceiverRegistrar {
        boolean register(String channel);

        void unregister(String channel);
    }

    /** 由分片提供：反射读 Fabric mod 容器，壳不编译 fabricmc。 */
    public interface LocalModProbe {
        boolean present(String modId);
    }

    /** 由分片提供：向对端发一条 payload；默认实现为 no-op，桥接自身从不主动调用作弊发送。 */
    public interface PayloadSender {
        boolean send(String channel, byte[] payload);
    }

    private final JeiCapabilityState state;
    private final ReceiverRegistrar registrar;
    private final LocalModProbe localMods;
    private final PayloadSender sender;
    private final Set<String> advertised;
    private final String nodeVersion;

    public JeiNetworkBridge(String nodeVersion, Set<String> advertisedChannels,
                            ReceiverRegistrar registrar, LocalModProbe localMods, PayloadSender sender) {
        this.nodeVersion = nodeVersion == null ? "unknown" : nodeVersion;
        this.advertised = advertisedChannels == null ? Set.of() : Set.copyOf(advertisedChannels);
        this.registrar = registrar;
        this.localMods = localMods;
        this.sender = sender;
        this.state = new JeiCapabilityState();
    }

    public JeiCapabilityState state() {
        return state;
    }

    /** 服务端 minecraft:register 广播的全名集合（不可变）。 */
    public Set<String> advertisedChannels() {
        return advertised;
    }

    /** 本地客户端是否装了指定 mod（经 LocalModProbe 反射，壳不编译 fabricmc）。 */
    public boolean localJeiPresent(String modId) {
        return localMods != null && localMods.present(modId);
    }

    /**
     * 连接 INIT 时调用：先尝试注册 observe-only channel，再按广播判定四态。
     * 任何异常都转成 PROBE_FAILED，不抛出到网线程。
     */
    public ProbeResult probeAndRegister() {
        try {
            JeiProtocol.assertMatchesFacade();
            boolean claimed = true;
            boolean anyJeiAdvertised = !JeiProtocol.jeiChannelsIn(advertised).isEmpty();
            // 服务端完全没广播 jei:* 时不注册任何 channel：避免"客户端单方面声明"被反作弊当特征。
            if (anyJeiAdvertised && registrar != null) {
                for (String channel : JeiProtocol.OBSERVE_ONLY_CHANNELS) {
                    if (!registrar.register(channel)) {
                        claimed = false; // 真实 JEI 已占位 -> 立即降级观察者
                        break;
                    }
                }
            } else {
                claimed = false;
            }
            boolean localJei = localMods != null && localMods.present(JeiProtocol.MOD_ID);
            ProbeResult result = state.resolve(advertised, claimed, localJei);
            ServerDataEvents.jeiProbeFinished(result);
            return result;
        } catch (Throwable t) {
            ProbeResult r = state.fail("JEI 探测异常(" + t.getClass().getSimpleName() + ") node=" + nodeVersion);
            ServerDataEvents.jeiProbeFinished(r);
            return r;
        }
    }

    /** 断线：注销我们占到的 channel、重置四态与 cheat 权限。 */
    public void disconnect() {
        if (registrar != null && state.snapshot().channelClaimed()) {
            for (String channel : JeiProtocol.OBSERVE_ONLY_CHANNELS) {
                try {
                    registrar.unregister(channel);
                } catch (Throwable ignored) {
                    // 断线路径不抛错
                }
            }
        }
        state.reset();
    }

    /**
     * 仅供显式用户动作（/altoclef jei cheat）调用；默认路径不调用。
     * 观察者模式、非 PRESENT_SERVER_SIDE、或服务端未广播 request_cheat_permission 时一律拒绝。
     */
    public boolean requestCheatPermission() {
        if (!state.maySend() || !advertised.contains(JeiProtocol.CHANNEL_REQUEST_CHEAT_PERMISSION)) {
            return false;
        }
        if (sender == null) {
            return false;
        }
        // payload 首字段固定协议版本 "3"；只发权限请求，绝不发 give/delete/hotbar。
        byte[] payload = JeiProtocol.VERSION.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        boolean ok = sender.send(JeiProtocol.CHANNEL_REQUEST_CHEAT_PERMISSION, payload);
        if (!ok) {
            state.fail("request_cheat_permission 发送失败，降级为不发送");
        }
        return ok;
    }

    /** 收到 jei:cheat_permission 时由分片 receiver 回调（只更新能力位，不产配方）。 */
    public void onCheatPermission(boolean granted) {
        state.setCheatGranted(granted);
        ServerDataEvents.cheatPermission(granted);
    }

    /** 收到 jei:recipe_transfer 时只记一条观测日志所需的能力位，不解析物品、不产配方。 */
    public void onRecipeTransferObserved() {
        // 刻意留空：转移请求由服务端 JEI 处理；本桥接不构造 ItemStack、不回包。
    }

    // ------------------------------------------------------------------
    // 版本语义标签（编译期常量，供 Mixin/分片选择行为；不产生 MC 类型依赖）
    // ------------------------------------------------------------------

    /**
     * true 表示"配方存于服务端，客户端只收到展示数据"。此档下本桥接永不把 jei:* 当配方源，
     * 完整配方只能来自 fabric:recipe_sync 或离线 JSON 保底。
     */
    //#if MC >= 12102
public static final boolean RECIPES_SERVER_SIDE = true;
    //#else
    //$$ public static final boolean RECIPES_SERVER_SIDE = false;
    //#endif

    /** 1.21.10+ Fabric API 提供 fabric:recipe_sync（按 serializer 分组下发完整配方）。 */
    //#if MC >= 12110
    //$$ public static final String FABRIC_RECIPE_SYNC_CHANNEL = "fabric:recipe_sync";
    //$$ public static final boolean FABRIC_RECIPE_SYNC_AVAILABLE = true;
    //#else
public static final String FABRIC_RECIPE_SYNC_CHANNEL = "";
public static final boolean FABRIC_RECIPE_SYNC_AVAILABLE = false;
    //#endif

    /**
     * 26.1+ 无混淆、official 名即运行名：配套 Mixin 必须写 remap = false，且不需要 refmap。
     * channel 名是纯字符串常量，不参与 remap，故 legacy/modern 的协议完全一致；
     * 需要 remap=false 的只有 MC 类引用（ClientPacketListener 等），由 W2/W4 的 mixin 按同阈值切换。
     */
    //#if MC >= 26010
    //$$ public static final boolean OFFICIAL_NAMES = true;
    //$$ public static final boolean MIXIN_REMAP = false;
    //#else
public static final boolean OFFICIAL_NAMES = false;
public static final boolean MIXIN_REMAP = true;
    //#endif

    /** 断言：任何节点、任何四态下配方来源都必须是 vanilla/fabric-sync/离线 JSON，绝不来自 JEI。 */
    public static void assertVanillaRecipeSourcing() {
        if (!new JeiCapabilityState().recipesComeFromVanillaOrFabricSync()) {
            throw new AssertionError("配方来源被改成 JEI channel，违反 A 路实证约束");
        }
    }
}
