# 项目基线：AltoClef 多版本覆盖（1.21 → 26.3）

本文件是后续并行子 Agent 与协作者的共享上下文，不是研究报告。所有事实以 2026-12-12 核实结果为准，后续有更新直接改本文件与 `baritone-versions.json`。

## 0. 工作区约定

- 目标仓库：`BixieHimself/altoclef-multiversion`（账号下最新创建，2026-12-11T18:50:39Z，默认分支 `main`，MIT）。后续所有代码、文档、分支、CI 都落在这个仓库。
- 沙盒克隆：`/data/workspace/altoclef-multiversion`，`origin` 已配置推送凭据，可直接 `git push`；已加入 git `safe.directory` 白名单，提交身份 `MC-AI-Bot <BixieHimself@users.noreply.github.com>`。
- 凭据不写入仓库任何文件；子 Agent 直接使用已配置好的 `origin`。
- 现有提交：`ae63378b` init → `4b9f800b` Import MiranCZ/altoclef main branch → `936cfc9` CI: per-version matrix build (initial validation set)。

## 1. 需求口径（澄清结论）

1. 起点：用户给出的 `https://github.com/MarvionKirito/altoclef`（fabric only，官方仅覆盖 MC 1.19.2–1.19.4，Powered by Baritone）。目标是把它升级为覆盖 `1.21 ~ 26.3` 的多版本实现。
2. `1.21 ~ 26.3` 是 **Minecraft Java 版版本号序列**，不是 Baritone 自身版本号。Mojang 自 2026 年起改用年份式版本号 `26.1 / 26.2 / 26.3`，不存在 1.22；`26.3`（Wilderness Bound，2026-09-15 发布）是当前正式版，`26.4` 仍在快照/预发布阶段。
3. 覆盖集合**严格受 Baritone 约束**：只在 Baritone 有对应分支、官方产物或可移植的 AltoClef 兼容补丁的 MC 版本上建立 AltoClef 版本节点。区间内没有 Baritone 的小版本一律跳过——这正是用户提出的顾虑（小版本无 Baritone 时开发量不可控）。因此"全覆盖"= 覆盖 Baritone 在该区间实际存在的所有版本节点，而不是覆盖 MC 的每一个补丁版本。
4. 交付形式：不产出深度研究报告；后续按多轮并行子 Agent 在沙箱内做精细化分工推进。本轮只完成第一步（凭据登录、定位仓库）与基础固化。

## 2. Baritone 版本事实（已核实）

### 2.1 官方 MC ↔ Baritone 大版本映射（SETUP.md）

| MC 版本 | Baritone | Java | cabaletta 分支 |
|---|---|---|---|
| 1.21 / 1.21.1 | v1.11（v1.11.3） | 21 | `1.21`, `1.21.1` |
| 1.21.2 / 1.21.3 | v1.12（v1.12.0） | 21 | `1.21.3` |
| 1.21.4 | v1.13 | 21 | `1.21.4` |
| 1.21.5 | v1.14 | 21 | `1.21.5` |
| 1.21.6 – 1.21.8 | v1.15 | 21 | `1.21.8` |
| 1.21.9 – 1.21.10 | v1.16 | 21 | `1.21.10` |
| 1.21.11 | v1.17 | 21 | `1.21.11` |
| 26.1 | v1.18 | 25 | `26.1` |
| 26.2 | v1.19 | 25 | `26.2` |
| 26.3 | v1.20 | 25 | `26.3` |

Java 要求：1.20.5 – 1.21.11 用 Java 21；26.1 – 26.3 用 Java 25。

### 2.2 `cabaletta/baritone` 在目标区间的实际分支（11 个）

`1.21`, `1.21.1`, `1.21.3`, `1.21.4`, `1.21.5`, `1.21.8`, `1.21.10`, `1.21.11`, `26.1`, `26.2`, `26.3`
（另有 `master`, `tenor`, `mapping` 等功能/开发分支，不作为版本节点。）

### 2.3 AltoClef 兼容补丁的覆盖缺口

`MiranCZ/baritone_altoclef` 分支仅到 `1.21.4`：`1.16.5`, `1.17.1`, `1.18`, `1.18.2`, `1.19.4`, `1.20.1`, `1.20.2`, `1.20.4`, `1.20.5`, `1.21.1`, `1.21.4`。
即 AltoClef 需要的 `AltoClefSettings` hooks、inventory/tool 行为、pathing hooks、Mine/Builder hooks、`IBuilderProcess.popStack()` / `isFromAltoclefFinished()` 等 API 增补，官方只移植到 1.21.4。1.21.5 起需自行移植：TenorClef 的 1.21.11 port 是现成先例（其 "Porting and upstream notes" 记录：上游 `cabaletta/baritone` `1.21.11` @ `23723891`，26.x 需 Java 25，故其工具链仍停在 Java 21），26.3 另有第三方 fork 采用 Java 25 / Mojmap / Fabric loader 0.19.5。

## 3. 仓库现状

