package adris.altoclef.multiversion.acquire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 结构位置索引：只记录"有证据的结构位置"，不猜测世界生成。
 *
 * 证据等级（严格递减）：
 *  - PRECISE_MARKER：来自服务端/单机的逐方块结构标记（如 Protected Structures 在
 *    StructureStart.placeInChunk 打的结构 ID 标签），坐标级可信；
 *  - LOCATE_REPLY：解析 /locate structure 的聊天回包，得到「最近结构的 X/Z 与距离」；
 *    需要权限等级 2，且 Y 通常为 ~，只给水平位置；
 *  - TEMPLATE_ONLY：只有 client.jar 结构模板 palette，知道"哪类结构可能含哪些方块"，无坐标。
 *
 * 关键限制（联网核实）：客户端 Chunk Data 包只带 Heightmaps / 区块数据 / 方块实体，
 * 不含 structure starts；`structure_starts` 是服务端区块生成状态，StructureHolder.getStructureStarts
 * 属于存档 NBT / 服务端内存概念。因此纯客户端无法自行列出附近所有结构，只能靠上述证据入口。
 *
 * 纯 JDK，编译进分片。
 */
public final class StructureIndex {

    public enum Evidence {
        PRECISE_MARKER(1.0),
        LOCATE_REPLY(0.8),
        TEMPLATE_ONLY(0.35);

        public final double confidence;

        Evidence(double confidence) {
            this.confidence = confidence;
        }
    }

    public static final class Location {
        public final String structure;
        public final int x;
        public final int z;
        /** 与玩家的水平距离；未知为 -1。 */
        public final double distance;
        public final Evidence evidence;
        public final long observedTick;
        /** 精确标记时可为结构包围盒（6 个 int），否则 null。 */
        public final int[] boundingBox;

        public Location(String structure, int x, int z, double distance,
                        Evidence evidence, long observedTick, int[] boundingBox) {
            this.structure = structure;
            this.x = x;
            this.z = z;
            this.distance = distance;
            this.evidence = evidence;
            this.observedTick = observedTick;
            this.boundingBox = boundingBox == null ? null : boundingBox.clone();
        }

        public boolean inBox(int px, int py, int pz) {
            if (boundingBox == null || boundingBox.length < 6) return false;
            return px >= boundingBox[0] && py >= boundingBox[1] && pz >= boundingBox[2]
                    && px <= boundingBox[3] && py <= boundingBox[4] && pz <= boundingBox[5];
        }

        @Override
        public String toString() {
            return structure + "@[" + x + ",~," + z + "]"
                    + (distance >= 0 ? " d=" + (long) distance : "") + " " + evidence;
        }
    }

    /** /locate 回包：The nearest minecraft:trial_chambers is at [3448, ~, 624] (3500 blocks away) */
    private static final Pattern LOCATE_PATTERN = Pattern.compile(
            "(?:nearest\\s+)?([a-z0-9_.:/#-]+)\\s+is\\s+at\\s*\\[\\s*(-?\\d+)\\s*,\\s*([^,\\]]+)\\s*,\\s*(-?\\d+)\\s*\\]"
                    + "(?:[^()]*\\(\\s*(\\d+)\\s*blocks?\\s*away\\s*\\))?",
            Pattern.CASE_INSENSITIVE);
    /** 退化形态：中文/其他本地化下只出现 [x, ~, z] 与 (n blocks away) */
    private static final Pattern COORD_PATTERN = Pattern.compile(
            "\\[\\s*(-?\\d+)\\s*,\\s*([^,\\]]+)\\s*,\\s*(-?\\d+)\\s*\\]");
    private static final Pattern DISTANCE_PATTERN = Pattern.compile("(\\d+)\\s*blocks?\\s*away",
            Pattern.CASE_INSENSITIVE);

    private final List<Location> locations = new ArrayList<>();
    private final Map<String, Object> diagnostics = new LinkedHashMap<>();
    private long tick;
    private int rejected;

    public StructureIndex() {
        diagnostics.put("locations", 0);
        diagnostics.put("locateReplies", 0);
        diagnostics.put("preciseMarkers", 0);
        diagnostics.put("rejected", 0);
    }

    public void setTick(long tick) {
        this.tick = Math.max(0, tick);
    }

