# Agent H：全量集成裁决与执行顺序

## 摘要

内部材料，供主 Agent 分派后续并行子 Agent 开工使用；事实基线截至2026年12月12日，未做任何构建文件、源码、workflow 或基线文件的改动。

七项冲突的裁决如下。第一，1.21.11 **采纳方案 A（即切 Mojmap）**，否决 G 的方案 B：B 的补丁顺序把 1.21.11 设为"先拿基线"的汇聚点，若 1.21.11 仍是 Yarn，则 yarn→official 全量改名与 1.21.11→26.1 的 MC API 断裂会压在同一条 link 上；而 G 实测 149 处 `getPos()` 已经必须走 `EntityVer` 的 `@Pattern`（+10 行），与映射方案正交，切 Mojmap 并不把 1.21.11 变成"高"难度，只把 G 表9 中约 146–206 行手写量前移约 40–60 行到 1.21.11。第二，`mcVersion` 取 E 的逐字验算：现代码对 `26.3` 得 **260300**，返回 Java 21 而非 Java 8；统一为"nodeVersion 5 位 + mcVersion 语义值"双变量，`getJavaVersion()` 首位新增 `>=260000 → Java 25`，并加配置期断言。第三，两组 Gradle JVM **统一 JDK 25**，legacy 的 21 由 toolchain/`options.release` 承担；`-Ptarget=legacy` 仍保留，用于配置期隔离而非 JVM 兼容。第四，Baritone 坐标维持 `cabaletta:baritone-unoptimized-fabric:<mc>` + 同坐标 `include`，26.x 改 `implementation+include`，前提是该 jar 内 MC 引用为 official 名（待实测）。第五，mainProject 改 **1.21.4**，前置条件是 G 先备好 1.21.1→1.21.4 编译修复补丁。第六，节点仍是 legacy 7 + modern 3，1.21.11 物理上留在 legacy 组（loom-remap、Java 21），只把它的 `createNode` 命名空间标签改为 `mojmap`。第七，E1–E9／F 九 commit／B 六步／G 八步合并为 **24 个提交的唯一序列 S01–S24**，每步单 commit、可独立 revert。

## 一、裁决总表

七项冲突的最终结论以"能否编译、能否运行、回退粒度是否可控"为唯一标准；被否决方案的代价一并写明，便于回退时直接切换。

表1：七项冲突裁决总表

| # | 冲突点 | 各方主张 | 最终结论 | 理由（依据） | 影响后续步骤 |
|---:|---|---|---|---|---|
| 1 | 1.21.11 映射归属 | C 方案 A：1.21.11 即 mojmap；E 采 A；G 采 B（TenorClef 式，26.1 才切） | 采 A：1.21.11 节点 `mojmap`，新建 `mapping-1.21.11-1.21.10.txt` 全量表 | Yarn 在 1.21.11 后停止更新；B 把 1.21.11 定为补丁汇聚点，若留 Yarn 则换命名空间与换 API 压在同一 link；G 实测 149 处 getPos 已走 @Pattern，与映射解耦 | S06（建全量 mapping）、S07（G 的 Mojmap 手写前移）；1.21.11 难度维持"中"，不升"高" |
| 2 | mcVersion 编码 | C/D：26.3→2603 误判 Java 8；E：实为 260300→Java 21 但查表 miss；G：须加 `>=26000→Java 25`；F 采 E | 以 E 为准并收紧：nodeVersion 5 位（26010/26020/26030）给 `//#if`，mcVersion 语义值（260300）给 Java/表查询；`getJavaVersion()` 首位 `>=260000 → 25` | 现有代码 `"26"+"03"+"00"=260300`，`>=12006` 命中 Java 21；真正故障是 `mappingsVersions[260300]` miss 产出 `yarn:null` | S02 必须含配置期断言；G 新增 `//#if MC >= 26000` 宏 |
| 3 | CI 两组 Gradle JVM | F：两组 JVM 均 JDK 25；C/E 原设想 legacy JVM 21 | 采纳 F：Gradle JVM 统一 25（Loom 1.18 拒绝 JDK 21），legacy toolchain/`options.release`=21；`-Ptarget=legacy` 保留 | C 自引实测"Loom 1.18 refuses to run on a Java 21 Gradle JVM even for 1.21.1 projects"；E 已采统一 loom 1.18 路线 | S03 wrapper 9.7.1；S20 workflow 两组 `setup-java` 均装 25，legacy 附加 toolchain 21；`-Ptarget` 仍必需（配置期隔离） |
| 4 | Baritone 坐标 | A：官方 `baritone-api-fabric-<Baritone版本>`；D/E/F：`cabaletta:baritone-unoptimized-fabric:<mc>` + include | 维持 D/E/F；26.x 把 `modImplementation` 换 `implementation`，`include` 保留 | api 包只含接口，include 进去运行时无实现；unoptimized 未过 ProGuard、`baritone.api.*` 可读；include 的嵌套 jar 不再 remap，故要求 26.x jar 内为 official 名（待实测） | S02/S12 的 `autoImplementation` 包装；S16 自检嵌套 jar 的 MC 名为 official；A 的 api 坐标仅在"不 include"调试态可选 |
| 5 | mainProject | E：1.21.1→1.21.4；基线/A 隐含 1.21.1 | 采纳，前置条件：G 先提交 1.21.1→1.21.4 编译修复，且与 S05 同一提交窗口完成 | 1.21.4 是 AltoClef 补丁覆盖末版 + cabaletta 当前主开发分支；link 高→低派生红利；代价是一次性暴露 Yarn 改名编译错误 | S05 为硬门禁，失败则临时回退 mainProject=1.21.1 + 1.21.4 整文件 override（仅过渡提交） |
| 6 | legacy/modern 划分 | E/F：legacy 7（含 1.21.11）+ modern 3 | 维持 7+3；1.21.11 不迁入 modern 组，仅命名空间标签改 `mojmap` | 分组依据是 loom 变体与运行时 Java：1.21.11 仍走 `fabric-loom-remap`、Java 21、需 remapJar；modern 是 `fabric-loom` 非混淆、Java 25。"mojmap"≠"非混淆" | S07 不改 settings 分组；F 的 legacy 矩阵节点表不变，只增 mapping 文件校验 |
| 7 | 执行序列合并 | E1–E9、F 1–9、B 六步、G 表11 八步各自成序 | 合并为唯一序列 S01–S24（第八章），按阶段推进，前一提交 CI 全绿才开下一提交 | 四条序列在"1.21.11 基线"与"26.1 工具链切换"两处交汇，若不合并会出现同文件多写与重复验收 | 全部后续子 Agent 以 S 编号为唯一排期依据 |

### 冲突 1 的展开：为何 1.21.11 切 Mojmap 不升难度

