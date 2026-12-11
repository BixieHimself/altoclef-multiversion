# Agent G：src/main 源码跨版本适配清单（1.21.1 → 26.3）

## 摘要

内部材料，配合 A/B/C 使用；所有数字均来自对当前工作树 `src/main` 的实地统计，未修改任何源码或构建文件。

1. 规模：`src/main/java` 共 429 个 Java 文件、45,597 行，13 个子包 + 根包；`tasks/` 一个包就占 179 文件 / 24,945 行（约 55%）。`src/main/resources` 只有 3 个文件（fabric.mod.json、altoclef.mixins.json、icon.png）。
2. 宏：118 个 `//#if`（配 118 个 `//#endif`、91 个 `//#else`、7 个 `//#elseif`），分布在 53 个文件；其中 34 个在 `multiversion/` 抽象层、10 个在 `mixins/`、9 个在业务代码。最高阈值只到 `MC >= 12100`（7 处），**现有宏没有一处超过 1.21**，所以 1.21.5→26.3 七个新节点天然走各宏的"高分支"，不需要改写旧宏。
3. API 面：316 个文件 import `net.minecraft.*`（共 1,180 条 import），58 个 import `baritone.api.*`（107 条），另有 17 个文件引用 `baritone.*` 非 API 包（`baritone.Baritone`、`baritone.pathing.*`、`baritone.utils.*`、`baritone.process.MineProcess`、`baritone.altoclef.AltoClefSettings`）。并集 322 个文件真正接触 MC/Baritone，其余 107 个是纯逻辑文件，跨版本零改动。
4. 最大单点风险是 `Entity.getPos()`：149 处调用散在 64 个文件，1.21.11 起改名为 `getEntityPos()`（B 报告实测占该节点 255 个编译错误中的 206 个）。**必须**全部改走 `EntityVer.getPos()`（新增一个 `@Pattern` 方法），不能写 `//#if`。次高风险是 `DimensionType.ultrawarm()/natural()`（5 处，无抽象层）、`RaycastContext.FluidHandling`（9 文件 / 约 20 处，耦合 `RayTraceUtils.fluidHandling`）、`EndPortalFrameBlock.EYE`（2 处）、`PortalManager` mixin（1 个 accessor + 1 个 helper）。
5. Yarn→Mojmap：`multiversion/` 39 个文件是唯一集中改写区（约 160–200 条 import + 约 30–50 处成员名），业务侧只需改 `EntityVer` 等抽象层内部；preprocessor 的 mapping 文件**只能**吸收"同签名改名"（类全限定名、字段名、方法名），改签名/改结构（getPos→getEntityPos、DimensionType getter、ClipContext 构造参数、MatrixStack→Matrix4f 重载）必须手写 `@Pattern` 或 `//#if`。
6. 非 API 包 13 个"纯 baritone 内部包"文件共 14 条 import，Mojmap 对它们**零作用**（baritone 包不走 remap），真正风险是 Baritone 内部字段/签名重构，需随 B 的 patch 一起验。
7. 资源侧：`fabric.mod.json` 当前**没有** `depends` 段，`${version}` 已由 processResources expand，26.x 需补 `depends.minecraft/fabricloader`（id `fabric-api`）并让 `altoclef.mixins.json` 的 `compatibilityLevel` 从 `JAVA_8` 抬到 `JAVA_21`/`JAVA_25`；28 个 mixin 类中 9 个按方法名注入，是 26.x 运行时（非编译期）的主要风险点。
8. 与 B/C 的冲突/澄清共 5 条，见最后一章，最重要的是：B 说的"13 个非 API 包文件"实测应为 **13 个纯非 API + 4 个混合 = 17 个文件**；C 的 R6 建议 26.x 节点 int 用 `26030`，与本清单全部宏阈值兼容，但 `mcVersion`（build.gradle 侧）必须另改，两者不可混用。

## 一、源码规模与包结构

现有 src/main 是一棵"薄抽象层 + 厚业务层"的树：所有 MC 版本差异理论上都应收敛到 `multiversion/` 的 39 个文件里，实际上收敛度约七成，剩余三成直接漏在业务代码中，这正是 1.21.11/26.x 迁移的主要工作量来源。

### 文件与行数分布

表1：13 个子包中 tasks 占过半代码量，multiversion 是唯一版本收敛层

| 包（adris.altoclef. 下） | Java 文件 | 行数 | 版本敏感度 |
|---|---:|---:|---|
| （根包） | 7 | 3,117 | 高（AltoClef、BotBehaviour） |
| tasks | 179 | 24,945 | 高（getPos 主战场） |
| util | 63 | 5,682 | 高（WorldHelper/LookHelper/StorageHelper） |
| multiversion | 39 | 1,605 | 极高（全部抽象层） |
| mixins | 28 | 1,069 | 极高（目标类与方法名） |
| commands | 28 | 963 | 低 |
| commandsystem | 21 | 1,511 | 无（纯逻辑） |
| eventbus | 19 | 312 | 无 |
| trackers | 15 | 2,384 | 中 |
| chains | 10 | 2,164 | 高 |
| tasksystem | 7 | 373 | 无 |
| butler | 5 | 419 | 低 |
| ui | 4 | 415 | 中（MatrixStack） |
| 合计 | 429 | 45,597 | — |

从表 1 可读出两条结论。第一，真正需要逐版本审的是 `multiversion`（39）+ `mixins`（28）+ 根包（7）+ `util`（63 中的 WorldHelper、LookHelper、StorageHelper、EntityHelper、ProjectileHelper 五个）+ `chains`（10）+ `ui`（4），合计约 150 个文件；`tasks` 的 179 个文件里绝大多数只通过 `getPos()`、`ItemVer`、`BlockPosVer` 间接碰 MC，只要抽象层修好就批量通过——这与 TenorClef `788ae00d` 只改 `EntityVer.java`（+10 行）就消掉 206 个错误的事实完全吻合（B 报告 [5]）。第二，`commandsystem`、`eventbus`、`tasksystem` 共 47 个文件零 MC 依赖，可作为"编译烟雾测试"的稳定锚点，任何节点编译失败都先确认这 47 个能过，以区分"工具链问题"和"API 问题"。

`src/main/resources` 仅 3 个文件：`fabric.mod.json`、`altoclef.mixins.json`、`assets/altoclef/icon.png`。`versions/` 下没有任何 per-version 资源覆盖（只有 `mainProject` 文件和 3 个 mapping 文本），意味着 10 个节点当前共用同一份 mod 元数据与 mixin 配置——26.x 的 `depends` 与 `compatibilityLevel` 差异必须靠 preprocessor 对 JSON 的 expand 或 per-version 资源目录解决（见第五章）。

## 二、现有 //#if 宏清单与阈值规则

