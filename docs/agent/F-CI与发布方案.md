# Agent F：CI 矩阵与产物发布方案（10 节点 / JDK 21+25 / 自托管 Baritone maven）

## 摘要

本方案把第 1 轮 A/C/D/E 的结论落成可采用的 CI 与发布设计，不改动仓库任何文件。核心判断有六条。

第一，build.yml 必须拆成 legacy 与 modern 两个矩阵 job：legacy 7 个节点（1.21.1、1.21.3、1.21.4、1.21.5、1.21.8、1.21.10、1.21.11）跑 setup-java 21 + `-Ptarget=legacy`，modern 3 个节点（26.1、26.2、26.3）跑 setup-java 25 + `-Ptarget=modern`；两组都用 Gradle 9.7.1 wrapper（loom 1.18 拒绝在 JDK 21 的 Gradle JVM 上运行，故 legacy 组也用 9.7.1，只是 JVM 为 21），`fail-fast: false`，concurrency 按 ref 分组且 PR 上取消旧 run、release run 不取消。

第二，产物路径分两套：1.21.x 取 `versions/<mc>/build/libs/altoclef-<mc>-<mod_version>.jar`（remapJar→replaceJar 链末端），26.x 非 remap loom 没有 remapJar，取 `versions/<mc>/build/libs/altoclef-<mc>-<mod_version>.jar` 的 `jar` 任务产物且不带 `-all`/`-sources` 后缀，收集脚本按“排除 sources/dev/transformed”白名单筛选而非取第一个 jar。

第三，依赖来源自检在 Runner 上做三级 HEAD 探测（自家 Pages maven → MiranCZ → 官方 Release asset），以 HTTP 状态码区分 200/404/403：403 且响应体含 `policy_default_denied` 记为 `blocked` 而非 `missing`，404 记为 `missing`，只有 200 且 Content-Length>0 才算 `available`，结果写成 JSON 上传 artifact 并回写矩阵 CSV 的 status 列。

第四，7 个“必须自建”节点由独立 `baritone-build` job 按分支锁 commit 构建 unoptimized jar（只跑 jar task、跳过 ProGuard），以不可变版本串（补丁构建 `+ac1`）发布到 `gh-pages` 分支的 `maven/` 目录，附 `.pom`、每版本与根 `maven-metadata.xml`、`SHA256SUMS`、`BUILD-info.json`；同 run 内用 artifact 传给构建 job，避免等 CDN。

第五，release 由 `workflow_dispatch`（填 tag 与 altoclefVersion）或推 tag 触发，10 个节点 asset 统一命名 `altoclef-<mc>-<ver>.jar` 并附汇总 `SHA256SUMS` 与 `SOURCES-info.json`；所有依赖来源状态写进 release body 的“已核实/待实测”两段，unverified 行不得改写成既成事实。

第六，javadoc-publish.yml 目前对 10 节点工程是坏的（`./gradlew javadoc` 在根项目无 java 插件、setup-java 17、`actions/checkout@v2`），必须改为 `-Ptarget=legacy :1.21.4:javadoc` + JDK 21 + checkout@v4，并与 Pages maven 分分支避免互相 CLEAN。

## 一、现状工作流与改造边界

现有两条 workflow 都停留在“单 JDK、单 loom、4 个验证节点”的时代，改造必须整体替换 build.yml 而不是打补丁。`.github/workflows/build.yml`（已核实，逐字读取）触发于 `push: branches:[main]` 与 `workflow_dispatch`，concurrency 为 `build-${{ github.ref }}` 且 `cancel-in-progress: true`，单 job 单 JDK 21，矩阵 `["1.21.1","1.20.6","1.18.2","1.16.5"]`，执行 `./gradlew ":<version>:build" --no-daemon --stacktrace`，再用 `find versions/<v>/build/libs -name '*.jar' -exec cp` 收进 `out/` 上传为 `altoclef-<version>` artifact。这与目标 10 节点（A/E 收敛后的集合）在节点集、JDK、loom、产物命名四个维度都不重合。

javadoc-publish.yml 的问题更隐蔽：它跑 `./gradlew javadoc`，而根项目 `root.gradle.kts` 只应用 preprocess 插件、java 插件在子项目上，根上不存在 `javadoc` task；即便存在，setup-java 给的是 JDK 17，低于 `options.release = 21`；checkout@v2 与 setup-java@v2 已是停止维护的主版本；`JamesIves/github-pages-deploy-action@4.1.8` 带 `CLEAN: true` 推到 `javadoc` 分支。它目前是手动触发，不会阻塞主 CI，但在 10 节点改造后必然红灯，属于“必须改但不阻塞第一阶段”的项。

本方案的改造边界严格限定在 `.github/workflows/` 与新增 `scripts/ci/` 脚本（设计稿，不落地），不触碰 `build.gradle`、`root.gradle.kts`、`settings.gradle.kts`、`docs/BASELINE.md`、`docs/baritone-versions.json` 及其他 Agent 报告。所有需要构建文件配合的开关（`-Ptarget`、`-Pbaritone.repo`、26.x 的 `jar` 任务末端产物）都以“接口约定”形式写给 C/E/D 的落地方，并在第八章列为验收项。

表1：现有 workflow 与目标状态的差距

| 维度 | 现状 | 目标 |
|---|---|---|
| 节点 | 1.21.1/1.20.6/1.18.2/1.16.5 | 10 节点（legacy 7 + modern 3） |
| JDK | 单一 21 | legacy 21 / modern 25 |
| Gradle | wrapper 8.8 | wrapper 9.7.1（loom 1.18） |
| 配置隔离 | 无 | `-Ptarget=legacy|modern` |
| Baritone 来源 | MiranCZ 单一仓库 | 自检 + 自建 Pages maven 兜底 |
| 产物名 | altoclef-<mc>.jar | altoclef-<mc>-<ver>.jar |
| 发布 | 仅 Actions artifact | artifact + GitHub Release + Pages maven |

一个必须写清的前提：legacy 组“JDK 21 跑 Gradle”与 C 报告“统一 loom 1.18 + Gradle 9.7.1 + Gradle JVM 25”存在张力。Loom 1.18 拒绝在 JDK 21 的 Gradle JVM 上运行（即使只构建 1.21.1），所以若最终采用 loom 1.18 统一路线，legacy 组的 **Gradle JVM 也必须是 25**，JDK 21 只作为 `JavaCompile` 的 toolchain（`options.release = 21`）。本方案因此把两种形态都写进 YAML：默认 `gradle-java: '25'` + legacy 子项目 `toolchain 21`（推荐，与 C 的统一路线一致），并保留 `gradle-java: '21'` 的保守分支（仅当 legacy 子项目仍用 loom 1.7/1.17-remap 时可用）。委托中“legacy 用 JDK 21”按“编译目标/运行时 Java 为 21”理解，Gradle 自身 JVM 取 25 是满足 loom 硬约束的必要条件；这一点在第九章列为需主 agent 确认的裁决项。

## 二、双组矩阵设计

矩阵按 JDK 与 loom 变体分组，而不是按 MC 版本平铺，这样配置期隔离、缓存 key、runner 用量三者都能对齐。E 的 settings 草案已提供 `-Ptarget=legacy|modern|all` 裁剪 include 列表的接口，CI 直接消费它；legacy 作业**必须**带 `-Ptarget=legacy`，否则 Gradle 配置阶段会加载 26.x 子项目与非 remap loom 插件，在 JDK 21（或即使 JDK 25 但混用 remap 配置）下直接崩在配置期，连 1.21.1 都编不过。

legacy 组 7 个节点全部是 `fabric-loom-remap` 变体：1.21.1/1.21.3/1.21.4/1.21.5/1.21.8/1.21.10 为 yarn，1.21.11 为 mojmap（C/E 一致）。modern 组 3 个节点是 `net.fabricmc.fabric-loom` 非 remap 变体，无 mappings 依赖、无 remapJar、`implementation + include`、release 25。两组都不再包含 ≤1.20.6 的老节点（E 已裁决退场）；若需要临时回归老节点，用 `workflow_dispatch` 的 `legacy_extra` 输入追加，且不进 release。

表2：CI 矩阵分组参数

| 组 | 节点 | Gradle JVM | 编译 release | wrapper | Gradle 参数 |
|---|---|---|---|---|---|
| legacy | 1.21.1、1.21.3、1.21.4 | 25（toolchain 21） | 21 | 9.7.1 | `-Ptarget=legacy` |
| legacy | 1.21.5、1.21.8、1.21.10、1.21.11 | 25（toolchain 21） | 21 | 9.7.1 | `-Ptarget=legacy` |
| modern | 26.1、26.2、26.3 | 25 | 25 | 9.7.1 | `-Ptarget=modern` |

`setup-java@v4` 在两组都装 Temurin 25 作为 Gradle JVM，legacy 组额外装 Temurin 21 并通过 `org.gradle.java.installations.paths` 或 toolchain 自动发现交给 `JavaCompile`；若 C/E 最终选择“legacy 子项目 Gradle JVM 就是 21”的保守路线，把 legacy 组的 `java-version` 改回 `'21'` 即可，YAML 里已用 `matrix.gradle-java` 参数化，不必改结构。`distribution: temurin` 是硬性要求：26.x 的 ProGuard/jmods 与 Java 25 class major 69 需要完整 JDK（含 `jmods/`），不能用 jlink 精简镜像或 JRE。

并发与失败策略：`strategy.fail-fast: false` 让 10 个节点全部跑完再汇总，避免一个节点红掉掩盖其余 9 个的真实状态；`max-parallel` 不设（GitHub 默认按 runner 配额），但 26.x 三个 job 建议 `runs-on: ubuntu-24.04` 固定镜像，避免 ubuntu-latest 漂移导致 JDK 25 支持参差。concurrency 组用 `ci-${{ github.workflow }}-${{ github.ref }}`，PR 与 push 设 `cancel-in-progress: true`（省配额），带 `release` 输入的 `workflow_dispatch` 与 tag 触发设 `cancel-in-progress: false`（发布 run 不可被中途取消，否则会出现“部分 asset 已上传”的半截 release）。GitHub Actions 的 concurrency 是 run 级而非 job 级，所以 release job 与 build job 同属一个 run，不会被自己的并发组取消。

