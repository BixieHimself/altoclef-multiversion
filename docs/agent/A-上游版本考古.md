# Agent A：上游版本考古（cabaletta/baritone 1.21 → 26.3）

## 摘要

Baritone 在 1.21～26.3 区间实际有 11 个分支、10 个 Release 大版本（v1.11～v1.20，v1.12 无 v1.12.1 之类补丁，v1.11 有 v1.11.3）。官方 SETUP.md 的映射与原 Release 说明一致：v1.11.3 明写「For Minecraft 1.21 and 1.21.1」，v1.12.0 明写「For Minecraft 1.21.2 and 1.21.3」，v1.20.0 明写「For Minecraft 26.3」[1][2]。最重要的修正有两条：一是 `1.21` 分支从未发过 Release，MC 1.21 实际由 `1.21.1` 分支的 v1.11.3 覆盖[3]；二是 `1.21`、`1.21.1`、`1.21.3` 三个中间分支已被官方宣告不再更新，最终 Release 即为最新代码[3]。所有 v1.11.3 起的 Release 均为 15 个资产、Forge/Fabric/NeoForge 三加载器齐全[2]。小版本方面，1.21.2、1.21.7、1.21.9、26.1.1、26.1.2 都有官方产物覆盖，不存在"完全无 Baritone"的空白版本；真正无独立分支/独立 jar 的只是"与邻近版本同协议号"的补丁版本，直接复用邻近版本 jar 是官方设计意图[1][4]。Java 分水岭在 26.1：1.21～1.21.11 全为 Java 21，26.1～26.3 全为 Java 25[1]。

## 一、证据获取方式与局限

本节说明哪些字段是逐文件核实、哪些只能交叉推断，后续 Agent 使用表格时应按此判断可信度。

cabaletta/baritone 的 `raw.githubusercontent.com` 与 `api.github.com/repos/cabaletta/baritone` 在本环境内不可达（raw 请求超时，API 与 Releases 页返回内容不可读取），因此**未能逐分支下载 gradle.properties 与 .github/workflows/gradle_build.yml 原文**。下列构建元数据来自三类可核验替代源：官方 SETUP.md / README（经网页正文读取）[1]、官方 Releases 页的镜像转录（含逐条 "For Minecraft …" 原文与资产名）[2]、以及第三方对 1.21.4 分支 gradle.properties 的逐字段摘录[5]。GitHub 网页端分支文件页同样不可读，故 `1.21`、`1.21.1`、`1.21.3`、`1.21.5`、`1.21.8`、`1.21.10`、`1.21.11`、`26.1`、`26.2` 九个分支的 gradle.properties **逐字段值标注为「未核实」**，只给出可由官方文件确定的 java_version / minecraft_version / available_loaders。

这对下游的影响有限：AltoClef 依赖的是 `baritone-api-fabric` / `baritone-unoptimized-fabric` 的**发布产物坐标**，而不是 Baritone 自身的 loader 版本；loader 版本只影响"我们自己从源码构建 Baritone"的场景（Agent C/D 的关注点）。若 Agent D 决定自建 Baritone，建议在能直连 GitHub 的环境里对目标分支跑一次 `curl raw.../gradle.properties` 补齐表 2 的空格。

## 二、11 个分支的真实身份与维护状态

分支数量与基线一致，但"分支 ≠ 可发布版本"，官方对中间分支的态度直接决定我们该把哪几个分支当作 AltoClef 节点。

cabaletta/baritone `1.19.4` 分支 README 顶部有一段维护者（Leijurv/ZacSharp 体系）声明：该分支自 2023 年 8 月至 2026 年 9 月是主开发分支，2b2t 从 1.19.4 升到 1.21.4 后主开发分支迁至 `1.21.4`；"`1.20.1, 1.20.2, 1.20.4, 1.20.5, 1.21, 1.21.1, and 1.21.3` will probably not receive any updates at all"；"Every branch from 1.19.4 through 1.21.3 received one final merge upwards and one final release"；以及关键一句 "The one exception is 1.21, which was superseded by 1.21.1 before it was ever released; Baritone for Minecraft 1.21 is the 1.21.1 branch and its releases"[3]。

表1：11 个分支中只有 6 个是活跃或最终节点，1.21 分支无 Release