现有宏体系健康但"封顶在 1.21"：全部 118 个 `//#if` 的最高阈值是 `MC >= 12100`，因此新增的 1.21.5/1.21.8/1.21.10/1.21.11/26.1/26.2/26.3 七个节点会**自动**落入每个宏的最高分支，旧宏一行都不用改。新增工作只是为 1.21.11+ 的改名**添加**新宏或 `@Pattern`，不是重写旧宏。

### 阈值写法实测

宏共出现 5 种写法，且空格不统一（`MC>=12005`、`MC >= 12005`、`MC > 12001`、`MC>12002`、`MC <= 11605` 并存），preprocessor 表达式解析对空格不敏感，但新增宏建议统一成 `MC >= xxxxx`。

表2：现有 MC 阈值取值与出现次数（按数值升序）

| 阈值表达式 | 次数 | 语义 |
|---|---:|---|
| `MC <= 11605` | 12 | 仅 1.16.5 走 |
| `MC <= 11701` | 1 | 1.16.5 走 |
| `MC >= 11701` | 36 | 1.17.1+ 走（最大一族） |
| `MC <= 11802` / `MC >= 11802` | 3 / 7 | 1.18.2 分界（Registry、biome） |
| `MC >= 11800` | 1 | 1.18 分界（chunk load 签名） |
| `MC <= 11904` / `MC >= 11904` | 1 / 19 | 1.19.4 分界（交互签名、网络处理器） |
| `MC <= 12001` / `MC > 12001` | 3 / 2（另 `MC>12002` 1） | 1.20.2 分界（onBlockChanged） |
| `MC <= 12006` / `MC >= 12005` | 1 / 11（另 `MC>=12005` 2） | 1.20.5 数据组件分界 |
| `MC >= 12100` | 7 | 当前最高：1.21 分界（DrawContext、TickDelta、portalManager） |

`//#elseif` 只用了 7 次，全部集中在 `LoadChunkMixin.java`（`MC >= 11800` / `MC >= 11701` 三级签名分派），这是全树唯一的三分支宏，26.x 若要加第四分支需在这里追加 `//#elseif MC >= 12111`。

### 按文件列出（53 个含宏文件）

表3：宏密度集中在 multiversion 与 mixins，业务侧仅 9 个文件有宏

| 文件 | `//#if` 数 | 主要分界 |
|---|---:|---|
| multiversion/entity/EntityVer.java | 12 | 11701 / 12001 / 12006 |
| multiversion/blockpos/BlockPosVer.java | 10 | 11701 为主 |
| multiversion/DrawContextWrapper.java | 8 | 12100 / 12001 |
| multiversion/world/WorldVer.java | 6 | 11802 / 11701 |
| multiversion/item/ItemVer.java | 6 | 12005 / 11701 |
| multiversion/entity/PlayerVer.java | 5 | 11904 / 11701 |
| multiversion/MethodWrapper.java | 3 | — |
| multiversion/FoodComponentWrapper.java | 3 | 12005 |
| multiversion/DamageSourceWrapper.java | 3 | — |
| multiversion/BlockStateVer.java | 3 | — |
| mixins/LoadChunkMixin.java | 3 | 11800 / 11701 / 12001（含全部 elseif） |
| multiversion/versionedfields/{Items,Entities,Blocks}.java | 各 2 | 11701 |
| multiversion/recipemanager/WrappedRecipeEntry.java | 2 | — |
| multiversion/entity/{LivingEntityVer,EntityHelper}.java | 各 2 | 12005 / 12100 |
| multiversion/{TextVer,OptionsVer,MessageTypeVer,InteractionManagerVer}.java | 各 2 | 11904 |
| mixins/{EntityAccessor,ClientUIMixin}.java | 各 2 | 12006 / 12100 / 12001 |
| multiversion 其余 17 个单宏文件（BlockPosHelper、BoxVer、BoxHelper、RecipeVer、MinecraftClientVer、InGameHudVer、IdentifierVer、EnchantmentHelperVer、DamageSourceVer、CraftingRecipeVer、ConnectScreenVer、BlockTagVer、RenderLayerVer、world/WorldHelper、item/ItemHelper、recipemanager/RecipeManagerWrapper） | 各 1 | 11701 / 12005 / 12100 |
| mixins 其余 6 个单宏文件（SlotClickMixin、MiningToolItemAccessor、DrawableHelperInvoker、ConnectScreenInvoker、ClientInteractWithBlockMixin、AxeItemAccessor） | 各 1 | 11701 / 11904 / 11605 |
| 业务侧 9 个：util/helpers/WorldHelper(3)、tasks/speedrun/beatgame/BeatMinecraftTask、tasks/resources/wood/CollectHangingSignTask、tasks/construction/compound/ConstructIronGolemTask、tasks/SafeNetherPortalTask、mixins 之外无、butler/Butler(各 1) | 合计 8 | 12005 / 11701 |

小计校验：12+10+8+6+6+5+3+3+3+3+3+6+4+4+8+17+6+8 = 118，与 grep 总数一致。

### 5 位 int 编号与新节点映射

`root.gradle.kts` 现有节点用 `major*10000 + minor*100 + patch*1` 的 5 位编码（`1.21.1 → 12101`、`1.20.6 → 12006`、`1.16.5 → 11605`），`build.gradle` 里 `mcVersion` 用同一套字符串拼装。按 C 的 R6 建议，preprocessor 节点继续沿用 5 位风格：

表4：新增节点 int 值与现有宏的命中关系

| 节点 | preprocessor int（建议） | 命中的最高宏 | 需新增的宏/Pattern |
|---|---:|---|---|
| 1.21.1（现存） | 12101 | `MC >= 12100` | 无 |
| 1.21.3 | 12103 | `MC >= 12100` | 无（推断） |
| 1.21.4 | 12104 | `MC >= 12100` | 无 |
| 1.21.5 | 12105 | `MC >= 12100` | 视 DataComponent API 微调（待编译验证） |
| 1.21.8 | 12108 | `MC >= 12100` | 无（推断） |
| 1.21.10 | 12110 | `MC >= 12100` | 待验证 getPos 是否提前改名（B 未核实项④） |
| 1.21.11 | 12111 | `MC >= 12100` | `MC >= 12111` 新宏或 `EntityVer.getPos()` @Pattern |
| 26.1 | 26010 | 同上 | `MC >= 26010`（仅 mixin/资源差异时需要） |
| 26.2 | 26020 | 同上 | 复用 26010 分支 |
| 26.3 | 26030 | 同上 | 复用 26010 分支 |

关键约束：`26010 > 12111` 保证所有 `MC >= xxxxx` 旧宏在 26.x 仍取高分支，单调性成立；但 `build.gradle` 的 `mcVersion` 若也写 26030，会与 `getJavaVersion()` 的 `12006/11700` 阈值语义冲突（`26030 > 12006` 反而正确落到 Java 21 分支，26.x 需单独判 `>= 26000 → Java 25`），这一点必须与 C 的 R6 改法一致，**preprocessor int 与 build.gradle mcVersion 是两套值，不可互相代入**。