缓存分三层：① `actions/setup-java` 的 `cache: gradle` 缓存 Gradle 依赖；② 显式 `actions/cache@v4` 缓存 `~/.gradle/caches/build-cache-1`，key 含 `hashFiles('**/*.gradle*','gradle/wrapper/gradle-wrapper.properties')` 与矩阵 group，restore-keys 按 group 回退；③ Baritone jar 缓存 `~/.gradle/caches/modules-2/files-2.1/cabaletta`，key 含节点名与 `BUILD-info.json` 里的 commit 短串，保证上游分支强推后 key 变化、不会复用旧字节。legacy 与 modern 的 cache key 必须带 group 后缀，否则 JDK 21/25 下同一份 build cache 会互相污染（class 文件版本不同）。

### build.yml 完整草案

以下为拟替换 `.github/workflows/build.yml` 的全文（本 Agent 未写入仓库）。`probe`/`baritone-build`/`release` 三个 job 的实现要点在第三至五章给出。

```yaml
name: build

on:
  push:
    branches: [main]
    tags: ['v*']
  pull_request:
    branches: [main]
  workflow_dispatch:
    inputs:
      target:
        description: 'legacy | modern | all'
        required: false
        default: all
      release:
        description: '发布 Release（填 tag，如 v0.19-mv1）'
        required: false
        default: ''
      altoclef_version:
        description: '产物版本串，如 0.19；留空取 gradle.properties'
        required: false
        default: ''
      baritone_mode:
        description: 'auto | force-build（强制同 run 自建 baritone）'
        required: false
        default: auto

permissions:
  contents: read

concurrency:
  group: ci-${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: ${{ inputs.release == '' && github.event_name != 'push' || startsWith(github.ref, 'refs/tags/') == false && github.event_name == 'push' }}

env:
  GRADLE_OPTS: '-Dorg.gradle.jvmargs=-Xmx6g -Dorg.gradle.daemon=false'
  BARITONE_GROUP: cabaletta
  BARITONE_ARTIFACT: baritone-unoptimized-fabric
  PAGES_MAVEN: https://BixieHimself.github.io/altoclef-multiversion/maven/

jobs:
  # ---------- 0. 依赖来源自检（Runner 实测，回填 D 矩阵） ----------
  probe:
    runs-on: ubuntu-24.04
    outputs:
      result: ${{ steps.probe.outputs.result }}
    steps:
      - uses: actions/checkout@v4
      - name: Probe baritone sources on runner
        id: probe
        run: bash scripts/ci/probe-baritone.sh --json probe.json --csv docs/agent/D-依赖供应链-矩阵.csv
      - uses: actions/upload-artifact@v4
        with:
          name: baritone-probe
          path: probe.json
          retention-days: 30

  # ---------- 1. 自建 Baritone（仅 missing/blocked 的节点，同 run 供下游消费） ----------
  baritone-build:
    needs: probe
    if: needs.probe.outputs.result != '{}'
    runs-on: ubuntu-24.04
    strategy:
      fail-fast: false
      matrix:
        include:
          - mc: 1.21.1
            branch: 1.21.1
            jdk: '21'
            group: legacy
          - mc: 1.21.3
            branch: 1.21.3
            jdk: '21'
            group: legacy
          - mc: 1.21.4
            branch: baritone-patch/1.21.4
            jdk: '21'
            group: legacy
            ac: '+ac1'
          - mc: 1.21.5
            branch: 1.21.5
            jdk: '21'
            group: legacy
          - mc: 1.21.8
            branch: 1.21.8
            jdk: '21'
            group: legacy
          - mc: 1.21.10
            branch: 1.21.10
            jdk: '21'
            group: legacy
          - mc: 1.21.11
            branch: 1.21.11
            jdk: '21'
            group: legacy
            commit: 23723891
          - mc: 26.1
            branch: 26.1
            jdk: '25'
            group: modern
          - mc: 26.2
            branch: 26.2
            jdk: '25'
            group: modern
          - mc: 26.3
            branch: 26.3
            jdk: '25'
            group: modern
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: ${{ matrix.jdk }}
      - name: Build unoptimized jar (no ProGuard)
        run: |
          bash scripts/ci/build-baritone.sh \
            --mc ${{ matrix.mc }} --branch ${{ matrix.branch }} \
            ${{ matrix.commit && format('--commit {0}', matrix.commit) || '' }} \
            --jdk ${{ matrix.jdk }} --suffix "${{ matrix.ac }}" \
            --out staging
      - name: Generate maven layout + metadata + checksums + BUILD-info
        run: bash scripts/ci/pack-maven.sh --mc ${{ matrix.mc }} --suffix "${{ matrix.ac }}" --src staging --repo repo
      - uses: actions/upload-artifact@v4
        with:
          name: baritone-maven-${{ matrix.mc }}
          path: repo/
          retention-days: 7
      - name: Publish to gh-pages/maven (immutable only)
        if: inputs.release != '' || github.event_name == 'push'
        env:
          GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        run: bash scripts/ci/publish-pages.sh --src repo --branch gh-pages --target maven

  # ---------- 2. legacy：JDK 21 目标，7 节点 ----------
  build-legacy:
    needs: [probe, baritone-build]
    if: always() && (needs.baritone-build.result == 'success' || needs.baritone-build.result == 'skipped')
    runs-on: ubuntu-24.04
    strategy:
      fail-fast: false
      matrix:
        mc: ['1.21.1', '1.21.3', '1.21.4', '1.21.5', '1.21.8', '1.21.10', '1.21.11']
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: ['25', '21']      # 首个为 Gradle JVM；保守路线改为 ['21']
          cache: gradle
      - uses: actions/download-artifact@v4
        continue-on-error: true
        with:
          name: baritone-maven-${{ matrix.mc }}
          path: local-maven
      - name: Use same-run baritone if present
        if: hashFiles('local-maven/**/*.jar') != ''
        run: echo "BARITONE_REPO_OPT=-Pbaritone.repo=local -Pbaritone.localDir=$PWD/local-maven" >> "$GITHUB_ENV"
      - uses: actions/cache@v4
        with:
          path: ~/.gradle/caches/build-cache-1
          key: gradle-lg-${{ matrix.mc }}-${{ hashFiles('**/*.gradle*','gradle/wrapper/gradle-wrapper.properties') }}
          restore-keys: gradle-lg-${{ matrix.mc }}-
      - name: Build ${{ matrix.mc }}
        run: ./gradlew ":${{ matrix.mc }}:build" -Ptarget=legacy --no-daemon --stacktrace $BARITONE_REPO_OPT
      - name: Collect + rename jar
        run: bash scripts/ci/collect-jar.sh --mc ${{ matrix.mc }} --version "${{ inputs.altoclef_version }}" --out out
      - uses: actions/upload-artifact@v4
        with:
          name: altoclef-${{ matrix.mc }}
          path: out/*
          if-no-files-found: error
          retention-days: 14

  # ---------- 3. modern：JDK 25 非 remap，3 节点 ----------
  build-modern:
    needs: [probe, baritone-build]
    if: always() && (needs.baritone-build.result == 'success' || needs.baritone-build.result == 'skipped')
    runs-on: ubuntu-24.04
    strategy:
      fail-fast: false
      matrix:
        mc: ['26.1', '26.2', '26.3']
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '25'
          cache: gradle
      - uses: actions/download-artifact@v4
        continue-on-error: true
        with:
          name: baritone-maven-${{ matrix.mc }}
          path: local-maven
      - name: Use same-run baritone if present
        if: hashFiles('local-maven/**/*.jar') != ''
        run: echo "BARITONE_REPO_OPT=-Pbaritone.repo=local -Pbaritone.localDir=$PWD/local-maven" >> "$GITHUB_ENV"
      - uses: actions/cache@v4
        with:
          path: ~/.gradle/caches/build-cache-1
          key: gradle-md-${{ matrix.mc }}-${{ hashFiles('**/*.gradle*','gradle/wrapper/gradle-wrapper.properties') }}
          restore-keys: gradle-md-${{ matrix.mc }}-
      - name: Build ${{ matrix.mc }} (non-remap loom, task jar)
        run: ./gradlew ":${{ matrix.mc }}:build" -Ptarget=modern --no-daemon --stacktrace $BARITONE_REPO_OPT
      - name: Collect + rename jar
        run: bash scripts/ci/collect-jar.sh --mc ${{ matrix.mc }} --version "${{ inputs.altoclef_version }}" --out out --non-remap
      - uses: actions/upload-artifact@v4
        with:
          name: altoclef-${{ matrix.mc }}
          path: out/*
          if-no-files-found: error
          retention-days: 14

  # ---------- 4. 汇总门禁：10 节点全绿才允许 release ----------
  gate:
    needs: [build-legacy, build-modern]
    if: always()
    runs-on: ubuntu-24.04
    steps:
      - name: Fail if any node failed
        run: |
          test "${{ needs.build-legacy.result }}" = "success" || { echo "legacy failed"; exit 1; }
          test "${{ needs.build-modern.result }}" = "success" || { echo "modern failed"; exit 1; }

  # ---------- 5. Release：10 个 asset + 汇总校验和 ----------
  release:
    needs: [gate, probe]
    if: success() && (inputs.release != '' || startsWith(github.ref, 'refs/tags/v'))
    runs-on: ubuntu-24.04
    permissions:
      contents: write
    steps:
      - uses: actions/checkout@v4
      - uses: actions/download-artifact@v4
        with:
          pattern: altoclef-*
          path: dist
          merge-multiple: true
      - uses: actions/download-artifact@v4
        with:
          name: baritone-probe
          path: probe
      - name: Stage release assets + checksums + provenance body
        run: bash scripts/ci/stage-release.sh --dist dist --probe probe/probe.json --tag "${{ inputs.release || github.ref_name }}" --out release
      - name: Create / update GitHub Release
        env:
          GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        run: |
          gh release view "${{ inputs.release || github.ref_name }}" >/dev/null 2>&1 \
            && gh release upload "${{ inputs.release || github.ref_name }}" release/* --clobber \
            || gh release create "${{ inputs.release || github.ref_name }}" release/* \
                 --title "AltoClef ${{ inputs.release || github.ref_name }}" --notes-file release/RELEASE_BODY.md
```

