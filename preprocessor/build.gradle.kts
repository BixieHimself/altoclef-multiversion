/* Copyright (C) 2019 Jonas Herzig <me@johni0702.de>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

plugins {
    `kotlin-dsl`
    `maven-publish`
    groovy
}

group = "com.github.replaymod"
version = "SNAPSHOT"

val kotestVersion = project.extra["kotestVersion"] as String

gradlePlugin {
    plugins {
        register("preprocess") {
            id = "com.replaymod.preprocess"
            implementationClass = "com.replaymod.gradle.preprocess.PreprocessPlugin"
        }
        register("preprocess-root") {
            id = "com.replaymod.preprocess-root"
            implementationClass = "com.replaymod.gradle.preprocess.RootPreprocessPlugin"
        }
    }
}

// vendored: no toolchain pin — compile with the Gradle JVM (21/25 on CI), avoids toolchain provisioning


tasks.withType<Test> {
    useJUnitPlatform()
}

repositories {
    mavenLocal()
    // warm-deps 预热产物（kotlin-analysis-api/mapping-io/asm 等）随 artifact 落在
    // 主仓库根的 local-maven；放首位使 CI 不再直连 Maven Central 触发 429。
    // （本地独立构建时该目录可能不存在，Gradle 会忽略空仓库，无害。）
    maven { url = uri("${rootDir}/../local-maven") }
    mavenCentral()
    maven(url = "https://jitpack.io")
    maven(url = "https://maven.fabricmc.net")
}

dependencies {
    implementation(gradleApi())
    implementation(localGroovy())
    // Note: Version needs to be kept in-sync with the one in `PreprocessPlugin.setupRemapClasspath`
    compileOnly("com.github.replaymod:remap:5755a0125325d9630aded76e539ad6d303742392")
    implementation("net.fabricmc:mapping-io:0.6.1")
    implementation("org.ow2.asm:asm:9.9.1")

    compileOnly("net.fabricmc:fabric-loom:1.7.4")

    testImplementation("io.kotest:kotest-runner-junit5-jvm:$kotestVersion")
    testImplementation("io.kotest:kotest-assertions-core-jvm:$kotestVersion")
}
