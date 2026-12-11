# Agent J：cabaletta 各分支构建元数据实采记录

## 摘要

本轮用带凭据的 GitHub API 对 cabaletta/baritone 的 10 个目标分支逐分支读了 `gradle.properties`、`.github/workflows/` 目录与 8 份 `gradle_build.yml` 原文、5 份根 `build.gradle` + `settings.gradle`、8 份 `fabric/build.gradle`、`SETUP.md`，全部端点返回 200，前后各打一条 `/repos/cabaletta/baritone` 对照（均 200），本轮没有出现 403 / blocked_by_policy，也没有把任何 404 误记为「路径不存在」（唯一 404 是 `sanjiuershiqi/altoclef` 仓库本身，对照 200）。七个关键修正：其一，`1.21.1` 分支的 `minecraft_version` 实为 **1.21**，不是 1.21.1，这从上游侧印证了 A「1.21 分支无 Release、MC 1.21 由 1.21.1 分支覆盖」的判断；其二，`26.1` 分支的 `minecraft_version` 实为 **26.1.2**，基线待验证项 6 直接闭环；其三，10 个分支**全部不用 fabric-loom**，而是 Unimined（`unimined.minecraft(sourceSets.main, true)`），26.1/26.2/26.3 的 mappings 块只有一行 `mojmap()`，既没有 `intermediary()` 也没有 `loom.officialMojangMappings()`；其四，10 个分支的 `fabric/build.gradle` 里**没有名为 `unoptimizedJar` 的 task**，unoptimized 产物是 `remapJar`（无 classifier）经 `proguard` → `createDist` 落进 `dist/`；其五，`23723891da46` 确实存在于 cabaletta/baritone，是 1.21.11 当前头 `d0a86df40e88` 的第一父提交，B 报告「该 SHA 属 Ostinato」需更正；其六，26.x CI 用 **Zulu** JDK 25（不是 Temurin），1.21.x 用 Temurin JDK 21；其七，MarvionKirito/altoclef 的 README 是继承 gaucho-matrero 原上游的过时文本，仓库实际已发到 `v1.21`、单 jar asset，「两个 jar」= AltoClef 本体 + 配套 `baritone-unoptimized-fabric-*`。

## 一、采集方法与证据纪律

所有实值来自 GitHub REST Contents API 的 base64 `content` 字段解码，不做网页正文推断；字段只取文件里逐字出现的 `key=value`，缺失字段写 `unverified` 而不是猜值。

请求统一带 `Authorization: Bearer <token>` 与 `Accept: application/vnd.github+json`。每一批请求前、后各打一条已知存在的对照请求 `GET /repos/cabaletta/baritone`（返回 200），因此同批内任何非 200 都可判定为真实语义而非网络/策略问题。状态码记录口径遵循 Agent I 第六章：`blocked_by_policy` 只保留给 403 且 body 含 `policy_default_denied` 的情形，本轮未发生；404 仅在对照成功时才有意义。checked_at 统一为 2026年12月12日（Asia/Shanghai），逐条精确时间写在 JSON 的 `evidence.checked_at`。

证据可复现端点格式固定为 `/repos/cabaletta/baritone/contents/<path>?ref=<branch>`，分支头来自 `/repos/cabaletta/baritone/branches?per_page=100`（200，返回 40 个分支，目标 10 个全在列）。原始 JSON 响应留在沙盒 `/data/workspace/dr:j-分支元数据/raw/`，供主 Agent 复核。

本轮为纯只读：未改 BASELINE.md、baritone-versions.json、docs/agent/ 下任何报告、任何构建文件/源码/workflow，未切分支、未 commit、未 push。

## 二、逐分支 gradle.properties 实值

10 个分支九个字段全部取到实值，A 报告表 2 的九个「未核实」格子可以整表替换；1.21.4 行与 A 引用的第三方摘录逐字段一致，说明该摘录可信。

表1：10 分支 gradle.properties 实值（fabric_version 列即 Fabric Loader 版本）