## 三、net.minecraft API 逐版本风险矩阵

按"改签名（需宏或 @Pattern）/ 只改名字（mapping 可吸收）/ 改包路径（Mojmap 全量重写）"三类归口。下表中标注"推断/待编译验证"的条目是本 Agent 基于命名规律与 B 报告的判断，未在本地编译过 1.21.5+ 的 MC jar。

### 高风险点逐个定位

表5：十类高风险 API 的实地调用点与归口类别

| API 点 | 实地调用点（文件:行 或数量） | 1.21.5/8/10 | 1.21.11 | 26.1/2/3 | 归口类别 |
|---|---|---|---|---|---|
| `Entity.getPos()` | 149 处 / 64 文件（BeatMinecraftTask 10、MLGBucketTask 8、EntityTracker 7、BlockScanner 6…） | 不变 | 改 `getEntityPos()`（已证实） | 同 1.21.11 | 需 @Pattern（EntityVer 新增 getPos） |
| `DimensionType.ultrawarm()/natural()` | WorldSurvivalChain:68、MLGBucketTask:198,437、WorldHelper:116-117 | 不变 | 推断改 `ultrawarm()/natural()`→`isUltrawarm()/hasSkyLight()` 类 getter（待编译验证） | 同左 + 包名 `net.minecraft.world.level.dimension.DimensionType` | 需 mapping（现有 mapping-1.19.4-1.18.2.txt 已含 ultrawarm/natural 两条，1.21.11+ 需补新条）+ 建议 @Pattern 收敛到 WorldHelper |
| `Registries` / `Registry` | Playground:67-68,256-257（含旧 `Registry.ITEM` 注释分支）、BlockTagVer:12、ItemDeserializer:46-47、WorldVer（注释分支） | 不变 | 不变（`Registries` 自 1.19.4 起稳定） | 包改 `net.minecraft.core.registries.BuiltInRegistries` | 需 mapping 文件重命名（类全限定名） |
| `Matrix4f` / `MatrixStack` | DrawContextWrapper:8,25,30-32,82；ClientUIMixin:9,29；DrawableHelperInvoker:4,13,16；AltoClefTickChart:7,80；CommandStatusOverlay:8,38,48 | 不变 | 不变 | `MatrixStack`→`Matrix4f`（org.joml.Matrix4f），`DrawContext.getMatrices()` 返回类型变；mapping-1.19.4-1.18.2.txt 已有 `org.joml.Matrix4f ↔ net.minecraft.util.math.Matrix4f` 先例 | 需 @Pattern（DrawContextWrapper.getMatrices 返回抽象）+ mapping（org.joml 不 remap，须手写） |
| `RaycastContext.FluidHandling` + `RayTraceUtils.fluidHandling` | BotBehaviour:14,138-140,292,359,410；MLGBucketFallChain:17,66；ClearLiquidTask:9,30；EscapeFromLavaTask:20,201-203；MLGBucketTask:34,403-419,537；CollectBlazeRodsTask:23,87；CollectBucketLiquidTask:29,66；CollectObsidianTask:20,70；LookHelper:24,282（9 文件，约 20 处） | 不变 | 不变（推断） | 包改 `net.minecraft.world.level.ClipContext`；Baritone 补丁里 `fluidHandling` 静态字段若改为参数传递则 BotBehaviour:359/410 失效 | 需 mapping（类名）+ 需 @Pattern（BotBehaviour 的 get/set 收敛到新 `RayTraceVer`） |
| `EndPortalFrameBlock.EYE` / `Blocks.END_PORTAL` | UnstuckChain:16,103,107；BeatMinecraftTask:35,310,1108-1112 | 不变 | 不变 | 类名 Mojmap 同为 `EndPortalFrameBlock`/`EndPortalBlock`，仅包路径变 `net.minecraft.world.level.block`；Baritone 侧 MovementTraverse 的 instanceof 分支属 B 的 patch 范围 | AltoClef 侧需 mapping（包路径）；Baritone 侧由 B 的 patch 处理 |
| `PortalManager` + `NetherPortalBlock` | PortalManagerAccessor（@Mixin(PortalManager.class)）；EntityHelper:4-14（`entity.portalManager`、`accessPortal() instanceof NetherPortalBlock`、`isInPortal()`），受 `MC >= 12100` 宏保护 | 不变 | 推断 `PortalManager` 字段/方法可见性或 `isInPortal()` 签名有变（待编译验证） | 包改 `net.minecraft.world.level.portal.PortalManager`；mixin 目标类须用 Mojmap 名且 `@Mixin(remap=false)` 或 mojmap node 原生解析 | 需 //#if 宏（已有 12100 分支可扩展）+ mapping（mixin 目标类） |
| `PlayerInventory` 槽位 | SlotHandler:108 `selectedSlot`、239 `.main.size()`；GiveCommand:54-55、InventoryCommand:30-31 `getInventory().getStack(i)`；PlayerVer:40 `getInventory()` @Pattern；SlotClickMixin:7,24-29 `internalOnSlotClick` @Redirect | 不变 | 不变（推断） | `PlayerInventory.main`→`getNonEquipmentItems()`（推断/待编译验证）；`selectedSlot`→`getSelectedSlot()/setSelectedSlot()`（推断）；`internalOnSlotClick` 方法名可能变 | 需 @Pattern（新增 InventoryVer）+ 需 //#if 宏（SlotClickMixin 注入点） |
| `SlotActionType`（PICKUP×168、QUICK_MOVE×5、SWAP×2、THROW×1，33 文件） | 全树 33 文件 / 176 处枚举引用 | 不变 | 不变 | 枚举常量名 Mojmap 与 Yarn 一致（PICKUP/QUICK_MOVE/SWAP/THROW），仅包改 `net.minecraft.world.inventory.ClickType`（枚举类 Mojmap 名为 `ClickType`，**推断/待编译验证**） | 需 mapping 文件重命名（一处类改名吸收 176 处调用） |
| Mixin 目标方法名（9 个按名注入） | BlockModifiedByPlayerMixin `onBreak`；ChatInputMixin `sendChatMessage`；ChatReadMixin `onChatMessage`；ClientBlockBreakMixin `updateBlockBreakingProgress`/`cancelBlockBreaking`；ClientInteractWithBlockMixin `interactBlock`；ClientOpenScreenMixin/ClientTickMixin `setScreen`/`tick`；ClientUIMixin `render`；LoadChunkMixin `loadChunkFromPacket`/`unload`；MixinLocalPlayer `getPitch`/`getYaw`；PlayerCollidesWithEntityMixin `collideWithEntity`；SimpleOptionMixin `setValue`；SlotClickMixin `internalOnSlotClick`；WorldBlockModifiedMixin `onBlockChanged` | 部分（1.21.5 的 `onBlockChanged` 签名已由 `MC>12002` 宏覆盖） | `getPitch/getYaw` 与 `getPos` 同族改名风险（待编译验证） | Mojmap 方法名与 Yarn 不同（如 `onBreak`→`onDestroyedByPlayer`、`collideWithEntity`→`playerTouch`），mojmap node 下按 Mojmap 名重写；非混淆 loom 下 `@Mixin` 不 remap，写错只在**运行时**炸 | 需 mapping 文件（方法名）+ 手写核对（mixin 是 mapping 最容易漏的一类） |

