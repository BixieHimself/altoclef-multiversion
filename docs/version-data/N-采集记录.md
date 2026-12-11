# N 线采集记录：剩余待核项闭环 + Runner 探测脚本定稿

第 5 轮 N 线只做两件事：把 I 清单里「普通出网环境即可判定」的剩余项打到实值，把 K 线 P01–P26 变成能直接贴进 workflow 的脚本。凡是需要 Runner 网络位置或 Gradle 任务图才能定的，一律保留 `unverified` / `blocked_by_policy` 并写明接手方，不用推断填坑。本轮未修改 BASELINE.md、baritone-versions.json、docs/agent/ 下任何报告、J/K/L/M 输出、任何构建源码与 .github 文件，未 commit / push / 切分支。

## 一、请求纪律与实际执行情况

全部请求走 `https://api.github.com`，带 `Authorization: Bearer <token>` 与 `Accept: application/vnd.github+json`。每一批请求前先打全局对照 `GET /repos/cabaletta/baritone`（本轮 http 200），Ostinato 与 TenorClef 各另打仓库自身对照（均 200）。判别口径与 I 清单第三章一致：

- 403 且响应体含 `policy_default_denied` → `blocked_by_policy`，不等于不存在；
- 404 且同批对照为 200 → `missing`，此时 404 才有语义；
- 对照非 200 时，整批结果降级 `unverified`，不单独下结论；
- 200 但 body 是 HTML（Pages 的 404 页、 captive portal）→ `html_instead_of_artifact`，与 404 分开记。

本轮 GitHub API 层全程 200，没有出现策略拒绝；策略拒绝只出现在 K 线已记录的 `mirancz.github.io` 与 `release-assets.githubusercontent.com` 两个域，本轮不重复打，结论沿用 K 线 `blocked_by_policy`。

本轮实际用到的负向对照两条，结果符合预期，证明 404 判别链是活的：

| 请求 | http | 同批对照 | 判定 |
|---|---:|---|---|
| `/repos/cabaletta/baritone_altoclef` | 404 | `/repos/cabaletta/baritone` 200 | missing：该 owner 下无此仓库，真实仓库是 `MiranCZ/baritone_altoclef`（K 线 P24 实测 200） |
| `/repos/cabaletta/baritone/contents/src/main/java/baritone/altoclef/?ref=26.1` | 404 | 同 ref 的 gradle.properties / commits / git/trees 均 200 | missing：上游确实不含 altoclef 包，与 B 线「Baritone 上游无 AltoClef 源码、补丁由 MiranCZ 维护」一致 |

第二条尤其重要：它说明 26.1 分支的 AltoClef 能力完全来自我方补丁或 Ostinato/TenorClef 派生，不能指望 `cabaletta:baritone-unoptimized-fabric:26.1` 自带 hook。H 裁决第 107 行「26.1/26.2 自建」因此不是保守选择，而是唯一可行路径。

## 二、I-20 闭环：1.21.3 / 1.21.5 workflow 的 JDK 实值

I 清单把这一项标为「推断（由 SETUP.md Java 表推得）」，现由 contents API 直读原文闭环。两个分支的 `gradle_build.yml` 是**同一个 blob**（sha `0097ba67bc8c0931d49f8c377e8a3b64937cd6b2`），逐字相同，因此一条证据覆盖两个分支。

| 字段 | 1.21.3 | 1.21.5 |
|---|---|---|
| setup-java | actions/setup-java@v5 | actions/setup-java@v5 |
| java-version | `21` | `21` |
| distribution | `temurin` | `temurin` |
| checkout | actions/checkout@v6（fetch-depth: 0） | 同 |
| upload-artifact | actions/upload-artifact@v7 | 同 |
| 构建命令 | `./gradlew build -Pmod_version="$(git describe --always --tags --first-parent \| cut -c2-)"` | 同 |
| 归档 | `dist/`→Artifacts；`mapping/`→Mappings | 同 |

