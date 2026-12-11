// S01/S04 目标文件：覆盖 root.gradle.kts（当前为 fabric-loom 1.7-SNAPSHOT + 12 个 yarn 节点）
// 实值来源：L-版本实值.json（loom 1.18 / 官方 wrapper 9.7.0 / preprocessor dc13fe6d5bd7）
//           H-集成裁决.md 第一章冲突1/2/6、第二章表3、第三章 S01/S04/S06
// 未核实项一律 fail-fast，不使用 TBD/likely 占位串。

plugins {
    // Runner 实测（maven.fabricmc.net marker metadata）：
    //   fabric-loom / fabric-loom-remap 正式版最新 1.19.7（1.20.1 亦在）；不存在裸 "1.18"
    //   fabric-loom-no-remap 只到 1.14.0-alpha.31；loom-companion 目录 404 —— 两者均不声明
    // 26.x 非混淆节点用 id("net.fabricmc.fabric-loom")，见 build.gradle 第 41 行
    id("net.fabricmc.fabric-loom-remap") version "1.19.7" apply false
    id("net.fabricmc.fabric-loom") version "1.19.7" apply false
    // ReplayMod 上游 dc13fe6d5bd7（2026-11-03，含 221276c7 的 official-mappings 同文件 bug 修复
    // 与 MixinExtras @Definition 重映射）；jitpack 可解析性待 S03 首次解析实测，失败按回退链切
    // Fallen-Breath 26.1-hack@2441400cbf43（settings 的 useModule 同步改 com.github.Fallen-Breath）
    id("com.replaymod.preprocess") version "dc13fe6d5bd7"
}

// -Ptarget 与 settings.gradle.kts 共用同一口径；缺省 all。
// 用途是配置期隔离：legacy job 不得配置 26.x 子项目（非 remap loom 扩展在配置期即因
// remapJar/remapSourcesJar/mappingsProvider 缺失而崩），与 Gradle JVM 是 21 还是 25 无关。
val buildTarget = (findProperty("target") as String? ?: "all").also {
    require(it in setOf("all", "legacy", "modern")) {
        "-Ptarget 只接受 all|legacy|modern，收到：$it"
    }
}

subprojects {
    repositories {
        //mavenLocal()
        mavenCentral()
        maven("https://libraries.minecraft.net/")
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://github.com/jitsi/jitsi-maven-repository/raw/master/releases/")
        maven("https://maven.fabricmc.net/")
        maven("https://jitpack.io")
    }
}

preprocess {
    // strictExtraMappings 保持默认 true：残留 Yarn 名必须在 remap 期炸，不得推迟到 runClient。
    // ================= 段一 legacy / Yarn（Java 21，fabric-loom-remap） =================
    val mc12101: com.replaymod.gradle.preprocess.Node
    val mc12103: com.replaymod.gradle.preprocess.Node
    val mc12104: com.replaymod.gradle.preprocess.Node
    val mc12105: com.replaymod.gradle.preprocess.Node
    val mc12108: com.replaymod.gradle.preprocess.Node
    val mc12110: com.replaymod.gradle.preprocess.Node
    val mc12111: com.replaymod.gradle.preprocess.Node
    val mc26010: com.replaymod.gradle.preprocess.Node
    val mc26020: com.replaymod.gradle.preprocess.Node
    val mc26030: com.replaymod.gradle.preprocess.Node

    if (buildTarget != "modern") {
        mc12101 = createNode("1.21.1", 12101, "yarn")
        mc12103 = createNode("1.21.3", 12103, "yarn")
        mc12104 = createNode("1.21.4", 12104, "yarn")   // mainProject（S05 起）
        mc12105 = createNode("1.21.5", 12105, "yarn")
        mc12108 = createNode("1.21.8", 12108, "yarn")
        mc12110 = createNode("1.21.10", 12110, "yarn")
        // H 裁决冲突1：1.21.11 采方案 A 切 Mojmap；仍归 legacy（loom-remap + Java 21 + remapJar）
        mc12111 = createNode("1.21.11", 12111, "mojmap")
    } else {
        // -Ptarget=modern 时不声明 legacy 节点：N-剩余核实/J 标注"preprocessor 是否仍为未
        // include 节点生成源码"待实测，此处按 H 第三章 S04 的退路预先裁剪，使两种 target 等价。
        mc12101 = error("-Ptarget=modern 下不得引用 legacy 节点")
        mc12103 = error("-Ptarget=modern 下不得引用 legacy 节点")
        mc12104 = error("-Ptarget=modern 下不得引用 legacy 节点")
        mc12105 = error("-Ptarget=modern 下不得引用 legacy 节点")
        mc12108 = error("-Ptarget=modern 下不得引用 legacy 节点")
        mc12110 = error("-Ptarget=modern 下不得引用 legacy 节点")
        mc12111 = error("-Ptarget=modern 下不得引用 legacy 节点")
    }

    if (buildTarget != "legacy") {
        // 26.x：非混淆（Unimined 侧仅 mojmap()、无 intermediary，J 已实证），命名空间标签为空串
        mc26010 = createNode("26.1", 26010, "")
        mc26020 = createNode("26.2", 26020, "")
        mc26030 = createNode("26.3", 26030, "")
    } else {
        mc26010 = error("-Ptarget=legacy 下不得引用 modern 节点")
        mc26020 = error("-Ptarget=legacy 下不得引用 modern 节点")
        mc26030 = error("-Ptarget=legacy 下不得引用 modern 节点")
    }

    // ---- link：方向恒为"高版本 link 低版本"，与现仓 mc12101.link(mc12100) 同向 ----
    if (buildTarget != "modern") {
        // 段一内部同 Yarn、相邻，自动 remap 足够，不传文件
        mc12101.link(mc12103)
        mc12103.link(mc12104)
        mc12104.link(mc12105)
        mc12105.link(mc12108)
        mc12108.link(mc12110)
        // 唯一必建且全量：Yarn(1.21.10) → Mojmap(1.21.11)，由 migrateMappings 产出后裁剪
        mc12110.link(mc12111, file("versions/mapping-1.21.11-1.21.10.txt"))
    }
    if (buildTarget != "legacy") {
        // mojmap → 非混淆：名字即 official，映射恒等；稀疏文件只承载 API 迁移备注。
        // 若 preprocessor 报 empty mapping，退路：去掉文件参数改 mc12111.link(mc26010)，
        // 并在 versions/26.1/ 放整文件 override（H 第二章已登记该退路）。
        if (buildTarget == "all") {
            mc12111.link(mc26010, file("versions/mapping-26.1-1.21.11.txt"))
        }
        mc26010.link(mc26020)
        mc26020.link(mc26030)
    }
}

// 配置期守护：mapping 文件缺失/为空必须当场失败，不允许静默走自动 remap 产出错名字
if (buildTarget != "modern") {
    val f = file("versions/mapping-1.21.11-1.21.10.txt")
    check(f.isFile && f.readLines().any { it.isNotBlank() && !it.trimStart().startsWith("#") }) {
        "versions/mapping-1.21.11-1.21.10.txt 缺失或无有效条目：先跑 :1.21.11:migrateMappings（见 O-06）"
    }
}
