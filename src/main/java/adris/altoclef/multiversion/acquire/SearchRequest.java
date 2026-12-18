package adris.altoclef.multiversion.acquire;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 「按 ID / 名称 / 标签找东西」的请求条件，纯字符串表达，零 MC 对象。
 *
 * 机制参考 JackFred2/WhereIsIt（LGPL-3.0-only）的 SearchRequest / Criterion 设计：
 * 请求是一组可组合的判定条件，而不是一个写死的目标物品。本实现为独立重写的纯 JDK 版本，
 * 未复制其源码 —— 本项目为 MIT，直接并入 LGPL-3.0-only 代码会造成许可冲突。
 *
 * 与本项目已有层的关系：DynamicItemResolver 负责把用户输入归一化成 ID，
 * DynamicCraftHints 负责运行期标签归属，本类负责把"想找什么"表达成可跨服务端/本地缓存
 * 复用的条件，交给 SearchInvoker 发起搜索。
 */
public final class SearchRequest {

    public enum Kind {
        /** 精确物品/方块 ID（已归一化，含命名空间）。 */
        ID,
        /** 显示名/自定义名，大小写不敏感子串。 */
        NAME,
        /** 带 # 的运行期标签 ID。 */
        TAG,
        /** 多候选任一命中。 */
        ANY_OF
    }

    public static final class Criterion {
        public final Kind kind;
        public final String value;
        public final List<String> alternatives;

        Criterion(Kind kind, String value, List<String> alternatives) {
            this.kind = kind;
            this.value = value == null ? "" : value;
            this.alternatives = List.copyOf(alternatives);
        }

        public boolean valid() {
            if (kind == Kind.ANY_OF) return !alternatives.isEmpty();
            return !value.isEmpty();
        }

        /** 用运行期目录提供的信息判定一个 ID 是否命中；未知信息一律不算命中。 */
        public boolean matches(String normalizedId, Set<String> tagsOfItem, String displayName) {
            if (!valid()) return false;
            String id = normalizedId == null ? "" : normalize(normalizedId);
            return switch (kind) {
                case ID -> id.equals(normalize(value));
                case NAME -> displayName != null
                        && displayName.toLowerCase(Locale.ROOT).contains(value.toLowerCase(Locale.ROOT));
                case TAG -> tagsOfItem != null && tagsOfItem.contains(normalize(value));
                case ANY_OF -> {
                    boolean hit = false;
                    for (String a : alternatives) {
                        if (id.equals(normalize(a))) {
                            hit = true;
                            break;
                        }
                    }
                    hit = hit || (tagsOfItem != null && alternatives.stream()
                            .anyMatch(a -> tagsOfItem.contains(normalize(a))));
                    // noinspection UnnecessaryLocalVariable
                    boolean out = hit;
                    yield out;
                }
            };
        }

        @Override
        public String toString() {
            return kind + "(" + value + (alternatives.isEmpty() ? "" : " " + alternatives) + ")";
        }
    }

    private final List<Criterion> criteria;

    public SearchRequest() {
        this.criteria = new ArrayList<>();
    }

    public SearchRequest(List<Criterion> criteria) {
        this.criteria = new ArrayList<>();
        for (Criterion c : criteria) {
            if (c != null && c.valid()) this.criteria.add(c);
        }
    }

    public static SearchRequest byId(String id) {
        return new SearchRequest(List.of(new Criterion(Kind.ID, id, List.of())));
    }

    public static SearchRequest byTag(String tag) {
        return new SearchRequest(List.of(new Criterion(Kind.TAG, tag, List.of())));
    }

    public static SearchRequest byName(String name) {
        return new SearchRequest(List.of(new Criterion(Kind.NAME, name, List.of())));
    }

    public static SearchRequest anyOf(List<String> idsOrTags) {
        return new SearchRequest(List.of(new Criterion(Kind.ANY_OF, "", idsOrTags)));
    }

    public SearchRequest plus(Criterion c) {
        List<Criterion> next = new ArrayList<>(criteria);
        if (c != null && c.valid()) next.add(c);
        return new SearchRequest(next);
    }

    public List<Criterion> criteria() {
        return List.copyOf(criteria);
    }

    public boolean hasCriteria() {
        return !criteria.isEmpty();
    }

    /** 所有条件都要成立（与 WhereIsIt 的 SearchRequest.test 语义一致）；空条件视为匹配全部。 */
    public boolean matches(String normalizedId, Set<String> tagsOfItem, String displayName) {
        for (Criterion c : criteria) {
            if (!c.matches(normalizedId, tagsOfItem, displayName)) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "SearchRequest" + criteria;
    }

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return "";
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        String n = body.toLowerCase(Locale.ROOT);
        return id.startsWith("#") ? "#" + n : n;
    }
}
