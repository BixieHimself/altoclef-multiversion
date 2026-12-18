package adris.altoclef.multiversion.acquire;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 载入壳 jar 内 vanilla-data/index.json（由 tools/extract-vanilla-data.py 从游戏 jar 抽取）。
 *
 * 这是「版本化信息」的机器可读来源：配方、实体战利品表、结构模板 palette 全部来自当前版本
 * 的 client.jar，随节点自动对齐，不写死任何 ID，也不依赖维基页面的手工抄录。维基页只用于
 * 人工核对结构名称/生物群系/描述，不参与运行期判定。
 *
 * 硬边界（必须如实标注，否则会把"结构可能含某方块"误当"该坐标由结构生成"）：
 *  - structures[].blocks 是模板调色板里的方块集合，只是候选证据；
 *  - 服务器实际配方以运行期快照（vanilla 包 / fabric:recipe_sync）为准，本索引只作参照/离线补全；
 *  - entityDrops 只列战利品表里出现的 item 名，不模拟概率、不承诺必掉。
 *
 * 加载失败返回空索引 + 明确诊断，不抛到启动链外；空索引会使依赖它的来源候选 confidence 降为 0。
 * 纯 JDK + MiniJson，编译进分片，资源由壳 jar 的 parent ClassLoader 提供。
 */
public final class VanillaDataPack {

    /** 通用壳内按节点各带一份；nodeId 为空时回落到早期单文件名。 */
    public static final String INDEX_DIR = "vanilla-data/";
    public static final String LEGACY_INDEX_PATH = "vanilla-data/index.json";

    /** 一条归一化配方（来源为本版本 jar，不是服务器下发）。 */
    public static final class RecipeRow {
        public final String id;
        public final String type;
        public final String output;
        public final int count;
        public final List<String> ingredients;
        public final String group;

        RecipeRow(String id, String type, String output, int count, List<String> ingredients, String group) {
            this.id = id;
            this.type = type;
            this.output = output;
            this.count = Math.max(1, count);
            this.ingredients = List.copyOf(ingredients);
            this.group = group;
        }
    }

    /** 一个实体类型对应的战利品表条目。 */
    public static final class DropRow {
        public final String entity;
        public final String lootTable;
        public final Set<String> items;

        DropRow(String entity, String lootTable, Set<String> items) {
            this.entity = entity;
            this.lootTable = lootTable;
            this.items = Set.copyOf(items);
        }
    }

    /** 一个结构容器战利品表条目（不模拟概率，只列可能出现的 item）。 */
    public static final class ChestLootRow {
        public final String lootTable;
        public final String family;
        public final Set<String> items;

        ChestLootRow(String lootTable, String family, Set<String> items) {
            this.lootTable = lootTable;
            this.family = family;
            this.items = Set.copyOf(items);
        }
    }

    /** 一个结构家族的模板方块集合。 */
    public static final class StructureRow {
        public final String structure;
        public final Set<String> blocks;
        public final int templateFiles;

        StructureRow(String structure, Set<String> blocks, int templateFiles) {
            this.structure = structure;
            this.blocks = Set.copyOf(blocks);
            this.templateFiles = templateFiles;
        }
    }

    private static volatile VanillaDataPack INSTANCE = empty("未加载");

    private final String schema;
    private final String mc;
    private final String sourceJar;
    private final List<RecipeRow> recipes;
    private final List<DropRow> drops;
    private final List<ChestLootRow> chestLoot;
    private final List<StructureRow> structures;
    private final Map<String, List<RecipeRow>> recipesByOutput;
    private final Map<String, List<DropRow>> dropsByItem;
    private final Map<String, List<ChestLootRow>> chestLootByItem;
    private final Map<String, StructureRow> structuresById;
    private final Map<String, Object> diagnostics;

    private VanillaDataPack(String schema, String mc, String sourceJar,
                            List<RecipeRow> recipes, List<DropRow> drops,
                            List<ChestLootRow> chestLoot,
                            List<StructureRow> structures, Map<String, Object> diagnostics) {
        this.schema = schema;
        this.mc = mc;
        this.sourceJar = sourceJar;
        this.recipes = List.copyOf(recipes);
        this.drops = List.copyOf(drops);
        this.chestLoot = List.copyOf(chestLoot);
        this.structures = List.copyOf(structures);
        this.diagnostics = Collections.unmodifiableMap(new LinkedHashMap<>(diagnostics));
        Map<String, List<RecipeRow>> byOut = new LinkedHashMap<>();
        for (RecipeRow r : this.recipes) {
            byOut.computeIfAbsent(normalize(r.output), k -> new ArrayList<>()).add(r);
        }
        this.recipesByOutput = Collections.unmodifiableMap(byOut);
        Map<String, List<DropRow>> byItem = new LinkedHashMap<>();
        for (DropRow d : this.drops) {
            for (String i : d.items) {
                byItem.computeIfAbsent(normalize(i), k -> new ArrayList<>()).add(d);
            }
        }
        this.dropsByItem = Collections.unmodifiableMap(byItem);
        Map<String, List<ChestLootRow>> byChestItem = new LinkedHashMap<>();
        for (ChestLootRow c : this.chestLoot) {
            for (String i : c.items) {
                byChestItem.computeIfAbsent(normalize(i), k -> new ArrayList<>()).add(c);
            }
        }
        this.chestLootByItem = Collections.unmodifiableMap(byChestItem);
        Map<String, StructureRow> byId = new LinkedHashMap<>();
        for (StructureRow s : this.structures) byId.put(normalize(s.structure), s);
        this.structuresById = Collections.unmodifiableMap(byId);
    }

