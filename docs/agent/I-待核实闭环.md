# Agent I：待核实项闭环清单（A–G 汇总，供后续并行子 Agent 分派）

## 摘要

本清单把 A–G 七份报告中带「未核实 / unverified / 待核 / 推断 / 待 Runner 实测 / 待编译验证」标注的事项逐条抽取、合并同类项后得到 62 条待核项，其中 P0（阻塞首个可编译节点或首个绿色 CI）18 条、P1（阻塞后续节点与发布完整性）31 条、P2（文档卫生与低风险补漏）13 条。去重原则：同一事实被多份报告重复标注时合并为一条，来源列写全部出处；同一事实的不同分支实例（如 11 个分支的 gradle.properties）合并为一条并注明「×N 分支」。

最关键的结构性判断有五条。第一，真正卡住一切的是「远端事实」而非「代码」：MiranCZ maven 真实目录、cabaletta 各 Release asset 清单、各分支 unoptimized task 名，三项全部只能由 GitHub Runner 实测（API contents/releases 端点已证明可用，沙盒 403 是策略拒绝而非路径不存在）。第二，构建链的 P0 集中在版本实值：1.21.3/1.21.4/1.21.11/26.2 的 Fabric API、26.x 的 MixinExtras 构建号、preprocessor 可解析快照与 loom 1.18 的确切坐标，缺一个就会产生 `net.fabricmc:yarn:null:v2` 这类「看起来能解析」的坏坐标。第三，源码侧只有两个真P0：Ostinato 26.3 容器中 `AltoClefSettings`/`IBuilderProcess` 的签名需 javap 核对，以及 `getPos` 改名是否提前出现在 1.21.10（后者一次 `:1.21.10:compileJava` 即可判死）。第四，mapping 自动生成参数（`:1.21.11:migrateMappings` 的实际参数名）、`-Ptarget=modern` 时 preprocessor 是否仍生成 legacy 源码、shadow 8.1.1 / jvmdg 1.2.2 在 Gradle 9.7.1 + JDK 25 下的兼容性，三项只有实编能定，必须与 Runner 探测并行排期。第五，B 报告的「13 个非 API 包文件」已被 G 实测更正为 17 个，且 `src/main` 对 `IBuilderProcess.popStack()` 零引用，26.1 的阻断等级可因此下调——这两条属于「已闭环的争点」，不再列入待核。

本清单不修改任何基线、JSON、构建、源码或 workflow 文件，不切分支不提交；所有条目保持原标注状态，除非下文第 6 章规定的回写流程产出新证据。

## 一、编号清单（62 条）

状态字段沿用各报告原词：`unverified`（远端不可达）、`待核`（有线索无实值）、`推断`（机制推导未实测）、`待 Runner 实测`（只能出网环境定）、`待编译验证`（只能实编定）、`待 javap`（需反编译核对）。优先级口径：P0 = 不解决则第一个节点都编不过或首个 CI 必红；P1 = 阻塞 26.x 完整性、补丁移植或发布；P2 = 文档与可复现性补漏。

### 1.1 P0：必须最先拿到（18 条）

表1：P0 待核项全部是「远端实值」或「首个编译门禁」，决定能否产出第一个绿节点

| 编号 | 待核事实 | 来源报告 | 当前标注 | 阻塞后续 | 建议核实途径 | 预计产出 | 分工 | 优先级 |
|---|---|---|---|---|---|---|---|---|
| I-01 | MiranCZ maven 真实目录布局与 1.21.1/1.21.4 补丁 jar 是否存在 | D、F | unverified_403 | 1.21.1/1.21.4 依赖解析与 CI 首绿 | Runner 上 probe-baritone.sh 对根、artifact 级、版本级 metadata 与两种布局发 GET | probe.json + 矩阵 CSV status 列 | D/F | P0 |
| I-02 | cabaletta 各 Release（v1.13.x/v1.14.x/v1.15.x/v1.16.x/v1.18.x）精确 tag 与 asset 清单 | A、D、F | 未核实（补丁号未核实） | 是否可镜像官方产物、坐标是否需自建 | `GET /repos/cabaletta/baritone/releases/tags/v1.13.1` 等，读 `assets[].name` | tag→asset 名映射表 | A/D | P0 |
| I-03 | 各分支 `:fabric:` 下 unoptimized 产物的确切 task 名（unoptimizedJar / jar / 自定义） | D、F | 未核实 | baritone-build job 能否产出正确 jar | Runner 上 `./gradlew :fabric:tasks --all` 逐分支（JDK 21/25 各一组） | baritone-lock.json 的 `task` 字段 | D/F | P0 |
| I-04 | Fabric API 精确版本：1.21.3、1.21.4、1.21.11、26.2（另 26.1 精确值待确认是否等于 0.154.0+26.1.2） | C、E | 待核 | 四节点 `fabricApiVersions` 表为 null 会产出坏坐标 | `GET https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml` + fabricmc.net/develop | 四到五个 `x.y.z+mc` 实值 | C/E | P0 |
| I-05 | MixinExtras 26.x 非 remap 构建的确切 group/artifact/version | C、E | 未核实 | 26.x `annotationProcessor/implementation/include` 三处坐标 | 列 `com/llamalad7/mixinextras-fabric/` 与 `mixinextras-common/` maven 目录，取 official/unremapped 产物 | 26010/26020/26030 的 mex 版本串 | C/E | P0 |
| I-06 | preprocessor 可解析且含「unobfuscated via Loom 1.13」+「official mappings 同一文件」修复的快照坐标（c2041a3 / d452ef7612 / 92af997 三选一） | C、E | 待核（jitpack 可解析性未验证） | 26.x 节点 remap 阶段抛 UnsupportedLoom | `GET https://jitpack.io/com/github/replaymod/preprocessor/<sha>/...` 探测 + `:1.21.1:build` 回归 | 锁定sha + E1 前后生成源码 diff | C/E | P0 |
| I-07 | loom 1.18-SNAPSHOT 在 Fabric maven 的实际 marker 版本与 Gradle 9.7.1 组合可解析 | C、E、F | 推断（来自第三方实测） | 全工程插件解析 | 列 `fabric-loom-gradle-plugin` / `fabric-loom-remap-gradle-plugin` marker 目录 | 插件 ID→版本锁定值 | C/E | P0 |
| I-08 | 26.x 非 remap loom 下 `remapSourcesJar`/`remapJar`/`downgradeJar` 确实不存在，`builtBy classes` 可用 | E、F | 推断（逐行对照得出，未实跑） | 26.x publishing 与 build 任务链配置期报错 | `./gradlew :26.3:tasks --all` + `:26.3:build` 首次实编 | 26.x 任务链定稿片段 | C/E | P0 |
| I-09 | `-Ptarget=modern` 时 preprocessor 是否仍为未 include 的 legacy 节点生成源码 | E、F | 待核 | CI 分组能否避开 JDK 21 配置期崩溃 | Runner modern job 看配置期日志是否出现 1.21.x 生成任务 | 是/否 + 是否需按 target 裁 createNode | E/F | P0 |
| I-10 | shadow 8.1.1 与 jvmdowngrader 1.2.2 在 Gradle 9.7.1 + JDK 25（Gradle JVM）下可加载 | C、E、F | 未核实（C 的 R4） | E3/E7 与 legacy job 全红 | 实编 `:1.21.1:build` 与 `:26.3:jar` | 保持版本或升 shadow 8.3+/jvmdg 升版 | C/F | P0 |
| I-11 | Ostinato 26.3 jar 中 `baritone.altoclef.AltoClefSettings` 全部方法签名与 MiranCZ 1.21.4 是否逐字一致 | B、G | 待 javap | 26.3 能否走 Ostinato 主路径； AltoClef.java/BotBehaviour 编译 | 下载 `ostinato-mc26.3-unoptimized-fabric-*`，`javap -p baritone.altoclef.AltoClefSettings`（对比 1.21.4 dist） | 签名差异表（一致/缺方法/改签名） | B/G | P0 |
| I-12 | Ostinato 26.3 / 1.21.11 是否提供 `IBuilderProcess.popStack()`、`isFromAltoclefFinished()` | B | 推断（未逐类核 jar） | 行为正确性（非编译阻断，G 已澄清 src/main 零引用） | 同上 jar 上 `javap -p baritone.api.process.IBuilderProcess` | 存在性 + 签名 | B | P0 |
| I-13 | `Entity.getPos()` 改名是否提前出现在 1.21.9/1.21.10 | B、G | 未核实 | 1.21.10 节点是否需 @Pattern；决定 EntityVer 分支阈值 | `./gradlew :1.21.10:compileJava`（零错误即证明起于 1.21.11）；或 javap 1.21.10 MC jar 的 `net.minecraft.world.entity.Entity` | 改名的首个 MC 版本号 | B/G | P0 |
| I-14 | cabaletta `1.21.11` 分支头部与 `23723891` 的关系（该 SHA 实为 Ostinato 提交） | B、D、F | 未核实（未做 commit 存在性比对） | baritone-lock.json 能否锁该 commit，锁错则 CI 拉不到 | `GET /repos/cabaletta/baritone/commits/23723891` + `GET /repos/cabaletta/baritone/branches` 比 SHA | 正确 repo/ref/commit 三元组 | A/B | P0 |
| I-15 | `mapping-1.21.11-1.21.10.txt` 的自动生成命令与参数名（`:1.21.11:migrateMappings --mappings=...` 实参） | E | 待核（参数名待实跑确认） | 1.21.11 mojmap 节点（方案 A）能否生成全量映射 | loom 1.17+ 上跑 `migrateMappings --help` 并实跑一次，脚本转三列文本 | 可复现生成脚本 + mapping 文件 | E | P0 |
| I-16 | GitHub Hosted Runner 到 `mirancz.github.io`、`api.github.com`、`github.com` 出站是否通（沙盒 403 不代表 Runner 403） | D、F | 未核实 | 决定是否保留 MiranCZ 仓库、是否必须全量自建 | probe job 首跑，记录 root 与 artifact 两级状态码与 body | Runner 出站矩阵 | D/F | P0 |
| I-17 | 26.x 自建 Baritone 在 Runner JDK 25（含 jmods）下只跑 unoptimized task 不触发 ProGuard 可行 | B、D、F | 推断（dysnasia 提示全量 build 需 jmods） | 26.1/26.2/26.3 产物供应链 | baritone-build modern leg 实跑，检查任务图无 proguard、class major=69 | BUILD-info.json（proguard:false, class_major:69） | D/F | P0 |
| I-18 | 1.21.4 补丁 jar 来源定论：MiranCZ dist 可取 vs 自建 `baritone_altoclef@1.21.4`（daddf21733b0） | B、D、F | 部分已核实（分支与补丁已读），产物未核实 | mainProject 迁 1.21.4 后能否编译 | I-01 结果 + 必要时 `./gradlew :fabric:jar` 于 daddf21733b0 | `1.21.4+ac1` 产物与锁定 commit | B/D | P0 |

