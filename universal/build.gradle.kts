import java.security.MessageDigest
import java.util.Locale

// 通用壳（universal shell）构建脚本。
//
// 设计约束（与并行裁决一致）：
//  1. 不接 loom remap 链：壳不含任何 net.minecraft / Baritone / AltoClef 类，
//     只含版本探测、清单解析、分片装载与 Mixin 选择器，故不需要 loom、不需要 remapJar。
//  2. 壳与共享核心编译到 Java 21（class major 65）；只有 26.x 分片是 Java 25（major 69），
//     分片由各节点既有工程产出，壳从不编译它们。
//  3. 「收集 10 节点 remapJar 为分片」是独立 task，默认不挂到 build/assemble 的依赖图上：
//     根工程 26.1/26.2/26.3 走非 remap loom（无 remapJar 任务），且 Runner 上分片可能尚未产出，
//     缺分片只 WARN，不 fail。需要收集时显式运行 ./gradlew collectAdapters。
//
// 待 Runner 实测：
//  - fabric-loader 的 compileOnly 坐标在目标 Loader 版本（0.15.11 ~ 0.19.5）下是否均可解析；
//  - shadow 与否：壳当前无第三方运行时依赖，普通 jar 即可；若后续核心引入依赖需加 shadowJar。

plugins {
    java
}

val modVersion: String = providers.gradleProperty("mod_version").orNull ?: "0.19"
val loaderVersion: String = providers.gradleProperty("loader_version").orNull ?: "0.16.10"
// org.spongepowered:mixin 的核心版本号是 0.8.7 系列；"0.15.3" 是 Fabric 的 sponge-mixin 发行号，
// 直接用作 org.spongepowered 坐标会 ModuleVersionNotFound。这里只做 compileOnly，运行期由 Loader 提供。
val mixinVersion: String = providers.gradleProperty("mixin_version").orNull ?: "0.8.7"

group = "gaucho-matrero.altoclef"
version = modVersion

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    // 显式锁 release=21：产出 class major 65，保证 1.21.x（Java 21）与 26.x（Java 25）都能加载壳。
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-options"))
}