YAML 里两处需要说明。`cancel-in-progress` 用表达式而非布尔常量：tag 触发与带 `release` 输入的手动触发求值为 `false`，其余为 `true`；若目标 GitHub Enterprise 版本对 concurrency 的表达式支持有疑虑，可简化为 `cancel-in-progress: true` 并改为“release 走独立 workflow 文件 `release.yml`”，这是更稳的拆分，代价是多一个文件。`needs.baritone-build.result == 'skipped'` 的放行是必要的：当 probe 判定 10 个节点全部 `available` 时 baritone-build 整个 job 被跳过，构建 job 仍须运行。

`actions/upload-artifact@v4` 不允许同名 artifact 被多个矩阵 leg 重复写入，所以每个节点用 `altoclef-<mc>` 独立命名，release 阶段用 `download-artifact` 的 `pattern: altoclef-*` + `merge-multiple: true` 合成一个目录；旧版 v3 的“同名追加”行为在 v4 已移除，这是从单矩阵迁到双矩阵最容易踩的兼容点。artifact 保留期构建产物 14 天、probe 30 天，足够 release job 与事后排查使用，长期可复现性由 Pages maven 与 Release asset 承担，不依赖 Actions artifact。

## 三、每版本构建命令与产物收集

构建命令统一形态是 `./gradlew ":<mc>:build" -Ptarget=<group> --no-daemon --stacktrace`，差异只在 `-Ptarget`、Gradle JVM 与产物任务末端；不要在 CI 里直接调 `shadowJar`/`remapJar`，`build` 已经把 `replaceJar`（legacy）或 `jar`（modern）挂进依赖图，绕开会漏掉 downgrade 与资源处理。

legacy 七个节点走现有链 `shadowJar → remapJar → downgradeJar → replaceJar`，末端文件名由 `archivesBaseName=altoclef`、`version="${project.name}-${project.mod_version}"` 决定，即 `versions/<mc>/build/libs/altoclef-<mc>-<mod_version>.jar`；`replaceJar` 在 `getJavaVersion()==targetCompatibility`（1.21.x 均为 21）时短路，不产生 `-downgraded.jar` 残留，但 collectors 仍要防御性排除 `*-downgraded.jar`。1.21.11 是 mojmap 节点，loom-remap 仍产出 remapJar，路径不变，唯一差别是 remap 源命名空间为 official。

modern 三个节点是本章最关键的路径差异：`net.fabricmc.fabric-loom` 非 remap 变体**没有 `remapJar`、没有 `remapSourcesJar`、没有 `downgradeJar`**（E 第五章已点名 `remapSourcesJar` 在 publishing 块里的 `builtBy remapSourcesJar` 会配置期报错，需改 `builtBy classes`），产物直接是 `jar` 任务输出的 `versions/<mc>/build/libs/altoclef-<mc>-<mod_version>.jar`，不会有 `-dev`、`-all` 或 intermediary 后缀，也不需要 jvmdg 降级（class major 69 与运行时 Java 25 一致）。若 26.x 的 `build` 因 jvmdg 插件在 JDK 25 加载失败而红，退路是 CI 对 modern 组改调 `":${{ matrix.mc }}:jar"` 并在构建文件里把 jvmdg 的 apply 放进 `if (!unobfuscated)`；这条退路只影响 modern 组，legacy 不受牵连。

表3：各节点构建命令与产物路径

| 节点 | 命令后缀 | 末端任务 | 产物路径（相对仓库根） |
|---|---|---|---|
| 1.21.1 / 1.21.3 / 1.21.4 | `-Ptarget=legacy` | replaceJar | versions/<mc>/build/libs/altoclef-<mc>-<ver>.jar |
| 1.21.5 / 1.21.8 / 1.21.10 | `-Ptarget=legacy` | replaceJar | versions/<mc>/build/libs/altoclef-<mc>-<ver>.jar |
| 1.21.11 | `-Ptarget=legacy` | replaceJar（mojmap 源） | versions/1.21.11/build/libs/altoclef-1.21.11-<ver>.jar |
| 26.1 / 26.2 / 26.3 | `-Ptarget=modern` | jar（无 remap） | versions/<mc>/build/libs/altoclef-<mc>-<ver>.jar |

collect-jar.sh 的要点是“白名单筛选 + 重命名 + 校验”，而不是沿用现有 `find ... -name '*.jar' -exec cp`（它会把 sources.jar、dev jar、downgraded jar 一起拷进 out，导致 artifact 里出现多个候选、release 阶段选错）。脚本逻辑：

```bash
#!/usr/bin/env bash
# scripts/ci/collect-jar.sh —— 收集单个节点的最终 mod jar 并改名
set -euo pipefail
mc=""; ver=""; out="out"; non_remap=0
while [ $# -gt 0 ]; do
  case "$1" in
    --mc) mc="$2"; shift 2;; --version) ver="$2"; shift 2;;
    --out) out="$2"; shift 2;; --non-remap) non_remap=1; shift;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
libdir="versions/$mc/build/libs"
[ -d "$libdir" ] || { echo "no libs dir: $libdir" >&2; exit 1; }
# 只认 altoclef-<mc>-*.jar，排除 sources / dev / downgraded / transformed / javadoc
mapfile -t candidates < <(find "$libdir" -maxdepth 1 -type f -name "altoclef-${mc}-*.jar" \
  ! -name '*sources*' ! -name '*dev*' ! -name '*downgraded*' \
  ! -name '*transformed*' ! -name '*javadoc*' | sort)
[ "${#candidates[@]}" -eq 1 ] || { echo "expected 1 final jar, got ${#candidates[@]}: ${candidates[*]:-none}" >&2; exit 1; }
src="${candidates[0]}"
[ "$non_remap" -eq 1 ] && { unzip -l "$src" | grep -q 'fabric.mod.json' || { echo "not a mod jar" >&2; exit 1; }; }
if [ -z "$ver" ]; then
  ver="$(grep -E '^mod_version=' gradle.properties | cut -d= -f2)"
fi
mkdir -p "$out"
dst="$out/altoclef-${mc}-${ver}.jar"
cp "$src" "$dst"
sha256sum "$dst" | tee "$dst.sha256"
# 产物自检：jar 可打开、含 fabric.mod.json、class major 符合节点
unzip -tq "$dst" >/dev/null
unzip -p "$dst" fabric.mod.json | grep -q "\"$mc\"" || echo "WARN: fabric.mod.json 未显式含 $mc，人工复核" >&2
major="$(unzip -p "$dst" adris/altoclef/AltoClef.class 2>/dev/null | od -An -tu1 -j6 -N2 | awk '{print $1*256+$2}' || true)"
expect=65; [ "$non_remap" -eq 1 ] && expect=69
[ -n "$major" ] && [ "$major" != "$expect" ] && { echo "class major $major != $expect" >&2; exit 1; } || true
echo "collected: $dst"
```

`fabric.mod.json` 的 `depends.minecraft` 在 26.x 由 E/G 改为 `"~26.3"` 一类写法，grep 命中与否只作警告不作硬失败，避免误杀；class major 检查取主类前 8 字节的 `major_version`（偏移 6，2 字节大端），legacy 期望 65（Java 21）、modern 期望 69（Java 25），这是 D 第四章“防 JDK 选错”的 CI 落地形态。若主类路径在重构后变化，改为遍历 jar 内任意一个 `.class` 读取即可。

产物命名统一 `altoclef-<mc>-<ver>.jar`，`<ver>` 取 `gradle.properties` 的 `mod_version`（当前 `0.19`），与仓库既有发布惯例一致；`<mc>` 用节点名原串（`1.21.10` 不被误写成 `1.21.1`），这一点在脚本里靠 `--mc` 显式传入而非从文件名反解，避免 `1.21.1` 前缀匹配吃掉 `1.21.10`。Actions artifact 名仍用 `altoclef-<mc>`（不含 ver），便于 `pattern` 下载与跨版本比对。

## 四、依赖来源自检脚本

自检的目标不是“让 CI 更聪明”，而是把 D 报告里 11 行 `unverified_403` 在 GitHub Runner 上一次性定死，并让构建 job 根据实测结果自动选择“远端解析”或“同 run 自建”，从而不把沙盒的 403 结论带进构建文件。脚本在独立 `probe` job 运行（无 JDK 开销，约 10 秒），输出 `probe.json` 上传 artifact，同时**只在 main 分支 push 时**回写 `docs/agent/D-依赖供应链-矩阵.csv` 的 status 列并开 PR（PR 分支上只读不写，避免 CI 改 CI 输入造成环）。

三级来源与判定规则如下表。关键是 403 与 404 必须分开：403 只说明“这个 Runner 到这个域被拒”，不能推出 artifact 不存在；404 才是“路径上确实没有这个对象”（前提是该域根路径可达且返回非 403）。

表4：自检状态码判定表

| HTTP | 响应特征 | 判定 status | 构建动作 |
|---:|---|---|---|
| 200 | Content-Length > 0 且 Content-Type 非 text/html | `available` | 远端解析，不自建 |
| 200 | Content-Type 为 text/html 或长度 < 1KB | `html_instead_of_artifact` | 视为不可用，自建 |
| 404 | 域根可达（根路径非 403） | `missing` | 自建 |
| 403 | body 含 `policy_default_denied` | `blocked_by_policy` | 自建，且标注“非不存在” |
| 403 | body 为 HTML / Pages 访问控制页 | `access_controlled` | 自建，不可作公开源 |
| 000 / 超时 | curl exit 6/7/28 | `unreachable` | 自建，标注网络故障 |
| 301/302 | 跟随重定向后按上表重判 | 同最终状态 | 记录最终 URL |

