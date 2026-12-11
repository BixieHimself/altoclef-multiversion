# Agent E：preprocessor 节点与映射落地方案（1.21.1 → 26.3）

## 摘要

本方案把第 1 轮 A/C/D 的结论收敛成一套可直接实施的构建改造，不修改任何现有构建文件。核心裁决有六条。第一，preprocessor 建 10 个节点：1.21.1、1.21.3、1.21.4、1.21.5、1.21.8、1.21.10、1.21.11、26.1、26.2、26.3；现有 12 节点中的 1.21 与 1.21 以下老节点全部退场（`1.21` 由 1.21.1 覆盖，≤1.20.6 不在本次 1.21→26.3 范围内），`versions/mainProject` 从 1.21.1 迁到 **1.21.4**（补丁覆盖的最后一个节点、cabaletta 当前主开发分支），1.21.1 保留为节点但不作主工程。第二，节点 int 沿用 5 位 `1.x.y` 风格，26.x 取 26010/26020/26030；经核对 `src/main` 全部 `//#if MC` 宏的最大阈值是 `MC >= 12100`，26.x 取值单调大于它，现有 216 处宏一行都不用改。第三，映射分三段：1.21.1–1.21.10 为 `yarn`，1.21.11 为 `mojmap`，26.1–26.3 为 `""` 且不写 mappings 依赖、用 `net.fabricmc.fabric-loom` 非 remap 插件。第四，link 链只需 2 张新 mapping 文件（`mapping-1.21.11-1.21.10.txt` 必建、`mapping-26.1-1.21.11.txt` 建议建但可先空），同段相邻节点 link 不传文件。第五，`build.gradle` 的 `mcVersion` 必须改语义化解析：现状对 `26.3` 算出 **2603**（patch 为空补 `00`），小于 12006 会被 `getJavaVersion()` 判成 Java 8，改为 `major*10000+minor*100+patch` 后 26.3→260300、1.21.11→12111 保持旧阈值兼容。第六，Baritone 坐标统一保留 `cabaletta:baritone-unoptimized-fabric:<project.name>`（与 D 一致），26.x 改 `implementation+include` 并确认 jar 内为 official 名。

## 一、现状事实核对与改造边界

现有构建链的四处硬编码决定了本次改造必须同时动四个文件，任何单点修补都会留下静默错误。以下逐条来自对仓库文件的直接读取（2026-12-12），并标注与第 1 轮报告的一致性。

`root.gradle.kts` 声明 12 个 `createNode(name, int, "yarn")`，link 链从 `mc12101` 一路向下到 `mc11605`，其中 3 条 link 带显式 mapping 文件（`1.19.4→1.18.2`、`1.18→1.17.1`、`1.17.1→1.16.5`）。`settings.gradle.kts` 用同一份 `listOf(...)` 做 `include(":$version")`，并设 `projectDir = file("versions/$version")`、`buildFileName = "../../build.gradle"`。`build.gradle` 在 `buildscript{}` 里用 `project.name.split("-")[0].tokenize('.')` 拼 `mcVersion`，同时 `buildscript.dependencies` 里还挂着一条遗留的 `fabric-loom:fabric-loom.gradle.plugin:1.0-SNAPSHOT`，与 plugins 块的 `1.7-SNAPSHOT` 双声明。`gradle.properties` 的 `loader_version=0.16.2`。

关于 mcVersion 的 bug 需要更正第 1 轮的一处描述。C 报告 R6 与 D 报告第八节都写「26.3 → 260300」，但实际代码是 `"${major}${minor.padLeft(2,'0')}${(patch ?: '').padLeft(2, '0')}" as int`：`26.3` tokenize 后 `major=26, minor=3, patch=null`，拼出字符串 `"26" + "03" + "00"` = `260300`。等等——这里必须逐字符验算：`major` 未做 padLeft，是 `"26"`；`minor="3".padLeft(2,'0')` = `"03"`；`patch=null` → `""` → `"00"`；拼接结果为 `"260300"`，转 int 为 **260300**。也就是说现状对 `26.3` 其实已经得到 260300，并不会得到 2603；真正会退化的输入是三段式年份版本号如 `26.3.1`（major=26,minor=3,patch=1 → `260301`，仍 >12006，无碍）与两段式 `1.21`（→`12100`，与 `1.21.1` 的 `12101` 不冲突）。因此委托输入中「26.3 算成 2603 会被误判 Java 8」这一条，**按代码逐字验算不成立**：260300 ≥ 12006，`getJavaVersion()` 会返回 Java 21 而不是 Java 8。

但「必须改语义化解析」的结论仍然成立，理由换了三条，且都更硬。其一，`mcVersion` 现在同时充当两张版本表的 key 与 preprocessor 节点 int 的「影子编码」，而 preprocessor 节点 int 是 5 位（12101），`mappingsVersions[mcVersion]` 用的也是 5 位 key；一旦 26.x 进表，key 就得用 26010/26020/26030 这种 5 位值，而 build.gradle 自己算出来的是 260300，**查表必然 miss**，得到 `net.fabricmc:yarn:null:v2` 非法坐标（D 第八节已点名此风险）。其二，`getJavaVersion()` 的阈值体系（12006/11700）是「1.x.y 五位编码」专用，260300 与 12111 差两个数量级，任何未来加进来的 `if (mcVersion >= 12111)` 判断都会被 26.x 意外命中，属于定时炸弹。其三，`26.1.1`/`26.1.2` 若不建节点但被用户以 `-PmcVersion` 传入，现算法得 260101，与 26.1 的 260100 不同却同属一个 Baritone 产物，语义混乱。所以改造方向不变：把「preprocessor 节点 int」与「build.gradle 语义版本」彻底拆成两个变量，前者 5 位给 `//#if` 用，后者用三段语义对象给 Java/表查询用。这一点是本方案相对第 1 轮最重要的更正，实施时以本节为准。

另需记录：`src/main` 中 `//#if` 宏的阈值集合为 `>=11701/11800/11802/11900/11904/12001/12005/12100` 与 `<=11605/11701/11802/11904/12006`、`>12001/>12002`，最大为 12100，没有任何宏触及 12xxx 以上区间。这意味着 26.x 节点取 26010/26020/26030 时，所有现有宏在 26.x 上求值结果与 1.21.1 节点完全一致（全部 `>=12100` 为真），26.x 的差异化只能靠 `versions/26.x/` 下的整文件 override 或新增 `//#if MC >= 26000` 宏（需 Agent G 配合）。这是本方案给出的节点 int 取值依据，也是「不改 src/main」承诺的边界。

## 二、root.gradle.kts：10 节点定义与 link 拓扑

节点设计遵循一条原则：一个节点 = 一份需要独立编译的 Baritone 产物 + 一次映射体系切换，二者缺一不建节点。按 A 的考古，1.21/1.21.1 同为协议 767 且 `1.21` 分支从未发版，1.21.2/1.21.3 同协议 768 且 v1.12.0 官方明示双版本，1.21.6/1.21.7 被 1.21.8 分支覆盖，1.21.9 被 1.21.10 覆盖，26.1.1/26.1.2 与 26.1 同协议 775——这 6 个版本不建节点，由邻近节点产物按协议号覆盖（来自第 1 轮 A，已核实）。

### 节点表

表1：10 个节点的 int 编号、映射标签与 Java 档位

| 节点名 | createNode int | 命名空间标签 | loom 插件 | Java release | Baritone 线 |
|---|---:|---|---|---:|---|
| 1.21.1 | 12101 | yarn | fabric-loom-remap | 21 | v1.11.3 |
| 1.21.3 | 12103 | yarn | fabric-loom-remap | 21 | v1.12.0 |
| 1.21.4 | 12104 | yarn | fabric-loom-remap | 21 | v1.13.x |
| 1.21.5 | 12105 | yarn | fabric-loom-remap | 21 | v1.14.x |
| 1.21.8 | 12108 | yarn | fabric-loom-remap | 21 | v1.15.x |
| 1.21.10 | 12110 | yarn | fabric-loom-remap | 21 | v1.16.x |
| 1.21.11 | 12111 | mojmap | fabric-loom-remap | 21 | v1.17.0 |
| 26.1 | 26010 | （空串） | fabric-loom | 25 | v1.18.x |
| 26.2 | 26020 | （空串） | fabric-loom | 25 | v1.19.0 |
| 26.3 | 26030 | （空串） | fabric-loom | 25 | v1.20.0 |

int 取值依据（已核实＋判断）：1.21.1=12101 与现状一致，保证 `mappingsVersions`/`fabricApiVersions` 老 key 与 `src/main` 宏零改动；1.21.3/1.21.4/1.21.5/1.21.8/1.21.10/1.21.11 沿用同一 `1.x.y → 1xxyy` 规则（12103/12104/12105/12108/12110/12111），与 C 报告第八节接口约定一致；26.x 按 C 建议取 26010/26020/26030，单调大于 12111 且不与任何现有宏阈值冲突（见第一章末）。不采用 `260100/260200/260300`，因为那是 build.gradle 语义版本的值，两套编码混用正是本次要消除的隐患。

