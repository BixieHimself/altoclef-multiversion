# Agent C：构建链可行性研究（1.21 → 26.3）

## 摘要

结论先行：现有构建链（preprocessor c2041a3 + fabric-loom 1.7-SNAPSHOT + 全 yarn 节点 + Java 21 + loader 0.16.2）**无法原样覆盖 1.21.5 以上的节点**，必须做分层改造，而不是加几行 createNode 就能完成。

1. 映射体系必须分三段：≤1.21.10 继续 yarn；1.21.11 建议直接切 Mojmap（Yarn 在 1.21.11 后停止更新[6]）；26.1–26.3 完全不混淆，**不需要任何 mappings 依赖**，也不能用 `net.fabricmc.fabric-loom-remap`，必须用 `net.fabricmc.fabric-loom`[2][6]。
2. preprocessor 的第三参数是"映射命名空间标签"字符串，常见值为 `"yarn"` / `"mojmap"`（部分新工程用 `""` 表示不参与 remap）；**跨不同 mappings 的 link() 不能靠自动 remap 兜底**，必须提供显式 mapping 文件，且官方对 26.1+ 的非混淆支持要求 preprocessor 升至支持 Loom 1.13 的新提交（c2041a3 早于该提交，属高风险）[1][3]。
3. loom 必须升级并拆插件 ID：1.21.11 用 `net.fabricmc.fabric-loom-remap` 1.17+，26.3 用 `net.fabricmc.fabric-loom` 1.17/1.18，Gradle 升到 9.6–9.7.1，Gradle JVM 必须是 JDK 25（Loom 1.18 拒绝在 JDK 21 上跑，即使只构建 1.21.1）[2][4][5]。
4. Java：26.x 节点 `options.release = 25` 且**跳过 downgradeJar**（MC 本身就要 Java 25，降级无意义且 jvmdg 1.2.2 对 25 字节码支持未验证）；1.21.x 及更老节点保持 release 21 + 现有 jvmdg 链不变；CI 改双 JDK（21 跑老节点、25 跑新节点，Gradle 统一用 25）[2][7]。
5. loader 0.16.2 → 0.19.5 可全区间统一，但 0.19.5 要求较新 loom，且与旧节点 Fabric API 组合需回归；26.3 对应 Fabric API 0.161.0+26.3[4][5]。

## 一、现状构建链的承重结构

现有链条的每一环都绑定在"MC 被混淆 + Java ≤21 + Yarn 命名"这一组前提上，26.x 一次性推翻了这三条前提，所以改造是结构性的而非参数性的。

`root.gradle.kts` 用 `com.replaymod.preprocess` c2041a3 声明 12 个 `createNode(name, mcVersion, "yarn")`，并用 `link()` 串成一条从 1.21.1 到 1.16.5 的链；`settings.gradle.kts` 对同一组版本号 `include` 子项目，`buildFileName = "../../build.gradle"`；`build.gradle` 里 `mcVersion` 由 `project.name` 拼成整数（如 `26.3` → `2603`，注意：现有拼法对两位"年"版本号会产生 `2603` 而不是期望的 `260300`，见第六节风险 R6），并据此索引 `mappingsVersions` 与 `fabricApiVersions` 两张表。`sourceCompatibility`/`options.release` 恒为 21，`getJavaVersion()` 上限 21，`jvmdg.downgradeTo` 跟着它走，`replaceJar` 在"不需要降级"时直接 no-op。

三个隐含耦合必须点名：第一，`build.gradle` 无条件写 `mappings("net.fabricmc:yarn:...:v2")` 和 `modImplementation(...)`，而 26.1+ 的 loom 变体**没有 mappings 配置、也没有 modImplementation 配置**[2]；第二，`remapJar` 在 26.1+ 不存在，官方要求改用 `jar`[2]；第三，preprocessor 的 afterEvaluate 钩子会去读 loom 的 mappings provider，因此 **loom 必须先于 preprocess 应用**，现有 `apply plugin: 'fabric-loom'` → `apply plugin: 'com.replaymod.preprocess'` 的顺序是对的，改造时必须保持[3]。

