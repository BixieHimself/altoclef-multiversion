# Agent L：Fabric 生态依赖版本实值采集记录

## 摘要

本轮把 I 线 P0 中「版本实值」这一类全部落实到可解析坐标，10 个目标节点的 Fabric API 均取到官方 Release tag 实值，1.21.x 的 Yarn build 号由 FabricMC/fabric-api 各分支 `gradle.properties` 直接读出（全部 `+build.1`），26.x 确认无 Yarn、官方走 Mojmap。loader 不统一到 0.19.5，而按节点分档（0.15.11 → 0.19.5），依据是 fabric-api 各分支 `loader_version` 与 cabaletta 各分支 `fabric_version` 双向一致。MixinExtras 26.x 用 `io.github.llamalad7:mixinextras-fabric:0.5.5`，其 fabric 产物 Manifest 带 `Fabric-Loom-Remap: false`，是非 remap jar，Mojmap 节点可直接 `implementation + include + annotationProcessor`。26.x 的 mod id 事实需要更正表述：id 一直是 `fabric-api`，变化是 26.x 起**移除了 `provides: ["fabric"]`**，因此 26.x 的 `fabric.mod.json` 必须写 `depends.fabric-api`。loom 1.17/1.18/1.19 官方 wrapper 分别是 Gradle 9.5.0 / 9.7.0 / 9.8.0，loom 1.18 自身以 `JavaVersion.VERSION_25` 编译。`migrateMappings` 的任务名与四个参数已从 loom 1.18 源码逐字确认。仍待 Runner/实编的只剩「Gradle 9.7.1 + JVM 25 + loom 1.18」三组合、shadow 8.1.1/8.3.11、jvmdowngrader 1.2.2、jitpack 可解析性四项。

## 一、采集口径与访问事实

所有结论都带 source / endpoint / http / checked_at，逐条落在 `L-版本实值.json` 的 `evidence_index`（E1–E11）与每节点 `evidence` 字段中，checked_at 统一为 2026-12-12（Asia/Shanghai）。每条请求都配了「已知存在」对照：GitHub 侧对照为 `GET /repos/cabaletta/baritone`（200），Contents API 的 404 只在对照 200 时才判 missing。

表1：三个远端源在沙盒内被策略拒绝，改走 GitHub API 交叉取证

| 源 | 端点示例 | HTTP | 判定 | 对照 |
|---|---|---:|---|---|
| maven.fabricmc.net | fabric-api/maven-metadata.xml | 403 | blocked_by_policy | 已知存在的 0.110.0 pom 同 403 |
| maven.fabricmc.net | fabric-loader/maven-metadata.xml | 403 | blocked_by_policy | 同上 |
| api.modrinth.com | /v2/project/fabric-api/version | 403 | blocked_by_policy | /v2/project/fabric-api 同 403 |
| jitpack.io | ReplayMod/preprocessor/<sha>/…pom | 403 | blocked_by_policy | 同域任意路径同 403 |
| api.github.com | Releases / Contents / Commits | 200 | ok | /repos/cabaletta/baritone = 200 |
| api.github.com/search/branches | q=repo:FabricMC/yarn 1.21.1-build | 404 | 端点不可用 | 不作为 missing 依据 |

这意味着 maven-metadata 的「latest/release」字段本轮读不到，但 Fabric API 的 Release tag（`E1`，5 页共 500 条）、fabric-api 官方分支 `gradle.properties`（`E2`）、cabaletta 分支 `gradle.properties`（`E3`）三者互为独立证据，实值置信度不低于直读 metadata；唯一无法替代的是 SNAPSHOT marker 的 timestamp 版本与 jitpack 的实际可解析性，这两项明确留给 Runner。

Yarn build 号的取法值得说明：FabricMC/yarn 的分支名形如 `1.21.1-build-number-N`，但 branches 分页按创建时间倒序，前 8 页仍停在 23w/22w 快照期，1.21.x 分支不在可见页内；而 fabric-api 每个 MC 分支的 `yarn_version=+build.1` 就是该版本 Fabric API 实际编译所用 Yarn，正是我们要的「可解析坐标」来源，且 1.21.10 与 E 线已核实值一致，构成交叉验证。