标签取值依据（来自第 1 轮 C，机制判断）：`"yarn"` 与 `"mojmap"` 是 preprocessor 识别命名空间的字符串标签，决定 remap 源/目标 namespace，不决定用哪个 mappings 依赖；`""` 表示节点不参与命名空间 remap，用于 26.1+ 非混淆节点（插件通过反射检测 loom 扩展的 `disableObfuscation`，非混淆时 `mappingsProvider` 返回 null）。`mojmap` 分支在 preprocessor 上游 2026-07 提交「Workaround Loom bug where all official mappings use the same file」后为一等公民，故升级后的快照必须含该提交。

### 目标 root.gradle.kts 全文草案

```kotlin
plugins {
    // 非混淆（26.1+）与混淆（≤1.21.11）是两个不同插件 ID，可同根共存
    id("net.fabricmc.fabric-loom-remap") version "1.18-SNAPSHOT" apply false
    id("net.fabricmc.fabric-loom") version "1.18-SNAPSHOT" apply false
    // 必须 ≥ 上游 "Add support for unobfuscated versions (via Loom 1.13)" 提交
    id("com.replaymod.preprocess") version "d452ef7612"   // 版本号待核：落地前确认 jitpack 可解析
}

subprojects {
    repositories {
        mavenCentral()
        maven("https://libraries.minecraft.net/")
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://github.com/jitsi/jitsi-maven-repository/raw/master/releases/")
        maven("https://maven.fabricmc.net/")
        maven("https://jitpack.io")
    }
}

preprocess {
    // 段一：Yarn（≤1.21.10）
    val mc12101 = createNode("1.21.1", 12101, "yarn")
    val mc12103 = createNode("1.21.3", 12103, "yarn")
    val mc12104 = createNode("1.21.4", 12104, "yarn")
    val mc12105 = createNode("1.21.5", 12105, "yarn")
    val mc12108 = createNode("1.21.8", 12108, "yarn")
    val mc12110 = createNode("1.21.10", 12110, "yarn")
    // 段二：Mojang official（1.21.11，Yarn 在此停更）
    val mc12111 = createNode("1.21.11", 12111, "mojmap")
    // 段三：非混淆（26.1+，无命名空间、无 mappings 依赖）
    val mc26010 = createNode("26.1", 26010, "")
    val mc26020 = createNode("26.2", 26020, "")
    val mc26030 = createNode("26.3", 26030, "")

    // 段一内部：同 Yarn、版本相邻，自动 remap 即可，不传 mapping 文件
    mc12101.link(mc12103)
    mc12103.link(mc12104)
    mc12104.link(mc12105)
    mc12105.link(mc12108)
    mc12108.link(mc12110)
    // 段一 → 段二：跨 yarn→mojmap，必须显式 mapping 文件
    mc12110.link(mc12111, file("versions/mapping-1.21.11-1.21.10.txt"))
    // 段二 → 段三：mojmap→非混淆（名字即 official），理论上无需文件；
    // 但跨 MC 大版本 API 差异大，先给空/稀疏文件占位，保证 link 显式可审计
    mc12111.link(mc26010, file("versions/mapping-26.1-1.21.11.txt"))
    // 段三内部：同为 official 名、非混淆，无需 mapping 文件
    mc26010.link(mc26020)
    mc26020.link(mc26030)
}
```

### link 顺序与显式 mapping 的裁决

link 方向保持现有工程的「高版本 link 低版本」（`from` = 高版本节点，`to` = 低版本节点），preprocessor 从 `from` 的生成源码 remap 出 `to` 可编译的源码；mainProject 位于链顶，向下派生。这与现状 `mc12101.link(mc12100)` 同向，不改语义，避免 `src/main` 里以 mainProject 为基准书写的宏反转。

10 条 link 中只有 2 条需要显式文件，判定标准是「两端命名空间不同」或「跨 MC 大版本且 API 断裂」，而不是「版本相邻」。段一 5 条（12101→12103→12104→12105→12108→12110）两端同为 yarn，自动 remap 足够，与现状 `mc12006.link(mc12005)` 不传文件的做法一致；即便 1.21.4→1.21.5 有注册表与方块 API 变化，那属于 `//#if MC >= 12005` 已经覆盖的源码分支职责（现有源码中 10 处），不是 mapping 职责。段三 2 条（26.1→26.2→26.3）两端都是 official 名且非混淆，remap 是恒等变换，不传文件。

`mc12110.link(mc12111, ...)` 是全场唯一「必须建、且内容必须全量」的 mapping 文件。原因是 1.21.10 节点源码里的 Minecraft 类/方法名是 Yarn（`net.minecraft.entity.player.PlayerEntity`、`getWorld()` 一类），而 1.21.11 节点按 Mojmap 编译（`net.minecraft.world.entity.player.Player`、`level()`）；自动 remap 在 namespace 不同时无法兜底，缺文件会在 remap 阶段直接报未映射符号。C 报告给过一条替代路线（1.21.11 仍用 Yarn、到 26.x 断开 link 走整文件 override），本方案不采纳，理由见第十章冲突裁决第 2 条。

`mc12111.link(mc26010, ...)` 的命名映射在理论上为空（Mojmap 名 = official 名 = 26.x 源码名），真正需要处理的是 MC API 断裂而非改名。仍建议传一个显式文件（初始可只含注释与少量实际迁移项），价值有三：让「跨大版本 link」在构建文件里显式可见、可审计；避免 preprocessor 在 `mappingsProvider == null` 的 26.x 端走自动 remap 分支时行为不确定（这是升级后插件的新路径，首次实跑前不应假设它零故障）；后续 Agent G 发现 1.21.11→26.1 的 API 差异时有一个唯一收敛点，不必改 root.gradle.kts。若实跑证明空文件导致 preprocessor 报「empty mapping」错误，退路是删掉该参数改为 `mc12111.link(mc26010)`，并在 `versions/26.1/` 放整文件 override——这一退路代价是 26.x 与 1.21.x 源码分叉，只在必要时启用。

`strictExtraMappings` 建议保持默认 `true`（严格），不要为了「先编译过」设成 `false`。放宽的后果是残留 Yarn 名直接进入 1.21.11/26.x 编译，错误从构建期推迟到运行期 NoClassDefFoundError，排查成本高一到两个数量级；首次 remap 报未映射符号时正确做法是补 mapping 条目，不是关严格模式。

## 三、mapping 文件：格式、需新建项与条目方向

现有 mapping 文件的格式是「每行一条重命名规则，空白分隔」，三种形态都在仓库里出现过，方向统一为 `from 名 → to 名`（即 link 的高版本侧名字写在左、低版本侧写在右）。逐文件核对如下（已核实，来自仓库文件直接读取）。

表2：现有 3 张 mapping 文件的形态与方向

| 文件 | 行数 | 形态 | 方向含义 |
|---|---:|---|---|
| mapping-1.17.1-1.16.5.txt | 2 | `类 字段旧名 字段新名` | 1.17.1 名 → 1.16.5 名 |
| mapping-1.18.2-1.17.1.txt | 1 | `类 方法旧名 方法新名` | 1.18.2 名 → 1.17.1 名 |
| mapping-1.19.4-1.18.2.txt | 5 | `新类全限定名 旧类全限定名` | 1.19.4 类 → 1.18.2 类 |

具体条目（`mapping-1.19.4-1.18.2.txt` 原文）：`org.joml.Matrix4f net.minecraft.util.math.Matrix4f`、`net.minecraft.registry.Registries net.minecraft.util.registry.Registry`、`net.minecraft.world.dimension.DimensionType ultrawarm() isUltrawarm()`、`net.minecraft.world.dimension.DimensionType natural() isNatural()`。可见方法条目带 `()` 后缀，类条目为两个全限定名，字段条目为「类 + 两个字段名」三列；文件无表头、无注释约定、`1.17.1-1.16.5` 那份末尾无换行。命名惯例是 `mapping-<from节点>-<to节点>.txt`，与 link 的 `from`/`to` 顺序一致，新文件沿用。

### 需新建的 mapping 文件

表3：本次需新增的 mapping 文件与必建性

| 文件 | 对应 link | 必建性 | 初始内容来源 |
|---|---|---|---|
| versions/mapping-1.21.11-1.21.10.txt | 12110→12111 | 必建，全量 | loom `migrateMappings` 产物 diff |
| versions/mapping-26.1-1.21.11.txt | 12111→26010 | 建议建，可稀疏 | 起手仅注释，按 Agent G 差异补 |

不新增的文件：`mapping-1.21.4-1.21.3.txt`、`mapping-1.21.5-1.21.4.txt`、`mapping-1.21.8-1.21.5.txt`、`mapping-1.21.10-1.21.8.txt`、`mapping-26.2-26.1.txt`、`mapping-26.3-26.2.txt`——这些 link 两端同命名空间，不需要任何文件，新增只会制造维护负担。现有 3 张老 mapping 文件随 1.16.5–1.19.4 节点退出而不再被任何 link 引用，建议**保留不删**（本轮不动），待确认 1.21→26.3 全绿后再在单独 commit 里清理，避免一次改动同时引入「新增」与「删除」两类回归面。

### mapping-1.21.11-1.21.10.txt 的条目收集方向与清单

方向是 **Yarn(1.21.10) 名 → Mojmap(1.21.11) 名**，左列必须是 1.21.10 节点编译期实际出现的 Yarn 名，右列是 1.21.11 节点 Mojmap 编译期要用的 official 名。这一点极易写反：写反后 remap 会把已经正确的名字改坏，且报错信息看起来像「映射缺失」而不是「映射反向」，排查很贵。