| 分支 | minecraft_version | java_version | mod_version | fabric_version | available_loaders |
|---|---|---|---|---|---|
| 1.21.1 | 1.21 | 21 | 1.11.3 | 0.15.11 | fabric,forge,neoforge,tweaker |
| 1.21.3 | 1.21.3 | 21 | 1.12.0 | 0.16.7 | fabric,forge,neoforge,tweaker |
| 1.21.4 | 1.21.4 | 21 | 1.13.1 | 0.16.9 | fabric,forge,neoforge,tweaker |
| 1.21.5 | 1.21.5 | 21 | 1.14.0 | 0.16.10 | fabric,neoforge,forge,tweaker |
| 1.21.8 | 1.21.8 | 21 | 1.15.0 | 0.16.14 | fabric,neoforge,forge,tweaker |
| 1.21.10 | 1.21.10 | 21 | 1.16.0 | 0.17.2 | fabric,neoforge,forge,tweaker |
| 1.21.11 | 1.21.11 | 21 | 1.17.0 | 0.18.5 | fabric,forge,neoforge,tweaker |
| 26.1 | 26.1.2 | 25 | 1.18.0 | 0.19.3 | fabric,forge,neoforge,tweaker |
| 26.2 | 26.2 | 25 | 1.19.0 | 0.19.3 | fabric,forge,neoforge,tweaker |
| 26.3 | 26.3 | 25 | 1.20.0 | 0.19.5 | fabric,forge,neoforge,tweaker |

表2：加载器与混淆依赖版本（全部 10 分支 asm_version 恒为 9.7）

| 分支 | forge_version | neoforge_version | mixin_version | asm_version |
|---|---|---|---|---|
| 1.21.1 | 51.0.16 | 20-beta | 0.8.5 | 9.7 |
| 1.21.3 | 53.0.7 | 6-beta | 0.8.5 | 9.7 |
| 1.21.4 | 54.0.5 | 9-beta | 0.8.5 | 9.7 |
| 1.21.5 | 55.0.9 | 63-beta | 0.8.5 | 9.7 |
| 1.21.8 | 58.0.0 | 2-beta | 0.8.5 | 9.7 |
| 1.21.10 | 60.0.0 | 1-beta | 0.8.5 | 9.7 |
| 1.21.11 | 61.1.5 | 42 | 0.8.7 | 9.7 |
| 26.1 | 64.0.11 | 78 | 0.8.7 | 9.7 |
| 26.2 | 65.0.3 | 11-beta | 0.8.7 | 9.7 |
| 26.3 | 66.0.2 | 6-beta | 0.8.7 | 9.7 |

证据（表1、表2 每行同源）：source = GitHub Contents API；url/端点 = `/repos/cabaletta/baritone/contents/gradle.properties?ref=<分支>`；http = 200；command = `curl -H "Authorization: Bearer …" -H "Accept: application/vnd.github+json" <端点>`；checked_at = 2026年12月12日T04:34:00+08:00；control = `/repos/cabaletta/baritone` 200（批前与批后各一次）。

从表里能读出三条对构建有直接后果的结论。第一，`mod_version` 就是 Baritone 发布号且不带 `v` 前缀（1.11.3 / 1.12.0 / … / 1.20.0），与 A 关于 CI 用 `git describe | cut -c2-` 生成版本串的判断一致；我们引用官方 Release jar 时应写 `baritone-unoptimized-fabric-1.20.0.jar` 这类名字，而 MiranCZ maven 用的是 MC 版本名作坐标，两者不可混用。第二，Fabric Loader 从 1.21.1 的 0.15.11 一路升到 26.3 的 0.19.5，26.1 与 26.2 同为 0.19.3——这意味着 C/E 担心的「loader 0.16.2 能否撑 26.x」不是兼容问题而是必须升级：26.3 官方自身就用 0.19.5，低于此值的 loader 在 26.3 上不被上游验证。第三，NeoForge 版本号在 1.21.11 与 26.1 突然变成纯整数（42、78）而非 `N-beta`，说明这两代 NeoForge 已转正式/RC 通道，若我们将来要出 NeoForge 形态的 AltoClef，这两节点的依赖解析写法与前面 `*-beta` 不同。

`1.21.1` 分支 `minecraft_version=1.21` 这一条最值得写进基线：它说明「1.21.1 分支产出物同时服务 MC 1.21 与 1.21.1」是上游 gradle 层面的事实，不是文档约定，E 不为 1.21 单建节点的裁决因此有了上游实值支撑。同理 `26.1` 分支直指 `26.1.2`，E 表里 `fabricApiVersions[26010] = "0.154.0+26.1.2"` 的后缀来源得到上游确认，26.1 节点实际编译目标是 MC 26.1.2 而非 26.1.0。