- 导入来源：`MiranCZ/altoclef` main（ReplayMod preprocessor 多版本分支），README 里写基于 `sanjiuershiqi/MarvionKirito altoclef`；`sanjiuershiqi/altoclef` 经 API 查询为 404，来源待核。
- 构建体系：`com.replaymod.preprocess` (`c2041a3`) + `fabric-loom 1.7-SNAPSHOT`，`root.gradle.kts` 定义 12 个 node（1.16.5 … 1.21.1，全部 `yarn`）并用 `link()` 串联；`settings.gradle.kts` include 同样 12 个子项目；`versions/mainProject` = `1.21.1`。
- `build.gradle` 关键：`mcVersion` 由 `project.name` 拼成数值；两张按 `mcVersion` 索引的表 `mappingsVersions`（Yarn build 号）、`fabricApiVersions`；`sourceCompatibility`/`options.release` = 21；`getJavaVersion()` 上限 21（≥12006 返回 21），配 `jvmdowngrader` 降级；`shadowJar` → `remapJar` → `downgradeJar` → `replaceJar` → `build` 任务链。
- Baritone 依赖：`modImplementation + include "cabaletta:baritone-unoptimized-fabric:${project.name}"`，从 `https://mirancz.github.io/maven/` 按 MC 版本名取 artifact；`-Paltoclef.development` 时改用 flatDir `../baritone/dist` 的本地 jar。
- `versions/` 实体目录：`1.16.5`, `1.18.2`, `1.20.6`（其余由 preprocessor 生成，需确认）；3 个 mapping 文件：`mapping-1.17.1-1.16.5.txt`, `mapping-1.18.2-1.17.1.txt`, `mapping-1.19.4-1.18.2.txt`，内容为类/方法重命名对照。
- CI：`.github/workflows/build.yml` 矩阵 `["1.21.1", "1.20.6", "1.18.2", "1.16.5"]`，JDK 21，`./gradlew ":<version>:build"`，上传 `altoclef-<version>` artifact；`javadoc-publish.yml` 已改为手动触发。

## 4. 关键约束与待验证项（供子 Agent 认领）

1. **Java 21 → 25**：26.x 需 Java 25，与 `sourceCompatibility=21`、`options.release=21`、`jvmdg` 上限冲突；CI 单 JDK 21 也需矩阵化。
2. **映射体系**：26.x 官方分支用 Mojang mappings，现有 preprocessor node 全为 `yarn`；Yarn 是否发布 26.x 映射、或是否需改为 Mojmap 节点，待核。
3. **工具链版本**：`fabric-loom 1.7-SNAPSHOT`、preprocessor `c2041a3`、`fabric-loader 0.16.2` 对 26.x 的兼容性（26.3 fork 用 Fabric loader 0.19.5、NeoForge 26.3.0.0-beta）。
4. **产物供应链**：`cabaletta:baritone-unoptimized-fabric:<mc版本>` 是否对每个目标版本存在；MiranCZ maven 目录直连探测返回 403，需换途径核实，或改为本地构建 + 发布到自建/仓库内 maven 坐标。
5. **AltoClef 补丁迁移**：从 `MiranCZ/baritone_altoclef` 1.21.4 → 1.21.11（TenorClef 先例）→ 26.3 的补丁移植与 API 差异清单。
6. **小版本归属**：`1.21.2`, `1.21.7`, `1.21.9`, `26.1.1`, `26.1.2` 等 bugfix 版本是否由某个 Baritone 分支覆盖（协议号/数据版本差异），决定是否单独建节点或复用邻近节点产物。
7. **源仓库对齐**：`MarvionKirito/altoclef` 仅 main 分支、面向 1.19.2–1.19.4；当前仓库导入的是 MiranCZ fork，两者 `BeatMinecraftTask` / 配置体系的差异需明确取舍。

## 5. 后续并行子 Agent 任务切分框架（本轮不执行）

按互不重叠的精细化任务分派，多个子 Agent 可同时访问 `/data/workspace/altoclef-multiversion`：

| 编号 | 主题 | 主要产出位置 |
|---|---|---|
| A | 上游版本考古：cabaletta 各分支 gradle.properties / mappings / Java / CI / 产物坐标 | `docs/version-data/` |
| B | AltoClef 兼容补丁移植分析（1.21.4 → 1.21.11 → 26.x，含 TenorClef 线索） | `docs/version-data/` |
| C | 构建链可行性（loom / preprocessor / Yarn-Mojmap / Java 25 / jvmdowngrader） | 根构建文件 + `docs/` |
| D | 依赖产物供应链（每版本 baritone jar 来源、本地构建与发布策略） | `build.gradle` + `docs/` |
| E | preprocessor 节点与 mapping 生成（root/settings 三张表） | `root.gradle.kts`, `settings.gradle.kts`, `versions/` |
| F | CI 矩阵与产物发布（多 JDK、artifacts、release 命名 `altoclef-<mc>-<ver>.jar`） | `.github/workflows/` |
| G | 源码跨版本适配（`src/main` 内 API 变更、`//#if` 预处理器标注） | `src/main/` |

约定：每个子 Agent 用 `agent/<topic>` 分支；共享结论回写 `docs/baritone-versions.json` 与本文件第 2、4 节；避免同时改同一文件；最终合回 `main`。

## 6. 事实来源

- GitHub API：`/user`, `/user/repos?sort=created`, `/repos/<owner>/<repo>` 系列，`/repos/cabaletta/baritone/branches`, `/repos/MiranCZ/baritone_altoclef/branches`（2026-12-12 实测）。
- `cabaletta/baritone` SETUP.md（MC ↔ Baritone 映射、Java 版本、产物说明）与 Releases 页（v1.11.3 / v1.12.0 说明）。
- Minecraft Wiki / MCReference / 1337wiki（26.x 年份版本、26.3 发布日期、无 1.22）。
- TenorClef "Porting and upstream notes"（1.21.11 baseline、26.x Java 25、AltoClef-compatible ports 清单）。
- "Baritone (26.3 fork)" README（Java 25、Mojmap、Fabric loader 0.19.5、Forge 26.3 loader 未发布）。