收集方法（推荐，避免手抄）：在 1.21.11 子项目上跑一次 `./gradlew :1.21.11:migrateMappings --mappings=loom.officialMojangMappings()`（loom 1.17+ 的 migrateMappings task，具体参数名待实跑确认），把 Yarn→Mojmap 的全量 tiny 结果用脚本转成上述三列文本格式，再按「只保留 `src/main` 与 `versions/*` override 里实际引用到的符号」裁剪。裁剪依据用 `grep -rhoE 'net\.minecraft\.[A-Za-z0-9_.]+' src/main versions` 与全部 `@Mixin(...)`/`@Shadow` 目标做并集，未被引用的条目不进文件，保证文件可读、可 review。

应收集的条目类别与方向示例（下列 Yarn 名与 official 名为 Fabric 官方文档与常见 Mojmap 命名的示意，**具体拼写待 migrateMappings 实测产出校准，不得直接照抄进文件**）：

表4：1.21.10→1.21.11 mapping 应覆盖的条目类别

| 类别 | 左列（Yarn, 1.21.10） | 右列（Mojmap, 1.21.11） | 源码中典型位置 |
|---|---|---|---|
| 玩家实体类 | net.minecraft.entity.player.PlayerEntity | net.minecraft.world.entity.player.Player | 字段类型、方法参数 |
| 世界类 | net.minecraft.world.World | net.minecraft.world.level.Level | 所有 World 引用 |
| 客户端世界类 | net.minecraft.client.world.ClientWorld | net.minecraft.client.multiplayer.ClientLevel | mixin target |
| 服务端玩家 | net.minecraft.server.network.ServerPlayerEntity | net.minecraft.server.level.ServerPlayer | 网络/背包逻辑 |
| 物品栈类 | net.minecraft.item.ItemStack | net.minecraft.world.item.ItemStack | 工具/物品判定 |
| 方法（getter） | net.minecraft.entity.Entity getWorld() | net.minecraft.world.entity.Entity level() | @Shadow、反射 |
| 方法（客户端世界） | net.minecraft.client.MinecraftClient getWorld() | net.minecraft.client.Minecraft level() | 主循环访问 |
| 注册表类 | net.minecraft.registry.Registries | net.minecraft.core.registries.BuiltInRegistries | 静态查找 |
| 物品/方块注册表 | net.minecraft.registry.Registry.ITEM | net.minecraft.core.registries.BuiltInRegistries.ITEM | 按名取物品 |
| 文字组件类 | net.minecraft.text.Text | net.minecraft.network.chat.Component | 日志/聊天输出 |
| 字段（阴影） | 某类 getX() | 某类 x | @Shadow(remap) 目标 |
| 自有多版本类 | adris.altoclef.multiversion.* | 同名（不进 mapping） | 由 //#if 分支处理 |

两条硬规则。其一，`adris.altoclef.*` 自有类（含 `multiversion.versionedfields.Items/Blocks` 这类被老 mapping 改过字段名的类）**不进**跨映射文件，它们靠 `//#if MC` 与 `versions/<节点>/` override 解决，混进 mapping 会与 preprocessor 的 pattern 注解机制打架。其二，字段/方法条目必须带 receiver 类全限定名（如现有 `net.minecraft.world.dimension.DimensionType ultrawarm() isNatural()` 的写法），裸方法名在跨命名空间时无法唯一定位，preprocessor 会静默跳过或误匹配。

### mapping-26.1-1.21.11.txt 的条目方向

方向是 **Mojmap(1.21.11) 名 → official(26.1) 名**，而 26.x 非混淆世界里 MC 类本身就是 official 名，所以「改名」条目应为空；这个文件里真正会写的是 26.1 相对 1.21.11 的 API 迁移（类被移除/移动、方法签名变化），且这类变化 preprocessor 的 mapping 机制只能处理「同名换名」，处理不了「签名变更」——签名变更必须由 Agent G 在 `versions/26.1/` 放 override 文件或新增 `//#if MC >= 26000` 分支。因此本文件的初始内容建议只有注释行说明用途，实际迁移项由 Agent G 以 override 为主落地；若 preprocessor 不接受纯注释文件，按上一节退路去掉该参数。

## 四、settings.gradle.kts：include 列表与 buildFileName

settings 的改造是纯机械替换，但有一个必须处理的坑：26.x 子项目在非 remap loom 下要求 Gradle JVM 为 JDK 25，若 JDK 21 的 legacy CI 作业在配置阶段就 include 了 26.x，会在配置期直接崩（C 报告第五章、R1）。因此 include 列表要做成可按 `-Ptarget` 分组裁剪，而不是写死一个 `listOf`。

### 目标 settings.gradle.kts 全文草案

```kotlin
pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net")
        mavenCentral()
        gradlePluginPortal()
        maven("https://jitpack.io")
    }
    resolutionStrategy {
        eachPlugin {
            when (requested.id.id) {
                "com.replaymod.preprocess" -> {
                    // 与 root.gradle.kts 的 preprocessor 版本保持一致
                    useModule("com.github.replaymod:preprocessor:${requested.version}")
                }
            }
        }
    }
}

rootProject.name = "altoclef"
rootProject.buildFileName = "root.gradle.kts"

// 与 root.gradle.kts 的 createNode 一一对应，顺序保持一致便于审计
val legacyNodes = listOf(
    "1.21.1", "1.21.3", "1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11"
)
val modernNodes = listOf("26.1", "26.2", "26.3")

val target = providers.gradleProperty("target").orNull ?: "all"   // all | legacy | modern
val included = when (target) {
    "legacy" -> legacyNodes
    "modern" -> modernNodes
    else -> legacyNodes + modernNodes
}

included.forEach { version ->
    include(":$version")
    project(":$version").apply {
        projectDir = file("versions/$version")
        // 26.x 复用同一份 build.gradle，靠 mcVersion 分支选插件与任务链，
        // 不为 26.x 单独建 build.gradle（见本章理由）
        buildFileName = "../../build.gradle"
        name = version
    }
}
```

### 26.x 是否需要独立 build.gradle：不需要

裁决是 26.x 三个节点继续复用根 `build.gradle`，由文件内的 `unobfuscated` 分支切换插件、依赖配置与任务链，不建 `versions/26.3/build.gradle`。理由有四条。第一，preprocessor 的工作方式决定所有子项目必须共享同一份构建脚本：`buildFileName = "../../build.gradle"` 是 preprocessor 生成源码与子项目编译的契约，给 26.x 换一份脚本等于把 26.x 从 preprocessor 链里摘出去，直接退回 C 报告的方案 B（源码分叉、改 bug 改两遍）。第二，差异点有限且可枚举——插件 ID、mappings 依赖有无、`modImplementation` vs `implementation`、`remapJar` vs `jar`、是否注册 downgrade/replace，五项而已，用一个 `if (unobfuscated)` 分支即可完整表达，不值得复制 230 行脚本。第三，独立脚本会带来 shadow/jvmdg/publishing 配置的三份拷贝，未来升级插件要改三处，是典型的漂移源。第四，C 报告已确认 loom 三插件 ID 可在同一根工程共存（preprocessor 的 `isObfuscated` 反射逻辑正是为此设计），不存在必须物理隔离的技术前提；真正的隔离需求在 Gradle JVM 层面，已由 `-Ptarget` 分组解决，不需要拆脚本。

需要独立存在的只有 `versions/26.1/`、`versions/26.2/`、`versions/26.3/` 三个**目录**（放 override 源码与 resources），目录存在与否和 build.gradle 是否独立是两件事。`-Ptarget=modern` 时只 include 26.x，但 preprocessor 节点仍全量声明——这一点需实跑验证：preprocessor 的 `createNode` 对未 include 的节点是否仍尝试生成源码。若报错，退路是让 `-Ptarget` 同时裁剪 `root.gradle.kts` 的 createNode（用 `if (target != "modern")` 包裹 legacy 节点声明），并在 CI 的 legacy 作业里只跑 `legacyNodes`、modern 作业只跑 `modernNodes`；这是本方案唯一需要实测才能定稿的 settings 细节，标 **待核**。

另需注意 `projectDir = file("versions/$version")` 对 preprocessor 生成的节点目录同样适用：1.21.3/1.21.5/1.21.8/1.21.10/1.21.11/26.1/26.2/26.3 这 8 个目录当前不存在，preprocessor 会在配置/生成阶段创建其 `src/main/java` 生成源码目录（与现有 1.17.1、1.19.4 等「无实体目录节点」的行为一致，现有仓库正是只有 1.16.5/1.18.2/1.20.6 三个实体目录），无需手工建空目录；但若要放 override 资源则必须手工建，见第八章清单。

## 五、build.gradle：版本解析、两张表与 Java 动态化

build.gradle 的改造目标是「一张表查得到、一个分支切得干净、老节点零行为变化」。下面按改动点逐块给出目标代码，未给出的部分（shadowJar 配置、Jackson、nether-pathfinder、processResources、sourcesJar、publishing）保持原样，仅 publishing 的 artifact 需按节点切换（见第六章）。

### 5.1 mcVersion 语义化解析与节点 int 分离