## 二、节点 → 依赖实值总表

表2：10 个节点的可解析坐标（Fabric API 取各 MC 线最新正式 Release，loader 取官方声明值）

| 节点 | Fabric API | Yarn | loader | mapping | JDK |
|---|---|---|---|---|---|
| 1.21.1 | 0.116.19+1.21.1 | 1.21.1+build.1 | 0.15.11 | yarn | 21 |
| 1.21.3 | 0.114.1+1.21.3 | 1.21.3+build.1 | 0.16.8 | yarn | 21 |
| 1.21.4 | 0.119.4+1.21.4 | 1.21.4+build.1 | 0.16.9 | yarn | 21 |
| 1.21.5 | 0.128.2+1.21.5 | 1.21.5+build.1 | 0.16.10 | yarn | 21 |
| 1.21.8 | 0.136.1+1.21.8 | 1.21.8+build.1 | 0.16.13 | yarn | 21 |
| 1.21.10 | 0.138.4+1.21.10 | 1.21.10+build.1 | 0.17.0 | yarn | 21 |
| 1.21.11 | 0.141.7+1.21.11 | 无（Mojmap） | 0.17.3 | mojmap | 21 |
| 26.1 | 0.145.1+26.1（26.1.2 用 0.155.4+26.1.2） | 无 | 0.18.4 | mojmap | 25 |
| 26.2 | 0.161.1+26.2 | 无 | 0.18.4 | mojmap | 25 |
| 26.3 | 0.169.0+26.3 | 无 | 0.19.5 | mojmap | 25 |

表3：同十节点的 loom / Gradle / MixinExtras 取值

| 节点 | loom | Gradle | MixinExtras | 备注 |
|---|---|---|---|---|
| 1.21.1–1.21.10 | 1.7-SNAPSHOT 可留；统一升级取 1.17 | 8.x 或 9.5.0 | loader 内置，显式 0.5.5 | 1.21.10 起建议 1.17+ |
| 1.21.11 | 1.17+ | 9.5.0 | io.github.llamalad7:mixinextras-fabric:0.5.5 | officialMojangMappings 需 Loom≥1.13 |
| 26.1 / 26.2 | 1.18（可选 1.19） | 9.7.0（拟用 9.7.1 待实编） | io.github.llamalad7:mixinextras-fabric:0.5.5 | Gradle JVM 与编译 JDK 均 25 |
| 26.3 | 1.18（可选 1.19） | 9.7.0（拟用 9.7.1 待实编） | io.github.llamalad7:mixinextras-fabric:0.5.5 | loader 0.19.5 |

可解析坐标写法（`E1` 实证 assets 名为 `fabric-api-<ver>+<mc>.jar`）：

```
net.fabricmc.fabric-api:fabric-api:0.114.1+1.21.3
net.fabricmc.fabric-api:fabric-api:0.119.4+1.21.4
net.fabricmc.fabric-api:fabric-api:0.141.7+1.21.11
net.fabricmc.fabric-api:fabric-api:0.161.1+26.2
net.fabricmc.fabric-api:fabric-api:0.169.0+26.3
net.fabricmc:yarn:1.21.5+build.1:v2
io.github.llamalad7:mixinextras-fabric:0.5.5
```

I-04 的四到五个空档全部填实：1.21.3 = `0.114.1+1.21.3`（2025-05-31 发布，该线最后维护版）、1.21.4 = `0.119.4+1.21.4`（2025-08-08）、1.21.11 = `0.141.7+1.21.11`（2026-12-04）、26.2 = `0.161.1+26.2`（2026-12-04）、26.1 = `0.145.1+26.1`。26.1 需要特别处理：fabric-api `26.1` 分支 `minecraft_version=26.1`，而 cabaletta `26.1` 分支 `minecraft_version=26.1.2`（与 J 线结论一致），若节点实际按 26.1.2 构建，Fabric API 应取 `0.155.4+26.1.2`（2026-12-04 发布，26.1.2 线最新），否则 `minecraft` 版本区间校验会对不上。这是本轮唯一需要 E 线拍板的分叉点。