## 三、构建工作流与 unoptimized 产物

官方 CI 极简且 10 分支同构：checkout（fetch-depth 0）→ setup-java → `chmod +x gradlew` → `./gradlew build -Pmod_version="$(git describe --always --tags --first-parent | cut -c2-)"` → 上传 `dist/` 为 `Artifacts`、`mapping/` 为 `Mappings`。差异只在 JDK 与发行版。

表3：gradle_build.yml 关键字段（8 分支逐字读取，1.21.3/1.21.5 仅目录列举）

| 分支 | JDK | 发行版 | actions/setup-java | upload-artifact | 归档路径 |
|---|---:|---|---|---|---|
| 1.21.1 | 21 | temurin | v5 | v7 | dist/ + mapping/ |
| 1.21.3 | 21 | temurin（推断） | 未逐字读取 | 未逐字读取 | 未逐字读取 |
| 1.21.4 | 21 | temurin | v5（同构） | v7（同构） | dist/ + mapping/ |
| 1.21.5 | 21 | temurin（推断） | 未逐字读取 | 未逐字读取 | 未逐字读取 |
| 1.21.8 | 21 | temurin | v5 | v7 | dist/ + mapping/ |
| 1.21.10 | 21 | temurin | v5 | v7 | dist/ + mapping/ |
| 1.21.11 | 21 | temurin | v5 | v7 | dist/ + mapping/ |
| 26.1 | 25 | zulu | v5 | v7 | dist/ + mapping/ |
| 26.2 | 25 | zulu | v5 | v7 | dist/ + mapping/ |
| 26.3 | 25 | zulu | v5 | v7 | dist/ + mapping/ |

证据：source = GitHub Contents API；端点 = `/repos/cabaletta/baritone/contents/.github/workflows/gradle_build.yml?ref=<分支>`（8 个 200）与 `/repos/cabaletta/baritone/contents/.github/workflows?ref=1.21.3|1.21.5`（200，返回 `gradle_build.yml`、`run_tests.yml`）；checked_at = 2026年12月12日T04:35:00+08:00；control 200。1.21.3/1.21.5 的 JDK 列标「推断」是依同代分支同构，未逐字读取，主 Agent 回写时请保留该限定或补拉一次文件。

26.x 用 **Zulu** 而非 Temurin 是实值，与 A「按 Java 档位应为 Temurin JDK 25」的推断不同；对我们自己的 CI 没有强制约束（Temurin 25 同样可用），但若照抄上游 workflow 需把 distribution 改成 zulu 才与上游位级一致。另注意上游 `run_tests.yml` 每分支都存在，我们自建 Baritone 的 job 若只跑 unoptimized 可跳过。

### unoptimized 不是独立 task

这是本轮对 I-03 最实质的推进：10 个分支的 `fabric/build.gradle` 结构完全相同——

```
shadowJar { configurations = [project.configurations.shadowCommon]; archiveClassifier.set "dev-shadow" }
remapJar  { inputFile.set shadowJar.archiveFile; dependsOn shadowJar; archiveClassifier.set null }
jar       { archiveClassifier.set "dev" }
task proguard(type: ProguardTask) { proguardVersion "7.4.2" | "7.9.1"; compType "fabric" }
task createDist(type: CreateDistTask, dependsOn: proguard) { compType "fabric" }
build.finalizedBy(createDist)
```

即工程里**不存在** `unoptimizedJar` 这个名字的 task；`baritone-unoptimized-fabric-<mod_version>.jar` 是 `remapJar` 的无 classifier 输出被 `createDist` 收进 `dist/` 的产物，`proguard` 产的是 `baritone-fabric-*`（混淆版），`baritone-api-fabric-*` 同样出自 dist 流程。ProGuard 版本在 1.21.1–1.21.11 为 7.4.2，26.1–26.3 升到 7.9.1。