替换现有 `buildscript{}` 里的拼装逻辑。关键点：`mcVersion`（语义三段整数，供 Java 判定与表查询）与 `nodeVersion`（5 位 preprocessor int，供表 key 与 `//#if` 对齐）分开定义，两者不再互相冒充。

```groovy
buildscript {
    // 语义化解析：1.21.11 -> 12111（沿用旧阈值），26.3 -> 260300（major*10000+minor*100+patch）
    def raw = project.name.split("-")[0]
    def (major, minor, patch) = raw.tokenize('.')
    project.ext.mcMajor = major as int
    project.ext.mcMinor = minor as int
    project.ext.mcPatch = (patch ?: '0') as int
    project.ext.mcVersion = mcMajor == 1
            ? mcMajor * 10000 + mcMinor * 100 + mcPatch        // 1.21.11 -> 12111
            : mcMajor * 10000 + mcMinor * 100 + mcPatch        // 26.3    -> 260300
    // preprocessor 节点 int：与 root.gradle.kts 的 createNode 严格一致
    project.ext.nodeVersion = mcMajor == 1
            ? mcMajor * 100 + mcMinor * 10 + mcPatch           // 1.21.11 -> 12111
            : mcMajor * 1000 + mcMinor * 10                    // 26.3 -> 26030
    project.ext.unobfuscated = mcMajor >= 26
    project.ext.useMojmap = (mcMajor == 1 && mcMinor == 21 && mcPatch >= 11)
}
```

`mcVersion` 两个分支写成同一表达式是为可读性保留显式分流点：未来若出现 `27.x` 或 `1.22`（基线明确不存在 1.22，但留口子），只需改分支不改调用方。`nodeVersion` 对 1.x 用 `major*100+minor*10+patch`（1.21.10→12110、1.21.11→12111，与现状 12101/12100 一致），对 26.x 用 `major*1000+minor*10`（26.1→26010、26.3→26030），与第二章节点表逐项对齐。**必须在 CI 加一条断言**防止 root 与 build 两处 int 漂移：

```groovy
// 配置期自检：nodeVersion 必须与 root.gradle.kts 的 createNode 一致
assert nodeVersion == [ "1.21.1":12101, "1.21.3":12103, "1.21.4":12104, "1.21.5":12105,
                        "1.21.8":12108, "1.21.10":12110, "1.21.11":12111,
                        "26.1":26010, "26.2":26020, "26.3":26030 ][project.name]
        : "nodeVersion mismatch for ${project.name}"
```

这张断言表是「两张编码不漂移」的唯一保险，比注释可靠；新增节点时忘记改 root 或 build 任一侧都会配置期失败，而不是运行期莫名其妙 remap 错。

### 5.2 loom 插件按节点分组

删除 `buildscript.dependencies` 里的 `classpath 'fabric-loom:fabric-loom.gradle.plugin:1.0-SNAPSHOT'`（C 报告第一章点名的历史双声明，会污染 classpath），插件按节点二选一：

```groovy
plugins {
    id "maven-publish"
    id 'com.github.johnrengelman.shadow' version '8.1.1'
    id 'xyz.wagyourtail.jvmdowngrader' version '1.2.2'
}

// 顺序不可换：preprocessor 的 afterEvaluate 要读 loom 扩展，loom 必须先应用
if (unobfuscated) {
    apply plugin: 'net.fabricmc.fabric-loom'          // 26.1+，无 mappings/remapJar/modImplementation
} else {
    apply plugin: 'net.fabricmc.fabric-loom-remap'     // ≤1.21.11
}
apply plugin: 'com.replaymod.preprocess'
```

loom 版本统一 1.18-SNAPSHOT（来自第 1 轮 C：实测 1.18 + Gradle 9.7.1 + Gradle JDK 25 可覆盖 1.14.4–26.3 全区间；官方 26.3 公告推荐 1.17 + Gradle 9.6.0，取更高档以少一次升级）。代价是 Gradle JVM 必须 JDK 25（Loom 1.18 拒绝在 JDK 21 上跑，即便只构建 1.21.1），由 CI 与 `gradle.properties`/`.sdkmanrc` 统一，legacy 节点靠 `options.release` 保证产物仍是 Java 21 字节码，与「Gradle 跑在哪个 JDK」是两件事。shadow 8.1.1 与 jvmdg 1.2.2 在 Gradle 9.7.1 + JDK 25 下的兼容性 **待核**（C 的 R4），首次实跑失败时先升 shadow 至 8.3+、jvmdg 升版，仍失败再退回「老节点 JDK 21 + `-Ptarget=legacy` 独立跑」的保守路线。

### 5.3 mappingsVersions 与 fabricApiVersions 补齐到 10 节点

表5：两张版本表补齐值（key 为 nodeVersion，5 位）

| 节点 | nodeVersion | Yarn / Mojmap | Fabric API | 核实状态 |
|---|---:|---|---|---|
| 1.21.1 | 12101 | 1.21.1+build.3 | 0.110.0+1.21.1 | 已核实（现状表） |
| 1.21.3 | 12103 | 1.21.3+build.2 | 待核 | Yarn 来自第 1 轮 C；API 待核 |
| 1.21.4 | 12104 | 1.21.4+build.1 | 待核（分支 gradle.properties 记 fabric_version=0.16.9 是 loader 侧，非 API） | 待核 |
| 1.21.5 | 12105 | 1.21.5+build.1 | 0.128.1+1.21.5 | 来自第 1 轮 C（Yarn 中置信、API 同批） |
| 1.21.8 | 12108 | 1.21.8+build.1 | 0.129.0+1.21.8 | 来自第 1 轮 C（高置信） |
| 1.21.10 | 12110 | 1.21.10+build.2 | 0.138.4+1.21.10 | 来自第 1 轮 C（高置信） |
| 1.21.11 | 12111 | officialMojangMappings() | 待核（fabricmc.net/develop 当期值） | 映射来自第 1 轮 C；API 待核 |
| 26.1 | 26010 | 无（不写 mappings 依赖） | 0.154.0+26.1.2（26.1 补丁序列代表值） | 来自第 1 轮 C，精确 26.1 值待核 |
| 26.2 | 26020 | 无 | 待核 | 待核 |
| 26.3 | 26030 | 无 | 0.161.0+26.3 | 已核实（第 1 轮 A 引 Wurst 26.3 工程） |

待核项的处理纪律：不允许写占位字符串（如 `"TBD"`）进表，那会产出 `net.fabricmc.fabric-api:fabric-api:TBD` 这种「看起来能解析」的坏坐标，报错发生在依赖解析阶段且信息含糊。正确做法是待核节点先不进 `settings.gradle.kts` 的 `included` 列表（或在表缺失时显式 `throw new GradleException("No Fabric API version for node ${project.name}")`），等从 `https://fabricmc.net/develop` 与 `maven.fabricmc.net` 取到实值再放进来。1.21.3/1.21.4/1.21.11/26.2 四个 API 值是本方案明确未核实的部分，实施第 3 步前必须补齐，不得以「先编译过」为由跳过。

目标表代码（老 12 节点条目保留但不再被 include，便于将来回退；新条目按上表填）：

```groovy
def mappingsVersions = [
        // 老节点保留（当前不 include）
        11605: "1.16.5+build.10", 11701: "1.17.1+build.65", 11800: "1.18+build.1",
        11802: "1.18.2+build.4", 11904: "1.19.4+build.2", 12001: "1.20.1+build.10",
        12002: "1.20.2+build.4", 12004: "1.20.4+build.3", 12005: "1.20.5+build.1",
        12006: "1.20.6+build.3", 12100: "1.21+build.9",
        // 段一：Yarn
        12101: "1.21.1+build.3", 12103: "1.21.3+build.2", 12104: "1.21.4+build.1",
        12105: "1.21.5+build.1", 12108: "1.21.8+build.1", 12110: "1.21.10+build.2",
        // 段二/段三：不走 Yarn，显式 null，由 dependencies 分支处理
        12111: null, 26010: null, 26020: null, 26030: null,
]

def fabricApiVersions = [
        11605: "0.42.0+1.16", 11701: "0.46.1+1.17", 11800: "0.44.0+1.18",
        11802: "0.77.0+1.18.2", 11904: "0.87.2+1.19.4", 12001: "0.92.2+1.20.1",
        12002: "0.91.2+1.20.2", 12004: "0.96.3+1.20.4", 12005: "0.97.8+1.20.5",
        12006: "0.100.0+1.20.6", 12100: "0.100.7+1.21",
        12101: "0.110.0+1.21.1",
        12103: null,   // 待核
        12104: null,   // 待核
        12105: "0.128.1+1.21.5",
        12108: "0.129.0+1.21.8",
        12110: "0.138.4+1.21.10",
        12111: null,   // 待核
        26010: "0.154.0+26.1.2",
        26020: null,   // 待核
        26030: "0.161.0+26.3",
]

def requireApiVersion = {
    def v = fabricApiVersions[nodeVersion]
    if (!v) throw new GradleException(
        "No Fabric API version for node ${project.name} (nodeVersion=$nodeVersion); " +
        "fill fabricApiVersions before including this node")
    return v
}
```

`mappingsVersions` 对 12111/26.x 显式写 `null` 而不是省略 key，配合 `dependencies` 里的分支判断，保证「该节点不该有 Yarn」在表里是声明式的、可被 CI 断言（可加一条 `assert unobfuscated == (mappingsVersions[nodeVersion] == null && useMojmap == false)`）。

