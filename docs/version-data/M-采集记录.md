# Agent M 采集记录：补丁签名与 fork 差异核实

核实时间 2026年12月12日 04:49–05:20（Asia/Shanghai）。只写本文件与 `M-补丁签名.json`，未改 BASELINE、baritone-versions.json、agent/ 下报告、J/K/L 输出及任何构建/源码/workflow 文件；未切分支、未 commit、未 push。

## 一、请求与对照纪律

所有 GitHub API 请求带 `Authorization: Bearer <token>` 与 `Accept: application/vnd.github+json`（取原文时用 `application/vnd.github.raw`），每批前后打一条已知存在项作对照，全部 200，无 403 出现在 API 层。

| 批次 | 对照端点 | http | 目标端点 | http | 判定 |
|---|---|---:|---|---:|---|
| 补丁 | /repos/MiranCZ/baritone_altoclef | 200 | contents/patches/0001…0004?ref=1.21.4 | 200 | ok，4 个 patch 全文落盘 |
| Ostinato 树 | /repos/vexrypt-rgb/Ostinato/branches/26.3 | 200 | git/trees/<head>?recursive=1 ×3 | 200 | ok |
| Ostinato 源码 | 同上 | 200 | contents/{AltoClefSettings,IBuilderProcess,RayTraceUtils,BuilderProcess,MovementTraverse,ToolSet,InventoryBehavior}?ref=1.21.11\|26.3\|main | 200 | ok，21 个文件 |
| Ostinato 补充 | 同上 | 200 | contents/{MineProcess,PathExecutor,CalculationContext,MovementHelper,MovementDescend,MovementFall,PathNode,InputOverrideHandler}?ref=26.3 | 200 | ok |
| cabaletta | /repos/cabaletta/baritone/branches/1.21.10\|1.21.11\|26.3 | 200 | contents/{MovementTraverse,ToolSet,BuilderProcess,InventoryBehavior,MineProcess,IPlayerContext,BaritonePlayerContext} | 200（EntityHelper/PlayerContext/PlayerMovementInput/PathingBehavior 为 404，树中无此路径，非策略拒绝） | ok / missing |
| cabaletta RayTrace | 同上 | 200 | contents/src/api/java/baritone/api/utils/RayTraceUtils.java?ref=×3 | 200 | ok（注意在 src/api，不在 src/main） |
| 23william90 | /repos/23william90/baritone-26.3 | 200 | branches、commits/26.3、git/trees/26.3、contents/{AltoClefSettings,IBuilderProcess,RayTraceUtils,BuilderProcess,gradle.properties} | 200 | ok |
| TenorClef | /repos/vexrypt-rgb/TenorClef | 200 | contents/EntityVer.java、LivingEntityVer.java?ref=main | 200 | ok |
| commit 归属 | /repos/cabaletta/baritone/commits/23723891 | 200 | /repos/vexrypt-rgb/Ostinato/commits/23723891 | 200 | 同一对象 |
| jar 下载 | /repos/vexrypt-rgb/Ostinato/releases?per_page=5 | 200 | github.com/…/ostinato-mc26.3-unoptimized-fabric-1.29.0-beta.2.jar | 403 `policy_default_denied`（body: "No policy rule matched the request"） | blocked_by_policy，≠不存在 |

javap 未执行：jar 字节下载被策略拒绝，沙盒无 javap 可用产物。所有签名结论均为**源码级**逐字比对，JSON 中 `method` 字段已标注；Ostinato jar 的 sha256 只写 Releases API `assets[].digest` 返回值（GitHub 官方摘要），明确标记「非本地实测」，待 Runner 下载后复算。

## 二、补丁签名基线（MiranCZ 1.21.4 @ daddf21733b0）

四个 patch 共 1,292 行（0001=292、0002=573、0003=376、0004=51），`diff --git` 头 18 条：16 个 Java 文件（1 新增 + 15 修改）+ `build.gradle` + `gradle.properties`。B 报告「16 个源文件」指 Java 部分，构建脚本 2 个需另计，故全量影响面是 18 个文件。