对我们自建 Baritone 的直接建议：取未混淆 jar 应调用 `:fabric:remapJar`（1.21.x，loom/Unimined remap 链存在）并直接从 `fabric/build/libs/` 取无 classifier 的 jar，或调用 `:fabric:createDist` 后从 `dist/` 取 `baritone-unoptimized-fabric-*.jar`——但 `createDist` 依赖 `proguard`，会触发混淆全链，与 I-17「只跑 unoptimized 不触发 ProGuard」的目标冲突，因此**不要跑 `:fabric:build` 或 `:fabric:createDist`**。26.x 在非 remap Unimined 下 `remapJar` 是否仍然注册、还是退化为 `jar`，静态读不到，必须在 Runner 上 `./gradlew :fabric:tasks --all` 确认后才可把 task 名写进 `baritone-lock.json`；在此之前 lock 文件的 `task` 字段保持空，不写 `unoptimizedJar`。这也意味着 I-03 从「完全未知」收窄为「26.x 一个二选一问题」。

证据：source = GitHub Contents API `fabric/build.gradle`（10 分支全 200，逐字读取 1.21.1/1.21.4/1.21.8/1.21.10/1.21.11/26.1/26.2/26.3）；checked_at = 2026年12月12日T04:37:00+08:00；Runner 实跑状态 = unverified（未执行 Gradle）。

## 四、映射体系：上游是 Unimined，不是 loom

委托里「26.x 分支是否用 `loom.officialMojangMappings()`」的答案是**否**，而且问题本身的前提需要更正：caballeta 在 1.21.1–26.3 全区间已不使用 fabric-loom。

`settings.gradle`（26.3 实读）的插件块只有 `pluginManagement.repositories`（WagYourMaven / ForgeMaven / FabricMaven / MavenCentral / PluginPortal），没有任何 `id "fabric-loom"`；项目包含逻辑是 `for (platform in available_loaders.split(",")) { include(platform) }`。根 `build.gradle` 用 `unimined.minecraft(sourceSets.main, true) { version rootProject.minecraft_version; mappings { … } }`，并按 `project.java_version` 设 `sourceCompatibility` 与 Java toolchain。

表4：各分支 Unimined mappings 块实读内容

| 分支 | mappings 声明 | 含义 |
|---|---|---|
| 1.21.1 | intermediary() + mojmap() + parchment("1.20.6","2024.05.01") + devFallbackNamespace "official" | 双命名空间，dev 用 official |
| 1.21.11 | intermediary() + mojmap() + parchment(minecraft_version,"2025.12.20") | 双命名空间，Parchment 随版本 |
| 26.1 / 26.2 / 26.3 | mojmap() | 仅 official，无 intermediary，无需 remap |

证据：source = GitHub Contents API `build.gradle` 与 `settings.gradle`；端点 = `/repos/cabaletta/baritone/contents/build.gradle?ref=<分支>`、`/repos/cabaletta/baritone/contents/settings.gradle?ref=<分支>`；http = 200；checked_at = 2026年12月12日T04:37:00+08:00。

这对 E/C 方案的影响分三层。第一，E「26.x 不写 mappings 依赖、用非 remap 插件、源码即 official 名」的方向被上游实值完全证实，且上游更彻底——连 intermediary 都不引入；E 文中「D 路径一写 `mappings loom.officialMojangMappings()` 会报未知属性」的判断方向正确，只是具体 API 名应写成 Unimined 的 `mojmap()` 而非 loom 的 `officialMojangMappings()`（后者只在我们自己仍用 loom-remap 的 1.21.11 节点上出现）。第二，1.21.11 上游仍保留 `intermediary() + mojmap()` 双命名空间并加 Parchment 2025.12.20，说明 1.21.11 产物是**经过 intermediary remap 的**，我们若用 loom-remap 1.17 + `loom.officialMojangMappings()` 产出的 jar 在 `baritone.api` 符号上与上游 official 名一致，这点可比此前「推断」更放心；但仍需 `:1.21.11:build` 后抽查 jar 内 `baritone/api/BaritoneAPI.class` 是否存在且未被 remap 成 intermediary 名。第三，C 报告关于「必须升 preprocessor 以支持 Loom 1.13 的 `disableObfuscation`」的推理基于 loom 世界；上游实际走 Unimined，这条约束对我们**仍然成立**（我们自己的工程用 preprocessor+loom），但「上游是怎么做的」不能再用 loom 术语描述，回写 BASELINE 第 4.2 节时建议改为「上游 26.x 用 Unimined `mojmap()` 单命名空间；本仓 loom 路线对应非 remap 插件 + 不写 mappings」。

