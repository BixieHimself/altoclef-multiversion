package adris.altoclef.multiversion.baritone;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/**
 * baritone.altoclef.AltoClefSettings 的兼容层。
 *
 * 背景：0001 补丁只打进 1.21.4(+ac1) 及自建补丁节点的 baritone jar；
 * 官方 release / 上游直构节点没有 baritone.altoclef 包，而 AltoClef 核心源码大量直接
 * import 它，导致这些节点 :compileJava 报 "package baritone.altoclef does not exist"。
 *
 * 做法：本类不引用补丁类（编译期零依赖）。运行期若能 Class.forName 到补丁类，
 * 就把所有调用反射转发给真实单例，行为与 1.21.4 完全一致；
 * 否则用本地集合/布尔状态接管，所有 API 保持可用（合并语义不丢状态，只是不再影响 baritone 内部）。
 * 这样 10 个节点共用同一份源码，不需要按 MC 版本写 //#if 分支。
 */
public final class ExtraBaritoneSettings {
    private static final String REAL_CLASS = "baritone.altoclef.AltoClefSettings";

    private static Object real;
    private static boolean checked;

    private final Object breakMutex = new Object();
    private final Object placeMutex = new Object();
    private final Object propertiesMutex = new Object();
    private final Object globalHeuristicMutex = new Object();
    private final List<Predicate<BlockPos>> breakAvoiders = new ArrayList<>();
    private final Set<BlockPos> blocksToAvoidBreaking = new HashSet<>();
    private final List<Predicate<BlockPos>> placeAvoiders = new ArrayList<>();
    private final Set<Item> protectedItems = new HashSet<>();
    private final List<Predicate<BlockPos>> forceWalkOnPredicates = new ArrayList<>();
    private final List<Predicate<BlockPos>> forceAvoidWalkThroughPredicates = new ArrayList<>();
    private final List<BiPredicate<BlockState, ItemStack>> forceUseToolPredicates = new ArrayList<>();
    private final List<BiPredicate<BlockState, ItemStack>> forceSaveToolPredicates = new ArrayList<>();
    private final List<BiFunction<Double, BlockPos, Double>> globalHeuristics = new ArrayList<>();
    private boolean flowingWaterPass;
    private boolean interactionPaused;
    private boolean canWalkOnEndPortal;

    private static Object real() {
        if (!checked) {
            checked = true;
            try {
                Class<?> c = Class.forName(REAL_CLASS);
                Method m = c.getMethod("getInstance");
                m.setAccessible(true);
                real = m.invoke(null);
            } catch (Throwable ignored) {
                real = null;
            }
        }
        return real;
    }