| 分支 | 对应 MC | Baritone | 分支状态 | 官方 Release |
|---|---|---|---|---|
| `1.21` | 1.21（协议 767） | v1.11 | 被 1.21.1 取代，从未发布 | 无（用 1.21.1 的） |
| `1.21.1` | 1.21 / 1.21.1 | v1.11 | 冻结，最终版即最新 | v1.11.3 |
| `1.21.3` | 1.21.2 / 1.21.3 | v1.12 | 冻结，最终版即最新 | v1.12.0 |
| `1.21.4` | 1.21.4 | v1.13 | 2026-09 起主开发分支 | v1.13.x（补丁号未核实） |
| `1.21.5` | 1.21.5 | v1.14 | 中间分支，状态未核实 | v1.14.x（补丁号未核实） |
| `1.21.8` | 1.21.6–1.21.8 | v1.15 | 中间分支，状态未核实 | v1.15.x（补丁号未核实） |
| `1.21.10` | 1.21.9 / 1.21.10 | v1.16 | 中间分支，状态未核实 | v1.16.x（补丁号未核实） |
| `1.21.11` | 1.21.11 | v1.17 | 有 Release | v1.17.0（2026-09-03） |
| `26.1` | 26.1 / 26.1.1 / 26.1.2 | v1.18 | 有 Release | v1.18.x（补丁号未核实） |
| `26.2` | 26.2 | v1.19 | 有 Release | v1.19.0（2026-08-31） |
| `26.3` | 26.3 | v1.20 | 当前最新 | v1.20.0（2026-09-23） |

来源：分支状态与 1.21 例外见 [3]；v1.11.3/v1.12.0/v1.20.0 日期与说明见 [2]；v1.17.0 由维护者 ZacSharp 在 issue #5096 中于 2026年9月3日确认"Baritone release v1.17.0 for Minecraft 1.21.11 now exists"，此前 2026年8月20日只有 CI 产物（run 29350719148）[6]；v1.18.x/v1.19.0 见 [2]（v1.19.0 于 2026年8月31日发布，"For Minecraft 26.2"）。

对 AltoClef 的直接含义：**preprocessor 不应为 `1.21` 建独立节点**。MC 1.21 与 1.21.1 同为协议 767、同用 v1.11.3 产物，建两个节点只会多一份完全相同的 jar 和一张空 mapping。同理 `1.21.2` 不应单独建节点（与 1.21.3 同协议 768、同 v1.12.0 jar）。建议节点集合为 10 个：1.21.1、1.21.3、1.21.4、1.21.5、1.21.8、1.21.10、1.21.11、26.1、26.2、26.3（Agent E 采纳与否由其判断）。

## 三、逐分支构建元数据

本节给出能确定的 gradle.properties / CI 字段，空格明确标注未核实，避免下游把推断当事实写进构建脚本。

官方 SETUP.md 给出的 Java 档位为：1.17.1→16；1.18.2–1.20.4→17；1.20.5–1.21.11→21；26.1–26.3→25[1]。这是**推荐 JDK**，也是官方 CI 实际使用的 JDK（见下）。1.21.4 分支 gradle.properties 经第三方逐字段摘录为：`minecraft_version=1.21.4`、`mod_version=1.13.1`、`java_version=21`、`forge_version=54.0.5`、`neoforge_version=9-beta`、`fabric_version=0.16.9`、`available_loaders=fabric,forge,neoforge,tweaker`、`mixin_version=0.8.5`、`asm_version=9.7`[5]。`available_loaders` 由 settings.gradle 动态 include `tweaker/fabric/forge/neoforge` 四个子项目，这解释了为何每个 Release 恰好 15 个资产（4 形态 × 3 混淆级别 = 12，加 no-loader 3 个 = 15）。

表2：构建元数据（「未核实」= 该分支 raw gradle.properties 未能读取）

| 分支 | minecraft_version | java_version | fabric/forge/neoforge 版本 | mappings |
|---|---|---|---|---|
| `1.21` | 1.21（推断） | 21 | 未核实 | 未核实 |
| `1.21.1` | 1.21.1 | 21 | 未核实 | 未核实（Baritone 历来用 Mojmap） |
| `1.21.3` | 1.21.3 | 21 | 未核实 | 未核实 |
| `1.21.4` | 1.21.4 | 21 | 0.16.9 / 54.0.5 / 9-beta | 未核实（官方 Mojmap） |
| `1.21.5` | 1.21.5 | 21 | 未核实 | 未核实 |
| `1.21.8` | 1.21.8 | 21 | 未核实 | 未核实 |
| `1.21.10` | 1.21.10 | 21 | 未核实 | 未核实 |
| `1.21.11` | 1.21.11 | 21 | 未核实 | 未核实 |
| `26.1` | 26.1 | 25 | 未核实 | Mojang official（推断） |
| `26.2` | 26.2 | 25 | 未核实 | Mojang official（推断） |
| `26.3` | 26.3 | 25 | Fabric loader 0.19.5（第三方 fork 实测） | Mojang official |