### 1.2 P1：阻塞 26.x 完整性与发布（31 条）

表2：P1 多为逐分支/逐节点参数与运行时注入风险，可在 P0 出结果后并行推进

| 编号 | 待核事实 | 来源报告 | 当前标注 | 阻塞后续 | 建议核实途径 | 预计产出 | 分工 | 优先级 |
|---|---|---|---|---|---|---|---|---|
| I-19 | 九个分支（1.21/1.21.1/1.21.3/1.21.5/1.21.8/1.21.10/1.21.11/26.1/26.2）gradle.properties 逐字段实值 | A | 未核实（A 仅拿到 1.21.4 三方摘录） | 自建 Baritone 的 loader/loom/JDK 匹配；B 的 patch rebase 基线 | contents API 逐分支取 `gradle.properties`（B 已成功读过 8 个分支，可复用同一端点） | 补齐 A 表2 空格 | A | P1 |
| I-20 | 各分支 `.github/workflows/gradle_build.yml` 原文（26.x 是否确为 JDK 25） | A | 推断（由 SETUP.md Java 表推得） | 自建 job 的 setup-java 版本 | contents API 取 workflow 文件 | JDK/命令/归档路径表 | A/F | P1 |
| I-21 | v1.13–v1.16、v1.18 的 Release 补丁号与发布日期 | A | 未核实 | 若走官方坐标需精确版本串 | releases/tags 端点逐个取 | Release 表补全 | A | P1 |
| I-22 | `1.21.5`/`1.21.8`/`1.21.10`/`1.21.11`/`26.1`/`26.2` 分支维护状态（是否冻结） | A | 未核实 | 是否需锁 commit 防漂移 | README 分支声明 + commits API 最近提交日期 | 分支状态列 | A | P1 |
| I-23 | 除 1.21.6/1.21.7/1.21.8、26.3 外各 MC 版本的 data version | A | 未核实 | 小版本复用判定与 fabric.mod.json 区间 | Minecraft Wiki data values 表 / Mojang version_manifest_v2.json | data version 表 | A | P1 |
| I-24 | 1.21.6 用 1.21.8 jar 在协议 771 vs 772 下运行时是否安全 | A | 推断（官方声明覆盖但协议不同） | 是否对 1.21.6 只承诺「编译通过」 | Runner 起 1.21.6 服务端 + 1.21.8 客户端冒烟，或明确文档降级为「声明支持」 | 支持级别声明 | A/F | P1 |
| I-25 | Yarn 1.21.5+build.1、1.21.3+build.2 是否为最新可用 build | C、E | 中/高置信但未在 maven 复核 | mappingsVersions 表实值 | 列 `net/fabricmc/yarn/<mc>/maven-metadata.xml` | 实值 + 是否需要升 build | C/E | P1 |
| I-26 | 1.21.9 若单独建节点所需 Yarn 号（`1.21.9+build.x`） | C | 未核实 | 仅当 E 推翻「不建 1.21.9 节点」时才需要 | maven-metadata 列目录 | 实值或「不建节点」裁决 | C/E | P1 |
| I-27 | loader 0.19.5 对 1.21.1 + Fabric API 0.110.0 老节点是否回归 | C、E | 待实测 | 是否全区间统一 loader | `:1.21.1:runClient` 冒烟 | 分节点 loader 策略 | C/E | P1 |
| I-28 | jvmdg 能否在 JDK 25 Gradle JVM 下把老节点 class 降到 8/17/21 | C | 未验证（官方未声明支持 major 69 读取） | 统一 loom 路线下老节点降级链 | 实编 `:1.16.5:build`（若保留）或仅 `:1.21.1:build` + javap major | 降级链可用/需升版 | C | P1 |
| I-29 | 多 loom 大版本同根 classloader 是否冲突（保守路线兜底必要性） | C | 推断（R1） | 是否需 included build 物理隔离 | 保守路线冒烟：根工程同时 apply 1.7 与 1.18 | 冲突与否 + 兜底决策 | C/E | P1 |
| I-30 | `createNode("26.x", …, "")` 空串标签在升级后 preprocessor 下是否被接受 | C、E | 推断 | 26.x 节点定义 | `:26.3:build` 配置期 | 标签取值定稿（"" / "mojmap"） | C/E | P1 |
| I-31 | `mapping-26.1-1.21.11.txt` 传空/纯注释文件是否触发 preprocessor「empty mapping」错误 | E | 待核 | 跨大版本 link 是否需显式文件 | `:26.1:build` 实跑；报错则删参数走整文件 override | link 是否传文件的裁决 | E | P1 |
| I-32 | StrictExtraMappings=true 下 1.21.11 remap 是否残留 Yarn 名 | E、G | 待编译验证 | mojmap 节点是否假绿 | `:1.21.11:build` + 反编译抽查 10 个 @Mixin target 为 official 名 | 残留符号清单 | E/G | P1 |
| I-33 | `mcVersion` 现算法对 `26.3` 实得 260300（E 逐字验算）需在实编中确认，且 nodeVersion 断言表无漂移 | C、D、E、F | E 已更正 C/D 描述，待 `properties` 实测 | 表查询 miss 与阈值误命中 | `./gradlew :26.3:properties` 打印两值；配置期 assert | 双变量定稿 | E | P1 |
| I-34 | mainProject 1.21.1→1.21.4 暴露的 Yarn 改名编译错误清单 | E、G | 待编译验证 | E4 commit 能否绿 | `:1.21.4:compileJava` 全量错误列表 | G 的补丁 diff | E/G | P1 |
| I-35 | 26.x resources override（`fabric.mod.json`）是否被 `duplicatesStrategy EXCLUDE` 先拷主资源而失效 | E、G | 待核（本仓无 per-version 资源先例） | 26.x depends 是否正确进产物 | `:26.3:processResources` 后解包检查 depends 含 fabric-api 不含 fabric | override 或 processResources 排除方案 | E/G | P1 |
| I-36 | 23william90/baritone-26.3 的 AltoClef API 是否与 MiranCZ 逐字一致 | B | 未核实（README 明示 support，SNAPSHOT 无 Release） | 备选 26.3 基座可用性 | 取 SNAPSHOT jar 后 javap AltoClefSettings / IBuilderProcess | 可用性裁决 | B | P1 |
| I-37 | dysnasia/baritone-26.3 是否含任何 AltoClef 钩子 | B | 判断为无，未逐类核验 | 排除该供给线 | `unzip -Z1` + `javap` 查 `baritone/altoclef` | 有/无结论 | B | P1 |
| I-38 | MiranCZ 4 个 patch 在 cabaletta 1.21.5/1.21.8/1.21.10 上的 rebase 冲突量 | B | 推断（类比每版 1–8 行） | 三个中间节点补丁产出 | 建 `baritone-patch/<mc>` 分支 merge 上游后 `git apply --3way`，记录冲突 hunk | 每节点 patch 系列 + 冲突数 | B | P1 |
| I-39 | 1.21.11 / 26.1 Baritone 侧 patch 中 `CalculationContext`、`MovementTraverse`、`InventoryBehavior`、`ToolSet` 签名变更 | B、G | 推断（待编译验证） | 补丁可否直接 rebase | patch apply + `:fabric:compileJava` 错误定位 | hunk 重写清单 | B | P1 |
| I-40 | `BuilderProcess.popStack()` 15 字段弹栈在 26.x 是否仍字段齐备 | B | 高风险，未核验 26.x 源码 | 运行时建造正确性（非 AltoClef 编译阻断） | 读 cabaletta 26.3 `BuilderProcess.java` 字段表 + javap 私有字段 | 字段差异表 / 改 DTO 决策 | B | P1 |
| I-41 | `RayTraceUtils.fluidHandling` 在 26.x 是否仍为可变静态字段 | B、G | 中风险，推断 | BotBehaviour:359/410 与 9 文件调用点 | javap Ostinato/cabaletta 26.3 `RayTraceUtils` | 保持字段或改 @Pattern 读写 | B/G | P1 |
| I-42 | `DimensionType.ultrawarm()/natural()`、`PlayerInventory.main/selectedSlot`、`SlotActionType`→`ClickType`、`PortalManager` 可见性在 1.21.11/26.x 的真实签名 | G | 推断/待编译验证 | WorldHelper、SlotHandler、33 文件枚举引用、PortalManagerAccessor | `:1.21.11:compileJava` + `:26.1:compileJava` 错误 + javap MC jar | 真实签名表，回写 mapping 与 @Pattern | G | P1 |
| I-43 | 14 个按方法名注入 mixin 在 26.x 的 Mojmap 目标名 | G | 待 javap（唯一无法编译期捕获的面） | 26.x「build 绿但进世界崩」 | javap -p 对照 Mojmap 名，或复用 TenorClef `port-26.3-mixins-resolved` 分支 diff | 方法名改写清单 + runClient 门禁 | G/F | P1 |
| I-44 | TenorClef 1.21.11 / 26.3 已发布产物是否可复现下载并直接复用（含 .sha256） | B、D、F | 未核实 | 省一次自建与补丁验证 | probe 增 TenorClef 源；`GET /repos/vexrypt-rgb/TenorClef/releases` | 可复用/不可复用结论 | B/D | P1 |
| I-45 | `sanjiuershiqi/altoclef` 与 `MarvionKirito/altoclef` 的关系及 BeatMinecraftTask/配置差异取舍 | 基线、A | API 404，来源待核 | 是否需要回并上游特性 | `GET /repos/MarvionKirito/altoclef`、`/repos/sanjiuershiqi/altoclef`、README 与 commit 比对 | 溯源结论（不影响构建） | A | P1 |
| I-46 | Pages 自建 maven 首次发布可见时延与 Gradle 可解析性 | D、F | 未核实 | 同 run 消费之外的跨 run 来源 | 冒烟第 3 条 curl 轮询 + `./gradlew :26.3:dependencies --refresh-dependencies` | 时延实测 + 是否必须同 run artifact | D/F | P1 |
| I-47 | `actions/cache` legacy/modern 分组 key 是否足以隔离 class 版本 | F | 未核实 | build-cache 交叉污染 | 连跑两次看 key 与 FROM-CACHE 命中，必要时 key 追加 runner.os+JDK | cache key 定稿 | F | P1 |
| I-48 | concurrency 表达式在目标 GitHub 版本下能否正确求值 | F | 推断 | release run 被误取消导致半截发布 | dispatch 空跑验证 cancel 行为；不稳则拆 release.yml | YAML 定稿 | F | P1 |
| I-49 | `PortalManagerAccessor` 在 mixins 列表无条件加载与 `MC >= 12100` 宏保护的既存不一致 | G | 潜在既存问题，未跑老节点运行时 | 若保留 ≤1.20.6 节点会启动失败 | 由于老节点本轮退出 include，只需确认不进 10 节点矩阵 | 确认即闭环（无需改码） | E/G | P1 |