### 5.4 getJavaVersion 与 options.release 动态化

```groovy
def getJavaVersion() {
    if (mcVersion >= 260000) return JavaVersion.VERSION_25   // 26.1-26.3
    if (mcVersion >= 12005)  return JavaVersion.VERSION_21   // 1.20.5-1.21.11
    if (mcVersion >= 11700)  return JavaVersion.VERSION_17
    return JavaVersion.VERSION_1_8
}

def javaForBuild = getJavaVersion()
sourceCompatibility = javaForBuild
targetCompatibility = javaForBuild

tasks.withType(JavaCompile).configureEach {
    options.release = javaForBuild.majorVersion.toInteger()   // 26.x=25, 1.21.x=21
    options.encoding = "UTF-8"
}

jvmdg {
    downgradeTo = javaForBuild      // 26.x 上等于不降级；且 26.x 不注册 downgradeJar
}
```

阈值用 `mcVersion`（语义值）而非 `nodeVersion`，26.3=260300 命中第一分支；1.21.11=12111 命中 12005 分支得 21，与 A 的 Java 表一致（1.20.5–1.21.11 全 21，26.1–26.3 全 25）。`options.release` 由 `majorVersion` 推导，杜绝「改了 sourceCompatibility 忘了改 release」这类漂移。原文件第 194–196 行单独的 `tasks.withType(JavaCompile){ options.encoding = "UTF-8" }` 合并进上面这一块，删掉重复块。

`gradle.properties` 的 `loader_version=0.16.2` 建议全区间升到 **0.19.5**（来自第 1 轮 C：官方 example-mod 全 1.14.4–26.3 分支统一使用，26.3 官方公告「currently 0.19.5」），但按 C 的建议分两步：先在 26.x 节点用节点级覆盖 `project.ext.loader_version = "0.19.5"`，老节点验证无回归后再把 gradle.properties 全局改掉；若老节点（尤其 1.21.1 + Fabric API 0.110.0）实测不兼容，保留老节点 0.16.2、仅新节点 0.19.5，loader 支持按子项目覆盖。

### 5.5 依赖声明：按节点切配置

```groovy
repositories {
    mavenCentral()
    maven { name = "AltoclefBaritoneRepo"
            url = "https://<owner>.github.io/<repo>/maven/" }   // D 推荐的自托管 Pages，URL 待 owner 确定
    maven { name = "MiranCZRepo"; url = "https://mirancz.github.io/maven/" }  // 兜底，CI 实测不可达则删
    maven { name = 'babbaj-repo'; url = 'https://babbaj.github.io/maven/' }
    if (project.hasProperty("altoclef.development")) { flatDir { dirs '../baritone/dist' } }
}
// 注意：D 指出的 artifactUrls(".../baritone-unoptimized/${project.name}") 与 artifactId
// baritone-unoptimized-fabric 不一致，已删除；MiranCZ 真实布局待 CI 上 curl 实测后回填。

// 统一包装：混淆世界用 mod*，非混淆世界用普通配置
def modDep = { String notation -> unobfuscated ? implementation(notation) : modImplementation(notation) }

dependencies {
    minecraft("com.mojang:minecraft:${project.name}")
    if (unobfuscated) {
        // 26.1+：不写 mappings 依赖（官方明确 26.1 不提供映射）
    } else if (useMojmap) {
        mappings loom.officialMojangMappings()
    } else {
        def yarn = mappingsVersions[nodeVersion]
        if (!yarn) throw new GradleException("No Yarn mapping for ${project.name}")
        mappings("net.fabricmc:yarn:${yarn}:v2")
    }
    modDep("net.fabricmc:fabric-loader:${project.loader_version}")

    // MixinExtras：26.x 需 26.x 专用非 remap 构建，普通 0.3.5 是 yarn/remap 产物
    if (unobfuscated) {
        def mex = mixinExtrasVersions[nodeVersion]
        if (!mex) throw new GradleException("No MixinExtras build for ${project.name}")
        annotationProcessor("com.llamalad7:mixinextras-fabric:${mex}")
        implementation("com.llamalad7:mixinextras-fabric:${mex}")
        include("com.llamalad7:mixinextras-fabric:${mex}")
    } else {
        include(implementation(annotationProcessor("io.github.llamalad7:mixinextras-fabric:0.3.5")))
    }

    modDep("net.fabricmc.fabric-api:fabric-api:${requireApiVersion()}")

    implementation 'com.fasterxml.jackson.core:jackson-core:2.16.0'
    implementation 'com.fasterxml.jackson.core:jackson-annotations:2.16.0'
    implementation 'com.fasterxml.jackson.core:jackson-databind:2.16.0'
    if (!unobfuscated) {
        // jvmdg 降级运行时只在需要降级的节点打进包
        include('xyz.wagyourtail.jvmdowngrader:jvmdowngrader-java-api:0.9.0:downgraded-8')
    }
    implementation 'dev.babbaj:nether-pathfinder:1.5'
    shadow('com.fasterxml.jackson.core:jackson-core:2.16.0')
    shadow('com.fasterxml.jackson.core:jackson-annotations:2.16.0')
    shadow('com.fasterxml.jackson.core:jackson-databind:2.16.0')

    // Baritone：坐标策略见第六章；26.x 用 implementation 而非 modImplementation
    def baritoneNotation = project.hasProperty("altoclef.development")
            ? "baritone-api-fabric:baritone-unoptimized-fabric-${project.name}"
            : "cabaletta:baritone-unoptimized-fabric:${project.name}"
    modDep(baritoneNotation)
    include(baritoneNotation)
}
```

`mixinExtrasVersions` 的 26.x 值 **待核**（C 报告未给具体版本号，只说明「需换 26.x 专用构建，普通 0.3.5 是 yarn/remap 产物」），落地时从 Fabric maven 取 26.3 对应产物后填 26030，26.1/26.2 同理或复用同档。取不到时的退路是 26.x 暂不引入 MixinExtras、由 Agent G 改写相关 mixin，需与 G 协商，不应静默保留 0.3.5。

`fabric.mod.json` 的依赖关系随节点变化：26.x 的 mod id 由 `fabric` 变为 `fabric-api`（来自第 1 轮 C），且 `depends.minecraft` 建议写 `"~26.3"` 之类精确区间；这项由 `processResources` 的 expand 与 `versions/26.x/src/main/resources/fabric.mod.json` override 共同完成，属 Agent G 接口，本方案只在第八章清单里登记。

## 六、Baritone 坐标、include 与任务链分支

Baritone 坐标策略采纳 D 的结论并做一处收敛：10 个节点统一保留 `cabaletta:baritone-unoptimized-fabric:<project.name>`（group/artifact/version 三元组不变，version 即 MC 版本串），仓库解析顺序为自托管 Pages → MiranCZ 兜底 → （开发态）flatDir `../baritone/dist`。不改成 A 建议的 `baritone-api-fabric-<Baritone版本>` 官方 Release 坐标，裁决理由见第十章冲突裁决第 4 条。

`include` 在 10 个节点上全部保留，包括 26.x。依据（来自第 1 轮 D 第五章，机制判断）：Loom 的 `remapJar` 只 remap 本工程 classes，`include` 进 `META-INF/jars/` 的嵌套 jar 是原字节拷入、运行时由 Fabric Loader 当独立 mod 加载；因此 baritone jar 内的 MC 类引用必须与运行时 official 名一致。1.21.x 线上 cabaletta 产物已由上游 remap 到 official、AltoClef 经 remapJar 也转 official，两边对得上；26.x 线上 cabaletta 26.x 分支本就按 Mojmap/official 开发（基线记录 26.3 fork 为 Java 25 + Mojmap + loader 0.19.5），AltoClef 26.x 节点又不做 remap、源码即 official，两边同样对得上——**前提就是本方案把 1.21.11 切 Mojmap、26.x 走非 remap**，这也从另一个方向印证了三段映射的必要性。D 提到的「把 baritone jar 从 official 反 remap 到 Yarn 再 include」是错误路径（运行时 MC 仍是 official，嵌套 jar 被原样加载，转 Yarn 必炸），本方案明确不走。

26.x 的 baritone jar 必须为 class major 69（Java 25），由 D 的自建流水线保证（JDK 25 完整 JDK 含 jmods、只跑 unoptimized task 跳过 ProGuard）；1.21.x 为 major 65。这一条写进 D 的 `BUILD-info.json` 校验，AltoClef 侧不额外检查。

### 任务链分支

