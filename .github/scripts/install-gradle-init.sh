#!/usr/bin/env bash
# .github/scripts/install-gradle-init.sh —— 把预热依赖仓库装进全局 Gradle init script。
#
# 用户口径：依赖落地到别处，使每次构建不再频繁打 Maven Central 触发 429。
# settings.gradle.kts 的 pluginManagement 只能覆盖外层构建的插件 marker，
# 覆盖不了 includeBuild("preprocessor") 复合构建自己的 buildscript classpath
# （Runner 实证：error_prone_annotations-2.27.0.jar 仍从 plugins.gradle.org 取并 429）。
# 全局 init script 对所有 Gradle 调用（含复合构建、上游 clone 的构建）生效。
set -euo pipefail

REPO="local-maven"
while [ $# -gt 0 ]; do
  case "$1" in
    --repo) REPO="$2"; shift 2;;
    -h|--help) sed -n '2,/^set -euo pipefail/p' "$0" | sed '$d'; exit 0;;
    *) echo "FATAL unknown arg: $1" >&2; exit 2;;
  esac
done

[ -d "$REPO" ] || { echo "::warning::$REPO 不存在，跳过 init script 安装"; exit 0; }
ABS="$(cd "$REPO" && pwd)"
INIT_DIR="${GRADLE_USER_HOME:-$HOME/.gradle}/init.d"
mkdir -p "$INIT_DIR"
cat > "$INIT_DIR/00-warmed-local-repo.gradle" <<EOF
// 自动生成：把随 artifact 分发的预热依赖仓库置于所有仓库列表首位，避免 Maven Central 429
def warmed = new File("${ABS}").toURI()
def addWarmedFirst = { handler, label ->
    try {
        def r = handler.maven { url = warmed; name = 'LocalWarmedDeps' }
        try {
            handler.remove(r)
            handler.addFirst(r)
        } catch (Throwable t) {
            // 追加亦可用（优先级较低），但不再静默：给出可观测提示
            println "[AltoClef][init] " + label + " 不支持 addFirst，预热仓库退为追加: " + t
        }
    } catch (Throwable t) {
        println "[AltoClef][init] " + label + " 注入预热仓库失败（非静默）: " + t
    }
}
// 刻意不碰 settings 级的 pluginManagement / dependencyResolutionManagement：
// Runner 实证（run 49647702139）在 beforeSettings 里访问 st.pluginManagement.repositories
// 会让 settings.gradle.kts 的 pluginManagement { repositories { ... } } 块不再注册，
// 最终插件仓库只剩 LocalWarmedDeps，导致 org.jetbrains.kotlin.jvm 等 plugin marker 无法解析
// （"Searched in the following repositories: LocalWarmedDeps"）。settings.gradle.kts 已把
// file("local-maven") 放在 pluginManagement 首位，无需 init 再注入。
gradle.allprojects { pr ->
    addWarmedFirst(pr.buildscript.repositories, 'buildscript:' + pr.name)
    addWarmedFirst(pr.repositories, 'project:' + pr.name)
}
EOF
echo "[SCRIPT] installed $INIT_DIR/00-warmed-local-repo.gradle -> $ABS"