- 0001 新增 `baritone.altoclef.AltoClefSettings`（`src/main/java`），单例 + 16 个私有字段 + 41 个 public 方法，完整签名见 JSON `patch_baseline.AltoClefSettings.methods_public`。核心分组：避让（`avoidBlockBreak/avoidBlockPlace/shouldAvoidBreaking/shouldAvoidPlacingAt`）、强制通行与工具（`canWalkOnForce/shouldForceUseTool/shouldForceSaveTool`）、交互暂停（`isInteractionPaused/setInteractionPaused`）、液体与沙（`allowSwimThroughLava/treatSoulSandAsOrdinaryBlock/configurePlaceBucketButDontFall`）、启发式（`applyGlobalHeuristic`）、受保护物品（`protectItem/isItemProtected`）、四把 mutex getter。
- 0002 在 `IBuilderProcess` 只加两行：`void popStack();` 与 `boolean isFromAltoclefFinished();`；`RayTraceUtils` 加 `public static ClipContext.Fluid fluidHandling = ClipContext.Fluid.NONE;` 并把 `clip()` 里的硬编码 `ClipContext.Fluid.NONE` 换成该字段；其余 11 个 main 源文件全是 `AltoClefSettings.getInstance()` 调用注入。
- 0003 只改 `BuilderProcess`：`pushState()` 压 16 项、`popStack()` 逆序弹 16 项后再次 `pushState()`。此处更正 B 报告口径——B 写「15 个私有字段」，逐行数 `approxPlaceable, ticks, incorrectPositions, name, schematic, realSchematic, origin, paused, layer, numRepeats, observedCompleted, active, missing, schemSize, fromAltoclefFinished, fromAltoclef` 共 **16** 项。
- 0004 **确实改 mod_version**：`mod_version=1.13.0` → `mod_version=1.21.4`，同时把 `build.gradle` 里 `git describe` 自动探测版本号的 12 行删成 `version = rootProject.mod_version`。语义是「按 MC 版本固定产物坐标」而非 Baritone 功能补丁，26.x 上游已换 Unimined 多 loader 构建，此 patch 全线丢弃。

## 三、Ostinato（vexrypt-rgb/Ostinato）逐字比对

分支头（实测）：`1.21.4`=d9320bcf、`1.21.11`=c622bbe4、`26.3`=fa5622d6、`main`=40b4716c。`AltoClefSettings` 位于 `src/main/java/baritone/altoclef/`，与 MiranCZ 同包同路径；1.21.11/26.3/main 三分支的 41 个 public 方法与 MiranCZ **逐字一致**，另多两个 public 快照方法 `forceWalkOnSnapshot()` / `forceAvoidWalkThroughSnapshot()` 和一个 private `anyMatch(...)`。即 Ostinato 是 MiranCZ  API 的向后兼容超集：AltoClef 侧调用零改动可编；反向不成立（用了快照方法就回不到 MiranCZ jar）。唯一细节差异：`_instance` 在 1.21.11/26.3 非 final、main 为 `static final`。

`IBuilderProcess`（`src/api/java/...`）：26.3 第 113 行 `void popStack()`、第 115 行 `boolean isFromAltoclefFinished()`，与 MiranCZ 逐字一致；1.21.11 分支在第 119 行另有 default 别名 `isFromDrivingModFinished()`（26.3 分支已移除）。I-12 对 Ostinato 路径闭环。

`BuilderProcess`：**不是** MiranCZ 的 16 字段版，而是 17 字段版——`pushState()` 末尾多压 `RegionGuard regionGuard`（Ostinato 自有 `buildRegion` 分区建造），`popStack()` 首个弹出即 `regionGuard`。这是对 Ostinato 基座最重要的一条操作约束：**禁止把 0003 重打到 Ostinato**，否则栈序整体错位、静默恢复错字段。正确做法是直接用 Ostinato 自带实现，0003 只在 cabaletta 基线上使用。

Ostinato 26.3 已内含其余全部 hooks：`RayTraceUtils.fluidHandling`（:34/:64，与 0002 逐字一致）、`ToolSet` :168 `shouldForceSaveTool` / :240 `shouldForceUseTool`、`InventoryBehavior` :60/:85/:127/:198 四处 `isInteractionPaused` + protected 过滤、`CalculationContext` :117-148 把 walk 谓词改为**快照**读取（规避并发 CME，这是 MiranCZ 原版直接返回 List 的隐患，Ostinato 已修）、`PathExecutor`:100、`MovementHelper`:316/436、`MovementDescend`:226、`MovementFall`:495、`MineProcess`:71/74/81、`MovementTraverse`:307/425/441/444 全部注入。`EndPortalFrameBlock` / `EndPortalBlock` instanceof 在 26.3 仍是 `net.minecraft.world.level.block.*` 同名类，未失效。