```groovy
shadowJar {
    configurations = [project.configurations.shadow]
}

if (unobfuscated) {
    // 26.1-26.3：非 remap 世界没有 remapJar；MC 本身要 Java 25，不降级
    tasks.named('jar') { from "LICENSE"; dependsOn shadowJar }   // 若不需要 shadow 可去掉 dependsOn
    build.dependsOn tasks.named('jar')
} else {
    remapJar {
        dependsOn("shadowJar")
        input.set(shadowJar.archiveFile)
    }
    downgradeJar {
        dependsOn("remapJar")
        inputFile.set(remapJar.archiveFile)
    }
    tasks.register('replaceJar') {
        if (getJavaVersion() == targetCompatibility) return   // 1.21.x 上 release 已是 21，天然短路
        dependsOn downgradeJar
        doLast {
            def originalJar = tasks.remapJar.archiveFile.get().asFile
            def downgradedJar = file("${originalJar.parent}/${originalJar.name.replace('.jar', '-downgraded.jar')}")
            if (downgradedJar.exists()) { originalJar.delete(); downgradedJar.renameTo(originalJar) }
            else throw new GradleException("Downgraded JAR not found: ${downgradedJar}")
        }
    }
    build.dependsOn tasks.named('replaceJar')
}

jar { from "LICENSE" }   // 两分支通用，与上面 named('jar') 合并时只保留一处

publishing {
    publications {
        mavenJava(MavenPublication) {
            if (unobfuscated) {
                artifact(tasks.named('jar')) { builtBy tasks.named('jar') }
            } else {
                artifact(remapJar) { builtBy remapJar }
            }
            artifact(sourcesJar) { builtBy remapSourcesJar }
        }
    }
}
```

三个必须注意的点。第一，26.x 分支**不注册** `remapJar`/`downgradeJar`/`replaceJar`，不是注册了再短路：非 remap loom 根本没有 `remapJar` task，照抄旧代码会在配置期 `Could not get unknown property 'remapJar'` 直接失败；`jvmdg` 插件虽仍 apply，但 `downgradeJar` 任务在不配置输入时不会进 `build` 依赖图，若 jvmdg 1.2.2 在 JDK 25 上加载即报错，则把插件 apply 也放进 `if (!unobfuscated)`（需在 plugins 块改用 `apply false` + 条件 apply，实施时按实跑结果定，**待核**）。第二，`replaceJar` 原有的 `if (getJavaVersion() == targetCompatibility) return` 在 1.21.x 节点上已经恒真（两者都是 21），等于现网 1.21.1 本来就不降级；保留该短路是为了 ≤1.20.4 老节点回退时行为不变，不是给 26.x 用的。第三，`remapSourcesJar` 在非 remap loom 下不存在，`sourcesJar` 的 `builtBy remapSourcesJar` 在 26.x 要改成 `builtBy classes` 或直接 `artifact(sourcesJar)` 不带 builtBy，否则 publishing 配置期报错——这是 C 报告未点名、本方案在逐行对照时发现的第 5 个 26.x 专属坑，实施第 5 步必须一起改。

`processResources` 的 `expand "mcVersion": project.name` 对 26.x 无影响（传的是字符串 `26.3`），保持原样即可；`fabric.mod.json` 里 `depends.fabric` → `depends.fabric-api` 由 26.x 资源 override 处理。

## 七、versions/mainProject 与节点降级路线

`versions/mainProject` 应从 `1.21.1` 改为 **`1.21.4`**。理由按权重排序：其一，1.21.4 是 `MiranCZ/baritone_altoclef` 补丁覆盖的最后一个版本（`AltoClefSettings` hooks、inventory/tool 行为、pathing hooks、`IBuilderProcess.popStack()` / `isFromAltoclefFinished()` 全部齐备，来自基线与 D），以它为主工程意味着主工程源码直接对着「功能最完整、无需 `//#if` 兜底」的 Baritone API 书写，AltoClef 的行为完整性有基准可依；1.21.1 虽也有补丁 jar，但 API 更旧，以它为主会把 1.21.4 的新增 hooks 全部塞进 `//#if MC >= 12104` 分支，源码碎片化更严重。其二，cabaletta 官方自 2026-09 起主开发分支迁至 `1.21.4`、PR 提到该分支（来自第 1 轮 A），1.21.5+ 的补丁移植对标主线时 diff 最小，主工程与上游基线同频。其三，preprocessor 的 link 是「高版本 link 低版本、从主工程向下派生」，主工程越靠近链中上部、越接近大多数节点的 API 形态，向下 remap 残留越少；1.21.4 位于 7 个 legacy 节点的第 3 位，向下派生 1.21.3/1.21.1 只需处理少量删减，向上 1.21.5/1.21.8/1.21.10 由 1.21.4 经 `mc12104.link(mc12105)` 等反向派生（注意 link 方向是高→低，即 1.21.5 link 1.21.4，主工程在 1.21.4 时 1.21.5+ 节点由 preprocessor 从 1.21.4 生成再叠加 `//#if MC >= 12005` 分支，与现状 1.21.1 主工程向 1.21 派生同构）。其四，1.21.1 继续保留为节点、CI 继续构建，不因让出主工程位置而丢失覆盖（v1.11.3 同时声明支持 1.21 与 1.21.1）。

需要提醒的代价：`versions/mainProject` 改变后，preprocessor 生成源码的基准变为 1.21.4，`src/main` 中所有未加 `//#if` 的代码都必须能在 1.21.4（Yarn 1.21.4+build.1）下编译。现有源码以 1.21.1 为基准书写，1.21.1→1.21.4 之间 Yarn 改名（若有）会一次性暴露为编译错误，需 Agent G 配合修一轮；这是把主工程前移的唯一实质成本，建议在实施第 3 步（加 1.21.3/1.21.4 节点）时一并完成，不要拖到 26.x 阶段才发现。若 G 的排期不允许，退路是 mainProject 暂留 1.21.1、在 1.21.4 节点放整文件 override，待 G 完成后再迁；但这条退路会让 1.21.4 成为「半个主工程」，只建议作为过渡提交。

不采纳的替代：把 mainProject 直接设成 26.3。26.3 是非混淆、无 mappings、JDK 25 节点，以它为主工程等于要求全部 `src/main` 按 official 名书写并放弃 Yarn 段的自动 remap 红利，且倒过来向 1.21.x 派生要跨映射做全量反向 mapping，工作量与风险都高一个数量级，与 C 报告「1.21.11 即切 Mojmap、避免全量 yarn→mojmap 表」的减负思路相悖。

## 八、versions/ 目录与文件新增清单

preprocessor 会为无实体目录的节点自动生成 `src/main/java` 生成源码，因此「目录」分两类：必须手工建（放 override 源码/资源）与自动生成（无需建）。下表是实施后 `versions/` 的目标形态。

表6：versions/ 目标清单（新增项标注来源）

| 路径 | 类型 | 处置 | 说明 |
|---|---|---|---|
| mainProject | 文件 | 改内容为 `1.21.4` | 见第七章 |
| 1.16.5/、1.18.2/、1.20.6/ | 目录 | 保留不动（本轮不删） | 不在 1.21→26.3 范围，退场后不再 include |
| mapping-1.17.1-1.16.5.txt 等 3 张 | 文件 | 保留不删 | 无 link 引用，留作回退 |
| 1.21.1/ | 目录 | 可保持无实体（现无） | 自动生成 |
| 1.21.3/ | 目录 | 自动生成，无需建 | 无 override 时 |
| 1.21.4/ | 目录 | 建议手工建 | mainProject，后续 override 收敛点 |
| 1.21.5/、1.21.8/、1.21.10/ | 目录 | 自动生成 | `//#if MC >= 12005` 已覆盖差异 |
| 1.21.11/ | 目录 | 建议手工建 | Mojmap 命名 override、Mixin target 迁移 |
| mapping-1.21.11-1.21.10.txt | 文件 | **新增，必建** | Yarn→Mojmap 全量（第三章） |
| 26.1/ | 目录 | **手工建** | 放 `src/main/resources/fabric.mod.json`（`fabric-api`、Java 25）与 API 差异 override |
| 26.2/ | 目录 | 手工建（可只放 resources） | 同 26.1 资源，MC 区间改 `~26.2` |
| 26.3/ | 目录 | **手工建** | 含 Ostinato 26.3 hooks 对接的 override（来自第 1 轮 B） |
| mapping-26.1-1.21.11.txt | 文件 | 新增（可稀疏/可省） | 见第二章退路 |
| 26.2/26.3 的 mapping 文件 | — | 不建 | 同 official 名，link 不传文件 |

手工建目录的最小内容模板（以 26.3 为例，路径 `versions/26.3/src/main/resources/fabric.mod.json`，字段沿用现有主资源、只改三处）：

```json
{
  "schemaVersion": 1,
  "id": "altoclef",
  "version": "${version}",
  "name": "AltoClef",
  "environment": "client",
  "entrypoints": { "client": ["adris.altoclef.Altoclef"] },
  "mixins": [{ "config": "altoclef.mixins.json", "environment": "client" }],
  "depends": {
    "fabricloader": ">=0.19.5",
    "minecraft": "~26.3",
    "java": ">=25",
    "fabric-api": "*"
  }
}
```

三处改动是 `depends` 里的 `fabric` → `fabric-api`、`java` → `>=25`、`minecraft` → `~26.3`（26.1/26.2 目录改对应区间）；`fabricloader` 下限随 loader 升级同步。该文件的字段完整性需与现有 `src/main/resources/fabric.mod.json` 逐项比对后补全，本模板只示意差异点，不替代现有条目。

## 九、与第 1 轮 A/C/D 的冲突点及裁决

裁决原则只有一条：以「能否编译、能否运行、改动面是否可控」为唯一标准，考古结论与工程建议冲突时取工程可执行者，并把被放弃的方案写清代价，便于回退。

表7：冲突点与裁决汇总