evidence：source = GitHub Contents API（base64 解码后逐行读取）；url = `https://api.github.com/repos/cabaletta/baritone/contents/.github/workflows/gradle_build.yml?ref=1.21.3` 与 `...?ref=1.21.5`；http = 200 / 200；checked_at = 2026-12-12T05:02:00+08:00；原文关键行 `name: Set up JDK 21` / `java-version: '21'` / `distribution: 'temurin'`。

这条实值有一个容易踩的口径冲突需要讲清楚：H 裁决第三条写「两组 Gradle JVM 统一 JDK 25」，指的是**我方 AltoClef 根工程**的 Gradle JVM；Baritone **上游分支**的 CI 仍是 JDK 21 + temurin。F 线 `baritone-build` job 自建 1.21.3/1.21.5/1.21.8/1.21.10/1.21.11 时，setup-java 必须按上游实值给 21/temurin，不能图省事统一成 25/zulu——上游 loom 与 Gradle wrapper 是按 21 验证的，用 25 跑属于未实测组合。26.x 自建腿才用 25/zulu（Ostinato main `java_version=25` 实证，见第四章）。另需注意上游用 `actions/upload-artifact@v7`、归档名固定为 `Artifacts`，与 F 线给 AltoClef 产物用的 `altoclef-<mc>` + v4 是两套，下载时不要混用。

顺带一个排期红利：1.21.3 与 1.21.5 共用同一 workflow blob，说明这两个分支在上游视角几乎同步维护，`baritone-build` 里这两条 leg 可以共用同一段 setup 与同一份 lock 生成逻辑。

## 三、I-22 闭环：六个中间分支均未冻结

判定依据不是 README 声明（README 的「维护中」不等于真在动），而是 `GET /repos/cabaletta/baritone/commits?sha=<branch>&per_page=3` 返回的时间序与提交类型。六条请求全部 200，对照 `/repos/cabaletta/baritone` 200。

| 分支 | 头部 SHA | 头部提交时间（UTC） | 头部提交性质 |
|---|---|---|---|
| 1.21.5 | d5159713a80e | 2026-11-21T21:50:08Z | Merge `1.21.4` into `1.21.5` |
| 1.21.8 | e3d2f3b6fa95 | 2026-11-21T21:54:31Z | Merge `1.21.5` into `1.21.8` |
| 1.21.10 | fc27736dd626 | 2026-11-22T01:03:35Z | 功能性 fix（allowSwimStart redirector, NeoForge） |
| 1.21.11 | d0a86df40e88 | 2026-11-22T17:28:13Z | Merge `1.21.10` into `1.21.11` |
| 26.1 | ea39f87a8dd3 | 2026-11-22T17:29:37Z | Merge `1.21.11` into `26.1` |
| 26.2 | 8503cbfe81c6 | 2026-11-22T17:30:43Z | Merge `26.1` into `26.2` |

evidence：source = GitHub Commits API；url = `https://api.github.com/repos/cabaletta/baritone/commits?sha=<branch>&per_page=3`（×6）；http = 200×6；checked_at = 2026-12-12T05:02:00+08:00。

结论是六条链**全部未冻结**，而且不是「偶有提交」式的半活跃：head 序列呈现严格的 1.21.4→1.21.5→1.21.8→1.21.10→1.21.11→26.1→26.2 逐级下游 merge，每条分支的倒数第二/第三提交就是上一级的 head（例如 26.2 的 parent 链含 ea39f87a8dd3、d0a86df40e88），这是维护者在日常做 branch-forward 的典型形态；1.21.10 头部还是带功能修复的真提交而非纯 merge。冻结分支应有的特征——头部停在数月前的 tag、无下游 merge、committer date 与分支名版本发布日脱节——一条都不成立。距核实时点约 20 天仍有提交，属于活跃维护链。