1.21.1 的 `0.116.19+1.21.1` 与基线里 E 线已核实值一致；需要注意的是 fabric-api 1.21.1 分支 `loader_version=0.15.11`，而现仓 `build.gradle` 写的是 `fabric-loader 0.16.2`。0.16.2 高于官方声明下限、通常可跑，但属于「未在 1.21.1 + 0.116.19 组合上验证」的配置，建议按表2分档设定而非全局 0.16.2。

## 三、fabric-loader 0.19.x 发布事实与分档策略

表4：loader 0.19 线六个版本均为正式版，0.19.5 是末版

| 版本 | 发布时间（UTC） | prerelease | 用途 |
|---|---|---|---|
| 0.19.0 | 2026-04-07T18:07:33Z | false | — |
| 0.19.1 | 2026-04-09T13:45:27Z | false | — |
| 0.19.2 | 2026-04-15T18:25:11Z | false | — |
| 0.19.3 | 2026-06-01T17:23:26Z | false | fabric-api 26.3 声明下限 |
| 0.19.4 | 2026-08-26T17:49:55Z | false | — |
| 0.19.5 | 2026-08-28T11:01:25Z | false | cabaletta 26.3 分支锁定值 |

证据为 `GET /repos/FabricMC/fabric-loader/releases?per_page=60`（`E4`，200），并与 cabaletta 各分支 `gradle.properties` 的 `fabric_version` 逐项比对：1.21.1→0.15.11、1.21.3→0.16.7、1.21.5→0.16.10、1.21.8→0.16.14、1.21.10→0.17.0、1.21.11→0.17.3、26.3→0.19.5（`E3`）。fabric-api 分支给的是 1.21.3→0.16.8、1.21.8→0.16.13，与 cabaletta 差一个 patch，两者都是官方正式版，取高者或取 fabric-api 声明值均可，不影响解析。

对 I-27「loader 是否全区间统一 0.19.5」的判断是**不要统一**。理由不是版本高低，而是 loader 0.17→0.19 之间携带的 Minecraft 版本探测、Mixin 与 ASM 栈都对老 MC 有隐含假设，而 1.21.1 的 fabric-api 0.116.x 是按 loader 0.15.11 编译的；把 0.19.5 套到 1.21.1 属于跨三个 minor 的未验证组合，出问题会在运行时而非编译期暴露，CI 全绿也发现不了。分档表的代价只是 `loader_version` 按节点取值，与现有按节点索引的 `mappingsVersions` / `fabricApiVersions` 两张表同构，改动量很小。若后续确实想统一，正确顺序是先在 Runner 上跑 `:1.21.1:runClient` 冒烟再决定，而不是先在构建文件里统一。

## 四、MixinExtras 与 26.x mod id

MixinExtras 26.x 的空档按官方口径一次性闭环（`E10`）。最新正式版为 `0.5.5`，2026-08-28 发布，发布说明写明「Fixes an incompatibility with `@Redirect`s which have been newly compiled against Fabric Mixin 0.17.4」——26.x 的 Fabric Mixin 正是 0.17.x 线，这条修复直接对应 26.x 场景。坐标 `io.github.llamalad7:mixinextras-fabric:0.5.5`（common 侧为 `io.github.llamalad7:mixinextras-common:0.5.5`）。`platform/fabric/build.gradle.kts` 对 `jar` 与 `slimJar` 均设置 Manifest 属性 `Fabric-Loom-Remap: false`，说明产物本身已是 named（Mojmap）空间，loom 不会再 remap，因此在 26.x 的 `loom.officialMojangMappings()` 节点上直接三处（annotationProcessor / implementation / include）引用同一坐标即可，不需要 `26010`、`26020`、`26030` 这类自定义版本串，也不需要额外 `exclude`。README 同时明确 Fabric Loader 0.15.0+ 已内置 MixinExtras，26.1/26.2 的 0.18.4 与 26.3 的 0.19.5 运行时都自带，显式声明的作用只是锁定编译期注解版本，不会与 loader 内置版本冲突（同名包由 loader 优先提供）。

