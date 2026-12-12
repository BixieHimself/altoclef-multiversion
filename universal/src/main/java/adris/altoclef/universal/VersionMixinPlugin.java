package adris.altoclef.universal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Mixin 配置插件，被 altoclef-legacy.mixins.json / altoclef-modern.mixins.json 的 "plugin" 指向。
 *
 * **不 implements IMixinConfigPlugin、不 import org.spongepowered.***
 * Mixin 通过反射按方法名调用本类（Mixin 的 IMixinConfigPlugin 是接口，但其调用点是
 * 按签名反射分派的；本类提供与接口完全同签名的 public 方法，因此无需把 mixin 打进壳 jar）。
 * 契约方法（签名与 org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin 一致）：
 *   void onLoad(String mixinPackage)
 *   String getRefMapperConfig()
 *   boolean shouldApplyMixin(String targetClassName, String mixinClassName)
 *   void acceptTargets(Set<String> myTargets, Set<String> otherTargets)
 *   List<String> getMixins()
 *   void applyMixins(List<String> mixins)   // 新版本 Mixin 的可选扩展，有则被调
 * 待 Runner 实机验证：目标 Loader/Mixin 版本是否要求「必须 implements 接口」。
 * 若某档位报 "plugin does not implement IMixinConfigPlugin"，退路是 compileOnly mixin 并
 * implements IMixinConfigPlugin（方法体原样保留），壳其余逻辑不动。
 *
 * 放行规则（精确，不做模糊包含）：
 *  - 本插件实例绑定的 config 族（由构造期探测的 RuntimeVersion.node().group() 决定）必须与
 *    当前 RuntimeVersion 一致；不一致时整个 config 的 shouldApplyMixin 全 false。
 *  - mixin 类名必须落在对应 package 前缀（compat.legacy. / compat.modern.）下，否则拒绝，
 *    防止误把 modern 的 mixin 塞进 legacy 配置。
 *  - 节点级：mixin 类全名含 ".v1_21_11." 之类节点段时，仅当节点匹配才放行；无节点段的通用
 *    mixin 在同族内放行。
 *  - 1.21.11 是 mojmap 节点但 group=LEGACY、javaTarget=21，走 legacy config，绝不误判 modern。
 */
public final class VersionMixinPlugin {

    private final RuntimeVersion rv;
    private final String expectedGroup;
    private final String expectedPackage;
    private final String configName;
    private final List<String> extraMixins = new ArrayList<>();

    public VersionMixinPlugin() {
        this(RuntimeVersion.detect(), inferConfig());
    }

    /** 供单测注入，避免依赖 Fabric 环境。 */
    VersionMixinPlugin(RuntimeVersion rv, String configName) {
        this.rv = rv;
        this.configName = configName;
        this.expectedGroup = configName.toLowerCase(Locale.ROOT).contains("modern")
                ? RuntimeVersion.Group.MODERN.id() : RuntimeVersion.Group.LEGACY.id();
        this.expectedPackage = RuntimeVersion.Group.MODERN.id().equals(expectedGroup)
                ? "adris.altoclef.compat.modern." : "adris.altoclef.compat.legacy.";
        if (!rv.group().id().equals(expectedGroup)) {
            // 不抛异常（Mixin 可能在类初始化早期调用），而是整体禁用并留日志。
            System.err.println("[AltoClef][mixin] config " + configName + "（" + expectedGroup
                    + "）与运行节点 " + rv.node().id() + "（" + rv.group().id()
                    + "）不匹配，该配置全部 mixin 停用。");
        }
    }

    /** Mixin 构造插件失败时的兜底：从栈上找 config 文件名；找不到按 legacy 处理并告警。 */
    private static String inferConfig() {
        for (StackTraceElement e : new Throwable().getStackTrace()) {
            String c = e.getClassName() == null ? "" : e.getClassName();
            if (c.contains("MixinConfig") || c.contains("Mixins")) {
                return c;
            }
        }
        System.err.println("[AltoClef][mixin] 无法从调用栈推断 mixin config 名，按 legacy 绑定；"
                + "实测若发现 modern 节点加载了 legacy config 请回报。");
        return "altoclef-legacy.mixins.json";
    }

