package adris.altoclef.universal;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 读取内嵌的 adapters/manifest.json（10 节点 -> 分片文件名 / sha256 / Baritone 来源）。
 *
 * 不引入 JSON 库（壳 jar 无第三方运行时依赖）：用一个只认本 manifest 固定扁平结构的迷你解析器，
 * 遇到嵌套对象/数组以外的结构直接报错，避免「解析失败静默当空表」。
 * 若后续壳内已有 Gson（分片自带），可替换为 Gson 解析；接口不变。
 */
public final class AdapterManifest {

    public static final String MANIFEST_PATH = "adapters/manifest.json";

    /** manifest 中 sha256 仍为占位（含「待构建回填」）时的哨兵。 */
    public static final String SHA_PLACEHOLDER = "待构建回填";

    public static final class Entry {
        public final String node;
        public final String file;
        public final String sha256;
        public final String group;
        public final int javaTarget;
        public final String baritoneVersion;
        public final String baritoneSource;

        Entry(String node, String file, String sha256, String group, int javaTarget,
              String baritoneVersion, String baritoneSource) {
            this.node = node;
            this.file = file;
            this.sha256 = sha256;
            this.group = group;
            this.javaTarget = javaTarget;
            this.baritoneVersion = baritoneVersion;
            this.baritoneSource = baritoneSource;
        }

        public boolean hasRealSha() {
            return sha256 != null && sha256.matches("[0-9a-fA-F]{64}");
        }

        @Override
        public String toString() {
            return "AdapterEntry{" + node + ", file=" + file
                    + ", sha256=" + (hasRealSha() ? sha256.substring(0, 12) + "…" : SHA_PLACEHOLDER)
                    + ", group=" + group + ", java=" + javaTarget
                    + ", baritone=" + baritoneVersion + " @ " + baritoneSource + "}";
        }
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private final String schema;

    private AdapterManifest(String schema) {
        this.schema = schema;
    }

    public String schema() {
        return schema;
    }

    public Entry get(String nodeId) {
        return entries.get(nodeId);
    }

    public Map<String, Entry> entries() {
        return java.util.Collections.unmodifiableMap(entries);
    }