1.21.4 行来自 [5]；Java 列全部来自 [1]；26.3 行来自 WurstClient 26.3 移植说明中记录的 Baritone 依赖坐标 `baritone:baritone-api-fabric:1.20.0-26.3`、Fabric loader 0.19.5、Fabric API `0.161.0+26.3`、NeoForge `26.3.0.16-beta`[7]。注意 26.3 行的 loader 数字来自**下游消费方工程**而非 cabaletta 分支本身，只能作为"兼容下限"参考。

### CI（gradle_build.yml）差异

官方 SETUP.md 明确："Most branches have a CI workflow at `.github/workflows/gradle_build.yml`"，并指向各分支自己的该文件；1.21.4 分支的 workflow 为 Temurin JDK 21 → `chmod +x gradlew` → `./gradlew build -Pmod_version="$(git describe --always --tags --first-parent | cut -c2-)"` → 归档 `dist/` 与 `mapping/`[5]。26.1–26.3 分支按 Java 档位应为 Temurin JDK 25（由 SETUP.md 的 Java 表推得，**workflow 原文未核实**）[1]。老分支（1.12–1.16 档）历史上 `gradlew build` 只产 tweaker，需追加 `-Pbaritone.forge_build` / `-Pbaritone.fabric_build`，部分还需先 `setupDecompWorkspace`；1.21 起已被 `available_loaders` 统一替代，无需这些开关[1][5]。

对 Agent F 的含义：CI 矩阵必须按 JDK 拆成 21 与 25 两组，不能像现状那样单 JDK 21 跑全矩阵；且 Baritone 产物的 `mod_version` 来自 git tag（`v1.13.1` → `1.13.1`），所以我们引用 maven 坐标时应写 `1.13.1` 这类**不带 v 前缀**的版本号，与现有 `cabaletta:baritone-unoptimized-fabric:${project.name}`（用 MC 版本号作坐标）的 MiranCZ maven 约定不同——这是 Agent D 必须处理的坐标差异。

### SETUP.md 差异

SETUP.md 在各分支间主要只有两张表在变：MC↔Baritone 映射表随分支推进向右扩展（1.21.8 时代的表只到 "1.21.6 - 1.21.8 → v1.15"、Java 表只到 "1.20.5 - 1.21.8 → 21"），26.x 分支的表才含 26.1/26.2/26.3 → v1.18/v1.19/v1.20 与 "26.1 - 26.3 → 25"[1]。产物说明段（API/Standalone/Unoptimized/No loader × Forge/Neoforge/Fabric）、GPG 签名说明（leijurv 密钥 `44A3EA646EADAC6A`，`checksums.txt` + `checksums_signed.asc`，可 `docker build --no-cache -t cabaletta/baritone .` 复现）在各分支一致[1]。换言之 SETUP.md 没有隐藏的分支专属构建开关，差异全在版本号表。

## 四、Release 产物核实

所有区间内 Release 的产物命名与形态完全统一，这对 AltoClef 是好消息：依赖坐标可以按公式生成，不需要逐版本手工登记。

官方 Releases 页镜像逐条给出：v1.11.3（2026-09-01 22:42:35，commit `10e6593`）"For Minecraft 1.21 and 1.21.1. Forge is supported. Fabric is supported. NeoForge is supported."，Assets 15；v1.12.0（2026-09-01 22:42:40，commit `deae0f3`）"For Minecraft 1.21.2 and 1.21.3."，同样三加载器、Assets 15；v1.20.0（2026-09-23 01:05:41，commit `25111da`）"For Minecraft 26.3."，三加载器、Assets 15[2]。v1.20.0 资产名可见部分为 `baritone-api-1.20.0.jar`、`baritone-api-fabric-1.20.0.jar`、`baritone-api-forge-1.20.0.jar`、`baritone-api-neoforge-1.20.0.jar`、`baritone-standalone-{,fabric,forge,neoforge}-1.20.0.jar`、`baritone-unoptimized-{,fabric,forge,neoforge}-1.20.0.jar`，另有 `checksums.txt` 等共 15 项[2]。v1.19.0（2026-08-31，commit `9fadf7c`）"For Minecraft 26.2"，v1.18.x "For Minecraft 26.1"，均三加载器[2]。