### 1.3 P2：文档与可复现性补漏（13 条）

表3：P2 不影响首个绿节点，但决定产物可审计、可回滚、可对外声明

| 编号 | 待核事实 | 来源报告 | 当前标注 | 阻塞后续 | 建议核实途径 | 预计产出 | 分工 | 优先级 |
|---|---|---|---|---|---|---|---|---|
| I-50 | cabaletta Release GPG 公钥 `44A3EA646EADAC6A` 与 checksums_signed.asc 实际可验 | A、D、F | 未核验 | 镜像官方资产时 gpg_verified 能否置 true | Runner 上 `gpg --import` + `gpg --verify checksums_signed.asc` | 验签结果；失败保持 null | D/F | P2 |
| I-51 | unoptimized jar 确实未过 ProGuard、含 `baritone.api.BaritoneAPI` 且 MC 引用为 official 名 | D、E、F | 机制判断 | include 安全性声明 | `unzip -Z1` + javap + 常量池抽查 | 三项校验写进 BUILD-info.verification | D | P2 |
| I-52 | GitHub Actions artifact 实际保留期与匿名可下载性 | D | 未核实 | 是否可作跨 run 依赖（结论应为否） | 查仓库 settings + 实测下载需 token | 文档一句结论 | D/F | P2 |
| I-53 | `artifactUrls(".../baritone-unoptimized/${project.name}")` 是否对应真实历史布局 | D | 推断为错误 | 是否删除该行 | I-01 探测同时打历史布局 URL | 删除或改正 | D/E | P2 |
| I-54 | `babbaj.github.io/maven` 与 jitpack 仓库在 Runner 可达 | D、E、F | 未核实 | nether-pathfinder 1.5 / preprocessor 解析 | probe 增两条根探测 | 仓库保留与否 | D | P2 |
| I-55 | loom 1.18 下 1.14.4–1.16.5 example-mod 分支「可用」是否真含 Yarn 源码（第三方称已全改 Mojmap） | C | 推断 | 老节点若需回退的可行性 | 取 example-mod 老分支 build.gradle 看 mappings 行 | 回退可行性结论 | C | P2 |
| I-56 | IntelliJ ≥2025.3 对 Java 25 + Mixin 支持的实际表现 | C | 官方声明未实测 | 开发文档建议 | 人工本机验证（非阻塞） | develop.md 一句 | C | P2 |
| I-57 | `fabric.mod.json` 无 depends 段在 loader 0.19.5 下是否仍被接受 | G | 待核 | 1.21.x 是否必须补 depends | 冒烟 runClient 看 loader 日志 | 是否全节点补 depends | G/E | P2 |
| I-58 | `altoclef.mixins.json` compatibilityLevel JAVA_8 在 Java 25 运行时是否被 Mixin 拒绝 | G | 推断（历史遗留） | 26.x 启动 | `:26.3:runClient` 观察；按节点 expand JAVA_21/JAVA_25 | mixin 配置按节点生成 | G/E | P2 |
| I-59 | javadoc 在 `:1.21.4:javadoc` 子项目路径与产物目录是否与 F 草案一致 | F | 推断 | javadoc-publish 改造 | 手动跑一次 javadoc | 路径确认 | F | P2 |
| I-60 | TenorClef `port-check` workflow 可否直接复用为本项目 L3 注入门禁 | B、G | 未核实 | CI 是否需自研 mixin audit | 读该 workflow 原文评估依赖 | 复用/自研决策 | F/G | P2 |
| I-61 | 26.4 是否已在截止日前进稳定（基线记为快照） | A、基线 | 截至 2026-12-12 为快照 | 覆盖上界是否需扩 | releases/branches 端点复查 | 上界确认（预期不变） | A | P2 |
| I-62 | MiranCZ maven 若全 404，1.21.1/1.21.4 补丁 jar 入 libs/ flatDir 的体积与 clone 影响 | D | 推断 | 是否接受 jar 入 git | 实测 dist jar 大小 | 体积数据 + 决策 | D | P2 |

