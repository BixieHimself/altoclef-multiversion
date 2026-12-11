# Agent K：Release 资产与 maven 供应链实测记录

## 摘要

本轮用带凭据的 GitHub API 把「产物从哪来」这条链从推断压成实值，八个关键结论如下。其一，cabaletta 目标区间真实 tag 只有 10 个：v1.11.3、v1.12.0、v1.13.1（**没有 v1.13.0**，该 tag 端点 404、对照 200）、v1.14.0、v1.15.0、v1.16.0、v1.17.0、v1.18.0、v1.19.0、v1.20.0，每个都恰好 13 个 asset，且 13 个的命名模板完全一致：`baritone-api* / baritone-standalone* / baritone-unoptimized*` × `（空）/ -fabric / -forge / -neoforge` + `checksums.txt`。其二，`baritone-unoptimized-fabric-<Baritone版本>.jar`、`baritone-api-fabric-<版本>.jar`、`baritone-standalone-fabric-<版本>.jar` 在 10 个 tag 上全部存在，版本号是 Baritone 的 mod_version（1.11.3…1.20.0），**不存在按 MC 版本命名的官方 asset**（`…/v1.20.0/baritone-unoptimized-fabric-26.3.jar` 实测 404）。其三，目标 10 tag 只有 `checksums.txt`，没有 `checksums_signed.asc`（最后一次出现在 v1.11.1，2024年11月），所以 I-50 的 GPG 验签在这批产物上不适用，改为比对 API digest 与 checksums.txt。其四，MiranCZ maven 的 Pages 源仓库不是 `MiranCZ/mirancz.github.io`（该仓库 404，搜索 0 结果），而是 **`MiranCZ/maven`**（has_pages=true，fork 自 MarvionKirito/maven ← gaucho-matrero/maven）；全树 196 条、truncated=false，`baritone-unoptimized-fabric` 只到 **1.21 与 1.21.1**（1.21.1 的 jar 1,814,466 字节），1.21.3 及以上、全部 26.x **在源仓库中确实没有**（missing，不是 403）。其五，metadata 文件名是 `maven-metadata-local.xml` 而非标准 `maven-metadata.xml`，且内容陈旧：`<release>1.20.5</release>`、lastUpdated=20240621174525，固定版本坐标能解析，动态版本/`[1.21,)` 区间会错误地取到 1.20.5。其六，`MiranCZ/baritone_altoclef` 是纯补丁仓库：4 个 git-format patch + cabaletta submodule（branch=1.19.4），**无 Release、无 workflow、无 Actions artifact（total_count 均为 0），不产任何 jar**；「4 个 patch 的产物 jar」= 在 cabaletta 对应分支打完补丁后自建得到的 `baritone-unoptimized-fabric-1.13.1.jar`（1.21.4）等，建议加 `+ac1` classifier 区分。其七，cabaletta Actions artifacts 共 204 个（Artifacts/Mappings 各半），`expires_at − created_at = 89 天`，最早一批 2026年9月28日创建的将于 2026年12月27日过期，90 天保留在 API 层实证成立，不能作跨 run 长期依赖。其八，10 个节点的**官方 Baritone 基座**全部 `available`（附真名与 URL），但官方 jar 不含 AltoClef hooks，因此 AltoClef 实际依赖在 1.21.3 起的 8 个节点上实质是 `must_build`；1.21.1/1.21.4 另有 MiranCZ 补丁先例。`mirancz.github.io` 的三条 HTTP 探测与 Release asset 的 CDN 下载均 403 `policy_default_denied`，一律记 `blocked_by_policy`，不改写成「不存在」。

本轮为纯只读 + 只写自己的两个输出文件：未改 BASELINE.md、baritone-versions.json、docs/agent/ 下任何报告、J 线输出、任何构建/源码/workflow，未切分支、未 commit、未 push。

## 一、采集方法与判定纪律

所有远端事实都来自 GitHub REST API 的 JSON 字段，不从网页正文或第三方镜像推断文件名；asset 名、size、digest、browser_download_url 逐字取自 `assets[]`，没有一条是拼出来的。请求统一带 `Authorization: Bearer <token>` 与 `Accept: application/vnd.github+json`。

每批请求前、后各打一条已知存在的对照：cabaletta 批用 `/repos/cabaletta/baritone`（3 次均 200），baritone_altoclef 批用 `/repos/MiranCZ/baritone_altoclef`（前后均 200），maven 批用 `/repos/MiranCZ/maven`（前后均 200）。因此批内 404 有确定语义：`v1.13.0` tag 不存在、`MiranCZ/mirancz.github.io` 仓库不存在、`baritone-unoptimized-fabric-26.3.jar` 这个 asset 名不存在、`.github/workflows` 在 baritone_altoclef 中不存在。`MiranCZ/mirancz.github.io` 另用 `/search/repositories?q=mirancz.github.io+in:name`（200，total_count=0）与 `/users/MiranCZ/repos?per_page=100`（200，16 个仓库全枚举，其中唯一 has_pages=true 的是 `maven`）双重确认，排除「仓库改名/转移」的可能。

状态码口径沿用 Agent I 第六章并加一条本轮细化：`available` 用于「Release 元数据已实证 asset 存在」，即使字节下载在沙盒被策略拒绝，也写 `available(download=blocked_by_policy)`，不降级成 unverified——因为资产存在性由 API 证实，与能否下载是两件事。403 且 body 含 `policy_default_denied` 一律 `blocked_by_policy`；404 且对照 200 且源仓库目录树（truncated=false）无该路径才记 `missing`；200 但 Content-Type 为 text/html 或体积 < 1KB 记 `html_instead_of_artifact`；curl 6/7/28 记 `unreachable`。本轮 unoptimized 产物直连出现了 curl(6) 的伪失败（`-o` 参数位置写错导致 URL 被当成输出文件），已重发并以真实 HTTP 状态码记录，伪失败不进入证据。

checked_at 统一为 2026年12月12日（Asia/Shanghai），逐项精确时间写在 JSON 的 `evidence.checked_at`；API 返回的 UTC 时间原样保留。原始响应留在 `/data/workspace/dr:k-产物供应链/raw/`（releases_p1/p2.json、tag_*.json、cab_art.json、cab_runs.json、m_tree.json、bac_*.json 等），供主 Agent 复核。