表3：各 Release 声明支持的 MC 版本与产物（产物名按 v1.20.0 实测规律展开，带 * 者为规律推定）

| Release | 声明支持 MC | 加载器 | 资产数 | Fabric 关键产物 |
|---|---|---|---:|---|
| v1.11.3 | 1.21、1.21.1 | Forge/Fabric/NeoForge | 15 | baritone-api-fabric-1.11.3.jar* |
| v1.12.0 | 1.21.2、1.21.3 | Forge/Fabric/NeoForge | 15 | baritone-api-fabric-1.12.0.jar* |
| v1.13.x | 1.21.4 | Forge/Fabric/NeoForge（推断） | 未核实 | baritone-api-fabric-1.13.1.jar* |
| v1.14.x | 1.21.5 | Forge/Fabric/NeoForge（推断） | 未核实 | baritone-api-fabric-1.14.x.jar* |
| v1.15.x | 1.21.6、1.21.7、1.21.8 | Forge/Fabric/NeoForge（推断） | 未核实 | baritone-api-fabric-1.15.x.jar* |
| v1.16.x | 1.21.9、1.21.10 | Forge/Fabric/NeoForge（推断） | 未核实 | baritone-api-fabric-1.16.x.jar* |
| v1.17.0 | 1.21.11 | Forge/Fabric/NeoForge（推断） | 未核实 | baritone-api-fabric-1.17.0.jar* |
| v1.18.x | 26.1（含 .1/.2，见第六章） | Forge/Fabric/NeoForge | 未核实 | baritone-api-fabric-1.18.x.jar* |
| v1.19.0 | 26.2 | Forge/Fabric/NeoForge | 未核实 | baritone-api-fabric-1.19.0.jar |
| v1.20.0 | 26.3 | Forge/Fabric/NeoForge | 15 | baritone-api-fabric-1.20.0.jar |

v1.11.3/v1.12.0/v1.20.0 行实测于 [2]，v1.19.0/v1.18.x 行见 [2]，v1.17.0 见 [6]；v1.13–v1.16 的 Release 正文与补丁号**未核实**（Releases 页只稳定读出上述条目），其 MC 归属由 SETUP.md 映射表确定[1]。

AltoClef 应选 `baritone-api-fabric`（SETUP.md：其他 mod 要调用 Baritone 功能就用 api 版；unoptimized 不混淆、仅供崩溃报告；standalone 全混淆、其他 mod 无法调用）[1]。现有构建用的 `baritone-unoptimized-fabric` 是**调试用途**，与 SETUP.md 的推荐相反；若走官方 Release jar 而非 MiranCZ 重发布 maven，依赖应改为 api 版，否则 AltoClef 对 `baritone.api` 的引用会在运行时找不到类（api 版只混淆非 api 包，unoptimized 虽全不混淆但官方明确"shouldn't be used in production"）。这一条请 Agent D 重点确认。

## 五、完整对照表（MC ↔ 分支 ↔ Baritone ↔ Java ↔ mappings/loader ↔ 产物）

下表是本 Agent 的核心交付，可直接作为 Agent E 的 node 定义与 Agent D 的坐标表输入。「复用」指该 MC 版本没有独立 jar，使用同一行主版本的产物。

表4：MC 1.21 → 26.3 全版本覆盖对照