已闭环、不再列为待核的争点（供分派时避免重复劳动）：mcVersion 对 26.3 得 2603 的说法已被 E 逐字验算否决（实得 260300，真实问题是查表 miss）；Baritone qualifier 用 unoptimized 而非 api 已由 D/E/F 三方一致裁决；26.x 不写 `officialMojangMappings()`、走非 remap 插件已裁决；节点集合 10 个（去 1.21 与 1.21.2）已裁决；非 API 包文件数 13→17 已由 G 实测更正；`IBuilderProcess.popStack()` 对 AltoClef 无编译阻断已由 G 澄清。

## 二、阻塞关系与核实顺序

核实顺序的核心原则是「先定远端事实与版本实值，再定构建链，最后才谈源码与运行时」：因为前一类结论会直接改变后一类的输入（例如 I-01 判定 MiranCZ 不可用，就把 1.21.1/1.21.4 也从「远端解析」改成「自建 + Pages」，baritone-build 矩阵从 7 个 leg 变成 10 个；I-05 取不到 26.x MixinExtras，G 就要改写相关 mixin 而非等依赖）。

### 第一波：可与任何代码工作并行、且必须最先出结果（I-01、I-02、I-03、I-16）

这四条全部是「在 GitHub Runner 上发请求或列任务」，不依赖任何构建文件改造完成，F 的第一个 commit（双组矩阵骨架）即可携带 probe job 跑出来。它们决定供应链总策略：I-16 先判 Runner 出站（若 Runner 同样被策略拒绝，则 I-01/I-02 的结论只能是「不可达」，一律走全量自建，不再等待）；I-01 定 MiranCZ 去留；I-02 定能否镜像官方资产；I-03 定自建脚本的 task 名，是 baritone-build job 唯一「待 Runner 实测」的硬点。

### 第二波：版本实值补齐（I-04、I-05、I-06、I-07、I-19、I-25、I-26）

这一波可由 C/E 与 A 并行：A 用 contents API 补齐九分支 gradle.properties（I-19，B 已证明该端点可用），C/E 用 fabricmc.net/develop 与 maven-metadata 取 Fabric API、Yarn、MixinExtras 实值（I-04/I-05/I-25/I-26），并探测 jitpack 与 Fabric maven 的插件 marker（I-06/I-07）。产出直接填进 E 的两张表与 `baritone-lock.json`；在这波出结果前，E 的实施步骤 E3–E7 不应开工，否则会产出 `null` 坐标的假失败，掩盖真实问题。

### 第三波：首个可编译端点（I-08、I-09、I-10、I-13、I-14、I-15、I-33、I-34）

这一波必须实编，且建议以「1.21.11 与 26.3 两个端点」为靶子而非全 10 节点：I-08/I-09/I-10 验构建链（非 remap 任务链、-Ptarget 与 preprocessor 的耦合、shadow/jvmdg 在 Gradle 9 + JDK 25 下能否加载），I-13 一次 `:1.21.10:compileJava` 同时判死 getPos 改名起点，I-14 决定 lock 三元组，I-15 产出唯一必建的全量 mapping 文件，I-33/I-34 验编码拆分与 mainProject 迁移的编译面。它们彼此可并行跑在不同 runner 上，但都排在第三波，因为前两波的实值缺失会让失败无法归因。

### 第四波：补丁与 fork 签名（I-11、I-12、I-36、I-37、I-38、I-39、I-40、I-41）

I-11/I-12 是纯 javap，不依赖构建链，实际可与第一波同时启动（只需下载 Ostinato 26.3 jar），但它的**决策**排在第四波：若签名与 MiranCZ 逐字一致，26.3 退化为「验证 + 少量适配」；若不一致，则必须走 cabaletta 26.3 + 自带 patch，I-38/I-39/I-40/I-41 的工作量成倍上升。I-36/I-37 只影响备选供给线，可与 I-11 同批做完即封闭。

### 第五波：26.x 源码与运行时注入（I-42、I-43、I-31、I-32、I-35、I-57、I-58）

全部建立在第三波构建链可用之上。I-42 由 `:1.21.11:compileJava` 与 `:26.1:compileJava` 的错误列表直接产出真实签名；I-43 是唯一无法编译期捕获的面，必须靠 javap 对照 + `runClient`（TenorClef port-check 可复用，I-60）。在这波完成前，26.1/26.2/26.3 产物只能标 experimental，这是 F 发布模板已经写死的纪律。