另外 `buildscript.classpath 'fabric-loom:fabric-loom.gradle.plugin:1.0-SNAPSHOT'` 与 plugins 块的 `1.7-SNAPSHOT` 并存，是历史遗留的双声明，升级时应删掉 buildscript 里的那条，否则老坐标会污染 classpath。

## 二、preprocessor：mappings 参数与 link 语义

结论：第三参数是"该节点源码使用的命名命名空间"标签，preprocessor 用它决定 remap 时源/目标 namespace；**它不是"用哪个映射依赖"的开关**，映射依赖仍由各子项目的 loom 配置决定。

### 合法取值（按证据强度排序）

| 取值 | 含义 | 证据 |
|---|---|---|
| `"yarn"` | 节点源码为 Yarn 命名，remap 从 yarn tiny 读取 | 本仓库及大量多版本工程通用[1] |
| `"mojmap"` | 节点源码为 Mojang 官方命名 | preprocessor 上游 2026-07 提交"Workaround Loom bug where all official mappings use the same file"表明官方映射节点是一等公民[1] |
| `""`（空串） | 不参与命名空间 remap，常用于 26.1+ 未混淆节点或纯 common 节点 | 多版本 carpet 类工程对 1.19–1.21.10 全用 `createNode("...", 1_21_10, "")` 并配 `strictExtraMappings = false`[1] |

需要说明的是：preprocessor 的 README 与公开文档**没有给出一份正式的枚举清单**，上表是从上游提交历史与在产工程反推的；`searge` / `notch` 在插件内部存在（给 ForgeGradle 用），但 Fabric 单 loader 项目不需要[1]。c2041a3 这个快照是否已有 `mojmap` 分支的完整支持，**无法从公开提交时间线精确对应**（c2041a3 的提交日期未公开可查），建议按"不支持"做预案、按"支持"做实测。

### link() 跨 mappings 的行为

`link(from, to, mappingFile)` 的语义是：把 `from` 节点生成的源码 remap 成 `to` 节点可编译的名字。当两者 mappings 相同且版本相邻时，可省略 mapping 文件（本仓库 1.21.1→1.21 等就是这么写的）；**当 mappings 不同（yarn→mojmap）或版本跨越较大 API 变化时，必须给出显式 mapping 文件**，否则 remap 阶段会报未映射符号（配合 `strictExtraMappings` 可放宽为警告，但放宽意味着残留 yarn 名直接进入 26.x 编译，必炸）。

上游在 2026-01 提交了 "Add support for unobfuscated versions (via Loom 1.13)"：插件通过反射检测 loom 扩展是否有 `disableObfuscation`，非混淆时 `mappingsProvider` 直接返回 null，remap 走"无映射"路径[1]。这意味着 **26.1+ 节点要能进 preprocessor 链，preprocessor 必须升到该提交之后的快照**（建议直接用上游 master 近期的 `92af997` 或 `d452ef7612` 一类新快照，后者已被搭配 `fabric-loom 1.13-SNAPSHOT` 的多版本工程实际使用[1]），c2041a3 几乎肯定早于该提交（c2041a3 与本仓库 loom 1.7 同时期，而 Loom 1.13 是 2026 年 1 月才有的），因此**必须升级 preprocessor**。

### 对 AltoClef 的直接建议

不要试图把 26.x 直接 `link()` 到 1.21.11 的 yarn 节点。推荐两种方案：

- 方案 A（推荐）：在 1.21.11 节点就把 mappings 切成 `"mojmap"`，`mc12111.link(mc12110, file("versions/mapping-1.21.11-1.21.10.txt"))` 用一份 yarn→mojmap 的全量重命名表（可由 loom `migrateMappings` 的产物 diff 生成）；之后 `mc261.link(mc12111)`、`mc262.link(mc261)`、`mc263.link(mc262)` 因 26.x 名字就是 Mojmap 原名，理论上无需 mapping 文件，只补 API 差异即可。
- 方案 B（保守）：1.21.11 仍 yarn，`mc12111` 与 `mc261` 之间断开 link，`versions/26.3/src/main/java` 放完整覆盖文件（preprocessor 支持整文件 override，且下游会从该文件继续派生[1]）。代价是 26.x 与 1.21.x 源码分叉，改 bug 要改两遍。

