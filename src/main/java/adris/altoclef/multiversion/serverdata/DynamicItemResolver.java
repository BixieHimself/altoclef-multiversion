package adris.altoclef.multiversion.serverdata;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 运行期 ID 解析服务：把用户输入的短名 / 命名空间 ID / 标签 ID 解析成规范化 ID。
 *
 * 这是「核心不写死方块、物品、配方」在命令与任务层的落地：候选集全部来自运行期注册表与
 * 服务端同步的标签（DynamicCatalogue / DynamicCraftHints），不存在任何源码内置物品表。
 * 1.21 的 Yarn 与 26.x 的 official 在这里没有区别——两边给的都是字符串 ID。
 *
 * 解析优先级（严格、不猜测）：
 *  1) 精确命中物品/方块注册表（含带命名空间输入）；
 *  2) 唯一短名/路径名命中（如 "iron_ingot" 命中 minecraft:iron_ingot）；
 *  3) 标签 ID（带 #）解析为标签，附带成员列表；
 *  4) 服务端专有物品：给出本地替代物（由运行期差集推断，不是写死别名表）；
 *  5) 多处命中返回 AMBIGUOUS 并列出候选，让调用方决定，绝不悄悄取第一个。
 *
 * 纯 JDK + 纯字符串，无 net.minecraft / baritone 编译期引用，任意线程可调（只读并发快照）。
 */
public final class DynamicItemResolver {

    public enum Status {
        /** 精确命中本地注册表。 */
        RESOLVED,
        /** 唯一短名命中。 */
        UNIQUE_SHORT_NAME,
        /** 标签 ID（带 # 或命名空间下的已知标签）。 */
        TAG,
        /** 服务端专有物品，已给出本地替代物。 */
        SERVER_ONLY,
        /** 服务端专有物品，无本地替代物。 */
        SERVER_ONLY_NO_FALLBACK,
        /** 多个候选，需调用方消歧。 */
        AMBIGUOUS,
        /** 目录尚未同步，无法判定（不是"不存在"）。 */
        NOT_SYNCED,
        /** 目录中确实没有该 ID。 */
        UNKNOWN
    }

    public static final class Resolution {
        public final Status status;
        /** 规范化 ID；TAG 时为带 # 的标签 ID；AMBIGUOUS/UNKNOWN/NOT_SYNCED 时为输入原文。 */
        public final String id;
        /** 候选或标签成员，最多 maxCandidates 条。 */
        public final List<String> candidates;
        /** 服务端专有物品的本地替代物，无则 null。 */
        public final String fallback;
        public final String note;

        Resolution(Status status, String id, List<String> candidates, String fallback, String note) {
            this.status = status;
            this.id = id;
            this.candidates = Collections.unmodifiableList(new ArrayList<>(candidates));
            this.fallback = fallback;
            this.note = note;
        }

        public boolean usable() {
            return status == Status.RESOLVED || status == Status.UNIQUE_SHORT_NAME
                    || status == Status.TAG;
        }

        @Override
        public String toString() {
            return status + " " + id + (fallback == null ? "" : " -> " + fallback)
                    + (candidates.isEmpty() ? "" : " candidates=" + candidates)
                    + (note.isEmpty() ? "" : " (" + note + ")");
        }
    }

    public static final int DEFAULT_MAX_CANDIDATES = 24;

    private DynamicItemResolver() {
    }

    /** 主入口：优先按物品解析，物品侧无结果再按标签解析。 */
    public static Resolution resolve(String input) {
        return resolve(input, DEFAULT_MAX_CANDIDATES);
    }

    public static Resolution resolve(String input, int maxCandidates) {
        String raw = input == null ? "" : input.trim();
        if (raw.isEmpty()) {
            return new Resolution(Status.UNKNOWN, "", List.of(), null, "输入为空");
        }
        boolean synced = DynamicCatalogue.itemIds().size() + DynamicCatalogue.blockIds().size()
                + DynamicCraftHints.knownOutputs().size() > 0;
        if (raw.startsWith("#")) {
            return resolveTag(raw, maxCandidates, synced);
        }
        String normalized = normalize(raw);
        Set<String> items = DynamicCatalogue.itemIds();
        Set<String> blocks = DynamicCatalogue.blockIds();
        Set<String> serverOnly = DynamicCraftHints.serverItemIds();

        if (items.contains(normalized) || blocks.contains(normalized)) {
            return new Resolution(Status.RESOLVED, normalized, List.of(), null, "运行时注册表精确命中");
        }
        if (serverOnly.contains(normalized)) {
            String fb = DynamicCraftHints.fallbackFor(normalized);
            return new Resolution(fb == null ? Status.SERVER_ONLY_NO_FALLBACK : Status.SERVER_ONLY,
                    normalized, List.of(), fb,
                    fb == null ? "服务端专有物品且无本地替代物" : "服务端专有物品，替代物由同标签成员推断");
        }

        // 短名/路径名唯一命中：只在路径段上比，避免 "minecraft:iron_ingot" 被当成短名重复枚举。
        List<String> shortHits = new ArrayList<>();
        String path = pathOf(normalized);
        for (String id : items) {
            if (pathOf(id).equalsIgnoreCase(path)) shortHits.add(id);
        }
        for (String id : blocks) {
            if (pathOf(id).equalsIgnoreCase(path) && !shortHits.contains(id)) shortHits.add(id);
        }
        for (String id : serverOnly) {
            if (pathOf(id).equalsIgnoreCase(path) && !shortHits.contains(id)) shortHits.add(id);
        }
        if (shortHits.size() == 1) {
            String hit = shortHits.get(0);
            String fb = serverOnly.contains(hit) ? DynamicCraftHints.fallbackFor(hit) : null;
            return new Resolution(Status.UNIQUE_SHORT_NAME, hit, List.of(), fb,
                    "唯一短名命中" + (fb == null ? "" : "（含服务端专有替代物）"));
        }
        if (shortHits.size() > 1) {
            return new Resolution(Status.AMBIGUOUS, raw, limit(shortHits, maxCandidates), null,
                    shortHits.size() + " 个同路径候选，需指定命名空间");
        }

        // 前缀补全候选（输入是前缀时给出可选项，不自动选第一个）
        List<String> prefix = new ArrayList<>();
        String low = normalized.toLowerCase(Locale.ROOT);
        for (String id : items) {
            if (id.toLowerCase(Locale.ROOT).startsWith(low) || pathOf(id).toLowerCase(Locale.ROOT).startsWith(low)) {
                prefix.add(id);
            }
        }
        if (!prefix.isEmpty()) {
            return new Resolution(prefix.size() == 1 ? Status.UNIQUE_SHORT_NAME : Status.AMBIGUOUS,
                    prefix.size() == 1 ? prefix.get(0) : raw,
                    limit(prefix, maxCandidates), null,
                    prefix.size() == 1 ? "唯一前缀命中" : prefix.size() + " 个前缀候选");
        }
        // 也许是标签（不带 # 输入）
        Resolution tag = resolveTag("#" + raw, maxCandidates, synced);
        if (tag.status != Status.UNKNOWN) {
            return tag;
        }
        return new Resolution(synced ? Status.UNKNOWN : Status.NOT_SYNCED, raw, List.of(), null,
                synced ? "运行期目录中无此 ID" : "目录尚未同步（可能未进服或注册表事件未到达）");
    }

