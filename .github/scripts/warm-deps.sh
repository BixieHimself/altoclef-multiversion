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

# 完整性门禁：父 POM 必须全部落地，否则 Gradle 解析任一 POM 时仍会回远程撞 429。
python3 - "$REPO_DIR" <<'PY' || exit 1
import sys, re, pathlib
repo = pathlib.Path(sys.argv[1])
BLOCK = re.compile(r"<parent[^>]*>(.*?)</parent>", re.S | re.I)
def tag(block, name):
    m = re.search(rf"<{name}>([^<]+)</{name}>", block, re.S | re.I)
    return m.group(1).strip() if m else None
missing = []
for pom in repo.rglob("*.pom"):
    try: text = pom.read_text(encoding="utf-8")
    except Exception: continue
    m = BLOCK.search(text)
    if not m: continue
    g, a, v = tag(m.group(1), "groupId"), tag(m.group(1), "artifactId"), tag(m.group(1), "version")
    if not all((g, a, v)) or "${" in (v or ""): continue
    dest = repo / g.replace(".", "/") / a / v / f"{a}-{v}.pom"
    if not (dest.is_file() and dest.stat().st_size > 0):
        missing.append(f"{g}:{a}:{v}")
if missing:
    print("::error::父 POM 缺失: " + " ".join(sorted(set(missing))[:40]))
    sys.exit(1)
print("[SCRIPT] 父 POM 完整性门禁通过")
PY

JARS=$(find "$REPO_DIR" -name '*.jar' -size +0 | wc -l)
POMS=$(find "$REPO_DIR" -name '*.pom' -size +0 | wc -l)
echo "[SCRIPT] warm-deps 完成: jar=$JARS pom=$POMS repo=$REPO_DIR"
[ "$JARS" -gt 0 ] && [ "$POMS" -gt 0 ] || { echo "::error::预热仓库为空"; exit 1; }
exit 0