无论哪种，26.x 节点的 `createNode` 第三参数建议填 `""`（非混淆，无命名空间），并确认升级后的 preprocessor 对该组合不报错。

## 三、Yarn / Mojmap 可用性与配置

结论：1.21.5–1.21.11 都有 Yarn；26.1/26.2/26.3 **没有也不会有 Yarn**（Fabric 明确宣布 1.21.11 之后停止更新 Yarn 与 Intermediary），且 26.1+ 根本不需要映射[6]。

### Yarn build 号（用于补全 mappingsVersions 表）

| mcVersion | node 键 | Yarn 版本 | 置信度 |
|---|---|---|---|
| 1.21.5 | 12105 | `1.21.5+build.1` | 中（多家多版本工程 versions.json 一致） |
| 1.21.8 | 12108 | `1.21.8+build.1` | 高（Fabric 官方文档 loom-cache 路径直接出现） |
| 1.21.10 | 12110 | `1.21.10+build.2` | 高（Fabric Wiki 迁移文档示例） |
| 1.21.11 | 12111 | `1.21.11+build.3` | 高（Fabric Ravel 迁移文档示例）[6] |
| 26.1 / 26.2 / 26.3 | — | 不存在，改 `loom {}` 无 mappings | 官方确认[2][6] |

1.21.5 的 build.1 来自多个在产多版本项目的 versions.json（同表还给出 Fabric API `0.128.1+1.21.5`），未在 Fabric maven 目录逐条复核到最新 build，落地前建议用 `./gradlew :1.21.5:dependencies` 实拉一次确认；若后续 Yarn 又发更高 build，换号不影响 preprocessor 节点定义。

需要提醒的是 1.21.2/1.21.3、1.21.6/1.21.7、1.21.9 这些"被 Baritone 大版本合并"的小版本，按 BASELINE 的覆盖规则不单独建节点；若 Agent E 决定为协议差异单独建节点，Yarn 号分别为 `1.21.3+build.2`、`1.21.7+build.8`、`1.21.9+build.x`（后者未核实，需实拉）。

### Mojmap 在 loom 1.7-SNAPSHOT 下的配置

混淆版本（≤1.21.11）用 remap 系 loom 时：

```groovy
dependencies {
    mappings loom.officialMojangMappings()          // loom 1.1+；更老 loom 写作 minecraft.officialMojangMappings()
}
```

需要参数名/Javadoc 可叠加 `loom.layered() { officialMojangMappings(); parchment(...) }`。Mojmap 许可证比 Yarn 严格，随产物分发的是 intermediary/原名字节码而非映射文件，通常无碍，但要在 LICENSE 说明里留意[6]。

未混淆版本（26.1+）**不要写 mappings 依赖**，官方明确"26.1 不提供映射，开发者应切到不重映射的 `net.fabricmc.fabric-loom` 插件，删除 mappings 行，把 modImplementation/modCompileOnly/modApi 换成 implementation/compileOnly/api，把 remapJar 换成 jar，access widener 头从 named 改 official"[2]。

因此 `build.gradle` 必须按子项目分支：用 `mcVersion >= 260000` 判定 `unobfuscated`，分别 apply `net.fabricmc.fabric-loom-remap` 或 `net.fabricmc.fabric-loom`，并用 `autoImplementation = { unobfuscated ? implementation(it) : modImplementation(it) }` 之类的包装收敛依赖声明；26.x 分支不注册 `remapJar`/`downgradeJar`/`replaceJar`，`build` 只依赖 `jar`。

## 四、loom 与 preprocessor 版本升级路径

结论：loom 1.7-SNAPSHOT 只够用到 1.21.1 附近；1.21.11 起必须升级，且 1.21.11 与 26.x 用的是**两个不同插件 ID、可共存于同一根工程**。