## 二、cabaletta Release：10 个 tag 的全 asset 清单

目标区间的 Release 集合与 A/D/F 报告里的「补丁号未核实」相比有实质修正：v1.13 系列只有 **v1.13.1**（2025年8月26日发布），没有 v1.13.0；v1.11 系列在目标内是 v1.11.3（2026年9月1日补发，与 v1.12.0 同一批次重发）；v1.16.0 / v1.17.0 / v1.18.0 / v1.19.0 是 2026年8月31日同批发布，v1.20.0 于 2026年9月23日发布。这意味着 I-21 可以从「待核」直接关掉，且 A 表 3 若写了 v1.13.0 需改正。

表1：目标 10 个 tag 的 MC 声明、unoptimized-fabric asset 实名与校验值

| Tag | 发布说明声明的 MC | 发布日期(UTC) | unoptimized-fabric asset 实名 | 字节数 | GPG 签名 |
|---|---|---|---|---:|---|
| v1.11.3 | 1.21 and 1.21.1 | 2026-09-01 | baritone-unoptimized-fabric-1.11.3.jar | 5,046,582 | 无 |
| v1.12.0 | 1.21.2 and 1.21.3 | 2026-09-01 | baritone-unoptimized-fabric-1.12.0.jar | 5,046,549 | 无 |
| v1.13.1 | 1.21.4 | 2025-08-26 | baritone-unoptimized-fabric-1.13.1.jar | 1,803,593 | 无 |
| v1.14.0 | 1.21.5 | 2025-05-13 | baritone-unoptimized-fabric-1.14.0.jar | 1,808,619 | 无 |
| v1.15.0 | 1.21.6, 1.21.7 and 1.21.8 | 2025-08-26 | baritone-unoptimized-fabric-1.15.0.jar | 1,809,474 | 无 |
| v1.16.0 | 1.21.9 and 1.21.10 | 2026-08-31 | baritone-unoptimized-fabric-1.16.0.jar | 5,048,787 | 无 |
| v1.17.0 | 1.21.11 | 2026-08-31 | baritone-unoptimized-fabric-1.17.0.jar | 5,050,765 | 无 |
| v1.18.0 | 26.1 | 2026-08-31 | baritone-unoptimized-fabric-1.18.0.jar | 5,060,951 | 无 |
| v1.19.0 | 26.2 | 2026-08-31 | baritone-unoptimized-fabric-1.19.0.jar | 5,061,055 | 无 |
| v1.20.0 | 26.3 | 2026-09-23 | baritone-unoptimized-fabric-1.20.0.jar | 5,061,920 | 无 |

证据（表1 每行同源）：source = GitHub Releases API；endpoint = `/repos/cabaletta/baritone/releases/tags/<tag>`；http = 200；command = `curl -H "Authorization: Bearer …" -H "Accept: application/vnd.github+json" https://api.github.com/repos/cabaletta/baritone/releases/tags/<tag>`；checked_at = 2026年12月12日T04:40:00+08:00；control = `/repos/cabaletta/baritone` 200（批前批后各一次）。列表端点 `/repos/cabaletta/baritone/releases?per_page=100&page=1|2` 均 200，page1 返回 97 条、page2 为空，即全仓 97 个 Release，上表 10 个即目标区间全集。

### 13 个 asset 的固定模板

10 个 tag 的 asset 集合逐字同构，以 v1.20.0 为例完整列出（其余 tag 把 `1.20.0` 换成对应 mod_version 即可，无例外）：

`baritone-api-1.20.0.jar`、`baritone-api-fabric-1.20.0.jar`、`baritone-api-forge-1.20.0.jar`、`baritone-api-neoforge-1.20.0.jar`、`baritone-standalone-1.20.0.jar`、`baritone-standalone-fabric-1.20.0.jar`、`baritone-standalone-forge-1.20.0.jar`、`baritone-standalone-neoforge-1.20.0.jar`、`baritone-unoptimized-1.20.0.jar`、`baritone-unoptimized-fabric-1.20.0.jar`、`baritone-unoptimized-forge-1.20.0.jar`、`baritone-unoptimized-neoforge-1.20.0.jar`、`checksums.txt`。

委托里点名的三类都在：`baritone-unoptimized-fabric-<版本>.jar` 10/10 存在，`baritone-api-fabric-<版本>.jar` 10/10 存在，`baritone-standalone-fabric-<版本>.jar` 10/10 存在。补充两条对矩阵有用的边界：neoforge 形态的 asset 从 v1.11.1 起才有（v1.10.6 及更早只有 api/standalone/unoptimized 的 空/forge/fabric 三种），与本轮 10 个 tag 无关但说明「四 loader 齐全」是 1.11.1 之后的事实；`checksums_signed.asc` 最后一次出现在 **v1.11.1**（2024年11月20日），v1.11.2 起全部停止附带，因此 I-50 写的「GPG 公钥 44A3EA646EADAC6A 验签」在本区间无可验对象，`gpg_verified` 应记 `null（上游未附签名）` 而不是 `false`，镜像时只做 sha256 比对。

### 三个容易踩的命名陷阱

第一，asset 用 **Baritone mod_version** 命名，不用 MC 版本。J 线已确认各分支 `gradle.properties` 的 mod_version 为 1.11.3…1.20.0（不带 v），所以 MiranCZ build.gradle 里 `cabaletta:baritone-unoptimized-fabric:${project.name}`（MC 版本名）与官方 Release 资产名是两套坐标系，直接把官方 jar 按 MC 名塞进 maven 等于伪造坐标。实测反证：`GET /cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-26.3.jar` → 404 `Not Found`（对照同 tag 的 1.20.0 版元数据 200），证明按 MC 名拼 URL 必失败。

第二，v1.18.0 的发布说明写「For Minecraft 26.1」，但 J 线实读 `26.1` 分支 `gradle.properties` 为 `minecraft_version=26.1.2`。即该 asset 实际编译目标是 26.1.2，26.1.0/26.1.1 节点若单独建，需要评估协议/data version 差异，不能直接宣称精确匹配。这也是 BASELINE 待验证项 6 的产物侧印证。

