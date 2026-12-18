// remap 收编构建的独立 settings：
// - pluginManagement 用 resolutionStrategy 把 kotlin("jvm") 插件请求改写为普通构件坐标，
//   从而命中 local-maven（warm-deps 预热产物），避免每条 CI 腿都去 plugins.gradle.org 拉
//   Kotlin Gradle Plugin 全家桶触发 429。
// - 依赖仓库同样把 local-maven 放首位（kotlin-analysis-api / kotlinx-coroutines 等
//   已在 .github/scripts/warm-deps.seeds 中预热）。
pluginManagement {
    repositories {
        maven { url = uri(file("../local-maven")) }
        gradlePluginPortal()
        mavenCentral()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "org.jetbrains.kotlin.jvm") {
                useModule("org.jetbrains.kotlin:kotlin-gradle-plugin:${requested.version}")
            }
        }
    }
}

dependencyResolutionManagement {
    repositories {
        maven { url = uri(file("../local-maven")) }
        mavenCentral()
        maven("https://repo.spongepowered.org/repository/maven-public/")
    }
}

rootProject.name = "remap"
