# Agent B：AltoClef 兼容补丁移植分析（1.21.4 → 1.21.11 → 26.x）

## 摘要

内部材料，供 Agent C/D/E/G 与主线决策使用；事实截至 2026-12-12，来源以 GitHub API 与仓库原文为主。

1. MiranCZ 的"补丁"不是改 Baritone 源码树，而是 4 个 git-format patch 文件（`patches/0001…0004`）+ submodule 指针，覆盖 16 个源文件、净约 1,290 行；1.21.4 分支头部为 `daddf21733b0`（2025-06-26，"1.21.4 changes"），相对上游只改了 2 个 patch 各 1–2 行。[1][2]
2. 共享基线里的"TenorClef base SHA 23723891"需要更正语义：`23723891` 是 **Ostinato `1.21.11` 分支**的提交（TenorClef 自己的基线文档如此记录），不是 cabaletta 的提交；TenorClef 的 1.21.11 做法是不再打 patch，而是直接依赖"AltoClef-compatible"的 Ostinato fork jar，并在 AltoClef 侧用 `@Pattern`/`EntityVer` 吸收 MC API 改名（`Entity.getPos()`→`getEntityPos()`，一次提交消掉 255 个编译错误中的 206 个）。[5][6]
3. TenorClef 主线已经跑到 26.3（JDK 25 toolchain、Mojmap 映射文件 `mapping-26.3-1.21.11.txt`、CI 主目标 `:26.3`），26.3 靠的是 Ostinato `26.3` 分支的 jar，而不是 cabaletta 26.3。[6][7]
4. cabaletta `26.3` 分支源码中**不存在** `baritone/altoclef` 包（API 返回 404），即上游从未合入 AltoClef hooks；`26.1/26.2/26.3` 之间是 `1.21.11 → 1.21.10 → 26.1 → 26.2 → 26.3` 的 merge 链，所以补丁可沿链单向forward-port。[9]
5. 难度评级：1.21.5 低、1.21.8 低中、1.21.10 中、1.21.11 中（有 TenorClef 现成答案）、26.1 高（Java 25 + Mojmap 双重切换）、26.2 低（复用 26.1）、26.3 中高（优先用 Ostinato 26.3 / dysnasia fork，纯 cabaletta 26.3 需自己重打）。详见第七章。
6. 26.x 上最可能失效的是直接触碰 MC 内部类的补丁段：`EndPortalFrameBlock`/`EndPortalBlock` instanceof、`ClipContext.Fluid` 静态字段、`MovementTraverse`/`CalculationContext` 内部签名、`BuilderProcess.popStack()` 里逐字段 `Stack<Object>` 弹栈，以及所有 Yarn→Mojmap 包名。纯 Baritone API 层（`IBuilderProcess`、`AltoClefSettings`）基本免疫。

## 一、MiranCZ 1.21.4 补丁清单（已核实到文件与 API）

MiranCZ/baritone_altoclef 的 AltoClef 支持是"上游 Baritone submodule + patches 目录 + apply_patches.bat"的形态，仓库本身不含 Baritone 源码；1.21.4 分支的 submodule 指针与 patch 上下文行随每个 MC 版本只微调 1–2 行。这对我们是好消息：补丁是**面向 upstream 源文件的 diff**，可以直接 rebase 到任意 cabaletta 分支，而不需要维护一整个 fork。[1][2]

### 提交谱系与每版改动量

表1：1.21.4 分支由 11 个提交累积而成，跨版本迁移成本极低

| 提交（短 SHA） | 日期 | 说明 | 改动 |
|---|---|---|---|
| 743da9304a98 | 2025-04-27 | Initial commit | 基线 |
| a48c054e391a | 2025-04-27 | Add patches | 新增 0001/0002/0003，共 1,241 行 |
| 7a0e24ffb3f2 | 2025-04-27 | Port to 1.20.1 | 0002 +2/-2，0003 +2/-2 |
| c73005e67575 | 2025-04-28 | 1.20.5 changes | 新增 0004，submodule |
| 5617101da94e | 2025-04-28 | 1.20.6 changes | .gitmodules，0004 +1/-1 |
| 31ba2c4f4da7 | 2025-04-28 | 1.21 changes | 0002 +8/-8，0003 +2/-2，0004 +2/-2 |
| a34f78abd7e6 | 2025-04-28 | 1.21.1 changes | 0002 +5/-5，0003 +1/-1，0004 +1/-1 |
| daddf21733b0 | 2025-06-26 | 1.21.4 changes | 0002 +1/-1，0004 +2/-2，submodule |

来源：GitHub commits API 与逐 commit 文件清单。[1][2] 注意 1.21.1→1.21.4 只动了 3 行 patch 上下文，说明 1.21.2+ 的配方书/数据包变更对 Baritone 补丁几乎无影响；真正的大断点是 1.21.11（MC 内部改名）与 26.x（Java + mapping）。