G 反对方案 A 的核心论据是"1.21.11 升为高难度、步骤 1 与步骤 5 合并"。逐条核对 G 表9 的 handwritten 量后，这一判断偏保守。G 自己写明 1,180 条 `net.minecraft.*` import 由 mojmap node + preprocessor 自动生成，不该手写；必须手写的 ≈146–206 行里，与"映射命名空间"直接相关的只有 mixin 方法名字符串（约 30 行）与 `RayTraceVer`/`InventoryVer`/`DimensionVer` 等抽象层内部（合计约 60–80 行），其余（`Matrix4f` 返回类型、`ClipContext` 构造、Playground 排除）本就是 26.x 的 API 断裂，与 1.21.11 无映射关系。而 1.21.11 上真正咬人的 `Entity.getPos()→getEntityPos()`（TenorClef 实测占 255 个错误中的 206 个；G 在本仓静态测得 149 处 / 64 文件）无论走 A 还是 B 都必须走 `EntityVer.getPos()` 这个 `@Pattern`，因为改签名的事 mapping 文件吸收不了。也就是说方案 B 省下的只是约 60–80 行抽象层内部改写，代价却是一张 `mapping-26.1-1.21.11.txt` 全量类表（G 自估 400–500 行量级的类改名）压在 1.21.11→26.1 这条同时跨越 Java 21→25、loom-remap→非 remap、MC 大版本 API 断裂的 link 上，且 26.x 非混淆世界里 `@Mixin`/`@Accessor` 字符串不参与 remap，任何残留 Yarn 名都只在 `runClient` 才暴露。

反过来，方案 A 把风险前移到 1.21.11 这个"有 TenorClef + Ostinato 现成答案、且 Java 21、可快速 `runClient` 冒烟"的节点，失败定位成本最低；1.21.11→26.1 的 link 退化为恒等命名 + 纯 API 差异，E 建议的 `mapping-26.1-1.21.11.txt` 退化为稀疏文件（只记 API 迁移项，甚至可省略）。这与 B 的补丁顺序（先 1.21.11 拿基线，再回填 1.21.10/1.21.8/1.21.5）完全同向：1.21.11 一旦在 mojmap 下编译 + 冒烟通过，26.1 只剩工具链与 API 两类变量。

裁决的成立条件有两条，任一不成立即切回方案 B（C 的方案 B：断链 + `versions/26.*/` 整文件 override）：其一，`:1.21.11:migrateMappings` 能产出可裁剪的 Yarn→Mojmap tiny 结果（S06 验收点）；其二，升级后的 preprocessor 在 `mojmap` 节点标签下 remap 不报未映射符号且 `strictExtraMappings` 保持 `true`。切回方案 B 的代价是 G 的 API 适配要改两遍，需在 S06 失败当次提交内决策，不得拖到 S12。

### 冲突 2 的展开：统一口径与 build.gradle 必须满足的断言

现有 `build.gradle` 第 4–5 行为 `tokenize('.')` 后 `"${major}${minor.padLeft(2,'0')}${(patch?:'').padLeft(2,'0')}" as int`。对 `26.3`：`major="26"`（不 pad）、`minor="03"`、`patch="00"`，得 260300；`getJavaVersion()`（第 69 行起）首支 `mcVersion >= 12006 → JavaVersion.VERSION_21`，故返回 21，不是 Java 8。C 的 R6 与 D 第八节"26.3→2603→Java 8"的表述应更正；G"须另加 `>=26000→Java 25` 分支否则误判 21"在**现编码下**成立（260300 确实落进 21 分支），但阈值必须写成 260000 量级，写 `26000` 会被 1.21.x 的 12111 之外的任何 5 位节点（如 26010 若被误传入 mcVersion）误命中，故统一取语义值阈值。

统一口径（S02 落地）：

- `nodeVersion`：preprocessor `createNode` 的 int，5 位 `1.x.y` 风格，26.1/26.2/26.3 = 26010/26020/26030；只供 `//#if MC >=` 使用，现有 216 处宏最大阈值 12100，零改动；G 新增 `//#if MC >= 26000`。
- `mcVersion`：语义值 `major*10000 + minor*100 + patch`，1.21.11=12111、26.3=260300；只供 `getJavaVersion()`、两张版本表查询、`unobfuscated` 判定使用，禁止再与 nodeVersion 混用。
- `unobfuscated = mcVersion >= 260000`。
- `getJavaVersion()` 分支顺序：`>=260000 → 25`；`>=12005 → 21`；`>=11700 → 17`；else 8。
- 两张表（`mappingsVersions`、`fabricApiVersions`）的 key 一律用 nodeVersion；26.x 的 Yarn 项显式 `null` 并在查表处抛带节点名的错误，禁止产出 `net.fabricmc:yarn:null:v2`。

S02 必须写进 `build.gradle` 的配置期断言（失败即 fail the configuration，不留到编译期）：

表2：mcVersion 统一口径的配置期断言清单

| 断言 | 期望值 | 失败含义 |
|---|---|---|
| `nodeVersion(26.3) == 26030 && mcVersion(26.3) == 260300` | 真 | 语义解析或双变量拆分写错 |
| `getJavaVersion(260300) == 25`、`getJavaVersion(12111) == 21` | 真 | 分支顺序或阈值量级错 |
| `unobfuscated(12111) == false`、`unobfuscated(26010) == true` | 真 | 1.21.11 被误判进 modern 组 |
| `mappingsVersions.containsKey(nodeVersion)` 对每个 include 的 yarn/mojmap 节点 | 真 | 会产出 `yarn:null` |
| 26.x 节点不得解析出任何 `net.fabricmc:yarn:` 依赖 | 真 | 非 remap loom 配置期崩 |
| `project.hasProperty("target")` 时 include 列表 ⊆ 对应组 | 真 | legacy job 配置期加载 26.x |

### 冲突 3 的展开：Gradle JVM 与 `-Ptarget` 的分工

裁决采纳 F：统一 loom 1.18-SNAPSHOT + Gradle 9.7.1 + Gradle JVM JDK 25，legacy 子项目 `java.toolchain.languageVersion = 21` 且 `options.release = 21`，产物仍为 class major 65。理由不是"省一个 JDK"，而是 C 引述的硬约束——Loom 1.18 在 JDK 21 的 Gradle JVM 上直接拒绝启动，即便只构建 1.21.1；若 legacy 组强行 JVM 21，就必须让 legacy 子项目继续用 loom 1.7/1.17-remap，与 modern 的 loom 1.18 同根共存，C 的 R1（多 loom 大版本 classloader 冲突）与双 wrapper 同时回归，收益为负。

`-Ptarget=legacy|modern|all` 仍然必要，但它解决的不是 JVM 兼容而是**配置期隔离**：Gradle 会配置所有 include 的子项目，legacy job 若 include 了 26.x，非 remap loom 扩展在配置期就会因缺 `remapJar`/`remapSourcesJar` 或 mappings provider 为 null 而崩，与 JVM 是 21 还是 25 无关。E 已标注"preprocessor 对未 include 节点是否仍生成源码"待实测；S03 的硬验收即"legacy job 配置日志中不出现 26.x 子项目与 `net.fabricmc.fabric-loom` 加载痕迹"，若失败按 E 的退路让 `root.gradle.kts` 的 `createNode` 也按 target 裁剪，CI 命令不变。

遗留风险须显式登记：shadow 8.1.1 / jvmdg 1.2.2 在 Gradle 9.7.1 + JDK 25 下的兼容性为待实测（C 的 R4）；失败顺序固定为"升 shadow 至 8.3+、jvmdg 升版 → legacy 独立 wrapper `gradle-legacy/` → 最后才拆 included build"。拆 included build 是最后手段，因为它会断掉 preprocessor 的 link 链、退回源码分叉，与冲突 1 的裁决相悖。

### 冲突 4 的展开：26.x 改 implementation 后坐标裁决是否仍成立