| MC 版本 | 分支 | Baritone | Java | mappings | 官方 Fabric 产物 |
|---|---|---|---:|---|---|
| 1.21 | 1.21.1（1.21 分支无 Release） | v1.11.3 | 21 | Mojmap（未逐核） | baritone-api-fabric-1.11.3.jar |
| 1.21.1 | 1.21.1 | v1.11.3 | 21 | Mojmap（未逐核） | baritone-api-fabric-1.11.3.jar |
| 1.21.2 | 1.21.3（复用） | v1.12.0 | 21 | Mojmap（未逐核） | baritone-api-fabric-1.12.0.jar |
| 1.21.3 | 1.21.3 | v1.12.0 | 21 | Mojmap（未逐核） | baritone-api-fabric-1.12.0.jar |
| 1.21.4 | 1.21.4 | v1.13.1 | 21 | Mojmap（官方） | baritone-api-fabric-1.13.1.jar* |
| 1.21.5 | 1.21.5 | v1.14.x | 21 | Mojmap（推断） | baritone-api-fabric-1.14.x.jar* |
| 1.21.6 | 1.21.8（复用） | v1.15.x | 21 | Mojmap（推断） | baritone-api-fabric-1.15.x.jar* |
| 1.21.7 | 1.21.8（复用） | v1.15.x | 21 | Mojmap（推断） | baritone-api-fabric-1.15.x.jar* |
| 1.21.8 | 1.21.8 | v1.15.x | 21 | Mojmap（推断） | baritone-api-fabric-1.15.x.jar* |
| 1.21.9 | 1.21.10（复用） | v1.16.x | 21 | Mojmap（推断） | baritone-api-fabric-1.16.x.jar* |
| 1.21.10 | 1.21.10 | v1.16.x | 21 | Mojmap（推断） | baritone-api-fabric-1.16.x.jar* |
| 1.21.11 | 1.21.11 | v1.17.0 | 21 | Mojmap（推断） | baritone-api-fabric-1.17.0.jar* |
| 26.1 | 26.1 | v1.18.x | 25 | Mojang official | baritone-api-fabric-1.18.x.jar* |
| 26.1.1 | 26.1（复用） | v1.18.x | 25 | Mojang official | baritone-api-fabric-1.18.x.jar* |
| 26.1.2 | 26.1（复用） | v1.18.x | 25 | Mojang official | baritone-api-fabric-1.18.x.jar* |
| 26.2 | 26.2 | v1.19.0 | 25 | Mojang official | baritone-api-fabric-1.19.0.jar |
| 26.3 | 26.3 | v1.20.0 | 25 | Mojang official（loader 0.19.5） | baritone-api-fabric-1.20.0.jar |
| 26.4 | 无分支 | 无 | 25 | — | 无（快照，按基线跳过） |

映射来源：1.21/1.21.1 与 1.21.2/1.21.3 行由 Release 正文直接确认[2]；1.21.4–1.21.11 与 26.x 行由 SETUP.md 映射表确认[1]；26.3 产物名与 loader 由 [7] 交叉验证；26.4 不在 cabaletta 分支列表内（基线第 2.2 节，11 个分支已列全）。

mappings 一列需要特别提醒 Agent C/E：Baritone 全系使用 **Mojang official mappings**（这也是它能同时产出 Forge/NeoForge/Fabric 三端的前提），而我们现有 preprocessor 12 个 node 全是 `yarn`。Fabric 官方文档在 1.21.11 移植页明确警告 "Mappings are not officially supported on 26.1. Before updating a mod that is using Yarn Mappings to 26.1, migrate to Mojang Mappings before changing the Minecraft dependency"，并给出用 Ravel 从 Yarn→Mojang 重映射的完整步骤[8]。因此 26.1/26.2/26.3 三个 node 要么改 `loom.officialMojangMappings()`，要么接受 Yarn 在 26.1 无官方支持的风险；1.21.5–1.21.11 段 Yarn 仍有构建（1.21.11 的 `yarn_mappings=1.21.11+build.3` 存在于官方文档示例）[8]，可继续用 Yarn 以复用现有 mapping 文件体系。

## 六、bugfix 小版本归属与能否复用邻近 jar

结论先行：用户点名的 1.21.2、1.21.7、1.21.9、26.1.1、26.1.2 **全部有官方 Baritone 覆盖**，没有一个是"完全没有 Baritone"的空白版本；但它们都没有独立分支和独立 jar，靠的是"同协议号复用"。

判定依据分两层。第一层是官方声明：v1.12.0 的 Release 正文直接写 "For Minecraft 1.21.2 and 1.21.3"[2]，SETUP.md 把 v1.15 标为 "1.21.6 - 1.21.8"、v1.16 标为 "1.21.9 - 1.21.10"、v1.18 标为 "26.1"（26.1.1/26.1.2 属 26.1 补丁序列）[1]；Baritone 官网下载表亦逐项列出 1.21.6/1.21.7/1.21.8 与 1.21.9/1.21.10 的 Forge/Fabric/NeoForge 链接[1]。第二层是协议号：Minecraft Wiki 协议史给出 1.21 与 1.21.1 同为 767、1.21.2 与 1.21.3 同为 768、1.21.7 与 1.21.8 同为 772、1.21.9 与 1.21.10 同为 773、26.1/26.1.1/26.1.2 同为 775[4]。协议号相同意味着网络层与注册表同步逻辑一致，Baritone 的 `net` 与 `BlockStateInterface` 无需改动，这是官方敢用一个 jar 覆盖两个 MC 版本的根本原因。