    private static VanillaDataPack empty(String reason) {
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("loaded", false);
        diag.put("reason", reason);
        return new VanillaDataPack("", "", "", List.of(), List.of(), List.of(), List.of(), diag);
    }

    /** 从壳 jar 加载当前节点的版本化索引并设为实例；失败保留空索引与明确诊断。 */
    public static synchronized VanillaDataPack load(ClassLoader shellLoader, String nodeId) {
        String path = nodeId == null || nodeId.isBlank()
                ? LEGACY_INDEX_PATH : INDEX_DIR + "index-" + nodeId + ".json";
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("node", nodeId == null ? "" : nodeId);
        diag.put("path", path);
        VanillaDataPack result;
        InputStream in = shellLoader == null ? null : shellLoader.getResourceAsStream(path);
        if (in == null && !LEGACY_INDEX_PATH.equals(path) && shellLoader != null) {
            in = shellLoader.getResourceAsStream(LEGACY_INDEX_PATH);
            if (in != null) diag.put("fallbackPath", LEGACY_INDEX_PATH);
        }
        try (InputStream stream = in) {
            if (stream == null) {
                diag.put("loaded", false);
                diag.put("reason", "壳 jar 内缺 " + path + "（该节点的版本化索引不可用）");
                result = new VanillaDataPack("", "", "", List.of(), List.of(), List.of(), List.of(), diag);
            } else {
                String text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                Map<String, Object> root = MiniJson.object(MiniJson.parse(text));
                String schema = MiniJson.str(root, "schema", "");
                if (!"altoclef-vanilla-data-1".equals(schema)) {
                    diag.put("loaded", false);
                    diag.put("reason", "schema 不匹配: " + schema);
                    result = new VanillaDataPack(schema, "", "", List.of(), List.of(), List.of(), List.of(), diag);
                } else {
                    List<RecipeRow> recipes = parseRecipes(root.get("recipes"));
                    List<DropRow> drops = parseDrops(root.get("entityDrops"));
                    List<ChestLootRow> chestLoot = parseChestLoot(root.get("chestLoot"));
                    List<StructureRow> structures = parseStructures(root.get("structures"));
                    diag.put("loaded", true);
                    diag.put("schema", schema);
                    diag.put("mc", MiniJson.str(root, "mc", ""));
                    diag.put("sourceJar", MiniJson.str(root, "sourceJar", ""));
                    diag.put("recipes", recipes.size());
                    diag.put("entityDrops", drops.size());
                    diag.put("chestLoot", chestLoot.size());
                    diag.put("structures", structures.size());
                    diag.put("structureTemplates", MiniJson.integer(
                            MiniJson.object(root.get("structures")), "templateFileCount", 0));
                    result = new VanillaDataPack(schema,
                            MiniJson.str(root, "mc", ""),
                            MiniJson.str(root, "sourceJar", ""),
                            recipes, drops, chestLoot, structures, diag);
                }
            }
        } catch (IOException | RuntimeException e) {
            diag.put("loaded", false);
            diag.put("reason", "读取/解析失败 " + e.getClass().getSimpleName()
                    + ": " + (e.getMessage() == null ? "" : e.getMessage()));
            result = new VanillaDataPack("", "", "", List.of(), List.of(), List.of(), List.of(), diag);
        }
        INSTANCE = result;
        System.out.println("[AltoClef][vanilla-data] " + result.diagnostics);
        return result;
    }

    public static VanillaDataPack get() {
        return INSTANCE;
    }

    private static List<RecipeRow> parseRecipes(Object raw) {
        List<RecipeRow> out = new ArrayList<>();
        if (!(raw instanceof Map<?, ?> m)) return out;
        Object rows = m.get("rows");
        for (Object o : MiniJson.array(rows)) {
            Map<String, Object> r = MiniJson.object(o);
            String output = MiniJson.str(r, "output", "");
            if (output.isEmpty()) continue;
            out.add(new RecipeRow(
                    MiniJson.str(r, "id", ""),
                    MiniJson.str(r, "type", ""),
                    output,
                    MiniJson.integer(r, "count", 1),
                    MiniJson.strings(r.get("ingredients")),
                    MiniJson.str(r, "group", "")));
        }
        return out;
    }