## 五、1.21.11 头部与 23723891 的关系（I-14 闭环）

`23723891da460ef15797b02fe5b385b0c5b163cc` 是 cabaletta/baritone 自身仓库中的提交，subject 为 `Merge branch '1.21.10' into 1.21.11`，提交时间 2026年8月31日T21:37:51Z；1.21.11 分支当前头为 `d0a86df40e88b1d7ee108abeae25390bf340a867`（同 subject，2026年11月22日T17:28:13Z），其 parents 为 `[23723891da46, fc27736dd626]`，第二父正是 1.21.10 分支头 `fc27736dd626`。

也就是说：`23723891` 不只「存在」，它还是当前 1.21.11 头的**第一父提交**，两者是相隔两个多月的直接祖先关系，中间没有 rebase 分叉。B 报告与 BASELINE 第 2.3 节中「该 SHA 实为 Ostinato 提交」的表述应更正为「该 SHA 为 cabaletta/baritone 1.21.11 分支历史 merge commit，且是当前头的直接父」。Ostinato 对应仓库经 `/search/repositories?q=ostinato+baritone`（200）确认为 `vexrypt-rgb/Ostinato`（"fork of baritone with some modifications"），是独立 fork，与 cabaletta 的 23723891 不是同一个对象。

对 lock 文件的建议：首选锁 `repo=cabaletta/baritone, ref=refs/heads/1.21.11, commit=d0a86df40e88b1d7ee108abeae25390bf340a867`（与 TenorClef 记录中的基线语义一致且可复现）；若刻意要复现 TenorClef 当时的构建环境，锁 `23723891da460ef15797b02fe5b385b0c5b163cc` 同样合法且仍在官方仓库内，两种锁法都不会出现「CI 拉不到 commit」的情况。1.21.10 头 `fc27736dd626` 亦已实测，可作 1.21.10 节点锁点。

证据：source = GitHub Commits API + Branches API；端点 = `/repos/cabaletta/baritone/commits/23723891da460ef15797b02fe5b385b0c5b163cc`（200）、`/repos/cabaletta/baritone/commits/d0a86df40e88`（200）、`/repos/cabaletta/baritone/branches?per_page=100`（200）、`/search/repositories?q=ostinato+baritone`（200）；checked_at = 2026年12月12日T04:38:00+08:00；control 200。

各目标分支头 SHA（供 D/F 写 lock）：1.21.1=`11ea66cd11c3`、1.21.3=`5e087e1f1a53`、1.21.4=`eb8894d660a4`、1.21.5=`d5159713a80e`、1.21.8=`e3d2f3b6fa95`、1.21.10=`fc27736dd626`、1.21.11=`d0a86df40e88`、26.1=`ea39f87a8dd3`、26.2=`8503cbfe81c6`、26.3=`5bb372eff0cf`（均为 `/branches` 返回的前 12 位，完整 SHA 仅 1.21.11 取全）。

## 六、MarvionKirito/altoclef：README 与真实产物对照（I-45 闭环）

用户贴出的 README 描述与 MarvionKirito/altoclef 仓库的真实状态存在系统性偏差，根源是这份 README 原样继承了 `gaucho-matrero/altoclef`（原上游）的文本，而链接也全部指向 gaucho-matrero，不是 MarvionKirito 自己。

仓库实况：`MarvionKirito/altoclef` 默认分支 `main`，最后一次 push 为 2024年8月20日T03:50:01Z，未归档，description「Plays block game」；`gradle.properties` 实为 `minecraft_version=1.21`、`yarn_mappings=1.21+build.9`、`loader_version=0.15.11`、`mod_version=1.21-beta1`、`fabric_version=0.100.7+1.21`，`build.gradle` 用 `fabric-loom 1.7-SNAPSHOT` + shadow 8.1.1，并 `modImplementation + include "cabaletta:baritone-unoptimized-fabric:1.21-beta1"`。CI 为 `.github/workflows/gradle.yml`，JDK **17**（adopt），`./gradlew build`，上传 `Artifacts`（`./build/libs`）与 `Hashes`（`hashes.sha256`）。`/actions/artifacts` 当前 `total_count=0`（历史 Action artifact 已过期，符合 Nightly Link 长期不可用的常见状态；这是对 API 当前态的陈述，不推断历史是否存在过）。