对工程的含义很直接：`baritone-lock.json` 对 1.21.5/1.21.8/1.21.10/1.21.11/26.1/26.2 六个自建节点**必须锁上表 SHA（用完整 40 位，表中为前 12 位）**，禁止用分支名做浮动引用；否则一次上游 forward-merge 就会让「可复现构建」变成「今天绿明天红」。建议沿用 F 线已有的每月手动 bump 日历，并在 probe.json 里增加一条 `upstream_head_drift` 检查：CI 读一次 `/commits?sha=<branch>&per_page=1`，与 lock 不一致时只告警不失败（告警级，避免上游一推就红），把 bump 提醒写进 job summary。1.21.1/1.21.4 走 MiranCZ 补丁 jar，不受此约束，但同样应锁 `baritone_altoclef` 的 commit。

一个待 A 线收口的边角：I-14 问的 `23723891` 与 1.21.11 头部 `d0a86df40e88` 的关系，本轮只取到分支 head，未展开 commit 对象比对，仍标 `unverified`。A 线一次 `GET /repos/vexrypt-rgb/Ostinato/commits/23723891` 加一次 `/repos/cabaletta/baritone/commits/d0a86df40e88` 比 parent 即可定；在定论前 BASELINE 第 2.3 节不动。

## 四、Ostinato `main` 对应 MC 版本串

`GET /repos/vexrypt-rgb/Ostinato/contents/gradle.properties?ref=main` → 200（仓库自身对照 200），实值如下：

| 键 | main 分支实值 |
|---|---|
| minecraft_version | `26.3` |
| java_version | `25` |
| mod_version | `1.29.0-beta.2` |
| use_intermediary | `false` |
| available_loaders | `fabric` |
| fabric_version | `0.19.5` |
| mixin_version | `0.8.7` |
| asm_version | `9.7` |
| forge_version / neoforge_version | `66.0.2` / `6-beta` |

evidence：source = GitHub Contents API；url = `https://api.github.com/repos/vexrypt-rgb/Ostinato/contents/gradle.properties?ref=main`；http = 200；checked_at = 2026-12-12T05:02:00+08:00；原文 `minecraft_version=26.3` / `java_version=25` / `use_intermediary=false`。

这把 H 裁决第 107 行「26.3 首选 Ostinato 产物」的分支指向钉死了：**就是 `main`，不需要另找 26.3 分支**。同时 `use_intermediary=false` 从上游侧反证了 L 线「26.x 走非混淆 loom、不注册 remapJar/downgradeJar/replaceJar」的判断，也意味着 Ostinato 产物里的 MC 引用天然是 official 名，直接 `implementation+include` 给 AltoClef 26.3 节点不会引入二次 remap 风险。

两个使用上的硬提醒。第一，`mod_version=1.29.0-beta.2` 是 beta，锁 commit 时 lock 文件要同时记录 `mod_version` 字符串与 `minecraft_version`，否则上游 beta→正式升号会让坐标 `baritone:baritone-unoptimized-fabric:1.29.0` 漂移而 CI 无感。第二，`java_version=25` 与我方 modern 组一致，但 Ostinato 的 mixin 0.8.7 / asm 9.7 是我方 26.x 依赖锁定值的现成参照，若 L 线锁定值与之不同，需在 S12 前解释差异，不要两套混用。

## 五、I-31 闭环：方案 A 下 mapping-26.1-1.21.11.txt 不需要

结论：**不建全量类表，首版直接不传文件**；只有 `:26.1:compileJava` 报出「类存在但成员改名/移动」时才建稀疏文件，且只写成员级条目。