### 第六波：发布与文档卫生（P2 全部 + I-44～I-49）

不影响首个可交付版本，随首次 Release 冒烟顺带闭环。I-44（TenorClef 产物可复用）虽列 P1，但实际是「省一次构建」的优化项，若第三波自建已通可降为 P2。

### 只有实编 / Runner 才能定的项（汇总）

Runner 才能定：I-01、I-02、I-03、I-16、I-17、I-44、I-46、I-47、I-48、I-50、I-54（共 11 条）。实编才能定：I-08、I-09、I-10、I-13、I-15、I-28、I-29、I-30、I-31、I-32、I-33、I-34、I-35、I-38、I-39、I-42（共 16 条）。javap 即可定：I-11、I-12、I-36、I-37、I-40、I-41、I-43、I-51（共 8 条）。其余为 API/maven 目录读取或静态核对，普通子 Agent 在沙盒内即可完成（前提是端点可达，见第三章）。

## 三、403 / 不可达绕道清单与纪律

### 纪律：403 是策略拒绝，不等于路径不存在

D 报告已定性：沙盒对 `mirancz.github.io` 根路径、`/maven/`、`/maven/index.html` 与具体 jar 一律返回同一响应体 `{"title":"Request denied","status":403,"detail":"No policy rule matched the request","reason":"policy_default_denied"}`；对照的 `raw.githubusercontent.com/.../README.md` 返回 404，说明 raw 域本身可通、只是该路径无文件。带 `request_id` 与 `source.type=policy` 的 JSON 不可能由 GitHub Pages 产生（Pages 对不存在路径返回 404 HTML）。因此：

- 403 + `policy_default_denied` ⇒ 记为 `blocked_by_policy`，**不得**写成 `missing` 或「artifact 不存在」，也不得据此从 build.gradle 删除该仓库；
- 404 且该域根路径非 403 ⇒ 才可记 `missing`；
- 200 但 Content-Type 为 text/html 或体积 < 1KB ⇒ `html_instead_of_artifact`，视为不可用；
- 000/超时（curl 6/7/28）⇒ `unreachable`，与 403 分开记录；
- 任何情况下，API/网络不可达时回写值只能是 `unverified`，脚本永不在不可达时写 `available`（F 的 update-matrix-csv.py 值域约束即为此设计）。

同一纪律适用于 GitHub API 的 404：B 报告用 contents API 成功读到 8 个分支的 gradle.properties 与 commits，而 `cabaletta/baritone` 的 `src/main/java/baritone/altoclef/` 返回 404——后者是「上游确实没有该类」的有效证据（因为同一 API 对同仓库其他路径成功返回），前者若 API 整体不可达则不能作同样推断。判别方法是每次请求同时记录一条「已知存在」的对照请求（如 `/repos/<owner>/<repo>` 自身），对照成功时 404 才有语义。

### 绕道优先级（从最可靠到最兜底）

1. 带凭据的 GitHub API contents 端点：`GET /repos/{owner}/{repo}/contents/{path}?ref={branch}`，返回 base64 content，无需 raw 域。已实证可用于 `MiranCZ/baritone_altoclef`（patches、commits）、`cabaletta/baritone`（26.3 分支 gradle.properties、commits、altoclef 目录 404）、`vexrypt-rgb/TenorClef`（BASELINE.md、DEPENDENCIES.md）、`vexrypt-rgb/Ostinato`（branches）、`dysnasia/baritone-26.3`（README）、`23william90/baritone-26.3`（repo 元数据）。这是替代 raw.githubusercontent.com 的首选，覆盖 I-19、I-20、I-14、I-38 的源码读取部分。
2. API branches / commits / releases 端点：`GET /repos/cabaletta/baritone/branches?per_page=100`（基线已成功）、`GET /repos/cabaletta/baritone/commits?sha=26.3&per_page=5`（B 已成功）、`GET /repos/cabaletta/baritone/releases/tags/{tag}` 取 `assets[].name`（覆盖 I-02，且**不得**按 A 的推定名拼下载 URL）。分支列表接口曾成功返回，说明 api.github.com 并非全域拒绝，失败多为特定路径或临时限流，应带 `Accept: application/vnd.github+json` 与 `Authorization: Bearer $GH_TOKEN` 重试而非放弃。
3. GitHub Actions Runner 上 curl 探测：Runner 出站不受本沙盒代理约束，是判定 MiranCZ maven、自家 Pages、官方 Release 下载、jitpack、fabric maven 的唯一权威途径（覆盖 I-01、I-16、I-46、I-54、I-50）。做法是把 D 第二章的 8 条 URL 循环与 F 第四章的 probe 脚本原样放进 `probe` job，输出 probe.json 上传 artifact。
4. git 直连（`git clone --filter=blob:none --depth=1 --branch <ref>`）：若 API 与 raw 同时受限但 git 协议通，可直接取分支树读 gradle.properties 与 workflow；在 Runner 上这也是 baritone-build 的标准动作（I-03、I-17）。沙盒内先以 `git ls-remote https://github.com/cabaletta/baritone.git refs/heads/*` 做无损探测，失败即转 Runner，不反复重试。
5. Pages 源仓库直读：`MiranCZ/mirancz.github.io` 的源分支（main）经 contents API 读目录树与 pom/metadata 文件，可绕过 pages 域的 403 判定「仓库里到底发过哪些版本」（覆盖 I-01 的「存在性」部分，但不能证明 Pages 已成功部署）。自家 Pages 同理：读 `gh-pages` 分支的 `maven/` 目录即知发布是否落地。
6. 镜像站 / 第三方转录（仅作交叉验证，不单独承重）：A 用的 Releases 页镜像 `autoschm.online/baritone`、gitcode 博客对 1.21.4 gradle.properties 的逐字段摘录、Wurst7 26.3 gradle.properties、`github.co.uk` 的 preprocessor 镜像、Minecraft Wiki 协议史。这些能给出候选值，但凡要写进构建文件的数字必须经第 1–3 条复核；A 表2 中 1.21.4 行来自第三方摘录、26.3 loader 来自下游消费方，均属此类。
7. 终点兜底：全量自建 + 自家 Pages maven（D/E/F 已设计）。当 1–6 全部不可达时，I-01/I-02 的结论固定为「不可达，按自建排期」，不再阻塞后续；坐标保持 `cabaletta:baritone-unoptimized-fabric:<mc>[+acN]`，BUILD-info 记 `source: self_build`、`gpg_verified: null`。

### 绕道使用注意

API 有速率限制（未认证 60 次/小时），逐分支取 11 个文件 + 10 个 release 端点应带 token 并批量串行、缓存结果到 `docs/version-data/`，避免同一事实被多个子 Agent 重复请求。内容较大的 jar 不要走 API（contents 端点 1MB 限制），jar 一律在 Runner 上下载或自建。所有绕道得到的证据须记录「端点 URL + 状态码 + 时间戳 + 对照请求结果」四元组，作为第 6 章回写的 evidence 字段。

## 四、分派建议（按主题并行）

表4：建议 6 条并行工作线，每条只认领自己主题内的编号，交叉项指定单一 owner

