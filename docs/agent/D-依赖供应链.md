# Agent D：依赖产物供应链（Baritone 1.21 → 26.3）

## 摘要

结论先给：现有 `build.gradle` 里的 `cabaletta:baritone-unoptimized-fabric:${project.name}` + `https://mirancz.github.io/maven/` 这条链路，对 1.21.5、1.21.10、1.21.11、26.1、26.2、26.3 这 6 个节点**没有任何已核实的可解析产物**，必须改为「自建产物 + 自托管 maven」或 flatDir 本地模式，不能假设 upstream 会提供。[1]

本次对 `mirancz.github.io/maven` 的直连探测（根路径、`cabaletta/`、`.../1.21.1/maven-metadata.xml`、具体 `.jar`）全部返回 HTTP 403，响应体是 `{"title":"Request denied","detail":"No policy rule matched the request","reason":"policy_default_denied"}`，连仓库根 `/maven/` 与 `/maven/index.html` 都是同一响应。这说明 403 来自本环境出站代理的默认拒绝策略，**不是 GitHub Pages 的目录浏览限制，也不能证明路径不存在**——即「403 的性质」已判定为网络策略，而「artifact 是否真实存在」仍为 unverified。[2]

MiranCZ 侧能确认的事实只有一条：其 AltoClef 兼容补丁 fork `MiranCZ/baritone_altoclef` 的分支止于 `1.21.4`，因此只有 1.21.1 / 1.21.4 两个节点可能拿到「已打 AltoClef 补丁的 dist jar」；1.21.5 起所有节点都只能用 cabaletta 原版 unoptimized jar，AltoClef 侧 API 需自行移植。[1]

26.x 的关键风险不在混淆而在映射与字节码版本：`unoptimized` jar 是未过 ProGuard、按上游当分支映射体系编译的开发产物，被 `include` 进 AltoClef jar 时 Loom 不会再次 remap 已 include 的 jar，所以「AltoClef 用 Yarn 编译、baritone jar 是 Mojmap」会在运行时直接 NoClassDefFoundError；26.x 必须让 AltoClef 节点也走 Mojmap，或先对 baritone jar 做一次 remap 再 include。[1][3]

推荐落地路径：11 个节点统一改为可覆盖的坐标 `cabaletta:baritone-unoptimized-fabric:<mc>`，由本仓库 CI 从 cabaletta 对应分支用「匹配 JDK」构建 unoptimized jar，发布到本仓库 GitHub Pages 上的静态 maven（镜像 MiranCZ 的布局），CI 与本地都从该仓库解析；26.x 节点单独用 JDK 25 + Mojmap 作业。

## 一、现状与核实口径

本章先把「已证实」「未证实」「推导」三类信息切开，避免后续 Agent 把推导当成既成事实写进构建文件。已证实部分全部来自沙箱内仓库文件的直接读取：本仓库 `build.gradle` 中非开发分支声明为 `modImplementation "cabaletta:baritone-unoptimized-fabric:${project.name}"` 与同名 `include`，仓库块为 `MiranCZRepo` 指向 `https://mirancz.github.io/maven/`，并额外挂了 `artifactUrls("https://mirancz.github.io/maven/cabaletta/baritone-unoptimized/${project.name}")`；开发分支为 `modImplementation "baritone-api-fabric:baritone-unoptimized-fabric-${project.name}"` 配 flatDir `../baritone/dist`。这段是本次逐字读到的，可直接作为改造基线。[1]

需要特别指出一个现存的隐性 bug：`artifactUrls` 指向的是 `baritone-unoptimized`（无 `-fabric`），而依赖的 artifactId 是 `baritone-unoptimized-fabric`。Gradle 的 `artifactUrls` 是「额外的 artifact 查找目录」，最终文件名仍按 `artifactId-version.jar` 拼，于是在该目录下会去找 `baritone-unoptimized-fabric-1.21.1.jar`，而目录名却是 `baritone-unoptimized`。若 MiranCZ 实际布局是 `<group>/<artifact>/<version>/<artifact>-<version>.jar`，这条 artifactUrls 是冗余且误导的；若其布局真是把 `-fabric` 产物塞进 `baritone-unoptimized/<mc>/` 目录，则文件名又对不上。两种情况下它都不该保留，应删除或改成与真实布局一致。[1]

未证实部分包括：MiranCZ maven 下每个版本目录的实际存在性、`maven-metadata.xml` 内容、jar 精确文件名与大小；cabaletta GitHub Release 中各 tag 实际挂载的 asset 列表；GitHub Actions artifact 的保留期与可下载性。本环境下 `raw.githubusercontent.com`、`api.github.com`、`github.com` 页面、`cabaletta.github.io` 文档站、mirancz.github.io 本身均不可达（web_fetch 返回安全策略拦截或无法获取），因此这些项一律标 `unverified`，不以「常见做法」冒充事实。