    private static Resolution resolveTag(String raw, int maxCandidates, boolean synced) {
        String tag = normalizeTag(raw);
        List<String> members = DynamicCraftHints.membersOf(tag);
        if (!members.isEmpty()) {
            return new Resolution(Status.TAG, tag, limit(members, maxCandidates), null,
                    "标签成员来自服务端同步后的运行期目录");
        }
        // 标签名前缀候选：从已索引的标签里挑
        List<String> prefix = new ArrayList<>();
        String path = pathOf(tag);
        for (String candidate : DynamicCraftHints.tagIds()) {
            if (pathOf(candidate).toLowerCase(Locale.ROOT).startsWith(path.toLowerCase(Locale.ROOT))) {
                prefix.add(candidate);
            }
        }
        if (prefix.size() == 1) {
            List<String> m = DynamicCraftHints.membersOf(prefix.get(0));
            return new Resolution(Status.TAG, prefix.get(0), limit(m, maxCandidates), null, "唯一标签名命中");
        }
        if (prefix.size() > 1) {
            return new Resolution(Status.AMBIGUOUS, raw, limit(prefix, maxCandidates), null,
                    prefix.size() + " 个标签候选");
        }
        return new Resolution(synced ? Status.UNKNOWN : Status.NOT_SYNCED, raw, List.of(), null,
                synced ? "运行期目录中无此标签" : "标签目录尚未同步");
    }

    // ------------------------------------------------------------------
    // 命令层辅助：候选流 / 批量解析 / 诊断
    // ------------------------------------------------------------------

    /** tab 补全候选：物品 + 方块 + 已知产物 + 标签 + 服务端专有物品，全部来自运行期目录。 */
    public static List<String> suggestions() {
        Set<String> out = new LinkedHashSet<>();
        out.addAll(DynamicCatalogue.itemIds());
        out.addAll(DynamicCatalogue.blockIds());
        out.addAll(DynamicCraftHints.knownOutputs());
        out.addAll(DynamicCraftHints.serverItemIds());
        out.addAll(DynamicCraftHints.tagIds());
        return new ArrayList<>(out);
    }

    /** 按前缀过滤候选（供 Arg.getSuggestions 用），不修改目录。 */
    public static List<String> suggestions(String prefix) {
        String p = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String s : suggestions()) {
            if (s.toLowerCase(Locale.ROOT).startsWith(p)
                    || pathOf(s).toLowerCase(Locale.ROOT).startsWith(p)) {
                out.add(s);
            }
        }
        return out;
    }

    /** 一次解析多个输入，返回有序结果（供 @resolve 与后续任务层批量调用）。 */
    public static Map<String, Resolution> resolveAll(List<String> inputs) {
        Map<String, Resolution> out = new LinkedHashMap<>();
        if (inputs == null) return out;
        for (String s : inputs) {
            out.put(s == null ? "" : s, resolve(s));
        }
        return Collections.unmodifiableMap(out);
    }

    private static List<String> limit(List<String> src, int max) {
        int n = max <= 0 ? DEFAULT_MAX_CANDIDATES : max;
        return src.size() <= n ? new ArrayList<>(src) : new ArrayList<>(src.subList(0, n));
    }

    private static String normalize(String id) {
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        return body.toLowerCase(Locale.ROOT);
    }

    private static String normalizeTag(String id) {
        String body = normalize(id);
        return body.startsWith("#") ? body : "#" + body;
    }

    private static String pathOf(String id) {
        String body = id.startsWith("#") ? id.substring(1) : id;
        int i = body.lastIndexOf(':');
        return i < 0 ? body : body.substring(i + 1);
    }
}
