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
// 自动生成：优先使用随 artifact 分发的预热依赖仓库，避免 Maven Central 429
def warmed = new File("${ABS}").toURI()
gradle.beforeSettings { st ->
    try { st.pluginManagement.repositories.maven { url = warmed; name = 'LocalWarmedDeps' } } catch (Throwable ignored) {}
    try { st.dependencyResolutionManagement.repositories.maven { url = warmed; name = 'LocalWarmedDeps' } } catch (Throwable ignored) {}
}
gradle.allprojects { pr ->
    try { pr.buildscript.repositories.maven { url = warmed; name = 'LocalWarmedDeps' } } catch (Throwable ignored) {}
    try { pr.repositories.maven { url = warmed; name = 'LocalWarmedDeps' } } catch (Throwable ignored) {}
}
EOF
echo "[SCRIPT] installed $INIT_DIR/00-warmed-local-repo.gradle -> $ABS"