成立，且 26.x 的非 remap 世界反而让这条裁决更硬。因果链是：非 remap loom 没有 `modImplementation` 配置（C 第六章、Fabric 官方 26.1 迁移文档），26.x 必须写 `implementation("cabaletta:baritone-unoptimized-fabric:26.3")`，但 `include(...)` 保留——include 的嵌套 jar 由 Fabric Loader 在运行时当独立 mod 加载，Loom 原字节拷入 `META-INF/jars/` 不再 remap。因此"用 unoptimized（完整实现、未过 ProGuard、`baritone.api.*` 可读）+ 同坐标 include"在 26.x 依然是正确的唯一组合：换 api 包则运行时 `BaritoneAPI.getProvider()` 无实现，换 standalone 则类名被 ProGuard 改写、AltoClef 的 17 个文件里 63 处 `baritone.*` 引用全部失效，去掉 include 则违背开箱即用（仅作 D 所述 experimental 退路）。

新增的唯一前置条件（D 第五章路径一、E 的 E7 验收）：26.x 的 baritone unoptimized jar 内部对 Minecraft 的引用必须已是 official/Mojmap 名。cabaletta 26.1/26.2/26.3 分支本身用 Mojang mappings，理论上满足；但自建产物（`:fabric:` 的 unoptimized task，跳过 ProGuard）实际输出是否残留 intermediary，必须在 S16 用 `unzip -p` + `javap` 抽查 `baritone/api/BaritoneAPI.class` 与其引用的 MC 类名为 official，未通过不得进 release。另须注意 jvmdg 只作用于本工程 `remapJar` 产物，不会降级嵌套 jar，故 26.x 产物 class major 69 与嵌套 baritone 69 一致、运行时强制 JDK 25，README 与 `fabric.mod.json` 的 `depends.fabricloader` 都要写清（loader 0.19.5）。

A 的官方坐标（`baritone-api-fabric-<Baritone版本>`，如 `1.20.0-26.3`，Wurst7 即用此形态）并非错，而是适用另一模型：Baritone 由玩家单独安装、本 mod 只编译期依赖。本项目不自托管 Baritone 时它才有意义；一旦决定 include（本项目既定），就必须在 Pages maven 上把官方资产重发布为 MC 版本坐标（`26.3`、`1.21.4+ac1`），`BUILD-info.json` 记录原始 asset 名与 tag，与 F 表6 裁决一致。

### 冲突 5 的展开：mainProject 改 1.21.4 的前置条件与退路

采纳 E。三条理由按权重：1.21.4 是 `MiranCZ/baritone_altoclef` 补丁覆盖的最后一个版本，`AltoClefSettings`、inventory/tool 行为、pathing hooks 全齐，主工程源码可直接对着"功能最完整、无需 `//#if` 兜底"的 API 书写；cabaletta 自2026年9月起主开发分支即 `1.21.4`，1.21.5+ 补丁移植对标主线 diff 最小；preprocessor 是"高版本 link 低版本、从主工程向下派生"，1.21.4 位于 legacy 链中段，向下 1.21.3/1.21.1 只需处理删减，向上 1.21.5/1.21.8/1.21.10 由 `mc12104.link(mc12105)` 等反向派生。

前置条件（硬门禁，写在 S05 的验收里）：G 必须在 S05 之前（或与 S05 同提交窗口）提交 1.21.1→1.21.4 的 Yarn 改名修复，使 `src/main` 未加 `//#if` 的代码在 Yarn 1.21.4+build.1 下零错误编译；`:1.21.4:build`、`:1.21.3:build`、`:1.21.1:build` 三者同时绿才算通过。若 G 排期不允许，退路是 S05 只加 1.21.3/1.21.4 节点、`versions/mainProject` 暂留 1.21.1 并在 `versions/1.21.4/` 放整文件 override，但这条退路使 1.21.4 成为"半个主工程"，必须在 S07 之前完成迁移，不得带进 26.x 阶段。不采纳 mainProject=26.3：那会要求全部 `src/main` 按 official 名书写、放弃 Yarn 段自动 remap 红利，并向 1.21.x 做全量反向 mapping，与冲突 1 的减负思路直接相悖。

### 冲突 6 的展开：1.21.11 归组

维持 legacy 7 + modern 3，1.21.11 不迁入 modern。分组判据是三个物理属性而非"用哪套名字"：loom 变体（`fabric-loom-remap` vs `fabric-loom`）、运行时 Java（21 vs 25）、是否经过 remapJar（是 vs 否）。1.21.11 在方案 A 下只是"源码以 official 名书写、仍由 loom-remap 从 intermediary remap 到 official"，它依然是混淆 MC、依然 Java 21、依然产出 class major 65、依然走 `shadowJar → remapJar →（replaceJar 短路）`；modern 组则是非混淆、`options.release=25`、不注册 remapJar/downgradeJar/replaceJar、`build.dependsOn jar`。把 1.21.11 划进 modern 会迫使它改用非 remap loom 与 JDK 25 运行时，等于把 1.21.10→1.21.11 这条同代码 link 变成跨 loom 断点，且与 Baritone 1.21.11 分支 `java_version=21` 冲突（B 表4）。

需要在 E/F 的产物里同步体现的一点：legacy 组内 1.21.11 的 `createNode` 第三参数写 `"mojmap"`，其余 6 个写 `"yarn"`；F 的 legacy 矩阵项给 1.21.11 额外加一条"mapping 文件存在且非空、`strictExtraMappings=true`"的断言，其余 legacy 节点不校验 mapping 文件。

## 二、节点与分组最终形态

最终覆盖集合为 10 个节点，严格等于 Baritone 在区间内"有分支且有可构建产物"的节点，跳过 1.21（由 1.21.1/v1.11.3 覆盖）、1.21.2（复用 1.21.3）、1.21.6/1.21.7（复用 1.21.8）、1.21.9（复用 1.21.10）、26.1.1/26.1.2（26.1 分支 `minecraft_version` 实为 26.1.2）与 26.4（无分支）。

表3：10 节点最终形态（分组 / 命名空间 / loom / Java / Baritone）

| 节点 | nodeVersion | 组 | createNode 标签 | loom 变体 | Java | Baritone 线 |
|---|---:|---|---|---|---:|---|
| 1.21.1 | 12101 | legacy | yarn | fabric-loom-remap 1.18 | 21 | v1.11.3 |
| 1.21.3 | 12103 | legacy | yarn | fabric-loom-remap 1.18 | 21 | v1.12.0 |
| 1.21.4 | 12104 | legacy（mainProject） | yarn | fabric-loom-remap 1.18 | 21 | v1.13.1（MiranCZ 补丁） |
| 1.21.5 | 12105 | legacy | yarn | fabric-loom-remap 1.18 | 21 | v1.14 |
| 1.21.8 | 12108 | legacy | yarn | fabric-loom-remap 1.18 | 21 | v1.15 |
| 1.21.10 | 12110 | legacy | yarn | fabric-loom-remap 1.18 | 21 | v1.16 |
| 1.21.11 | 12111 | legacy | mojmap | fabric-loom-remap 1.18 | 21 | v1.17.0 / Ostinato 1.21.11 |
| 26.1 | 26010 | modern | ""（非混淆） | fabric-loom 1.18 | 25 | v1.18（MC 26.1.2） |
| 26.2 | 26020 | modern | "" | fabric-loom 1.18 | 25 | v1.19.0 |
| 26.3 | 26030 | modern | "" | fabric-loom 1.18 | 25 | v1.20.0 / Ostinato 26.3（首选） |