Release：`v1.29.0-beta.2` 提供 `ostinato-mc26.3-unoptimized-fabric-1.29.0-beta.2.jar`（API digest `c83a5549…324de`）、`ostinato-mc1.21.11-unoptimized-fabric-1.21.0.jar`（`73aa376d…e80ecc56cf`），另有 api/standalone/module 变体。TenorClef 用的 `ostinato-mc26.3-unoptimized-fabric-*` 命名与本轮一致。

## 四、23william90/baritone-26.3（I-36）

仓库名确认即 `23william90/baritone-26.3`（非 fork、未归档），唯一分支 `26.3`，默认分支同为 `26.3`，最后推送 **2026-10-03T19:59:55Z**，头提交 `42ef2d0a5a69`「feat: Add legit camera movement, smooth look hijacking, and AltoClef support for Minecraft 26.3 Fabric」。`gradle.properties`：`mod_version=26.3-SNAPSHOT`、`minecraft_version=26.3`、`java_version=25`、`fabric_version=0.19.5`、`available_loaders=fabric`。

README 的「AltoClef support」名副其实但有边界：`AltoClefSettings` 存在且 41 个 public 方法**逐字一致**（注意它放在 `src/api/java/baritone/altoclef/`，与 Ostinato 的 `src/main` 位置不同；包仍是 `baritone.altoclef`，运行时类名一致，只影响自建时的 sourceSet 归属），`_instance` 为 `static final`、集合字段均 final，无 Ostinato 的两个快照方法。但 `IBuilderProcess` **没有** `popStack()` / `isFromAltoclefFinished()`，`BuilderProcess` 无 `stateStack/fromAltoclef/protectedItems`（原版 26.3 形态），`RayTraceUtils` 第 62 行仍硬编码 `ClipContext.Fluid.NONE`、无 `fluidHandling` 字段；`InventoryBehavior` 有 `isInteractionPaused` 四处但无 protected-item 过滤；`ToolSet` 无 force-save/force-use 钩子。

裁决：AltoClef `src/main` 对 `IBuilderProcess/popStack/isFromAltoclefFinished` 零引用（G 实测），故 23william90 **不会让 AltoClef 编译失败**，缺的是 builder 运行时状态保存与 raytrace fluid 控制语义，需重打 0002 的对应 hunk + 整块 0003。加上无 Release、仅 SNAPSHOT、最后推送距今约 70 天，定位为「Ostinato 的备选/对照基座」，不作主路径。I-36 从「未核实」降为「源码级已核，javap 待 Runner」。

## 五、getPos 改名与 23723891（I-13 / I-14）

cabaletta 分支头实测：`1.21.10`=fc27736d、`1.21.11`=d0a86df4、`26.3`=5bb372ef，与 B 报告记录的 merge 链一致。

Baritone 侧：cabaletta 1.21.10 / 1.21.11 / 26.3 的 `MovementTraverse`、`CalculationContext`、`MovementHelper`、`IPlayerContext`、`BaritonePlayerContext` 中 `Entity.getPos()` 与 `getEntityPos()` 调用数**均为 0**，位置一律走 `position()` / `playerFeet()`。含义是 getPos 改名对「Baritone 侧补丁」零影响，全部风险集中在 AltoClef `src/main` 的 149 处 / 64 文件（G 实测），与 TenorClef 只改 `EntityVer.java` +10 行即消掉 206/255 错误的事实吻合。