第三，v1.14.0 与 v1.15.0 的 `target_commitish` 字段仍是 `1.21.5`（v1.15.0 从 1.21.5 分支打出、说明覆盖 1.21.6–1.21.8），v1.11.3/v1.12.0/v1.13.1/v1.16.0/v1.17.0/v1.18.0/v1.19.0 的 target_commitish 残留为 `1.19.4`。这个字段是 tag 创建时所在分支的历史残留，**不可**当作「该 Release 对应哪个分支」的依据；分支对应关系仍以 J 线的 head SHA + gradle.properties 为准。

下载链路实测：带 token 请求 `…/releases/download/v1.20.0/baritone-unoptimized-fabric-1.20.0.jar` 先 302 到 `release-assets.githubusercontent.com/...` 的带签名 URL，签名 URL 的 `rscd` 参数逐字为 `attachment; filename=baritone-unoptimized-fabric-1.20.0.jar`，这从服务端反向确认了 asset 真名与存在性；随后 CDN hop 返回 403 `policy_default_denied`（沙盒策略），匿名请求同样 403。故字节级 sha256 复算与 `unzip -Z1` 检查（I-51）留待 Runner，本轮只把 API 给出的 `digest` 字段落库（v1.14.0 的 digest 为 null，该字段是 GitHub 后补的，老 asset 可能为空，需以 checksums.txt 为准）。

## 三、MiranCZ maven：源仓库、真实文件与 metadata

MiranCZ maven 的真实源仓库是 `MiranCZ/maven`，不是常见的 `*.github.io` 命名。这一点直接决定 I-01 的探测写法：按 `MiranCZ/mirancz.github.io` 去读目录树只会得到 404，而 404 在这里是「仓库不存在」的有效结论（对照 200、搜索 0 结果、用户仓库全枚举仅 maven 开启 Pages），不是策略拒绝。

证据：source = GitHub Repos / Git Trees / Search / Users API；endpoints = `/repos/MiranCZ/maven`（200，description "Maven access point for our custom baritone"，default_branch=main，has_pages=true，pushed_at=2025-05-01T16:54:04Z，parent=MarvionKirito/maven，source=gaucho-matrero/maven）、`/repos/MiranCZ/maven/git/trees/main?recursive=1`（200，truncated=false，196 条）、`/repos/MiranCZ/mirancz.github.io` 及其 trees/contents（均 404）、`/search/repositories?q=mirancz.github.io+in:name`（200，total_count=0）、`/users/MiranCZ/repos?per_page=100&type=owner`（200，16 仓库）；checked_at = 2026年12月12日T04:43:00–04:45:00+08:00；control 前后各 200。

### baritone-unoptimized-fabric 目录实测内容

表2：`cabaletta/baritone-unoptimized-fabric/<mc>/` 下真实文件（全树枚举，非探测猜测）

| MC 版本目录 | jar 真名 | jar 字节 | .pom | .md5/.sha1 |
|---|---|---:|---|---|
| 1.7 | baritone-unoptimized-fabric-1.7.jar | 661,665 | 有 | 有 |
| 1.16.1 | baritone-unoptimized-fabric-1.16.1.jar | 712,173 | 有 | 无 |
| 1.16.5 | baritone-unoptimized-fabric-1.16.5.jar | 748,826 | 有 | 无 |
| 1.17.1 | baritone-unoptimized-fabric-1.17.1.jar | 709,329 | 有 | 无 |
| 1.18 | baritone-unoptimized-fabric-1.18.jar | 761,182 | 有 | 无 |
| 1.18.2 | baritone-unoptimized-fabric-1.18.2.jar | 761,166 | 有 | 无 |
| 1.19.4 | baritone-unoptimized-fabric-1.19.4.jar | 1,808,212 | 有 | 无 |
| 1.20.1 | baritone-unoptimized-fabric-1.20.1.jar | 1,808,159 | 有 | 无 |
| 1.20.2 | baritone-unoptimized-fabric-1.20.2.jar | 1,808,263 | 有 | 无 |
| 1.20.4 | baritone-unoptimized-fabric-1.20.4.jar | 1,808,348 | 有 | 无 |
| 1.20.5 | baritone-unoptimized-fabric-1.20.5.jar | 1,811,930 | 有 | 无 |
| 1.20.6 | baritone-unoptimized-fabric-1.20.6.jar | 1,811,932 | 有 | 无 |
| 1.21 | baritone-unoptimized-fabric-1.21.jar | 1,800,625 | 有 | 无 |
| 1.21.1 | baritone-unoptimized-fabric-1.21.1.jar | 1,814,466 | 有 | 无 |

证据同表2 上方的 trees 端点；1.21.1 的 pom 另经 `/repos/MiranCZ/maven/contents/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.pom`（200）逐字读取，内容为 `<groupId>cabaletta</groupId><artifactId>baritone-unoptimized-fabric</artifactId><version>1.21.1</version><description>POM was created from install:install-file</description>`，即手工 `mvn install:install-file` 产物，无传递依赖声明，与 `maven-scripts/maven-unix.sh`（已实读）里 `mvn install:install-file -DgroupId=cabaletta -DartifactId=baritone-unoptimized-fabric -Dversion=$head_version -DcreateChecksum=true` 完全对应。

对 10 个目标节点的判定很干脆：1.21.1 在源仓库中 `available_in_repo_tree`（jar+pom 齐备，URL 为 `https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar`，但 Pages 实际部署状态沙盒无法证实，见下）；1.21.3、1.21.4、1.21.5、1.21.8、1.21.10、1.21.11、26.1、26.2、26.3 **全部 missing**（对照 200 + 全树 truncated=false，目录不存在，不是被拒）。尤其 1.21.4：baritone_altoclef 有 1.21.4 分支（最后 push 2025年6月26日），但 maven 仓库最后 push 是 2025年5月1日，时间上早于该补丁分支，所以「MiranCZ dist 可取 1.21.4 补丁 jar」这条设想（I-18）在源仓库层面被否掉，1.21.4 必须自建 `baritone_altoclef@1.21.4`。

### metadata 是 maven-metadata-local.xml 且已陈旧