link 链与 mapping 文件最终只需两张：`mc12101.link(mc12103)`、`mc12103.link(mc12104)`、`mc12104.link(mc12105)`、`mc12105.link(mc12108)`、`mc12108.link(mc12110)` 均不传文件；`mc12110.link(mc12111, file("versions/mapping-1.21.11-1.21.10.txt"))` 必建且全量（Yarn→Mojmap，由 `migrateMappings` 产出裁剪）；`mc12111.link(mc26010, file("versions/mapping-26.1-1.21.11.txt"))` 稀疏/可省；`mc26010.link(mc26020)`、`mc26020.link(mc26030)` 不传文件。现有 3 张老 mapping 文件（1.17.1-1.16.5 等）随老节点退出 include 而不再被引用，本轮保留不删，待 10 节点全绿后单独提交清理（或永久保留作兼容层）。

来源优先级按节点分档：1.21.1/1.21.4 取 `MiranCZ/baritone_altoclef` 已打补丁 dist（版本串 `+ac1`）；1.21.3/1.21.8 先 probe 官方 Release 资产再镜像重发布；1.21.5/1.21.10 锁 cabaletta 分支 commit 自建；1.21.11 优先复用 TenorClef/Ostinato 1.21.11 产物（基线记 `23723891`，B 已更正其为 Ostinato 分支提交，与 cabaletta 头部关系未核实），否则锁 cabaletta `1.21.11` 自建；26.1/26.2 自建（JDK 25、跳过 ProGuard）；26.3 首选 Ostinato 26.3（TenorClef 已验证含 AltoClef hooks），采用前须 `javap` 核对 `AltoClefSettings` 与 `IBuilderProcess` 签名（B 未核实项②）。

## 三、唯一总执行序列 S01–S24

序列的唯一性是本次裁决的核心交付：E、F、B、G 四条原序列在"1.21.11 基线"与"26.1 工具链切换"两处交汇，若各自推进会出现同文件多写与重复验收。以下 S 编号是后续所有子 Agent 的唯一排期单位；一步 = 一个 commit = 一次可 revert 的回退粒度；标"串行"者必须在前一步硬验收全绿后开始，标"并行"者可在同阶段内由不同子 Agent 同时推进（前提见第五章独占表）。

### 阶段 0：基线与工具链（S01–S03，全串行）

表4：阶段 0 提交、归属、前置与硬验收

| 步 | 提交主题 | 归属 | 并行性 | 前置 | 硬验收 | 回退 |
|---|---|---|---|---|---|---|
| S01 | chore: 记录 10 节点契约与待实测清单 | H/D/A | 串行起点 | 无 | `docs/agent/H-集成裁决.md` 与 JSON 的节点集、编码、分组一致；不改 BASELINE | revert 单 commit |
| S02 | build: mcVersion/nodeVersion 双变量 + 断言 + getJavaVersion 25 分支 | C/E | 串行 | S01 | 表2 六条断言全过；`:1.21.1:properties` 打印 12101/12101；无 `yarn:null` | revert；回到 c2041a3+loom1.7 原状 |
| S03 | build: preprocessor 升级 + loom 1.18 统一 + wrapper 9.7.1 | C/E | 串行 | S02 | `:1.21.1:build` 绿、class major 65；升级前后 preprocess 输出 diff 仅空行/注释；Gradle JVM=25 | revert；失败换 Fallen-Breath `d452ef7612` |

S03 是全场第一个高危点：它同时换 preprocessor、loom、Gradle 三个大版本，必须单独成 commit，禁止与 S04 合并。若 shadow/jvmdg 在 Gradle 9 + JDK 25 下加载失败，按第一章冲突 3 的降级顺序处理，不在本 commit 内顺手改节点。

### 阶段 1：legacy 主干与 1.21.11 基线（S04–S09）

表5：阶段 1 提交、归属、前置与硬验收

| 步 | 提交主题 | 归属 | 并行性 | 前置 | 硬验收 | 回退 |
|---|---|---|---|---|---|---|
| S04 | build: settings 按 -Ptarget 分组裁剪 include | E | 串行 | S03 | `./gradlew -Ptarget=legacy :1.21.1:help` 日志无 26.x 与 `net.fabricmc.fabric-loom` 痕迹；失败则 root 的 createNode 同步按 target 裁剪 | revert |
| S05 | build: 加 1.21.3/1.21.4 节点 + mainProject→1.21.4 | E + G（同窗口） | G 的修复补丁可与 S04 并行预备，合入串行 | S04 | `:1.21.4:build`/`:1.21.3:build`/`:1.21.1:build` 全绿；G 的 1.21.1→1.21.4 修复已合；Baritone 1.21.4 取 `+ac1` 补丁 jar | mainProject 临时回 1.21.1 + 1.21.4 整文件 override（过渡，S07 前必须撤销） |
| S06 | build: 1.21.11 切 mojmap + 生成 mapping-1.21.11-1.21.10.txt | C/E | 串行 | S05 | `migrateMappings` 产出可裁剪；`:1.21.11:build` 绿且 `strictExtraMappings=true`；抽查 10 个 `@Mixin` target 为 official 名 | 失败当次决策切方案 B（断链 + override），不得拖到 S12 |
| S07 | src: EntityVer.getPos @Pattern + 149 处调用收敛 | G | 与 S06 的 mapping 生成可并行（不同文件域） | S06 的编译错误清单 | `:1.21.11:compileJava` 0 error；残留错误全部非 `getEntityPos` 族；`:1.21.11:runClient` 进主菜单、14 个按名注入 mixin 全通过 | revert G commit，保留 S06 |
| S08 | build: 加 1.21.5/1.21.8/1.21.10 节点 + 表补全 | E | 串行 | S07 | 三节点 `:build` 绿；Yarn/Fabric API 实拉成功、无 null 坐标；`:1.21.10:compileJava` 0 error 即回写"getPos 改名起于 1.21.11" | 从 `legacyNodes` 摘掉坏节点，root 的 createNode 可留 |
| S09 | baritone: 1.21.5/1.21.10/1.21.11 自建 unoptimized 并发布 +ac1 | B/D/F | 与 S08 的构建文件改动可并行（只动 `scripts/ci/` 与 Pages） | S07（1.21.11 基线）、S08（节点存在） | 三个 jar 含 `baritone/api/BaritoneAPI.class`、class major 65、无 proguard task；`BUILD-info.json` commit 非空；Pages HEAD 探测 200 | 坐标版本串回退到上一不可变版本，不重编 Baritone |

S07 是 B 与 G 的交汇点，必须合为一个提交窗口：B 提供 1.21.11 的 patch 系列（或 Ostinato 1.21.11 jar），G 提供 `EntityVer` 的 10 行 `@Pattern` 与 64 文件 149 处调用收敛，两者缺一 `:1.21.11:compileJava` 都不可能绿。G 原表11 的"步骤 1 只改 10 行"在方案 A 下仍成立——Mojmap 的类名改写由 S06 的 mapping 自动吸收，G 在 S07 只负责改签名部分；G 表9 中余下的抽象层（`DimensionVer`、`RayTraceVer`、`InventoryVer`、mixin 方法名）顺延到 S11，不塞进 S07。