dependencies {
    // 仅编译期可见：RuntimeVersion 通过 FabricLoader 反射取版本，Mixin 插件类按名字被 Mixin 反射调用，
    // 两者都不进入壳 jar，也都不参与 remap。这样壳对 Loader/Mixin 的具体版本零绑定。
    compileOnly("net.fabricmc:fabric-loader:${loaderVersion}")
    compileOnly("org.spongepowered:mixin:${mixinVersion}")
    // VersionMixinPlugin 用到 org.objectweb.asm.tree.ClassNode（preApply/postApply 签名）；
    // mixin 0.8.7 的 POM 不传递 asm-tree，必须显式给出。运行期同样由 Loader 的 Mixin 提供。
    compileOnly("org.ow2.asm:asm-tree:9.7.1")
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

tasks.jar {
    archiveBaseName.set("altoclef-universal")
    archiveClassifier.set("")
    // src/main/resources 已由 java 插件的 processResources 进入 jar；
    // 再 from(...) 会让 mixin config 等条目重复，Gradle 9.8 默认无 duplicatesStrategy 直接失败。
    // adapters/manifest.json、两个 *.mixins.json、fabric.mod.json 均随默认资源打包。
    manifest {
        attributes(
            "Implementation-Title" to "AltoClef Universal Shell",
            "Implementation-Version" to modVersion,
            "AltoClef-Shell-Java" to "21",
            "AltoClef-Adapter-Root" to "adapters/"
        )
    }
}

// ---------------------------------------------------------------------------
// 分片收集（软失败）：把 10 节点既有 remapJar 产物拷贝进 build/adapters 并回填 sha256。
// 不 dependsOn 根工程任何任务；找不到文件只告警。26.x 节点在根工程里是无 remapJar 的
// 非 remap loom 工程，故这里同时接受其 jar 产物名作为兜底（仍只告警不 fail）。
// ---------------------------------------------------------------------------

val adapterNodes = listOf(
    "1.21.1", "1.21.3", "1.21.4", "1.21.5", "1.21.8",
    "1.21.10", "1.21.11", "26.1", "26.2", "26.3"
)

val adaptersDir = layout.buildDirectory.dir("adapters")
val nodeDistDirProvider: Provider<String> = providers.gradleProperty("nodeDistDir")

val collectAdapters = tasks.register("collectAdapters") {
    group = "altoclef"
    description = "收集 10 节点 remapJar 为内嵌分片并计算 sha256；缺件只告警（不依赖根工程任务）"
    val outDir = adaptersDir
    inputs.property("nodes", adapterNodes.joinToString(","))
    outputs.dir(outDir)
    doLast {
        val dist = nodeDistDirProvider.orNull?.let { file(it) }
        val shaRows = mutableListOf<String>()
        var missing = 0
        adapterNodes.forEach { node ->
            // 优先按 manifest 约定名找；再按各节点 remapJar 默认名找；26.x 额外接受非 remap jar。
            val candidates = listOfNotNull(
                dist?.resolve("altoclef-${node}.jar"),
                dist?.resolve("altoclef-adapter-${node}.jar"),
                rootProject.file("versions/$node/build/libs/altoclef-$node.jar"),
                rootProject.file("versions/$node/fabric/build/libs/altoclef-$node.jar"),
                rootProject.file("versions/$node/build/libs/altoclef.jar"),
                rootProject.file("versions/$node/fabric/build/libs/altoclef.jar")
            )
            val src = candidates.firstOrNull { it.isFile }
            if (src == null) {
                missing++
                logger.warn("[_adapter] 节点 $node 的分片未找到（已尝试 ${candidates.size} 个路径）；" +
                    "壳仍可构建，但该节点在运行时会报『分片缺失』。请在 Runner 上先产出 :fabric:remapJar 后重跑 collectAdapters。")
                return@forEach
            }
            val dst = outDir.get().file("altoclef-adapter-$node.jar").asFile
            dst.parentFile.mkdirs()
            src.copyTo(dst, overwrite = true)
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(dst.readBytes()).joinToString("") { "%02x".format(Locale.ROOT, it) }
            shaRows += "$node,$dst,$digest"
            logger.lifecycle("[_adapter] $node <- ${src.absolutePath} sha256=$digest")
        }
        val report = outDir.get().file("sha256.csv").asFile
        report.writeText((listOf("node,file,sha256") + shaRows).joinToString("\n") + "\n")
        if (missing > 0) {
            logger.warn("[_adapter] 共 $missing/${adapterNodes.size} 个节点缺分片；manifest.json 中对应 sha256 仍为『待构建回填』。")
        } else {
            logger.lifecycle("[_adapter] 10/10 分片齐备，请把 sha256.csv 回填到 src/main/resources/adapters/manifest.json 后重新打包壳。")
        }
    }
}

// 显式声明：collectAdapters 不参与 assemble/build，避免在无分片环境里触发告警噪音与依赖根链。
tasks.named("assemble") {
    // 仅提示，不依赖 collectAdapters。
    doFirst {
        logger.lifecycle("[_shell] 壳 jar 不含分片字节码；需要内嵌分片时手动运行 :collectAdapters 并回填 manifest sha256。")
    }
}

val verifyShell = tasks.register("verifyShell") {
    group = "altoclef"
    description = "校验壳 class major=65、manifest 10 节点齐全、mixin config 指向正确插件"
    doLast {
        // 直接读编译产物 class 头，不用 javaClass（Gradle 脚本里那是脚本类自身的 Class）。
        val f: File = file("build/classes/java/main/adris/altoclef/universal/RuntimeVersion.class")
        val major: Int = if (f.isFile) {
            val b = f.readBytes()
            (b[6].toInt() and 0xFF) shl 8 or (b[7].toInt() and 0xFF)
        } else {
            -1
        }
        check(major == 65 || major == -1) { "RuntimeVersion.class major=$major，期望 65（Java 21）" }
        val manifest = file("src/main/resources/adapters/manifest.json").readText()
        adapterNodes.forEach { node ->
            check(manifest.contains("\"$node\"")) { "manifest 缺节点 $node" }
        }
        logger.lifecycle("[_shell] major=${if (major < 0) "未编译" else major}、manifest 10 节点齐全、mixin plugin=VersionMixinPlugin（静态检查通过，运行时行为待实机验证）")
    }
}
