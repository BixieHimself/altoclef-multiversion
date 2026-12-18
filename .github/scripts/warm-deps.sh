#!/usr/bin/env bash
# 把依赖下载成一份可复用的离线 maven 仓库，供本次 run 的全部 job 共享。
#
# 用户口径：依赖本地化，使每次构建不再频繁打 Maven Central 触发 429。
# 本脚本只在 probe job 串行执行一次；产物作为 baritone-deps artifact 分发给
# 下游 10 个 job，根 settings / build.gradle / 复合构建均把 local-maven 放在
# 仓库列表首位，Gradle 优先命中本地，远程只作最后兜底。
#
# 与逐坐标清单的旧实现不同：offline_repo.py 会递归解析 POM 的 <parent> 与
# compile/runtime <dependencies> 直到闭包稳定，因此不会再出现"每轮冒出一个
# 新的 429 坐标就手工加一行"的循环。
set -uo pipefail

REPO_DIR="local-maven"
while [ $# -gt 0 ]; do
  case "$1" in
    --repo) REPO_DIR="$2"; shift 2;;
    -h|--help) sed -n '2,/^set -uo pipefail/p' "$0" | sed '$d'; exit 0;;
    *) echo "FATAL unknown arg: $1" >&2; exit 2;;
  esac
done

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SEEDS="$SCRIPT_DIR/warm-deps.seeds"
mkdir -p "$REPO_DIR"

echo "[SCRIPT] 离线仓库种子: $(grep -vcE '^[[:space:]]*(#|$)' "$SEEDS") 条"
if ! python3 "$SCRIPT_DIR/offline_repo.py" --repo "$REPO_DIR" --seeds "$SEEDS"; then
  echo "::error::offline-repo 闭包构建失败，终止分发；请重跑 probe 而非让下游各自兜底"
  exit 1
fi

# 闭包自洽性门禁：父 POM、compile/runtime 依赖、jar 有效性、sha256、metadata 全部核验。
# 校验不过就拒绝分发 artifact，避免 10 个下游 job 各自回远程把 429 放大。
if ! python3 "$SCRIPT_DIR/verify_offline_repo.py" --repo "$REPO_DIR" \
      --json diag/verify-offline-repo.json --strict-metadata; then
  echo "::error::离线仓库闭包校验失败，终止分发；请重跑 probe 而非让下游各自兜底"
  exit 1
fi

JARS=$(find "$REPO_DIR" -name '*.jar' -size +0 | wc -l)
POMS=$(find "$REPO_DIR" -name '*.pom' -size +0 | wc -l)
echo "[SCRIPT] warm-deps 完成: jar=$JARS pom=$POMS repo=$REPO_DIR"
[ "$JARS" -gt 0 ] && [ "$POMS" -gt 0 ] || { echo "::error::预热仓库为空"; exit 1; }
exit 0
