package adris.altoclef.multiversion.jeibridge;

import adris.altoclef.universal.facade.ServerModProbeApi.JeiStatus;

import java.util.List;
import java.util.Set;

/**
 * JEI 协议常量，逐字复制 ServerModProbeApi.JeiProtocol（六 channel + 版本 "3"）。
 *
 * 为什么不在分片里另写一份：门面里的 JeiProtocol 是契约，桥接实现若漂移一个字符，
 * 服务端就会把我们的 payload 当未知包丢弃且无日志（A 路实证）。本类只在构造期做一次
 * 一致性断言 {@link #assertMatchesFacade()}，不一致直接 IllegalStateException，fail-closed。
 *
 * 全部 channel 名都是字符串常量，不 import 任何 jei.** 类，壳与分片都不产生 JEI 编译期依赖。
 * 语义均为 optional：对端不注册时静默忽略，不得导致断线（Fabric Networking 无 required 概念，
 * 用 canSend()/received 判定，等价于 NeoForge 的 .optional()）。
 *
 * 这六个 channel 里没有一个是"配方本体"通道：1.21.2+ 配方走 vanilla
 * ClientboundUpdateRecipesPacket（仅展示数据）与 fabric:recipe_sync（1.21.10+，完整配方），
 * 1.21.1 及以前 JEI 从本地 RecipeManager 建表。故本包刻意不提供任何取配方的入口。
 */
public final class JeiProtocol {

    public static final String VERSION = "3";
    public static final String MOD_ID = "jei";

    public static final String CHANNEL_RECIPE_TRANSFER = "jei:recipe_transfer";
    public static final String CHANNEL_REQUEST_CHEAT_PERMISSION = "jei:request_cheat_permission";
    public static final String CHANNEL_GIVE_ITEM_STACK = "jei:give_item_stack";
    public static final String CHANNEL_DELETE_PLAYER_ITEM = "jei:delete_player_item";
    public static final String CHANNEL_SET_HOTBAR_ITEM_STACK = "jei:set_hotbar_item_stack";
    public static final String CHANNEL_CHEAT_PERMISSION = "jei:cheat_permission";

    /** 与门面逐字同序。 */
    public static final List<String> CHANNELS = List.of(
            CHANNEL_RECIPE_TRANSFER,
            CHANNEL_REQUEST_CHEAT_PERMISSION,
            CHANNEL_GIVE_ITEM_STACK,
            CHANNEL_DELETE_PLAYER_ITEM,
            CHANNEL_SET_HOTBAR_ITEM_STACK,
            CHANNEL_CHEAT_PERMISSION);

    /** 默认只监听这两条：转移请求与权限广播。不主动声明 give/delete/hotbar 三件套。 */
    public static final List<String> OBSERVE_ONLY_CHANNELS =
            List.of(CHANNEL_RECIPE_TRANSFER, CHANNEL_CHEAT_PERMISSION);

    /** 作弊类 channel：默认不注册、不发送，只有显式开启且服务端已授权才考虑（默认关闭，待 Runner 实测反作弊特征）。 */
    public static final List<String> CHEAT_CHANNELS = List.of(
            CHANNEL_GIVE_ITEM_STACK, CHANNEL_DELETE_PLAYER_ITEM, CHANNEL_SET_HOTBAR_ITEM_STACK);

    private static final Set<String> CHANNEL_SET = Set.copyOf(CHANNELS);

    private JeiProtocol() {
    }

    public static boolean isJeiChannel(String fullName) {
        return fullName != null && CHANNEL_SET.contains(fullName);
    }

    /** 从服务端 minecraft:register 广播里筛出 jei:*，按 CHANNELS 顺序返回。 */
    public static List<String> jeiChannelsIn(Iterable<String> advertised) {
        if (advertised == null) {
            return List.of();
        }
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        for (String s : advertised) {
            if (isJeiChannel(s) && !out.contains(s)) {
                out.add(s);
            }
        }
        return List.copyOf(out);
    }

    /** 启动期自检：本类与门面常量必须完全一致。 */
    public static void assertMatchesFacade() {
        if (!VERSION.equals(adris.altoclef.universal.facade.ServerModProbeApi.JeiProtocol.VERSION)
                || !CHANNELS.equals(adris.altoclef.universal.facade.ServerModProbeApi.JeiProtocol.CHANNELS)
                || !OBSERVE_ONLY_CHANNELS.equals(
                        adris.altoclef.universal.facade.ServerModProbeApi.JeiProtocol.OBSERVE_ONLY_CHANNELS)) {
            throw new IllegalStateException("JeiProtocol 与 ServerModProbeApi.JeiProtocol 漂移，拒绝装载 JEI 桥接");
        }
    }

    /** 四态枚举别名，值来源唯一为门面，避免两套枚举漂移。 */
    public static JeiStatus statusAbsent() {
        return JeiStatus.ABSENT;
    }
}