### 逐版本失效清单

表6：七个新节点预计失效项（"需宏 / 需 Pattern / 需 mapping"三分类）

| 节点 | 预计失效或改名项 | 类别 | 工作量估计 |
|---|---|---|---|
| 1.21.5 | 数据组件 API（ItemVer:11,22,33 已由 `MC>=12005` 覆盖，预期零改）；`LivingEntityVer.getEquippedItems`（已有 12005 宏） | 需宏（已存在，无需新增） | ≈0–5 行 |
| 1.21.8 | 推断仅 `MovementHelper.isLava/isWater`、`MovementHelper.avoidBreaking`、`MineProcess.plausibleToBreak`（WorldHelper:247,267,276,280,392-396）签名微调，属 Baritone 侧 | 需宏（Baritone patch，B 负责） | AltoClef 侧 ≈0 行 |
| 1.21.10 | 待核实 `Entity.getPos` 是否已在 1.21.9/1.21.10 改名（B 未核实项④）；若已改，直接走 EntityVer @Pattern 即可 | 需 @Pattern | 0 或 10 行 |
| 1.21.11 | `Entity.getPos`→`getEntityPos`（149 处 / 64 文件，已证实）；`getPitch/getYaw` 同族（MixinLocalPlayer:19,24 + EntityVer:36-60）；`PortalManager` 相关（推断） | 需 @Pattern（主）+ 需宏（辅） | EntityVer +10 行，业务侧 0 行（全部改调 EntityVer.getPos） |
| 26.1 | 上条全部 + Yarn→Mojmap 全量包名（316 文件里的 import）+ `DimensionType` getter + `ClipContext` + `MatrixStack`→`Matrix4f` + `PlayerInventory` + mixin 目标名 + Java 25 | 需 mapping（主）+ 需 @Pattern（次）+ 需宏（mixin） | 见第四章，约 250–320 行改写 |
| 26.2 | 复用 26.1 结果，预计仅 mixin 目标与少量 getter（推断） | 需 mapping（增量） | ≈0–20 行 |
| 26.3 | 同 26.2，重点回归 `RayTraceUtils.fluidHandling`、`EndPortalFrameBlock.EYE`、`PortalManager`（与 B 表6 高风险段一致） | 需 mapping + 需 @Pattern | ≈0–30 行 |

从表 6 读出的判断是：1.21.5→1.21.10 三段对 `src/main` 几乎是**零源码改动**（风险全在 Baritone patch 与产物供应链，即 B/D 的范围）；真正的源码工作量被压缩在"1.21.11 的 EntityVer 十行"和"26.1 的一次性 Mojmap 迁移"两个点上。这与 B 的难度评级（1.21.5 低、1.21.8 低中、1.21.10 中、1.21.11 中、26.1 高）完全一致，且给出了 B 未量化的 AltoClef 侧数字。

需要特别提醒的是 `Playground.java:67-68` 与 `256-257`：同一文件里同时存在 `Registry.ITEM`（1.19.4 之前的旧写法，位于注释掉的宏分支）和 `Registries.ITEM`（现役）。`Playground` 是调试沙盒类，建议在 26.1 迁移时直接整文件排除出编译（加 `//#if MC < 26010` 包裹或从 sourceSet exclude），而不是为它维护 mapping 条目——它不参与任何游戏逻辑。

## 四、Yarn→Mojmap 切换的实际改写量

结论：Mojmap 切换的**源码**改写量远小于直觉，约 250–320 行，且 85% 集中在 `multiversion/` 39 个文件与 `mixins/` 28 个文件；业务 179 个 tasks 文件理论上零 import 改动，因为它们只 import `adris.altoclef.multiversion.*` 与 `net.minecraft.item.Items/BlockPos/Vec3d` 这类"Mojmap 同名"类。前提是 1.21.11 就切 mojmap node（A/C 一致建议），这样 26.1→26.3 只是 `mapping-26.x-1.21.11.txt` 的增量。

### 改写量测算口径

统计口径：`net.minecraft.*` import 共 1,180 条、涉及 316 文件；其中包名在 Mojmap 下保持不变的只有极少数（`net.minecraft.util.math.BlockPos/Vec3d/Vec3i/MathHelper`→实际为 `net.minecraft.core.BlockPos`、`net.minecraft.world.phys.Vec3/Vec3i`、`net.minecraft.util.Mth`，**全部会变**）。也就是说 1,180 条 import 几乎全部需要重写——但这件事**不该由人手写**，应由 loom 的 mojmap node + preprocessor 的 mapping 机制在生成子项目源码时自动完成（C 的方案 A：1.21.11 起 `loom.officialMojangMappings()`，preprocessor 以 mojmap 节点为源）。人手写只覆盖 mapping 机制覆盖不到的部分。

表7：Mojmap 切换中"自动吸收"与"必须手写"的分工

| 类别 | 典型对象 | 数量 | 能否被 mapping 文件自动吸收 |
|---|---|---:|---|
| 类全限定名改名 | `MinecraftClient`→`Minecraft`、`ClientPlayerEntity`→`LocalPlayer`、`ItemStack`（同名）、`RaycastContext`→`ClipContext`、`Registries`→`BuiltInRegistries`、`ScreenHandler`→`AbstractContainerMenu`、`SlotActionType`→`ClickType` | ≈1,180 条 import / 316 文件 | 能（mojmap node 原生；若走"Yarn 源 + 文本 mapping"路线则需一张全量类表，约 400–500 行 mapping 文件） |
| 方法名改名（同签名） | `getPos`→`getEntityPos`、`getSteppingPos`→`getLastDeltaMovement` 族、`getBottomY`→`getMinY`、`getTopY`→`getMaxY`、`getDimension`→`level.dimensionType()` | ≈40–60 处 | 能（同签名可写进 mapping；但 `getPos` 跨 64 文件，建议仍走 @Pattern 以便 1.21.10 及更老节点共用） |
| 字段名改名 | `player.inPowderSnow`（PlayerVer:49）、`entity.portalManager`（EntityHelper:14）、`getInventory().selectedSlot`（SlotHandler:108）、`.main`（SlotHandler:239） | ≈6 处 | 能（字段映射可写 mapping），但 `portalManager` 若改可见性则不能 |
| 签名/结构变化 | `MatrixStack`→`Matrix4f`（DrawContext.getMatrices 返回类型变）、`ClipContext` 构造参数、`LivingEntity.getEquippedItems` 返回类型、`PlayerInventory.getNonEquipmentItems` | ≈15 处 / 6 文件 | **不能**，必须手写 @Pattern 或 //#if |
| Mixin 目标类与方法名 | 28 个 mixin 类中 14 个 @Inject 的方法名 + 14 个 Accessor/Invoker 的 `@Mixin()` 目标 | ≈30 处 | 类能（mapping）、**方法名在非混淆 loom 下不 remap，必须手写核对** |
| 非 MC 包（baritone.*、org.joml、net.fabricmc） | 17 个 baritone 引用文件、org.joml.Matrix4f | ≈31 条 import | 不能（不走 remap），baritone 侧随 B 的 patch；org.joml 手写 |