### 四个 patch 文件与触及的源文件

表2：补丁共触及 16 个 Baritone 源文件，其中 2 个在 `src/api`（公开 API 面）

| Patch | 触及文件 | 作用 |
|---|---|---|
| 0001-Add-altoclef-options | `baritone/altoclef/AltoClefSettings.java`（新增，292 行） | 全局 hooks 单例 |
| 0002-AltoClef-changes | `api/process/IBuilderProcess.java`、`api/utils/RayTraceUtils.java`、`behavior/InventoryBehavior.java`、`pathing/calc/PathNode.java`、`pathing/movement/CalculationContext.java`、`MovementHelper.java`、`MovementDescend/Fall/Traverse.java`、`pathing/path/PathExecutor.java`、`process/MineProcess.java`、`utils/InputOverrideHandler.java`、`utils/ToolSet.java` | 11 个文件，573 行 |
| 0003-BuilderProcess-changes | `process/BuilderProcess.java` | 376 行，state stack + 受保护方块 |
| 0004-Properties-changes | `build.gradle`、`gradle.properties` | 固定 version=mod_version、mod_version=MC 版本（便于 maven 坐标） |

来源：四个 patch 原文 `diff --git` 头与 hunk。[3][4]

### 关键新增 API（逐字取自补丁，可直接作为移植验收清单）

`AltoClefSettings`（新增类，`baritone.altoclef` 包，单例 `getInstance()`）暴露：

- 挖掘/放置避开：`avoidBlockBreak(BlockPos)`、`avoidBlockBreak(Predicate<BlockPos>)`、`avoidBlockPlace(Predicate<BlockPos>)`、`shouldAvoidBreaking(int x,int y,int z)`、`shouldAvoidPlacingAt(...)`，配套 4 把 mutex（`getBreakMutex/getPlaceMutex/getPropertiesMutex/getGlobalHeuristicMutex`）。
- 强制可行走/强制绕行：`getForceWalkOnPredicates()`、`canWalkOnForce(int x,int y,int z)`、`getForceAvoidWalkThroughPredicates()`、`shouldAvoidWalkThroughForce(...)`。
- 工具策略：`getForceSaveToolPredicates()`、`shouldForceSaveTool(BlockState, ItemStack)`、`getForceUseToolPredicates()`、`shouldForceUseTool(...)`。
- 受保护物品：`protectItem(Item)`、`stopProtectingItem(Item)`、`isItemProtected(Item)`、`getProtectedItems()`（内部 `HashSet<Item>`）。
- 移动特例：`setFlowingWaterPass(boolean)`、`isFlowingWaterPassAllowed()`、`allowSwimThroughLava(boolean)`、`canSwimThroughLava()`、`treatSoulSandAsOrdinaryBlock(boolean)`、`configurePlaceBucketButDontFall(boolean)`、`shouldNotPlaceBucketButStillFall()`、`canWalkOnEndPortal(boolean)`、`isCanWalkOnEndPortal()`。
- 交互暂停与启发式：`setInteractionPaused(boolean)`、`isInteractionPaused()`、`applyGlobalHeuristic(double prev, int x,int y,int z)`（在 `PathNode` 中包裹 `goal.heuristic()`，并对 NaN/不合理值抛 `IllegalStateException`）。

`IBuilderProcess`（API 包）新增 `popStack()` 与 `isFromAltoclefFinished()`；`BuilderProcess` 新增 `Stack<Object> stateStack`、`fromAltoclef`、`fromAltoclefFinished`、`schemSize`、`Map<BlockState,Integer> protectedItems`、`HistoryInfo`（含 `counter`、`brokenPreviously`）、`PropertyContainer`（`propertyKey/propertyValue`，用于 `isDefaultState()`），以及 `pushState()/popStack()` 对 15 个字段的保存恢复。

`RayTraceUtils` 新增可变静态字段 `public static ClipContext.Fluid fluidHandling = ClipContext.Fluid.NONE;`，并把 `entity.level().clip(new ClipContext(..., ClipContext.Fluid.NONE, entity))` 改为使用该字段。

`InputOverrideHandler` 增加 5 行 AltoClef 侧输入让权；`ToolSet` 增加 11 行 force-save/force-use 判定；`InventoryBehavior` 把 `hasThrowaway` 改为先判 `!isInteractionPaused()`，并对 protected throwaway 做过滤；`MineProcess` 注入 break-avoid 与 `EndPortalFrameBlock` 特判；`MovementHelper/CalculationContext/MovementDescend/MovementTraverse/MovementFall` 注入 lava-swim、soul-sand、portal-walkable、bucket-fall 开关；`PathExecutor` 注入全局启发式与交互暂停。[3][4]