| 编号 | 冲突 | A/C/D 各自主张 | 本方案裁决 |
|---|---|---|---|
| 1 | 节点数 | A：10 节点；C：按三段映射分组、隐含可少建 | 取 A 的 10 节点 |
| 2 | 1.21.11 映射 | A：1.21.5–1.21.11 可续 Yarn；C：方案 A 切 Mojmap／方案 B 断链 | 取 C 方案 A，1.21.11 切 Mojmap |
| 3 | 26.x 映射依赖 | D：路径一仍写 `officialMojangMappings()` | 不写任何 mappings 依赖，标签 `""` |
| 4 | Baritone 坐标 | A：改官方 `baritone-api-fabric-<Baritone版本>`；D：保留 `cabaletta:...:<mc>` | 取 D，保留现坐标 |
| 5 | 26.x 是否 include baritone | D：loom 不支持时可不 include、标 experimental | 10 节点全 include |
| 6 | mcVersion 编码 | C/D：26.3→260300 且「会被判 Java 8」 | 实测代码得 260300，不会误判；仍改语义化并拆 nodeVersion |
| 7 | loom 路线 | C：先保守（老节点 1.7 不动）再统一 | 直接统一 loom 1.18-remap/1.18 + Gradle 9.7.1 + JDK 25 |
| 8 | mainProject | 基线/A 隐含 1.21.1 | 改 1.21.4 |
| 9 | 老 12 节点与老 mapping | C：老节点维持可回退 | 本轮整体退出 include，文件保留不删 |

### 逐条裁决理由

第 1 条（A 的 10 节点 vs C 的三段映射）看似冲突实为正交，本方案全盘采纳：三段映射描述的是「映射体系如何分段」，10 节点描述的是「哪些 MC 版本需要独立编译产物」，二者不在同一维度。C 之所以隐含「可少建」，是担心每多一个节点就多一张跨映射 link；但在段一内部 5 条 link 全部同 yarn、不需要任何 mapping 文件（第二章），这条担心不成立。反方向若按 C 的分组只建 3 个节点（如 1.21.1/1.21.11/26.3），则 1.21.3/1.21.4/1.21.5/1.21.8/1.21.10 的 Baritone 产物（v1.12–v1.16，各自 MC 类与注册表不同）无处安放，等于放弃 A 考古出的「官方每一档都有独立产物」这一最大红利，且 1.21.4 正是补丁最全的节点，不建节点无法承载 mainProject。故 10 节点胜出，代价是 CI 矩阵从 4 项扩到 10 项（Agent F 范围）。

第 2 条（1.21.11 用 Yarn 还是 Mojmap）取 C 方案 A。A 的建议基于「1.21.11 的 Yarn `1.21.11+build.3` 存在、可继续复用现有 mapping 体系」，事实无误但忽略了下游：Fabric 官方明确 1.21.11 后停止更新 Yarn 与 Intermediary（来自第 1 轮 C 引官方公告），26.1+ 非混淆世界的名字就是 official，若 1.21.11 留 Yarn，则 yarn→official 的全量重命名表必须在 1.21.11→26.1 这条 link 上做，而那条 link 同时叠加 MC 大版本 API 断裂，一张表要同时承担「换命名空间」和「换 API」两种职责，是最高风险点；切到 1.21.11 后，1.21.11→26.1 只剩 API 差异、命名恒等，风险显著下降。代价是要建 `mapping-1.21.11-1.21.10.txt` 这一张全量表（第三章给了自动化生成路径），一次性成本换长期稳定，划算。C 方案 B（断链 + 整文件 override）只在 migrateMappings 产出不可用时作退路，不作为主方案，理由是源码分叉会让 Agent G 的每次 API 适配改两遍，长期成本高于一张生成型 mapping 文件。

第 3 条（26.x 是否写 `officialMojangMappings()`）否决 D 路径一的这一具体写法，保留其「26.x 必须与 official 名对齐」的核心诉求。D 写于 C 的非 remap 结论之前，其路径一针对的是「26.x 仍走 remap loom」的假设；而 C 已确认 26.1+ 官方要求换 `net.fabricmc.fabric-loom`（非 remap），该插件根本没有 `mappings` 配置，写 `mappings loom.officialMojangMappings()` 会配置期报未知属性。非 remap 下源码直接就是 official 名，D 想要的「AltoClef 与 baritone 同为 official」自动满足，且更彻底（连 remapJar 都省了）。D 第五章「路径二把 baritone 反 remap 到 Yarn」与「路径三不 include」在本方案下均不需要。

第 4 条（Baritone 坐标）取 D。A 建议改官方 `baritone-api-fabric-<Baritone版本>` 的理由是 SETUP.md 推荐 api 版、unoptimized「shouldn't be used in production」；但 AltoClef 需要**编译期引用 API + 运行期携带完整实现**，api 版只有接口没有实现、standalone 过了 ProGuard 无法按稳定类名编译，unoptimized 才是唯一同时满足二者的 qualifier（D 第五章，与现有构建一夜之间可工作的事实互证）。坐标形态上，官方 Release 的 version 是 Baritone 版本（1.11.3/1.20.0），而现坐标 version 是 MC 版本串；改成官方形态就要为 10 个节点各写一张 MC→Baritone 版本映射表，且 v1.13–v1.16 的补丁号 A 报告已标未核实，等于把 4 个节点的坐标变成待核项。保留 `cabaletta:baritone-unoptimized-fabric:<project.name>` + 自托管 Pages 镜像官方 unoptimized jar（D 第四章），坐标零改动、版本串即 MC 版本、与 `${project.name}` 天然对齐，是改动面最小的选择。A 的「官方签名可校验」诉求由 D 的镜像流程承接（镜像前 `gpg --verify` 用 `44A3EA646EADAC6A`，落盘附 SHA256SUMS 与 BUILD-info.json）。1.21.1/1.21.4 优先吃 `baritone_altoclef` 已打补丁的 dist，以 `+ac1` 版本串发布，不覆盖官方坐标版本（D 第八章第三优先）。

第 5 条（26.x 是否 include）取「全 include」。D 提出「若 loom 暂不支持 Java 25 remap 则 26.x 只 modImplementation 不 include、标 experimental」；但本方案 26.x 走非 remap loom，根本不存在 remap 环节，D 的触发条件不成立。不 include 会让 AltoClef 26.x 要求用户单独装正确版本的 baritone，违背开箱即用定位，且版本装错时崩溃信息极难看。唯一需要守的是 jar 内 MC 类引用必须为 official 名，由 D 的自建流水线校验项③保证；若某节点 baritone jar 实测含 Yarn 名，正确修法是重构建该 jar，不是摘掉 include。

第 6 条（mcVersion 编码）是本方案对第 1 轮的更正。逐字验算现有表达式：`26.3` → `major="26"`、`minor="3".padLeft(2,'0')="03"`、`patch=null→""→"00"` → `"260300"` → int 260300，**大于 12006**，`getJavaVersion()` 返回 Java 21 而非 Java 8。C 的 R6 与 D 第八节「会被判成 Java 8」的描述不成立，委托输入中的同一条同样不成立。但「必须改」的结论保留，真实理由是：表 key 用的是 5 位 nodeVersion（12101 等），26.x 若用 260300 查 `mappingsVersions`/`fabricApiVersions` 必然 miss 产出 `null` 坐标（D 已点名）；且 260300 与 12111 差两个数量级，未来任何 `mcVersion >= 12111` 判断都会被 26.x 误命中。故改为「mcVersion 语义值 + nodeVersion 5 位」双变量 + 配置期断言，比单纯「把 2603 改成 260300」更稳。

第 7 条（loom 路线）取 C 的「统一路线」而非其推荐的「保守路线」。C 推荐先保守（老节点留 loom 1.7 + Gradle 8.8 + JDK 21）是出于「保住绿色 CI」的稳健考虑，但本轮老 12 节点整体退出 include（第 9 条），「保住老节点绿色」这个前提已经消失——需要编译的只有 1.21.1 起的 7 个 legacy 节点，它们本就要升到 loom-remap 1.17+（1.21.8 实例已用 1.11-SNAPSHOT + Gradle 8.14，1.21.11 需 1.17），留着 1.7 反而要多维护一套插件大版本共存。统一 loom 1.18 + Gradle 9.7.1 + Gradle JDK 25 是实测覆盖 1.14.4–26.3 的组合（来自第 1 轮 C），一套 classpath、一套 CI JDK，配置期不会同时加载三个 loom 大版本，直接消掉 C 的 R1 风险。代价是 shadow 8.1.1/jvmdg 1.2.2 在 Gradle 9 + JDK 25 下需回归（R4，待核），回退方案是 `-Ptarget=legacy` 用 JDK 21 单独跑（settings 已支持分组）。

第 8 条（mainProject）见第七章，是对基线与 A 隐含前提的主动变更，理由为补丁完整度 + 上游主线对齐 + link 方向红利。

第 9 条（老节点与老 mapping 文件）选择「退出 include 但文件保留」。1.16.5–1.20.6 不在 1.21→26.3 范围内（基线需求口径），继续 include 只会让每次构建多编译 5 个无关节点、并把 `mappingsVersions` 老 key 与 jvmdg 降级链绑死；但直接删文件会让「用户想临时回退到 1.21.1 老链」失去参照物，且删除与新增混在一个 commit 里难以二分定位回归。故本轮只改 include 列表与 mainProject，老目录、老 mapping、老表条目全部原样留着，待 10 节点全绿后在独立 commit 清理（是否清理由主 agent 决定，也可永久保留作兼容层）。

