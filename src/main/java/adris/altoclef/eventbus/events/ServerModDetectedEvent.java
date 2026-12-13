package adris.altoclef.eventbus.events;

import adris.altoclef.universal.facade.ServerModProbeApi.JeiStatus;
import adris.altoclef.universal.facade.ServerModProbeApi.ProbeResult;

import java.util.List;

/**
 * 服务端模组能力探测收敛（minecraft:register 广播解析完 / JEI 探测结束）。
 * 由 ServerDataEvents.jeiProbeFinished 发布，事件名对应 EventApi.Events.SERVER_MOD_DETECTED。
 *
 * 本事件只表达"能力位"，绝不携带配方：jei:* 六个 channel 不含配方本体，
 * 配方来源恒为 vanilla 包或 fabric:recipe_sync（ServerDataSnapshot.source）。
 */
public final class ServerModDetectedEvent {

    public final ProbeResult probe;
    public final JeiStatus jeiStatus;

    /** JEI 协议版本串，固定 "3"，与 ServerModProbeApi.JeiProtocol.VERSION 同源。 */
    public final String protocolVersion;

    /** 服务端广播且与本地注册成功的 channel 列表（不可变）。 */
    public final List<String> channels;

    public final boolean channelClaimed;
    public final long probedAtMillis;
    public final String detail;

    public ServerModDetectedEvent(ProbeResult probe) {
        this.probe = probe == null ? ProbeResult.unknown("探测回调为空") : probe;
        this.jeiStatus = this.probe.status();
        this.protocolVersion = this.probe.protocolVersion();
        this.channels = this.probe.channels();
        this.channelClaimed = this.probe.channelClaimed();
        this.probedAtMillis = this.probe.probedAtMillis();
        this.detail = this.probe.detail();
    }

    /** 服务端确有 JEI（而非仅客户端安装）。 */
    public boolean isJeiServerSide() {
        return jeiStatus == JeiStatus.PRESENT_SERVER_SIDE;
    }
}