移植含义：这 16 个文件就是我们的"补丁影响面"。其中只有 `IBuilderProcess`、`RayTraceUtils` 在 `src/api`，是 AltoClef 编译期真正依赖的公开面；其余 14 个是 Baritone 内部行为钩子，必须以 patch 形式随 Baritone 一起构建，不能靠反射绕过（除非接受性能与时序损失）。

## 二、1.21.4 → 1.21.11：TenorClef 的实际做法

TenorClef 的 1.21.11 路线**不是**"把 MiranCZ 的 4 个 patch 重打到 cabaletta 1.21.11"，而是换成 Ostinato（自称 AltoClef-compatible 的 Baritone fork）作为运行时，AltoClef 源码侧只做最小适配。这一点直接决定我们该抄哪条路。[5][6]

### 已核实的 TenorClef 事实

- 仓库 `vexrypt-rgb/TenorClef`（fork of Altoclef，默认分支 `main`，最后推送 2026-11-12）；分支含 `port-26.3-mixins-resolved`、`integrate/2026-11-10` 等。26.3 开发已迁到 monorepo `vexrypt-rgb/ostinato-tenorclef`。[5]
- README 支持矩阵：26.3（主目标，Ostinato `main`，需 JDK 25 toolchain）、1.21.11（Ostinato 分支 `1.21.11`）、1.21.4（Ostinato 分支 `1.21.4`，anarchy 目标，1.21.2+ 服务端不同步配方书所以禁用 vanilla recipe-book crafting）、1.16.1（legacy）。1.21.1 及更旧节点**只做 preprocessor 链，不编译不发布**。[6]
- 1.21.11 关键提交 `788ae00dee4a022ab17553d95988475427dcec25`（2026-09-28，"1.21.11 port: Entity.getPos pattern; port-check picks the right Minecraft jar"）：提交信息原文写明 `Entity.getPos()` 在 1.21.11 改名 `getEntityPos()`，占 255 个编译错误中的 206 个；用 `@Pattern` 让旧节点继续用 `getPos()`，只改了 `EntityVer.java`（+10）与 port-check workflow。[5]
- 依赖接线：`libs/baritone-unoptimized-fabric-ostinato-1.21.11.jar`、`libs/baritone-unoptimized-fabric-1.21.4.jar`、`libs/baritone-unoptimized-fabric-ostinato-26.3.jar`，均带 `.sha256` 校验；`-PostinatoJar` 可替换；`cabaletta:baritone-unoptimized-fabric:<mc>` 对 1.21.1 及以下仅 `modCompileOnly` 供 preprocessor 解析类型。[7]
- 工具链：TenorClef 自身 Gradle 跑 JDK 21，`jvmdowngrader` 给老 MC 降字节码；26.3 模块额外挂 JDK 25 toolchain；Loom 1.15.5、loader 0.16.7；preprocess 链 `1.21.11 → … → 1.16.1`，26.3 用 `versions/mapping-26.3-1.21.11.txt`（26.3 Mojang 名 ↔ 1.21.11 Yarn 名）接入，且映射文件不入库、构建时从固定 commit 拉取。[6][7]
- Ostinato 仓库分支齐备：`1.16.1 / 1.21.4 / 1.21.11 / 26.3 / main`，另有 `api/backport-1.21.11`、`port-1.21.11-spectate` 等；多 loader（fabric/forge/neoforge/tweaker），Unimined。[8]
- 关于 `23723891`：TenorClef `docs/baseline/BASELINE.md` 第 407 行原文为"local branch `1.21.11` (`23723891`) has neither [`IMovementEngine`/`HybridMovementEngine`]"，上下文是 Ostinato。因此共享基线中"上游 cabaletta/baritone 1.21.11 分支、base SHA 23723891"的表述应改为"Ostinato 1.21.11 分支 @23723891"。cabaletta 1.21.11 分支头部与本 SHA 的关系**未核实**（未做 commit 存在性比对）。[6]

### 保留项 / 丢弃项（部分为推断，已标注）

表3：TenorClef 路线对 MiranCZ 补丁的取舍

| 项目 | TenorClef 现状 | 性质 |
|---|---|---|
| AltoClefSettings hooks 语义 | 由 Ostinato jar 提供（fork 内已含等价 hooks） | 已核实（README 称 Ostinato 为 "AltoClef-compatible Baritone fork"）[6] |
| 4 个 patch 文件 | TenorClef 仓库无 patches/ 目录，改为提交 Ostinato jar | 已核实（目录清单）[5] |
| `IBuilderProcess.popStack()/isFromAltoclefFinished()` | Ostinato 侧提供；TenorClef 走 `CustomGoalProcess`/Builder 流程 | 推断（未逐类核对 Ostinato 26.3 jar） |
| Yarn 命名 | 1.21.11 及更旧仍 Yarn；26.3 走 Mojmap + 映射文件 | 已核实 [7] |
| Tungsten 后端 | 已弃用，改为 Ostinato `kinematicTravel/physicsTravel/pitfallAvoidance` | 已核实 [6] |
| 1.21.5/1.21.8/1.21.10 节点 | 不建，Ostinato 无这些分支 | 已核实 [6] |