| 目标 MC | loom 插件 ID | loom 版本 | Gradle | Gradle JVM | 依据 |
|---|---|---|---|---|---|
| ≤1.21.1（现有 12 节点） | `fabric-loom`（legacy） | 保持 1.7-SNAPSHOT 或统一升 1.18-SNAPSHOT | 8.8（若统一升则 9.7.1） | 21（统一升则 25） | 现有工程；[4] |
| 1.21.5–1.21.10 | `net.fabricmc.fabric-loom-remap` | 1.11+（1.21.8 实例用 1.11-SNAPSHOT，需 Gradle 8.14） | ≥8.14 | 21 | 1.21.8 实战记录 |
| 1.21.11 | `net.fabricmc.fabric-loom-remap` | 1.17-SNAPSHOT | 9.5.1+ | 21（用 1.18 则 25） | [4] |
| 26.1 / 26.1.2 | `net.fabricmc.fabric-loom` | 1.17-SNAPSHOT | 9.5.1 | 25 | [4] |
| 26.2 | `net.fabricmc.fabric-loom` | 1.17+ | 9.5.1+ | 25 | 同 26.1 体系 |
| 26.3 | `net.fabricmc.fabric-loom` | 1.17（官方发布时）/ 1.18-SNAPSHOT（当前） | 9.6.0（官方）/ 9.7.1（1.18） | 25 | [4][5] |

关键证据与推论：

- Fabric 官方 26.3 公告："Developers should use Loom 1.17 and Gradle 9.6.0 ... Players should install ... Fabric Loader (currently 0.19.5)"[5]；26.1 公告："use Loom 1.15 and Gradle 9.4.0 ... Minecraft 26.1 requires Java 25 minimum for the Gradle JVM"，并要求插件 ID 从 `fabric-loom` 改为 `net.fabricmc.fabric-loom`[2]。
- Loom 文档明确三插件分工：`net.fabricmc.fabric-loom`（26.1+ 不混淆）、`net.fabricmc.fabric-loom-remap`（≤1.21.11 混淆）、`fabric-loom`（legacy，仅向后兼容）[3]。
- 实测矩阵显示 Loom 1.18-SNAPSHOT + Gradle 9.7.1 + Gradle JDK 25 可同时构建 1.14.4–26.3 全部 44 个 Fabric 版本，只有 bytecode 级别随 MC 变化；并特别注明"Loom 1.18 refuses to run on a Java 21 Gradle JVM even for 1.21.1 projects"[4]。这给了一条**最省事的统一路线**：全项目统一 loom 1.18-SNAPSHOT + Gradle 9.7.1 + JDK 25 跑 Gradle，各子项目按 MC 设 `options.release`，老节点继续 remap 插件、新节点用非 remap 插件。
- 统一路线的代价：老节点（1.16.5 等）在 Loom 1.18 下需回归验证（官方 example-mod 分支声称 1.14.4–1.16.5 可用，但那些分支已全面改 Mojmap，与本仓库 Yarn 源码不通用[4]）；且 jvmdg 要在 JDK 25 上降级 21→8 的 class，需实测。
- 保守路线：老 12 节点维持 loom 1.7 + Gradle 8.8 + JDK 21 不动，新增 1.21.5–1.21.11 用 loom-remap 1.17、26.x 用 loom 1.17，根工程同时声明三个插件 ID（`apply false`）。风险是同一根 Gradle 里多 loom 大版本共存可能类冲突（loom 与 companion 插件的 classloader 隔离不保证），且 preprocessor 要对每个子项目识别不同 loom 扩展——上游 `isObfuscated` 反射逻辑正是为此设计[1]，但仍需实测。

推荐：**先走保守路线把 1.21.11 与 26.3 两个端点打通，再评估是否统一到 loom 1.18**。端点打通前不要动老 12 节点，保证 `git` 上随时可回退到绿色 CI。