| 工作线 | 主认领编号 | 可并行起点 | 交付物 |
|---|---|---|---|
| A 线（版本考古补值） | I-19、I-20、I-21、I-22、I-23、I-24、I-45、I-61 | 第 0 天即可，用 contents/branches/releases 端点 | A 表2/表3 空格补齐 + docs/version-data/ |
| B 线（补丁与 fork） | I-11、I-12、I-36、I-37、I-38、I-39、I-40、I-41、I-14（与 A 共 owner） | javap 部分第 0 天可起；rebase 部分等 I-03 | 签名差异表 + 每节点 patch 系列 |
| C/E 线（构建链与节点） | I-04、I-05、I-06、I-07、I-08、I-09、I-10、I-15、I-25、I-26、I-27、I-28、I-29、I-30、I-31、I-32、I-33、I-34、I-35 | 实值部分第 0 天；实编部分等第二波 | 构建文件改造 + mapping 文件 + 两张表实值 |
| D 线（供应链） | I-01、I-02、I-03、I-17、I-18、I-50、I-51、I-52、I-53、I-54、I-62 | 等 Runner probe 首个结果 | 矩阵 CSV status 列 + Pages maven + BUILD-info |
| F 线（CI 与发布） | I-16、I-44、I-46、I-47、I-48、I-59、I-60 | 矩阵骨架可先写，probe job 首跑即出 I-16 | build.yml 双矩阵 + probe/collect/publish 脚本 |
| G 线（源码适配） | I-13、I-42、I-43、I-57、I-58 | I-13 可与任意线并行（一次 compileJava）；其余等第三波 | EntityVer @Pattern + mixin 方法名表 + 资源按节点生成 |

交叉项单一 owner 约定：I-14 由 A 线产出、B/D/F 消费；I-33/I-34 由 E 线产出、G 消费错误列表；I-43 由 G 产出、F 把 port-check 接入 CI；I-01/I-02/I-03 由 D 线汇总、F 线执行 probe job；I-11/I-12 由 B 线产出、G 据此决定 26.3 override。避免两条线同时改 `docs/baritone-versions.json` 与 BASELINE.md（见第 6 章写权约定）。

## 五、最小验证命令与请求示例（草案，不执行）

以下命令均为草案，供对应工作线复制使用；不在本 Agent 内执行任何构建、推送、切分支或发布操作。

### 5.1 GitHub API 读取（替代 raw）

```bash
# I-19/I-20：逐分支读 gradle.properties 与 workflow（contents 端点，返回 base64）
for ref in 1.21 1.21.1 1.21.3 1.21.5 1.21.8 1.21.10 1.21.11 26.1 26.2; do
  curl -fsS -H "Authorization: Bearer $GH_TOKEN" \
    -H 'Accept: application/vnd.github+json' \
    "https://api.github.com/repos/cabaletta/baritone/contents/gradle.properties?ref=$ref" \
    | python3 -c 'import sys,base64;print(base64.b64decode(__import__("json").load(sys.stdin)["content"]).decode())' \
    | sed "s/^/$ref /"
done
# I-20
curl -fsS -H "Authorization: Bearer $GH_TOKEN" \
  "https://api.github.com/repos/cabaletta/baritone/contents/.github/workflows/gradle_build.yml?ref=26.3"
# I-02：列 Release asset 真名，不猜 URL
for tag in v1.13.1 v1.14.0 v1.15.0 v1.16.0 v1.18.0; do
  curl -fsS -H "Authorization: Bearer $GH_TOKEN" \
    "https://api.github.com/repos/cabaletta/baritone/releases/tags/$tag" \
    | python3 -c 'import sys,json;d=json.load(sys.stdin);print(d["tag_name"],[a["name"] for a in d["assets"]])'
done
# I-14：确认 23723891 属于哪个仓库
curl -fsS -o /dev/null -w 'cabaletta:%{http_code}\n' -H "Authorization: Bearer $GH_TOKEN" \
  https://api.github.com/repos/cabaletta/baritone/commits/23723891
curl -fsS -o /dev/null -w 'ostinato:%{http_code}\n' -H "Authorization: Bearer $GH_TOKEN" \
  https://api.github.com/repos/vexrypt-rgb/Ostinato/commits/23723891
# I-01 的存在性部分：读 Pages 源仓库目录树
curl -fsS -H "Authorization: Bearer $GH_TOKEN" \
  "https://api.github.com/repos/MiranCZ/mirancz.github.io/git/trees/main?recursive=1" \
  | python3 -c 'import sys,json;print("\n".join(t["path"] for t in json.load(sys.stdin)["tree"] if t["path"].endswith((".jar",".pom","maven-metadata.xml"))))'
# 对照请求纪律：每次批量请求前后各打一条已知存在项
curl -fsS -o /dev/null -w 'control:%{http_code}\n' -H "Authorization: Bearer $GH_TOKEN" \
  https://api.github.com/repos/cabaletta/baritone
```

### 5.2 Runner 上的来源探测（I-01、I-16、I-46、I-54）

```bash
# 根与两级路径同时探，保留 body 片段以区分 policy / html / 404
for u in https://mirancz.github.io/maven/ \
         https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/maven-metadata.xml \
         https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar \
         https://mirancz.github.io/maven/cabaletta/baritone-unoptimized/1.21.1/; do
  code=$(curl -sSL --max-time 20 -o /tmp/probe.body -w '%{http_code}|%{content_type}|%{size_download}' "$u")
  printf '%s %s %s\n' "$code" "$(head -c 120 /tmp/probe.body | tr -d '\n')" "$u"
done
# 自家 Pages（I-46）：发布后轮询至 200 并记录耗时
until curl -fsSI "$PAGES_MAVEN/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar" \
  | grep -qi 'content-length: [1-9]'; do sleep 15; done
# I-54：构建期依赖仓库可达性
curl -sS -o /dev/null -w 'jitpack:%{http_code}\n' https://jitpack.io/com/github/replaymod/preprocessor/d452ef7612/preprocessor-d452ef7612.pom
curl -sS -o /dev/null -w 'fabric:%{http_code}\n' https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml
curl -sS -o /dev/null -w 'babbaj:%{http_code}\n' https://babbaj.github.io/maven/
```

### 5.3 maven 目录读实值（I-04、I-05、I-25、I-26、I-06、I-07）

```bash
# Fabric API / Yarn / MixinExtras 最新实值
curl -fsS https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml | grep -o '<version>[^<]*\(1.21.3\|1.21.4\|1.21.11\|26.1\|26.2\)[^<]*</version>'
curl -fsS https://maven.fabricmc.net/net/fabricmc/yarn/1.21.5/maven-metadata.xml | tail -20
curl -fsS https://maven.fabricmc.net/com/llamalad7/mixinextras-fabric/maven-metadata.xml | tail -20
# loom marker 实际版本
curl -fsS https://maven.fabricmc.net/net/fabricmc/fabric-loom-gradle-plugin/maven-metadata.xml | tail -15
curl -fsS https://maven.fabricmc.net/net/fabricmc/fabric-loom-remap-gradle-plugin/maven-metadata.xml | tail -15
# 页面交叉验证（非承重）
curl -fsS https://fabricmc.net/develop/ | grep -oE '[0-9]+\.[0-9]+\.[0-9]+\+(1\.21\.[0-9]+|26\.[0-9]+)'
```

### 5.4 Baritone 自建与 task 名探测（I-03、I-17、I-18）