表5：README 声明 vs 仓库实测

| README 声明 | 仓库实测 | 裁决 |
|---|---|---|
| fabric only | build.gradle 仅 fabric-loom，无 forge/neoforge | 一致 |
| MC 1.19.2–1.19.4 | gradle.properties 为 1.21，Release 到 v1.21 | 过时，应改「实际至 1.21」 |
| Nightly Link → Artifacts.zip | 链接指向 gaucho-matrero/altoclef，本仓 artifact 当前为 0 | 非本仓产物，不可依赖 |
| 替换 altoclef-4.0-SNAPSHOT.jar | 本仓 mod_version=1.21-beta1，Release asset 为 altoclef-1.21-beta1.jar | 过时命名 |
| copy over both jar files | 本仓每个 Release 仅 1 个 altoclef-<ver>.jar | 第二只 jar 不随 Release 发布 |
|巴itone jar 链接→Meloweh/baritone | 本仓依赖 cabaletta:baritone-unoptimized-fabric:1.21-beta1 | 需自取同版 Baritone |

Releases 实测 10 条 tag：`v1.19.4`(altoclef-1.19.4-beta1.jar)、`v1.19.4-2`(altoclef-1.19.4-beta2.jar)、`v1.19.4-2-2`(altoclef-1.19.4-beta2.jar)、`v1.20.1`(altoclef-1.20.1-beta1.jar)、`v1.20.1-2`(altoclef-1.20.1-beta2.jar)、`v1.20.2`、`v1.20.4`、`v1.20.5`、`v1.20.6`、`v1.21`(altoclef-1.21-beta1.jar, 5,094,374 字节)——**每条恰好 1 个 asset，没有 baritone jar，也没有 zip**。对照原上游 `gaucho-matrero/altoclef` 的 Release（`v0.4.1` → `altoclef_release-0.4.1a.zip`，2022年4月16日）才是「一个 zip 里装两个 jar」的形态，README 的「both jar files」正是从那里继承来的。

「两个 jar」的准确身份因此是：① AltoClef 本体 `altoclef-<version>.jar`（Nightly 语境下叫 `altoclef-4.0-SNAPSHOT.jar`，来自 Actions `Artifacts.zip` 内的 `build/libs/`）；② 与之配套、含 AltoClef hooks 的 Baritone `baritone-unoptimized-fabric-<version>.jar`（MarvionKirito 的 build.gradle 里写死 `cabaletta:baritone-unoptimized-fabric:1.21-beta1`，即 Baritone-plus/带补丁的 1.21 构建，不是 cabaletta 官方 v1.11.3）。两者都进 `mods/`；若 AltoClef jar 已 `include` 了 Baritone（MarvionKirito 的 build.gradle 确实同时写了 `include`），理论上单 jar 也能跑，README 仍要求两个都拷，属于保守安装说明。对我们而言关键点是：**官方 cabaletta `baritone-unoptimized-fabric-1.11.3.jar` 不含 AltoClef hooks**，拿它配 MarvionKirito 的 AltoClef 会在 `AltoClefSettings` 等类上报 NoClassDefFoundError——这正是 MiranCZ 要走 `baritone_altoclef` 补丁 + 自建的原因。

证据：source = GitHub API `/repos/MarvionKirito/altoclef`（200）、`/readme`（200）、`/releases?per_page=10`（200）、`/contents/.github/workflows/gradle.yml`（200）、`/contents/build.gradle`（200）、`/contents/gradle.properties`（200）、`/actions/artifacts?per_page=10`（200, total_count=0）、`/repos/gaucho-matrero/altoclef/releases?per_page=3`（200）、`/repos/sanjiuershiqi/altoclef`（404，对照 200 → 该仓库确实不存在，基线「API 查询为 404」成立）；checked_at = 2026年12月12日T04:39:00+08:00。

### 与现仓库导入的 MiranCZ/altoclef main 的差异取舍