### 阶段 2：modern 打通（S10–S13，全串行）

表6：阶段 2 提交、归属、前置与硬验收

| 步 | 提交主题 | 归属 | 并行性 | 前置 | 硬验收 | 回退 |
|---|---|---|---|---|---|---|
| S10 | build: 加 26.1/26.2/26.3 非 remap 节点 + unobfuscated 分支 + resources override | C/E | 串行 | S09 | `-Ptarget=modern` 下三节点 `:build` 绿；日志无 `remapJar`/`downgradeJar`；`remapSourcesJar` 已改 `builtBy classes`；class major 69 | `modernNodes` 置空，26.x 标未交付 |
| S11 | src: 26.1 Mojmap 手写适配（≈146–206 行）+ 26.x mixin 方法名核对 | G（+B 的 26.1 patch） | B 的 patch 可与 S10 并行预备 | S10 | `:26.1:compileJava` 0 error；错误按 `net.minecraft.*`（映射问题）与 `baritone.*`（patch 问题）分开记录；`:26.1:runClient` 无 MixinApplyError | revert G commit，26.1 退回未交付 |
| S12 | baritone: 26.1/26.2 自建（JDK25、implementation+include）+ 26.3 接 Ostinato | B/D/F | 与 S11 可并行（脚本域 vs 源码域） | S10 | 三个 jar class major 69、MC 引用为 official 名（javap 抽查）；26.3 的 `AltoClefSettings` 签名 javap 与 MiranCZ 一致；嵌套 jar 能被 Loader 独立加载 | 退路：26.x 只 `implementation` 不 include，产物标 experimental 并在 release body 声明需单独安装 Baritone |
| S13 | build: loader 0.19.5 分节点统一 + fabric.mod.json depends/mixin compatibilityLevel 按节点展开 | C/E/G | 串行 | S12 | 10 节点 `:build` 全绿；26.x `depends` 含 `fabric-api` 不含 `fabric`、`minecraft: "~26.3"`、`compatibilityLevel=JAVA_25`；legacy 仍 `JAVA_21` | 按节点回退 loader 到 0.16.2/0.17.2 |

S10 与 S11 必须分开：S10 只引入工具链与非 remap 骨架（此时 26.x 编译失败是预期的，允许 `:jar` 通过即可），S11 才引入源码适配，这样"映射没生效"与"API 没跟上"两类错误不会混在一起。E 标注的 `processResources` 对 `versions/26.*/resources/fabric.mod.json` 的 override 合并是否被 `duplicatesStrategy EXCLUDE` 吃掉，在 S10 实测；若发生，在 S13 用 `processResources` 按 `unobfuscated` 排除主资源解决。

### 阶段 3：26.2/26.3 收口与全量冒烟（S14–S17）

表7：阶段 3 提交、归属、前置与硬验收

| 步 | 提交主题 | 归属 | 并行性 | 前置 | 硬验收 | 回退 |
|---|---|---|---|---|---|---|
| S14 | src: 26.2/26.3 增量适配 + 三处高风险回归 | G | 串行 | S13 | `:26.2:compileJava` 与 26.1 的 `git diff` 为空或 ≤20 行；`:26.3:compileJava :26.3:test :26.3:runClient` 全绿；重点回归 `RayTraceUtils.fluidHandling`、`EndPortalFrameBlock.EYE`、`PortalManager` | revert；26.3 单独标 experimental 不影响 26.1/26.2 |
| S15 | qa: 10 节点 runClient 冒烟记录 + class major / mixin audit 脚本 | G/F | 与 S14 的脚本部分可并行 | S14 | 每节点进主菜单、无 `NoClassDefFoundError`/`MixinApplyError`；14 个按名注入 mixin 的 `javap` 对照全通过（可抄 TenorClef `port-check`） | 不回退代码，先二分定位节点 |
| S16 | qa: Baritone 嵌套 jar official 名 + 字节码档位 + 来源自检固化进 BUILD-info | D/F | 与 S15 可并行 | S12、S14 | 10 个 BUILD-info 的 `class_major` 为 65/69、`proguard:false`、MC 名为 official；任一不符即红 | 坐标版本串回退 |
| S17 | docs: 回写 BASELINE 第 2/4 节与 baritone-versions.json 的实测字段 | H（主 Agent 执行） | 串行，必须最后 | S16 | 只改已实测字段；403/未核实项保持 `unverified`；与 D 的矩阵 CSV 值域一致 | revert 文档 commit |

S17 被刻意放在全量冒烟之后：BASELINE 与 `baritone-versions.json` 是共享事实源，提前回写会让并行子 Agent 读到"看似已核实"的推测值。S15 的 `runClient` 是唯一能抓出"编译绿但映射/mixin 错"的手段，不得以 `:build` 替代；G 已指出 26.x 非混淆 loom 下 `@Mixin`/`@Accessor` 字符串不参与 remap，`defaultRequire:1` 下任一未注入即启动失败，这正是门禁价值所在。

### 阶段 4：CI 与发布（S18–S24）

表8：阶段 4 提交、归属、前置与硬验收

| 步 | 提交主题 | 归属 | 并行性 | 前置 | 硬验收 | 回退 |
|---|---|---|---|---|---|---|
| S18 | ci: build.yml 双组矩阵骨架（两组 Gradle JVM=25，legacy toolchain 21） | F | 可与 S14–S16 并行写，合入在 S17 后 | S13 | 10 个 job 全启动；modern 配置期不报 `remapJar` 缺失；legacy 日志无 26.x 痕迹 | revert build.yml |
| S19 | ci: wrapper 固化 + 三层缓存（key 带 legacy/modern 后缀） | F | 串行 | S18 | 两组均打印 Gradle 9.7.1 + JVM 25；二次 run 命中 `FROM-CACHE`；两组 cache key 不互污 | revert |
| S20 | ci: probe 自检 + 矩阵 CSV 回写（403→blocked_by_policy，禁写 available） | F | 与 S21 可并行 | S19 | probe.json 10 条含 `selected`；网络不可达时值域不含 `available`；PR 不写 CSV | revert |
| S21 | ci: collect-jar 与产物命名 `altoclef-<mc>-<ver>.jar` + class major 断言 | F | 与 S20 可并行 | S19 | 每个 artifact 恰 1 jar + 1 `.sha256`，无 sources/dev 混入；major 65/69 断言通过 | revert |
| S22 | ci: baritone-build 十 leg + Pages 发布幂等（含 +ac1 不可变版本） | F/D | 串行 | S20、S21、S09、S12 | force-build 下 10 leg 均产出；重复发布 no-op；改字节被拒 exit 3；Pages HEAD 200 | 回滚坐标版本串，Pages 已发布版本不动 |
| S23 | ci: workflow_dispatch 冒烟（target=all, baritone_mode=force-build, release 留空） | F | 串行 | S22 | 按 F 第七章 7 条清单全通过，含"注入一个失败节点后其余 9 个仍跑完、gate 红、release 不触发" | revert 触发提交，不 revert 已绿代码 |
| S24 | ci: release gate + tag/dispatch 发布 + javadoc 改造 | F | 串行 | S23 | 仅 gate=success 且显式 release 输入才建 Release；10 jar + SHA256SUMS + BUILD-info，`sha256sum -c` 全绿；body 两段式、unverified 落第二段；javadoc 走独立分支不清除 `maven/` | revert release commit；已发 Release 用 GitHub 侧删 asset，不强推 |