MC 侧：TenorClef `EntityVer.java:80-86` 原文注释「Yarn renamed Entity.getPos() to getEntityPos() in 1.21.11 (older versions keep getPos())」，@Pattern 阈值 `//#if MC >= 12111`；`LivingEntityVer` 另有 `MC >= 12111` 的 `getEquippedItems/getHandItems/getArmorItems` 重建与 `MC >= 260000` 的 `swing(hand, SwingAnimation.DEFAULT, false)` 分支。结合 cabaletta 1.21.10 分支自身零 `getEntityPos` 调用，结论：**改名首现于 1.21.11，1.21.10 仍为 getPos()**。证据等级为源码级强间接（TenorClef 已在 1.21.11/26.3 实编验证该阈值），若要升为实编实证仍需 `./gradlew :1.21.10:compileJava`（零错误即定案）——本 Agent 未执行，JSON 中保留 `需 :1.21.10:compileJava`。

`23723891` = `23723891da460ef15797b02fe5b385b0c5b163cc`，message「Merge branch '1.21.10' into 1.21.11」，2026-08-31T21:37:51Z。在 `cabaletta/baritone` 与 `vexrypt-rgb/Ostinato` 两个仓库的 `/commits/<sha>` 均返回 200 且为同一对象（Ostinato 承袭 cabaletta 历史）。因此 B 报告「该 SHA 实为 Ostinato 提交、不是 cabaletta 的」应更正为：**它是两仓库共享历史中的同一 commit，是 cabaletta 1.21.11 历史里的祖先，但不是分支头**（cabaletta 1.21.11 当前头为 d0a86df4，同为 Merge 1.21.10 into 1.21.11）。锁 commit 时写 `cabaletta/baritone @ 23723891` 是合法可拉取的，只是会停在 1.21.11 分支的中途而非头部。

## 六、26.x 高危补丁点复判（对应 I-39 / I-40 / I-41）

关键发现是 cabaletta 26.3 的 `BuilderProcess` 字段表与 1.21.10/1.21.11 **完全一致**（incorrectPositions、observedCompleted、name、schematic、realSchematic、origin、ticks、paused、layer、numRepeats、approxPlaceable 全在，无 region/schematic API 重构），`MineProcess.internalMiningGoal(BlockPos, CalculationContext, List<BlockPos>)`、`InventoryBehavior.throwaway(boolean, Predicate, boolean)` 三参重载、`ToolSet` 工具选择方法签名亦未变。这说明 B 报告基于「26.x 上游 BuilderProcess 支持 region build / schematic API 演进」给出的「popStack 高风险」判断在 cabaletta 26.3 上**不成立**，真正做了 region 扩展的是 Ostinato（RegionGuard），而 Ostinato 上我们本就不重打 0003。

| 补丁点 | cabaletta 26.3 实际形态 | Ostinato 26.3 | 23william90 | 复判风险 |
|---|---|---|---|---|
| BuilderProcess popStack | 无该机制，15 个上游字段齐备，0003 可原样 rebase | 已含 17 字段版，禁重打 | 无，需整块重打 | 高→中（cabaletta）/ 禁用（Ostinato） |
| MovementTraverse portal | EndPortalBlock/EndPortalFrameBlock instanceof 仍在，同名同类 | 保留并叠加 canWalkOnEndPortal | 同 cabaletta | 中高→低，仅改 import 包路径 |
| RayTraceUtils.fluidHandling | 仍硬编码 ClipContext.Fluid.NONE，单行 hunk 可套 | 已含，跳过 | 无，需重打 | 中→低 |
| InventoryBehavior | onTick 单行上下文一致；throwaway 三参仍在 | 已含 +protected 过滤 | 有 pause 无 protected 过滤 | 中 |
| ToolSet | 无 hook，两处 hunk 上下文稳定 | 已含 :168/:240 | 无，需重打 | 中→低 |
| CalculationContext/PathExecutor/Movement* | 无 hook，可机械 rebase，但需把 List 读取改快照 | 已快照化 | 无 | 中（并发非签名） |
| MineProcess break-avoid | internalMiningGoal 签名未变，可原样套 | 已含 | 无 | 低 |
| 0004 Properties | Unimined 构建已重构，丢弃 | 丢弃 | 丢弃 | 无 |

Mojmap 的影响被高估了：Baritone 自身（`baritone.*` 包）不参与 MC remap，G 表 8 的 17 个文件 import 零改动；补丁内需要改的只有 MC 类的 import 路径（`net.minecraft.block.*` → `net.minecraft.world.level.block.*`，`ClipContext` 在 `net.minecraft.world.level`），属机械替换。真正的 26.x 成本仍在工具链（JDK 25、Unimined、非 remap loom）与 AltoClef 侧 Mixin 目标方法名（I-43，本 Agent 未核）。