重要反证：TenorClef 自己的 baseline 审核指出，`MovementEngineAdapter` 在运行时**总是回退**到经典 Baritone `CustomGoalProcess`（Ostinato `IMovementEngine` 类在运行 jar 中缺失），且 `:1.21.11` 在其工作树中曾编译失败、`continue-on-error`。也就是说"Ostinato 提供新引擎"在 1.21.11 上并未真正生效，真正起作用的仍是经典 Baritone + AltoClef hooks。这对我们是利好：经典路径的补丁语义在 1.21.11/26.3 仍被验证过可用。[6]

## 三、cabaletta 26.1 / 26.2 / 26.3 与 1.21.x 的差异

上游各分支的构建参数已逐一读取 `gradle.properties`，差异集中在 Java 版本、loader 版本与 MC 数据版本，Baritone 自身包结构（除 MC 内部调用点）保持稳定。[9]

表4：cabaletta 区间分支构建参数（逐分支 gradle.properties 实读）

| 分支 | minecraft_version | java_version | fabric_version | forge_version | neoforge_version |
|---|---|---|---|---|---|
| 1.21.4 | 1.21.4 | 21 | 0.16.9 | 54.0.5 | 9-beta |
| 1.21.5 | 1.21.5 | 21 | 0.16.10 | 55.0.9 | 63-beta |
| 1.21.8 | 1.21.8 | 21 | 0.16.14 | 58.0.0 | 2-beta |
| 1.21.10 | 1.21.10 | 21 | 0.17.2 | 60.0.0 | 1-beta |
| 1.21.11 | 1.21.11 | 21 | 0.18.5 | 61.1.5 | 42 |
| 26.1 | 26.1.2 | 25 | 0.19.3 | 64.0.11 | 78 |
| 26.2 | 26.2 | 25 | 0.19.3 | 65.0.3 | 11-beta |
| 26.3 | 26.3 | 25 | 0.19.5 | 66.0.2 | 6-beta |

来源：cabaletta/baritone 各分支 `gradle.properties`（GitHub contents API）。[9] 值得注意：26.1 分支的 `minecraft_version` 实际是 **26.1.2**，即 26.1.1/26.1.2 由该分支覆盖，不需要单独节点（回应 BASELINE 开放问题 6）。1.21.10 分支覆盖 1.21.9/1.21.10，1.21.8 覆盖 1.21.6–1.21.8，与基线表一致。

### merge 链决定移植方向

cabaletta 26.3 头部 5 个提交依次为 `5bb372e`（Merge 26.2 into 26.3）、`8503cbf`（Merge 26.1 into 26.2）、`ea39f87`（Merge 1.21.11 into 26.1）、`d0a86df`（Merge 1.21.10 into 1.21.11）、`fc27736`（Fix allowSwimStart redirector with NeoForge）。[9] 这说明官方维护方式就是逐级 forward-merge，我们的补丁也应沿 `1.21.4 → 1.21.5 → 1.21.8 → 1.21.10 → 1.21.11 → 26.1 → 26.2 → 26.3` 单向推进，每个节点产出一个可 rebase 的 patch 系列，而不是从 1.21.4 直接跳 26.3。

### 上游不含 AltoClef hooks

cabaletta 26.3 分支 `src/main/java/baritone/altoclef/` 返回 404，即 `AltoClefSettings` 从未进入上游；`SETUP.md`/`USAGE.md` 也无 AltoClef 相关设置。[9] 结论：26.x 节点要么自带 patch 系列（成本高但可控），要么换用已含 hooks 的 fork（Ostinato 26.3 / 23william90，见第四章）。

### mapping 体系

cabaletta 26.x 分支本身用 Mojang mappings（与 TenorClef 的 `mapping-26.3-1.21.11.txt` 描述一致）；1.21.11 及更旧分支仍可产出 Yarn 侧可消费的 API。对我们仓库（全 node 为 `yarn`）而言，26.x 节点要么新增 mojmap node，要么像 TenorClef 一样用一张"Mojmap→Yarn"文本映射接 preprocessor。此点需与 Agent C/E 对齐，本 Agent 只给出结论不修改构建文件。

## 四、26.3 第三方 fork 调研

26.3 侧存在三条可用供给线：cabaletta 官方 26.3、Ostinato 26.3（含 AltoClef hooks）、两个社区 26.3 fork。它们的共同点是 Java 25 + Mojmap + Fabric loader 0.19.5；差别在于是否自带 AltoClef 兼容层与是否出 NeoForge 产物。[8][10]