    public static AdapterManifest load(ClassLoader source) {
        if (source == null) {
            throw new IllegalStateException("无法读取 " + MANIFEST_PATH + "：ClassLoader 为 null");
        }
        try (InputStream in = source.getResourceAsStream(MANIFEST_PATH)) {
            if (in == null) {
                throw new IllegalStateException(
                        "壳 jar 内缺少 " + MANIFEST_PATH + "；分片清单是装载的前置条件，拒绝启动。");
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return parse(json);
        } catch (IOException e) {
            throw new IllegalStateException("读取 " + MANIFEST_PATH + " 失败", e);
        }
    }

    public static AdapterManifest loadDefault() {
        return load(AdapterManifest.class.getClassLoader());
    }

    /** 解析固定结构：{"schema": "...", "nodes": { "<node>": { ... }, ... }}。 */
    static AdapterManifest parse(String json) {
        JsonLite root = JsonLite.parseObject(json);
        String schema = root.string("schema", "<unknown>");
        AdapterManifest m = new AdapterManifest(schema);
        JsonLite nodes = root.object("nodes");
        for (Map.Entry<String, JsonLite> e : nodes.children().entrySet()) {
            String nodeId = e.getKey();
            JsonLite v = e.getValue();
            String file = v.string("file", null);
            String sha = v.string("sha256", SHA_PLACEHOLDER);
            String group = v.string("group", null);
            int java = v.integer("javaTarget", -1);
            String bt = v.object("baritone").string("version", "unknown");
            String src = v.object("baritone").string("source", "unknown");
            if (file == null || file.isBlank()) {
                throw new IllegalStateException("manifest 节点 " + nodeId + " 缺 file 字段");
            }
            m.entries.put(nodeId, new Entry(nodeId, file, sha, group, java, bt, src));
        }
        if (m.entries.size() != 10) {
            throw new IllegalStateException(
                    "manifest 节点数=" + m.entries.size() + "，期望 10（1.21.1/1.21.3/1.21.4/1.21.5/1.21.8/"
                            + "1.21.10/1.21.11/26.1/26.2/26.3）；拒绝装载，防止半张清单导致错分片。");
        }
        m.validate();
        return m;
    }

    /**
     * 全表交叉校验：manifest 的 group / javaTarget 必须与 RuntimeVersion.Node 的静态真值一致，
     * file 必须是约定名，sha256 必须是 64 位十六进制或明确的占位哨兵，baritone 版本不得为空。
     *
     * 与 requireCompatible 的区别：requireCompatible 只校验"当前运行节点"那一行（按需）；
     * validate 在 parse 期就把整张表锁死，防止错标节点在别的版本上才暴露。
     * 失败一律抛异常——清单错配属于打包事故，不是运行期可降级的状况。
     */
    public void validate() {
        if (schema == null || schema.isBlank() || "<unknown>".equals(schema)) {
            throw new IllegalStateException("manifest 缺 schema 字段");
        }
        for (Entry e : entries.values()) {
            RuntimeVersion.Node node;
            try {
                node = RuntimeVersion.Node.of(e.node);
            } catch (IllegalArgumentException ex) {
                throw new IllegalStateException("manifest 含未知节点 " + e.node, ex);
            }
            String expectedFile = "altoclef-adapter-" + e.node + ".jar";
            if (!expectedFile.equals(e.file)) {
                throw new IllegalStateException("manifest 节点 " + e.node + " 的 file=" + e.file
                        + "，期望 " + expectedFile + "（AdapterLoader 按 adapters/ 下约定名取分片）");
            }
            if (!node.group().id().equalsIgnoreCase(e.group)) {
                throw new IllegalStateException("manifest 节点 " + e.node + " 的 group=" + e.group
                        + " 与节点真值 " + node.group().id() + " 冲突（1.21.11 必须 legacy，26.x 必须 modern）");
            }
            if (node.javaTarget() != e.javaTarget) {
                throw new IllegalStateException("manifest 节点 " + e.node + " 的 javaTarget=" + e.javaTarget
                        + " 与节点真值 " + node.javaTarget() + " 冲突");
            }
            if (!e.hasRealSha() && !SHA_PLACEHOLDER.equals(e.sha256)) {
                throw new IllegalStateException("manifest 节点 " + e.node + " 的 sha256 既不是 64 位十六进制"
                        + " 也不是占位哨兵『" + SHA_PLACEHOLDER + "』，实际=" + e.sha256);
            }
            if (e.baritoneVersion == null || e.baritoneVersion.isBlank()) {
                throw new IllegalStateException("manifest 节点 " + e.node + " 缺 baritone.version");
            }
        }
    }

    /** 只读诊断：节点数/族分布/sha 回填情况，供 @shelldiag 与打包校验输出。 */
    public Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("schema", schema);
        out.put("nodes", entries.size());
        int realSha = 0, legacy = 0, modern = 0;
        for (Entry e : entries.values()) {
            if (e.hasRealSha()) realSha++;
            if (RuntimeVersion.Group.LEGACY.id().equalsIgnoreCase(e.group)) legacy++;
            if (RuntimeVersion.Group.MODERN.id().equalsIgnoreCase(e.group)) modern++;
        }
        out.put("realSha", realSha);
        out.put("placeholderSha", entries.size() - realSha);
        out.put("legacy", legacy);
        out.put("modern", modern);
        return out;
    }

    /**
     * 交叉校验：manifest 与 RuntimeVersion 对同一节点的族/Java 目标必须一致。
     * 目的：防止 manifest 手改错把 1.21.11 标成 modern，或把 26.x 标成 Java 21。
     */
    public Entry requireCompatible(RuntimeVersion rv) {
        Entry e = entries.get(rv.node().id());
        if (e == null) {
            throw new IllegalStateException("manifest 中无节点 " + rv.node().id() + " 的分片条目");
        }
        if (e.group == null || !e.group.equalsIgnoreCase(rv.group().id())) {
            throw new IllegalStateException("manifest 节点 " + rv.node().id() + " 的 group=" + e.group
                    + " 与运行期判定 " + rv.group().id() + " 冲突，拒绝装载（1.21.11 必须 legacy）");
        }
        if (e.javaTarget != rv.javaTarget()) {
            throw new IllegalStateException("manifest 节点 " + rv.node().id() + " 的 javaTarget=" + e.javaTarget
                    + " 与运行期判定 " + rv.javaTarget() + " 冲突，拒绝装载");
        }
        return e;
    }

    /** 极简 JSON 读取器：只支持对象、字符串、整数；用于固定 schema 的 manifest，非通用解析器。 */
    static final class JsonLite {
        private final Map<String, Object> map;

        private JsonLite(Map<String, Object> map) {
            this.map = map;
        }

        static JsonLite parseObject(String s) {
            Parser p = new Parser(s);
            Object o = p.value();
            p.skipWs();
            if (!p.eof()) {
                throw new IllegalStateException("manifest JSON 尾部有多余内容，位置 " + p.pos);
            }
            if (!(o instanceof Map)) {
                throw new IllegalStateException("manifest 顶层必须是 JSON 对象");
            }
            return new JsonLite(castMap(o));
        }

