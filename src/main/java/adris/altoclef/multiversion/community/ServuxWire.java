package adris.altoclef.multiversion.community;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 服务端下发协议口径：整合 Servux / MiniHUD、Fabric API 配方同步、ViaVersion Recipe Fix。
 *
 * Servux（DeepWiki / 兼容测试指南 / FEATURES）：
 *  - 通道与协议版本：servux:structures(3)、servux:hud_metadata(2)、servux:entity_data(1)、
 *    servux:litematics(1)、servux:tweaks(1)；握手由客户端发 METADATA_REQUEST，
 *    服务端回 sendMetadata{name,id,version,servux}，版本不符客户端 warn；
 *  - PacketSplitter：S2C 单包上限 1,048,571 B / 总 64 MB，C2S 32,762 B / 总 16 MB，
 *    ReadingSession 用会话键累积分片直到完成；
 *  - 发送失败按玩家 UUID 计数，MAX_FAILURES=4 后注销该客户端的更新；
 *  - MiniHUD：结构框默认 30 秒过期，实体缓存 50ms 刷新阈值 / 2.5s 超时 / 每 tick 5 次请求限速，
 *    LRU 淘汰，Servux 不可用时用 vanilla NBT query 兜底（需 OP）；
 *  - Servux 纯服务端，客户端不用装；0.1.x 唯一功能就是给 MiniHUD 发结构包围盒。
 *
 * Fabric API / JEI issue #4208：1.21.2 起 Mojang 不再默认下发配方，需要
 * RecipeSynchronization.synchronizeRecipeSerializer opted-in；JEI 没有该同步就看不到自定义配方。
 * ViaVersion Recipe Fix（MIT）：1.21.10+ 的 fabric:recipe_sync 对非原生协议客户端会崩，
 * 服务端按协议版本跳过该包。
 *
 * 本类只固化协议常量与判定规则，不实现网络收发（由既有反射网络桥承担）。
 * 许可证：Servux/MiniHUD 为弱 copyleft，只采用机制并独立重写；Fabric 文档 Apache-2.0；
 * ViaVersion Recipe Fix MIT。
 */
public final class ServuxWire {

    public static final Map<String, Integer> CHANNEL_VERSIONS;
    public static final int S2C_MAX_PACKET = 1_048_571;
    public static final long S2C_MAX_TOTAL = 67_108_864L;
    public static final int C2S_MAX_PACKET = 32_762;
    public static final long C2S_MAX_TOTAL = 16_777_216L;
    public static final int MAX_FAILURES = 4;
    public static final long STRUCTURE_BOX_EXPIRY_MS = 30_000L;
    public static final long CACHE_REFRESH_MS = 50L;
    public static final long CACHE_TIMEOUT_MS = 2_500L;
    public static final int REQUESTS_PER_TICK = 5;
    public static final String METADATA_REQUEST = "PACKET_C2S_METADATA_REQUEST";
    public static final String RECIPE_SYNC_CHANNEL = "fabric:recipe_sync";

    static {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("servux:structures", 3);
        m.put("servux:hud_metadata", 2);
        m.put("servux:entity_data", 1);
        m.put("servux:litematics", 1);
        m.put("servux:tweaks", 1);
        CHANNEL_VERSIONS = Map.copyOf(m);
    }

    private ServuxWire() {
    }

    public static boolean protocolMatches(String channel, int observed) {
        Integer expected = CHANNEL_VERSIONS.get(channel);
        return expected != null && expected == observed;
    }

    public static boolean withinSplitLimit(boolean serverToClient, int packetSize, long totalSize) {
        return serverToClient
                ? packetSize <= S2C_MAX_PACKET && totalSize <= S2C_MAX_TOTAL
                : packetSize <= C2S_MAX_PACKET && totalSize <= C2S_MAX_TOTAL;
    }

    public static boolean shouldUnregisterClient(int failureCount) {
        return failureCount >= MAX_FAILURES;
    }

    public static boolean cacheEntryStale(long lastMs, long nowMs) {
        return nowMs - lastMs > CACHE_TIMEOUT_MS;
    }

    public static boolean refreshAllowed(long lastMs, long nowMs) {
        return nowMs - lastMs >= CACHE_REFRESH_MS;
    }

    /** 非原生协议客户端必须跳过 fabric:recipe_sync（ViaVersion Recipe Fix 的结论）。 */
    public static boolean recipeSyncAllowed(int clientProtocol, int nativeProtocol) {
        return clientProtocol == nativeProtocol;
    }

    /** 1.21.2+ 起配方不再默认全量下发：ID 可信性必须来自 opt-in 同步而非 vanilla 包。 */
    public static boolean vanillaSendsAllRecipes(int mcMinorProtocolMarker) {
        return mcMinorProtocolMarker < 12102;
    }

    public static Map<String, Object> diagnose() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("channels", CHANNEL_VERSIONS);
        m.put("s2cPacketLimit", S2C_MAX_PACKET);
        m.put("c2sPacketLimit", C2S_MAX_PACKET);
        m.put("maxFailures", MAX_FAILURES);
        m.put("boxExpiryMs", STRUCTURE_BOX_EXPIRY_MS);
        m.put("recipeSyncChannel", RECIPE_SYNC_CHANNEL);
        return m;
    }

    public static Set<String> knownChannels() {
        return CHANNEL_VERSIONS.keySet();
    }
}