表5：26.3 Baritone 供给线对比

| 供给线 | 分支 | Java | Mapping | Fabric loader | NeoForge | AltoClef hooks |
|---|---|---|---|---|---|---|
| cabaletta/baritone | 26.3 | 25 | Mojmap | 0.19.5 | 6-beta | 无（404） |
| vexrypt-rgb/Ostinato | 26.3 / main | 25（Gradle 侧 21 + toolchain 25） | Mojmap | 随 Ostinato | 多 loader | 有（TenorClef 在用） |
| dysnasia/baritone-26.3 | 26.2, 26.3 | 25 | Mojmap | 0.19.5 | 26.3.0.0-beta（README 表述） | 未核实 |
| 23william90/baritone-26.3 | 26.3 | 25 | Mojmap（推断） | 0.19.5 | 6-beta（未构建） | README 明示 AltoClef support |

来源：各仓库 README / gradle.properties / 分支列表。[8][10][11]

### dysnasia/baritone-26.3

README 原文："Environment: Minecraft 26.3, Java 25, Mojang mappings. Built against Fabric loader 0.19.5 and NeoForge 26.3.0.0-beta. The Fabric mod metadata requires Fabric loader 0.19.5 or newer"；"Minecraft Forge has not published a 26.3 loader yet so that jar is not built"；`available_loaders=fabric,neoforge`，`java_version=25`，`neoforge_version=0-beta`，`forge_version=65.1.3`（占位），`nether_pathfinder_version=1.4.1`。派生链为 cabaletta → wagyourtail/baritone → MeteorDevelopment/baritone → 本 fork；自称"pathing API surface has not changed, only the terrain backend used during elytra flight"，新增 `VanillaElytraContext`、`ElytraTerrainProvider`。仓库标注 WIP、测试不足。完整 `./gradlew build` 需带 jmods 的 JDK（如 Zulu 25），否则用 `:fabric:remapJar :neoforge:remapJar`。[10]

对 AltoClef 的含义：它**没有** AltoClef hooks（descends from cabaletta，只加 elytra 改动），所以对我们只是"26.3 可编译基座 + API 未变形"的佐证，不是免补丁方案；但它的 existence 证明 1.21.11→26.3 的 Baritone 内部 API 迁移量不大（作者未改 pathing API 面）。

### 23william90/baritone-26.3

仓库描述即"Modernized Baritone fork for Minecraft 26.3 on Fabric with legit camera movement, smooth rotations, and AltoClef support"；`available_loaders=fabric`、`java_version=25`、`fabric_version=0.19.5`、`neoforge_version=6-beta`、`nether_pathfinder_version=1.6`、`mod_version=26.3-SNAPSHOT`。README 仍是上游模板（版本徽章停在 1.21.3），说明改造集中在代码与 gradle.properties。[11] 这是除 Ostinato 外唯一明示 AltoClef support 的 26.3 fork，但最后推送 2026-10-03、SNAPSHOT 版本、无 Release 产物核验，**其 AltoClef API 是否与 MiranCZ 的 `AltoClefSettings` 签名一致未核实**，采用前须 javap 核对 `baritone/altoclef/AltoClefSettings.class` 与 `IBuilderProcess.popStack()`。

### Ostinato 26.3（推荐主路径）

TenorClef 已用 `libs/baritone-unoptimized-fabric-ostinato-26.3.jar`（Ostinato `main` 发布 jar，`ostinato-mc26.3-unoptimized-fabric-*`，v1.27.0/v1.28.0-beta 系列）跑通 `:26.3:compileJava` + `:26.3:test` 于 CI，JDK 25 toolchain。[6][7] 对本项目而言这是"已有第三方验证过的 26.3 AltoClef 兼容基座"，比从 cabaletta 26.3 重打 4 个 patch 风险低一个数量级；代价是绑定 Ostinato 的发布节奏与 LGPL-3.0 通知义务。

## 五、逐补丁在 26.x 的失效风险

判断依据：补丁里直接引用 MC 内部类的行（已从 patch 原文逐条定位）vs 只引用 Baritone 自身类/API 的行。Mojmap 只改**名字**（可通过映射自动重写），Java 25 只改**字节码/工具链**（源码级基本兼容，Baritone 26.x 自身已用 Java 25 编译通过）；真正会"逻辑失效"的是 MC 内部行为变更与 Baritone 内部字段重构。[3][4][9]

表6：补丁段在 26.x 的风险评级