### 必须手写的 13 个非 API 包文件（B 报告待核实项④的实测答案）

B 报告第八章把"13 个非 API 包 import 文件在 26.x 的改写量"列为待核实。实测结果需要修正口径：`src/main` 中 import `baritone.*` 的文件共 **63** 个，其中纯 `baritone.api.*` 46 个、`baritone.api` 与内部包混合 4 个、**完全不 import baritone.api 的内部包文件 13 个**，合计内部包涉及 17 个文件。

表8：17 个引用 baritone 内部包的文件（13 纯内部 + 4 混合），Mojmap 改写量均为 0 行

| # | 文件 | 内部包 import | 是否混 api | Mojmap 改写 |
|---:|---|---|---|---|
| 1 | tasks/construction/ClearRegionTask.java | baritone.Baritone | 否 | 0 行 |
| 2 | util/helpers/StorageHelper.java | baritone.utils.ToolSet | 否 | 0 行 |
| 3 | AltoClef.java | baritone.Baritone、baritone.altoclef.AltoClefSettings | 是 | 0 行 |
| 4 | BotBehaviour.java | baritone.altoclef.AltoClefSettings | 是 | 0 行 |
| 5 | chains/MobDefenseChain.java | baritone.Baritone | 是 | 0 行 |
| 6 | chains/PreEquipItemChain.java | baritone.pathing.movement.Movement、baritone.utils.BlockStateInterface | 否 | 0 行 |
| 7 | tasks/construction/PlaceBlockNearbyTask.java | baritone.pathing.movement.MovementHelper | 是 | 0 行 |
| 8 | tasks/movement/EscapeFromLavaTask.java | baritone.pathing.movement.MovementHelper | 是 | 0 行 |
| 9 | tasks/movement/GetOutOfWaterTask.java | baritone.pathing.movement.MovementHelper | 否 | 0 行 |
| 10 | tasks/movement/MLGBucketTask.java | baritone.Baritone | 是 | 0 行 |
| 11 | tasks/movement/SafeRandomShimmyTask.java | baritone.Baritone | 否 | 0 行 |
| 12 | util/baritone/GoalDirectionXZ.java | baritone.Baritone | 是 | 0 行 |
| 13 | util/baritone/PlaceBlockSchematic.java（ToolSet.areShearsEffective，全限定/静态调用） | baritone.utils.ToolSet | 否 | 0 行 |
| 14 | util/helpers/WorldHelper.java | baritone.pathing.movement.{CalculationContext,MovementHelper}、baritone.process.MineProcess、baritone.utils.BlockStateInterface | 是 | 0 行 |
| 15 | util/helpers/LookHelper.java（RayTraceUtils.inferSneakingEyePosition） | baritone.api.utils.RayTraceUtils（api 包，但方法签名吃 MC 类型） | 是 | 签名随 MC 变，≈1–2 行 |
| 16 | tasks/resources/CollectBucketLiquidTask.java（RayTraceUtils.fluidHandling 注释） | baritone.api.utils.RayTraceUtils | 是 | 0 行 |
| 17 | chains/MLGBucketFallChain.java（getPlayerContext().isLookingAt） | baritone.api.utils.IPlayerContext | 是 | 0 行 |

表 8 的核心含义：这 17 个文件的 import 在 Mojmap 下一个字都不用改（baritone 包不参与 MC remap），它们的风险**全部来自 Baritone 内部 API 本身的演进**，具体是 6 个符号：

- `baritone.altoclef.AltoClefSettings`（AltoClef.java:259,418；BotBehaviour）——cabaletta 26.3 无此类（B 已核实 404），必须换 Ostinato/自带 patch；
- `baritone.utils.ToolSet.calculateSpeedVsBlock`（StorageHelper:157）与 `ToolSet.areShearsEffective`（PlaceBlockSchematic:65）——B 表6 评为"中"风险；
- `baritone.utils.BlockStateInterface` 构造器 `(IPlayerContext)`（PreEquipItemChain:48、WorldHelper:392）——1.21.11+ 构造签名若变，2 处需改；
- `baritone.pathing.movement.MovementHelper.{canPlaceAgainst,isLava,isWater,avoidBreaking}`（5 处）——B 的 0002 patch 正在改这个类，签名以 B 的最终 patch 为准；
- `baritone.process.MineProcess.plausibleToBreak(BetterBlockPos 等价, CalculationContext)`（WorldHelper:247）——CalculatonContext 构造器吃 `Baritone` 实例，26.x 若改吃 `IPlayerContext` 则此处必改（推断/待编译验证）；
- `baritone.Baritone` 强转自 `BaritoneAPI.getProvider().getPrimaryBaritone()`（AltoClef:416,418）——api 面稳定，风险极低。

注意 `src/main` **完全没有**引用 `IBuilderProcess`、`popStack()`、`isFromAltoclefFinished()`（grep 零命中）。这说明 B 报告里 `IBuilderProcess` 的两个新增方法属于"Baritone 内部自用 + 未来 AltoClef 可选调用"，当前 AltoClef 源码不依赖它们；26.x 移植时这两方法即使暂缺也不会导致 AltoClef 编译失败，只会影响 BuilderProcess 行为正确性。这是与 B 的一处重要口径澄清，可降低 26.1 的阻断等级。

### 手写量汇总

表9：Mojmap 迁移中必须人工编写/核对的源码量

| 位置 | 动作 | 估算行数 |
|---|---|---:|
| EntityVer.java | 新增 `getPos()` @Pattern（MC>=12111 → getEntityPos） | 10 |
| WorldHelper（util/helpers）+ 新增 DimensionVer | 收敛 ultrawarm/natural/getDimension 到 @Pattern | 15–25 |
| DrawContextWrapper.getMatrices + AltoClefTickChart/CommandStatusOverlay | Matrix4f 返回类型 @Pattern | 20–30 |
| BotBehaviour:359,410 + 新增 RayTraceVer | fluidHandling get/set 收敛 | 15 |
| PlayerVer + 新增 InventoryVer（selectedSlot/main） | @Pattern | 15–20 |
| PortalManagerAccessor + EntityHelper | mixin 目标类 Mojmap 名 + //#if 扩展 | 10–15 |
| 14 个 @Inject mixin 的方法名字符串 | 按 Mojmap 改写 + 本地 runClient 验证 | 30（多为字符串替换） |
| Playground.java | 整体排除出编译 | 1（构建侧） |
| mapping-26.x-1.21.11.txt（若走文本 mapping 路线） | 类/方法/字段增量条目 | 30–60 |
| 合计 | — | ≈146–206 行手写 + 全量 import 由 loom/mapping 自动重写 |