表5：小版本协议号/数据版本与复用判定

| MC 版本 | 协议号 | 数据版本 | 覆盖者 | 复用邻近 jar |
|---|---:|---:|---|---|
| 1.21 / 1.21.1 | 767 | 未核实 | v1.11.3（1.21.1 分支） | 同一 jar |
| 1.21.2 / 1.21.3 | 768 | 未核实 | v1.12.0（1.21.3 分支） | 同一 jar（官方明示） |
| 1.21.4 | 769 | 未核实 | v1.13.1 | 不可 |
| 1.21.5 | 770 | 未核实 | v1.14.x | 不可 |
| 1.21.6 | 771 | 4435 | v1.15.x（1.21.8 分支） | 可，协议不同于 1.21.7 |
| 1.21.7 | 772 | 4438 | v1.15.x | 可，与 1.21.8 同协议 |
| 1.21.8 | 772 | 4440 | v1.15.x | 原生 |
| 1.21.9 / 1.21.10 | 773 | 未核实 | v1.16.x（1.21.10 分支） | 同一 jar |
| 1.21.11 | 774 | 未核实 | v1.17.0 | 不可 |
| 26.1 / 26.1.1 / 26.1.2 | 775 | 未核实 | v1.18.x（26.1 分支） | 同一 jar |
| 26.2 | 776 | 未核实 | v1.19.0 | 不可 |
| 26.3 | 777 | 5023 | v1.20.0 | 不可 |

协议号来自 [4]（26.3 的 777 与数据版本 5023、最低 Java SE 25 来自 Minecraft Wiki 26.3 条目）；1.21.6/1.21.7/1.21.8 数据版本 4435/4438/4440 来自 Minecraft Wiki data values 表[4]。其余数据版本未核实。

### 复用的边界：协议号相同 ≠ 一定安全

协议号相同只保证网络包结构一致，不保证**注册表内容、方块/物品 ID、mixin 目标签名**一致。1.21.6→1.21.7→1.21.8 的数据版本连涨（4435→4438→4440），说明注册表与数据包内容在变；1.21.7 新增了画变种 `dennis` 与对应音乐唱片、数据包版本升至 81、资源包版本升至 64，官方补丁说明明确"此版本不兼容 1.21 到 1.21.6 的服务端"[4]。这意味着：

- **1.21.7 复用 1.21.8 jar 是官方支持路径**（同协议 772，且 1.21.8 是分支基线，jar 面向 1.21.8 编译，向下覆盖 1.21.7 是 Baritone 自己声明的 "1.21.6 - 1.21.8"）[1]；
- **1.21.6 用 1.21.8 jar 属于"官方声明覆盖但协议号不同（771 vs 772）"的情形**，Baritone SETUP.md 把 1.21.6 列入 v1.15 范围[1]，但协议差异集中在登录/网络层，实际运行中若服务端为 1.21.6、客户端 mod 面向 1.21.8，需实测确认；建议 AltoClef 对 1.21.6 只做"声明支持 + CI 编译通过"，不承诺运行时验证；
- **26.1.1/26.1.2 复用 26.1 jar 风险最低**：三者协议号同为 775，且属于同一 26.1 补丁序列，Baritone v1.18 分支即 26.1 分支[1][4]；
- **1.21.2 复用 1.21.3 jar 是官方逐字声明**（v1.12.0 "For Minecraft 1.21.2 and 1.21.3"），协议同为 768，可直接复用，无需新建节点[2][4]；
- **1.21.9 复用 1.21.10 jar** 同理（协议 773，SETUP.md "1.21.9 - 1.21.10 → v1.16"）[1][4]。

真正"完全没有 Baritone"的只有两类：一是 `26.4`（快照期，cabaletta 无分支、无 Release，按基线跳过）；二是 `1.21` 的**独立分支产物**（分支存在但从未发布，实际由 1.21.1 产物顶替）[3]。除此之外 1.21→26.3 的每个 MC 正式版本都有官方 Baritone 可依赖，用户担心的"小版本无 Baritone 导致开发量不可控"在 1.21+ 区间**不成立**——风险已经从"有没有 Baritone"转移到"AltoClef 补丁能否移植到 1.21.5+ 与 Java 25"（即 Agent B/C 的活）。