```bash
# 只做无损探测：列任务，不触发 build/proguard
tmp=$(mktemp -d)
git init -q "$tmp/src" && git -C "$tmp/src" remote add origin https://github.com/cabaletta/baritone.git
git -C "$tmp/src" fetch -q --depth=1 origin refs/heads/26.3
git -C "$tmp/src" checkout -q --detach FETCH_HEAD
JAVA_HOME="$JDK25" "$tmp/src/gradlew" -p "$tmp/src" :fabric:tasks --all --no-daemon -q \
  | grep -iE 'unoptimized|^jar |proguard'
# 选中 task 后实编（仅 unoptimized，禁 :fabric:build）
JAVA_HOME="$JDK25" "$tmp/src/gradlew" -p "$tmp/src" :fabric:unoptimizedJar --no-daemon --stacktrace
jar=$(find "$tmp/src/fabric/build/libs" -name '*unoptimized*.jar' | head -1)
unzip -p "$jar" fabric.mod.json | head -20
unzip -Z1 "$jar" | grep -m1 '^baritone/api/BaritoneAPI.class$'
unzip -p "$jar" "$(unzip -Z1 "$jar" | grep -m1 '^baritone/.*\.class$')" | od -An -tu1 -j6 -N2   # 69 = Java 25
```

### 5.5 javap 签名核对（I-11、I-12、I-36、I-37、I-41、I-43、I-51）

```bash
# Ostinato 26.3 与 MiranCZ 1.21.4 对齐核对
javap -classpath libs/baritone-unoptimized-fabric-ostinato-26.3.jar -p \
  baritone.altoclef.AltoClefSettings > /tmp/ostinato.settings.txt
javap -classpath libs/baritone-unoptimized-fabric-1.21.4.jar -p \
  baritone.altoclef.AltoClefSettings > /tmp/mirancz.settings.txt
diff -u /tmp/mirancz.settings.txt /tmp/ostinato.settings.txt
javap -classpath libs/baritone-unoptimized-fabric-ostinato-26.3.jar -p baritone.api.process.IBuilderProcess
javap -classpath libs/baritone-unoptimized-fabric-ostinato-26.3.jar -p baritone.api.utils.RayTraceUtils | grep -i fluid
unzip -Z1 libs/baritone-fabric-26.3.jar | grep -c '^baritone/altoclef/'   # dysnasia：0 即无 hooks
# 14 个 mixin 目标方法名对照（示例）
javap -p -classpath <minecraft-26.3-mojmap.jar> net.minecraft.client.player.LocalPlayer | grep -E 'getPitch|getYaw|playerTouch|position\('
```

### 5.6 实编与运行时门禁（I-08～I-10、I-13、I-15、I-28～I-35、I-42、I-57、I-58）

```bash
# 版本实值自检（I-33）
./gradlew :26.3:properties -Ptarget=modern --no-daemon | grep -E '^(mcVersion|nodeVersion|unobfuscated):'
# getPos 改名起点（I-13）：零错误即证明起于 1.21.11
./gradlew :1.21.10:compileJava -Ptarget=legacy --no-daemon --stacktrace
# mojmap 端点与 mapping 生成（I-08/I-15/I-32）
./gradlew :1.21.11:migrateMappings --mappings=loom.officialMojangMappings() --no-daemon
./gradlew :1.21.11:build -Ptarget=legacy --no-daemon --stacktrace
# 26.x 非 remap 端点（I-08/I-09/I-10/I-30/I-31/I-35）
./gradlew :26.3:tasks --all -Ptarget=modern -q | grep -iE 'remapJar|remapSourcesJar|downgradeJar|^jar '
./gradlew :26.3:build :26.3:processResources -Ptarget=modern --no-daemon --stacktrace
unzip -p versions/26.3/build/libs/altoclef-26.3-*.jar fabric.mod.json | grep -E 'fabric-api|"fabric"|java|minecraft'
# 注入层门禁（I-43/I-57/I-58）：CI 上无法 headless，需带显示或 port-check 式审计
./gradlew :26.3:runClient -Ptarget=modern --no-daemon   # 观察 MixinApplyError / defaultRequire
# class major 校验（legacy 65 / modern 69）
unzip -p <jar> adris/altoclef/AltoClef.class | od -An -tu1 -j6 -N2
```

### 5.7 只读静态核对（可在沙盒内执行，无副作用）

```bash
# G 的宏阈值封顶确认（应最大为 12100）
grep -rhoE '//#if MC\s*>=\s*[0-9]+' src/main | grep -oE '[0-9]+' | sort -n | tail -3
# 149 处 getPos 调用点复核
grep -rn '\.getPos()' src/main --include=*.java | wc -l
# baritone 内部包引用文件数（应为 17）
grep -rlE '^import baritone\.(?!api)' src/main --include=*.java -P | wc -l
# src/main 是否真的零引用 IBuilderProcess/popStack
grep -rn 'IBuilderProcess\|popStack\|isFromAltoclefFinished' src/main --include=*.java | wc -l
# 现有 mapping 文件条目形态复核
for f in versions/mapping-*.txt; do echo "== $f"; cat "$f"; done
```

## 六、核实结果回写规范

### 写权约定

`docs/baritone-versions.json` 与 `docs/BASELINE.md` 由主 Agent 单点回写（避免 A–G 并发改同一文件冲突）；各子 Agent 把结果先写自己的 `docs/agent/<topic>-verified.json` 或 `docs/version-data/<topic>.json`，附 evidence，由主 Agent 合并。F 的 probe 回写只写 `D-依赖供应链-矩阵.csv` 的四个 status 列并追加两列，且只在 main push 时以 PR 形式提交，CI 不直接 push 到 main。任何子 Agent 不得把 unverified 行直接改成 available 而不附 evidence。

### 可以写进 baritone-versions.json 的内容

只写「远端实值 + 可复现锁定信息」，且必须带 evidence 对象。建议新增（不改动已有字段语义）：

```json
"verified_facts": {
  "fabric_api": {
    "1.21.3": {"version": "<实值>", "evidence": {"source": "maven-metadata.xml", "url": "...", "http": 200, "checked_at": "2026-12-xx"}},
    "1.21.11": {"version": "<实值>", "evidence": {"source": "fabricmc.net/develop", "http": 200, "checked_at": "..."}}
  },
  "mixinextras": {"26.3": {"version": "<实值>", "evidence": {...}}},
  "baritone_lock": {
    "1.21.11": {"repo": "cabaletta/baritone", "ref": "refs/heads/1.21.11", "commit": "<实解析 SHA>", "task": ":fabric:unoptimizedJar", "class_major": 65, "evidence": {"source": "actions/runner", "workflow_run": "...", "build_info": "..."}},
    "26.3": {"repo": "cabaletta/baritone", "ref": "refs/heads/26.3", "commit": "<实解析 SHA>", "task": ":fabric:jar", "class_major": 69, "mappings": "official"}
  },
  "baritone_sources": {
    "1.21.1": {"selected": "self_build|mirror", "mirancz": "blocked_by_policy|missing|available", "release": {"tag": "v1.11.3", "asset": "baritone-unoptimized-fabric-1.11.3.jar", "verified_by": "releases/tags API"}},
    "26.3": {"ostinato_altoclef_settings_matches_mirancz": true, "evidence": {"method": "javap", "jar": "ostinato-mc26.3-unoptimized-fabric-<ver>.jar", "sha256": "..."}}
  },
  "toolchain": {"preprocessor": "<锁定sha>", "loom_remap": "<版本>", "loom_nonremap": "<版本>", "gradle": "9.7.1", "gradle_jvm": 25, "verified_by": ":26.3:build on ubuntu-24.04"}
}
```