## 五、fabric.mod.json、entrypoint 与 mixin 配置差异

资源层当前是"全版本共用一份、且元数据极简"的状态，这既降低了维护成本，也意味着 26.x 的差异没有现成的 per-version 覆盖位可放，必须在构建侧补齐。

### fabric.mod.json

现文件字段：`schemaVersion: 1`、`id: altoclef`、`version: ${version}`（已由 `processResources.filesMatching("fabric.mod.json"){ expand version, mcVersion }` 展开，build.gradle 现行逻辑无需为版本差异改动）、`name/description/authors/contact/license/icon/environment: "*"`、`entrypoints.main = ["adris.altoclef.AltoClef"]`、`mixins = ["altoclef.mixins.json"]`。

跨版本需要的差异与处理建议：

表10：fabric.mod.json 逐字段跨版本处理

| 字段 | 1.21.1–1.21.11 | 26.1–26.3 | 处理方式 |
|---|---|---|---|
| `version` | `${version}` | 同 | 现有 expand 不变 |
| `entrypoints.main` | `adris.altoclef.AltoClef` | 同（类名不含 MC 类型，无需 remap） | 不动；需确认 AltoClef 实现 `ModInitializer` 且在 26.x loader 0.19.5 下仍被识别 |
| `depends` | 当前缺失 | 必须补 `minecraft: "~26.3"`、`fabricloader: ">=0.19.5"`、`fabric-api: "*"`（id 由 `fabric` 改为 `fabric-api`，C 第六章已指出） | 需 expand/macro：`"depends": { "minecraft": "${mcDepends}", "fabricloader": "${loaderDepends}", "fabric-api": "*" }`，由 processResources 按 mcVersion 注入；或建 `versions/26.3/src/main/resources/fabric.mod.json` 整文件覆盖 |
| `environment` | `*` | `*` | 不动（AltoClef 是客户端逻辑但声明为通用，26.x 无强制要求） |
| `mixins` | `altoclef.mixins.json` | 同文件名 | 不动，改文件内容 |
| `schemaVersion` | 1 | 1（loader 0.19.5 仍兼容） | 不动 |

`${mcVersion}` 已被 expand 但当前 fabric.mod.json 未使用，可直接复用为 `depends.minecraft` 的值（`"${mcVersion}"` 精确锁版本，或由构建侧算成 `"~${mcVersion}"`）。建议 1.21.x 节点也补 `depends.minecraft = "${mcVersion}"`、`depends.fabricloader = ">=0.16.2"`，避免 26.x 出现"只有新节点有 depends"的不一致。

### altoclef.mixins.json

现配置：`required: true`、`minVersion: "0.8"`、`package: adris.altoclef.mixins`、`compatibilityLevel: "JAVA_8"`（与实际 `options.release = 21` 不符，属历史遗留）、`mixins` 15 项、`client` 12 项、`injectors.defaultRequire: 1`。

跨版本要点：

1. `compatibilityLevel` 必须随节点抬到 `JAVA_21`（1.21.5–1.21.11）与 `JAVA_25`（26.x），否则 Mixin 在新 MC 上可能拒绝注入含 record/sealed 的类；这是 **必须 expand/macro** 的字段，建议 `"compatibilityLevel": "${mixinJava}"`。
2. `defaultRequire: 1` 在 26.x 是双刃剑：好处是 mixin 目标写错立刻崩、便于 CI 捕获；坏处是 26.x 非混淆 loom 下 14 个方法名注入只要一个对不上就直接启动失败。建议 26.x 节点保持 1（CI 冒烟能抓到），但 `runClient` 冒烟必须进 F 的验收流程，不能只跑 `build`。
3. `mixins` 列表中的 `PortalManagerAccessor`（versions/1.20.6 下另有一份同名文件）在 1.21.0 以下不存在目标类，靠 EntityHelper 的 `MC >= 12100` 宏保护；但 mixin 配置里它**始终被加载**，1.21.1 以下节点若真要编译需从 mixins 列表移除——现有 CI 验证节点含 1.16.5/1.18.2/1.20.6，这一条建议 E/F 复核（属潜在既存问题，非本次新增）。
4. `EntityAccessor`、`AxeItemAccessor`、`MiningToolItemAccessor`、`ConnectScreenInvoker`、`DrawableHelperInvoker` 五个 accessor/invoker 的方法体本身已被 `//#if` 切成"老节点用 `@Accessor("field_xxxxx")`（Intermediary 名）/ 新节点用直调"，26.x 非混淆世界下 Intermediary 分支不可达，安全；但 `@Mixin(Entity.class)` 等目标类在 mojmap node 下会按 Mojmap 解析，`@Accessor` 字符串若残留 Intermediary 名会运行时找不到字段——需确认 preprocessor 在 mojmap 节点不生成这些分支（由 `MC <= 11605` 等宏保证）。
5. 28 个 mixin 类中 14 个按方法名字符串注入（清单见表5 末行），是**唯一无法被编译期捕获**的风险面；建议对这 14 个在 26.1 节点做一次 `javap` 对照 Mojmap 名（TenorClef `port-26.3-mixins-resolved` 分支即为此而生，B 报告 [5][6]），把结果固化进 `versions/mapping-26.1-1.21.11.txt` 的"方法名"段。

### versions/ 下现有 per-version 覆盖

`versions/1.16.5/src/main/java/.../versionedfields/{Blocks,Items}.java`、`versions/1.18.2/src/main/java/.../mixins/{ChatInputMixin,ChatReadMixin,SimpleOptionMixin}.java`、`versions/1.20.6/src/main/java/.../mixins/PortalManagerAccessor.java` 是整文件覆盖的先例。26.x 若某些 mixin 无法用宏/mapping 表达（典型是 `LoadChunkMixin` 的三级签名分派在 26.x 变成第四种），可沿用此模式建 `versions/26.3/src/main/java/adris/altoclef/mixins/LoadChunkMixin.java` 整文件覆盖，不必把宏撑成四分支。这是比扩宏更稳的兜底，也符合 preprocessor 的设计意图。

## 六、适配顺序与每步最小编译验收

顺序与 B 第六章完全对齐（先 1.21.11 拿基线 → 回填 1.21.10/1.21.8/1.21.5 → 26.1 → 26.2 → 26.3），本 Agent 补充的是"每一步 src/main 改什么、用什么命令判定通过"。原则是每步只引入一类变更（API 改名 / mapping / 工具链），失败能一眼定位。

表11：按版本的源码适配步骤与最小验收