mod id 一条需要纠正 I 线的表述。逐分支读 `src/main/resources/fabric.mod.json`（`E9`）：1.21.1、1.21.10、1.21.11 均为 `"id": "fabric-api"` 外加 `"provides": ["fabric"]`；26.1、26.2、26.3 仍为 `"id": "fabric-api"`，但 `provides` 字段整段消失，同时 `depends` 变为 `fabricloader>=0.18.4`（26.3 为 `>=0.19.3`）、`java>=25`、`minecraft:~26.x-`。所以「由 fabric 改 fabric-api」的准确说法是：id 从来就是 `fabric-api`，`fabric` 只是 1.21.x 通过 `provides` 提供的兼容别名，26.x 起该别名被移除。对 E 线的直接影响是：1.21.x 节点的 `fabric.mod.json` 写 `depends.fabric` 仍能解析；26.x 节点若沿用 `depends.fabric`，loader 会在依赖解析期直接报 missing dependency（不是编译错误，CI 编译绿也发现不了），必须改为 `depends.fabric-api`。26.x resources override 方案方向正确，但 key 要跟着改。

## 五、preprocessor 可解析快照

上游 ReplayMod/preprocessor 的修复链已定位到具体提交（`E8`，Commits API 200，sha 真实存在）：`9f860551e2a1703da39e1c7096b043b752b37e4a`（Replace use of internal Loom API，弃用 Loom 内部 `LayeredMappingsFactory`，改公开 API 获取 Mojang mappings，是 obfuscated→Mojmap 重映射的前提）、`221276c7d4316055744c499bb66dbc5b9d0a508c`（Workaround Loom bug where all official mappings use the same file，即 I-06 点名的那个 bug）；其上还有 `5bf41e6c3516`（obfuscated→unobfuscated 目标不存在时用共享名）、`6bfe99aba0a6` / `7857128859e8`（跨 unobfuscated 版本的签名推断与 IOOBE 修复）。上游当前头为 `dc13fe6d5bd7`（Update remap for MixinExtras `@Definition` support，2026-11-03），自带 wrapper 已升 Gradle 9.8.1（带 `distributionSha256Sum=dce76f55f8e251a3a1f130eb120f30b3d271de2b76c9b0729d316b5a1b6dc01f`）；另有 `22cd7dd38649` 直接移除了对 non-strict extra mappings 的支持，与 E 线 `StrictExtraMappings=true` 的取向一致，但既有 `mapping-1.17.1-1.16.5.txt` 等三张表若含非严格项会直接失败。

