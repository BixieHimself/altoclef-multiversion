// 通用壳工程：独立 Gradle build，绝不包含根工程的 10 节点链。
// 根 settings.gradle.kts 的 legacyNodes + modernNodes（1.21.1 ... 26.3）由 loom/preprocessor
// 管理，壳 jar 若被 include 进去会被 remapJar / preprocess 改写，故这里 rootProject 只有一个。
// 用法：在仓库根目录下 ./gradlew -p universal <task>，或 cd universal && ../gradlew <task>。

pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // 壳只依赖 Fabric Loader 与 Mixin 的 API jar（compileOnly），全部可在 maven.fabricmc.net 取到。
    // 注意：org.spongepowered:mixin 的真身在 Sponge 官方仓库；Maven Central 上同名坐标是
    // 554 字节的占位假货，必须排在 mavenCentral 之前（root 构建由 root.gradle.kts 提供该仓库）。
    repositories {
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://maven.fabricmc.net")
        mavenCentral()
    }
}

rootProject.name = "altoclef-universal"
rootProject.buildFileName = "build.gradle.kts"