preprocessor 版本：升级到上游 master 中"Add support for unobfuscated versions (via Loom 1.13)"之后、且含 "Workaround Loom bug where all official mappings use the same file"（2026-07）的快照[1]；Fallen-Breath fork 的 `d452ef7612` 有在产多版本工程配合 loom 1.13 使用的实例，可作为备选（该 fork 额外修了 ExtraMapping 覆盖原类映射的 bug）[1]。 jitpack 解析方式（`useModule("com.github.replaymod:preprocessor:${requested.version}")`）不变。

## 五、Java 25 与 release / jvmdowngrader / CI 的冲突解法

结论：不要全局抬到 25，也不要全局保留 21；按子项目动态设定，并让 **Gradle 自身跑在 JDK 25**（因为 Loom 1.17/1.18 与 Gradle 9.x 要求），这与"被编译字节码版本"是两件独立的事[2][4]。

### 按子项目动态设置

```groovy
def mcVersionInt = ...                       // 260300 for 26.3（见 R6）
def unobfuscated = mcVersionInt >= 260000
def javaForMc = mcVersionInt >= 260000 ? JavaVersion.VERSION_25
              : mcVersionInt >= 12005 ? JavaVersion.VERSION_21
              : mcVersionInt >= 11700 ? JavaVersion.VERSION_17
              : JavaVersion.VERSION_1_8

sourceCompatibility = javaForMc
targetCompatibility = javaForMc
tasks.withType(JavaCompile).configureEach { options.release = javaForMc.majorVersion.toInteger() }
jvmdg { downgradeTo = javaForMc }            // 26.x 下等于不降级
```

`getJavaVersion()` 现有上限 21 的分支要扩成上表；`replaceJar` 里 `if (getJavaVersion() == targetCompatibility) return` 的短路在 26.x 上天然成立（两者都是 25），但更干净的做法是 26.x 子项目**根本不注册** downgradeJar/replaceJar，`build.dependsOn jar` 即可——26.x 的运行时就是 Java 25，把 MC 调用降级到 21 毫无意义，且 jvmdg 1.2.2（本仓库插件版本）对 major 69（Java 25）类的读取支持未见官方声明，属未验证项，不应押注。

老节点（≤1.21.11）继续 `shadowJar → remapJar → downgradeJar → replaceJar`，`options.release = 21` + jvmdg 降到 21/17/8 的现有行为保持不变；唯一变化是 Gradle JVM 从 21 变 25，需确认 jvmdg 1.2.2 在 JDK 25 上能加载（若失败，把 jvmdg 升到更新版本，或老节点单独用 JDK 21 跑 Gradle——后者与"统一 loom 1.18"互斥，故推荐保守路线时老节点仍用 JDK 21）。

### CI 矩阵

| 作业 | JDK（Gradle JVM） | 覆盖节点 |
|---|---|---|
| legacy | 21 | 1.16.5–1.21.1（现有 4 个验证节点 + 新增 1.21.5/1.21.8/1.21.10/1.21.11） |
| modern | 25 | 26.1 / 26.2 / 26.3 |

矩阵项改为 `include` 形式，每项带 `jdk` 字段，`actions/setup-java` 用 `matrix.jdk`，`./gradlew ":${{ matrix.version }}:build"` 不变。注意 Gradle 配置阶段会配置所有子项目，若 26.x 子项目在 JDK 21 下被配置会直接失败（Loom 非混淆插件要求 25），因此 **legacy 作业也建议使用 `--configure-on-demand` 或把 26.x 子项目放到独立 settings/include 条件里**（例如按 `-Ptarget=modern` 仅 include 26.x），否则单 JDK 21 的 legacy 作业会在配置期崩。这是本次改造最容易被忽略的坑。

IDE：IntelliJ ≥2025.3 才有完整 Java 25 / mixin 支持[2]；开发者本机需同时装 JDK 21 与 25，Gradle JVM 指向 25。

## 六、fabric-loader 0.16.2 → 0.19.5 与 Fabric API 对应

结论：loader 0.19.5 是当前覆盖 1.14.4–26.3 全区间的事实标准版本，官方 example-mod 全部分支统一使用它[4][5]；但"统一升 loader"对老节点是**行为变更而非必需**，建议分两步走。