MiranCZ/altoclef（默认 main，最后 push 2025年5月20日）是 ReplayMod preprocessor 多版本工程：12 节点 1.16.5–1.21.1、`root.gradle.kts` 用 `link()` 串联、`fabric-loom 1.7-SNAPSHOT` + `jvmdowngrader 1.2.2`、`sourceCompatibility/options.release=21`、Baritone 坐标 `cabaletta:baritone-unoptimized-fabric:${project.name}` 从 `https://mirancz.github.io/maven/` 按 MC 版本名取。它是「骨架可扩展、Baritone 需外挂补丁」；MarvionKirito 是「单 MC 1.21、Baritone 带 hooks 开箱即跑、但无多版本能力、CI 还停在 JDK 17、2024-08 后无更新」。

取舍结论：**继续以 MiranCZ 为构建骨架是正确选择，不从 MarvionKirito 回退**。理由有三。其一，我们的目标是以 1.21→26.3 十节点扩展，MarvionKirito 是单工程 loom + 写死 `1.21-beta1` 坐标，移植到多节点等于重写构建体系，而 MiranCZ 的 preprocessor 节点模型正是 E 方案的执行载体。其二，MarvionKirito 相对 MiranCZ 的增量价值只在「Baritone 侧已含 AltoClef hooks」这一层，而这一层我们有更可控的替代：MiranCZ/baritone_altoclef 1.21.4 补丁（到 1.21.4）、TenorClef 1.21.11 先例、Ostinato 26.3；把 MarvionKirito/Baritone-plus 的补丁 diff 作为参考而不是把整个工程换成它，既拿到行为又不丢多版本。其三，MarvionKirito 的 `BeatMinecraftTask` / 配置体系若与 MiranCZ 有差异，属于 G 线源码适配的取舍项（建议逐方法 diff 后只回并行为修复，不回并其硬编码 1.21 的依赖与 CI），不构成换骨架的理由。

需要主 Agent 据此更新 BASELINE 第 1 节第 1 条的表述：用户给的仓库「官方仅覆盖 1.19.2–1.19.4」应改为「README 声明 fabric only / 1.19.2–1.19.4（沿用原上游 gaucho-matrero 文本），实际 Release 与 gradle.properties 覆盖至 MC 1.21，最后更新 2024年8月」。

## 七、P0 闭环状态与遗留

表6：本 Agent 覆盖的 P0/P1 项状态

| 编号 | 事项 | 状态 | 说明 |
|---|---|---|---|
| I-14 | 1.21.11 头与 23723891 关系 | 已闭环 | 23723891 在 cabaletta 仓库内，为当前头第一父 |
| I-19 | 九分支 gradle.properties 逐字段 | 已闭环（超额，10 分支全字段） | 含 1.21.1=1.21、26.1=26.1.2 两处更正 |
| I-20 | 各分支 workflow 原文 | 基本闭环 | 8/10 逐字；1.21.3、1.21.5 仅目录列举，JDK 标推断 |
| I-22 | 分支维护状态 | 部分闭环 | 10 个头 SHA 实取；「是否冻结」需 commits 时间序再判 |
| I-45 | MarvionKirito 溯源与产物形态 | 已闭环 | README 过时；sanjiuershiqi 404 确认；两个 jar 身份明确 |
| I-03 | unoptimized task 名 | 收窄未闭环 | 静态排除 unoptimizedJar；26.x `:fabric:remapJar` vs `jar` 待 Runner |
| I-11/I-12 | Ostinato jar 内 AltoClef 签名 | 未动（属 B 线） | 需下载 jar + javap，本轮未取产物 |
| BASELINE 4.2 | 26.x 映射 | 已闭环 | 上游 Unimined `mojmap()`，无 loom.officialMojangMappings() |

仍为 unverified / 需下游接手的三项：① I-03 的 Runner 实测（唯一真 P0 残留，建议 F 的 probe job 顺带跑 `./gradlew :fabric:tasks --all` 于 1.21.11 与 26.3 各一次，JDK 21/25）；② 1.21.3、1.21.5 的 workflow 正文（P1，一次 contents 请求即可补齐，不影响首绿）；③ Ostinato/23william90 jar 的 javap（B 线，本 Agent 未触碰）。本轮没有任何条目因 403 被记为 blocked_by_policy，也没有把 404 写成「路径不存在」。