`cabaletta/baritone-unoptimized-fabric/maven-metadata-local.xml`（Contents API 200，base64 解码）逐字为：

```
<metadata>
  <groupId>cabaletta</groupId>
  <artifactId>baritone-unoptimized-fabric</artifactId>
  <versioning>
    <release>1.20.5</release>
    <versions><version>1.20.5</version></versions>
    <lastUpdated>20240621174525</lastUpdated>
  </versioning>
</metadata>
```

三条后果。第一，文件名是 `-local` 后缀：`install:install-file` 写本地仓库时的命名，Gradle/Maven 解析**固定版本**时不需要它（直接拼 `<artifact>-<version>.jar`），但任何动态版本（`1.21.+`、`latest.release`、版本区间）都找不到标准 `maven-metadata.xml`，会解析失败或回退；本仓 build.gradle 写的是 `${project.name}` 固定版本，所以能跑通，但 D 报告里若打算用动态版本必须放弃。第二，即便改名为标准 metadata，内容也停留在 1.20.5，与目录里实际存在的 1.21/1.21.1 不一致，动态解析会取到 1.20.5 的 jar 配到 1.21.1 节点上，是典型的「看起来能解析」的坏依赖。第三，仓库 README 自己写了更新流程最后一步是 `git diff cabaletta/baritone/maven-metadata-local.xml` 确认版本号，说明维护者知道要手改 metadata，而 1.21/1.21.1 那次提交（2025年5月1日）没改它——属于上游疏漏，我们若自建 Pages maven 必须用 `maven-publish` 生成标准 `maven-metadata.xml`，不复制这个习惯。

同树中 `baritone-api-fabric`、`baritone-standalone-fabric`、`baritone-dev`、`baritone` 四个 artifact 目录同样只到 1.20.5/1.18.2 一代，没有 1.21.x 以上的 api/standalone，说明 1.21/1.21.1 那次只塞了 unoptimized-fabric 一个 artifact；若 AltoClef 的 `include` 链将来需要 api artifact，MiranCZ 源也补不上。

### Pages 域：403 是策略拒绝，不是路径不存在

表3：mirancz.github.io 直连探测（沙盒出网代理）

| URL | HTTP | body 关键字段 | 判定 |
|---|---:|---|---|
| https://mirancz.github.io/maven/ | 403 | reason=policy_default_denied | blocked_by_policy |
| https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar | 403 | reason=policy_default_denied | blocked_by_policy |
| https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/maven-metadata.xml | 403 | reason=policy_default_denied | blocked_by_policy |
| https://mirancz.github.io/maven/cabaletta/baritone-unoptimized/1.21.1/（I-53 历史布局） | unverified | 同域策略拒绝 | blocked_by_policy（源仓库树无此目录） |

证据：source = curl（沙盒）；command = `curl -sS --max-time 20 -o body -w '%{http_code}|%{content_type}|%{size_download}' <url>`；http = 403，Content-Type application/json，body 为 `{"title":"Request denied","status":403,"detail":"No policy rule matched the request","request_id":…,"reason":"policy_default_denied","source":{"type":"policy","policy_name":"main-policy"},…}`；control = `GET /repos/MiranCZ/maven` → 200；checked_at = 2026年12月12日T04:47:00+08:00。

带 `request_id` 与 `source.type=policy` 的 JSON 不可能由 GitHub Pages 产生（Pages 对不存在路径返回 404 HTML），所以这三条只能证明「本沙盒到 Pages 域的出站被拒」，不能证明 Pages 未部署、也不能证明 jar 不可下载。源仓库树证明「文件在仓库里」，Pages 是否成功部署要由 Runner 复探 P21 定论。I-53（`baritone-unoptimized/${project.name}` 历史布局）在源仓库树中确无 `baritone-unoptimized`（无 `-fabric`）目录，可判定该写法在本仓库从来不存在，D/E 应删除该 `artifactUrls` 行；但对 Pages 域的 HTTP 结论仍只能是 blocked_by_policy。

## 四、MiranCZ/baritone_altoclef：补丁源，不是产物源

`MiranCZ/baritone_altoclef` 不发布、也不构建任何 jar，它的全部内容就是 4 个 git-format patch 加一个指向 cabaletta/baritone 的 submodule。把「4 个 patch 的产物 jar 名」理解成「仓库里存在某个固定名字的发布 jar」是错的，正确理解是「在这 4 个 patch 所针对的 cabaletta 分支上打完补丁、自建后得到的 jar 叫什么」。

证据：source = GitHub Repos / Contents / Readme / Releases / Actions API；endpoints = `/repos/MiranCZ/baritone_altoclef`（200，default_branch=1.19.4，pushed_at=2025-06-26T18:09:18Z，archived=false）、`/contents/`（200：`.gitignore`、`.gitmodules`、`README.md`、`apply_patches.bat`、`baritone`(submodule)、`patches/`）、`/readme`（200，正文仅一句 "This repository contains [AltoClef](https://github.com/MiranCZ/altoclef) patches for baritone."）、`/contents/.gitmodules`（200，`path = baritone`、`url = https://github.com/cabaletta/baritone.git`、`branch = 1.19.4`）、`/contents/.github/workflows`（404，对照 200 → 无 CI）、`/releases?per_page=100`（200，body `[]`）、`/actions/artifacts?per_page=100`（200，total_count=0）、`/actions/runs?per_page=10`（200，total_count=0）；checked_at = 2026年12月12日T04:43:00–04:44:00+08:00；control 前后 200。

表4：三个目标相关分支的 patches/ 目录实读（文件名与字节数来自 API）

| 分支 | 0001-Add-altoclef-options | 0002-AltoClef-changes | 0003-BuilderProcess-changes | 0004-Properties-changes |
|---|---:|---:|---:|---:|
| 1.21.1 | 9,419 | 29,022 | 15,441 | 1,476 |
| 1.21.4 | 9,419 | 29,012 | 15,441 | 1,476 |
| 1.20.5 | 9,419 | 29,041 | 15,441 | 1,476 |