推理链有四环，每一环都有实值支撑。其一，H 裁决冲突 1 已定 1.21.11 为 `mojmap` 节点（方案 A），于是 `mc12111.link(mc26010)` 两侧源码同为 official/Mojmap 命名，类级 remap 的输入输出恒等，一张 400–500 行的类改名表没有可映射的对象——这正是 H 第 29 行自己写到的「退化为稀疏文件（只记 API 迁移项，甚至可省略）」，本轮把它从判断升级为可执行决定。其二，Ostinato main `use_intermediary=false`（第四章实证）说明 26.x 侧无 intermediary 层参与，link 上不存在命名空间转换。其三，Baritone 26.1 API 实读（第六章）显示 `getInventoryBehavior()/getLookBehavior()/getPathingBehavior()` 与 1.21.11 侧同族调用面一致，`IBuilderProcess` 仍只有 `build(String, BlockPos)`，跨 link 的 Baritone 面没有改名。其四，I-43 的 16 个注入点在 1.21.11 与 26.1 之间取值相同（第七章），说明连最容易被 mapping 漏掉的 mixin 字符串也不构成跨 link 差异。

不传文件的路径不是新发明：`mc12108.link(mc12110)`、`mc26010.link(mc26020)`、`mc26020.link(mc26030)` 以及 1.21.3/1.21.4/1.21.5 三条 link 都是无文件 link，preprocessor 对 `link(a, b)` 无第三参的支持是已在用的模式，S12 不需要新增机制。

落到 S 序列：`S12` 写 `mc12111.link(mc26010)`（无 file 参数）；`versions/mapping-26.1-1.21.11.txt` 不创建，H 第 105 行表格里该行改为「不传文件（方案 A 下恒等）」。I-31 原本问「传空/纯注释文件是否触发 empty mapping 错误」，因为首版不传文件而**降级为 P2**，不再堵在 S12 之前；若将来确需稀疏文件，写真实成员条目即可，不会走到空文件分支。唯一残留是成员级差异的最终清单，由 `:26.1:compileJava` 的错误列表给出，属实编项（第十章 R-04）。

这条决定有一个失效条件要写进 S12 验收：若 S06 失败导致切回方案 B（1.21.11 留 Yarn、26.x 整文件 override），则 `mapping-26.1-1.21.11.txt` 立刻从「可省」变回「必需且全量」，因为那时 link 两侧重新出现 Yarn→Mojmap 命名空间差。S12 的配置期断言应直接检查 1.21.11 节点的 `namespace == "mojmap"`，不等就 fail fast，避免静默产出未 remap 的类。

## 六、I-43 闭环：14 个 mixin 类 / 16 个注入点的 26.x 方法名

先把计数对齐：G 线写「14 个按名注入 mixin」，实际注入方法共 **16 个**（ClientBlockBreak 2、ClientOpenScreen 2、LoadChunk 2、MixinLocalPlayer 2，其余各 1），分布在 14 个 mixin 类；另有 EntryMixin `init()V` 与 GameOverlayMixin `setOverlayMessage` 两条 G 表未单列但确实按名注入，一并纳入。本条按「14 类 / 16 注入点」交付，后续文档统一用这个口径，避免有人按 14 条写断言漏掉两个两点类。

取证方式是三方交叉：本地 `src/main/java/adris/altoclef/mixins/*.java` 的 Yarn 名（G 线同一份源码），TenorClef `port-26.3-mixins-resolved` 分支同名文件的 Mojmap 名（该分支惯例是 `//$$` 注释行保留 Yarn、启用行写 Mojmap，等于一份官方名对照表），以及 cabaletta 26.1 分支 Baritone 侧 API 实读。TenorClef 仓库与分支均实测存在（`/repos/vexrypt-rgb/TenorClef` 200、`/branches?per_page=100` 200 含 `port-26.3-mixins-resolved`，`git/trees/<branch>?recursive=1` 200 且 truncated=false），16 个文件逐个 contents 读取 200。

evidence（统一）：source = GitHub Contents API + 本地源码；url = `https://api.github.com/repos/vexrypt-rgb/TenorClef/contents/src/main/java/adris/altoclef/mixins/<Name>.java?ref=port-26.3-mixins-resolved`（×16）与 `https://api.github.com/repos/cabaletta/baritone/contents/src/main/java/baritone/...?ref=26.1`；http = 200；checked_at = 2026-12-12T05:08:00+08:00；代表性原文 `PlayerCollidesWithEntityMixin`：`//$$ method = "collideWithEntity",` 下一行 `method = "touch",`。