### 未被任何一方覆盖、本方案新识别的风险

除第五章末尾的 `remapSourcesJar` 在 26.x 不存在外，另有三项第 1 轮未点名、需在实施中盯住。其一，`-Ptarget=modern` 时 preprocessor 是否仍为未 include 的 legacy 节点生成源码（第四章，待核），决定 CI 分组能否真正避开 JDK 21 配置期崩溃。其二，mainProject 从 1.21.1 迁到 1.21.4 会一次性暴露 1.21.1→1.21.4 之间的 Yarn 改名编译错误（第七章），需 Agent G 排期配合。其三，26.x 的 `fabric.mod.json` 由 resources override 提供时，preprocessor 对 resources 目录的 override 合并规则与 java 一致但未被本仓库验证过（现有 3 个 override 目录都只放 java），首次实跑需确认 `processResources` 的 `duplicatesStrategy EXCLUDE` 不会把主资源的 `fabric.mod.json` 先拷进去导致 override 被排除——若发生，改为在 `processResources` 里按 `unobfuscated` 排除主资源的 `fabric.mod.json`。

## 十、按 commit 拆分的实施步骤与验收

拆分原则：每个 commit 单独可构建、可回退，且「配置能跑通」与「产物能跑起来」分开验收，避免一个 commit 里同时引入工具链升级与节点扩张导致失败无法归因。分支按基线约定用 `agent/E-nodes-mappings`，本 Agent 不切分支、不提交，以下为交给实施者的步骤清单。

表8：实施 commit 序列与验收方式

| Commit | 内容 | 涉及文件 | 验收方式 |
|---|---|---|---|
| E1 | preprocessor 升级 + 老节点语义不变 | root.gradle.kts、settings.gradle.kts | `:1.21.1:build` 产出与升级前字节级 diff 可接受 |
| E2 | mcVersion 语义化 + nodeVersion 断言 + Java 动态化 | build.gradle | 配置期断言全过；`./gradlew properties` 打印各节点 mcVersion/nodeVersion 符合表1 |
| E3 | loom 统一 1.18-remap/1.18 + Gradle 9.7.1 + wrapper | build.gradle、gradle-wrapper.properties、gradle.properties | JDK 25 下 `:1.21.1:build` 绿；class major=65 |
| E4 | 加 1.21.3/1.21.4 节点 + mainProject 迁 1.21.4 | root/settings/build.gradle、versions/mainProject、versions/1.21.4/ | `:1.21.4:build`、`:1.21.3:build`、`:1.21.1:build` 全绿；G 配合修 1.21.1→1.21.4 编译错误 |
| E5 | 加 1.21.5/1.21.8/1.21.10 节点 + 表补全 | 四个构建文件 | 三节点 `:build` 绿；Yarn/API 坐标实拉成功，无 `null` 坐标 |
| E6 | 1.21.11 切 Mojmap + 生成 mapping-1.21.11-1.21.10.txt | root.gradle.kts、build.gradle、versions/mapping-*.txt | `:1.21.11:build` 绿且 strictExtraMappings 未放宽；抽查 10 个 @Mixin target 为 official 名 |
| E7 | 加 26.1/26.2/26.3 非 remap 节点 + 任务链分支 + resources override | 四个构建文件、versions/26.*/ | JDK 25 + `-Ptarget=modern` 下三节点 `:build` 绿；产物无 remapJar、class major=69、嵌套 baritone jar 内为 official 名 |
| E8 | loader 0.19.5 全区间统一 + Baritone 仓库顺序调整 | gradle.properties、build.gradle | 10 节点全量 `:build`；`runClient` 冒烟各节点启动到主菜单 |
| E9 | CI 双 JDK 分组（交 Agent F） | .github/workflows/build.yml | legacy(JDK21/`-Ptarget=legacy`) 与 modern(JDK25/`-Ptarget=modern`) 两条作业全绿 |

### 每步的硬验收口径

E1 的验收重点是「升级不改写老节点生成源码」：升级前后对 `:1.21.1` 的 preprocess 输出目录做 diff，只允许空行/注释差异，出现类名或 `//#if` 求值差异即停在 E1 排查插件版本（可换 Fallen-Breath fork `d452ef7612`，C 报告记录的在产可用快照）。E2 的验收是配置期而非编译期：`./gradlew :1.21.11:properties` 打印 `mcVersion=12111, nodeVersion=12111, unobfuscated=false`，`./gradlew :26.3:properties`（26.3 尚未 include 时用一个临时 `-PmcOverride` 或等 E7）打印 `mcVersion=260300, nodeVersion=26030, unobfuscated=true`；断言表写错会在此步立刻失败，不拖到 E7。E3/E7 都要验 class major version（`javap -verbose` 看 `major version:`），65 对 1.21.x、69 对 26.x，错档说明 `options.release` 或 JDK 选择有问题。E6 的验收必须包含「未放宽 strictExtraMappings」这一条，否则「编译过」可能是假绿；抽查方式是反编译 `:1.21.11` 产物，确认 mixin 配置里的目标类为 `net.minecraft.*` official 名而非 `net.minecraft.*Entity` Yarn 名。E7 额外验三件事：产物 zip 内无 `META-INF/jars/` 之外的 remap 痕迹、`fabric.mod.json` 的 `depends` 含 `fabric-api` 不含 `fabric`、嵌套 baritone jar 能独立被 Fabric Loader 加载（跑一次只装 baritone + AltoClef 的冒烟实例）。E8 的 `runClient` 冒烟每节点至少进到主菜单且无 `NoClassDefFoundError`/`MixinApplyError`，这是唯一能抓出「编译绿但映射错」的手段，不能用 `:build` 代替。

### 回退与卡点处置

任一 commit 失败时的回退粒度都是「回退该 commit、前序保持」：E1–E3 失败回退到 c2041a3 + loom 1.7 的原状（老节点文件都还在，见第 9 条裁决）；E4–E6 失败把对应节点从 settings 的 `legacyNodes` 里摘掉即可，root 的 createNode 可保留（未 include 节点不参与构建）；E7 失败把 `modernNodes` 置空、CI 只跑 legacy，26.x 退回「未交付」状态并在 README 标注，不影响 1.21.x 交付。三个已知卡点的处置顺序固定：先补待核版本号（1.21.3/1.21.4/1.21.11/26.2 的 Fabric API、26.x 的 MixinExtras），再查 `-Ptarget` 与 preprocessor 节点声明的耦合，最后才考虑拆 included build 做物理隔离（C 的 R1 兜底）——物理隔离是最后手段，因为它会让 preprocessor 的 link 链断裂、退回源码分叉。

### 与其他 Agent 的接口

Agent G：`src/main` 新增 `//#if MC >= 26000`（26.x 专属）与必要的 `//#if MC >= 12111`（Mojmap 命名分支）宏，26.x API 差异优先放 `versions/26.*/` override；mainProject 迁 1.21.4 的编译错误由 G 在 E4 前备好补丁。Agent F：CI 改双 JDK 分组并传 `-Ptarget`，产物命名 `altoclef-<mc>-<ver>.jar`，26.x job 必须 JDK 25 + Gradle 9.7.1。Agent D：按表1 的 10 个 `project.name` 准备 Pages maven 目录与 BUILD-info.json，1.21.1/1.21.4 用 `+ac1` 补丁版本串，26.x 产物校验 class major 69 与 official 名。Agent B：1.21.11 对标 cabaletta `1.21.11@23723891`（TenorClef 先例），26.3 首选 Ostinato 26.3（含 hooks），补丁产物按 D 的流水线发布，不改本方案的车标坐标。

## 引用来源

[1] /data/workspace/altoclef-multiversion/root.gradle.kts、settings.gradle.kts、build.gradle、gradle.properties、versions/（沙箱内只读，2026-12-12）
> project.ext.mcVersion = "${major}${minor.padLeft(2, '0')}${(patch ?: '').padLeft(2, '0')}" as int
> mc12101.link(mc12100)
> buildFileName = "../../build.gradle"

[2] /data/workspace/altoclef-multiversion/docs/agent/A-上游版本考古.md
> 建议节点集合为 10 个：1.21.1、1.21.3、1.21.4、1.21.5、1.21.8、1.21.10、1.21.11、26.1、26.2、26.3（Agent E 采纳与否由其判断）。

[3] /data/workspace/altoclef-multiversion/docs/agent/C-构建链可行性.md
> Agent E（节点与 mapping 表）：节点 int 编码沿用现有 5 位 `1.x.y` 风格，26.x 建议 `26010 / 26020 / 26030`（单调且大于 12111），并在 `src/main` 宏中统一使用；`mappingsVersions` 表 26.x 项填 `null` 而不是字符串，build.gradle 据此跳过 mappings 依赖。

[4] /data/workspace/altoclef-multiversion/docs/agent/D-依赖供应链.md 及 D-依赖供应链-矩阵.csv
> 首选 GitHub Pages 静态 maven，因为它能**原样复用现有坐标**（group `cabaletta`、artifact `baritone-unoptimized-fabric`、version = MC 版本）

[5] /data/workspace/altoclef-multiversion/docs/BASELINE.md、docs/baritone-versions.json
> Java 要求：1.20.5 – 1.21.11 用 Java 21；26.1 – 26.3 用 Java 25。
