package adris.altoclef.multiversion.jeibridge;

import adris.altoclef.universal.facade.ServerModProbeApi;

import java.util.Set;

/**
 * ServerModProbeApi 的分片实现，把 {@link JeiCapabilityState} 四态接到门面。
 * 无 MC 类型、无 JEI 类型依赖，可在 universal:test 里直接 new 出来跑状态机单测。
 *
 * recipesComeFromVanillaOrFabricSync() 恒 true：本实现没有任何 JEI 配方入口，
 * 配方只经 RecipeSnapshotBuilder.fromVanillaPacket / fromFabricSync / fromFallbackJson 进入。
 */
public final class JeiProbeFacadeImpl implements ServerModProbeApi {

    private final JeiCapabilityState state;
    private final JeiNetworkBridge bridge;

    public JeiProbeFacadeImpl(JeiCapabilityState state, JeiNetworkBridge bridge) {
        this.state = state == null ? new JeiCapabilityState() : state;
        this.bridge = bridge;
    }

    /** 仅状态机、无网络时的构造（单测用）。 */
    public JeiProbeFacadeImpl() {
        this(new JeiCapabilityState(), null);
    }

    @Override
    public ProbeResult jei() {
        return state.snapshot();
    }

    @Override
    public Set<String> advertisedChannels() {
        return bridge == null ? Set.of() : bridge.advertisedChannels();
    }

    @Override
    public boolean serverModPresent(String modId) {
        if (modId == null || bridge == null) {
            return false;
        }
        String prefix = modId + ":";
        for (String ch : bridge.advertisedChannels()) {
            if (ch.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean clientModPresent(String modId) {
        return bridge != null && bridge.localJeiPresent(modId);
    }

    @Override
    public boolean recipesComeFromVanillaOrFabricSync() {
        // 恒 true，刻意不接任何可配置开关：一旦可关，静态冒烟的断言就失去意义。
        return true;
    }

    @Override
    public void requestCheatPermission() {
        if (bridge != null) {
            bridge.requestCheatPermission();
        }
    }

    @Override
    public boolean cheatGranted() {
        return state.cheatGranted();
    }
}