| MC | 推荐 loader | Fabric API | 备注 |
|---|---|---|---|
| 1.16.5 | 0.16.2（保持）或 0.19.5 | 0.42.0+1.16（现有） | 0.19.5 对 1.16.5 可用[4]，但需回归 mixin/refmap |
| 1.21.1 | 0.16.2 → 0.19.5 | 0.116.17+1.21.1（0.19.5 实测组合） | 现有 0.110.0+1.21.1 可留 |
| 1.21.5 | 0.16.14+ | 0.128.1+1.21.5 | 与 Yarn 1.21.5+build.1 同批 |
| 1.21.8 | 0.16.14+ | 0.129.0+1.21.8 | 实战记录 Loader 0.16.14 可跑 |
| 1.21.10 | 0.17+（loom-remap 1.17） | 0.138.4+1.21.10 | 1.21.10 实例用 loom-remap 1.17 + JDK 21 |
| 1.21.11 | 0.17+ | 以 fabricmc.net/develop 当期为准（未逐条核实） | Java 21，仍混淆 |
| 26.1 / 26.1.2 | 0.18.4（发布时）→ 0.19.5 | 0.154.0+26.1.2（loom 1.17 组合） | Java 25，非 remap [2] |
| 26.2 | 0.19.x | 以 develop 站为准（未核实） | Java 25 |
| 26.3 | 0.19.5（与 26.3 fork 一致） | 0.161.0+26.3 | loom 1.17/Gradle 9.6.0 [5] |

要点：

- loader 与 Fabric API **没有严格一一对应**，API 的版本号后缀是 MC 版本，loader 是独立轴；真正的约束是"loader ≥ API 所需最低版本"且"loom 版本能处理该 loader"。0.19.5 与 loom 1.18-SNAPSHOT / Gradle 9.7.1 是被实测过的组合[4]。
- 26.1 起 Fabric API 不再提供 `fabric` mod id（改为 `fabric-api`），`fabric-convention-tags-v1`、`fabric-loot-api-v2`、`HudRenderCallback` 被移除，`ItemGroupEvents` → `CreativeModeTabEvents`[2]；`fabric.mod.json` 的依赖声明与 Agent G 的源码都要跟着改。
- 26.x 用 `implementation` 而非 `modImplementation` 引入 Fabric API 与 MixinExtras（非 remap 世界里没有 mod-* 配置）[2]；MixinExtras 需换 26.x 专用构建（普通 0.3.5 是 yarn/remap 产物），具体版本号未核实，落地时从 Fabric maven 取 26.3 对应产物。
- Baritone 26.3 fork 声明的 NeoForge 26.3.0.0-beta 与本仓 fabric-only 定位无关；Forge 26.3 loader 未发布，故本轮不建 forge 节点，与 BASELINE 的 fabric-only 口径一致。

## 七、最小改造步骤序列（含风险与回退）

下面的顺序按"先保住绿色、再逐个端点打通、最后统一"排列，每步都可独立回退（每步一个 commit，分支 `agent/C-buildchain`）。