四个文件名在三个分支上完全一致，只有 `0002-AltoClef-changes.patch` 体积随分支浮动（29,012–29,041 字节），说明跨版本差异集中在 AltoClef 主补丁，0001/0003/0004 基本逐字通用——这对 B 线 rebase 是好消息：1.21.5→1.21.11 的移植工作量主要落在 0002。补丁覆盖的 11 个分支中落在本项目 10 节点内的只有 **1.21.1 与 1.21.4**；1.21.3、1.21.5、1.21.8、1.21.10、1.21.11、26.1、26.2、26.3 都没有官方 AltoClef 补丁，必须由 B 线 rebase 或改用 TenorClef/Ostinato（后者属 B/I-11 范围，本轮未取 jar、未 javap）。

产物 jar 名的正确推导（基于 J 线已确认的 `remapJar` 无 classifier 输出 + `createDist` 收进 dist/ 的命名规则）：在 cabaletta `1.21.4` 头 `eb8894d660a4` 上 apply 这 4 个 patch 后跑 `:fabric:remapJar`，得到 `fabric/build/libs/baritone-unoptimized-fabric-1.13.1.jar`（若 0004 改了 mod_version 则随之变化，见下）；在 `1.21.1` 头 `11ea66cd11c3` 上同样操作得到 `baritone-unoptimized-fabric-1.11.3.jar`。建议自建时在 `-Pmod_version` 追加 `+ac1`（如 `1.13.1+ac1`），与官方无补丁产物区分，并在 BUILD-info.json 记 `source: self_build_patched, patch_repo: MiranCZ/baritone_altoclef, patch_ref: 1.21.4`，避免与官方同名的 jar 在 maven 里互相覆盖。

一项未核实：`0004-Properties-changes.patch` 的文本未逐行读取，它是否把 `mod_version` 改写、是否带 classifier 后缀需 B 线或 Runner 实读确认；本轮不猜。

## 五、Actions artifacts：90 天保留的实证表现

cabaletta 的 Actions artifacts 在 API 层完全可读，保留期与 GitHub 文档一致，但它的定位只能是「90 天内、同仓库内的临时中转」，不能当依赖仓库用。

证据：source = GitHub Actions Artifacts / Runs API；endpoints = `/repos/cabaletta/baritone/actions/artifacts?per_page=100`（200，total_count=204，本页返回 100 条）、`/repos/cabaletta/baritone/actions/runs?per_page=5`（200，total_count=579）；command = `curl -H "Authorization: Bearer …" -H "Accept: application/vnd.github+json" <endpoint>`；checked_at = 2026年12月12日T04:42:00+08:00；control 200。

实测数值：首页 100 条中 `Artifacts` 50 条、`Mappings` 50 条（与 J 线读到的 workflow `upload-artifact v7` 上传 `dist/` 与 `mapping/` 两个 artifact 完全对应），`expired=true` 的为 0 条；最新一条 Artifacts 创建于 2026年12月6日T17:56:55Z、expires_at 2027年3月6日T17:52:02Z；首页最旧一条创建于 2026年9月28日T00:20:17Z、expires_at 2026年12月27日T00:14:18Z（即 15 天后过期）；逐条计算 `expires_at − created_at` 全部为 **89 天**（GitHub 按 90 天计、边界取整），首页产物年龄跨度 5–74 天。总仓 204 个 artifact 意味着约 102 次带上传的 run 仍在保留期内，而 run 总数是 579——其余 run 的 artifact 已被回收，这与 90 天策略自洽。

下载侧：`GET /repos/cabaletta/baritone/actions/artifacts/1/zip` 返回 404（`Not Found`，documentation_url 指向 download-an-artifact），原因是 id=1 不是本仓 artifact id（真实 id 为 8 位数，必须从 `/actions/artifacts` 响应的 `id` 字段取），**不是**策略拒绝也**不是**「artifact 不可下载」的证据；用真实 id 的下载端点本轮未测（沙盒对 githubusercontent 域 403），标 `unverified_for_real_id`，由 F 线 probe job 在 Runner 上用 P16→P17 的动态 id 链路实测。匿名 `GET /actions/artifacts` 返回 200（列表元数据公开可读），但下载端点要求 `GITHUB_TOKEN`，这一点与 GitHub 行为一致。

对照另外两个仓库：`MarvionKirito/altoclef` 的 artifacts total_count=0（J 线实测，2024年8月最后 push，artifact 早已过期），`MiranCZ/baritone_altoclef` total_count=0 且 run 数 0（本轮实测，仓库根本没有 workflow）。三者合起来的结论是：**没有任何一个上游仓库把可长期依赖的 Baritone unoptimized jar 放在 Actions artifacts 里**，唯一可用的 Actions 产物是 cabaletta 自己最近 90 天的 CI 输出，且它与 Release asset 内容同源（Release 才是长期来源）。

对我们 F 方案的含义：baritone-build job 上传的 artifact 只用于同 run 的 collect/publish job 消费（`needs` + `actions/download-artifact`），跨 run 复用必须落到自建 Pages maven 或本仓 Release；cache key（I-47）里带 JDK 与 runner.os 是必要的，因为 artifact 本身不保留跨 run 状态。

## 六、10 节点产物来源矩阵回填

矩阵要分两层读，否则会得出错误结论。第一层是「官方 Baritone 基座 jar 有没有现成 Release asset」——10/10 都有，状态 `available`。第二层是「AltoClef 实际能直接用吗」——不能，官方 jar 不含 `baritone.altoclef.*` hooks（J 线已确认 cabaletta `src/main/java/baritone/altoclef/` 在 API 上 404），配 AltoClef 会在 `AltoClefSettings` 等类上 NoClassDefFoundError；所以除 1.21.1（MiranCZ maven 有按 MC 版本命名的补丁 jar，但是否含 hooks 未 javap、Pages 可达性未实证）与 1.21.4（有 baritone_altoclef@1.21.4 patch 可自建）外，其余 8 个节点对 AltoClef 而言实质是 `must_build`。

表5：10 目标节点产物来源矩阵（status 指官方基座；Build 列指 AltoClef 实际应走的路线）