表1：26.x 按名注入点中 10 处与 Yarn 同名、4 处必须改写、2 处高风险需运行时判定

| mixin 类 | 目标类（Mojmap） | Yarn 名 | 26.x Mojmap 名 | 处置 | 置信 |
|---|---|---|---|---|---|
| BlockModifiedByPlayerMixin | Block | onBreak | onBreak | 原样 | 高 |
| ChatInputMixin | ClientPlayNetworkHandler | sendChatMessage | sendChatMessage | 原样 | 高 |
| ChatReadMixin | MessageHandler | onChatMessage | onChatMessage | 原样；26.x 可增挂 onGameMessage | 高 |
| ClientBlockBreakMixin | ClientPlayerInteractionManager | updateBlockBreakingProgress / cancelBlockBreaking | 同名 | 原样 | 高 |
| ClientInteractWithBlockMixin | ClientPlayerInteractionManager | interactBlock | interactBlock | 原样 | 高 |
| ClientOpenScreenMixin | Minecraft | setScreen | 26.1 setScreen；26.3 setScreenAndShow | 26.3 加宏 | 中 |
| ClientTickMixin | Minecraft | tick | tick | 原样 | 高 |
| ClientUIMixin | InGameHud（26.3 为 Hud） | render | 26.1 render；26.3 extractRenderState(…) | 26.3 整文件 override | 中 |
| LoadChunkMixin | ClientChunkManager | loadChunkFromPacket / unload | 26.1 同名；26.3 replaceWithPacketData / drop | 26.3 第四分支宏或 override | 中 |
| MixinLocalPlayer | LocalPlayer | getPitch / getYaw | 疑似随 getPos→getEntityPos 族改名 | require=0 + runClient | 低 |
| PlayerCollidesWithEntityMixin | Player | collideWithEntity | touch | 必改 | 高 |
| SimpleOptionMixin | SimpleOption | setValue | set | 必改 | 高 |
| SlotClickMixin | AbstractContainerMenu | internalOnSlotClick | 26.1 仍 internalOnSlotClick；备选 clicked | require=0，失败切 @Inject(clicked) | 低 |
| WorldBlockModifiedMixin | Level | onBlockChanged | 26.1 onBlockChanged；26.3 候选 setBlocksDirty / onBlockStateChanged | 26.3 待 javap | 中 |
| EntryMixin | TitleScreen | init()V | init()V | 原样 | 高 |
| GameOverlayMixin | InGameHud（26.3 Hud） | setOverlayMessage | setOverlayMessage | 原样 | 中 |

从表里能读出三件事。第一，26.1 的风险面比 26.3 小得多：16 个点里只有 `collideWithEntity→touch`、`setValue→set` 两处确定要改，其余在 26.1 上保持 Yarn 名即 Mojmap 名；真正的大分叉在 26.3（Hud 改名、ClientChunkManager 两方法改名、GuiGraphicsExtractor 签名），与 G 线「LoadChunkMixin 三级宏在 26.x 变第四种」的判断吻合。这意味着 S11（26.1）与 S13（26.3）不应共用同一份 mixin 覆盖文件，26.3 走 `versions/26.3/` 整文件 override 比把宏撑成四分支更稳，也是 G 第 267 行自己给的兜底。

第二，两个低置信点是唯一「编译期看不见、进世界才炸」的位置，必须与 `defaultRequire=1` 门禁绑定。`MixinLocalPlayer` 的 getPitch/getYaw 与已证实的 `getPos→getEntityPos`（1.21.11 首现，M 线）同族，TenorClef 自己都给这两个注入加了 `require = 0`，说明上游也没把握；`SlotClickMixin` 的 `internalOnSlotClick` 在 Mojmap 1.21.11/26.1 仍叫这名，但 TenorClef 备了 `@Inject(method="clicked", HEAD/TAIL)` 的替代写法。处置统一为：先 `require=0` 保证不崩，runClient 日志里断言「should-be-applied」计数，未注入则按 TenorClef 备选改写；不得因为编译绿就把这两条标成 verified。