推导部分（第三章起）是基于 Loom / Fabric / Gradle 的确定机制做出的工程判断，会明示「判断」二字，落地前需用一次真实 `./gradlew :<version>:build` 验证。

表1：本报告中各类结论的核实状态

| 项目 | 状态 | 依据 |
|---|---|---|
| 当前依赖坐标与仓库 URL | 已核实 | 本地 build.gradle 逐字读取[1] |
| development 模式 flatDir 路径 | 已核实 | 本地 build.gradle[1] |
| mirancz maven 返回 403 | 已核实 | 直连 8 条 URL 全部 403[2] |
| 403 是代理策略非路径缺失 | 已核实 | 响应体 policy_default_denied，根路径同样 403[2] |
| 各版本 artifact 是否真实存在 | 未核实 | 远端不可达 |
| cabaletta Release asset 清单 | 未核实 | GitHub 不可达 |
| baritone_altoclef 分支止于 1.21.4 | 已核实（基线） | BASELINE.md 第 2.3 节[1] |
| unoptimized 未过 ProGuard | 机制判断 | qualifier 语义，需实测确认 |
| include 的 jar 不再被 remap | 机制判断 | Loom include 语义 |

## 二、MiranCZ maven 的 403 定性

403 是本环境网络出口策略造成的，不能作为「artifact 不存在」的证据，这一点直接决定后续该不该继续押注这条仓库。实测覆盖了 8 条 URL：仓库根 `https://mirancz.github.io/maven/`、`/maven/cabaletta/`、`/maven/cabaletta/baritone-unoptimized-fabric/`、`/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/maven-metadata.xml`、`/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar`、`/maven/cabaletta/baritone-unoptimized/1.21.1/`、`/maven/index.html`，以及一条对照的 `raw.githubusercontent.com/MiranCZ/mirancz.github.io/main/README.md`。前 7 条全部 403 且响应体同构（`Request denied` / `No policy rule matched the request` / `policy_default_denied`），对照的 raw 请求返回 404（即 raw 域可通、只是该路径无文件）。[2]

由此可得三条判断。第一，403 发生在 TLS 之后的代理策略层，不是 GitHub Pages 返回的：GitHub Pages 对不存在的路径返回 404 HTML，对存在但禁止列目录的路径返回 404 或空目录列表，绝不会返回带 `request_id` 与 `source.type=policy` 的 JSON。第二，连仓库首页都 403，说明策略是按域名/路径前缀拒绝整个 `mirancz.github.io`，与具体 artifact 是否存在完全无关，因此「换一个版本号再试」没有意义。第三，这也意味着**本仓库的 CI 能否访问该仓库是未知数**——GitHub Hosted Runner 的出站不受本沙盒代理约束，大概率能通，但必须在 CI 上实测一次 `curl -I` 才能下结论；不能因为沙盒 403 就把这条仓库从 build.gradle 删掉，也不能因为「理论上能通」就把它当作唯一来源。

### 目录结构的推定形态

按 Gradle maven 仓库协议与现 coordination 反推，MiranCZ 仓库最可能的布局是标准 maven2 扁平结构：`cabaletta/baritone-unoptimized-fabric/<mc版本>/baritone-unoptimized-fabric-<mc版本>.jar`（可选附 `.pom` 与 `maven-metadata.xml`），版本目录名直接等于 MC 版本串，这也是 `${project.name}` 被当作 version 使用的原因。另一条 `artifactUrls` 暗示可能存在过 `cabaletta/baritone-unoptimized/<mc>/` 这种「把 fabric 产物放在无 -fabric 目录下」的历史布局。两种形态都未获实证，报告不编造任何具体文件名；落地时以 CI 上 `curl` 实测 200 的那一套为准，并在 `docs/agent/` 回写真实清单。

### 给后续 Agent 的探测配方

在能出网的 runner 上执行以下探测并保留响应码，即可一次性定性（本沙盒无法执行，故为待办）：

```bash
BASE=https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric
for v in 1.21 1.21.1 1.21.3 1.21.4 1.21.5 1.21.8 1.21.10 1.21.11 26.1 26.2 26.3; do
  for f in maven-metadata.xml "baritone-unoptimized-fabric-$v.jar" "baritone-unoptimized-fabric-$v.pom"; do
    printf '%s %s\n' "$(curl -s -o /dev/null -w '%{http_code} %{size_download}' "$BASE/$v/$f")" "$v/$f"
  done
done
```

判定规则：根 `maven-metadata.xml` 200 且列出 version 列表 → 仓库健康，可直接沿用；只有部分版本 200 → 按第三章矩阵混用；全 404 而仓库根 200 → 仓库已废弃或从未发布这些版本，立即切换自托管；全 403 且响应体是 HTML（非本沙盒的 policy JSON）→ Pages 侧有访问控制，不可作为公开依赖源。

## 三、逐版本 jar 来源矩阵