| 补丁段 | 依赖 | 26.x 风险 | 说明 |
|---|---|---|---|
| AltoClefSettings 类本身 | 仅 `BlockPos/BlockState/ItemStack/Predicate` | 低 | 纯逻辑，Mojmap 改名可自动重写 |
| IBuilderProcess 新增 2 方法 | Baritone API | 极低 | 接口加方法，无 MC 依赖 |
| RayTraceUtils.fluidHandling | `ClipContext.Fluid`（net.minecraft.world.level.Level） | 中 | Mojmap 下包名/类名变 `net.minecraft.world.level.ClipContext`；静态可变字段在并发下本就脆弱，26.x 若改为参数传递需重写 hunk |
| InventoryBehavior protected throwaway / force-save tool | `Inventory.findSlotMatchingItem`、`ToolSet` 内部结构 | 中 | 1.21.11 后 inventory 菜单/槽位 API 有改动（推断），`ToolSet` 字段若重命名则 hunk 失效 |
| PathNode 全局 heuristic | `goal.heuristic()` | 低 | Baritone 自有 API，26.x 未变（上游 26.3 仍在用 heuristic） |
| CalculationContext / MovementHelper | `BlockState`、`BetterBlockPos`、ctx 取值 | 中 | 1.21.11 起 MC 内部大量 getter 改名（`getPos`→`getEntityPos` 类），TenorClef 用 `@Pattern` 解决的是 AltoClef 侧，Baritone 侧 patch 需同步改 |
| MovementTraverse soul-sand / portal | `EndPortalFrameBlock`、`EndPortalBlock` instanceof，`Blocks.SOUL_SAND` | 中高 | 26.x Mojmap 类名即 `EndPortalFrameBlock`（名字不变但包路径变）；若 Mojang 改动 portal block 行为或 Baritone 改用 tag 判断，instanceof 分支需重写 |
| MovementFall bucket-but-dont-fall | `willPlaceBucket()` | 低中 | Baritone 自有方法，26.3 上游近期改动过 `allowSwimStart` redirector，说明 movement 类仍在动 |
| MineProcess break-avoid | `MineProcess` 内部循环 | 中 | 26.x 上游合并链中 MineProcess 有持续改动，hunk 上下文易冲突 |
| InputOverrideHandler | Baritone mixin/input | 中 | 26.x input 走 MC `Input`/`MovementController` 改名，TenorClef 已有 `McCompat`/`InputControls` 抽象可复用 |
| BuilderProcess.popStack()/stateStack | 15 个**具体字段**逐一 push/pop（`LongOpenHashSet`、`BetterBlockPos`、`Vec3i`、`ISchematic`） | **高** | 任何上游字段增删改（26.x BuilderProcess 支持 region build / schematic API 演进）都会让 popStack 静默错序，属最难维护的一段；建议 26.x 改为按字段名反射或显式 DTO |
| BuilderProcess protected missing blocks / HistoryInfo | `Map<BlockState,Integer> missing`、`observedCompleted` | 高 | 同上，强耦合私有字段 |
| 0004 Properties | gradle 版本号逻辑 | 低 | 26.x 上游 build.gradle 已重构（Unimined/多 loader），此 patch 大概率直接丢弃，改在自身 build 里固定坐标 |

补充：Java 25 本身的坑不在补丁逻辑，而在工具链——cabaletta 26.x 与两个 fork 都要求 `java_version=25`，dysnasia 还要求 JDK 带 jmods 才能跑 ProGuard；TenorClef 的解法是"Gradle 跑 JDK 21 + 26.3 模块挂 JDK 25 toolchain"，我们应照抄（与 Agent C 的结论需一致）。[7][10]

## 六、可复用中间版本与推荐移植顺序

推荐把"补丁系列"作为一等公民管理：每个 Baritone 节点一个分支（如 `baritone-patch/1.21.5`），从上一节点分支 merge 上游对应分支后解冲突，产出 `patches/0001…0004`（保持 MiranCZ 的 4 文件划分，便于 diff 审查），CI 对每个节点跑 `apply_patches + :fabric:remapJar` 验证。MiranCZ 自己 1.21.1→1.21.4 只改 3 行，说明这条流水线在小版本间几乎零成本。[1][2]

推荐顺序（与 cabaletta merge 链同向，且先拿到"已验证答案"再往前推）：