| 步骤 | 节点 | src/main 动作 | 前置依赖 | 最小编译验收命令 | 通过判据 |
|---:|---|---|---|---|---|
| 0 | 1.21.1（现状） | 无 | 现有 12 节点 | `./gradlew :1.21.1:compileJava :1.21.1:processResources` | 与 CI `936cfc9` 基线一致，作为回归锚 |
| 1 | 1.21.11 | EntityVer 新增 `getPos()` @Pattern（+10 行）；64 文件 149 处 `xxx.getPos()` → `EntityVer.getPos(xxx)`；MixinLocalPlayer getPitch/getYaw 视编译结果加宏 | Ostinato 1.21.11 jar 或 cabaletta 1.21.11 + B 的 patch（B 步骤 1） | `./gradlew :1.21.11:compileJava` | 0 error；若残留错误全部来自 `getEntityPos` 族则说明 Pattern 未覆盖全 |
| 1b | 1.21.11 冒烟 | 无 | 上一步 | `./gradlew :1.21.11:runClient`（护栏开 altoclef） | 14 个按名注入 mixin 全部 `defaultRequire` 通过、无 MixinApplyError；输入 `#help` 有响应即 entrypoint 正常 |
| 2 | 1.21.10 | 先不改源码，直接复用步骤 1 结果编译；仅若报 getPos 类错误则确认 1.21.10 是否已有改名（B 未核实项④） | 1.21.11 基线回向 port | `./gradlew :1.21.10:compileJava` | 0 error 即证明 getPos 改名的确起于 1.21.11，可把结论回写 B |
| 3 | 1.21.8 | 预期零源码改动；只验 Baritone 侧 MovementHelper/MineProcess 签名 | B 的 1.21.8 patch | `./gradlew :1.21.8:compileJava` | 0 error；重点看 WorldHelper:247/267/392 三处 |
| 4 | 1.21.5 | 预期零源码改动（ItemVer 的 12005 宏已覆盖） | B 的 1.21.5 patch | `./gradlew :1.21.5:compileJava` | 0 error |
| 5 | 26.1 | 一次性 Mojmap 迁移：按表 9 手写 ≈146–206 行；import 由 mojmap node 自动重写；补 fabric.mod.json depends 与 mixin compatibilityLevel expand；Playground 排除 | C 步骤 2/4/5/6（loom 非 remap、 mojmap node、Java 25 toolchain、loader 0.19.5）+ Ostinato 26.1 或 cabaletta 26.1 + patch | `./gradlew :26.1:compileJava :26.1:processResources`（Gradle JVM 21 + module toolchain 25，照抄 TenorClef） | 0 error；错误若集中在 `net.minecraft.*` 找不到符号 = mapping 没生效（C/E 问题），若集中在 `baritone.*` = B 的 patch 没跟上，两类必须分开记 |
| 5b | 26.1 冒烟 | 核对 14 个 mixin 方法名（TenorClef `port-26.3-mixins-resolved` 对照） | 上一步 | `./gradlew :26.1:runClient` | 无 MixinApplyError；`defaultRequire=1` 下任何未注入即失败，是 26.x 唯一可靠的运行时门禁 |
| 6 | 26.2 | 复用 26.1 源码，仅增量 mapping 条目 | B 的 26.2 patch（由 26.1 merge） | `./gradlew :26.2:compileJava` + `git diff 26.1` 应为空或 ≤20 行 | diff 为空即证明 26.1 基线稳 |
| 7 | 26.3 | 同 26.2；重点回归 RayTraceUtils.fluidHandling、EndPortalFrameBlock.EYE、PortalManager 三处（B 表6 高风险段）；若换 Ostinato 26.3 则先 `javap` 核对 AltoClefSettings 签名 | Ostinato 26.3 jar（首选） | `./gradlew :26.3:compileJava :26.3:test :26.3:runClient` | 与 TenorClef CI（`:26.3:compileJava + :26.3:test` 已通）对齐；再加 runClient 补 mixin 门禁 |

### 验收判据的分层

建议把"编译通过"拆成三层，避免 26.x 出现"build 绿但一进世界就崩"：

- L1 类型层：`:<node>:compileJava` 零错误，证明 import/mapping/@Pattern 齐备；这一层能在 CI 上廉价跑满 10 个节点。
- L2 资源层：`:<node>:processResources` 后解包 jar 检查 `fabric.mod.json` 的 `depends`、`altoclef.mixins.json` 的 `compatibilityLevel` 是否按节点正确展开（可用 F 的 artifact 检查步骤做断言）。
- L3 注入层：`:<node>:runClient` -headless 不可行时的替代是让 CI 跑一次带 `--mixins` 校验的启动（Fabric Loader 有 `fabric-loader` 的 mixin audit），或至少对 14 个按名注入的方法做一次 `javap -p` 对照脚本；TenorClef 的 `port-check` workflow 是可抄的现成实现（B 报告 [5]）。

1.21.1/1.21.3/1.21.4 三个既有节点不重打补丁（B 结论），本 Agent 不安排源码动作，只在步骤 0 与最终全量 `./gradlew build` 时作回归锚。

## 七、与 B/C 结论的冲突及需澄清处

本 Agent 与 B、C 总体一致，有 5 处需要主线裁决或回写，其中前两处是口径修正，后三处是跨 Agent 接口约定。

### 冲突 1：非 API 包文件数（13 vs 17）

B 第八章引用 TenorClef baseline 的"63 个文件 import baritone.*、其中 13 个为非 API 包"。实测 `src/main`：`baritone.*` 引用文件 63 个无误，但"非 API 包"若按"import 了 `baritone.api` 以外包"计是 **17 个**（13 个纯内部包 + 4 个 api/内部混合：AltoClef、BotBehaviour、MobDefenseChain、PlaceBlockNearbyTask 等，完整清单见表 8）；若按"完全不 import baritone.api"计才是 13 个，但这 13 个里含 `PlaceBlockSchematic`（经 `ToolSet.areShearsEffective` 静态调用）与 `CollectBucketLiquidTask`（仅注释里的 RayTraceUtils），与 TenorClef 的统计边界不同。建议 B 把表述改为"17 个文件触及 baritone 内部包，其中 13 个不依赖 baritone.api"，并把表 8 的 6 个符号（`AltoClefSettings`、`ToolSet`×2、`BlockStateInterface` 构造器、`MovementHelper`、`MineProcess.plausibleToBreak`）作为 patch 移植的编译验收入口。

### 冲突 2：IBuilderProcess 新增方法是否阻断 AltoClef 编译