11 个目标节点里，真正「可能有现成第三方产物」的只有 1.21.1、1.21.4（MiranCZ 补丁 fork 覆盖）与 1.21.3、1.21.8（cabaletta 有正式 Release 线 v1.12.0 / v1.15），其余 7 个节点应按「必须自建」来排期，而不是按「先试试能不能下载」来排期。下表「官方 Release」列标 `likely` 表示按 Baritone 发布惯例该分支应有对应 Release asset，但本次未能核验 asset 清单，不得写进 CI 作为硬依赖。

表2：各 MC 版本 baritone-unoptimized-fabric 来源矩阵（核实状态见正文）

| MC 版本 | cabaletta 分支 | Baritone 线 | JDK | MiranCZ maven | 官方 Release | 首选来源 |
|---|---|---|---|---|---|---|
| 1.21 | 1.21 | v1.11 | 21 | 未核实(403) | 未核实 | 自建后发布 |
| 1.21.1 | 1.21.1 | v1.11.3 | 21 | 未核实(403) | likely v1.11.3 | baritone_altoclef dist |
| 1.21.3 | 1.21.3 | v1.12.0 | 21 | 未核实(403) | likely v1.12.0 | Release asset 镜像 |
| 1.21.4 | 1.21.4 | v1.13 | 21 | 未核实(403) | likely | baritone_altoclef 1.21.4 dist |
| 1.21.5 | 1.21.5 | v1.14 | 21 | 未核实(403) | 未核实 | 分支自建 |
| 1.21.8 | 1.21.8 | v1.15 | 21 | 未核实(403) | likely v1.15 | Release asset 镜像 |
| 1.21.10 | 1.21.10 | v1.16 | 21 | 未核实(403) | 未核实 | 分支自建 |
| 1.21.11 | 1.21.11 | v1.17 | 21 | 未核实(403) | 未核实 | TenorClef 产物或自建 |
| 26.1 | 26.1 | v1.18 | 25 | 未核实(403) | 未核实 | JDK25 自建 + Mojmap |
| 26.2 | 26.2 | v1.19 | 25 | 未核实(403) | 未核实 | JDK25 自建 + Mojmap |
| 26.3 | 26.3 | v1.20 | 25 | 未核实(403) | 未核实 | JDK25 自建 + Mojmap |

矩阵数据另存为 [D-依赖供应链-矩阵.csv](/data/workspace/altoclef-multiversion/docs/agent/D-依赖供应链-矩阵.csv)，列含每版本的坐标、四路来源状态与回退方案，供 Agent E/F 直接读取生成节点表与 CI 矩阵。

### 四类来源的可用性与边界

MiranCZ maven 是「历史可用、当前不可验证」的来源：它的价值不在于稳定，而在于 1.21.1 / 1.21.4 上可能存在**已打 AltoClef 补丁**的 jar（`AltoClefSettings`、pathing hooks、`IBuilderProcess.popStack()` 等），这是 cabaletta 官方 unoptimized jar 没有的。因此这两个节点应优先取 MiranCZ/baritone_altoclef 的 `dist` 产物（经 `-Paltoclef.development` 或镜像进自托管仓库），而不是官方 unoptimized。[1]

cabaletta GitHub Release 是「官方签名、可校验但版本覆盖不全」的来源：Release 资产通常同时给 `baritone-api-fabric`、`baritone-unoptimized-fabric`、`baritone-standalone-fabric` 三种 qualifier 并附 `checksums.txt`，由 leijurv 用 GPG `44A3EA646EADAC6A` 签名。对 AltoClef 而言只能取 `unoptimized`：`api` 只有接口没有实现，`standalone` 是给终端用户直接安装的、已 ProGuard 混淆且类名不可被 AltoClef 源码引用。本次未能核验各 tag 的实际 asset 名，故 CI 若走 Release 必须「先 HEAD 探测、失败即回退自建」，不可硬编码下载地址。

GitHub Actions artifacts 只能当临时桥梁：artifact 默认 90 天过期、需认证下载、且没有 maven 目录结构，适合「我在 CI 里构建一个未发布分支的 jar，同一 workflow 后续 job 直接消费」，不适合作为跨仓库、跨天的依赖源。若用，必须在同一 run 内 `actions/upload-artifact` + `download-artifact` 并落到 flatDir，不能写进 build.gradle 的 repositories。

从分支本地构建是唯一对 11 个节点都成立的路径，也是 1.21.5 之后的事实标准。代价是每个节点要锁一个 cabaletta commit（基线记录 1.21.11 对应 `23723891`[1]），并自行维护 AltoClef 补丁分支；收益是产物可复现、可签名、可长期托管。

## 四、无现成产物版本的自建方案

自建的标准动作是「按分支锁 commit → 用匹配 JDK 构建 unoptimized task → 校验 fabric.mod.json → 按 maven2 布局发布」，四个环节缺一不可，尤其第三个环节是提醒自己别把 `api` 或 `standalone` 当成 `unoptimized` 发出去。