    /** 解析 /locate structure 的聊天回包；返回是否成功（失败不写任何位置）。 */
    public boolean ingestLocateReply(String chat) {
        if (chat == null || chat.isEmpty()) return false;
        String structure = null;
        int x = 0, z = 0;
        double dist = -1;
        Matcher m = LOCATE_PATTERN.matcher(chat);
        if (m.find()) {
            structure = normalize(m.group(1));
            x = parseInt(m.group(2), Integer.MIN_VALUE);
            z = parseInt(m.group(4), Integer.MIN_VALUE);
            if (m.group(5) != null) dist = parseInt(m.group(5), -1);
        } else {
            Matcher c = COORD_PATTERN.matcher(chat);
            if (!c.find()) return false;
            x = parseInt(c.group(1), Integer.MIN_VALUE);
            z = parseInt(c.group(3), Integer.MIN_VALUE);
            Matcher d = DISTANCE_PATTERN.matcher(chat);
            if (d.find()) dist = parseInt(d.group(1), -1);
            // 从整句里找带命名空间或已知结构名的 token
            Matcher s = Pattern.compile("(?:minecraft:)?([a-z][a-z0-9_]{2,})", Pattern.CASE_INSENSITIVE)
                    .matcher(chat);
            while (s.find()) {
                String cand = s.group(1).toLowerCase(Locale.ROOT);
                if (!cand.equals("nearest") && !cand.equals("blocks") && !cand.equals("away")
                        && !cand.equals("the") && !cand.equals("is") && !cand.equals("at")) {
                    structure = "minecraft:" + cand;
                    break;
                }
            }
        }
        if (x == Integer.MIN_VALUE || z == Integer.MIN_VALUE) return false;
        if (structure == null || structure.isBlank()) structure = "minecraft:<unknown>";
        add(new Location(structure, x, z, dist, Evidence.LOCATE_REPLY, tick, null));
        diagnostics.merge("locateReplies", 1, (a, b) -> (Integer) a + (Integer) b);
        return true;
    }

    /** 来自精确结构标记的坐标级证据（可带包围盒）。 */
    public void ingestPreciseMarker(String structure, int x, int z, int[] boundingBox) {
        if (structure == null || structure.isBlank()) return;
        add(new Location(normalize(structure), x, z, -1, Evidence.PRECISE_MARKER, tick, boundingBox));
        diagnostics.merge("preciseMarkers", 1, (a, b) -> (Integer) a + (Integer) b);
    }

    /** 模板级证据：只登记"该类结构可能含这些方块"，不产生坐标。 */
    public void ingestTemplateOnly(String structure) {
        // 模板信息由 VanillaDataPack 承载，这里只记一次诊断水位，保持索引职责单一。
        diagnostics.merge("templateOnly", 1, (a, b) -> (Integer) a + (Integer) b);
    }

    private void add(Location loc) {
        // 同结构同坐标同证据去重，避免 /locate 重复刷屏把距离分刷歪
        for (Location e : locations) {
            if (e.structure.equals(loc.structure) && e.x == loc.x && e.z == loc.z
                    && e.evidence == loc.evidence) {
                rejected++;
                diagnostics.put("rejected", rejected);
                return;
            }
        }
        locations.add(loc);
        diagnostics.put("locations", locations.size());
    }

    /** 已知坐标中，模板含该方块且距离最近的结构；无坐标返回空。 */
    public List<Location> nearestContaining(String blockId) {
        List<VanillaDataPack.StructureRow> families = VanillaDataPack.get().structuresContaining(blockId);
        if (families.isEmpty()) return List.of();
        List<Location> out = new ArrayList<>();
        for (Location loc : locations) {
            for (VanillaDataPack.StructureRow f : families) {
                if (f.structure.equals(loc.structure)) {
                    out.add(loc);
                    break;
                }
            }
        }
        out.sort((a, b) -> {
            double da = a.distance < 0 ? Double.MAX_VALUE : a.distance;
            double db = b.distance < 0 ? Double.MAX_VALUE : b.distance;
            int cmp = Double.compare(da, db);
            return cmp != 0 ? cmp : Integer.compare(b.evidence.confidence > a.evidence.confidence ? 1 : 0, 0);
        });
        return out;
    }

    /** 该结构 ID 是否有坐标级证据。 */
    public boolean hasPosition(String structureId) {
        String s = normalize(structureId);
        for (Location l : locations) if (l.structure.equals(s)) return true;
        return false;
    }

    public List<Location> locations() {
        return Collections.unmodifiableList(new ArrayList<>(locations));
    }

    public Map<String, Object> diagnostics() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(diagnostics));
    }

    /** 断线清理：位置证据不跨服复用，防止把上个服的结构坐标用到新世界。 */
    public void clear() {
        locations.clear();
        rejected = 0;
        diagnostics.put("locations", 0);
        diagnostics.put("locateReplies", 0);
        diagnostics.put("preciseMarkers", 0);
        diagnostics.put("templateOnly", 0);
        diagnostics.put("rejected", 0);
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return def;
        }
    }

    private static String normalize(String id) {
        String body = id == null ? "" : id.trim().toLowerCase(Locale.ROOT);
        if (body.startsWith("#")) body = body.substring(1);
        if (!body.contains(":")) body = "minecraft:" + body;
        return body;
    }
}