Fallen-Breath fork 是 26.x 的更贴近解。`26.1-hack` 分支顶端三提交依次为 `2441400cbf43`（Add support for additional unobfuscation plugins in `isUnobfuscated` check (#2)）、`c5abb4fb12aa`（unobfuscated version hack）、`48cb0c80f742`（update gradle and remap, for java25 and unobfuscated version attempt），其下即 `d452ef76123e`（I-06 的候选之一，merge upstream/master）。fork `master` 头为 `89f7ccf7c43d`（fix: Fix incorrect project graph (#3)），并含 `7973f848a88e`（Fix Mojang mappings resolution for unobfuscated-to-obfuscated preprocessing）。fork 最后推送 2026-11-08。

选型建议分两种情形：若 26.x 与 1.21.x 允许用不同 preprocessor 版本（preprocessor 是按 included build / buildscript classpath 引入，分节点可行），26.x 直接用 `Fallen-Breath/preprocessor@2441400cbf43`，1.21.x 用上游 `dc13fe6d5bd7`；若必须单一版本贯通 10 节点，取上游 `dc13fe6d5bd7` 并 cherry-pick `2441400cbf43` 的 `isUnobfuscated` 改动，保守起点可退到 `221276c7d431`。jitpack 坐标模板为 `com.github.<owner>.preprocessor:<module>:<sha>`（现仓 `com.replaymod.preprocess:c2041a3` 即 `com.github.ReplayMod.preprocessor:preprocessor:c2041a3` 形态），模块名须以 jitpack 构建日志为准；沙盒对 jitpack.io 整域 `policy_default_denied`（含已知存在坐标对照同 403），**可解析性未验证**，须由 Runner 首次 Gradle 解析确认，不能写成 missing。另一个实操风险：上游头已用 Gradle 9.8.1，若与 loom 1.18 / Gradle 9.7.x 同处一条 buildscript classpath，建议先对齐到 Gradle 9.7.x 兼容的提交（221276c7）再升，避免同时变三个变量。

## 六、loom 1.17/1.18 marker 与 Gradle/JDK 对应

表5：loom 版本、官方 wrapper、插件 marker 与 JDK 一一对应

| loom | 发布日期（UTC） | 官方 Gradle wrapper | 插件 marker | 插件自身编译 JDK |
|---|---|---|---|---|
| 1.17 | 2026-06-07 | 9.5.0-all | fabric-loom / fabric-loom-remap / fabric-loom-no-remap / loom-companion = 1.17 | 21 |
| 1.18 | 2026-09-20 | 9.7.0-all | 同上四个 id = 1.18 | 25 |
| 1.19 | 2026-10-23 | 9.8.0-all | 同上四个 id = 1.19 | 25 |

证据为 Releases API（`E5`）加各 tag 的 `gradle/wrapper/gradle-wrapper.properties` 与 `build.gradle`（`E6`，均 200）。loom 1.18 的 `build.gradle` 逐字写有 `sourceCompatibility = JavaVersion.VERSION_25` / `targetCompatibility = JavaVersion.VERSION_25`，并注册 `LoomGradlePlugin`、`LoomRemapGradlePlugin`、`LoomNoRemapGradlePlugin`、`LoomCompanionGradlePlugin` 四个 plugin 实现类——这就是「loom 1.18 要求 Gradle JVM 25」的直接证据。需要区分的是 README 里「Supports Java 16 upwards」指的是被构建 mod 的目标 Java，不是插件自身的编译 JVM；两者常被混为一谈，导致有人以为 loom 1.18 在 JDK 17 上也能跑。实际结论是：loom 1.18 的插件 jar 是 major 69，Gradle JVM 低于 25 会在插件加载阶段就 `UnsupportedClassVersionError`，与 mod 的 `options.release` 无关。

关于拟用的 Gradle 9.7.1：loom 1.18 官方 wrapper 是 9.7.0，9.7.1 是同 minor 的 patch 版，Gradle 插件 ABI 与 9.7.0 一致，替换 wrapper 分发 URL 属低风险；但「Gradle JVM = JDK 25 + loom 1.18 + Gradle 9.7.1」这个三组合没有任何官方 CI 可引，I-07/I-10 因此不能算闭环，只能算「证据充分、待实编确认」。若首编失败，排查顺序建议为：先退回官方 9.7.0 验证是否 patch 引发，再查 JVM 是否真为 25（`./gradlew -version` 的 JVM 行，而非 `java -version`），最后才考虑升 loom 1.19 / Gradle 9.8。marker 方面，本轮无法直读 `fabric-loom-gradle-plugin` 的 maven-metadata（`blocked_by_policy`），上表 marker 由 Release tag 与插件注册类名交叉确认，正式版 1.17/1.18 可直接锁；若坚持用 `1.18-SNAPSHOT`，其 timestamp 版本必须从 Runner 首次解析后的 Gradle 缓存或 `--info` 日志取回并写死，否则 CI 会随快照漂移。

1.21.x 节点是否也要升 loom，取决于是否共用一个根工程。若 1.21.1–1.21.10 仍用 yarn 节点，loom 1.7-SNAPSHOT 可继续用（与现仓一致，零迁移成本）；1.21.11 走 Mojmap 则至少 loom 1.13+（preprocessor 修复也是针对 1.13+），建议与 26.x 一起升到 1.17/1.18，用 included build 或分 target 的 buildscript classpath 隔离 1.7 与 1.18，这正是 I-29 的兜底场景。

## 七、migrateMappings 任务名与实参

I-15 按 loom 1.18 源码逐字确认，不再是「待实跑猜参数名」（`E7`，Contents API 200）。任务类为 `net.fabricmc.loom.task.MigrateMappingsTask`，继承 `AbstractMigrateMappingsTask`，标注 `@UntrackedTask(because = "Always rerun this task.")`，注册名即 `migrateMappings`。参数共四个，全部通过 Gradle `@Option` 暴露：

表6：loom 1.18 migrateMappings 的四个命令行参数

| 参数 | 类型 | 默认值 | 说明 |
|---|---|---|---|
| --mappings | Property&lt;String&gt; | 无（必给） | Target mappings |
| --input | DirectoryProperty | src/main/java | Java source file directory |
| --output | DirectoryProperty | remappedSrc | Remapped source output directory |
| --overrideInputsIHaveABackup | boolean | false | 用重映射结果覆盖输入目录 |

`--mappings` 声明在 `AbstractMigrateMappingsTask` 上，`@Option(option = "mappings", description = "Target mappings")`；`--overrideInputsIHaveABackup` 的行为在 `MigrateMappingsTask.doTask()` 里是「先 `DeletingFileVisitor.deleteDirectory(inputPath)` 再 `Files.move(outputPath, inputPath)`」，名字本身就是警告，生成 mapping 文件时不要传它，应人工比对 `remappedSrc` 再落盘。

E 线原拟命令 `:1.21.11:migrateMappings --mappings=...` 的参数名正确，可直接用；建议完整形态为：

```
./gradlew :1.21.11:migrateMappings \
  --mappings=net.fabricmc:yarn:1.21.10+build.1:v2 \
  --input=versions/1.21.10/src/main/java \
  --output=versions/1.21.11/generated-mappings-src
```

仍有两个只能在实跑中定的点：其一，目标为 `loom.officialMojangMappings()` 时 `--mappings` 接受的字符串形式（maven 坐标、`officialMojangMappings()` 关键字还是 loom 内部 named 标识）源码未做显式解析说明，由 `MigrateMappingsService.createOptions(project, targetMappings)` 消费，首次实跑 `--dry-run` 加一次真实执行即可定；其二，loom 产出的是重映射后的源码目录，不直接产 `mapping-1.21.11-1.21.10.txt` 这种三列类/方法对照文本，仍需一道脚本从 `remappedSrc` 与源目录 diff 生成，这一步属于 E 线产物，不在本轮范围。

## 八、shadow 8.1.1 与 jvmdowngrader 1.2.2

shadow 有版本事实、无兼容性事实（`E11`）。GradleUp/shadow 的 8.x 末段维护版是 `8.3.11`（2026-05-28），9.x 线已到 `9.6.1`（2026-07-22），9.0 于 2025-12-05 发布。官方没有针对「Gradle 9.7 + Gradle JVM 25」的兼容性声明可引，而 8.1.1 属于 Gradle 8 / Java 8 时代产物，使用 Gradle 内部 API 在 Gradle 9 上有 `NoSuchMethodError` / `ClassNotFoundException` 的现实风险。建议首编直接用 `8.3.11`（同 8.x API 面，迁移成本近零，且是 8.x 最后维护版，修过若干 Gradle 9 前期问题）；只有确需 9.x 时才切插件 id `com.github.johnrengelman.shadow` → `com.gradleup.shadow` 并同步调整任务配置。无论哪种，I-10 保持 `unverified / 待实编`，不由本轮降级。

jvmdowngrader 1.2.2 是本轮唯一没能从官方渠道取到发布事实的项。`GET /repos/Hex21/jvmdowngrader` 与 `/releases` 均返回 404，而同批对照 `GET /repos/cabaletta/baritone` 为 200，按规范判为仓库路径不匹配（上游不在该 owner/name 下），不是 blocked_by_policy、也不是「版本不存在」；maven 侧同样被策略拒绝，因此 1.2.2 的坐标来源、是否支持读取 class major 69（JDK 25 产物）再降级，均无官方证据，标 `unverified`，卡点为「缺可核验的上游 release/坐标来源 + 无 JDK 25 读取声明」。

这里给一条能直接降低 P0 数量的判断：26.x 节点 `java_version=25`、fabric-api 26.x 的 `fabric.mod.json` 也声明 `java>=25`，本来就不该降级，`downgradeJar` / `replaceJar` 在 26.x 上应直接跳过；1.21.x 节点用 JDK 21 编译、目标也是 21，同样不需要 jvmdg。也就是说 jvmdg 在当前 10 节点矩阵里没有必须使用的场景，I-10 中的 jvmdg 部分与 I-28 可从 P0 降为 P1（仅当未来要产出低于节点 JDK 的产物时才重新抬回）。这一判断成立的前提是 E 线确认 26.x 不为「兼容旧 JDK」额外产出降级 jar；若要产，则 jvmdg 的 JDK 25 读取能力必须先在 Runner 上单独验证。

## 九、闭环清单与留给 Runner 的项

表7：本轮闭环的 P0 项与仍待实测项

| 项 | 内容 | 状态 |
|---|---|---|
| I-04 | 1.21.3 / 1.21.4 / 1.21.11 / 26.2（含 26.1、26.1.2）Fabric API | 已闭环 |
| I-05 | 26.x MixinExtras = mixinextras-fabric:0.5.5，非 remap | 已闭环 |
| I-06 | preprocessor 提交三选一 + Fallen-Breath 26.1-hack | 已闭环（sha 实证），jitpack 可解析性待 Runner |
| I-07 | loom 1.17→Gradle 9.5.0、1.18→9.7.0、1.19→9.8.0，marker=正式版 | 已闭环（版本对应），9.7.1+JVM25 待实编 |
| I-15 | migrateMappings 任务名与四参数 | 已闭环（源码逐字），officialMojangMappings 串形式待实跑 |
| I-25 | Yarn 1.21.x build 号 = build.1 | 已闭环 |
| I-27 | loader 分档表（0.15.11→0.19.5），不统一 0.19.5 | 已闭环（取值），老节点跑 0.19.5 的回归仍待测 |
| I-10 | shadow 8.1.1 / jvmdg 1.2.2 在 Gradle 9.7.1 + JDK 25 | 未闭环，待 Runner；建议 shadow 先升 8.3.11、26.x 绕过 jvmdg |
| — | 26.x mod id：id 恒为 fabric-api，26.x 移除 provides:fabric | 新事实，需 E 线改 resources override 的 key |
| — | maven.fabricmc.net / Modrinth / jitpack 直读 | blocked_by_policy，交 Runner 或 CI 复探 |

留给 Runner 的最小探测集建议压成四条命令：一是 `./gradlew -version` 确认 Gradle JVM 确为 25 且 Gradle 为 9.7.1；二是 `./gradlew :1.21.1:build` 与 `./gradlew :26.3:jar` 各一次，覆盖 shadow 加载、loom 1.18 插件加载、MixinExtras 非 remap 依赖解析；三是 `./gradlew :1.21.11:migrateMappings --mappings=<官方 mappings 串> --input=... --output=...` 一次，定 `--mappings` 接受形式；四是在 CI 上 `curl -sSL -o /dev/null -w '%{http_code}'` 探 jitpack 坐标与 maven.fabricmc.net 的 fabric-api/loader metadata，把本轮 blocked_by_policy 的两项转成实值。这四条跑完，I 线 P0 里属于「版本实值」的类别即可全部关单，剩下的 P0 全部收敛到 Baritone 产物与 AltoClef 补丁（B/D/F 线）。

本轮只写了 `docs/version-data/L-版本实值.json` 与 `docs/version-data/L-采集记录.md`，未改 BASELINE、baritone-versions.json、docs/agent/ 下既有报告、J/K 输出及任何构建、源码、workflow 文件，未切分支、未 commit、未 push。

## 引用来源

[1] GitHub Releases API — FabricMC/fabric-api（5 页，500 条 tag 与 asset 名）
> https://api.github.com/repos/FabricMC/fabric-api/releases?per_page=100&page=1..5
> "html_url": "https://github.com/FabricMC/fabric-api/releases/tag/0.169.3%2B26.4.1"

[2] GitHub Contents API — FabricMC/fabric-api gradle.properties（10 个分支）
> https://api.github.com/repos/FabricMC/fabric-api/contents/gradle.properties?ref=<branch>
> version=0.161.1 / minecraft_version=26.2 / loader_version=0.18.4

[3] GitHub Contents API — cabaletta/baritone gradle.properties（10 个分支）
> https://api.github.com/repos/cabaletta/baritone/contents/gradle.properties?ref=<branch>
> java_version=25 / minecraft_version=26.3 / fabric_version=0.19.5 / mod_version=1.20.0

[4] GitHub Releases API — FabricMC/fabric-loader
> https://api.github.com/repos/FabricMC/fabric-loader/releases?per_page=60
> 0.19.5 2026-08-28T11:01:25Z prerelease=false

[5] GitHub Releases API — FabricMC/fabric-loom
> https://api.github.com/repos/FabricMC/fabric-loom/releases?per_page=20
> 1.18 2026-09-20T10:03:34Z；1.19 2026-10-23T09:23:55Z

[6] GitHub Contents API — fabric-loom 1.17/1.18/1.19 wrapper 与 build.gradle
> https://api.github.com/repos/FabricMC/fabric-loom/contents/gradle/wrapper/gradle-wrapper.properties?ref=1.18
> distributionUrl=https\://services.gradle.org/distributions/gradle-9.7.0-all.zip
> sourceCompatibility = JavaVersion.VERSION_25

[7] GitHub Contents API — fabric-loom 1.18 MigrateMappingsTask / AbstractMigrateMappingsTask
> https://api.github.com/repos/FabricMC/fabric-loom/contents/src/main/java/net/fabricmc/loom/task/AbstractMigrateMappingsTask.java?ref=1.18
> @Option(option = "mappings", description = "Target mappings")

[8] GitHub Commits API — ReplayMod/preprocessor 与 Fallen-Breath/preprocessor
> https://api.github.com/repos/Fallen-Breath/preprocessor/commits?sha=26.1-hack&per_page=10
> "subject": "Add support for additional unobfuscation plugins in isUnobfuscated check (#2)"

[9] GitHub Contents API — fabric-api 各分支 src/main/resources/fabric.mod.json
> https://api.github.com/repos/FabricMC/fabric-api/contents/src/main/resources/fabric.mod.json?ref=26.3
> "id": "fabric-api", "depends": { "fabricloader": ">=0.19.3", "java": ">=25", "minecraft": "~26.3-" }

[10] GitHub Releases / Contents API — LlamaLad7/MixinExtras
> https://api.github.com/repos/LlamaLad7/MixinExtras/contents/platform/fabric/build.gradle.kts
> "Fabric-Loom-Remap" to "false"
> include(implementation(annotationProcessor("io.github.llamalad7:mixinextras-fabric:0.5.5")))

[11] GitHub Releases API — GradleUp/shadow
> https://api.github.com/repos/GradleUp/shadow/releases?per_page=30
> 8.3.11 2026-05-28T06:06:57Z；9.6.1 2026-07-22T01:12:10Z