    private static List<DropRow> parseDrops(Object raw) {
        List<DropRow> out = new ArrayList<>();
        if (!(raw instanceof Map<?, ?> m)) return out;
        for (Object o : MiniJson.array(m.get("rows"))) {
            Map<String, Object> r = MiniJson.object(o);
            String entity = MiniJson.str(r, "entity", "");
            if (entity.isEmpty()) continue;
            Set<String> items = new LinkedHashSet<>(MiniJson.strings(r.get("items")));
            List<String> tables = MiniJson.strings(r.get("lootTables"));
            String table = tables.isEmpty() ? MiniJson.str(r, "lootTable", "") : tables.get(0);
            out.add(new DropRow(entity, table, items));
        }
        return out;
    }

    private static List<ChestLootRow> parseChestLoot(Object raw) {
        List<ChestLootRow> out = new ArrayList<>();
        if (!(raw instanceof Map<?, ?> m)) return out;
        for (Object o : MiniJson.array(m.get("rows"))) {
            Map<String, Object> r = MiniJson.object(o);
            String table = MiniJson.str(r, "lootTable", "");
            if (table.isEmpty()) continue;
            out.add(new ChestLootRow(table, MiniJson.str(r, "family", ""),
                    new LinkedHashSet<>(MiniJson.strings(r.get("items")))));
        }
        return out;
    }

    private static List<StructureRow> parseStructures(Object raw) {
        List<StructureRow> out = new ArrayList<>();
        if (!(raw instanceof Map<?, ?> m)) return out;
        for (Object o : MiniJson.array(m.get("rows"))) {
            Map<String, Object> r = MiniJson.object(o);
            String id = MiniJson.str(r, "structure", "");
            if (id.isEmpty()) continue;
            out.add(new StructureRow(id,
                    new LinkedHashSet<>(MiniJson.strings(r.get("blocks"))),
                    MiniJson.integer(r, "templateFiles", 0)));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // 查询入口
    // ------------------------------------------------------------------

    public boolean loaded() {
        return Boolean.TRUE.equals(diagnostics.get("loaded"));
    }

    public String mc() {
        return mc;
    }

    public String sourceJar() {
        return sourceJar;
    }

    public Map<String, Object> diagnostics() {
        return diagnostics;
    }

    public List<RecipeRow> recipesFor(String outputId) {
        return recipesByOutput.getOrDefault(normalize(outputId), List.of());
    }

    /** 哪些实体类型的战利品表可能掉这个物品（不承诺概率、不承诺必掉）。 */
    public List<DropRow> entitiesDropping(String itemId) {
        return dropsByItem.getOrDefault(normalize(itemId), List.of());
    }

    /** 哪些结构容器战利品表可能含这个物品（取容器不破坏结构本体方块）。 */
    public List<ChestLootRow> chestsContaining(String itemId) {
        return chestLootByItem.getOrDefault(normalize(itemId), List.of());
    }

    public List<ChestLootRow> chestLoot() {
        return chestLoot;
    }

    /** 哪些结构家族的模板里出现过这个方块（只是候选证据，不是坐标级证明）。 */
    public List<StructureRow> structuresContaining(String blockId) {
        String id = normalize(blockId);
        List<StructureRow> out = new ArrayList<>();
        for (StructureRow s : structures) {
            if (s.blocks.contains(id)) out.add(s);
        }
        return out;
    }

    public StructureRow structure(String structureId) {
        return structuresById.get(normalize(structureId));
    }

    public List<RecipeRow> recipes() {
        return recipes;
    }

    public List<DropRow> drops() {
        return drops;
    }

    public List<StructureRow> structures() {
        return structures;
    }

    /** 结构模板证据强度：命中家族数 / 模板文件数越多越强，但上限压在 0.5（非坐标级证据）。 */
    public double templateConfidence(String blockId) {
        List<StructureRow> rows = structuresContaining(blockId);
        if (rows.isEmpty()) return 0.0;
        int files = 0;
        for (StructureRow s : rows) files += s.templateFiles;
        return Math.min(0.5, 0.2 + 0.05 * rows.size() + 0.001 * files);
    }

    private static String normalize(String id) {
        if (id == null || id.isEmpty()) return id == null ? "" : id;
        String body = id.startsWith("#") ? id.substring(1) : id;
        if (!body.contains(":")) body = "minecraft:" + body;
        String n = body.toLowerCase(java.util.Locale.ROOT);
        return id.startsWith("#") ? "#" + n : n;
    }
}