| 节点 | Baritone | 官方 asset 真名 | 官方 status | MiranCZ maven | AltoClef 路线 | 分支 / task / JDK |
|---|---|---|---|---|---|---|
| 1.21.1 | v1.11.3 | baritone-unoptimized-fabric-1.11.3.jar | available | 1.21.1 目录存在 | 优先 baritone_altoclef@1.21.1 自建 | 1.21.1 / :fabric:remapJar / 21 |
| 1.21.3 | v1.12.0 | baritone-unoptimized-fabric-1.12.0.jar | available | missing | must_build（rebase 4 patch） | 1.21.3 / :fabric:remapJar / 21 |
| 1.21.4 | v1.13.1 | baritone-unoptimized-fabric-1.13.1.jar | available | missing | must_build（baritone_altoclef@1.21.4） | 1.21.4 / :fabric:remapJar / 21 |
| 1.21.5 | v1.14.0 | baritone-unoptimized-fabric-1.14.0.jar | available | missing | must_build | 1.21.5 / :fabric:remapJar / 21 |
| 1.21.8 | v1.15.0 | baritone-unoptimized-fabric-1.15.0.jar | available | missing | must_build | 1.21.8 / :fabric:remapJar / 21 |
| 1.21.10 | v1.16.0 | baritone-unoptimized-fabric-1.16.0.jar | available | missing | must_build | 1.21.10 / :fabric:remapJar / 21 |
| 1.21.11 | v1.17.0 | baritone-unoptimized-fabric-1.17.0.jar | available | missing | must_build（可锁 d0a86df40e88） | 1.21.11 / :fabric:remapJar？ / 21 |
| 26.1 | v1.18.0 | baritone-unoptimized-fabric-1.18.0.jar | available（实编 26.1.2） | missing | must_build | 26.1 / :fabric:remapJar 或 :fabric:jar？ / 25 zulu |
| 26.2 | v1.19.0 | baritone-unoptimized-fabric-1.19.0.jar | available | missing | must_build | 26.2 / 同上？ / 25 zulu |
| 26.3 | v1.20.0 | baritone-unoptimized-fabric-1.20.0.jar | available | missing | must_build（或评估 Ostinato 现成产物） | 26.3 / 同上？ / 25 zulu |

表中每个 asset 的完整下载 URL 为 `https://github.com/cabaletta/baritone/releases/download/<tag>/<asset>`，tag 与 asset 真名逐行一一对应（v1.11.3→1.11.3 … v1.20.0→1.20.0），10 条 URL 已全部落到 K-产物供应链.json 的 `node_matrix[].url` 与 data_产物来源矩阵.csv，脚本应直接读这两个字段，不要按 MC 版本拼。带 `？` 的 task 是 J 线留下的唯一 P0 残留：1.21.x 的 Unimined 双命名空间下 `:fabric:remapJar` 由 J 实读 `fabric/build.gradle` 确认存在；26.x 只有 `mojmap()`、无 intermediary，Unimined 是否仍注册 `remapJar` 静态读不到，必须在 Runner 上 `./gradlew :fabric:tasks --all` 二选一确认（`remapJar` 在则用它，不在则退 `:fabric:jar`），确认前 `baritone-lock.json` 的 `task` 字段保持 null。无论哪条路都**禁止**跑 `:fabric:build` 或 `:fabric:createDist`（后者 dependsOn proguard，会触发混淆全链，与 I-17「只出未混淆、不跑 ProGuard」冲突），产物从 `fabric/build/libs/` 取无 classifier 的 jar。

没有任何节点是 `blocked_by_policy`：GitHub API 层（releases / contents / trees / actions）在本轮全程 200，策略拒绝只发生在 `mirancz.github.io` 与 `release-assets.githubusercontent.com` 两个 HTTP 域，且这两处的结论都已按 blocked_by_policy 记录、没有污染矩阵状态。若 Runner 复探 P21 得到 200，1.21.1 行可从「仓库树存在、Pages 未证实」升级为 `available-from-maven`；若 Runner 得到 404，则说明 Pages 部署与源仓库不一致，1.21.1 也回落为 must_build——两种结果都不阻塞排期，因为 1.21.1 自建路线（baritone_altoclef@1.21.1 + :fabric:remapJar）已经完备。

结构化矩阵另存为 [data_产物来源矩阵.csv](/data/workspace/dr:k-产物供应链/data_产物来源矩阵.csv)，字段含 mc_node、baritone release、asset 真名、URL、status、maven 状态、build 分支、task、JDK 与 evidence 编号，可直接作为 F 线 `update-matrix-csv.py` 的输入（注意 CSV 的 status 列是复合描述，脚本取值域判定时请读 JSON 的 `node_matrix[].status` 单一值）。

## 七、F 自检脚本的精确探测 URL 与预期状态码

自检脚本的核心纪律是「每条探测都带对照、每个 404 都要有语义、403 不判失败根因」。下面 26 条按执行顺序给出，P01/P18 是对照，P12/P15/P22/P23/P26 是刻意设计的负向对照（用来证明「命名规则」与「确实没有」，防止将来有人改错拼名而自检全绿）。

表6：自检探测清单（预期状态码与断言）