1. **1.21.11 先行**（不是按版本号顺序，而是因为它有 TenorClef + Ostinato 的现成答案：`788ae00d` 的 `EntityVer`/`@Pattern` 方案、Ostinato 1.21.11 jar）。先把 MiranCZ 4 patch rebase 到 cabaletta 1.21.11 或直接用 Ostinato 1.21.11，跑通 AltoClef 全量编译，得到"1.21.11 基线补丁"。[5][6]
2. **回填 1.21.10 → 1.21.8 → 1.21.5**：从 1.21.11 基线向回做反向 port（删掉 1.21.11 专属改名），每步只处理 MC 内部 getter 差异；这三个节点 Java 21、Yarn、loader ≤0.17.2，风险最低。[9]
3. **26.1**：第一次跨 Java 25 + Mojmap，工作量集中在这里（toolchain、mapping 文件、patch 内 MC 包名重写、`popStack()` 重构）。先对齐 Agent C/E 的 loom/mapping 方案。
4. **26.2**：cabaletta 26.2 由 26.1 merge 而来（`8503cbf`），预期仅 gradle.properties 与少量 MC 内部改动，补丁近乎原样复用。[9]
5. **26.3**：若选 Ostinato 26.3 或 23william90 作为基座，则本步退化为"验证 + 少量适配"；若坚持 cabaletta 26.3，则需把 26.1 的 patch 再 rebase 一次并重点回归 `BuilderProcess`、`MovementTraverse`、`RayTraceUtils` 三处。
6. 1.21 / 1.21.1 / 1.21.3 继续沿用 MiranCZ maven 产物与现有 preprocessor 节点，不重打补丁（基线已覆盖）。

可复用中间版本结论：**1.21.11 是 1.21.x 段的汇聚点**（上游 1.21.10→1.21.11 merge），**26.1 是 26.x 段的汇聚点**（1.21.11→26.1→26.2→26.3 merge）。只维护这两个"主补丁分支 + 各节点 delta"即可覆盖 7 个待移植节点。[9]

## 七、逐版本难度评级与阻断项

评级口径：低=上下文行微调即可；中=需处理 MC 内部 API 改名/少量 hunk 重写；高=涉及 Java 或 mapping 体系切换、需重构补丁结构；中高=高且有强耦合私有字段需重设计。均为基于已核实事实的工程判断（推断成分已注明）。

表7：七个待移植节点的难度与阻断项

| 节点 | 难度 | 主要工作 | 阻断项 | 可复用 |
|---|---|---|---|---|
| 1.21.5 | 低 | 0002/0003 上下文行微调（类比 MiranCZ 每版 1–8 行） | 无硬阻断；需 baritone-unoptimized-fabric:1.21.5 产物（Agent D） | MiranCZ 1.21.4 patch 原样 |
| 1.21.8 | 低中 | 1.21.6+ 部分 MC 内部签名变化；配方书相关（1.21.2+ 不同步） | 产物坐标 1.21.8；配方系统禁用项需同步 AltoClef 侧 | 1.21.5 patch + TenorClef 1.21.4 的 recipe-book 禁用做法 |
| 1.21.10 | 中 | loader 0.17.2、MC 内部继续改名 | 无 Java 阻断；需实测 `Entity.getPos` 类改名是否提前出现在 1.21.9/1.21.10（未核实） | 1.21.11 基线回退 |
| 1.21.11 | 中 | `getPos→getEntityPos` 等批量改名（TenorClef 实测 206/255 错误来自此一处） | 若坚持 cabaletta 1.21.11 需自行改 Baritone 侧 patch；若用 Ostinato 1.21.11 则零 patch | TenorClef `EntityVer.java` + `@Pattern`；Ostinato 1.21.11 jar |
| 26.1 | 高 | Java 21→25 工具链、Yarn→Mojmap、patch 内 MC 包名重写、`popStack()` 重构 | `sourceCompatibility/options.release=21`、jvmdowngrader 上限 21、loom 1.7-SNAPSHOT、loader 0.16.2 均不适配（与 Agent C 的结论需合并） | TenorClef `mapping-26.3-1.21.11.txt` 思路、JDK25 toolchain 分工 |
| 26.2 | 低（相对 26.1） | gradle.properties 与少量 MC 内部差异 | 依赖 26.1 已通；cabaletta 26.2 neoforge=11-beta 产物不稳定（Agent D） | 26.1 patch 原样；dysnasia 也有 26.2 分支可比对 |
| 26.3 | 中高 | 同 26.2，但 `BuilderProcess/MovementTraverse/RayTraceUtils` 需回归；Forge 26.3 loader 未发布 | 纯 cabaletta 26.3 无 AltoClef hooks（需自带 patch）；Forge 产物不可出 | Ostinato 26.3（首选）或 23william90 26.3（需先核验 API 签名） |

横向结论：1.21.x 段整体是"体力活"，最大风险来自产物供应链（Agent D）而非补丁本身；26.x 段最大风险来自工具链与 mapping（Agent C/E），补丁本身的逻辑风险集中在 `BuilderProcess` 私有字段栈与 portal/lava 的 MC 内部 instanceof 两处。若项目目标是"尽快覆盖 1.21～26.3 且可持续维护"，建议 1.21.5/1.21.8/1.21.10 走自带 patch 的 cabaletta 分支，1.21.11 与 26.3 走 Ostinato（与 TenorClef 对齐，共享上游维护成本），26.1/26.2 作为"工具链验证节点"先打通构建再谈功能完整性。