候选 URL 按“自家 → MiranCZ → 官方 Release”顺序生成，全部由坐标公式推导，不硬编码任何未经实测的 asset 名：

- 自家 Pages maven：`$PAGES_MAVEN/cabaletta/baritone-unoptimized-fabric/<mc>/baritone-unoptimized-fabric-<mc>.jar`，以及带 `+ac1` 的补丁版本目录（URL 中 `+` 需百分号编码为 `%2B`，Gradle 与 curl 都吃编码形式，脚本统一输出编码 URL 与原始版本串两个字段）。
- MiranCZ：`https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/<mc>/baritone-unoptimized-fabric-<mc>.jar` 与 `<mc>/maven-metadata.xml`；额外探测历史布局 `cabaletta/baritone-unoptimized/<mc>/baritone-unoptimized-fabric-<mc>.jar`（对应 build.gradle 里那条可疑 `artifactUrls`，D 第一章已判定其很可能错误）。
- 官方 Release：不猜 asset 名，先用 GitHub API `GET /repos/cabaletta/baritone/releases/tags/v<baritoneVersion>` 取 `assets[].name`，在返回列表里筛选 `baritone-unoptimized-fabric-*.jar`；API 不可达时记 `release_api_unreachable`，**不得**按 A 报告的推定名（如 `baritone-unoptimized-fabric-1.20.0.jar`）直接拼 URL 当既成事实。A 已核实 v1.20.0 的 15 个 asset 中含 `baritone-unoptimized-fabric-1.20.0.jar`，但其余版本的补丁号未核实，脚本只对 API 实际返回的名字发 HEAD。

```bash
#!/usr/bin/env bash
# scripts/ci/probe-baritone.sh —— 在 Runner 上实测 baritone 来源，输出 JSON + 回写 CSV
set -uo pipefail
json="${JSON:-probe.json}"; csv="${CSV:-docs/agent/D-依赖供应链-矩阵.csv}"
declare -A BRANCH=( [1.21.1]=1.21.1 [1.21.3]=1.21.3 [1.21.4]=1.21.4 [1.21.5]=1.21.5 \
  [1.21.8]=1.21.8 [1.21.10]=1.21.10 [1.21.11]=1.21.11 [26.1]=26.1 [26.2]=26.2 [26.3]=26.3 )
declare -A RELTAG=( [1.21.1]=v1.11.3 [1.21.3]=v1.12.0 [1.21.4]=v1.13.1 [1.21.8]=v1.15.0 \
  [1.21.11]=v1.17.0 [26.2]=v1.19.0 [26.3]=v1.20.0 )   # 未核实的补丁号留空，由 API 反查
MIRRANCZ=https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric
PAGES=${PAGES_MAVEN:-https://BixieHimself.github.io/altoclef-multiversion/maven/}/cabaletta/baritone-unoptimized-fabric

probe_url() {  # $1=url -> "code|ctype|size|body_snippet"
  local url="$1" out code ctype size body
  out="$(mktemp)"
  code="$(curl -sSL --max-time 20 -o "$out" -w '%{http_code}|%{content_type}|%{size_download}' "$url" 2>/dev/null)"
  body="$(head -c 300 "$out" | tr -d '\n')"; rm -f "$out"
  [ -z "$code" ] && code="000||0"
  printf '%s|%s\n' "$code" "$body"
}
classify() {  # $1=code $2=ctype $3=size $4=body
  local c="$1" t="$2" s="$3" b="$4"
  case "$c" in
    200) case "$t" in *html*) echo html_instead_of_artifact;; *) [ "${s:-0}" -gt 1024 ] && echo available || echo html_instead_of_artifact;; esac ;;
    404) echo missing ;;
    403) case "$b" in *policy_default_denied*) echo blocked_by_policy;; *html*|*HTML*|*Access*) echo access_controlled;; *) echo access_controlled;; esac ;;
    000) echo unreachable ;;
    *) echo "http_$c" ;;
  esac
}
root_state="$(probe_url https://mirancz.github.io/maven/ | cut -d'|' -f1)"
root_ok=0; [ "${root_state%%|*}" != 403 ] && root_ok=1

printf '[' > "$json"; first=1
for mc in 1.21.1 1.21.3 1.21.4 1.21.5 1.21.8 1.21.10 1.21.11 26.1 26.2 26.3; do
  jar="baritone-unoptimized-fabric-${mc}.jar"
  rec="{\"mc\":\"$mc\",\"branch\":\"${BRANCH[$mc]}\",\"coordinate\":\"cabaletta:baritone-unoptimized-fabric:$mc\",\"sources\":["
  for src in pages mirancz release; do
    case "$src" in
      pages)   url="$PAGES/$mc/$jar";;
      mirancz) url="$MIRRANCZ/$mc/$jar";;
      release) tag="${RELTAG[$mc]:-}"
               if [ -z "$tag" ]; then st="release_tag_unverified"; url=""; code=""; else
                 assets="$(curl -sSL --max-time 20 -H 'Accept: application/vnd.github+json' \
                   "https://api.github.com/repos/cabaletta/baritone/releases/tags/$tag" | grep -o 'baritone-unoptimized-fabric-[^"]*\.jar' | head -1)"
                 if [ -z "$assets" ]; then st="release_api_unreachable_or_no_asset"; url="https://api.github.com/repos/cabaletta/baritone/releases/tags/$tag"; code="";
                 else url="https://github.com/cabaletta/baritone/releases/download/$tag/$assets";
                      read -r code ctype size body < <(probe_url "$url" | tr '|' ' '); st="$(classify "${code:-000}" "${ctype:-}" "${size:-0}" "${body:-}")"; fi
               fi ;;
    esac
    if [ "$src" != release ]; then
      IFS='|' read -r code ctype size body < <(probe_url "$url")
      st="$(classify "$code" "$ctype" "$size" "$body")"
      [ "$src" = mirancz ] && [ "$st" = missing ] && [ "$root_ok" -eq 0 ] && st="blocked_by_policy"
    fi
    [ "$first" -eq 0 ] && printf ',' >> "$json"; first=0
    rec="$rec{\"source\":\"$src\",\"url\":\"$url\",\"http\":\"${code:-}\",\"status\":\"$st\"},"
  done
  rec="${rec%,}]}"
  # 选定：第一个 available；全不可用时 forced_self_build
  choice="$(printf '%s' "$rec" | grep -o '"source":"[a-z]*","url":"[^"]*","http":"[^"]*","status":"available"' | head -1 | grep -o '"source":"[a-z]*"' | cut -d'"' -f4)"
  [ -z "$choice" ] && choice="self_build"
  rec="${rec%,}]},\"selected\":\"$choice\"}"
  printf '%s' "$rec" >> "$json"
done
printf ']' >> "$json"
echo "result=$json"
cat "$json"
# 回写 CSV：仅在 main push 且允许写时执行
if [ "${UPDATE_CSV:-0}" = 1 ] && [ -f "$csv" ]; then
  python3 scripts/ci/update-matrix-csv.py --csv "$csv" --json "$json" --out "$csv"
fi
```

`update-matrix-csv.py` 只改四列（`MiranCZ_maven_status`、`official_release_status`、`recommended_source`、`fallback`）并在末列追加 `probed_at`、`probe_commit`，其余列原样保留；值域限定为 `available|missing|blocked_by_policy|access_controlled|unreachable|unverified|self_build`，**script 永不在 API/网络不可达时写 `available`**，这是“不把 unverified 写成既成事实”的机器保障。回写以 PR 形式提交（`peter-evans/create-pull-request` 或手工），CI 自身不 push 到 main。

probe 的 `selected` 字段驱动 baritone-build 的矩阵：GH Actions 不能在 `matrix.include` 里直接按上一步输出增删 leg（矩阵在 job 启动前求值），所以本方案采用“baritone-build 全量声明 10 个 leg，每个 leg 第一步读 probe.json，若该 mc 的 selected 不是 self_build 则 `echo skip >> $GITHUB_OUTPUT` 并快速退出”，配合 job 级 `if` 无法逐 leg 跳过时，用 leg 内 early-exit + 不上传 artifact 实现同等效果；构建 job 的 `download-artifact` 设 `continue-on-error: true`，没有同 run artifact 就走远端解析。这是 Actions 矩阵动态化的标准取舍，代价是 baritone-build 会占 10 个 runner 秒级空转，可接受。

## 五、自建 Baritone 的 CI job

自建 job 的设计目标是“产物可复现、坐标不变、发布不可变、同 run 可消费”，四条都满足才算闭环。分支与 commit 锁定表直接来自 D/A：`1.21.1`、`1.21.3`、`1.21.5`、`1.21.8`、`1.21.10`、`26.1`、`26.2`、`26.3` 用 cabaletta 同名分支；`1.21.4` 用 `MiranCZ/baritone_altoclef` 的 `1.21.4`（已打 AltoClef 补丁），产出版本串加 `+ac1`；`1.21.11` 锁 `cabaletta@1.21.11` 的 `23723891`（基线记录，TenorClef 同基线），若 TenorClef 已发布可复现产物则改为镜像其 jar 并在 BUILD-info 里记来源。`1.21` 节点已由 A 裁决不建（由 1.21.1/v1.11.3 覆盖），故自建矩阵是 10 个 leg 而非 11 个。

分支锁 commit 的落地方式：表4 之外另存 `scripts/ci/baritone-lock.json`，形如 `{"1.21.11":{"repo":"cabaletta/baritone","ref":"refs/heads/1.21.11","commit":"23723891"},"1.21.4":{"repo":"MiranCZ/baritone_altoclef","ref":"refs/heads/1.21.4","commit":null}, ...}`；脚本先 `git fetch --depth=1 origin <ref>` 再 `git checkout <commit || FETCH_HEAD>`，并把实际解析到的 commit 写进 BUILD-info.json。`commit` 为 null 时记录“分支 HEAD 未锁定，产物冻结于本次构建 commit”，并在 release body 标为 `pinned_at_build_time`（弱于固定 commit，后续应补锁）。上游强推导致 lock commit 消失时构建失败而非静默换字节，这是有意为之。

