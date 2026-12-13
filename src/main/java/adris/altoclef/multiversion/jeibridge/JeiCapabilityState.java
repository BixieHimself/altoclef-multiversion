package adris.altoclef.multiversion.jeibridge;

import adris.altoclef.universal.facade.ServerModProbeApi.JeiStatus;
import adris.altoclef.universal.facade.ServerModProbeApi.ProbeResult;

import java.util.List;

/**
 * JEI 能力四态状态机（纯 JDK，无 MC / Fabric 类型，可在 universal:test 里单测）。
 *
 * 状态转移（每次连接从 UNPROBED 开始）：
 *
 *   UNPROBED --registerChannels()--> 逐 channel 尝试 registerGlobalReceiver
 *        ├─ 任一 observe channel 返回 false（真实 JEI 已占位） -> OBSERVER（仍报 PRESENT_SERVER_SIDE，
 *        │   但 channelClaimed=false，本桥接不抢、不发任何包，只保留 vanilla/fabric 配方路径）
 *        ├─ 全部注册成功且服务端广播含 jei:* -> PRESENT_SERVER_SIDE
 *        ├─ 服务端未广播 jei:*，本地 mod 容器有 jei -> PRESENT_CLIENT_ONLY（不注册、不伪装）
 *        ├─ 服务端未广播且本地无 jei -> ABSENT
 *        └─ 解析/握手异常或超时 -> PROBE_FAILED（按 ABSENT 行为走，不抛错、不阻塞启动）
 *
 * 断线：reset() 回到 UNPROBED，cheatGranted 强制 false，避免跨服串数据。
 *
 * 断言：{@link #recipesComeFromVanillaOrFabricSync()} 恒 true。本类与其调用方都不存在
 * "从 jei:* 取配方"的代码路径；若日后有人加了 JEI 配方入口，必须同时把该断言改 false，
 * 静态冒烟（verify-serverdata.sh 的 grep 禁止项）与契约单测都会先失败。
 */
public final class JeiCapabilityState {

    /** 内部阶段：未探测 / 已探测（对外仍映射成门面四态）。 */
    private enum Phase {
        UNPROBED, PROBED, FAILED, OBSERVER
    }

    private final Object lock = new Object();
    private Phase phase = Phase.UNPROBED;
    private JeiStatus status = JeiStatus.PROBE_FAILED;
    private List<String> channels = List.of();
    private boolean channelClaimed;
    private boolean cheatGranted;
    private long probedAtMillis;
    private String detail = "尚未探测";

    public JeiCapabilityState() {
        JeiProtocol.assertMatchesFacade();
    }

    /** 配方来源断言：恒 true，桥接不污染源。 */
    public boolean recipesComeFromVanillaOrFabricSync() {
        return true;
    }

    /**
     * 服务端广播到达后的判定。advertised 为 minecraft:register 的全名集合；
     * claimed 为 registerGlobalReceiver 对 observe channel 是否全部返回 true。
     * localJeiPresent 由分片反射读 Fabric mod 容器得到（壳不编译 fabricmc）。
     */
    public ProbeResult resolve(Iterable<String> advertised, boolean claimed, boolean localJeiPresent) {
        synchronized (lock) {
            List<String> jei = JeiProtocol.jeiChannelsIn(advertised);
            probedAtMillis = System.currentTimeMillis();
            if (claimed && !jei.isEmpty()) {
                phase = Phase.PROBED;
                status = JeiStatus.PRESENT_SERVER_SIDE;
                channels = jei;
                channelClaimed = true;
                detail = "服务端广播 jei:* 且本桥接持有 observe channel";
            } else if (!claimed && !jei.isEmpty()) {
                // registerGlobalReceiver 返回 false = 真实 JEI 已占位，立即降级为观察者，不抢 channel。
                phase = Phase.OBSERVER;
                status = JeiStatus.PRESENT_SERVER_SIDE;
                channels = jei;
                channelClaimed = false;
                detail = "真实 JEI 已占位 jei:*，本桥接降级为观察者（不发任何 payload）";
            } else if (localJeiPresent) {
                phase = Phase.PROBED;
                status = JeiStatus.PRESENT_CLIENT_ONLY;
                channels = List.of();
                channelClaimed = false;
                detail = "仅客户端装 JEI，服务端未广播，不注册不伪装";
            } else {
                phase = Phase.PROBED;
                status = JeiStatus.ABSENT;
                channels = List.of();
                channelClaimed = false;
                detail = "服务端未广播 jei:* channel";
            }
            return snapshot();
        }
    }

    /** 握手超时 / channel 名解析异常：不抛错、不阻塞启动，行为等同 ABSENT。 */
    public ProbeResult fail(String why) {
        synchronized (lock) {
            phase = Phase.FAILED;
            status = JeiStatus.PROBE_FAILED;
            channels = List.of();
            channelClaimed = false;
            cheatGranted = false;
            probedAtMillis = System.currentTimeMillis();
            detail = why == null ? "探测失败" : why;
            return snapshot();
        }
    }

    /** 断线重置：cheat 权限与 channel 占用全部作废。 */
    public void reset() {
        synchronized (lock) {
            phase = Phase.UNPROBED;
            status = JeiStatus.PROBE_FAILED;
            channels = List.of();
            channelClaimed = false;
            cheatGranted = false;
            probedAtMillis = 0L;
            detail = "尚未探测（断线后已重置）";
        }
    }

    public boolean isObserver() {
        synchronized (lock) {
            return phase == Phase.OBSERVER;
        }
    }

    /** 只有 PRESENT_SERVER_SIDE 且本桥接持有 channel 时才允许发 request_cheat_permission。 */
    public boolean maySend() {
        synchronized (lock) {
            return phase == Phase.PROBED && status == JeiStatus.PRESENT_SERVER_SIDE && channelClaimed;
        }
    }

    public void setCheatGranted(boolean granted) {
        synchronized (lock) {
            cheatGranted = granted && status == JeiStatus.PRESENT_SERVER_SIDE;
        }
    }

    public boolean cheatGranted() {
        synchronized (lock) {
            return cheatGranted;
        }
    }

    /** 未探测时返回 PROBE_FAILED + detail 说明，绝不返回 null（门面契约）。 */
    public ProbeResult snapshot() {
        synchronized (lock) {
            return new ProbeResult(status, JeiProtocol.VERSION, channels, channelClaimed,
                    probedAtMillis, detail);
        }
    }
}