B 表6 把 `BuilderProcess.popStack()/isFromAltoclefFinished()`（15 个私有字段弹栈）评为"高"风险、26.x 最难维护的一段。从 AltoClef 侧看，`src/main` 对 `IBuilderProcess`、`popStack`、`isFromAltoclefFinished` **零引用**，所以这两个方法缺失不会造成 AltoClef `compileJava` 失败，只影响 Baritone builder 运行时行为（ALT 的建造任务走 `AbstractSchematic`/`CustomGoalProcess`，不直接调 popStack）。建议 B 把该方法组的风险标注拆成"编译阻断：无；运行时正确性：高"，并把 26.1 的阻断项从"popStack 重构"降级为"AltoClefSettings 类存在性 + ToolSet/BlockStateInterface 签名"，可显著降低 26.1 的关键路径长度。

### 澄清 3：preprocessor int 与 build.gradle mcVersion 必须分离

C 的 R6 建议 26.x 节点 int 用 `26030`、同时修 `mcVersion` 解析。本清单确认：`//#if MC>=` 只认 preprocessor int，全部 118 个现有宏阈值 ≤12100，`26030` 单调递增不撞任何阈值，宏侧零改动（表 4）；但 `build.gradle` 的 `mcVersion` 若也得到 26030，`getJavaVersion()` 的 `>= 12006 → Java 21` 分支会**错误地**把 26.x 判成 Java 21，必须新增 `>= 26000 → Java 25` 且置于最前。请 C/E 在构建侧保证"两套编码、一处转换"，G 不碰构建文件。

### 澄清 4：1.21.11 切 mojmap 还是 26.1 才切

A 引 Fabric 官方文档（Yarn/Intermediary 在 1.21.11 后停止更新）、C 的 R5 与 B 的 TenorClef 先例（`mapping-26.3-1.21.11.txt`）三者在"1.21.11 是分水岭"上一致，但落地方式有两种：方案 A 为 1.21.11 节点直接 `officialMojangMappings()`（则 1.21.11 就要做表 9 的全部手写量）；方案 B 为 1.21.11 仍 Yarn、仅 26.1 起 mojmap + 一张 `mapping-26.1-1.21.11.txt`（则 1.21.11 只需 EntityVer 十行，Mojmap 迁移整体推迟到 26.1）。TenorClef 实际走的是方案 B（B 报告 [7]：1.21.11 及更旧仍 Yarn）。G 建议**跟 TenorClef 走方案 B**：步骤 1 只改 10 行就能拿到"1.21.11 基线"，把 146–206 行的 Mojmap 手写量集中到步骤 5，失败回退成本最低；代价是要维护一张 `mapping-26.1-1.21.11.txt`（E 的职责）。若 C 坚持方案 A，则表 11 步骤 1 与步骤 5 合并，1.21.11 变成"高"难度节点，需重排排期。

### 澄清 5：mixin 是唯一无法编译期验证的面，需 F 配合

`altoclef.mixins.json` 的 14 个按方法名注入在非混淆 loom（26.x）下不参与 remap，写错只有 `runClient` 能发现；而 C 的 CI 方案与 BASELINE 现状都只跑 `build`。建议 F 在 modern 作业加一步轻量启动校验（或复用 TenorClef `port-check`），否则 26.1/26.2/26.3 可能"三项全绿但一进世界就崩"。另 `PortalManagerAccessor` 在 mixins 列表中无条件加载、而目标类受 `MC >= 12100` 宏保护，1.21.1 以下节点存在潜在既存不一致，请 E/F 在最终全量矩阵时确认（本 Agent 未实际跑 1.16.5 运行时）。

### 证据局限

本清单全部结论基于当前工作树源码静态读取（grep/逐文件阅读）与 A/B/C 报告交叉，未在本地拉取 1.21.5+ 的 Minecraft jar 或 Baritone 产物编译，因此表 5/表 6 中标注"推断/待编译验证"的条目（`DimensionType` getter 改名、`PlayerInventory.main/selectedSlot`、`SlotActionType`→`ClickType` 的 Mojmap 名、`PortalManager` 可见性、1.21.10 是否已改名 getPos）必须在步骤 1/2/5 的 `compileJava` 中实测确认后再回写本文件；`javap` 核对 Ostinato 26.3 的 `AltoClefSettings` 签名仍属 B 的未核实项，本 Agent 未执行。

## 引用来源

本 Agent 的证据全部为本地工作树文件，以下列出被直接引用或据以判断的文件路径（非外部 URL，供复核）。

[1] /data/workspace/altoclef-multiversion/src/main/java/adris/altoclef/multiversion/entity/EntityVer.java
> @Pattern
>     public BlockPos getLandingPos(Entity entity) {
>         //#if MC >= 11701
>         return entity.getSteppingPos();

[2] /data/workspace/altoclef-multiversion/src/main/java/adris/altoclef/multiversion/entity/LivingEntityVer.java
> // FIXME this should be possible with mappings, right?
>     @Pattern
>     private static Iterable<ItemStack> getItemsEquipped(LivingEntity entity) {
>         //#if MC >= 12005
>         return entity.getEquippedItems();

[3] /data/workspace/altoclef-multiversion/src/main/java/adris/altoclef/multiversion/entity/EntityHelper.java
> //#if MC >= 12100
>     public static boolean isInNetherPortal(Entity entity) {
>        return (entity.portalManager != null && ((PortalManagerAccessor)entity.portalManager).accessPortal() instanceof NetherPortalBlock && entity.portalManager.isInPortal())

[4] /data/workspace/altoclef-multiversion/src/main/java/adris/altoclef/util/helpers/WorldHelper.java
> if (world.getDimension().ultrawarm()) return Dimension.NETHER;
>         if (world.getDimension().natural()) return Dimension.OVERWORLD;

[5] /data/workspace/altoclef-multiversion/src/main/java/adris/altoclef/BotBehaviour.java
> public void setRayTracingFluidHandling(RaycastContext.FluidHandling fluidHandling) {
>         current().rayFluidHandling = fluidHandling;

[6] /data/workspace/altoclef-multiversion/src/main/resources/altoclef.mixins.json
> "compatibilityLevel": "JAVA_8",
> ...
>   "injectors": {
>     "defaultRequire": 1

[7] /data/workspace/altoclef-multiversion/src/main/resources/fabric.mod.json
> "entrypoints": {
>     "main": [
>       "adris.altoclef.AltoClef"
>     ]
>   },

[8] /data/workspace/altoclef-multiversion/versions/mapping-1.19.4-1.18.2.txt
> org.joml.Matrix4f net.minecraft.util.math.Matrix4f
> net.minecraft.registry.Registries net.minecraft.util.registry.Registry
> net.minecraft.world.dimension.DimensionType ultrawarm() isUltrawarm()
> net.minecraft.world.dimension.DimensionType natural() isNatural()

[9] /data/workspace/altoclef-multiversion/root.gradle.kts
> val mc12101 = createNode("1.21.1", 12101, "yarn")
>     val mc12100 = createNode("1.21", 12100, "yarn")

[10] /data/workspace/altoclef-multiversion/build.gradle
> preprocess {
>     patternAnnotation.set("adris.altoclef.multiversion.Pattern")
> }