```bash
#!/usr/bin/env bash
# scripts/ci/build-baritone.sh —— 按分支锁 commit 构建 unoptimized jar，跳过 ProGuard
set -euo pipefail
mc=""; branch=""; commit=""; jdk=""; suffix=""; out="staging"; repo="cabaletta/baritone"
while [ $# -gt 0 ]; do
  case "$1" in
    --mc) mc="$2"; shift 2;; --branch) branch="$2"; shift 2;; --commit) commit="$2"; shift 2;;
    --jdk) jdk="$2"; shift 2;; --suffix) suffix="$2"; shift 2;; --out) out="$2"; shift 2;;
    --repo) repo="$2"; shift 2;; *) echo "unknown: $1" >&2; exit 2;;
  esac
done
case "$branch" in baritone-patch/*) repo="MiranCZ/baritone_altoclef"; branch="${branch#baritone-patch/}";; esac
work="$(mktemp -d)"; trap 'rm -rf "$work"' EXIT
git init -q "$work/src" && git -C "$work/src" remote add origin "https://github.com/$repo.git"
git -C "$work/src" fetch -q --depth=1 origin "refs/heads/$branch"
target="$commit"; [ -z "$target" ] && target="FETCH_HEAD"
git -C "$work/src" checkout -q --detach "$target"
resolved="$(git -C "$work/src" rev-parse HEAD)"
echo "building $repo@$branch ($resolved) for MC $mc on JDK $jdk"
# 关键：只调 unoptimized 的 jar task，绝不跑聚合 build（会触发 proguard/api/standalone）
# Baritone 的 fabric 子项目 unoptimized 产物任务名在各分支间可能变化，按优先级探测：
tasks="$(JAVA_HOME="${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v java)")")")}" \
  "$work/src/gradlew" -p "$work/src" :fabric:tasks --all --no-daemon -q 2>/dev/null | grep -iE 'unoptimized|jar' || true)"
TASK=":fabric:jar"
echo "$tasks" | grep -qi 'unoptimizedJar' && TASK=":fabric:unoptimizedJar"
echo "selected task: $TASK (proguard/api/standalone 不进入任务图)"
JAVA_HOME="${JAVA_HOME}" "$work/src/gradlew" -p "$work/src" "$TASK" --no-daemon --stacktrace
jar="$(find "$work/src/fabric/build/libs" -maxdepth 1 -type f -name '*unoptimized*.jar' | head -1)"
[ -z "$jar" ] && jar="$(find "$work/src/fabric/build/libs" -maxdepth 1 -type f -name '*.jar' ! -name '*sources*' ! -name '*dev*' | head -1)"
[ -z "$jar" ] && { echo "no unoptimized jar produced" >&2; exit 1; }
# 三项校验（D 第四章）：fabric.mod.json、class major、非 api/standalone
unzip -tq "$jar" >/dev/null
unzip -p "$jar" fabric.mod.json > "$work/fmj.json" || { echo "missing fabric.mod.json" >&2; exit 1; }
grep -qi 'baritone' "$work/fmj.json" || { echo "not a baritone jar" >&2; exit 1; }
cls="$(unzip -Z1 "$jar" | grep -m1 '^baritone/.*\.class$')"
major="$(unzip -p "$jar" "$cls" | od -An -tu1 -j6 -N2 | awk '{print $1*256+$2}')"
expect=65; [ "$jdk" = "25" ] && expect=69
[ "$major" = "$expect" ] || { echo "class major $major != $expect" >&2; exit 1; }
unzip -Z1 "$jar" | grep -q '^baritone/api/BaritoneAPI.class$' || { echo "api 包缺失，疑似 api/standalone 产物" >&2; exit 1; }
mkdir -p "$out"
cp "$jar" "$out/baritone-unoptimized-fabric-${mc}${suffix}.jar"
printf '%s\n' "$resolved" > "$out/.commit"
printf 'jdk=%s\nmc=%s\nsuffix=%s\nrepo=%s\nbranch=%s\ncommit=%s\ntask=%s\nclass_major=%s\n' \
  "$jdk" "$mc" "$suffix" "$repo" "$branch" "$resolved" "$TASK" "$major" > "$out/.build-env"
echo "staged: $out/baritone-unoptimized-fabric-${mc}${suffix}.jar"
```

任务名是本章唯一“待 Runner 实测”的硬点：Baritone 各分支的 unoptimized 产物任务在 `fabric` 子项目里可能叫 `unoptimizedJar`、`jar` 或带 qualifier 的自定义 task，A/D 均未能逐分支读到 `build.gradle` 原文。脚本因此先列 `:fabric:tasks --all` 再按 `unoptimizedJar → jar` 优先级选择，并**显式禁止**把 `:fabric:build`、`proguard`、`api`、`standalone` 放进任务图（D 第四章：ProGuard 读 jmods 会在 JDK 25 上失败，且 api 只有接口、standalone 全混淆，两者都不能被 AltoClef include）。首次冒烟-run 要把实际选中的 task 与 jar 内 `baritone/api/BaritoneAPI.class` 存在性记进 BUILD-info，之后把 lock 文件里的 `task` 字段固定下来，不再每次探测。

pack-maven.sh 生成 maven2 布局与审计文件，坐标保持 `cabaletta:baritone-unoptimized-fabric:<mc>[+ac1]` 不变（D 首选、E 已确认）：

```
maven/
  .nojekyll
  maven-metadata.xml                       # 根：所有 <version> 列表 + latest/release
  SHA256SUMS                               # 根：全仓文件校验和
  BUILD-INDEX.json                         # 根：各版本 BUILD-info 索引
  cabaletta/baritone-unoptimized-fabric/
    maven-metadata.xml                     # artifact 级：<groupId><artifactId><versioning>
    1.21.4/
      baritone-unoptimized-fabric-1.21.4+ac1.jar
      baritone-unoptimized-fabric-1.21.4+ac1.pom
      maven-metadata.xml
      SHA256SUMS
      BUILD-info.json
    26.3/
      baritone-unoptimized-fabric-26.3.jar
      baritone-unoptimized-fabric-26.3.pom
      maven-metadata.xml
      SHA256SUMS
      BUILD-info.json
```

`.pom` 刻意极简，只写 `groupId/artifactId/version/packaging=jar` 与 `<dependencies/>`，不写传递依赖，避免 Loom 把 Baritone 的 forge/neoforge/mixin 依赖拖进 AltoClef 的 classpath（D 第四章同议）。`maven-metadata.xml` 的 `<latest>` 指向该 artifact 下最大不可变版本串，`<versions>` 按发布顺序追加；根级 metadata 列全部 MC 版本，便于审计“哪个节点发过哪些版本”。`BUILD-info.json` 字段固定为：

```json
{
  "mc": "26.3", "coordinate": "cabaletta:baritone-unoptimized-fabric:26.3",
  "upstream_repo": "cabaletta/baritone", "branch": "26.1", "commit": "…",
  "commit_pinned": true, "jdk": "25", "gradle": "9.7.1", "loom": "net.fabricmc.fabric-loom:1.18-SNAPSHOT",
  "task": ":fabric:jar", "proguard": false, "class_major": 69,
  "mappings": "mojmap(official)", "altoclef_patch": false,
  "built_at": "2026-12-12T…Z", "runner": "ubuntu-24.04", "workflow_run": "…",
  "sha256": "…", "source": "self_build|official_release_mirror|mirancz_mirror",
  "verification": {"fabric_mod_json": true, "api_package_present": true, "gpg_verified": null}
}
```

`source` 与 `verification` 是“不把 unverified 写成事实”的结构化落点：镜像官方 Release 时先 `gpg --import` leijurv 公钥 `44A3EA646EADAC6A` 并对 `checksums_signed.asc` 做 `gpg --verify`，成功才置 `gpg_verified: true`，失败或拿不到签名文件置 `null` 并在 release body 标“未验签，仅 SHA256 自校验”；自建产物 `gpg_verified` 恒为 `null`（自建无官方签名），不伪造 `true`。

publish-pages.sh 的幂等策略是本章最需要谨慎的部分。规则四条：① 目标路径 `maven/cabaletta/baritone-unoptimized-fabric/<ver>/` 已存在同名 `.jar` 时，比较 SHA256，相同则 no-op 成功（重跑安全），不同则**拒绝覆盖**并以非零退出，要求换 `+acN` 版本串——这是不可变性的硬执行点；② 允许追加新版本目录并重建两级 `maven-metadata.xml` 与根 `SHA256SUMS`（这些是派生文件，可重写）；③ 推送用 `git fetch origin gh-pages` → 在临时 worktree 上改 → `git commit` → `git push`，push 失败（并发 run 竞争）时重试 3 次，仍失败则整 job 红而不是强推覆盖；④ Pages 的 `gh-pages` 分支由本 job 独占，javadoc 走独立 `javadoc` 分支（见第六章），两者不共享 `CLEAN`。