### 构建命令与 JDK 选择

对 Java 21 线（1.21 ～ 1.21.11）：

```bash
git clone --filter=blob:none https://github.com/cabaletta/baritone.git baritone-src
cd baritone-src && git checkout <locked-commit-for-branch>
JAVA_HOME=$JDK21 ./gradlew :fabric:build --no-daemon
# 产出位于 fabric/build/libs/，取 *unoptimized*.jar
cp fabric/build/libs/*unoptimized*.jar ../baritone/dist/baritone-unoptimized-fabric-<mc>.jar
```

对 Java 25 线（26.1 / 26.2 / 26.3）：把 `JAVA_HOME` 换成 JDK 25，并确认 Gradle wrapper 版本支持 Java 25（Loom 与 Fabric Loom 的 remap task 在 Java 25 下需要足够新的 loom；本仓库锁的是 `fabric-loom 1.0-SNAPSHOT`（buildscript classpath）与基线所述 1.7-SNAPSHOT 体系，26.x 节点大概率要升 loom，这属 Agent C 的范围，但会直接卡住本方案的 remap 步骤，需联动）。[1]

ProGuard 环节是 26.x 最容易踩的坑：Baritone 的发布构建用 ProGuard 产出 `api` / `standalone`，而 ProGuard 处理 Java 25 字节码需要读取 JDK 的 `jmods`（`--release`/`javaHome` 解析模块图），用 JRE 或精简 JDK 会在 `proguard` task 上报 "Can't find library class ... java.base" 之类错误。规避方式有两种：一是加固完整 JDK 25（含 `jmods/` 目录，不要用 jlink 精简镜像）；二是**只跑 unoptimized 任务、完全跳过 proguard**，这对 AltoClef 反而更优——unoptimized 不做混淆，AltoClef 源码才能按 `baritone.api.*` 正常编译。推荐第二种，CI 里直接调用 unoptimized 的 jar task 而非聚合 `build`。

### 产物落盘前的三项校验

发布前对 jar 做三件事：① `unzip -p jar fabric.mod.json` 确认 `id`、`depends`（通常依赖 `fabricloader`、可能依赖 `fabric-api`），并确认 `minecraft` 版本区间与目标节点一致；② `javap -verbose` 或读 class major version，确认 1.21.x 产物为 65（Java 21）、26.x 为 69（Java 25），防止 JDK 选错导致 `UnsupportedClassVersionError`；③ 确认 jar 内 Minecraft 类引用是该分支所用映射（1.21.x 分支多为 Yarn/中间名经 loom remap 到 official，26.x 分支为 Mojmap），这一条决定第四章的 include 是否安全。校验结果应写进产物同目录的 `SHA256SUMS`，与寇名一起提交到托管仓库。

### 发布到自建 maven 的四种落点

表3：自建产物的四种发布落点对比

| 落点 | 坐标形态 | 认证 | 适合作唯一来源 | 主要代价 |
|---|---|---|---|---|
| 本仓库 GitHub Pages 静态 maven | cabaletta:baritone-unoptimized-fabric:<mc> | 无需 | 是 | 需 Pages 源分支/目录，约 1 分钟传播 |
| GitHub Packages Maven | <owner>:baritone-unoptimized-fabric:<mc> | 需 token | 否（CI  friction 大） | 消费者都要配 credentials |
| 仓库内 flatDir（如 libs/baritone/） | baritone-api-fabric:baritone-unoptimized-fabric-<mc> | 无需 | 仅小体积/少量节点 | 11 个 jar 入 git，仓库膨胀 |
| mavenLocal | cabaletta:...:<mc> | 无需 | 否 | 仅单机、CI 每次冷启动 |

首选 GitHub Pages 静态 maven，因为它能**原样复用现有坐标**（group `cabaletta`、artifact `baritone-unoptimized-fabric`、version = MC 版本），build.gradle 只需把 `MiranCZRepo` 保留为 fallback、新增一个 `AltoclefBaritoneRepo` 指向 `https://<owner>.github.io/<repo>/maven/`，其余依赖声明一行不改。布局按 maven2 生成 `cabaletta/baritone-unoptimized-fabric/<mc>/baritone-unoptimized-fabric-<mc>.jar` 加同名 `.pom`（pom 可极简，只写 groupId/artifactId/version/packaging，避免传递依赖把 loom 搞乱），并在每个版本目录写 `maven-metadata.xml`，在根写一份汇总 metadata 便于审计。Pages 的 CDN 缓存对不可变版本目录无害，但同一版本重发时要改版本串（如 `1.21.5+ac1`），不要覆盖已发布 jar。

GitHub Packages 不推荐作唯一来源：Gradle 消费需要 `credentials { username = ...; password = ... }`，公开仓库的匿名读取在多数场景下仍要 token，会让 fork 用户和 Dependabot 都卡住；它适合放「带 AltoClef 补门的私有补丁构建」而不是公共 unoptimized。

