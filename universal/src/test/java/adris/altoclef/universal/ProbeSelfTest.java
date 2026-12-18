package adris.altoclef.universal;

import adris.altoclef.universal.probe.RecipeProbe;
import adris.altoclef.universal.probe.ReflectNames;
import adris.altoclef.universal.probe.RegistryProbe;
import adris.altoclef.universal.probe.TagProbe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 壳探测层的纯 JDK 自测：不依赖 Fabric / MC / JUnit，用同包内的假类模拟运行期对象。
 *
 * 目的：在"写够代码再编译"的阶段到来时，可以先用一条 javac + java 命令验证反射发现逻辑，
 * 而不用起 10 节点 Gradle 链。断言失败直接抛 AssertionError 并以非 0 退出。
 *
 * 用法（编译阶段）：
 *   javac -d build/probe-test $(find universal/src/main/java/adris/altoclef/universal/probe -name '*.java') \
 *         universal/src/test/java/adris/altoclef/universal/ProbeSelfTest.java
 *   java -cp build/probe-test adris.altoclef.universal.ProbeSelfTest
 */
public final class ProbeSelfTest {

    private static int passed;
    private static final List<String> failures = new ArrayList<>();

    // ------------------------------------------------------------------
    // 假运行期类型：模拟 Yarn / official 两域共有的"按方法名发现"形态
    // ------------------------------------------------------------------

    /** 模拟 Identifier：asString() 返回命名空间 ID。 */
    public static final class FakeId {
        private final String value;

        public FakeId(String value) {
            this.value = value;
        }

        public String asString() {
            return value;
        }

        @Override
        public String toString() {
            return "FakeId(" + value + ")";
        }
    }

    /** 模拟注册表：keySet() 返回 Identifier 集合。 */
    public static final class FakeRegistry {
        private final Map<FakeId, Object> entries = new LinkedHashMap<>();

        public FakeRegistry(String... ids) {
            for (String id : ids) entries.put(new FakeId(id), new Object());
        }

        public Set<FakeId> keySet() {
            return entries.keySet();
        }

        public int size() {
            return entries.size();
        }
    }

    /** 模拟注册表持有类：静态字段 + 静态自引用。 */
    public static final class FakeHolders {
        public static final FakeRegistry ITEM = new FakeRegistry("minecraft:iron_ingot", "minecraft:oak_log");
        public static final FakeRegistry BLOCK = new FakeRegistry("minecraft:stone", "minecraft:oak_log");
        public static final FakeRegistry FLUID = new FakeRegistry("minecraft:water");
        public static final FakeRegistry ENTITY_TYPE = new FakeRegistry("minecraft:zombie");
        public static final FakeRegistry DATA_COMPONENT_TYPE = new FakeRegistry("minecraft:damage");
        public static FakeHolders INSTANCE = new FakeHolders();
    }

    /** 模拟标签容器：getTags() 返回 tagId -> 成员对象集合。 */
    public static final class FakeTagRegistry {
        private final Map<String, List<Object>> tags = new LinkedHashMap<>();

        public FakeTagRegistry() {
            tags.put("#minecraft:logs", List.of(new FakeId("minecraft:oak_log"),
                    new FakeId("minecraft:birch_log")));
            tags.put("#minecraft:planks", List.of(new FakeId("minecraft:oak_planks")));
        }

        public Map<String, List<Object>> getTags() {
            return tags;
        }
    }

    /** 模拟配方条目。 */
    public static final class FakeRecipe {
        private final String id;
        private final List<Object> ingredients = new ArrayList<>();

        public FakeRecipe(String id, String... ing) {
            this.id = id;
            for (String s : ing) ingredients.add(new FakeId(s));
        }

        public String getValue() {
            return id;
        }

        public List<Object> getIngredients() {
            return ingredients;
        }

        public String getGroup() {
            return "test";
        }
    }

    /** 模拟客户端配方容器：getRecipes() 返回配方集合。 */
    public static final class FakeRecipeContainer {
        public static FakeRecipeContainer INSTANCE = new FakeRecipeContainer();
        private final Map<String, FakeRecipe> recipes = new LinkedHashMap<>();

        public FakeRecipeContainer() {
            recipes.put("minecraft:oak_planks", new FakeRecipe("minecraft:oak_planks", "#minecraft:logs"));
            recipes.put("minecraft:stick", new FakeRecipe("minecraft:stick", "minecraft:oak_planks"));
        }

        public Map<String, FakeRecipe> getRecipes() {
            return recipes;
        }
    }

    // ------------------------------------------------------------------
    // 断言工具
    // ------------------------------------------------------------------

    private static void check(boolean cond, String what) {
        if (cond) {
            passed++;
        } else {
            failures.add(what);
            System.err.println("FAIL: " + what);
        }
    }

    private static void eq(Object expected, Object actual, String what) {
        check(expected == null ? actual == null : expected.equals(actual),
                what + " (期望=" + expected + " 实际=" + actual + ")");
    }

    // ------------------------------------------------------------------