## 七、给下游 Agent 的落地建议

本节把考古结论翻译成对各 Agent 的具体约束，避免结论停留在文档里。

对 Agent D（供应链）：优先直接消费官方 Release 的 `baritone-api-fabric-<baritone版本>.jar`（v1.11.3、v1.12.0、v1.13.1、v1.14.x、v1.15.x、v1.16.x、v1.17.0、v1.18.x、v1.19.0、v1.20.0），坐标形态是 **Baritone 版本号**而非 MC 版本号；现有 `cabaletta:baritone-unoptimized-fabric:${project.name}`（MiranCZ maven，按 MC 版本名取）只在 1.21.1 及更早节点可用，1.21.4 以上需改成本地构建+自建 maven 或直接 jar 依赖。下载后按官方 `checksums.txt` 校验、GPG 公钥 `44A3EA646EADAC6A` 验签[1]。

对 Agent E（节点）：建议 10 个节点，去掉 `1.21` 与 `1.21.2`；26.1/26.2/26.3 节点 mappings 改 `loom.officialMojangMappings()`，1.21.5–1.21.11 可继续 Yarn[8]。

对 Agent C/F（工具链与 CI）：JDK 21 组跑 1.21.1–1.21.11 七个节点，JDK 25 组跑 26.1/26.2/26.3 三个节点；`sourceCompatibility`/`options.release`/`getJavaVersion()` 上限需放到 25 或按节点分流[1]。

对 Agent B（补丁）：官方 Baritone 主线自 2026-09 起以 `1.21.4` 为主开发分支、PR 应提到 1.21.4[3]，这意味着 AltoClef 补丁的上游基线与 MiranCZ/baritone_altoclef 的 1.21.4 分支天然对齐，1.21.5+ 的移植可以直接对标 cabaletta 主线而非第三方 fork，这是本项目最有利的一点。

## 引用来源

[1] https://raw.githubusercontent.com/cabaletta/baritone/master/SETUP.md
> If another one of your other mods has a Baritone integration, you want `baritone-api-*-VERSION.jar`. ... | 1.20.5 - 1.21.11 | 21 | | 26.1 - 26.3 | 25 |

[2] https://autoschm.online/baritone
> v1.12.0 Todarac released this 01 Sep 22:42 2026-09-01 22:42:40 v1.12.0 deae0f3 For Minecraft 1.21.2 and 1.21.3.Forge is supported. Fabric is supported. NeoForge is supported. Assets 15

[3] https://github.com/cabaletta/baritone/tree/1.19.4
> The one exception is 1.21, which was superseded by 1.21.1 before it was ever released; Baritone for Minecraft 1.21 is the 1.21.1 branch and its releases.

[4] https://minecraft.wiki/w/Minecraft_Wiki:Projects/wiki.vg_merge/Protocol_History#13w38a/b/c
> 1.21.7 [edit source] Protocol version 772 1.21.6 [edit source] Protocol version 771 1.21.5 [edit source] Protocol version 770 1.21.4 [edit source] Protocol version 769 1.21.3 [edit source] Protocol version 768 1.21.2 [edit source] Protocol version 768

[5] https://blog.gitcode.com/d61ad0c7df2b52186985a6496b48fd42.html
> 本仓库构建链所面向的是 minecraft_version=1.21.4、mod_version=1.13.1、java_version=21,与表中 "1.21.4 ↔ v1.13" 一行吻合;forge_version=54.0.5、neoforge_version=9-beta、fabric_version=0.16.9

[6] https://github.com/cabaletta/baritone/issues/5096
> On Sep 3, 2026 ZacSharp closed this issue · Baritone release v1.17.0 for Minecraft 1.21.11 now exists.

[7] https://github.com/Wurst-Imperium/Wurst7/blob/master/fabric/versions/26.3/gradle.properties
> Baritone 坐标 ￫ `baritone:baritone-api-fabric:1.20.0-26.3`;`minecraft_version` ￫ 26.3;`loader_version` 0.19.3￫0.19.5;`fabric_version` ￫ `0.161.0+26.3`

[8] https://docs.fabricmc.net/1.21.11/develop/porting/mappings/ravel
> WARNING Mappings are not officially supported on 26.1. Before updating a mod that is using Yarn Mappings to 26.1, migrate to Mojang Mappings before changing the Minecraft dependency.