| # | 动作 | 涉及文件 | 主要风险 | 回退 |
|---|---|---|---|---|
| 1 | 升级 preprocessor 到支持 Loom 1.13/非混淆的新快照；老 12 节点先只换版本不换语义 | root.gradle.kts、settings.gradle.kts | 新快照 remap 行为变化导致老节点生成源码不同 | 版本号回退 c2041a3，CI 老节点全绿即验证通过 |
| 2 | 把 `build.gradle` 拆成 `unobfuscated` 分支：按 mcVersion 选 loom 插件 ID、mappings 依赖、mod-*/普通配置、remapJar/jar | build.gradle、root.gradle.kts | 多 loom 大版本同根 classloader 冲突 | 先只加 26.3 单节点试编译；失败则改独立 Gradle build（included build） |
| 3 | 加 1.21.5 / 1.21.8 / 1.21.10 三个 yarn 节点与映射表、API 表条目 | 四个构建文件 | Yarn build 号或 API 版本拉不到 | 逐个 `./gradlew :x:build` 验证，坏的节点先不进 settings include |
| 4 | 1.21.11 节点切 Mojmap（方案 A）或断开 link 用整文件 override（方案 B），生成 mapping 文件 | root.gradle.kts、versions/mapping-*.txt | yarn→mojmap remap 残留、Mixin target 未迁移 | 方案 B 兜底；`strictExtraMappings=false` 仅作临时手段 |
| 5 | 加 26.1 / 26.2 / 26.3 节点（`createNode(..., "")`），loom 1.17/1.18 + `options.release=25`，跳过 downgrade | 四个构建文件 | Java 25 工具链、MixinExtras/Fabric API 26.x 产物 | 26.x 子项目从 settings include 中注释掉即回到 1.21.11 顶端 |
| 6 | `getJavaVersion()` 扩到 25、按子项目设 release；26.x 不注册 downgradeJar/replaceJar | build.gradle | jvmdg 在 JDK 25 上加载失败 | 老节点维持 JDK 21 + 独立 include 组 |
| 7 | Gradle wrapper → 9.6.0（loom 1.17）或 9.7.1（loom 1.18）；`buildscript` 里的 loom 1.0-SNAPSHOT classpath 删除 | gradle-wrapper.properties、build.gradle | 老节点在 Gradle 9 下插件（shadow 8.1.1、jvmdg 1.2.2）不兼容 | shadow 升 8.3+、jvmdg 升版；仍失败则走"双 wrapper / included build"隔离 |
| 8 | loader 统一 0.19.5、Fabric API 按表更新；26.x `fabric.mod.json` 依赖改 `fabric-api` | gradle.properties、build.gradle、各 versions 资源 | 老节点 loader 0.19.5 与旧 API 组合运行时回归 | 老节点保留 0.16.2，仅新节点用 0.19.5（loader 版本可按子项目覆盖） |
| 9 | CI 改双 JDK 矩阵 + 按组 include，产物命名 `altoclef-<mc>-<ver>.jar` | .github/workflows/build.yml | JDK 21 作业配置阶段碰到 26.x 子项目即失败 | legacy 作业加 `-Ptarget=legacy` 只 include 老节点 |
| 10 | 全量 `./gradlew build` + 每节点 `runClient` 冒烟 | — | 编译过但运行时 Mixin/资源错 | 逐节点二分定位 |

### 已识别的具体风险

- R1 多 loom 大版本（1.7 / 1.17-remap / 1.17-nonremap）在同一根工程共存， Gradle 配置期可能类加载冲突；兜底是把 26.x 拆成 included build 或独立仓库子目录，用 `includeBuild` 复用根插件。
- R2 preprocessor c2041a3 不认识非混淆 loom 扩展 → 26.x 节点 remap 阶段抛 `UnsupportedLoom`；必须升 preprocessor（第 1 步）。
- R3 `options.release = 21` 全局写死会让 26.x 源码里的 Java 25 特性（若 Baritone 26.x 用了）编译失败；必须按子项目设（第 6 步）。
- R4 Gradle 9.x 与 shadow 8.1.1 / jvmdg 1.2.2 的兼容性未实测，是第 7 步的主要返工点。
- R5 1.21.11 的 Yarn 虽存在（build.3），但若 1.21.11 就用 Yarn、26.x 用 Mojmap，跨映射 link 需要一张全量重命名表，工作量被低估；故推荐 1.21.11 即切 Mojmap。
- R6 `mcVersion` 拼装：`"26.3".tokenize('.')` → `major=26, minor=3, patch=''` → `2603`，而 `getJavaVersion()` 的阈值是 `12006`/`11700` 这套"1.x.y"编码，`2603 < 12006` 会被判定成 Java 8！**这是现有代码直接加 26.x 节点会静默出错的头号 bug**。必须把版本号解析改成语义化（如 `major*10000 + minor*100 + patch`，26.3 → 260300，1.21.11 → 12111 保持兼容或统一改 121100 并同步改所有阈值与 preprocessor 节点的 int 值）。注意 preprocessor 节点的 int（`12101` 等）与 build.gradle 的 `mcVersion` 是两套编码，`//#if MC>=` 宏用的是前者，改编码要同步 `src/main` 里所有宏，成本较高——**建议 preprocessor 节点继续用 5 位 `1.x.y` 编码（26.3 用 `26030` 或另定，只要单调递增且不撞 12111 即可），只修 build.gradle 里的 `mcVersion` 解析**，并在 `src/main` 统一加 `//#if MC>=26000` 一类新阈值（需 Agent G 配合）。
- R7 Fabric API 1.21.11 / 26.2 的精确版本号本轮未逐条核实，落地以 https://fabricmc.net/develop 与 maven.fabricmc.net 目录为准。
- R8 Baritone 各版本 jar 是否都已按 `cabaletta:baritone-unoptimized-fabric:<project.name>` 发布到 MiranCZ maven（目录 403）——属 Agent D 范围，但构建链需预留"本地 flatDir / 自建 maven"开关，现有 `-Paltoclef.development` 分支已具备，建议扩展为 `-Pbaritone.repo=local|remote`。