    public static void main(String[] args) {
        System.out.println("== ProbeSelfTest ==");

        // 1. ReflectNames：类发现 + 未命中登记
        ReflectNames.clear();
        Class<?> holders = ReflectNames.findClass("no.such.Class", FakeHolders.class.getName());
        eq(FakeHolders.class, holders, "findClass 按候选命中");
        check(ReflectNames.findClass("no.such.Class") == null, "findClass 全落空返回 null");
        check(((Number) ReflectNames.diagnose().get("missCount")).intValue() >= 1,
                "未命中被登记进 diagnose");
        Method m = ReflectNames.findMethod(FakeRegistry.class, 0, "keySet", "getIds");
        check(m != null && m.getName().equals("keySet"), "findMethod 按候选名命中");
        check(ReflectNames.findMethod(FakeRegistry.class, 3, "keySet") == null,
                "findMethod 参数个数不符返回 null");
        Field f = ReflectNames.findField(FakeHolders.class, "ITEM", "NOPE");
        check(f != null && f.getName().equals("ITEM"), "findField 按候选名命中");

        // 2. RegistryProbe：按静态字段枚举 + 元素 ID 提取
        RegistryProbe.Snapshot snap = RegistryProbe.enumerate(FakeHolders.class.getName());
        check(!snap.ids.isEmpty() || snap.source.contains("FakeHolders"),
                "enumerate 至少有发现路径");
        Map<String, Set<String>> byKind = RegistryProbe.enumerateFields(
                new String[]{FakeHolders.class.getName()},
                new String[]{"ITEM", "BLOCK", "FLUID", "ENTITY_TYPE", "DATA_COMPONENT_TYPE"});
        eq(5, byKind.size(), "enumerateFields 命中 5 个 kind");
        check(byKind.getOrDefault("item", Set.of()).contains("minecraft:iron_ingot"),
                "item 注册表 ID 提取正确");
        check(byKind.getOrDefault("block", Set.of()).contains("minecraft:stone"),
                "block 注册表 ID 提取正确");
        check(!RegistryProbe.fieldDiagnostics().isEmpty(), "fieldDiagnostics 非空");
        check(RegistryProbe.identifierOf(new Object()) == null,
                "identifierOf 不返回 Object.toString 伪 ID");
        eq("minecraft:water", RegistryProbe.identifierOf(new FakeId("minecraft:water")),
                "identifierOf 走 asString");
        Set<String> extracted = RegistryProbe.extractIds(new FakeRegistry("minecraft:a", "minecraft:b"));
        eq(2, extracted.size(), "extractIds 从 Iterable/Map 取 ID");

        // 3. RecipeProbe：容器配方摘要
        RecipeProbe.Result recipes = RecipeProbe.read(new FakeRecipeContainer(), false,
                FakeRecipeContainer.class.getName());
        eq(2, recipes.entries.size(), "容器里抽出 2 条配方");
        boolean hasLogs = recipes.entries.stream()
                .anyMatch(e -> e.ingredients.contains("#minecraft:logs"));
        check(hasLogs, "标签型原料被保留为带 # 的 ID");
        check(!recipes.trustedIds, "本地容器兜底的 trustedIds=false");
        eq("test", recipes.entries.get(0).group, "group 由 getGroup 提取");
        check(!recipes.diagnostics.isEmpty(), "配方诊断非空");
        check(RecipeProbe.resolveHolder(new String[]{FakeRecipeContainer.class.getName()}) == null,
                "resolveHolder 无客户端入口时返回 null 而非伪造容器");

        // 4. TagProbe：标签 ID -> 成员
        TagProbe.Result tags = TagProbe.enumerate(
                new String[]{FakeHolders.class.getName()},
                new String[0],
                new String[]{"ITEM", "BLOCK"},
                new String[]{"getTags", "tags"});
        // 假持有类只暴露注册表，不暴露标签容器；此处断言"不伪造标签"
        check(tags.tagsByKind.isEmpty() || tags.tagsByKind.values().stream().allMatch(Map::isEmpty),
                "无标签容器时 TagProbe 不伪造标签");
        check(!tags.diagnostics.isEmpty(), "TagProbe 诊断非空");
        Map<String, List<String>> direct = invokeParseTags();
        check(direct.containsKey("#minecraft:logs"), "parseTags 生成带 # 的标签 ID");
        eq(2, direct.getOrDefault("#minecraft:logs", List.of()).size(), "标签成员数正确");

        // 5. 清空后诊断归零
        ReflectNames.clear();
        eq(0, ReflectNames.diagnose().get("resolvedClasses"), "clear 后类缓存归零");

        System.out.println("passed=" + passed + " failed=" + failures.size());
        if (!failures.isEmpty()) {
            System.err.println("失败项: " + failures);
            System.exit(1);
        }
        System.out.println("ProbeSelfTest PASS");
    }

    /** 通过公开入口间接验证 TagProbe 的 Map 解析：构造一个只有 getTags 的持有者。 */
    private static Map<String, List<String>> invokeParseTags() {
        // TagProbe.enumerate 的 holderCandidates 指向本假类，静态字段 ITEM 是 FakeTagRegistry；
        // tagsFrom 会对 ITEM 调 getTags() 得到标签 Map。
        TagProbe.Result r = TagProbe.enumerate(
                new String[]{TagOnlyHolder.class.getName()},
                new String[0],
                new String[]{"ITEM"},
                new String[]{"getTags"});
        return r.tagsByKind.getOrDefault("item", Map.of());
    }

    public static final class TagOnlyHolder {
        public static final FakeTagRegistry ITEM = new FakeTagRegistry();
    }
}