```bash
#!/usr/bin/env bash
# scripts/ci/publish-pages.sh —— 幂等发布到 gh-pages/maven，禁止覆盖已发布字节
set -euo pipefail
src="repo"; branch="gh-pages"; target="maven"
while [ $# -gt 0 ]; do case "$1" in
  --src) src="$2"; shift 2;; --branch) branch="$2"; shift 2;; --target) target="$2"; shift 2;;
  *) echo "unknown: $1" >&2; exit 2;; esac; done
work="$(mktemp -d)"; trap 'rm -rf "$work"' EXIT
git clone -q --depth=1 --branch "$branch" "https://x-access-token:${GH_TOKEN}@github.com/BixieHimself/altoclef-multiversion.git" "$work/pages" 2>/dev/null \
  || { git init -q "$work/pages"; echo "初始化空 $branch 分支"; }
mkdir -p "$work/pages/$target"
# 逐文件幂等检查
while IFS= read -r f; do
  rel="${f#$src/}"; dst="$work/pages/$target/$rel"
  if [ -f "$dst" ]; then
    a="$(sha256sum "$f" | cut -d' ' -f1)"; b="$(sha256sum "$dst" | cut -d' ' -f1)"
    if [ "$a" != "$b" ]; then echo "IMMUTABLE VIOLATION: $rel 已存在且字节不同，请换 +acN 版本串" >&2; exit 3; fi
    continue
  fi
  mkdir -p "$(dirname "$dst")"; cp "$f" "$dst"
done < <(find "$src" -type f | sort)
touch "$work/pages/$target/.nojekyll"
# 派生文件（metadata / 根校验和 / 索引）允许重建
bash scripts/ci/rebuild-metadata.sh --repo "$work/pages/$target"
( cd "$work/pages/$target" && find . -type f ! -name SHA256SUMS ! -name .nojekyll -print0 | sort -z | xargs -0 sha256sum > SHA256SUMS )
git -C "$work/pages" add -A
git -C "$work/pages" diff --cached --quiet && { echo "no change, idempotent no-op"; exit 0; }
git -C "$work/pages" -c user.name='MC-AI-Bot' -c user.email='BixieHimself@users.noreply.github.com' \
  commit -q -m "chore(maven): publish baritone artifacts $(date -u +%Y%m%dT%H%M%SZ)"
for i in 1 2 3; do
  git -C "$work/pages" push origin "HEAD:$branch" && exit 0
  echo "push 失败，第 $i 次重试"; git -C "$work/pages" fetch -q origin "$branch" && git -C "$work/pages" rebase origin "$branch" || break
  sleep $((i*5))
done
echo "publish failed after retries" >&2; exit 4
```

同 run 消费优先于 Pages：baritone-build 把 `repo/` 上传为 `baritone-maven-<mc>` artifact，构建 job下载到 `local-maven/` 并加 `-Pbaritone.repo=local -Pbaritone.localDir=$PWD/local-maven`（D/C 约定的 `-Pbaritone.repo` 开关，现存 `-Paltoclef.development` 的 flatDir 路径 `../baritone/dist` 保留给本地开发，不在 CI 使用）。这样“探针判定自建 → 同 run 构建 → 同 run 消费”不依赖 Pages CDN 传播（Pages 首次发布或新分支通常需数十秒到数分钟才可见），Pages 只承担跨 run、跨 fork 的长期来源。构建文件侧需要 E/D 落地方补的只有一段 repository 切换逻辑：

```groovy
repositories {
    mavenCentral()
    if (project.hasProperty("baritone.repo") && project.property("baritone.repo") == "local") {
        maven { name = "BaritoneLocal"; url = file(project.property("baritone.localDir")).toURI() }
    } else {
        maven { name = "AltoclefBaritoneRepo"; url = "https://BixieHimself.github.io/altoclef-multiversion/maven/" }
        maven { name = "MiranCZRepo"; url = "https://mirancz.github.io/maven/" }   // probe 判 blocked/missing 后由 CI 摘除
    }
    maven { name = 'babbaj-repo'; url = 'https://babbaj.github.io/maven/' }
    if (project.hasProperty("altoclef.development")) { flatDir { dirs '../baritone/dist' } }
}
```

解析顺序固定为 local（同 run）→ AltoclefBaritoneRepo（自家权威）→ MiranCZ（补丁 jar 兜底）→ flatDir（仅 development），与 D 第七章一致；不把 MiranCZ 放首位，避免它某天返回 200 但是旧版/不同补丁的 jar 把 1.21.x 悄悄带偏。probe 判 `blocked_by_policy`/`missing` 的节点，CI 在构建命令前把 MiranCZ repo 从解析链摘掉（通过 `-Pbaritone.repo=local` 走自建产物，或 `-Pbaritone.repos=self` 只留自家仓库），避免每个依赖都白等 20 秒超时。

缓存与失效：自建产物的 cache key 含 `BUILD-info.commit`，上游分支强推 → commit 变 → key 变 → 重新构建；已发布到 Pages 的版本串永不覆盖，回滚只需把 AltoClef 侧坐标版本串改回上一个不可变版本（如 `1.21.4` → `1.21.4+ac1` → `1.21.4+ac2`），不需要重编 Baritone。若上游强推导致 lock commit 不可 fetch，CI 红并提示“产物冻结于 Pages 上 <commit>，请显式 bump 版本串”，不自动改 lock。

## 六、Release 发布流程

Release 只在“10 个节点全绿 + 显式触发”时产生，且产物、校验和、来源声明三者同批上传，避免出现“jar 发了但来源说不清”的半截发布。触发方式二选一：① `workflow_dispatch` 填 `release= v0.19-mv1`（推荐，tag 与 altoclefVersion 分离，便于同一 mod 版本发多个多版本包）；② 推 `v*` tag 自动触发（tag 名即 release 名）。两者都要求 `gate` job 为 success；PR 与普通 main push 只产 Actions artifact，不建 Release。`release` job 声明 `permissions: contents: write`，其余 job 保持 `contents: read`，符合最小权限。

asset 组织：10 个 `altoclef-<mc>-<ver>.jar` 平铺在 Release 下（不放子目录，GitHub Release asset 本就扁平），配套一个汇总 `altoclef-<ver>-SHA256SUMS.txt`（每行 `<sha256>  altoclef-<mc>-<ver>.jar`，按节点顺序 1.21.1→26.3 排列，可被 `sha256sum -c` 直接校验）、一个 `altoclef-<ver>-BUILD-info.json`（汇总 10 节点的 baritone 来源、commit、JDK、是否含补丁、是否验签）、以及自动生成的 `RELEASE_BODY.md`。不上传 Baritone jar 本身到 Release（它是依赖，已在 Pages maven），避免用户误装；但在 body 里给出每个节点实际解析到的 Baritone 坐标与 Pages URL。

表5：Release asset 清单（10 节点 + 3 个汇总文件）

| asset | 来源 job | 说明 |
|---|---|---|
| altoclef-1.21.1-<ver>.jar | build-legacy | v1.11.3 覆盖 1.21/1.21.1 |
| altoclef-1.21.3-<ver>.jar | build-legacy | v1.12.0 |
| altoclef-1.21.4-<ver>.jar | build-legacy | 优先 MiranCZ/baritone_altoclef 补丁 jar |
| altoclef-1.21.5-<ver>.jar | build-legacy | 自建 v1.14 |
| altoclef-1.21.8-<ver>.jar | build-legacy | v1.15 |
| altoclef-1.21.10-<ver>.jar | build-legacy | 自建 v1.16 |
| altoclef-1.21.11-<ver>.jar | build-legacy | mojmap 节点，锁 23723891 |
| altoclef-26.1/26.2/26.3-<ver>.jar | build-modern | JDK 25，非 remap，实验性标注 |
| altoclef-<ver>-SHA256SUMS.txt | release | 汇总校验和，可 sha256sum -c |
| altoclef-<ver>-BUILD-info.json | release | 10 节点来源与复现信息 |
| RELEASE_BODY.md | release | 不作为 asset，作 notes-file |

stage-release.sh 要点：`download-artifact` 用 `pattern: altoclef-*` + `merge-multiple: true` 拿到 10 个目录的同名 jar，脚本先断言“恰好 10 个 `altoclef-*.jar` 且 MC 集合等于期望集合”（少一个即失败，防止某节点 artifact 上传被跳过却仍发 Release），再逐个 `sha256sum` 生成汇总文件；`RELEASE_BODY.md` 由 probe.json + 各 BUILD-info 渲染，固定分两段：

```
## 已核实（本 run Runner 实测）
- 1.21.4：baritone 来源 = self_build(MiranCZ/baritone_altoclef@<commit>)，class major 65，jar 自检通过
- 26.3：baritone 来源 = self_build(cabaletta/baritone@<commit>)，class major 69，JDK 25，非 remap
- …（仅列 status=available/self_build 且 jar 自检通过的节点）

## 待实测 / 未能核实（不作为发布保证）
- MiranCZ maven：本 Runner 返回 403 policy_default_denied → 判定 blocked_by_policy，不代表 artifact 不存在
- cabaletta Release asset：GitHub API 不可达，v1.13.x/v1.14.x/v1.16.x 补丁号未核实，未使用官方资产
- 运行时验证：10 节点仅完成编译与 jar 结构自检，未做 runClient 冒烟；26.x 标 experimental
```

这段模板是“避免把 unverified 写成既成事实”的人读层保障：任何字段只要 probe 或 BUILD-info 里是 `unverified`/`null`/`blocked_by_policy`，就落进第二段且用词为“未核实/未能验证/不代表不存在”，绝不写“已确认可用”。Release 标题与 tag 不写“fully verified”“all versions supported”这类绝对表述；26.x 在 body 明确标注 experimental（D 第六章“loom 不支持 Java 25 remap 时退路为不 include + experimental”的发布侧对应）。

重发策略：同一 tag 已存在时用 `gh release upload --clobber` 覆盖同名 asset（仅允许 mod 版本串变化时重发，且必须 bump `<ver>`，如 `0.19` → `0.19.1`，不覆盖同名字节）；`--clobber` 只作用于 Release asset，Pages maven 的不可变校验仍在 publish-pages.sh 里独立执行。GPG 签名 AltoClef 自身产物暂不做（仓库无签名密钥配置），只提供 SHA256；若后续要签，用仓库 Secret `RELEASE_GPG_KEY` 导入并以 `gh release upload` 附 `altoclef-<ver>-SHA256SUMS.txt.asc`，与 Baritone 官方 `44A3EA646EADAC6A` 是两把不同的密钥，不得混用或声称“官方签名”。

 fork 用户与离线路径在 release body 固定写明：Pages maven URL、`-Paltoclef.development` + `../baritone/dist`、以及 `scripts/build-baritone.sh <mc> [jdk]` 一键构建并 `publishToMavenLocal`（D 第七章），保证 CI 绿不等于外部用户必须联网到 MiranCZ。

## 七、javadoc-publish.yml 调整与 Pages 分工

