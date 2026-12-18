package adris.altoclef.multiversion.acquire;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 只读 JSON 解析器：为壳内 vanilla-data/index.json 与未来自定义 payload 服务。
 *
 * 分片/壳都没有第三方运行时依赖（不能假设 Gson/Jackson 存在），而 AdapterManifest.JsonLite
 * 只认扁平对象、不支持数组，无法承载配方列表与结构方块列表。本类补齐 object/array/string/
 * number/boolean/null 六种，解析失败一律抛异常，绝不"解析失败当空表"。
 *
 * 纯 JDK，无反射、无 MC 引用。
 */
public final class MiniJson {

    private MiniJson() {
    }

    public static Object parse(String text) {
        P p = new P(text == null ? "" : text);
        Object v = p.value();
        p.ws();
        if (!p.eof()) {
            throw new IllegalStateException("MiniJson 尾部有多余内容，位置 " + p.pos);
        }
        return v;
    }

    public static Map<String, Object> object(Object v) {
        if (!(v instanceof Map<?, ?> m)) {
            throw new IllegalStateException("MiniJson 期望对象，实际=" + brief(v));
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> cast = (Map<String, Object>) m;
        return cast;
    }

    public static List<Object> array(Object v) {
        if (!(v instanceof List<?> l)) {
            throw new IllegalStateException("MiniJson 期望数组，实际=" + brief(v));
        }
        @SuppressWarnings("unchecked")
        List<Object> cast = (List<Object>) l;
        return cast;
    }

    public static String str(Map<String, Object> o, String key, String def) {
        Object v = o.get(key);
        return v instanceof String s ? s : def;
    }

    public static int integer(Map<String, Object> o, String key, int def) {
        Object v = o.get(key);
        if (v instanceof Number n) return n.intValue();
        if (v instanceof String s) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException ignored) {
                return def;
            }
        }
        return def;
    }

    /** 字符串数组字段，非字符串元素跳过而不是伪造。 */
    public static List<String> strings(Object raw) {
        List<String> out = new ArrayList<>();
        if (!(raw instanceof List<?> l)) return out;
        for (Object e : l) {
            if (e instanceof String s && !s.isEmpty()) out.add(s);
        }
        return out;
    }

    private static String brief(Object v) {
        return v == null ? "null" : v.getClass().getSimpleName();
    }

    private static final class P {
        private final String s;
        private int pos;

        P(String s) {
            this.s = s;
        }

        boolean eof() {
            return pos >= s.length();
        }

        void ws() {
            while (!eof()) {
                char c = s.charAt(pos);
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') pos++;
                else break;
            }
        }

        char peek() {
            ws();
            if (eof()) throw new IllegalStateException("MiniJson 意外结束，位置 " + pos);
            return s.charAt(pos);
        }

        Object value() {
            char c = peek();
            return switch (c) {
                case '{' -> object();
                case '[' -> array();
                case '"' -> string();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> number();
            };
        }

        Object literal(String word, Object val) {
            if (!s.startsWith(word, pos)) {
                throw new IllegalStateException("MiniJson 非法字面量，位置 " + pos);
            }
            pos += word.length();
            return val;
        }

        Map<String, Object> object() {
            pos++; // {
            Map<String, Object> out = new LinkedHashMap<>();
            ws();
            if (!eof() && s.charAt(pos) == '}') {
                pos++;
                return out;
            }
            while (true) {
                ws();
                if (peek() != '"') {
                    throw new IllegalStateException("MiniJson 对象键必须是字符串，位置 " + pos);
                }
                String k = string();
                ws();
                if (eof() || s.charAt(pos) != ':') {
                    throw new IllegalStateException("MiniJson 缺 ':'，位置 " + pos);
                }
                pos++;
                out.put(k, value());
                ws();
                if (eof()) throw new IllegalStateException("MiniJson 对象未闭合，位置 " + pos);
                char c = s.charAt(pos++);
                if (c == '}') return out;
                if (c != ',') throw new IllegalStateException("MiniJson 对象分隔符非法 '" + c + "'，位置 " + pos);
            }
        }

        List<Object> array() {
            pos++; // [
            List<Object> out = new ArrayList<>();
            ws();
            if (!eof() && s.charAt(pos) == ']') {
                pos++;
                return out;
            }
            while (true) {
                out.add(value());
                ws();
                if (eof()) throw new IllegalStateException("MiniJson 数组未闭合，位置 " + pos);
                char c = s.charAt(pos++);
                if (c == ']') return out;
                if (c != ',') throw new IllegalStateException("MiniJson 数组分隔符非法 '" + c + "'，位置 " + pos);
            }
        }

        String string() {
            if (eof() || s.charAt(pos) != '"') {
                throw new IllegalStateException("MiniJson 期望字符串，位置 " + pos);
            }
            pos++;
            StringBuilder sb = new StringBuilder();
            while (!eof()) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                if (eof()) throw new IllegalStateException("MiniJson 转义未结束，位置 " + pos);
                char e = s.charAt(pos++);
                switch (e) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (pos + 4 > s.length()) {
                            throw new IllegalStateException("MiniJson \\u 截断，位置 " + pos);
                        }
                        sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                    default -> throw new IllegalStateException("MiniJson 非法转义 \\" + e + "，位置 " + pos);
                }
            }
            throw new IllegalStateException("MiniJson 字符串未闭合");
        }

        Number number() {
            int start = pos;
            while (!eof()) {
                char c = s.charAt(pos);
                if (c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E'
                        || (c >= '0' && c <= '9')) pos++;
                else break;
            }
            if (start == pos) {
                throw new IllegalStateException("MiniJson 非法值，位置 " + pos);
            }
            String t = s.substring(start, pos);
            try {
                if (t.contains(".") || t.contains("e") || t.contains("E")) return Double.valueOf(t);
                return Long.valueOf(t);
            } catch (NumberFormatException e) {
                throw new IllegalStateException("MiniJson 数字解析失败 '" + t + "'，位置 " + start, e);
            }
        }
    }
}
