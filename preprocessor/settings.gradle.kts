pluginManagement {
    repositories {
        // 根 settings 的 local-maven 不作用于 includeBuild 的复合构建；此处必须单独声明，
        // 否则 Kotlin 插件的传递依赖（error_prone_annotations 等）只能从 gradlePluginPortal
        // 解析，而 portal 的 /m2 下并没有这些 Central-only artifact（run 49843124587 实证）。
        maven { url = uri(file("../local-maven")) }
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "preprocessor"