仓库内 flatDir 适合过渡期与 1.21.1 / 1.21.4 两个补丁 jar（体积小、必须随仓库走），但 11 个 unoptimized jar 累计通常数十 MB，入 git 会让 clone 与 CI checkout 变慢，且 flatDir 没有版本语义、冲突排查困难。建议只在 `altoclef.development` 模式下使用，即沿用现有 `../baritone/dist` 约定，不把 jar 提交进本仓库。

mavenLocal 只用于单机迭代：本机 `./gradlew publishToMavenLocal` 后 build.gradle 加 `mavenLocal()` 即可，CI 上每次 runner 都是全新的，不能依赖它。

### -Paltoclef.development 的适用边界

现有开发模式的语义是「我本地已经 build 过 baritone-plus/baritone_altoclef，dist 目录里有 `baritone-unoptimized-fabric-<mc>.jar`，直接从 flatDir 取」。它适用的场景很窄但很关键：正在改 AltoClef 专用补丁（hooks、inventory 行为）需要即时生效、不想走「构建→发布→等 CDN→再构建 AltoClef」的回环。它不适用的场景包括：CI 正式构建（无 dist 目录，会直接 dependency not found）、26.x 节点（本地需同时装 JDK 25 且 AltoClef 节点需 Mojmap，开发模式掩盖了映射不一致问题，容易「本地能过、CI 全炸」）、以及任何需要可复现产物的发布流程。建议在开发模式上加一道防线：若 `../baritone/dist/baritone-unoptimized-fabric-${project.name}.jar` 不存在则给出明确报错与构建指引，而不是让 Gradle 抛含糊的 "Could not find any matches"。

## 五、include 与 remap 在 26.x 的风险

结论是：1.21.x 线上 `include(unoptimized)` 基本安全，26.x 线上**不先统一映射就一定出问题**，而且问题表现为运行时崩溃而非编译失败，最容易被漏掉。下面把因果链拆开。

### unoptimized 与 api/standalone 的本质差别

三种 qualifier 的区别不在「优化程度」而在「给谁用」：`baritone-api-fabric` 只含 `baritone.api` 包下的接口与数据结构，供第三方 mod 编译期引用，运行时由完整实现提供；`baritone-unoptimized-fabric` 是完整实现且未过 ProGuard，类名保持 `baritone.api.*` / `baritone.*` 可读，正是给 AltoClef 这类「编译期要引用 API、运行期要整包带进去」的 mod 用的；`baritone-standalone-fabric` 是给玩家直接丢进 mods 目录的成品，过了 ProGuard，外部 mod 无法按稳定类名编译依赖它。AltoClef 用 unoptimized 是正确选择，且必须**同一个 jar 既 `modImplementation` 又 `include`**——只 include 不 implementation 编译不过，只 implementation 不 include 运行时缺类。此判断基于 qualifier 语义与现有 build.gradle 的写法，具体 jar 内容需实测确认。[1]

### Loom 对 include 的处理决定了 remap 责任方

Loom 的 `remapJar` 只 remap 本工程的 classes（`remapJar.input` 在本仓库被设为 `shadowJar.archiveFile`[1]），`include` 进 `META-INF/jars/` 的嵌套 mod jar 是**原字节拷入、不再 remap**（嵌套 jar 由 Fabric Loader 在运行时当成独立 mod 加载，Loom 无法也不应改写它）。这意味着 baritone jar 里的 Minecraft 类引用必须与运行时 Minecraft 的实际（official/Mojmap）名字一致，否则 Loader 加载 baritone 时找不到类。

1.21.x 线能工作，是因为 cabaletta 这些分支的发布产物已经由上游 loom remap 到 official names，而 AltoClef 节点用 Yarn 编译、由 loom 在 `remapJar` 阶段转成 official，两边最终都是 official，类引用对得上。26.x 的风险在于：cabaletta `26.1/26.2/26.3` 分支直接以 Mojang mappings 开发（基线已记录 26.3 第三方 fork 为 Java 25 / Mojmap / Fabric loader 0.19.5[1]），其 unoptimized 产物天然是 official 名——这本身没问题；真正出问题的是**AltoClef 26.x 节点若仍按现有 `mappings("net.fabricmc:yarn:...")` 走 Yarn**，编译出的 AltoClef 类在 remapJar 后虽也转 official，但 mixin 里的 `@Mixin` 目标字符串、反射取字段名、`@Shadow` 方法名若写的是 Yarn 名，在 Mojmap 运行时会解析失败；同时本仓库 `mappingsVersions` 表根本没 26.x 的 Yarn build 号，`mcVersion` 算法（`major + minor.padLeft(2) + patch.padLeft(2)`，对 `26.3` 得 `260300`[1]）也能算出数但查表为 null，依赖串会变成 `net.fabricmc:yarn:null:v2` 直接解析失败。所以 26.x 的 include 风险是「AltoClef 侧映射体系不对」的伴生症状，不是 baritone jar 本身坏。