javadoc workflow 必须改，但改动量小且应与 Pages maven 物理隔离，避免两条 Pages 发布互相 `CLEAN` 掉对方内容。现状三条硬伤：根项目无 `javadoc` task（`root.gradle.kts` 只 apply preprocess，java 插件在子项目）；setup-java@v2 + JDK 17 低于 `options.release = 21`；`actions/checkout@v2`、`JamesIves/github-pages-deploy-action@4.1.8` 均为旧主线。改造如下（草案，不落地）：

```yaml
name: Deploy Javadoc
on:
  workflow_dispatch:
    inputs:
      node:
        description: '生成 javadoc 的节点'
        required: false
        default: '1.21.4'
permissions:
  contents: write
concurrency:
  group: javadoc-${{ github.ref }}
  cancel-in-progress: true
jobs:
  publish:
    runs-on: ubuntu-24.04
    steps:
      - uses: actions/checkout@v4
        with: { fetch-depth: 0 }
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: ['25', '21']
          cache: gradle
      # 根项目无 java 插件：必须指定子项目；-Ptarget=legacy 防止配置期加载 26.x
      - name: Generate Javadoc
        run: ./gradlew ":${{ inputs.node }}:javadoc" -Ptarget=legacy --no-daemon --stacktrace
      - name: Deploy
        uses: JamesIves/github-pages-deploy-action@v4
        with:
          branch: javadoc
          folder: versions/${{ inputs.node }}/build/docs/javadoc
          target-folder: javadoc
          clean: true
          token: ${{ secrets.GITHUB_TOKEN }}
```

四个要点。其一，javadoc 只在 legacy 节点生成（推荐默认 `1.21.4`，即 mainProject，E 已把 mainProject 从 1.21.1 迁到 1.21.4），modern 节点的 javadoc 非 remap loom 下 `javadoc` task 存在但 Mojmap 源码的文档质量与 legacy 重复，不值得单独发；若需要 26.x 文档，把 `-Ptarget` 改 `modern` 并走同一 workflow 的第二个 matrix leg，输出到 `javadoc/26.3/`。其二，`folder` 从根 `build/docs/javadoc` 改为 `versions/<node>/build/docs/javadoc`，这是子项目 java 插件的真实输出路径，现状路径在 10 节点改造后必然为空目录导致部署空站。其三，部署分支固定 `javadoc`，与 Baritone maven 的 `gh-pages` 完全分离，`clean: true` 只清 `javadoc` 分支，不会动 `maven/`。其四，Pages 源在仓库 Settings → Pages 设为 `gh-pages / (root)`，javadoc 分支通过 `https://<owner>.github.io/<repo>/javadoc/` 访问需另配（GitHub Pages 只能选一个源分支），因此更稳的做法是**把 javadoc 也发布到 `gh-pages` 的 `javadoc/` 子目录**、用 `clean: false` + `target-folder: javadoc`，与 maven 同分支不同目录、互不清除；二选一由主 agent 定，本方案推荐同分支子目录方案（单一 Pages 源，最少配置），上面的 YAML 按独立分支写，改法是把 `branch: gh-pages`、`clean: false` 即可。

另外需要在 build.yml 的 legacy job 里顺带产出 javadoc 供手动核对吗？不需要：`build` 任务链不含 javadoc，额外生成会拖慢 7 个 leg；javadoc 保持手动触发，与现状“已改为手动”的意图一致。

## 八、与第 1 轮 C/D/A/E 的冲突及裁决

第 1 轮报告之间有 5 处实质分歧会直接影响 CI，必须先把裁决写死，否则 workflow 落地时会出现“按 C 写 JVM 21、按 D 写坐标、按 A 写 api 包”三者互相打架。

表6：跨 Agent 冲突与本方案裁决

| 议题 | 各方说法 | 冲突点 | 本方案裁决 |
|---|---|---|---|
| Gradle JVM | C：统一 JDK 25；委托：legacy JDK 21 | loom 1.18 拒绝 JDK 21 Gradle JVM | Gradle JVM 统一 25；legacy 的“21”指 toolchain/release 21；保守路线才用 JVM 21 |
| Baritone qualifier | A：官方推荐 api 版；D：必须 unoptimized+include | api 只有接口，运行时缺实现 | 采用 D：unoptimized + 同 jar modImplementation & include；A 的推荐仅适用于“不 include”场景 |
| 坐标版本 | A：官方 Release 用 1.13.1 等 Baritone 版本；D/E：用 MC 版本 | MiranCZ 布局 vs 官方 asset 名不同 | 自建/Pages 一律 MC 版本坐标（含 +acN）；镜像官方资产时在 Pages 上重发布为 MC 版本坐标，BUILD-info 记原始 asset 名与 tag |
| 26.3 mcVersion | C R6 与 D 称算成 2603→Java 8；E 逐字验算为 260300 | 事实性错误 | 以 E 为准：现算法得 260300，不会误判 Java 8；但查表 miss 与阈值隐患仍成立，仍需语义化拆分 |
| 节点数 | 基线/JSON 列 11 分支；A/E 收敛为 10 节点 | 1.21 是否建节点 | 10 节点，1.21 由 1.21.1 覆盖；CI 矩阵、自建矩阵、Release asset 均为 10 |
| 1.21.11 来源 | D：TenorClef 或自建；A：v1.17.0 有 Release | 是否可直接用官方资产 | probe 实测优先；若 API 返回 `baritone-unoptimized-fabric-1.17.0.jar` 且可下载则镜像，否则锁 23723891 自建 |
| wrapper | 现状 8.8；C：9.6.0（loom 1.17）或 9.7.1（loom 1.18） | 单 wrapper 还是双 wrapper | 单 wrapper 9.7.1 + loom 1.18 统一；若 legacy 老插件在 Gradle 9 下不兼容（C R4），退路是 legacy 独立 wrapper 目录 `gradle-legacy/` + job 内 `./gradlew-legacy`，不拆仓库 |

关于 qualifier 的裁决需要多说一句，因为它是唯一“A 与 D 结论方向相反”的点。A 引 SETUP.md 说第三方 mod 应用 `baritone-api-fabric`，这在“Baritone 由用户单独安装、本 mod 只编译期依赖”的模型下完全正确；但 AltoClef 的定位是开箱即用，现 build.gradle 对同一坐标同时 `modImplementation` 与 `include`，若换成 api 包，include 进去的只有接口、运行时 `BaritoneAPI.getProvider()` 无实现，必崩。D 的判断（unoptimized 未过 ProGuard、`baritone.api.*` 类名可读、適合被 include）与现有代码一致，故 CI 按 D 执行；代价是 jar 体积更大、官方明确“unoptimized shouldn't be used in production”，这一点写进 release body 的已知限制，不隐瞒。

关于 Gradle JVM 的裁决是本章最影响 YAML 结构的一条。若最终选择 C 的“统一 loom 1.18”路线（推荐，端点最省事），legacy 作业的 `setup-java` 必须装 25 作为 Gradle JVM、21 作为 toolchain，委托里“legacy 组 setup-java 版本 21”需要相应改写为“java-version: ['25','21']”；若坚持 Gradle JVM 21，则 legacy 子项目必须继续用 loom 1.7/1.17-remap，与 modern 的 loom 1.18 同根共存，C R1 的类加载冲突风险回归，且 wrapper 要拆双份。YAML 已参数化，切换只改 `matrix.gradle-java` 与 wrapper 路径，不改 job 结构。这一条需主 agent 与 C/E 落地方确认后定稿，本方案默认取“Gradle JVM 25 + toolchain 21”。

其余一致性检查：E 的 `-Ptarget` 三值（all/legacy/modern）与 CI 完全对齐，E 提示“preprocessor 对未 include 节点是否仍生成源码”待实测——若实测报错，E 的退路是 root.gradle.kts 也按 target 裁剪 createNode，CI 无需改动（命令不变），只需在冒烟-run 的验收里加一条“legacy job 配置阶段不触碰 26.x 节点日志”；D 的 `-Pbaritone.repo=local|remote` 与本章 local maven 消费一致；C 第八章给 F 的接口约定（legacy/modern 两组、modern JDK 25 + Gradle 9.x、legacy 加 `-Ptarget=legacy`）全部落实。

## 九、实施步骤（按 commit 拆分）与验收

实施按 9 个 commit 推进，每个 commit 都可独立回退、且前一 commit 的 CI 必须全绿才开下一个；分支用 `agent/F-ci-release`（本 Agent 未创建分支、未提交，以下为执行清单）。前 4 个 commit 只动 CI 与脚本，不依赖 C/D/E 的构建文件改造完成，用“假数据/跳过”模式先跑通骨架；第 5 个起与 C/E 的改造合流。

表7：按 commit 的实施与验收

| # | commit 主题 | 主要改动 | 验收标准 |
|---:|---|---|---|
| 1 | ci: 双组矩阵骨架 | build.yml legacy/modern 两 job，节点表写死，baritone 仍走 MiranCZ | legacy 7 + modern 3 共 10 个 job 全部启动；modern job 在 JDK 25 下配置期不报 remapJar 缺失（此时允许编译失败，只验矩阵与 JDK） |
| 2 | ci: wrapper 9.7.1 与缓存分层 | gradle-wrapper.properties、actions/cache key 带 group | `./gradlew --version` 在两组均打印 Gradle 9.7.1 + JVM 25/21；第二次 run 命中 build-cache（日志 `FROM-CACHE` 或命中率>0） |
| 3 | ci: probe 自检与 CSV 回写 | scripts/ci/probe-baritone.sh、update-matrix-csv.py、probe job | probe.json 含 10 条记录且 status 值域合法；403 被判 `blocked_by_policy` 而非 `missing`；PR 上不写 CSV |
| 4 | ci: collect-jar 与产物命名 | collect-jar.sh、artifact 名改 altoclef-<mc> | 每个 artifact 内恰好 1 个 `altoclef-<mc>-<ver>.jar` + 1 个 `.sha256`；class major 65/69 断言通过；无 sources/dev jar 混入 |
| 5 | build: -Ptarget 与 local maven 开关 | 与 E/D 合流：settings 裁剪、build.gradle repository 切换 | legacy job 日志无 26.x 子项目配置痕迹；`-Pbaritone.repo=local` 能从 local-maven 解析到 jar |
| 6 | ci: baritone 自建 + Pages 发布 | build-baritone.sh、pack-maven.sh、publish-pages.sh、baritone-build job | 至少 26.3 与 1.21.4 两个 leg 产出 unoptimized jar，class major 正确、含 BaritoneAPI.class、无 proguard task；Pages `maven/` 下 .pom/metadata/SHA256SUMS/BUILD-info 齐全；重复跑同一版本 no-op 成功，改字节被拒（exit 3） |
| 7 | ci: 冒烟 workflow_dispatch | 不改代码，跑一次 dispatch | 见下方冒烟清单，全项通过 |
| 8 | ci: release job 与资产编排 | stage-release.sh、gh release create/upload、RELEASE_BODY 模板 | dispatch `release=v0.19-mv1` 后 Release 含 10 个 jar + SHA256SUMS + BUILD-info；`sha256sum -c` 全 OK；body 两段式且 unverified 项落第二段 |
| 9 | ci: javadoc 改造与文档 | javadoc-publish.yml、develop.md/README 片段 | 手动触发 javadoc 在 1.21.4 成功产出 `versions/1.21.4/build/docs/javadoc/index.html`；发布后 `maven/` 目录未被清除 |