字段纪律：version/commit/task/class_major 只允许写实测或 API 返回值；禁止写 `"TBD"`、`"latest"`、`"likely"`、`1.14.x` 这类占位（E 已明确占位会产出 `net.fabricmc:fabric-api:TBD` 的坏坐标）；无法确定时整条不写，保留在 `open_questions`。evidence 至少含 source、url 或 workflow_run、http 或命令、checked_at 四项；javap 类证据必须带 jar 的 sha256，保证结论可复现。`open_questions` 数组中的条目只在对应 verified_facts 落位后删除，删除时在同条记录里留 `resolved_by` 指向 evidence。

### 可以写进 BASELINE.md 的内容

只更新三类：第 2 章版本映射表中「未核实」的补丁号/分支状态（改为实值并括注来源与日期）；第 4 章「关键约束与待验证项」中已被实测闭环的条目（改为「已核实：结论 + 证据位置」，未闭环的原样保留）；新增一小节「验证记录」，每行格式为「编号（对应本清单 I-xx）｜结论｜证据位置（docs/version-data/... 或 workflow run URL）｜核实日期｜核实分工」。BASELINE 第 2.3 节关于 `23723891` 的表述，须待 I-14 出结果后由主 Agent 改写（当前 B 已指出该 SHA 属 Ostinato，但在 I-14 实证前不直接改基线正文，只在验证记录里记「B 报告提出更正，待 API 比对」）。

### 必须保持 unverified / experimental 直到 Runner 或实编实测的内容

- 矩阵 CSV 中所有 `mirancz`、`official_release` 列，在 probe job 于 GitHub Runner 实际跑出 200 之前，保持 `unverified` / `blocked_by_policy`，不得写 `available`；沙盒 403 永远只能记 `blocked_by_policy`。
- 官方 Release asset 名，在 `releases/tags` API 返回真名之前，A 表3 带 `*` 的推定名保持「规律推定」。
- 各分支 unoptimized task 名，在 `:fabric:tasks --all` 实跑前保持「待 Runner 实测」，lock 文件的 `task` 字段留空而非猜 `unoptimizedJar`。
- 26.1/26.2/26.3 产物的「可运行」结论，在 `runClient` 或 port-check 式 mixin 审计通过前，release body 与 BASELINE 一律写 experimental + 「未做客户端冒烟」；`compileJava` 绿只能写「编译通过」。
- 1.21.6 用 1.21.8 jar 的运行时安全性、bugfix 小版本复用邻近 jar 的运行时结论，未做对应版本冒烟前只写「官方声明覆盖，未做运行时验证」。
- `getPos` 改名起点、Ostinato/23william90 的 AltoClef 签名一致性、14 个 mixin 方法名，在 javap 或实编证据落盘前保持原标注。
- GPG 验签结果在 `gpg --verify` 成功前恒为 `null`，自建产物永远为 `null`，不得写 `true`。
- 任何「推断」类条目（如多 loom 同根是否冲突、jvmdg 在 JDK 25 能否降级）即使某次实编通过，也应写「于 <commit>/<runner> 实测通过」，不写成普适事实。

### 回写时的版本与日期口径

证据日期统一写在 evidence.checked_at（ISO 8601），正文日期用「2026年12月12日」式中文格式；同一事实被多次核实取最近一次并保留 `previous` 字段。版本号比较一律用语义版本对象，不用裸整数（E 的双变量约定）；`baritone-versions.json` 的 `generated_at` 仅在完整回写时更新，增量回写改 `last_verified_at`。

## 七、给主 Agent 的分派摘要

建议立刻并行发出四条工作线，互不等待：A 线用 contents/releases/branches 端点补 I-19～I-23（纯读取，沙盒可做，产物落 docs/version-data/）；B 线下载 Ostinato 26.3 jar 做 I-11/I-12/I-37 的 javap（需 Runner 或可出网环境下载 jar，若下载受阻则并入 F 的 probe job 一并取回）；C/E 线用 maven-metadata 与 develop 页补 I-04/I-05/I-25（I-06/I-07 探测可同批）；F 线把 probe job 写进 build.yml 第一个 commit 并跑一次 dispatch，一次性拿到 I-01/I-02/I-03/I-16。

这四条回来后即可定「供应链总策略」（全量自建还是混合镜像）与「构建链版本锁」，随后才开 I-08～I-15 的端点实编；G 线的 I-13 不依赖任何前述结果，可现在就塞进任意一次 `:1.21.10:compileJava` 顺带判死。26.x 的源码与 mixin（I-42/I-43）排在端点打通之后，且在 runClient 门禁通过前不得对外声称「已支持」。

全部 62 条中，预计可由 API/maven 目录读取闭环 20 条、由 Runner 探测闭环 11 条、由实编闭环 16 条、由 javap 闭环 8 条、纯静态核对或文档决策闭环 7 条；没有任何一条需要改基线才能开始核实。本 Agent 未修改除本文件外的任何文件，未切分支、未提交、未执行上述任何命令。

## 引用来源

[1] /data/workspace/altoclef-multiversion/docs/agent/A-上游版本考古.md
> 九个分支的 gradle.properties **逐字段值标注为「未核实」**，只给出可由官方文件确定的 java_version / minecraft_version / available_loaders。

[2] /data/workspace/altoclef-multiversion/docs/agent/B-补丁移植分析.md
> 待核实（本 Agent 未能确认，禁止当作事实引用）：① cabaletta 1.21.11 头部与 `23723891` 的关系；② Ostinato 26.3 / 23william90 26.3 jar 中 `AltoClefSettings` 方法签名与 MiranCZ 是否逐字一致（需 javap）

[3] /data/workspace/altoclef-multiversion/docs/agent/C-构建链可行性.md
> R4 Gradle 9.x 与 shadow 8.1.1 / jvmdg 1.2.2 的兼容性未实测，是第 7 步的主要返工点。

[4] /data/workspace/altoclef-multiversion/docs/agent/D-依赖供应链.md
> 403 来自本环境出站代理的默认拒绝策略，**不是 GitHub Pages 的目录浏览限制，也不能证明路径不存在**

[5] /data/workspace/altoclef-multiversion/docs/agent/D-依赖供应链-矩阵.csv
> 1.21.5,1.21.5,v1.14,21,cabaletta:baritone-unoptimized-fabric:1.21.5,unverified_403,unverified,self_hosted_build_from_branch_1.21.5,local_build_then_publish

[6] /data/workspace/altoclef-multiversion/docs/agent/E-节点与映射方案.md
> 待核项的处理纪律：不允许写占位字符串（如 `"TBD"`）进表，那会产出 `net.fabricmc:fabric-api:fabric-api:TBD` 这种「看起来能解析」的坏坐标

[7] /data/workspace/altoclef-multiversion/docs/agent/F-CI与发布方案.md
> 任务名是本章唯一“待 Runner 实测”的硬点：Baritone 各分支的 unoptimized 产物任务在 `fabric` 子项目里可能叫 `unoptimizedJar`、`jar` 或带 qualifier 的自定义 task

[8] /data/workspace/altoclef-multiversion/docs/agent/G-源码适配清单.md
> 本清单全部结论基于当前工作树源码静态读取（grep/逐文件阅读）与 A/B/C 报告交叉，未在本地拉取 1.21.5+ 的 Minecraft jar 或 Baritone 产物编译

[9] /data/workspace/altoclef-multiversion/docs/BASELINE.md
> 4. **产物供应链**：`cabaletta:baritone-unoptimized-fabric:<mc版本>` 是否对每个目标版本存在；MiranCZ maven 目录直连探测返回 403，需换途径核实

[10] /data/workspace/altoclef-multiversion/docs/baritone-versions.json
> "open_questions": ["26.x 需 Java 25 与现有 sourceCompatibility/options.release=21、jvmdowngrader 冲突",