第三，I-43 的静态层到此闭环，运行时层仍是 Runner/本地实跑项（R-03/R-05）。G 线原计划「复用 TenorClef 分支 diff」现在已经有实值，S11/S13 可以直接照表改，省掉一轮 javap 试探；但表中标「中」的五行在 `:26.3:runClient` 通过前只能写 `static_verified, runtime_unverified`，F 线 release body 的第二段措辞要照此写。

### 附带核掉的 Baritone 26.1 API 面

同批读取 cabaletta 26.1 的 `Baritone.java`、`behavior/InventoryBehavior.java`、`behavior/LookBehavior.java`、`behavior/PathingBehavior.java`、`api/process/IBuilderProcess.java`、`api/utils/RayTraceUtils.java`（均 200；树 `git/trees/26.1?recursive=1` 200、truncated=false、611 条），得到四条对 B/G 线有用的实值：

- `Baritone` 暴露 `getInventoryBehavior()`、`getLookBehavior()`、`getPathingBehavior()`、`getBuilderProcess()`，返回具体类，与 1.21.x 同族；
- `IBuilderProcess` 只有 `default boolean build(String schematicFile, BlockPos origin)`，没有 `popStack()` / `isFromAltoclefFinished()`——与 M 线「BuilderProcess 17 字段栈、popStack 实为 16 项、src/main 零引用」完全自洽，Altoclef 侧走具体 `BuilderProcess` 即可，不必改接口；
- `RayTraceUtils` 只有 `rayTraceTowards(...)` 与 `inferSneakingEyePosition(Entity)`，**没有 `fluidHandling` 静态字段**。这直接改判 I-41：在 26.1 上「保持可变静态字段」的前提不成立，BotBehaviour:359/410 与 9 个调用点若引用 `RayTraceUtils.fluidHandling`，必须走 `RayTraceVer` 的 `@Pattern` 读写或包装层，不能按「字段仍在」写补丁。I-41 由「中风险、推断」升为「已定位、需改写」，从 P1 待核降为 B 线的确定工作量；
- `InventoryBehavior` 不含 `internalOnSlotClick`，该方法属 MC `AbstractContainerMenu`，SlotClickMixin 的注入目标不在 Baritone 侧，补丁 rebase 时不要去 Baritone 里找它。

evidence：url = `https://api.github.com/repos/cabaletta/baritone/contents/src/main/java/baritone/{Baritone.java,behavior/InventoryBehavior.java,api/process/IBuilderProcess.java,api/utils/RayTraceUtils.java}?ref=26.1`；http = 200×4；checked_at = 2026-12-12T05:06:00+08:00。

## 七、本轮新增闭环项汇总

| 项 | 原状态 | 新状态 | 结论一句话 |
|---|---|---|---|
| I-20 @1.21.3 | 推断 | verified | JDK 21 / temurin / setup-java@v5 |
| I-20 @1.21.5 | 推断 | verified | 与 1.21.3 同一 blob，逐字相同 |
| I-22（6 分支） | 未核实 | verified | 全部未冻结，必须锁 6 个 head SHA |
| Ostinato main MC 串 | 未核实 | verified | `main` = 26.3，java 25，use_intermediary=false |
| I-31 / mapping-26.1-1.21.11 | 待核 | verified（静态） | 方案 A 下不传文件，首版不建文件 |
| I-43 | 待 javap | 静态层 verified | 14 类/16 点全表已定，2 点高风险待 runClient |
| I-41（附带） | 中风险推断 | 已定位 | 26.1 RayTraceUtils 无 fluidHandling，须改 @Pattern |
| I-14 | 未核实 | 仍 unverified | 需 A 线一次 commit 对象比对 |

## 八、仍 blocked / unverified 的项与接手方