    // ------------------------------------------------------------------
    // IMixinConfigPlugin 契约方法（public，签名逐字对齐）
    // ------------------------------------------------------------------

    public void onLoad(String mixinPackage) {
        System.out.println("[AltoClef][mixin] " + configName + " onLoad(package=" + mixinPackage
                + ") node=" + rv.node().id() + " group=" + rv.group().id()
                + " javaTarget=" + rv.javaTarget() + (rv.reusedNeighbor() ? "【复用邻近产物：" + rv.note() + "】" : ""));
        if (mixinPackage != null && !mixinPackage.isEmpty()
                && !mixinPackage.replace('/', '.').startsWith(expectedPackage.substring(0, expectedPackage.length() - 1))) {
            System.err.println("[AltoClef][mixin] config package=" + mixinPackage + " 与预期 "
                    + expectedPackage + " 不符（" + configName + "）");
        }
    }

    /**
     * legacy 配置返回 "altoclef-legacy.refmap.json"（1.21.x 走 loom remap，需要 refmap）；
     * modern 配置（26.x 非 remap loom、mojmap 直编）返回 null = 无 refmap。
     * 1.21.11 虽是 mojmap 节点但仍属 legacy，这里仍返回 refmap 名（loom-remap 链路需要）。
     */
    public String getRefMapperConfig() {
        return RuntimeVersion.Group.MODERN.id().equals(expectedGroup) ? null : "altoclef-legacy.refmap.json";
    }

    /** 按 RuntimeVersion.node() 精确放行；族不符或包不符一律 false。 */
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!rv.group().id().equals(expectedGroup)) {
            return false;
        }
        if (mixinClassName == null) {
            return false;
        }
        String name = mixinClassName.replace('/', '.');
        if (!name.startsWith(expectedPackage)) {
            System.err.println("[AltoClef][mixin] 拒绝跨族 mixin " + name + "（" + configName
                    + " 只接受 " + expectedPackage + "）");
            return false;
        }
        String nodeSegment = nodeSegmentOf(name);
        if (nodeSegment != null && !nodeSegment.equalsIgnoreCase(rv.node().name())) {
            return false; // 明确节点专属 mixin，节点不符精确拒绝
        }
        return true;
    }

    /** 只接受本族目标；他族目标（例如 net.minecraft 在 modern 下的新包）不接管。 */
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
        if (myTargets == null) {
            return;
        }
        int before = myTargets.size();
        if (otherTargets != null && !otherTargets.isEmpty()) {
            myTargets.removeAll(otherTargets); // 避免与其他 mod / 另一族 config 争夺同一目标
        }
        if (before != myTargets.size()) {
            System.out.println("[AltoClef][mixin] " + configName + " 让出 " + (before - myTargets.size())
                    + " 个目标类给其他 config/mod");
        }
    }

    /** 动态追加 mixin（默认空；保留实现以完整覆盖接口契约）。 */
    public List<String> getMixins() {
        return Collections.unmodifiableList(new ArrayList<>(extraMixins));
    }

    /** 新版 Mixin 的可选钩子：在这里可按节点再过滤一次动态列表。 */
    public void applyMixins(List<String> mixins) {
        if (mixins == null || mixins.isEmpty()) {
            return;
        }
        mixins.removeIf(m -> !shouldApplyMixin("<dynamic>", m));
    }

    // ------------------------------------------------------------------

    /**
     * 从 mixin 全名里取节点段，约定包名形如 compat.legacy.v1_21_11.FooMixin 或
     * compat.modern.v26_3.FooMixin；无节点段返回 null（表示该 mixin 同族通用）。
     */
    static String nodeSegmentOf(String mixinClassName) {
        String[] parts = mixinClassName.split("\\.");
        for (String p : parts) {
            if (p.matches("v\\d+_\\d+.*") || p.matches("v26_\\d+.*")) {
                return p;
            }
        }
        return null;
    }

    public RuntimeVersion runtime() {
        return rv;
    }
}