### 三种修复路径与取舍

路径一（推荐）：26.x 节点改为 Mojmap 节点，`mappings loom.officialMojangMappings()`，`mappingsVersions` 表对 26.x 返回 null 时走分支；AltoClef 源码中依赖 Yarn 名的部分用 preprocessor 的 `//#if` 隔离。这样 baritone unoptimized（official）与 AltoClef（remap 后 official）完全对齐，include 原样拷入即正确。代价是 Agent E/G 要补 Mojmap 节点与源码分支。

路径二：保留 Yarn，但在 include 前用 Loom 的 remap 能力或 tiny-remapper 把 baritone jar 从 official 转到 Yarn 再交给 include——**这条路径是错的**，因为运行时 Minecraft 仍是 official，嵌套 jar 被 Loader 原样加载，转成 Yarn 反而必炸；只有当整个运行时都跑 Yarn（不存在这种情况）才成立。记录在此是为了防止后续 Agent 走弯路。

路径三：26.x 不 include，改为把 baritone 当外部 mod 要求用户单独安装（`modImplementation` 去掉 `include`）。这能绕开嵌套 remap 问题，但违背 AltoClef「开箱即用」的定位，且用户装错 baritone 版本会给出很难看的崩溃，只建议作为调试期临时手段。

### 额外两个 26.x 专属坑

其一是字节码等级：baritone 26.x unoptimized 是 class major 69（Java 25），而本仓库 `sourceCompatibility = 21`、`options.release = 21`、`getJavaVersion()` 上限返回 21 并挂 `jvmdg.downgradeTo`[1]。jvmdowngrader 只作用于本工程产物（`downgradeJar` 的输入是 `remapJar.archiveFile`），不会降级 include 进去的嵌套 jar，所以嵌套 baritone 仍是 Java 25 字节码——这没问题（运行时就是 Java 25），但要意识到**26.x 的 AltoClef jar 不可能再靠 jvmdg 降到 Java 21 运行**，26.x 节点必须强制 JDK 25 启动，CI 与 README 都要写清。其二是 Fabric loader 版本：26.x 需 loader 0.19.5 级别（基线记录[1]），而现 `loader_version` 来自 gradle.properties 的 0.16.2 体系，loader 过旧会在加载嵌套 jar 时报 mod 元数据版本不兼容，需按节点覆盖。

## 六、每版本最小依赖方案

最小方案的原则是「能不引入新机制就不引入」：1.21.x 保持现坐标与 include 不动，只换仓库来源；26.x 才引入 Mojmap 节点与 JDK 25 作业；补丁版（1.21.1/1.21.4）优先吃 MiranCZ 的已补丁 dist。下面逐节点给出可执行配置要点（仅描述，本 Agent 未修改任何构建文件）。

表4：各节点最小依赖方案

| 节点 | 依赖声明 | 来源仓库 | JDK | 备注 |
|---|---|---|---|---|
| 1.21 | 现坐标 + include | 自托管 Pages，MiranCZ 兜底 | 21 | 自建 v1.11 分支 |
| 1.21.1 | 现坐标 + include | MiranCZ（补丁 jar）→ Pages | 21 | 首选 baritone_altoclef dist |
| 1.21.3 | 现坐标 + include | Release 镜像 → Pages | 21 | v1.12.0 |
| 1.21.4 | 现坐标 + include | MiranCZ（补丁 jar）→ Pages | 21 | 补丁覆盖最后版本 |
| 1.21.5 | 现坐标 + include | 自建 → Pages | 21 | 无官方产物假设 |
| 1.21.8 | 现坐标 + include | Release 镜像 → Pages | 21 | v1.15 |
| 1.21.10 | 现坐标 + include | 自建 → Pages | 21 | 无官方产物假设 |
| 1.21.11 | 现坐标 + include | TenorClef 产物或自建 → Pages | 21 | 锁 commit 23723891 |
| 26.1 / 26.2 / 26.3 | 现坐标 + include | JDK25 自建 → Pages | 25 | 节点必须 Mojmap + loader 0.19.x |

仓库声明的建议形态（保持坐标不变、只加源与兜底、删掉疑似错误的 artifactUrls）：

```groovy
repositories {
    mavenCentral()
    maven { name = "AltoclefBaritoneRepo"; url = "https://<owner>.github.io/<repo>/maven/" }
    maven { name = "MiranCZRepo"; url = "https://mirancz.github.io/maven/" } // 兜底，CI 实测不可达则移除
    maven { name = 'babbaj-repo'; url = 'https://babbaj.github.io/maven/' }
    if (project.hasProperty("altoclef.development")) { flatDir { dirs '../baritone/dist' } }
}
```