F 原 9 commit 与本序列的映射：F1→S18、F2→S19、F3→S20、F4→S21、F5→拆入 S04/S13、F6→S22、F7→S23、F8→S24、F9→S24。E1–E9 映射：E1→S03、E2→S02、E3→S03、E4→S05、E5→S08、E6→S06、E7→S10、E8→S13、E9→S18。B 六步映射：1→S07/S09、2→S08、3→S11、4→S14、5→S14、6→S05（不重打补丁）。G 表11 映射：步骤 0→S05 回归锚、1/1b→S07、2/3/4→S08、5/5b→S11、6/7→S14。

### 阶段间的硬闸门

四个闸门决定能否进入下一阶段，任一不过即停在该阶段内修复，不带着红灯前进：S03 后"老节点语义不变 + Gradle JVM 25 可跑 1.21.1"；S09 后"1.21.11 在 mojmap 下编译 + runClient 双绿，且 1.21.10/1.21.8/1.21.5 回填完成"；S16 后"26.1/26.2/26.3 编译 + runClient 绿、嵌套 Baritone 为 official 名 + class major 正确"；S23 后"CI 冒烟 7 条清单全过"。闸门失败时的回退粒度始终是单个 S 提交；唯一例外是 S06 失败需当场在"方案 A 继续修"与"切方案 B"之间二选一，这个决策不得留到 S10 之后。

## 四、并行冲突矩阵

并行安全的判据是"两个子 Agent 的写集不相交，且不存在配置期互相影响的隐含耦合"。Gradle 的特殊性在于：即使两个 Agent 只各改一个构建文件，`root.gradle.kts` 的 `createNode` 与 `settings.gradle.kts` 的 include 不同步也会在配置期炸，因此四个根构建文件视为**一个逻辑独占单元**，不允许拆给不同 Agent 同时改。

表9：文件/目录并行冲突矩阵

