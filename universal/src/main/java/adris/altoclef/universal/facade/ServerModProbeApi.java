package adris.altoclef.universal.facade;

import java.util.List;
import java.util.Set;

/**
 * 服务器模组能力探测门面（JEI 四态），只做"对端有没有、能不能发"，绝不当配方来源。
 *
 * 判定规则：
 *  - ABSENT               服务端 channel 广播中无 jei:*，或探测已完成且确认无对端 -> 走纯 vanilla 路径。
 *  - PRESENT_SERVER_SIDE  服务端 minecraft:register 广播含 jei.* channel -> 注册同名出向 channel，
 *                         只发不收；配方仍取 vanilla 包 / fabric:recipe_sync。
 *  - PRESENT_CLIENT_ONLY  仅本地客户端装了 JEI（Fabric 侧存在 jei mod 容器但服务端未广播）-> 不注册、
 *                         不伪装，日志标 CLIENT_ONLY。
 *  - PROBE_FAILED         握手超时或 channel 名解析异常 -> 记 warning，不抛错、不阻塞启动，按 ABSENT 走。
 *
 * JEI 协议硬约束（实证）：channel 只有 jei:recipe_transfer、jei:request_cheat_permission、
 * jei:give_item_stack、jei:delete_player_item、jei:set_hotbar_item_stack、jei:cheat_permission 六个，
 * 协议版本字符串固定 "3"，全部为 .optional() 语义（对端不装不得导致断线）。这六个 channel 里
 * 没有任何配方本体：1.21.2+ 配方走 vanilla ClientboundUpdateRecipesPacket 或 fabric:recipe_sync，
 * 1.21.1 及以前 JEI 从本地 RecipeManager 建表。因此本门面刻意不提供任何"从 JEI 取配方"的方法。
 *
 * 与真实 JEI 共存：ClientPlayNetworking.registerGlobalReceiver 在 channel 已有 handler 时返回 false
 * 且不覆盖，先注册者获胜；返回 false 时本桥接立即降级为纯观察者，不抢 channel。注册时机应放在
 * ClientPlayConnectionEvents.INIT（JEI 通常 client init 注册），实际先后顺序待 Runner 实测。
 * cheat 类 channel 默认只监听不主动声明，避免反作弊把"声明 give_item_stack"当异常特征（待实测）。
 *
 * 线程：probe() 可在任意线程调用且必须无阻塞（返回最近一次探测结果）；重新探测由分片在连接
 * 生命周期事件里异步完成，完成后经 ServerDataListenerApi.onServerModDetected 派发。
 */
public interface ServerModProbeApi {

    /** 最近一次 JEI 探测结果，未探测时返回 status=PROBE_FAILED 且 detail 说明"尚未探测"，不返回 null。 */
    ProbeResult jei();

    /** JEI 状态快捷取值。 */
    default JeiStatus jeiStatus() {
        return jei().status();
    }

    /** 服务端 minecraft:register 广播过的 channel 全名集合（如 "jei:recipe_transfer"），不可变。 */
    Set<String> advertisedChannels();

    /** 指定 modId 是否在服务端广播中被观测到；未知/未探测返回 false，不抛错。 */
    boolean serverModPresent(String modId);

    /** 本地客户端是否装了该 mod（Fabric mod 容器，反射读取，壳不编译 fabricmc）。 */
    boolean clientModPresent(String modId);

    /**
     * 配方来源断言：恒为 true 才合规。任何实现若让配方来自 jei:* channel，必须在此返回 false，
     * 静态冒烟与契约单测据此判失败。分片实现建议直接 `return true;` 并在注释写明来源。
     */
    boolean recipesComeFromVanillaOrFabricSync();

    /** 请求授予 JEI cheat 权限（仅 PRESENT_SERVER_SIDE 且有 cheat_permission 时有效），非阻塞。 */
    void requestCheatPermission();

    /** 当前是否已获 cheat 权限，断线后必须为 false。 */
    boolean cheatGranted();

    /** JEI 四态。 */
    enum JeiStatus {
        ABSENT,
        PRESENT_SERVER_SIDE,
        PRESENT_CLIENT_ONLY,
        PROBE_FAILED
    }

    /** JEI 协议常量：版本串与六个 channel，分片必须逐字使用，不得自行扩展。 */
    interface JeiProtocol {
        String VERSION = "3";
        String MOD_ID = "jei";
        List<String> CHANNELS = List.of(
                "jei:recipe_transfer",
                "jei:request_cheat_permission",
                "jei:give_item_stack",
                "jei:delete_player_item",
                "jei:set_hotbar_item_stack",
                "jei:cheat_permission");
        List<String> OBSERVE_ONLY_CHANNELS = List.of("jei:recipe_transfer", "jei:cheat_permission");
    }

    /** 探测结果 DTO，纯 JDK 类型。 */
    record ProbeResult(JeiStatus status, String protocolVersion, List<String> channels,
                       boolean channelClaimed, long probedAtMillis, String detail) {
        public ProbeResult {
            channels = channels == null ? List.of() : List.copyOf(channels);
            detail = detail == null ? "" : detail;
        }

        public static ProbeResult unknown(String why) {
            return new ProbeResult(JeiStatus.PROBE_FAILED, JeiProtocol.VERSION, List.of(), false,
                    System.currentTimeMillis(), why);
        }

        public static ProbeResult absent() {
            return new ProbeResult(JeiStatus.ABSENT, JeiProtocol.VERSION, List.of(), false,
                    System.currentTimeMillis(), "服务端未广播 jei:* channel");
        }
    }
}