## 八、给其他 Agent 的接口与待核实项

- 给 Agent C：`java_version` 需按节点 21/25 分流（表4），26.3 参考 TenorClef"Gradle JDK 21 + module toolchain 25"，dysnasia 提示全量 build 需带 jmods 的 JDK 25。[7][10]
- 给 Agent D：产物候选除 cabaletta release（`baritone-api/unoptimized-fabric-<mc>`，1.21.5=v1.14.0、1.21.6/1.21.7=v1.15.0 等）外，还需评估 Ostinato `ostinato-mc26.3-unoptimized-fabric-*`（v1.27.0+）、`baritone-unoptimized-fabric-ostinato-1.21.11.jar`、dysnasia `baritone-fabric-26.3.jar`、23william90 SNAPSHOT；MiranCZ maven 对 1.21.5+ 无 artifact（其分支止于 1.21.4）。[6][10]
- 给 Agent E/G：26.x 需新增 mojmap node 或 `mapping-26.3-1.21.11.txt` 式文本映射；AltoClef 侧所有 `Entity.getPos()` 调用需走 `EntityVer`/`@Pattern`，1.21.11+ 改调 `getEntityPos()`。[5][7]
- 待核实（本 Agent 未能确认，禁止当作事实引用）：① cabaletta 1.21.11 头部与 `23723891` 的关系；② Ostinato 26.3 / 23william90 26.3 jar 中 `AltoClefSettings` 方法签名与 MiranCZ 是否逐字一致（需 javap）；③ dysnasia fork 是否含任何 AltoClef 钩子（判断为无，未逐类核验）；④ 1.21.9/1.21.10 是否已出现 `getPos` 改名；⑤ AltoClef 源码中直接 import `baritone.altoclef`、`baritone.pathing.*`、`baritone.utils.*` 的 13 个文件在 26.x Mojmap 下的具体改写量（TenorClef baseline 统计为 63 个文件 import baritone.*、其中 13 个为非 API 包）。

## 引用来源

[1] https://api.github.com/repos/MiranCZ/baritone_altoclef/commits?sha=1.21.4&per_page=100
> daddf21733b0 2025-06-26 1.21.4 changes / a48c054e391a 2025-04-27 Add patches

[2] https://api.github.com/repos/MiranCZ/baritone_altoclef/commits/daddf21733b0
> modified baritone +1/-1; modified patches/0002-AltoClef-changes.patch +1/-1; modified patches/0004-Properties-changes.patch +2/-2

[3] https://api.github.com/repos/MiranCZ/baritone_altoclef/contents/patches/0002-AltoClef-changes.patch?ref=1.21.4
> public static ClipContext.Fluid fluidHandling = ClipContext.Fluid.NONE;

[4] https://api.github.com/repos/MiranCZ/baritone_altoclef/contents/patches/0003-BuilderProcess-changes.patch?ref=1.21.4
> public void popStack() { ... public boolean isFromAltoclefFinished()

[5] https://api.github.com/repos/vexrypt-rgb/TenorClef/commits/788ae00dee4a022ab17553d95988475427dcec25
> Entity.getPos() was renamed getEntityPos() in 1.21.11 (206 of 255 compile errors). The @Pattern keeps getPos() for every older node.

[6] https://api.github.com/repos/vexrypt-rgb/TenorClef/contents/docs/baseline/BASELINE.md
> local branch `1.21.11` (`23723891`) has neither. `origin/main` (`ed157fb4`, last fetch) and HEAD `99ee67ad` have the engine.

[7] https://api.github.com/repos/vexrypt-rgb/TenorClef/contents/docs/DEPENDENCIES.md
> 26.3 (primary): `libs/baritone-unoptimized-fabric-ostinato-26.3.jar`. JDK 25 toolchain; `-Pno26` leaves the module out.

[8] https://api.github.com/repos/vexrypt-rgb/Ostinato/branches?per_page=100
> ['1.16.1', '1.21.4', '1.21.11', '26.3', 'api/backport-1.21.11', ... 'main', ...]

[9] https://api.github.com/repos/cabaletta/baritone/commits?sha=26.3&per_page=5
> 5bb372eff0cf Merge branch '26.2' into 26.3 / 8503cbfe81c6 Merge branch '26.1' into 26.2 / ea39f87a8dd3 Merge branch '1.21.11' into 26.1

[10] https://api.github.com/repos/dysnasia/baritone-26.3/contents/README.md?ref=26.3
> Environment: Minecraft 26.3, Java 25, Mojang mappings. Built against Fabric loader 0.19.5 and NeoForge 26.3.0.0-beta.

[11] https://api.github.com/repos/23william90/baritone-26.3
> Modernized Baritone fork for Minecraft 26.3 on Fabric with legit camera movement, smooth rotations, and AltoClef support
