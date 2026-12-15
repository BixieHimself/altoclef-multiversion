// S04 目标文件：覆盖 settings.gradle.kts（当前为 12 节点写死 listOf）
// H 裁决：legacy 7（含 1.21.11，只把 createNode 标签改 mojmap）+ modern 3；1.21.11 不迁入 modern。
// 与 root.gradle.kts 的 createNode 一一对应、顺序一致；两端必须同提交落盘（H 表9 逻辑独占单元）。

pluginManagement {
    // 收编 ReplayMod preprocessor 源码（上游 dc13fe6d5bd7，2026-11-03），
    // CI 自行编译插件，彻底摆脱 JitPack 产物丢失/坐标变动问题。
    includeBuild("preprocessor")
    repositories {
        // 用户口径：warm-deps.sh 预取的高频 429 依赖随 artifact 落到 local-maven，
        // 插件 classpath 也优先从这里取，避免每次构建并发打 plugins.gradle.org / Maven Central。
        maven { url = uri(file("local-maven")) }
        maven("https://maven.fabricmc.net")
        mavenCentral()
        gradlePluginPortal()
        maven("https://jitpack.io")
    }
    resolutionStrategy {
        eachPlugin {
            when (requested.id.id) {
                "com.replaymod.preprocess" -> {
                    // 坐标与收编构建的 group:name 一致（com.github.replaymod:preprocessor），
                    // 依赖替换会命中 includeBuild("preprocessor")，版本串仅作占位。
                    useModule("com.github.replaymod:preprocessor:${requested.version}")
                }
            }
        }
    }
}

// 收编 ReplayMod/remap 源码（上游 5755a012，2026-11-03），修 standalone PSI 服务缺失。
// 复合构建依赖替换会命中 com.github.replaymod:remap:5755a012...，替代 jitpack 产物。
includeBuild("remap")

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
// Runner 实测：裁剪 include 会让 preprocessor 报 "Configured main project 1.21.4 does not exist"。
// 10 节点始终 include；两组 CI 的 Gradle JVM 均为 25，-Ptarget 只作为 CI 分组参数。
val included = legacyNodes + modernNodes

included.forEach { version ->
    include(":$version")
    project(":$version").apply {
        projectDir = file("versions/$version")
        // 10 节点共用同一份 build.gradle；26.x 不建独立 build.gradle（否则退出 preprocessor 链）
        buildFileName = "../../build.gradle"
        name = version
    }
}

// 通用壳门面是节点源码的编译期契约：以子项目形式提供 compileOnly，
// 运行期由壳 jar 经 parent-first ClassLoader 提供，分片不打包门面类。
include(":universal")
project(":universal").projectDir = file("universal")

// 配置期断言：include 列表必须与 versions/ 下真实节点目录逐字一致。
// 旧写法 included.toSet() == (legacyNodes+modernNodes).toSet() 因 included 由同一表达式定义而恒真。
val declaredNodes = (legacyNodes + modernNodes).sorted()
val onDiskNodes = file("versions").listFiles()
    ?.filter { it.isDirectory && Regex("""(1\.21\.\d+|26\.\d+)""").matches(it.name) }
    ?.map { it.name }?.sorted() ?: emptyList()
check(included.sorted() == declaredNodes) { "include 列表与声明的 10 节点不一致" }
check(onDiskNodes == declaredNodes) {
    "versions/ 节点目录与 10 节点表不一致：磁盘=$onDiskNodes 声明=$declaredNodes"
}