| ID | URL（或端点） | 预期 | 关键断言 / 用途 |
|---|---|---:|---|
| P01 | https://api.github.com/repos/cabaletta/baritone | 200 | 全局对照；非 200 则整批降级 unverified |
| P02–P11 | /repos/cabaletta/baritone/releases/tags/v1.11.3 … v1.20.0（10 个 tag，见第二章表1） | 200 | assets[].name 含 baritone-unoptimized-fabric-<mod_version>.jar 与 checksums.txt |
| P12 | /repos/cabaletta/baritone/releases/tags/v1.13.0 | 404 | 负向对照：确认无 v1.13.0，禁止据此判 asset 缺失 |
| P13 | https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-1.20.0.jar | 200 | 跟随 302→release-assets；Content-Type octet-stream、size≈5,061,920；sha256 对 API digest |
| P14 | https://github.com/cabaletta/baritone/releases/download/v1.20.0/checksums.txt | 200 | 文本含 baritone-unoptimized-fabric-1.20.0.jar 的 sha256 |
| P15 | https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-26.3.jar | 404 | 负向对照：证明 asset 按 Baritone 版本命名 |
| P16 | /repos/cabaletta/baritone/actions/artifacts?per_page=100 | 200 | total_count>0；每条 expires_at−created_at≈90 天 |
| P17 | /repos/cabaletta/baritone/actions/artifacts/<id-from-P16>/zip | 200 | 必须带 GITHUB_TOKEN；id 动态取自 P16，禁止硬编码 |
| P18 | https://api.github.com/repos/MiranCZ/maven | 200 | Pages 源仓库对照 |
| P19 | /repos/MiranCZ/maven/git/trees/main?recursive=1 | 200 | truncated=false 且含 cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar |
| P20 | /repos/MiranCZ/maven/contents/cabaletta/baritone-unoptimized-fabric/maven-metadata-local.xml | 200 | 解析 <release>；若为 1.20.5 则禁用动态版本解析 |
| P21 | https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar | 200（Runner）/ 403（沙盒实测） | Runner 上 200 才把 1.21.1 升为 available-from-maven；403+policy_default_denied 记 blocked_by_policy |
| P22 | https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar | 404 | 源树无此目录；Runner 若 200 说明有未入库发布，转人工复核 |
| P23 | https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar | 404 | 负向对照，26.x 在 MiranCZ maven 不存在 |
| P24 | /repos/MiranCZ/baritone_altoclef/contents/patches?ref=1.21.4 | 200 | 恰 4 个 0001–0004 *.patch |
| P25 | /repos/MiranCZ/baritone_altoclef/releases | 200 | body 为 []；脚本不得等待该仓库出 Release |
| P26 | https://mirancz.github.io/maven/cabaletta/baritone-unoptimized/1.21.1/ | 404 | I-53 历史布局；403 时记 blocked_by_policy 不记 missing |

P02–P11 的 10 条完整 URL（脚本可直接展开）：`/repos/cabaletta/baritone/releases/tags/v1.11.3`、`v1.12.0`、`v1.13.1`、`v1.14.0`、`v1.15.0`、`v1.16.0`、`v1.17.0`、`v1.18.0`、`v1.19.0`、`v1.20.0`，前缀统一 `https://api.github.com`。断言里的 `<mod_version>` 取自同响应 `tag_name` 去 `v`，不要从 MC 版本推。

判定伪代码口径（与 I 第六章一致，供 F 直接落脚本）：

```
code, ctype, size, body = curl(url, headers=[auth, accept], follow_redirects=true, max_time=20)
if control_code != 200:            status = "unverified"; return
if code == 403 and "policy_default_denied" in body: status = "blocked_by_policy"
elif code == 404:                  status = "missing"   # 仅当对照 200 且源树无该路径
elif code == 200 and (ctype not in ("application/octet-stream","application/java-archive","java","application/json","application/xml","text/xml") or size < 1024):
                                   status = "html_instead_of_artifact"
elif code in (0,6,7,28):           status = "unreachable"
elif code == 200:                  status = "available"
```

两点实现提醒。其一，P13 的 302 终点是 `release-assets.githubusercontent.com`，沙盒在该 hop 拿 403 而 GitHub 端返回的是正常签名 URL，脚本必须把「302 成功 + 终点 403 policy」与「资产不存在」分开记，否则会把 10 个可用资产全判红。其二，P17 的 artifact id 会随 run 变化且 90 天后 expired=true，脚本应从 P16 响应里筛 `expired == false` 且 `name == "Artifacts"` 的最新一条取 id，不要缓存。

## 八、P0 闭环状态与遗留

表7：本 Agent 对 I 清单条目的闭环贡献

| 编号 | 事项 | 本轮状态 | 说明 |
|---|---|---|---|
| I-02 | cabaletta 各 Release 精确 tag 与 asset 清单 | 已闭环 | 10 tag × 13 asset 全量实取，v1.13.0 不存在 |
| I-21 | v1.13–v1.16、v1.18 补丁号与发布日期 | 已闭环 | v1.13.1 / v1.14.0 / v1.15.0 / v1.16.0 / v1.18.0 日期见表1 |
| I-01 | MiranCZ maven 目录与 1.21.1/1.21.4 补丁 jar | 存在性闭环，可达性 blocked | 源仓库=MiranCZ/maven；1.21.1 有、1.21.4 无；Pages 403 待 Runner |
| I-18 | 1.21.4 补丁 jar 来源定论 | 已闭环（否定远端） | maven 无 1.21.4；走 baritone_altoclef@1.21.4 自建 |
| I-52 | Actions artifact 保留期与可下载性 | 保留期闭环，真实 id 下载 unverified | 89 天实证；下载需 token + 动态 id |
| I-50 | GPG 验签 | 闭环为「不适用」 | 目标 10 tag 无 checksums_signed.asc，改 sha256 比对 |
| I-53 | baritone-unoptimized 历史布局 | 已闭环 | 源仓库树无该目录，应删 artifactUrls 行 |
| I-03 | unoptimized task 名 | 进一步收窄，未全闭环 | 自建一律 :fabric:remapJar；26.x remapJar/jar 二选一待 Runner |
| I-16 | Runner 出站（Pages/api/release-assets） | 未动（F 线） | 本轮只给出沙盒侧基线：api 全通，Pages 与 CDN 403 policy |
| I-51 | 未混淆 jar 内容核验 | 未动 | 需 Runner 下载后 unzip/javap |
| I-11/I-12 | Ostinato jar javap | 未动（B 线） | 本轮未取第三方 jar |

仍 blocked / unverified 的五项及接手方已写进 JSON 的 `still_blocked_or_unverified`：① mirancz.github.io 实际可达与 Pages 部署状态（blocked_by_policy，F 线 Runner 复探 P21）；② Release asset 与 Pages jar 的真实字节下载与 sha256 复算（blocked_by_policy，Runner）；③ 26.x `:fabric:remapJar` vs `:fabric:jar`（unverified，Runner `:fabric:tasks --all`，JDK 25 / zulu）；④ `0004-Properties-changes.patch` 是否改 mod_version 与 classifier（unverified，B 线实读 patch 文本）；⑤ 1.21.3/1.21.5/1.21.8/1.21.10/1.21.11/26.x 的 AltoClef 补丁 rebase（must_build，B 线）。