## 七、26.x 补丁移植签名差异表与 1.21.11 可复用清单

差异表（完整 9 行见 JSON `signature_diff_table_26x`）：

| 符号 | MiranCZ 1.21.4 | cabaletta 26.3 | Ostinato 26.3 | 23william90 26.3 |
|---|---|---|---|---|
| AltoClefSettings 41 方法 | 基线 | missing | 一致 +2 快照法 | 一致，无额外（在 src/api） |
| IBuilderProcess.popStack | void | missing | void 一致 | missing |
| IBuilderProcess.isFromAltoclefFinished | boolean | missing | boolean 一致 | missing |
| BuilderProcess 栈深 | 16 | 无字段 | 17（+RegionGuard） | 无字段 |
| RayTraceUtils.fluidHandling | static ClipContext.Fluid | missing | 一致 | missing |
| ToolSet force-save/use | 2 处 | missing | 一致 | missing |
| InventoryBehavior pause | onTick+throwaway | missing | 一致+protected | 仅 pause |
| Entity 位置方法 | getPos() | getEntityPos()（MC 侧） | 同左 | 同左 |
| 0004 mod_version | 1.13.0→1.21.4 | Unimined 重构 | 自有发布流程 | 26.3-SNAPSHOT |

可在 1.21.11 **直接复用**（无需重写，仅机械 rebase 或跳过）：

1. 0001 整文件 —— cabaletta 1.21.11 原样套用；Ostinato 1.21.11 已含超集，跳过。
2. 0002 的 IBuilderProcess 两方法 —— Ostinato 1.21.11 已含（多一个 default 别名），cabaletta 原样重打。
3. 0002 的 RayTraceUtils 单行 —— cabaletta 1.21.11 逐字可套（`ClipContext` 已在 `net.minecraft.world.level`），Ostinato 跳过。
4. 0002 的 InventoryBehavior / ToolSet / MineProcess / PathNode / PathExecutor / MovementHelper / MovementDescend / MovementFall / MovementTraverse / CalculationContext 各注入点 —— cabaletta 1.21.11 上下文与 1.21.4 逐行一致，建议直接抄 Ostinato 的快照化写法规避 CME。
5. 0003 BuilderProcess —— cabaletta 1.21.11 原样可套（字段表一致）；Ostinato 1.21.11 已含 17 字段版，**禁止重打**。
6. 0004 —— 丢弃，在自身 build 固定 `mod_version=1.21.11`。
7. AltoClef src/main —— 必须套 TenorClef `EntityVer.getPos()` @Pattern（`MC>=12111 → getEntityPos()`），149 处改走 `EntityVer.getPos(...)`；同步采用 `LivingEntityVer` 的 1.21.11 分支。1.21.10 节点沿用 `getPos()` 分支，无需额外代码。

## 八、闭环状态与卡点

已闭环（源码级，可直接使用）：补丁签名基线全量（0001 的 41 方法、0002 的两接口方法 + fluidHandling、0003 的 16 字段栈序、0004 改 mod_version 的结论）；Ostinato 四分支头与 AltoClefSettings/IBuilderProcess/BuilderProcess/RayTraceUtils/ToolSet/InventoryBehavior/CalculationContext 等签名（I-11 源码级、I-12 闭环）；23william90 仓库名/分支/最后推送/API 差异（I-36 源码级）；cabaletta 三分支头与 23723891 归属更正（I-14 闭环）；26.x 七个高危补丁点的真实形态与风险重判（I-39/I-40/I-41 对 cabaletta 与 Ostinato 两条路径均闭环）。

仍 blocked / 需他人接续：

