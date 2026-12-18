package adris.altoclef.multiversion.community;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 命令形状：整合 Mojang Brigadier（MIT）的命令节点与补全规则。
 *
 * Brigadier 是 Mojang 第一个开源的 Java 版库，MIT 许可；特性包括：
 *  - 命令节点由字面量(literal)或参数(argument)分支构成，游戏内所有指令都是根节点下的字面量分支；
 *  - 1.0.17 起支持"任意文本位置的补全计算"(calculation of suggestions for any text position)；
 *  - 递归节点重定向（/execute run 回到根节点）、命令树检查与用法展示；
 *  - 1.0.18 做过性能优化。
 *
 * 本仓命令是聊天前缀式（@get / @catalog / @resolve），不是 Brigadier 的 / 注册树，
 * 因此只采用"节点形状 + 任意位置补全"的设计，不引入依赖、不复制源码。
 * 与 CatalogueView.prefixMatches 的二分补全直接衔接。
 */
public final class CommandShape {

    public enum Node { LITERAL, ARGUMENT, ROOT, REDIRECT }

    public static final class Suggestion {
        public final int start;
        public final String text;
        public final String tooltip;

        Suggestion(int start, String text, String tooltip) {
            this.start = start;
            this.text = text;
            this.tooltip = tooltip;
        }
    }

    private CommandShape() {
    }

    /** 任意文本位置的补全：在光标处取当前 token，返回候选与该 token 起始下标。 */
    public static List<Suggestion> suggestAt(String input, int cursor, List<String> candidates) {
        List<Suggestion> out = new ArrayList<>();
        if (input == null || candidates == null) return out;
        int c = Math.max(0, Math.min(cursor, input.length()));
        int start = c;
        while (start > 0 && input.charAt(start - 1) != ' ') start--;
        String token = input.substring(start, c);
        for (String s : candidates) {
            if (s.startsWith(token)) out.add(new Suggestion(start, s, ""));
        }
        return out;
    }

    /** 命令树形状检查：字面量在前、参数在后、redirect 只能出现在末尾。 */
    public static boolean validShape(List<Node> nodes) {
        if (nodes == null || nodes.isEmpty()) return false;
        boolean seenArgument = false;
        for (int i = 0; i < nodes.size(); i++) {
            Node n = nodes.get(i);
            if (n == Node.ARGUMENT) seenArgument = true;
            if (n == Node.LITERAL && seenArgument) return false;
            if (n == Node.REDIRECT && i != nodes.size() - 1) return false;
        }
        return true;
    }

    public static Map<String, Object> diagnose() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("license", "MIT (Mojang/brigadier)");
        m.put("nodes", List.of(Node.values()));
        m.put("adopted", "任意文本位置的补全计算 + 字面量/参数节点形状");
        m.put("rejected", "指令注册树本身、/execute 重定向实现、未引入依赖");
        return m;
    }
}