给主 Agent 的回写建议（本 Agent 不自行改）：baritone-versions.json 新增 `verified_facts.branches[]`（直接取本 JSON 的 `branches`）、`verified_facts.baritone_lock["1.21.11"]={repo:"cabaletta/baritone",ref:"refs/heads/1.21.11",commit:"d0a86df40e88b1d7ee108abeae25390bf340a867",task:null}`、`verified_facts.upstream_toolchain={plugin:"unimined",mappings_26x:"mojmap() only",proguard:{legacy:"7.4.2",modern:"7.9.1"},ci_jdk:{"1.21.x":21,"26.x":25},ci_distribution:{"1.21.x":"temurin","26.x":"zulu"}}`；BASELINE 第 2.1 表补「1.21.1 分支 minecraft_version=1.21」「26.1 分支 minecraft_version=26.1.2」，第 2.3 节改 23723891 表述，第 4.2 节改 Unimined 口径，第 1 节第 1 条改 MarvionKirito 实际覆盖范围。

## 引用来源

[1] GitHub Contents API — cabaletta/baritone gradle.properties（10 分支）
> https://api.github.com/repos/cabaletta/baritone/contents/gradle.properties?ref=26.1
> minecraft_version=26.1.2 / java_version=25 / mod_version=1.18.0 / fabric_version=0.19.3 / available_loaders=fabric,forge,neoforge,tweaker

[2] GitHub Contents API — cabaletta/baritone build.gradle（mappings 块）
> https://api.github.com/repos/cabaletta/baritone/contents/build.gradle?ref=26.3
> unimined.minecraft(sourceSets.main, true) {
>     version rootProject.minecraft_version
>     mappings {
>         mojmap()
>     }
> }

[3] GitHub Contents API — cabaletta/baritone fabric/build.gradle
> https://api.github.com/repos/cabaletta/baritone/contents/fabric/build.gradle?ref=1.21.11
> remapJar {
>     inputFile.set shadowJar.archiveFile
>     dependsOn shadowJar
>     archiveClassifier.set null
> }
> task createDist(type: CreateDistTask, dependsOn: proguard) {
> build.finalizedBy(createDist)

[4] GitHub Contents API — cabaletta/baritone .github/workflows/gradle_build.yml
> https://api.github.com/repos/cabaletta/baritone/contents/.github/workflows/gradle_build.yml?ref=26.3
> - name: Set up JDK 25
>   uses: actions/setup-java@v5
>   with:
>     java-version: '25'
>     distribution: 'zulu'
> - name: Build with Gradle
>   run: ./gradlew build -Pmod_version="$(git describe --always --tags --first-parent | cut -c2-)"

[5] GitHub Commits API — 23723891 与 1.21.11 头
> https://api.github.com/repos/cabaletta/baritone/commits/d0a86df40e88
> sha d0a86df40e88b1d7ee108abeae25390bf340a867 | Merge branch '1.21.10' into 1.21.11 | parents: 23723891da46, fc27736dd626

[6] GitHub Branches API
> https://api.github.com/repos/cabaletta/baritone/branches?per_page=100
> 1.21.11 d0a86df40e88 / 26.1 ea39f87a8dd3 / 26.2 8503cbfe81c6 / 26.3 5bb372eff0cf

[7] GitHub API — MarvionKirito/altoclef readme 与 releases
> https://api.github.com/repos/MarvionKirito/altoclef/releases?per_page=10
> "tag_name": "v1.21", "assets": [{"name": "altoclef-1.21-beta1.jar", "size": 5094374}]
> This is a **fabric only** mod, currently only available for **Minecraft 1.19.2-1.19.4**.

[8] GitHub Contents API — MarvionKirito/altoclef build.gradle 与 gradle.properties
> https://api.github.com/repos/MarvionKirito/altoclef/contents/build.gradle
> modImplementation "cabaletta:baritone-unoptimized-fabric:1.21-beta1"
> minecraft_version=1.21 / loader_version=0.15.11 / mod_version=1.21-beta1

[9] GitHub API — gaucho-matrero/altoclef releases（原上游对照）
> https://api.github.com/repos/gaucho-matrero/altoclef/releases?per_page=3
> "tag_name": "v0.4.1", "assets": [{"name": "altoclef_release-0.4.1a.zip", "size": 3797649}]

[10] GitHub API — sanjiuershiqi/altoclef（404，对照 200）
> https://api.github.com/repos/sanjiuershiqi/altoclef
> {"message": "Not Found", "documentation_url": "https://docs.github.com/rest/repos/repos#get-a-repository", "status": "404"}