- I-11/I-12/I-36 的 **javap 实证**：jar 下载 403 `policy_default_denied`，须在 GitHub Runner 下载后 `javap -p`，并复算 sha256 与 API digest `c83a5549e5c6b0b39ad06e43c3c5d87deba475eb107f339e5aa05d2b886324de` 比对。当前所有签名结论标注「源码级」，不得写成「javap 已验证」。
- I-13 的实编定案：需 `./gradlew :1.21.10:compileJava`（零错误即确认 getPos 改名起于 1.21.11）。
- Ostinato `main` 分支对应的 MC 版本串未逐一读取（TenorClef 称 26.3 走 main，但 26.3 分支签名已验证一致）；建议锁 `26.3` 分支头 `fa5622d66de802580a937defab676b365710c53f` 防 main 漂移。
- I-43（14 个 Mixin 目标方法名的 Mojmap 名）不在本 Agent 范围，仍未核。
- 本 Agent 未执行任何编译、未下载任何 jar、未改除本文件与 JSON 外的任何文件。

## 引用来源（本轮实际端点）

[1] https://api.github.com/repos/MiranCZ/baritone_altoclef/contents/patches/0001-Add-altoclef-options.patch?ref=1.21.4
> public static AltoClefSettings getInstance()

[2] https://api.github.com/repos/MiranCZ/baritone_altoclef/contents/patches/0002-AltoClef-changes.patch?ref=1.21.4
> +    void popStack();
> +    boolean isFromAltoclefFinished();

[3] https://api.github.com/repos/MiranCZ/baritone_altoclef/contents/patches/0003-BuilderProcess-changes.patch?ref=1.21.4
>         this.fromAltoclef = (boolean) stateStack.pop();

[4] https://api.github.com/repos/MiranCZ/baritone_altoclef/contents/patches/0004-Properties-changes.patch?ref=1.21.4
> -mod_version=1.13.0
> +mod_version=1.21.4

[5] https://api.github.com/repos/vexrypt-rgb/Ostinato/contents/src/main/java/baritone/altoclef/AltoClefSettings.java?ref=26.3
> public List<Predicate<BlockPos>> forceWalkOnSnapshot()

[6] https://api.github.com/repos/vexrypt-rgb/Ostinato/contents/src/api/java/baritone/api/process/IBuilderProcess.java?ref=26.3
>     void popStack();
>     boolean isFromAltoclefFinished();

[7] https://api.github.com/repos/vexrypt-rgb/Ostinato/contents/src/main/java/baritone/process/BuilderProcess.java?ref=26.3
>         this.regionGuard = (RegionGuard) stateStack.pop();

[8] https://api.github.com/repos/vexrypt-rgb/Ostinato/releases?per_page=5
> "name": "ostinato-mc26.3-unoptimized-fabric-1.29.0-beta.2.jar"
> "digest": "sha256:c83a5549e5c6b0b39ad06e43c3c5d87deba475eb107f339e5aa05d2b886324de"

[9] https://api.github.com/repos/23william90/baritone-26.3
> "description": "Modernized Baritone fork for Minecraft 26.3 on Fabric with legit camera movement, smooth rotations, and AltoClef support",
> "pushed_at": "2026-10-03T19:59:55Z"

[10] https://api.github.com/repos/23william90/baritone-26.3/contents/src/api/java/baritone/altoclef/AltoClefSettings.java?ref=26.3
> package baritone.altoclef;

[11] https://api.github.com/repos/23william90/baritone-26.3/contents/src/api/java/baritone/api/utils/RayTraceUtils.java?ref=26.3
> return entity.level().clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity));

[12] https://api.github.com/repos/cabaletta/baritone/commits/23723891
> "sha": "23723891da460ef15797b02fe5b385b0c5b163cc",
> "message": "Merge branch '1.21.10' into 1.21.11",

[13] https://api.github.com/repos/cabaletta/baritone/contents/src/api/java/baritone/api/utils/RayTraceUtils.java?ref=26.3
> import net.minecraft.world.level.ClipContext;

[14] https://api.github.com/repos/cabaletta/baritone/contents/src/main/java/baritone/process/BuilderProcess.java?ref=26.3
>     private List<BlockState> approxPlaceable;

[15] https://api.github.com/repos/vexrypt-rgb/TenorClef/contents/src/main/java/adris/altoclef/multiversion/entity/EntityVer.java?ref=main
> /** Yarn renamed Entity.getPos() to getEntityPos() in 1.21.11 (older versions keep getPos()). */
>     private static Vec3d getPos(Entity entity) {
>         //#if MC >= 12111
>         //$$ return entity.getEntityPos();
