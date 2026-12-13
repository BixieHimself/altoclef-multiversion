package adris.altoclef.universal.facade;

import java.util.List;
import java.util.Objects;

/**
 * 门面自建 DTO：壳与分片之间唯一允许跨 ClassLoader 传递的数据形态。
 *
 * 设计约束（不可破坏）：
 *  - 本文件只允许 import java.*；不得出现 net.minecraft / baritone / fabricmc / spongepowered。
 *  - 全部为不可变值对象 + 基本类型/String/List，保证分片与壳即使由不同 ClassLoader 加载，
 *    也只交换「数据」而不交换「游戏对象引用」。MC/Baritone 对象一律留在分片内，由分片按
 *    DTO 里的坐标/标识符自行翻译（BlockPosVer / ItemVer / versionedfields 的活留在分片）。
 *  - DTO 不放 MC 语义的 NBT、CompoundTag、Identifier 实例：用 String（形如 "minecraft:stone"）
 *    传递，避免壳需要 mapping。
 */
public final class FacadeTypes {

    private FacadeTypes() {
    }

    /** 方块坐标。对应核心里 BlockPosVer / BlockPosHelper 的「整数三元组」语义。 */
    public record Pos(int x, int y, int z) {
        public Pos offset(int dx, int dy, int dz) {
            return new Pos(x + dx, y + dy, z + dz);
        }