    private static Object invoke(String name, Class<?>[] sig, Object... args) {
        Object target = real();
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(name, sig);
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final Class<?>[] NONE = new Class<?>[0];
    private static final Class<?>[] BOOL = new Class<?>[]{boolean.class};
    private static final Class<?>[] PREDICATE = new Class<?>[]{Predicate.class};
    private static final Class<?>[] BLOCKPOS = new Class<?>[]{BlockPos.class};

    @SuppressWarnings("unchecked")
    private static <T> T pick(String name, T local) {
        Object v = invoke(name, NONE);
        return v != null ? (T) v : local;
    }

    private static void call(String name, Class<?>[] sig, Object... args) {
        invoke(name, sig, args);
    }

    public Object getBreakMutex() {
        Object v = invoke("getBreakMutex", NONE);
        return v != null ? v : breakMutex;
    }

    public Object getPlaceMutex() {
        Object v = invoke("getPlaceMutex", NONE);
        return v != null ? v : placeMutex;
    }

    public Object getPropertiesMutex() {
        Object v = invoke("getPropertiesMutex", NONE);
        return v != null ? v : propertiesMutex;
    }

    public Object getGlobalHeuristicMutex() {
        Object v = invoke("getGlobalHeuristicMutex", NONE);
        return v != null ? v : globalHeuristicMutex;
    }

    public List<Predicate<BlockPos>> getBreakAvoiders() {
        return pick("getBreakAvoiders", breakAvoiders);
    }

    public Set<BlockPos> getBlocksToAvoidBreaking() {
        return pick("getBlocksToAvoidBreaking", blocksToAvoidBreaking);
    }

    public List<Predicate<BlockPos>> getPlaceAvoiders() {
        return pick("getPlaceAvoiders", placeAvoiders);
    }

    public Set<Item> getProtectedItems() {
        return pick("getProtectedItems", protectedItems);
    }

    public List<Predicate<BlockPos>> getForceWalkOnPredicates() {
        return pick("getForceWalkOnPredicates", forceWalkOnPredicates);
    }

    public List<Predicate<BlockPos>> getForceAvoidWalkThroughPredicates() {
        return pick("getForceAvoidWalkThroughPredicates", forceAvoidWalkThroughPredicates);
    }

    public List<BiPredicate<BlockState, ItemStack>> getForceUseToolPredicates() {
        return pick("getForceUseToolPredicates", forceUseToolPredicates);
    }

    public List<BiPredicate<BlockState, ItemStack>> getForceSaveToolPredicates() {
        return pick("getForceSaveToolPredicates", forceSaveToolPredicates);
    }

    public List<BiFunction<Double, BlockPos, Double>> getGlobalHeuristics() {
        return pick("getGlobalHeuristics", globalHeuristics);
    }

    public boolean isFlowingWaterPassAllowed() {
        Object v = invoke("isFlowingWaterPassAllowed", NONE);
        return v instanceof Boolean b ? b : flowingWaterPass;
    }

    public void setFlowingWaterPass(boolean value) {
        flowingWaterPass = value;
        call("setFlowingWaterPass", BOOL, value);
    }

    public void allowSwimThroughLava(boolean value) {
        call("allowSwimThroughLava", BOOL, value);
    }

    public void avoidBlockBreak(Predicate<BlockPos> predicate) {
        if (real() == null) breakAvoiders.add(predicate);
        else call("avoidBlockBreak", PREDICATE, predicate);
    }

    public void avoidBlockPlace(Predicate<BlockPos> predicate) {
        if (real() == null) placeAvoiders.add(predicate);
        else call("avoidBlockPlace", PREDICATE, predicate);
    }

    public void canWalkOnEndPortal(boolean value) {
        canWalkOnEndPortal = value;
        call("canWalkOnEndPortal", BOOL, value);
    }

    public boolean isCanWalkOnEndPortal() {
        Object v = invoke("isCanWalkOnEndPortal", NONE);
        return v instanceof Boolean b ? b : canWalkOnEndPortal;
    }

    /** 无 hooks 时按本地登记的 avoid 规则判断，保持 canBreak/canPlace 语义不丢。 */
    public boolean shouldAvoidBreaking(BlockPos pos) {
        Object v = invoke("shouldAvoidBreaking", BLOCKPOS, pos);
        if (v instanceof Boolean b) return b;
        if (blocksToAvoidBreaking.contains(pos)) return true;
        for (Predicate<BlockPos> p : breakAvoiders) {
            if (p.test(pos)) return true;
        }
        return false;
    }

    public boolean shouldAvoidPlacingAt(BlockPos pos) {
        Object v = invoke("shouldAvoidPlacingAt", BLOCKPOS, pos);
        if (v instanceof Boolean b) return b;
        for (Predicate<BlockPos> p : placeAvoiders) {
            if (p.test(pos)) return true;
        }
        return false;
    }

    public void configurePlaceBucketButDontFall(boolean value) {
        call("configurePlaceBucketButDontFall", BOOL, value);
    }

    public void setInteractionPaused(boolean value) {
        interactionPaused = value;
        call("setInteractionPaused", BOOL, value);
    }

    public boolean isInteractionPaused() {
        // 无 hooks 时以本地记账为准；有 hooks 时优先真实值（真实类可能由其它路径改写）。
        Object v = invoke("isInteractionPaused", NONE);
        return v instanceof Boolean b ? b : interactionPaused;
    }
}