        String string(String key, String def) {
            Object o = map.get(key);
            if (o == null) {
                return def;
            }
            if (!(o instanceof String)) {
                throw new IllegalStateException("manifest 字段 " + key + " 不是字符串");
            }
            return (String) o;
        }

        int integer(String key, int def) {
            Object o = map.get(key);
            if (o == null) {
                return def;
            }
            if (!(o instanceof Number)) {
                throw new IllegalStateException("manifest 字段 " + key + " 不是数字");
            }
            return ((Number) o).intValue();
        }

        JsonLite object(String key) {
            Object o = map.get(key);
            if (!(o instanceof Map)) {
                throw new IllegalStateException("manifest 字段 " + key + " 缺失或不是对象");
            }
            return new JsonLite(castMap(o));
        }

        Map<String, JsonLite> children() {
            Map<String, JsonLite> out = new LinkedHashMap<>();
            for (Map.Entry<String, Object> e : map.entrySet()) {
                out.put(e.getKey(), new JsonLite(castMap(e.getValue())));
            }
            return out;
        }

        @SuppressWarnings("unchecked")
        private static Map<String, Object> castMap(Object o) {
            if (!(o instanceof Map)) {
                throw new IllegalStateException("期望 JSON 对象，实际=" + o);
            }
            return (Map<String, Object>) o;
        }

        private static final class Parser {
            private final String s;
            private int pos;

            Parser(String s) {
                this.s = s;
            }

            boolean eof() {
                return pos >= s.length();
            }

            void skipWs() {
                while (!eof() && Character.isWhitespace(s.charAt(pos))) {
                    pos++;
                }
            }

            char peek() {
                skipWs();
                if (eof()) {
                    throw new IllegalStateException("manifest JSON 意外结束");
                }
                return s.charAt(pos);
            }

            Object value() {
                char c = peek();
                if (c == '{') {
                    return obj();
                }
                if (c == '"') {
                    return str();
                }
                if (c == '-' || Character.isDigit(c)) {
                    return num();
                }
                throw new IllegalStateException("manifest JSON 不支持的值类型 '" + c + "' 于位置 " + pos);
            }

            private Map<String, Object> obj() {
                pos++; // {
                Map<String, Object> m = new LinkedHashMap<>();
                if (peek() == '}') {
                    pos++;
                    return m;
                }
                while (true) {
                    if (peek() != '"') {
                        throw new IllegalStateException("manifest JSON 对象键必须是字符串，位置 " + pos);
                    }
                    String k = str();
                    if (peek() != ':') {
                        throw new IllegalStateException("manifest JSON 缺 ':'，位置 " + pos);
                    }
                    pos++;
                    m.put(k, value());
                    char next = peek();
                    if (next == ',') {
                        pos++;
                        continue;
                    }
                    if (next == '}') {
                        pos++;
                        return m;
                    }
                    throw new IllegalStateException("manifest JSON 对象缺 ',' 或 '}'，位置 " + pos);
                }
            }

            private String str() {
                pos++; // "
                StringBuilder b = new StringBuilder();
                while (!eof()) {
                    char c = s.charAt(pos++);
                    if (c == '"') {
                        return b.toString();
                    }
                    if (c == '\\') {
                        if (eof()) {
                            break;
                        }
                        char e = s.charAt(pos++);
                        switch (e) {
                            case '"': b.append('"'); break;
                            case '\\': b.append('\\'); break;
                            case '/': b.append('/'); break;
                            case 'n': b.append('\n'); break;
                            case 'r': b.append('\r'); break;
                            case 't': b.append('\t'); break;
                            case 'u':
                                b.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                                pos += 4;
                                break;
                            default:
                                throw new IllegalStateException("manifest JSON 非法转义 \\" + e);
                        }
                    } else {
                        b.append(c);
                    }
                }
                throw new IllegalStateException("manifest JSON 字符串未闭合");
            }

            private Number num() {
                int start = pos;
                if (s.charAt(pos) == '-') {
                    pos++;
                }
                while (!eof() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
                return Integer.parseInt(s.substring(start, pos));
            }
        }
    }

    /** 诊断用：把已解析清单打成 human-readable 表（不打印完整 sha，避免日志刷屏）。 */
    public String describe() {
        StringBuilder b = new StringBuilder("AltoClef adapters manifest (" + schema + "):\n");
        for (Map.Entry<String, Entry> e : entries.entrySet()) {
            b.append("  ").append(e.getValue()).append('\n');
        }
        return b.toString();
    }
}