        public double squaredDistanceTo(Pos other) {
            double dx = x - other.x;
            double dy = y - other.y;
            double dz = z - other.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    /** 轴对齐包围盒，对应 BoxVer。核心只用它做包含/相交判断，不跨层传 MC Box。 */
    public record Box(Pos min, Pos max) {
        public boolean contains(Pos p) {
            return p.x() >= min.x() && p.x() <= max.x()
                    && p.y() >= min.y() && p.y() <= max.y()
                    && p.z() >= min.z() && p.z() <= max.z();
        }
    }

    /** 方块引用：注册名 + 可选状态属性（如 "facing=north,waterlogged=false"）。 */
    public record BlockRef(String id, String properties) {
        public BlockRef(String id) {
            this(id, "");
        }

        public BlockRef {
            Objects.requireNonNull(id, "BlockRef.id");
            properties = properties == null ? "" : properties;
        }
    }

    /** 物品引用：注册名 + 数量 + 可选组件串（26.x 的 DataComponent 由分片翻译）。 */
    public record ItemRef(String id, int count, String components) {
        public ItemRef(String id) {
            this(id, 1, "");
        }

        public ItemRef(String id, int count) {
            this(id, count, "");
        }

        public ItemRef {
            Objects.requireNonNull(id, "ItemRef.id");
            if (count < 0) {
                throw new IllegalArgumentException("ItemRef.count 不能为负: " + count);
            }
            components = components == null ? "" : components;
        }
    }

    /** 槽位快照：核心只关心「哪一格、是什么、多少」，不关心 MC Slot 类。 */
    public record SlotRef(int index, ItemRef stack, boolean armor, boolean offhand) {
        public SlotRef(int index, ItemRef stack) {
            this(index, stack, false, false);
        }

        public boolean isEmpty() {
            return stack == null || stack.count() == 0;
        }
    }

    /** 容器快照：用于 StorageHelper 的「开箱/关箱/取物」判定，screen 用稳定字符串标识。 */
    public record ContainerView(String screenId, int size, List<SlotRef> slots, SlotRef cursor) {
        public ContainerView {
            slots = slots == null ? List.of() : List.copyOf(slots);
        }

        public ItemRef stackAt(int index) {
            for (SlotRef s : slots) {
                if (s.index() == index) {
                    return s.stack();
                }
            }
            return null;
        }
    }

    /**
     * 寻路目标描述。核心里 GoalRunAway / GoalBlock / GoalXZ / GoalYLevel / GoalNear /
     * GoalGetToBlock / GoalBreakBlock 等统一压成 kind + 参数，分片再 new 对应 Baritone Goal。
     * kind 取值（分片必须识别，未知 kind 抛清晰错误）：
     *   block / near / xz / y / away / get_to_block / break / mine / explore / custom
     */
    public record GoalSpec(String kind, Pos pos, double radius, double maintainDistance, String tag) {
        public static GoalSpec block(Pos p) {
            return new GoalSpec("block", p, 0, 0, "");
        }

        public static GoalSpec near(Pos p, double radius) {
            return new GoalSpec("near", p, radius, 0, "");
        }

        public static GoalSpec xz(int x, int z) {
            return new GoalSpec("xz", new Pos(x, 0, z), 0, 0, "");
        }

        public static GoalSpec yLevel(int y) {
            return new GoalSpec("y", new Pos(0, y, 0), 0, 0, "");
        }

        public static GoalSpec away(Pos p, double maintainDistance) {
            return new GoalSpec("away", p, 0, maintainDistance, "");
        }

        public static GoalSpec getToBlock(Pos p) {
            return new GoalSpec("get_to_block", p, 0, 0, "");
        }

        public static GoalSpec breakBlock(Pos p) {
            return new GoalSpec("break", p, 0, 0, "");
        }

        public static GoalSpec mine(String blockTag) {
            return new GoalSpec("mine", null, 0, 0, blockTag);
        }

        public static GoalSpec explore(String chunkTag) {
            return new GoalSpec("explore", null, 0, 0, chunkTag);
        }

        public GoalSpec {
            Objects.requireNonNull(kind, "GoalSpec.kind");
            tag = tag == null ? "" : tag;
        }
    }

    /** 建造请求：对应 BuilderProcess.build(name, schematic, target) 与 clearArea(from,to)。 */
    public record BuildSpec(String name, List<Pos> blocks, Pos origin, Pos from, Pos to) {
        public static BuildSpec blocks(String name, Pos origin, List<Pos> blocks) {
            return new BuildSpec(name, List.copyOf(blocks), origin, null, null);
        }

        public static BuildSpec clear(Pos from, Pos to) {
            return new BuildSpec("clear", List.of(), null, from, to);
        }

        public BuildSpec {
            blocks = blocks == null ? List.of() : List.copyOf(blocks);
        }

        public boolean isClearArea() {
            return "clear".equals(name);
        }
    }

    /** 玩家状态快照：AltoClef 每 tick 读的那些字段，全部降级为值。 */
    public record PlayerState(Pos blockPos, double x, double y, double z, float yaw, float pitch,
                              float health, float maxAir, int air, boolean onGround, boolean inWater,
                              boolean inLava, boolean onFire, boolean blocking, Vec3 velocity) {
        public record Vec3(double x, double y, double z) {
        }
    }

    /** 世界查询返回：方块 + 是否可交互/可破坏，供 Destroy/Place 任务判定。 */
    public record BlockView(Pos pos, BlockRef block, int lightLevel, boolean replaces) {
    }

    /** 文本：分片负责把 MC Text / Baritone 日志转成纯串 + 颜色标记，壳不认 Text 类。 */
    public record TextLine(String plain, String styled) {
        public static TextLine of(String plain) {
            return new TextLine(plain, plain);
        }
    }

    /**
     * 客户端注册表里的一个物品条目。id 为命名空间 ID（"minecraft:iron_pickaxe"），
     * translationKey / components 由分片从 Item / DataComponentMap 翻译，壳不认 MC 类型。
     * 组件类型 ID 走 RegistrySnapshotApi.RegistrySnapshot.componentTypeIds()，不在这里硬编码。
     */
    public record ItemInfo(String id, String translationKey, int maxStack, List<String> componentIds) {
        public ItemInfo(String id) {
            this(id, "", 64, List.of());
        }

        public ItemInfo {
            Objects.requireNonNull(id, "ItemInfo.id");
            componentIds = componentIds == null ? List.of() : List.copyOf(componentIds);
            translationKey = translationKey == null ? "" : translationKey;
        }
    }

    /** 客户端注册表里的一个方块条目：id + 状态属性名（不含取值），状态全量见 blockStates(id)。 */
    public record BlockInfo(String id, String translationKey, List<String> stateProperties,
                            boolean hasBlockEntity) {
        public BlockInfo(String id) {
            this(id, "", List.of(), false);
        }

        public BlockInfo {
            Objects.requireNonNull(id, "BlockInfo.id");
            stateProperties = stateProperties == null ? List.of() : List.copyOf(stateProperties);
            translationKey = translationKey == null ? "" : translationKey;
        }
    }

    /**
     * 一条配方视图。1.21.2+ 的 vanilla 包不含配方 ID（服务端专有），此时 id 必须为 null，
     * 调用方一律用 {@link #idOrNull()} 取值并容忍 null；只有 FABRIC_SYNC 与 1.21.1 的
     * VANILLA_BOOK 才有可信 ID。ingredientIds 中 "#minecraft:logs" 表示标签，否则为单品 ID；
     * 解析不出的成分进 unresolvedIngredients，不丢包。
     */
    public record RecipeEntry(String id, Integer networkRecipeId, String type,
                              List<String> ingredientIds, String outputId, int outputCount,
                              String displayName, List<String> unresolvedIngredients) {
        public RecipeEntry(String outputId, int outputCount, List<String> ingredientIds) {
            this(null, null, "crafting", ingredientIds, outputId, outputCount, "", List.of());
        }

        public RecipeEntry {
            ingredientIds = ingredientIds == null ? List.of() : List.copyOf(ingredientIds);
            unresolvedIngredients = unresolvedIngredients == null ? List.of()
                    : List.copyOf(unresolvedIngredients);
            displayName = displayName == null ? "" : displayName;
            if (outputCount < 0) {
                throw new IllegalArgumentException("RecipeEntry.outputCount 不能为负: " + outputCount);
            }
        }

        /** 显式可空语义：配方 ID 不可得时返回 null，绝不返回伪造 ID 或空串。 */
        public String idOrNull() {
            return id;
        }

        /** 是否有可信配方 ID（可用于按 ID 请求服务端转移）。 */
        public boolean hasId() {
            return id != null && !id.isEmpty();
        }

        /** 产物 ID 未知（服务端专有物品、纯展示条目）时允许为 null。 */
        public String outputOrNull() {
            return outputId;
        }
    }

    /**
     * 服务器下发数据的统一不可变快照，ServerDataListenerApi / RecipeSnapshotApi 的共同载荷。
     * generation 每次整表原子替换 +1，断线与解码失败不变；source 决定 recipes 里 id 是否可信。
     * tags 的 key 为 registry 种类（"block"/"item"/"fluid"/"entity_type"），value 的 key 带 "#" 前缀。
     * serverItemIds / itemFallback 只能由服务端自定义 payload 填充（注册表同步不含 block/item）。
     */
    public record ServerDataSnapshot(long generation, RecipeSnapshotApi.RecipeSource source,
                                     List<RecipeEntry> recipes,
                                     java.util.Map<String, java.util.Map<String, List<String>>> tags,
                                     java.util.Set<String> serverItemIds,
                                     java.util.Map<String, String> itemFallback,
                                     boolean jeiPresent, boolean cheatGranted) {
        public ServerDataSnapshot {
            recipes = recipes == null ? List.of() : List.copyOf(recipes);
            tags = tags == null ? java.util.Map.of() : java.util.Map.copyOf(tags);
            serverItemIds = serverItemIds == null ? java.util.Set.of() : java.util.Set.copyOf(serverItemIds);
            itemFallback = itemFallback == null ? java.util.Map.of() : java.util.Map.copyOf(itemFallback);
            source = source == null ? RecipeSnapshotApi.RecipeSource.NONE : source;
        }

        public static ServerDataSnapshot empty() {
            return new ServerDataSnapshot(0L, RecipeSnapshotApi.RecipeSource.NONE, List.of(),
                    java.util.Map.of(), java.util.Set.of(), java.util.Map.of(), false, false);
        }

        public List<RecipeEntry> recipesFor(String outputItemId) {
            if (outputItemId == null) {
                return List.of();
            }
            List<RecipeEntry> out = new java.util.ArrayList<>();
            for (RecipeEntry r : recipes) {
                if (outputItemId.equals(r.outputId())) {
                    out.add(r);
                }
            }
            return List.copyOf(out);
        }
    }
}
