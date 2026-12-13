package adris.altoclef.universal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Mixin 配置插件，被 altoclef-legacy.mixins.json / altoclef-modern.mixins.json 的 "plugin" 指向。
 *
 * 真实 implements IMixinConfigPlugin：Mixin 在 MixinConfig 里把 plugin 强转为该接口，
 * duck-typing 同签名方法会在实机 ClassCastException，故不再赌反射分派。
 * mixin 由 universal/build.gradle.kts 的 compileOnly 提供，壳 jar 内不打进 mixin 库；
 * 运行期接口由 Fabric Loader 携带的 Mixin 提供（各节点 Loader 档位均自带）。
 * 契约方法：onLoad / getRefMapperConfig / shouldApplyMixin / acceptTargets / getMixins /
 * preApply / postApply；applyMixins 为本类额外的动态列表过滤钩子（Mixin 不调用，供单测与
 * 分片初始化使用）。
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
public final class VersionMixinPlugin implements IMixinConfigPlugin {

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

    @Override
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
    @Override
    public String getRefMapperConfig() {
        return RuntimeVersion.Group.MODERN.id().equals(expectedGroup) ? null : "altoclef-legacy.refmap.json";
    }

    /** 按 RuntimeVersion.node() 精确放行；族不符或包不符一律 false。 */
    @Override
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
    @Override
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
    @Override
    public List<String> getMixins() {
        return Collections.unmodifiableList(new ArrayList<>(extraMixins));
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // 放行判定已在 shouldApplyMixin 完成，此处不做类节点改写。
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // 不做后处理；目标类改写全部由各 mixin 自己负责。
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
