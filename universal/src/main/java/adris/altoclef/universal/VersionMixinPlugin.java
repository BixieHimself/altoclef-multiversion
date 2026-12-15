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
    private final String expectedGroup;      // 运行节点所属族（构造期由 RuntimeVersion.detect() 决定）
    private final String expectedPackage;    // 运行节点族对应包前缀
    private final String configName;         // 仅用于日志
    private volatile String boundGroup;      // onLoad(mixinPackage) 绑定的本 config 所属族
    private volatile String boundPackage;    // onLoad 绑定的本 config 包前缀
    private final List<String> extraMixins = new ArrayList<>();

    public VersionMixinPlugin() {
        this(RuntimeVersion.detect(), null);
    }

    /** 供单测注入，避免依赖 Fabric 环境。configName 只影响日志，不再用于推断族。 */
    VersionMixinPlugin(RuntimeVersion rv, String configName) {
        this.rv = rv;
        this.expectedGroup = rv.group().id();
        this.expectedPackage = RuntimeVersion.Group.MODERN.id().equals(expectedGroup)
                ? "adris.altoclef.compat.modern." : "adris.altoclef.compat.legacy.";
        this.configName = configName != null ? configName
                : "altoclef-" + expectedGroup + ".mixins.json";
    }

    /** 本插件实例所绑定的 config 族：优先用 onLoad 的 package 反推，未 onLoad 时回落运行节点族。 */
    private String configGroup() {
        return boundGroup != null ? boundGroup : expectedGroup;
    }

    // ------------------------------------------------------------------
    // IMixinConfigPlugin 契约方法（public，签名逐字对齐）
    // ------------------------------------------------------------------

    @Override
    public void onLoad(String mixinPackage) {
        // Mixin 为每个 config 创建独立插件实例并传入该 config 的 package；
        // 这是 config 族的唯一可靠来源（旧实现靠栈回溯猜类名，modern 上必然误判为 legacy）。
        String p = (mixinPackage == null ? "" : mixinPackage.replace('/', '.')).trim();
        if (p.endsWith(".")) p = p.substring(0, p.length() - 1);
        this.boundPackage = p.isEmpty() ? expectedPackage : p + ".";
        this.boundGroup = p.contains("compat.modern") ? RuntimeVersion.Group.MODERN.id()
                : p.contains("compat.legacy") ? RuntimeVersion.Group.LEGACY.id() : expectedGroup;
        System.out.println("[AltoClef][mixin] " + configName + " onLoad(package=" + mixinPackage
                + ") bound=" + boundGroup + " node=" + rv.node().id() + " group=" + rv.group().id()
                + " javaTarget=" + rv.javaTarget() + (rv.reusedNeighbor() ? "【复用邻近产物：" + rv.note() + "】" : ""));
        if (!rv.group().id().equals(boundGroup)) {
            // 不抛异常（Mixin 可能在类初始化早期调用），整体停用并留可观测日志。
            System.err.println("[AltoClef][mixin] config " + configName + "（" + boundGroup
                    + "）与运行节点 " + rv.node().id() + "（" + rv.group().id()
                    + "）不匹配，该配置全部 mixin 停用。");
        }
    }

    /**
     * legacy 配置返回 "altoclef-legacy.refmap.json"（1.21.x 走 loom remap，需要 refmap）；
     * modern 配置（26.x 非 remap loom、mojmap 直编）返回 null = 无 refmap。
     * 1.21.11 虽是 mojmap 节点但仍属 legacy，这里仍返回 refmap 名（loom-remap 链路需要）。
     */
    @Override
    public String getRefMapperConfig() {
        return RuntimeVersion.Group.MODERN.id().equals(configGroup()) ? null : "altoclef-legacy.refmap.json";
    }

    /** 按 RuntimeVersion.node() 精确放行；族不符或包不符一律 false。 */
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!rv.group().id().equals(configGroup())) {
            return false;
        }
        if (mixinClassName == null) {
            return false;
        }
        String pkg = boundPackage != null ? boundPackage : expectedPackage;
        String name = mixinClassName.replace('/', '.');
        if (!name.startsWith(pkg)) {
            System.err.println("[AltoClef][mixin] 拒绝跨族 mixin " + name + "（" + configName
                    + " 只接受 " + pkg + "）");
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