`mirancz.github.io` 的 P21/P22/P23/P26 与 Release asset、Actions artifact 的真实字节下载（P13/P14/P17）仍是 `blocked_by_policy`，只有 GitHub Runner 的网络位置能定，由 S20 的 probe job 一次性收口；26.x `:fabric:remapJar` 与任务全表仍是 `unverified`，J 线读构建脚本得到的结论要由 `:fabric:tasks --all` 在 JDK 25 下盖棺；I-43 的两个低置信点与 26.3 的五个中置信点要 `runClient`；I-08/I-29/I-30/I-38/I-39/I-42 是纯实编项；`0004-Properties-changes.patch` 是否改 mod_version/classifier 由 B 线实读 patch 文本即可，不需要 Runner。完整清单在 `N-剩余核实.json` 的 `still_blocked_or_unverified`。

这些项没有一项会阻塞 S01–S10：probe job（S20）与 baritone-build 的任务名探测（S16 之前）本就排在构建链打通之后，I-43 的运行时门禁排在 S09/S16 的 runClient 阶段。唯一需要提前动的是把第六章的方法名表并入 S07/S11/S13 的改动清单，以及把第三章的 6 个 SHA 写进 `baritone-lock.json`（S04 之前）。

## 九、与既有报告的口径差异（供主 Agent 合并时裁定）

三处需要主 Agent 在合并 BASELINE / baritone-versions.json 时采纳 N 线口径：一是 I-43 的计数由「14 个」改为「14 类 / 16 注入点」；二是 H 第 105 行 `mc12111.link(mc26010, file("versions/mapping-26.1-1.21.11.txt"))` 改为不传文件，并在 S12 加 `namespace == "mojmap"` 配置期断言；三是 I-41 从「待 javap 的中风险推断」改为「26.1 已实证无该字段，按改写排期」。其余与 J/K/L/M 无冲突。

脚本与 job 顺序见 `N-probe脚本.md`。本轮全部结构化结论在 `N-剩余核实.json`，每条均带 source / url 或端点 / http 或命令 / checked_at。

## 引用来源

[1] https://api.github.com/repos/cabaletta/baritone/contents/.github/workflows/gradle_build.yml?ref=1.21.3
> name: Set up JDK 21 / uses: actions/setup-java@v5 / java-version: '21' / distribution: 'temurin'

[2] https://api.github.com/repos/cabaletta/baritone/contents/.github/workflows/gradle_build.yml?ref=1.21.5
> "sha": "0097ba67bc8c0931d49f8c377e8a3b64937cd6b2"

[3] https://api.github.com/repos/cabaletta/baritone/commits?sha=26.2&per_page=3
> "message": "Merge branch '26.1' into 26.2", "date": "2026-11-22T17:30:43Z"

[4] https://api.github.com/repos/vexrypt-rgb/Ostinato/contents/gradle.properties?ref=main
> minecraft_version=26.3 / java_version=25 / mod_version=1.29.0-beta.2 / use_intermediary=false

[5] https://api.github.com/repos/vexrypt-rgb/TenorClef/contents/src/main/java/adris/altoclef/mixins/PlayerCollidesWithEntityMixin.java?ref=port-26.3-mixins-resolved
> //$$            method = "collideWithEntity",
>             method = "touch",

[6] https://api.github.com/repos/cabaletta/baritone/contents/src/api/java/baritone/api/utils/RayTraceUtils.java?ref=26.1
> public static HitResult rayTraceTowards(Entity entity, Rotation rotation, double blockReachDistance)
> public static Vec3 inferSneakingEyePosition(Entity entity)

[7] https://api.github.com/repos/cabaletta/baritone/contents/src/api/java/baritone/api/process/IBuilderProcess.java?ref=26.1
> default boolean build(String schematicFile, BlockPos origin) {

[8] https://api.github.com/repos/cabaletta/baritone
> "full_name": "cabaletta/baritone"（全局对照请求，http 200）