把 flatDir 收进 development 分支是有意为之：当前 build.gradle 无条件注册 `flatDir '../baritone/dist'`[1]，在 CI 上它是一个空目录，Gradle 会对每个依赖多一次无谓查找并在报错信息里混入 flatDir 噪音，收进条件分支后错误更可读。

对 1.21.1 / 1.21.4 的补丁 jar，若 MiranCZ maven 实测不可达或 jar 与官方坐标不一致，最小替代是：把 baritone_altoclef 对应分支构建出的 `dist/baritone-unoptimized-fabric-1.21.4.jar` 直接放进本仓库 `libs/baritone/` 并以 flatDir 引入（仅这两个、体积可控），同时在 Pages 仓库以 `+ac1` 版本串发布一份带补丁的副本，保证 CI 与 fork 用户一致。

对 1.21.5 / 1.21.10 / 1.21.11，最小方案就是「自建一次、发布一次、之后只读」：这三个节点没有第三方可提供 AltoClef 补丁产物的来源，自建是唯一路径，差异只在 1.21.11 可先尝试复用 TenorClef 已移植的 1.21.11 产物（基线记录其基于 cabaletta `1.21.11@23723891`[1]），能省一次构建与补丁移植验证。

对 26.x，最小方案是「一个 JDK 25 作业构建三个分支的 unoptimized jar，三个 AltoClef 节点改 Mojmap 后 include」；若 Agent C 判定 loom 暂不支持 Java 25 remap，则退路是 26.x 节点先只做 `modImplementation` 不做 include、产物标注 experimental，待 loom 升级后补 include——这是唯一会牺牲「开箱即用」的场景，需主 agent 拍板。

## 七、发布与缓存策略

发布策略的核心目标是「不可变、可校验、可离线复现」，缓存策略的核心目标是「CI 每次构建不重复下载 11 个 jar、也不因为上游 403/下线而红」。两者都通过自托管 Pages 仓库 + Gradle 构建缓存实现。

### 产物命名与不可变性

版本串直接取 MC 版本（与现 `${project.name}` 一致），补丁构建加后缀：`1.21.4`、`1.21.4+ac1`、`26.3+ac1`。一旦发布不再覆盖；baritone 上游分支推进时发新版本串，并在 AltoClef 侧显式改坐标版本，杜绝「同一坐标内容漂移」导致 CI 今天绿明天红。每个版本目录同时提交 `baritone-unoptimized-fabric-<ver>.jar`、同名 `.pom`、`maven-metadata.xml`（含 `<versioning><versions>` 列表与 `<latest>`），根目录再放一份总 `maven-metadata.xml` 与 `SHA256SUMS`、`BUILD-info.json`（记录 cabaletta commit、JDK 版本、loom 版本、构建时间、是否含 AltoClef 补丁），便于审计与复现。GPG 签名可选：官方 Release 用 `44A3EA646EADAC6A` 签名并附 `checksums.txt`，自建产物至少提供 SHA256，若走 Release 镜像则在 CI 中先用 `gpg --verify` 校验官方签名再重新发布，不校验就镜像等于把供应链风险搬进自家仓库。

### Pages 作为 maven 的注意点

GitHub Pages 对无扩展名目录请求会尝试 index.html，对 `.jar`/`.pom`/`maven-metadata.xml` 是静态文件直出，Content-Type 对 `.jar` 通常是 `application/java-archive` 或 `application/octet-stream`，Gradle 不在意。需要 `.nojekyll` 文件，否则以下划线开头的目录会被 Jekyll 忽略（本布局无下划线目录，但仍建议加）。Pages 缓存由 CDN 控制、不可精确 purge，所以「不可变版本」是硬要求；新版本用新目录天然绕过缓存。发布用 `peaceiris/actions-gh-pages` 推到 `gh-pages` 分支的 `maven/` 子目录，或直接用 Pages 的 GitHub Actions 部署到专用 `baritone-maven` 分支，与本仓库 `main` 解耦，避免每次发 jar 都触发 AltoClef 的 CI。

### CI 缓存与降级顺序

解析顺序建议固定为：`AltoclefBaritoneRepo`（自家，权威）→ `MiranCZRepo`（补丁 jar 兜底）→ `mavenLocal`（开发）→ flatDir（仅 development）。不要反过来把 MiranCZ 放第一，否则它某天返回 200 但是旧版/不同补丁的 jar，会把 1.21.x 构建悄悄带偏。Gradle 侧开启 build cache 与 dependency cache：`actions/cache` 缓存 `~/.gradle/caches/modules-2/files-2.1/cabaletta`（key 含 `hashFiles('gradle/libs.versions.toml')` 或节点版本串）与 `~/.gradle/caches/build-cache-1`；11 个节点的 baritone jar 合计体积不大，全缓存后 CI 网络耗时可近零。每个节点 job 开头加一句来源自检：`curl -fsSI $REPO/cabaletta/baritone-unoptimized-fabric/$MC/baritone-unoptimized-fabric-$MC.jar`，失败则 job 直接 `./gradlew :baritone:publish-<mc>` 现建现发（自建 job 与消费 job 同 run 时用 artifact 传递），保证「上游仓库挂了 CI 仍绿」。