第 7 步的 workflow_dispatch 冒烟是本次上线的硬门禁，输入填 `target=all`、`release` 留空、`baritone_mode=force-build`（强制走自建路径，验证兜底而非只验happy path），验收清单如下：

1. probe job 在 60 秒内完成，probe.json 10 条记录全部有 `selected` 字段；MiranCZ 行若为 403，status 必须是 `blocked_by_policy` 且 body 片段含 `policy_default_denied`。
2. baritone-build 10 个 leg 均执行（force-build 下不早退），每个 leg 的 BUILD-info 里 `commit` 非空、`proguard: false`、`class_major` 为 65（legacy）/69（modern）、`task` 为实际选中的 unoptimized 任务名；任一 leg 产不出 `*unoptimized*.jar` 即视为冒烟失败，需先修任务名探测。
3. Pages 发布后 `curl -fSI $PAGES/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar` 返回 200 且 Content-Length>0（这条是本次冒烟最重要的“自家 maven 真的能被 Gradle 解析”证据）；再跑一次同参数 dispatch，publish-pages 输出 `no change, idempotent no-op`。
4. legacy 7 个 job 全部 success，日志中出现 `> Task :<mc>:remapJar` 与 `replaceJar`，不出现 `net.fabricmc.fabric-loom`（非 remap 插件）被加载的痕迹；modern 3 个 job 出现 `> Task :<mc>:jar` 且不出现 `remapJar`/`downgradeJar`。
5. 10 个 artifact 名分别为 `altoclef-1.21.1` … `altoclef-26.3`，每个内含单一 rename 后的 jar；故意在其中一个 job 注入失败（临时把某节点 Baritone 坐标改错）验证 `fail-fast: false` 下其余 9 个仍跑完、gate job 红、release job 不触发。
6. concurrency 验证：同一 ref 连发两次 push，前一次 run 被 cancel（release 类 run 不被 cancel，用 dispatch+release 空跑验证 `cancel-in-progress: false`）。
7. 冒烟不创建 Release（`release` 留空），但 stage-release.sh 用本地 `dist/` 干跑一次，确认 asset 计数为 10、SHA256SUMS 可被 `sha256sum -c` 全绿、RELEASE_BODY 两段式渲染正确。

回滚策略：任一 commit 失败，`git revert` 该 commit 即回到上一版绿色 CI（build.yml 的单 JDK 版本仍在 git 历史里）；Pages 上已发布的不可变版本不回滚（回滚坐标版本串即可），javadoc 分支独立不受影响。若第 6 步自建在 Runner 上整体不可行（例如 Baritone 26.x 分支在 CI 环境拉不下来或 unoptimized task 不存在），退路按 D 第六章：26.x 节点先 `modImplementation` 不 `include`、产物标 experimental 并由 release body 显式声明“需单独安装 Baritone”，同时把 baritone-build 的 modern leg 改为 `continue-on-error: true` + 构建 job 硬失败（即 CI 红但原因可读），不静默产出缺 Baritone 的 jar 冒充完整包。

## 十、待 Runner 实测项与风险登记

本章把全文所有“待实测”集中登记，避免散落各处被遗漏；这些项在冒烟-run 之前都只是设计，不得在文档或 release body 中写成既成事实。

表8：待 Runner 实测项清单

| 项 | 当前状态 | 实测方式 | 失败退路 |
|---|---|---|---|
| MiranCZ maven 各版本 artifact | unverified（沙盒 403 policy_default_denied） | probe job HEAD 探测 10 个 mc | 全量自建 + Pages |
| cabaletta Release asset 清单与 GPG | 仅 v1.11.3/v1.12.0/v1.20.0 部分核实 | GitHub API 列 assets + gpg --verify | 不镜像，自建；gpg_verified=null |
| Baritone unoptimized 任务名（各分支） | 未核实 | `:fabric:tasks --all` 探测 | lock 文件固定 `task` 字段；禁 proguard |
| TenorClef 1.21.11 产物可复用性 | 未核实 | probe 增一条 TenorClef 源探测 | 锁 23723891 自建 |
| loom 1.18 + Gradle 9.7.1 下 legacy 老插件 | 未核实（C R4） | 冒烟 legacy 7 job | legacy 独立 wrapper `gradlew-legacy` |
| `-Ptarget=modern` 时 preprocessor 是否仍生成 legacy 源码 | 未核实（E 标待核） | 看 modern job 配置期日志 | root.gradle.kts 同步按 target 裁剪 createNode |
| Pages 首次发布可见时延 | 未核实 | 冒烟第 3 条 curl 轮询 | 同 run artifact 消费（已设计） |
| actions/cache 在 group 间隔离是否足够 | 未核实 | 连跑两次看 key 与命中 | key 追加 `runner.os` 与 JDK 版本 |

风险登记三条最需要盯的：第一，供应链——自建 Baritone 把“上游分支强推”风险转化为“lock commit 失效导致 CI 红”，这是可接受的失败模式（红比错好），但要求 lock 文件有人维护，建议在 dependabot 之外加一个每月手动 bump 的日历提醒；第二，成本——10 个构建 job + 最多 10 个 baritone 自建 job 并行，GitHub 免费额度下可能排队，建议 baritone-build 只在 probe 判不可用时跑（默认 `auto` 模式），且 Pages 已发布版本命中 cache 后 leg 早退；第三，语义——26.x 产物在没做 `runClient` 冒烟前只能标 experimental，CI 的 class-major 与 jar 结构自检不能替代运行时验证，release body 必须如实写出“未做客户端冒烟”，这一点已写进第六章模板，不允许在后续提交中删改。

本 Agent 未修改 `.github/`、构建文件、BASELINE.md、baritone-versions.json 或任何其他 Agent 报告，未切分支、未 commit/push；全部内容以本方案文档形式交付，落地由主 agent 按第九章 commit 序列执行。

## 引用来源

[1] /data/workspace/altoclef-multiversion/.github/workflows/build.yml（沙箱内逐字读取，2026-12-12）
> ./gradlew ":${{ matrix.version }}:build" --no-daemon --stacktrace
> name: altoclef-${{ matrix.version }}

[2] /data/workspace/altoclef-multiversion/.github/workflows/javadoc-publish.yml（沙箱内逐字读取）
> java-version: 17
> run: ./gradlew javadoc
> FOLDER: build/docs/javadoc

[3] /data/workspace/altoclef-multiversion/build.gradle、root.gradle.kts、settings.gradle.kts、gradle/wrapper/gradle-wrapper.properties（沙箱内逐字读取）
> modImplementation "cabaletta:baritone-unoptimized-fabric:${project.name}"
> distributionUrl=https\://services.gradle.org/distributions/gradle-8.8-bin.zip

[4] /data/workspace/altoclef-multiversion/docs/agent/C-构建链可行性.md（第 4、5 章及第八节接口约定）
> "Loom 1.18 refuses to run on a Java 21 Gradle JVM even for 1.21.1 projects"
> Agent F（CI）：legacy/modern 两组，modern 必须 JDK 25 + Gradle 9.x；legacy 组加 `-Ptarget=legacy` 避免配置期加载 26.x 子项目。

[5] /data/workspace/altoclef-multiversion/docs/agent/D-依赖供应链.md 与 D-依赖供应链-矩阵.csv（第二、四、七章）
> {"title":"Request denied","status":403,"detail":"No policy rule matched the request","reason":"policy_default_denied"}
> 版本串直接取 MC 版本（与现 `${project.name}` 一致），补丁构建加后缀：`1.21.4`、`1.21.4+ac1`、`26.3+ac1`。一旦发布不再覆盖

[6] /data/workspace/altoclef-multiversion/docs/agent/A-上游版本考古.md（第四、五章）
> v1.20.0 资产名可见部分为 `baritone-api-1.20.0.jar`、…、`baritone-unoptimized-{,fabric,forge,neoforge}-1.20.0.jar`，另有 `checksums.txt` 等共 15 项
> GPG 签名说明（leijurv 密钥 `44A3EA646EADAC6A`，`checksums.txt` + `checksums_signed.asc`）

[7] /data/workspace/altoclef-multiversion/docs/agent/E-节点与映射方案.md（第一、四、五章）
> val target = providers.gradleProperty("target").orNull ?: "all"   // all | legacy | modern
> `remapSourcesJar` 在非 remap loom 下不存在，`sourcesJar` 的 `builtBy remapSourcesJar` 在 26.x 要改成 `builtBy classes`

[8] https://fabricmc.net/2026/09/15/263.html（经 Agent C 引用核实）
> Developers should use Loom 1.17 and Gradle 9.6.0 (at the time of writing) to develop mods for Minecraft 26.3.

[9] https://fabricmc.net/2026/03/14/261.html（经 Agent C 引用核实）
> Minecraft 26.1 requires Java 25 minimum for the Gradle JVM.