## 八、给后续 Agent 的接口约定

- Agent E（节点与 mapping 表）：节点 int 编码沿用现有 5 位 `1.x.y` 风格，26.x 建议 `26010 / 26020 / 26030`（单调且大于 12111），并在 `src/main` 宏中统一使用；`mappingsVersions` 表 26.x 项填 `null` 而不是字符串，build.gradle 据此跳过 mappings 依赖。
- Agent G（源码适配）：26.x 分支需按 Mojmap 命名书写，Mixin target 用官方类名，`@Mixin(remap = false)` 在 26.x 非混淆世界默认即可；`fabric.mod.json` 依赖 id 改 `fabric-api`，`depends.minecraft` 写 `"~26.3"`。
- Agent F（CI）：legacy/modern 两组，modern 必须 JDK 25 + Gradle 9.x；legacy 组加 `-Ptarget=legacy` 避免配置期加载 26.x 子项目。
- Agent D（产物）：baritone 坐标按 `project.name` 取，26.x 若 baritone 26.3 fork 未发 maven，走 flatDir `../baritone/dist`。

## 引用来源

[1] https://github.co.uk/ReplayMod/preprocessor
> "build.gradle.kts ... Add support for unobfuscated versions (via Loom 1.13)"; "Workaround Loom bug where all official mappings use the same file"

[2] https://fabricmc.net/2026/03/14/261.html
> "Developers should use Loom 1.15 and Gradle 9.4.0 (at the time of writing) ... Minecraft 26.1 requires Java 25 minimum for the Gradle JVM."

[3] https://docs.fabricmc.net/1.21.11/develop/loom/
> "net.fabricmc.fabric-loom, for non-obfuscated versions (Minecraft 26.1 or newer); net.fabricmc.fabric-loom-remap, for obfuscated versions (Minecraft 1.21.11 or older); fabric-loom (legacy)"

[4] https://spicesfire.com/blog/porting-a-fabric-mod-to-minecraft-26-3
> "Loom 1.18 refuses to run on a Java 21 Gradle JVM even for 1.21.1 projects"; "All of them use Fabric Loader 0.19.5, Loom 1.18 and Gradle 9.7.1, so Gradle needs JDK 25."

[5] https://fabricmc.net/2026/09/15/263.html
> "Developers should use Loom 1.17 and Gradle 9.6.0 (at the time of writing) to develop mods for Minecraft 26.3. Players should install the latest stable version of Fabric Loader (currently 0.19.5)."

[6] https://fabricmc.net/2025/12/05/12111.html
> "No, the plan is to stop updating Yarn and Intermediary after 1.21.11. Modders should begin migrating to Mojang Mappings as soon as possible."

[7] https://docs.fabricmc.net//26.1.2/develop/porting
> "At the top of build.gradle, change the version of Loom you are using from id \"fabric-loom\" to id \"net.fabricmc.fabric-loom\". ... Set Java compatibility to 25 instead of 21. Replace any mentions of remapJar with jar."