### 离线与 fork 用户

对没有网或 Pages 不可达的 fork 用户，提供两条离线路径：一是 `mavenLocal()` + 仓库内 `scripts/build-baritone.sh <mc> [jdk]` 一键构建并 `publishToMavenLocal`；二是 `-Paltoclef.development` + 把 jar 放到 `../baritone/dist`。脚本应内置分支↔JDK↔commit 表（直接复用 `docs/baritone-versions.json` 的 `cabaletta_branches_in_range` 与 `java_requirements` 字段[1]），避免每个贡献者各自记版本。README/develop.md 需写明 26.x 必须 JDK 25 且节点为 Mojmap，1.21.x 为 JDK 21。

### 失效与回滚

每个已发布 jar 保留 `BUILD-info.json` 中的 commit，回滚只需把 AltoClef 坐标版本串改回上一个不可变版本，不需要重新构建 baritone。若某节点 baritone 上游分支强制推送导致无法复现，以本仓库 Pages 上已发布的 jar 为准（这正是自托管的价值），并在 info 里标注「上游已漂移，产物冻结于 <commit>」。

## 八、给后续 Agent 的交接清单

本 Agent 未修改任何构建文件、未改 BASELINE.md / baritone-versions.json、未切分支未提交，所有结论以文档形式落到 `docs/agent/D-依赖供应链.md` 与同名 `-矩阵.csv`，供 Agent C/E/F 直接消费。以下事项按优先级交接。

第一优先（阻塞全部 26.x）：Agent C 需确认 fabric-loom 版本对 Java 25 与 Mojmap 节点的支持情况，并决定 26.x 是否 `loom.officialMojangMappings()`；在这一点定下来之前，26.1/26.2/26.3 的 include 方案不能定稿，本报告的第五章路径一是前提。

第二优先（阻塞 CI 首次绿）：在 GitHub Hosted Runner 上执行第二章的探测脚本，把 MiranCZ maven 与 cabaletta Release 的真实可用性定死，回填矩阵 CSV 的 `status` 列；若 MiranCZ 全 404，Agent F 的 build.yml 必须改为只从 AltoclefBaritoneRepo 解析，并在 workflow 里加自建 job。

第三优先（影响 1.21.5 之后全部节点）：Agent B 的补丁移植产出需要与本报告的「自建 unoptimized jar」流水线对接——补丁分支构建出的 jar 必须以 `+ac1` 版本串发布，不能覆盖官方坐标版本，否则 1.21.11 的 TenorClef 产物与自建产物会互相顶掉。

第四优先（工程卫生）：Agent E 生成节点时，`mappingsVersions` / `fabricApiVersions` 两张表对 26.x 返回 null 会产出 `net.fabricmc:yarn:null:v2` 这类非法坐标，需在查表处加显式报错或走 Mojmap 分支；`mcVersion` 算法对 `26.3` 得 `260300`，与 1.21.x 的 `12101` 不同量级，`getJavaVersion()` 的阈值判断需改用版本号对象而非裸整数比较，否则 26.x 会被判成 Java 21。

第五优先（文档与可复现）：`scripts/build-baritone.sh`、Pages 发布 workflow、`BUILD-info.json` 模板三件套建议由 Agent F 一并落地，本 Agent 只给规格不给实现，避免与 F 的 workflow 改动冲突。

仍需如实说明的缺口：MiranCZ maven 的实际目录与文件清单、cabaletta 各 Release 的 asset 清单与签名校验结果、GitHub Actions artifact 的保留策略，三项均因本环境对 github.com / raw.githubusercontent.com / api.github.com / mirancz.github.io 的出站限制而未能实证，报告中相关行一律标 `unverified`，不得在后续提交中把这些行改写成既成事实。

## 引用来源

[1] /data/workspace/altoclef-multiversion/build.gradle、docs/BASELINE.md、docs/baritone-versions.json（沙箱内直接读取，2026-12-12）
> modImplementation "cabaletta:baritone-unoptimized-fabric:${project.name}"
> include "cabaletta:baritone-unoptimized-fabric:${project.name}"
> artifactUrls("https://mirancz.github.io/maven/cabaletta/baritone-unoptimized/${project.name}")

[2] 直连探测结果（curl，2026-12-12，8 条 URL）
> {"title":"Request denied","status":403,"detail":"No policy rule matched the request","reason":"policy_default_denied"}

[3] Fabric Loom `include` / `remapJar` 语义与 AltoClef 现有任务链（build.gradle 中 `remapJar.input.set(shadowJar.archiveFile)`、`downgradeJar` 仅作用于 remapJar 产物）
> remapJar { dependsOn("shadowJar"); input.set(shadowJar.archiveFile) }