| 路径 | 主要写入方 | 并发规则 | 冲突说明与处置 |
|---|---|---|---|
| root.gradle.kts | E（C 审阅） | 独占，整阶段归 E | createNode/link/mapping 与 settings include 必须原子同步；C 的 loom/preprocessor 改动由 E 在同一提交内落，C 只给补丁文本 |
| settings.gradle.kts | E | 独占，与 root 同锁 | `-Ptarget` 裁剪与 createNode 裁剪必须同提交，否则 legacy 配置期崩 |
| build.gradle | C（E 审阅） | 独占，S02/S03/S10/S13 归 C 单一执行者 | mcVersion 双变量、unobfuscated 分支、依赖包装、任务链全在此文件；D 的仓库顺序、F 的 `-Pbaritone.repo` 开关都以补丁形式交 C 合入，不直接写 |
| gradle.properties | C | 独占 | loader_version、mod_version 单一真源；F 只读取不改 |
| gradle/wrapper/gradle-wrapper.properties | C | 独占（S03） | 与 loom 版本强耦合，F 的 S19 只固化不升版 |
| versions/mainProject | E | 独占（S05） | 与主工程源码基准强耦合，必须与 G 的修复同窗口 |
| versions/mapping-*.txt | E 生成、G 审阅 | 独占（S06/S10）；G 只提条目需求 | 方向写反会静默改坏名字，只允许 E 落盘 |
| versions/<节点>/src/main/java（override） | G | 按节点目录可并行：G 写 26.\*，E 不写 java | 同一节点目录内独占；不同节点目录可并行 |
| versions/<节点>/src/main/resources | G（fabric.mod.json/mixins.json）、E（目录创建） | 目录创建归 E 一次完成，之后内容归 G 独占 | 避免 E 重建目录覆盖 G 的 override |
| src/main/** | G | 整棵 `src/main` 归 G 独占 | 149 处 getPos 与 @Pattern 改动跨 64 文件，不允许他人同时 formatter/改名 |
| scripts/ci/**（probe/build-baritone/pack-maven/publish-pages/collect-jar/stage-release） | F | 目录内按脚本可并行（不同文件名），同一脚本独占 | D 只给规格与 BUILD-info 模板，不直接写脚本 |
| scripts/ci/baritone-lock.json | D 维护、F 消费 | 独占归 D，F 只读 | lock commit 由 D 更新，避免 F 的 job 与人工 bump 打架 |
| .github/workflows/build.yml | F | 独占 | 与 S18–S24 同一执行者；E/C 不直接改，只在 PR 中评论 |
| .github/workflows/javadoc-publish.yml | F | 独占（S24） | 与 gh-pages 分支分离，不与 Pages maven 互 CLEAN |
| docs/agent/H-集成裁决.md | H | 独占（本轮已写完，后续仅 H 追加裁决补记） | 其他 Agent 只读，异议写各自报告的"对 H 的复议"段 |
| docs/agent/{A..G}-*.md 与 D 矩阵 CSV | 原作者只读存档；CSV 的 4 个状态列由 CI 回写 | 报告正文冻结；CSV 仅 S20 的 probe job 写指定列 | 禁止子 Agent 改写他人报告的结论段 |
| docs/BASELINE.md | 主 Agent（S17） | 全局独占，仅阶段末一次写 | 共享事实源，提前写会让并行 Agent 误信 |
| docs/baritone-versions.json | 主 Agent（S17） | 全局独占，与 BASELINE 同提交 | 两文件必须同提交同步，禁止分两次 |
| libs/baritone/（若采用 flatDir 过渡） | D | 独占；不入 git | 仅 development 态，CI 不消费 |
| gh-pages 分支 maven/ | S22 的 publish job | 独占（CI 单写者），javadoc 走独立分支 | 并发 run 靠 retry 3 次 + 拒绝覆盖，不强推 |

由此得出三条可并行组合（在闸门允许的前提下）：组合一，S04（E，settings/root）与 G 预备 1.21.1→1.21.4 修复补丁（只改 `src/main`，不提交到 main）可同时推进，合入在 S05；组合二，S08（E 改四个构建文件）与 S09（B/D/F 写 `scripts/ci/` 与 Pages）可并行，因为写集不相交；组合三，S14（G 改 `src/main` 与 `versions/26.*`）与 S18–S21（F 只写 workflows 与 scripts）可并行，S22 起必须等 S14/S16 闸门。禁止的组合：C 与 E 同时改 `build.gradle`/`root.gradle.kts`；G 与 E 同时建 `versions/26.*` 目录；任何 Agent 与 S17 同时写 BASELINE 或 JSON；F 的 publish job 与人工往 gh-pages 推 jar。

## 五、分支与合并策略

基线约定"每个子 Agent 用 `agent/<topic>` 分支"与"四份根构建文件逻辑独占"之间存在真实冲突：若 C 与 E 各在 `agent/C-buildchain`、`agent/E-nodes-mappings` 上同时改 `build.gradle` 与 `root.gradle.kts`，合并时必然产生语义冲突（不是文本冲突，而是 `mcVersion` 与 `nodeVersion` 被两套实现各写一遍），这类冲突最贵。裁决采用**按阶段独占主干 + 主题分支只用于可并行写集**的混合策略。

### 分支拓扑

表10：分支用途与合并方式

| 分支 | 用途 | 写集 | 合并方式 |
|---|---|---|---|
| main | 唯一集成主干，每个 S 提交都落在这里 | 全部（经合并） | 每个 S 一个 commit， squash merge |
| agent/E-nodes | S04/S05/S06/S08/S10/S13 的 root/settings/versions 改动 | root.gradle.kts、settings.gradle.kts、versions/mainProject、mapping 文件、目录骨架 | fast-forward 或 squash，合并即触发 CI |
| agent/C-build | S02/S03 的 build.gradle 与 wrapper 改动 | build.gradle、gradle-wrapper.properties、gradle.properties | squash，合并前 rebase 到最新 main |
| agent/G-src | S05 修复补丁、S07、S11、S14、S15 | src/main/**、versions/<节点>/src/main/** | squash；长活分支每日 rebase main，冲突只在 G 自己域内解 |
| agent/B-patches | 1.21.5→1.21.11→26.x 的 patch 系列与 Ostinato 选型验证 | 独立 `baritone-patch/<mc>` 分支族 + docs/agent/ 补充 | patch 系列不进 main，只把构建出的 jar 与 lock 交 D |
| agent/D-supply | lock 文件、BUILD-info 模板、Pages 布局规格 | scripts/ci/baritone-lock.json、docs/agent/ 补充 | squash；不碰 build.gradle |
| agent/F-ci | S18–S24 | .github/workflows/**、scripts/ci/**（除 lock） | squash，合并前 rebase |

规则一：四份根构建文件（root.gradle.kts、settings.gradle.kts、build.gradle、gradle.properties 含 wrapper）在任一时刻只有一个"在制分支"持有，按 S02/S03（C）→ S04/S05/S06/S08（E）→ S10/S13（C 与 E 在同一 `agent/E-nodes` 上由 C 以补丁形式交付、E 落盘）的顺序轮转；交接时前一支必须已合并 main 且 CI 绿。规则二：`agent/G-src` 是唯一长活分支，因为 `src/main` 改动跨多个 S 提交且依赖各节点编译错误清单；它只 rebase main，从不把 main 合并进自己，避免 merge commit 污染 bisect。规则三：`agent/B-patches` 的 baritone patch 系列与 AltoClef 主仓解耦（Baritone 是独立仓库/submodule），B 不往 main 提交 Baritone 源码，只提交"哪个 commit、哪个 jar、哪个 +acN 版本串"的结论给 D。规则四：任何分支不得修改 docs/BASELINE.md、docs/baritone-versions.json、docs/agent/H-集成裁决.md 及他人报告；异议写在自己报告的"对 H 的复议"段，由 H 在 S17 前统一裁决并追加到 H 报告。

### 避免覆盖的具体做法

每次开新 S 之前执行 `git switch main && git pull --ff-only && git switch -c agent/<topic>-Sxx`（或从已有主题分支 `git rebase main`），确保基线是最新已绿 main；合并一律走 PR + squash，PR 描述必须写 S 编号、硬验收命令与实测输出片段，不写"应该可以"。CI 对 `agent/*` 分支只跑 `:build`（省额度），对 main 跑全部门禁；`workflow_dispatch` 冒烟（S23）只在 main 上跑。若两个 PR 同时改到相邻文件（典型 S08 与 S09），先合 S08，S09 的 PR rebase 后重跑 CI 再合，不采用"先合再说、红了再修"。回退一律 `git revert <S-commit>` 生成新提交，禁止 `reset --hard` 已推送的 main，保证每个 S 的回退本身也可审计；Pages 上已发布的不可变 baritone 版本永不回滚，只回滚 AltoClef 侧坐标版本串。

## 六、全局验收口径

验收分六层，逐层收紧；低层绿不代表高层绿，26.x 的风险恰恰集中在高层。下表是全局统一口径，各 S 的"硬验收"列引用本表编号。

表11：全局六层验收口径

| 层 | 项目 | 判据 | 覆盖节点 | 执行位置 |
|---|---|---|---|---|
| L0 | 配置期 | 表2 六条断言全过；无 `yarn:null`；legacy 日志无 26.x 配置痕迹 | 全部 | 本地 + CI 每个 job 开头 |
| L1 | 编译 | `:<node>:compileJava` 与 `:<node>:build` 零错误；`strictExtraMappings` 保持 true | 10 | CI 矩阵逐节点 |
| L2 | 字节码 | `javap -verbose` 的 `major version:` 为 65（1.21.1–1.21.11）/ 69（26.1–26.3）；嵌套 baritone jar 同档 | 10 | S13/S16 + F 的 collect-jar |
| L3 | 映射与 mixin | 1.21.11 产物内 `@Mixin` target 为 official 名；26.x 的 14 个按名注入方法经 `javap` 对照 Mojmap 全通过；`defaultRequire=1` 下无未注入 | 1.21.11、26.\* | S06/S15，`port-check` 脚本 |
| L4 | 资源 | `fabric.mod.json` 的 `depends` 含 `fabric-api` 不含 `fabric`，26.x 含 `minecraft:"~26.3"`、`fabricloader:">=0.19.5"`；`altoclef.mixins.json` 的 `compatibilityLevel` 为 JAVA_21/JAVA_25 | 10 | L2 同批解包断言 |
| L5 | 运行时 | `:<node>:runClient` 进到主菜单，无 `NoClassDefFoundError`/`MixinApplyError`，`#help` 有响应；嵌套 baritone 能被 Loader 独立加载 | 10（至少 1.21.4、1.21.11、26.3 必跑） | 本地 S07/S11/S14/S15；CI 用 mixin audit 近似 |
| L6 | 发布 | `workflow_dispatch(target=all, release 空, baritone_mode=force-build)` 冒烟 7 条清单全过；gate=success 且显式 release 输入才建 Release；10 jar + SHA256SUMS + BUILD-info，`sha256sum -c` 全绿；body 两段式 | 10 | S23、S24 |

补充口径四条。其一，legacy 组日志必须出现 `remapJar`（1.21.11 亦不例外），modern 组必须只出现 `jar`、不得出现 `remapJar`/`downgradeJar`；这是分组裁决是否落地的机器判据。其二，Baritone 产物自检三件套不可省：`fabric.mod.json` 的 id/depends 与目标 MC 一致、`BaritoneAPI.class` 存在、MC 类引用为 official 名；`proguard` task 不得进入任务图（JDK 25 下读 jmods 会失败，且 api/standalone 都不能被 include）。其三，26.x 在未完成 L5 之前一律标 experimental，release body 必须如实写"未做客户端冒烟"，CI 的 class-major 与 jar 结构自检不得被表述为运行时验证。其四，1.21.6 属"官方声明覆盖但协议号不同（771 vs 772）"，只承诺"声明支持 + CI 编译通过"，不承诺运行时验证；这一点写进 compatibility 说明，避免后续被当成已测事实。

## 七、口径纪律：当前仍不能写成事实的项

以下条目在本轮证据下只能是"待实测/未核实"，后续任何提交、release body、BASELINE 回写都不得把它们升级为既成事实；S17 只允许回写已被 L0–L6 实测覆盖的字段。

表12：禁止写成事实的口径清单

| # | 条目 | 当前可用表述 | 什么时候可升级 |
|---:|---|---|---|
| 1 | MiranCZ maven 各版本 artifact 是否存在 | 直连 403 且响应体为 `policy_default_denied`，属出网策略，不证明路径缺失；标 `blocked_by_policy`/`unverified` | S20 在 Runner 上 probe 返回 200 并记录响应码 |
| 2 | cabaletta 各 Release 的 asset 清单与签名校验 | v1.11.3/v1.12.0/v1.20.0 有镜像转录，v1.13–v1.16 补丁号未核实 | 逐 tag 拉取 asset 并 GPG 验签后 |
| 3 | 1.21.11 锁 commit `23723891` 属于 cabaletta | 该 SHA 是 **Ostinato 1.21.11** 分支提交（B 已更正），与 cabaletta 1.21.11 头部关系未核实 | 做 commit 存在性比对后 |
| 4 | Ostinato 26.3 / 23william90 26.3 的 `AltoClefSettings` 签名与 MiranCZ 逐字一致 | 未做 `javap`；TenorClef 跑通 `:26.3:compileJava` 只能证明其自身源码匹配 | S12 的 javap 对照通过 |
| 5 | 1.21.9/1.21.10 是否已出现 `getPos` 改名 | 未核实；S08 的 `:1.21.10:compileJava` 结果即为答案 | S08 实测后回写 B/G |
| 6 | `DimensionType` getter、`PlayerInventory.main/selectedSlot`、`SlotActionType→ClickType`、`PortalManager` 可见性在 26.x 的具体形态 | 推断，待 S11 编译验证 | S11 零错误编译后 |
| 7 | loom 1.18 + Gradle 9.7.1 + JDK 25 下 shadow 8.1.1 / jvmdg 1.2.2 可用 | 待实测（C 的 R4）；1.14.4–26.3 全覆盖是第三方实测结论，非本仓实测 | S03 实跑通过 |
| 8 | 升级后 preprocessor 对 `mojmap` 标签与非混淆（mappingsProvider=null）节点的行为 | 待实测；`""` 与 `"mojmap"` 的合法取值是从上游提交与在产工程反推，官方无枚举文档 | S06/S10 配置期与 remap 通过 |
| 9 | `-Ptarget=modern` 时 preprocessor 是否仍为未 include 的 legacy 节点生成源码 | 待实测（E 标注），失败则 root 同步按 target 裁剪 createNode | S04 日志验证 |
| 10 | Baritone 各分支 unoptimized 产物在 `fabric` 子项目的 task 名 | 可能是 `unoptimizedJar`/`jar`/自定义，A–D 均未读到各分支 build.gradle 原文 | F 的脚本首次探测后把 task 名固定进 lock 文件 |
| 11 | 26.x baritone unoptimized jar 内 MC 引用已为 official 名 | 由分支用 Mojmap 推导，未拆包验证 | S16 拆包 + javap 通过 |
| 12 | 1.21.5/1.21.10/1.21.11/26.2 的 Fabric API 精确版本与 26.x MixinExtras 构建号 | 未逐条核实，落地以 fabricmc.net/develop 与 maven 目录为准 | S08/S10 实拉成功 |
| 13 | 12 个老节点（≤1.20.6）在本次改造后仍可编译 | 本轮退出 include，未回归；老目录与老 mapping 保留但**不承诺可用** | 单独用 `legacy_extra` dispatch 实测（不进 release） |
| 14 | 1.21.6 运行时可用、26.1.1/26.1.2 单独产物 | 1.21.6 仅声明支持；26.1.1/26.1.2 复用 26.1（其 `minecraft_version=26.1.2`） | 明确不做单独节点，属口径而非待实测 |
| 15 | 源仓库 `MarvionKirito/altoclef` 与已导入 MiranCZ fork 的 `BeatMinecraftTask`/配置差异取舍 | 基线记为"待核"，本轮未裁决，不影响 10 节点构建 | 主 Agent 单独立项，不阻塞 S01–S24 |

另有一条流程纪律：H 本轮裁决基于 A–G 七份报告与沙箱内 `build.gradle`、`root.gradle.kts`、`settings.gradle.kts`、`gradle.properties`、`.github/workflows/` 的只读核对，未拉取任何 1.21.5+ 的 Minecraft jar 或 Baritone 产物实际编译，因此所有"应为""理论上"的表述都已在对应位置标注待实测；子 Agent 若在实施中取得反证，应优先以实测推翻本裁决，并在自己报告写"对 H 第 N 条的复议 + 证据"，由 H 追加裁决记录，而不是绕过裁决静默改方案。

## 引用来源

本报告的承重证据全部为前两轮内部材料与沙箱内只读文件，逐条对应如下（内部路径，不对外交付）。

[1] /data/workspace/altoclef-multiversion/docs/BASELINE.md
> 覆盖集合**严格受 Baritone 约束**：只在 Baritone 有对应分支、官方产物或可移植的 AltoClef 兼容补丁的 MC 版本上建立 AltoClef 版本节点。

[2] /data/workspace/altoclef-multiversion/docs/baritone-versions.json
> "1.21.11": v1.17, java 21, branches ["1.21.11"]；"26.1": v1.18, java 25；"26.3": v1.20, java 25

[3] /data/workspace/altoclef-multiversion/docs/agent/A-上游版本考古.md
> The one exception is 1.21, which was superseded by 1.21.1 before it was ever released; Baritone for Minecraft 1.21 is the 1.21.1 branch and its releases.

[4] /data/workspace/altoclef-multiversion/docs/agent/B-补丁移植分析.md
> 1.21.11 先行……先把 MiranCZ 4 patch rebase 到 cabaletta 1.21.11 或直接用 Ostinato 1.21.11，跑通 AltoClef 全量编译，得到"1.21.11 基线补丁"。

[5] /data/workspace/altoclef-multiversion/docs/agent/C-构建链可行性.md
> "Loom 1.18 refuses to run on a Java 21 Gradle JVM even for 1.21.1 projects"

[6] /data/workspace/altoclef-multiversion/docs/agent/D-依赖供应链.md
> include 进 `META-INF/jars/` 的嵌套 mod jar 是**原字节拷入、不再 remap**

[7] /data/workspace/altoclef-multiversion/docs/agent/E-节点与映射方案.md
> `mc12110.link(mc12111, ...)` 是全场唯一「必须建、且内容必须全量」的 mapping 文件。

[8] /data/workspace/altoclef-multiversion/docs/agent/F-CI与发布方案.md
> Gradle JVM 统一 25；legacy 的“21”指 toolchain/release 21；保守路线才用 JVM 21

[9] /data/workspace/altoclef-multiversion/docs/agent/G-源码适配清单.md
> 若 C 坚持方案 A，则表 11 步骤 1 与步骤 5 合并，1.21.11 变成"高"难度节点，需重排排期。

[10] /data/workspace/altoclef-multiversion/build.gradle（第 4–5、69–72、132–133 行，只读）
> project.ext.mcVersion = "${major}${minor.padLeft(2, '0')}${(patch ?: '').padLeft(2, '0')}" as int
> if (mcVersion >= 12006) {
> include "cabaletta:baritone-unoptimized-fabric:${project.name}"

[11] /data/workspace/altoclef-multiversion/root.gradle.kts、settings.gradle.kts、versions/mainProject（只读）
> val mc12101 = createNode("1.21.1", 12101, "yarn")
> rootProject.buildFileName = "root.gradle.kts"
> 1.21.1

[12] /data/workspace/altoclef-multiversion/.github/workflows/build.yml（只读）
> version: ["1.21.1", "1.20.6", "1.18.2", "1.16.5"]
> java-version: '21'
