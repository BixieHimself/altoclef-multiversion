// S04 目标文件：覆盖 settings.gradle.kts（当前为 12 节点写死 listOf）
// H 裁决：legacy 7（含 1.21.11，只把 createNode 标签改 mojmap）+ modern 3；1.21.11 不迁入 modern。
// 与 root.gradle.kts 的 createNode 一一对应、顺序一致；两端必须同提交落盘（H 表9 逻辑独占单元）。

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
                    // 与 root.gradle.kts 同版本；回退到 Fallen-Breath 26.1-hack@2441400cbf43 时
                    // 同步把 useModule 改为 "com.github.Fallen-Breath.preprocessor:preprocessor:${requested.version}"
                    useModule("com.github.replaymod.preprocessor:preprocessor:${requested.version}")
                }
            }
        }
    }
}

rootProject.name = "altoclef"
rootProject.buildFileName = "root.gradle.kts"

val legacyNodes = listOf(
    "1.21.1", "1.21.3", "1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11"
)
val modernNodes = listOf("26.1", "26.2", "26.3")

val target = providers.gradleProperty("target").orNull ?: "all"
require(target in setOf("all", "legacy", "modern")) {
    "-Ptarget 只接受 all|legacy|modern，收到：$target"
}
val included = when (target) {
    "legacy" -> legacyNodes
    "modern" -> modernNodes
    else -> legacyNodes + modernNodes
}

included.forEach { version ->
    include(":$version")
    project(":$version").apply {
        projectDir = file("versions/$version")
        // 10 节点共用同一份 build.gradle；26.x 不建独立 build.gradle（否则退出 preprocessor 链）
        buildFileName = "../../build.gradle"
        name = version
    }
}

// 配置期断言 H-表2 第 6 条：-Ptarget 指定时，实际 include 必须严格等于对应组
check(target == "all" || included.toSet() == (if (target == "legacy") legacyNodes else modernNodes).toSet()) {
    "include 列表与 -Ptarget=$target 不一致"
}
