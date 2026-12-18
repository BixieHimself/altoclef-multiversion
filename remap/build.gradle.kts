import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.4.20"
    `maven-publish`
}

// vendored：不钉死 JDK17 toolchain（CI 只有 21/25），用 Gradle JVM(25) 编译；
// Kotlin 2.4.20 编译目标仍为 JVM 1.8，产物与 Analysis API 2.5.0-Beta2 兼容。

group = "com.github.replaymod"
version = "5755a0125325d9630aded76e539ad6d303742392"

repositories {
    // warm-deps 预热产物（kotlinx-coroutines/kotlin-analysis-api 等高频 429 受害者）
    // 随 artifact 落在主仓库根 local-maven；放首位，CI 不再直连 Maven Central。
    // 本地独立构建时该目录可能不存在，Gradle 忽略空仓库，无害。
    maven { url = uri("${rootDir}/../local-maven") }
    mavenCentral()
    maven("https://repo.spongepowered.org/repository/maven-public/")
}

val testA = sourceSets.create("testA")
val testB = sourceSets.create("testB")

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-analysis-api:2.5.0-Beta2")

    // TODO should ideally get rid of these, but we've got a few things we still need from them
    implementation("org.jetbrains.kotlin:kotlin-analysis-api-implementation:2.5.0-Beta2")
    implementation("org.jetbrains.kotlin:kotlin-analysis-api-intellij-implementation-components:2.5.0-Beta2")

    implementation(kotlin("stdlib"))
    implementation("org.ow2.asm:asm-tree:9.9.1")
    implementation("net.fabricmc:mapping-io:0.6.1")
    runtimeOnly("net.java.dev.jna:jna:5.10.0") // don't strictly need this but IDEA spams log without

    testImplementation("org.junit.jupiter:junit-jupiter:5.7.1")
    testImplementation("io.kotest:kotest-assertions-core:4.6.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testRuntimeOnly(testA.output)
    testRuntimeOnly(testB.output)
    testRuntimeOnly("org.spongepowered:mixin:0.8.4")
    testRuntimeOnly("io.github.llamalad7:mixinextras-common:0.5.5")
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("remap")
}

publishing {
    publications {
        create("maven", MavenPublication::class) {
            from(components["java"])
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.compileKotlin {
    compilerOptions {
        // Context parameters become stable in 2.4, but Gradle 9 only guarantees 2.2 which can't compile against 2.4
        // libraries. So to avoid requiring all consumers to upgrade their Gradle, we'll target an older version and
        // opt-in to context parameters via the `-X` option.
        freeCompilerArgs.add("-Xcontext-parameters")
        apiVersion.set(KotlinVersion.KOTLIN_2_2)
        languageVersion.set(KotlinVersion.KOTLIN_2_2)
    }
}