给主 Agent 的回写建议（本 Agent 不自行改共享文件）：`baritone-versions.json` 新增 `verified_facts.releases[]`（直接取 K JSON 的 `cabaletta_releases.target_tags`，含 asset 真名、size、digest、URL、MC 声明）、`verified_facts.mirancz_maven={source_repo:"MiranCZ/maven", max_mc:"1.21.1", metadata:"maven-metadata-local.xml", metadata_release:"1.20.5", coverage:{"1.21.1":"in_repo_tree","others":"missing"}}`、`verified_facts.baritone_altoclef={kind:"patch-only", jar_published:false, patched_nodes:["1.21.1","1.21.4"], patches:4}`、`verified_facts.actions_artifacts={retention_days:90, cabaletta_total:204, usable_for_cross_run:false}`；BASELINE 第 2.1 表补「官方 Release asset 按 Baritone 版本命名，v1.13 只有 v1.13.1，26.x 四 loader 齐全、无 GPG 签名」；第 4 节待验证项 4 改为「MiranCZ maven 源仓库=MiranCZ/maven，仅覆盖至 1.21.1 且 metadata 陈旧；1.21.3 起全部需自建 + 自建 Pages maven」；D 报告矩阵 CSV 的 status 列按表5 回填，凡 Pages 域未复探的行保留 `blocked_by_policy` 不写 `missing`。

## 引用来源

[1] GitHub Releases API — cabaletta/baritone Release 列表（97 条，page2 空）
> GET https://api.github.com/repos/cabaletta/baritone/releases?per_page=100&page=1 → 200
> "tag_name": "v1.13.1", "published_at": "2025-08-26T22:59:22Z", "assets": [ … "baritone-unoptimized-fabric-1.13.1.jar", "checksums.txt" ]

[2] GitHub Releases API — 逐 tag 详情（10 个 200，v1.13.0 为 404）
> GET https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.20.0 → 200
> "body": "For Minecraft 26.3. Forge is supported. Fabric is supported. NeoForge is supported."
> "name": "baritone-unoptimized-fabric-1.20.0.jar", "size": 5061920, "digest": "sha256:7836a235f37339897425ec303b5c0d7f3cf9d99dbdaa1952240b5099aafd8776"

[3] GitHub Releases API — v1.13.0 负向对照
> GET https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.13.0 → 404 {"message":"Not Found"}
> control: GET /repos/cabaletta/baritone → 200

[4] GitHub Repos / Git Trees API — MiranCZ/maven（Pages 源仓库）
> GET https://api.github.com/repos/MiranCZ/maven → 200 "description": "Maven access point for our custom baritone", "has_pages": true, "default_branch": "main"
> GET https://api.github.com/repos/MiranCZ/maven/git/trees/main?recursive=1 → 200 "truncated": false（196 条）
> "cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar", "size": 1814466

[5] GitHub Contents API — maven metadata 与 pom
> GET /repos/MiranCZ/maven/contents/cabaletta/baritone-unoptimized-fabric/maven-metadata-local.xml → 200
> <release>1.20.5</release> <versions><version>1.20.5</version></versions> <lastUpdated>20240621174525</lastUpdated>
> GET /repos/MiranCZ/maven/contents/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.pom → 200 <version>1.21.1</version>

[6] GitHub Repos / Search / Users API — 错误仓库名排除
> GET https://api.github.com/repos/MiranCZ/mirancz.github.io → 404；/git/trees/main?recursive=1 → 404；/contents/ → 404
> GET /search/repositories?q=mirancz.github.io+in:name → 200 "total_count": 0
> GET /users/MiranCZ/repos?per_page=100&type=owner → 200（16 仓库，唯一 has_pages=true 为 "maven"）

[7] curl — mirancz.github.io 直连（策略拒绝）
> GET https://mirancz.github.io/maven/ → 403
> {"title":"Request denied","status":403,"detail":"No policy rule matched the request","reason":"policy_default_denied","source":{"type":"policy","policy_name":"main-policy"}}

[8] curl — Release asset 下载链路
> GET https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-1.20.0.jar → 302 → release-assets.githubusercontent.com/...rscd=attachment%3B+filename%3Dbaritone-unoptimized-fabric-1.20.0.jar → 403 policy_default_denied
> GET …/v1.20.0/baritone-unoptimized-fabric-26.3.jar → 404 "Not Found"

[9] GitHub Actions API — cabaletta artifacts 与 runs
> GET https://api.github.com/repos/cabaletta/baritone/actions/artifacts?per_page=100 → 200 "total_count": 204
> "name": "Artifacts", "created_at": "2026-12-06T17:56:55Z", "expires_at": "2027-03-06T17:52:02Z", "expired": false
> GET /actions/runs?per_page=5 → 200 "total_count": 579

[10] GitHub API — MiranCZ/baritone_altoclef 仓库、补丁与空产物
> GET /repos/MiranCZ/baritone_altoclef → 200 "default_branch": "1.19.4", "pushed_at": "2025-06-26T18:09:18Z"
> GET /contents/patches?ref=1.21.4 → 200 ["0001-Add-altoclef-options.patch","0002-AltoClef-changes.patch","0003-BuilderProcess-changes.patch","0004-Properties-changes.patch"]
> GET /releases?per_page=100 → 200 []；/actions/artifacts → 200 "total_count": 0；/actions/runs → 200 "total_count": 0；/contents/.github/workflows → 404

[11] GitHub Contents API — baritone_altoclef 元数据文件
> GET /repos/MiranCZ/baritone_altoclef/contents/.gitmodules → 200
> [submodule "baritone"] path = baritone / url = https://github.com/cabaletta/baritone.git / branch = 1.19.4
> GET /repos/MiranCZ/baritone_altoclef/readme → 200 "This repository contains [AltoClef](https://github.com/MiranCZ/altoclef) patches for baritone."

[12] J 线输出（本轮作为输入，未改动）
> /data/workspace/altoclef-multiversion/docs/version-data/J-分支元数据.json 与 J-采集记录.md
> "unoptimized_task": {"named_task": null, "finding": "10 个分支的 fabric/build.gradle 均无 unoptimizedJar 任务；…remapJar(no classifier) -> proguard -> createDist…"}
