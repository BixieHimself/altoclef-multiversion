#!/usr/bin/env bash
# tools/build-adapters.sh —— 复用现有 10 节点构建链，把节点最终 jar 收集为通用壳分片并回填 manifest。
#
# 职责边界（硬约束）：
#  - 不新写任何构建逻辑：节点产物只由根工程 ./gradlew :<node>:build + 现有
#    .github/scripts/collect-jar.sh 产出；本脚本只做「找产物 / 拷贝 / 算 sha / 写 manifest」。
#  - 不修改 universal/ 下任何文件（含 src/main/resources/adapters/manifest.json）、
#    不改根 build.gradle / root.gradle.kts / settings / versions / .github/scripts。
#    回填结果写到 --staging 下的 manifest.json，由 assemble-universal.sh 注入壳 jar。
#  - 缺节点只 WARN 并列出，不伪造 sha、不把占位写成实值；退出码 0（除非 --require-all）。
#
# 用法：
#   bash tools/build-adapters.sh [--root <repo>] [--staging <dir>] [--dist <dir>]
#                                [--nodes <csv>] [--build] [--build-args '<gradle args>']
#                                [--target legacy|modern|all] [--require-all] [--offline-reuse]
#   --dist      优先从该目录取已收集产物（build.yml 的 altoclef-<node> artifact 解包目录），
#              文件名兼容 altoclef-<node>-<ver>.jar 与 altoclef-adapter-<node>.jar。
#   --build     对缺失节点调用现有链：./gradlew :<node>:build -Ptarget=<group> 后
#               bash .github/scripts/collect-jar.sh --mc <node> --out <dist>（modern 自动加 --non-remap）。
#   --offline-reuse 只查已有产物，不触发 gradle（默认即为只查；显式写出便于 CI 自述）。
#   --require-all 缺任一节点即 exit 3（默认软失败，供「不完整包」流程使用）。
#   --embed-baritone 把该节点 baritone-unoptimized-fabric-<node>.jar 合并进分片，使单个壳 jar
#       自包含底座（源仓库 README 的「两个 jar」口径收成一份）。默认关闭以不改变既有 CI；
#       开启后缺 baritone jar 只告警、不阻断分片收集，由 --require-all 决定是否升级为失败。
#   --baritone-repo 覆盖 baritone jar 的查找根目录（默认 local-maven/cabaletta/baritone-unoptimized-fabric）。

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
STAGING=""
DIST=""
NODES=""
DO_BUILD=0
TARGET="all"
BUILD_ARGS=""
REQUIRE_ALL=0
EMBED_BARITONE=0
BARITONE_REPO=""
MANIFEST_SRC="$ROOT/universal/src/main/resources/adapters/manifest.json"
LOCK="$ROOT/.github/scripts/baritone-lock.json"
ADAPTER_ROOT="adapters"

while [ $# -gt 0 ]; do
  case "$1" in
    --root) ROOT="$(cd "$2" && pwd)"; shift 2;;
    --staging) STAGING="$2"; shift 2;;
    --dist) DIST="$2"; shift 2;;
    --nodes) NODES="$2"; shift 2;;
    --build) DO_BUILD=1; shift;;
    --build-args) BUILD_ARGS="$2"; shift 2;;
    --target) TARGET="$2"; shift 2;;
    --require-all) REQUIRE_ALL=1; shift;;
    --embed-baritone) EMBED_BARITONE=1; shift;;
    --baritone-repo) BARITONE_REPO="$2"; shift 2;;
    --offline-reuse) shift;;
    -h|--help) sed -n '2,22p' "${BASH_SOURCE[0]}"; exit 0;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done

[ -f "$LOCK" ] || { echo "::error::缺少 baritone-lock.json: $LOCK" >&2; exit 1; }
[ -f "$MANIFEST_SRC" ] || { echo "::error::缺少通用壳 manifest: $MANIFEST_SRC" >&2; exit 1; }
command -v python3 >/dev/null || { echo "::error::需要 python3" >&2; exit 1; }
STAGING="${STAGING:-$ROOT/build/universal-staging}"
mkdir -p "$STAGING/$ADAPTER_ROOT"
[ -n "$DIST" ] && mkdir -p "$DIST"

# 节点全集与族/Java 目标以 baritone-lock.json 为唯一真源（10 节点，顺序即 lock 顺序）。
mapfile -t ALL_NODES < <(python3 -c 'import json,sys;print("\n".join(n["mc"] for n in json.load(open(sys.argv[1]))["nodes"]))' "$LOCK")
if [ -n "$NODES" ]; then
  IFS=',' read -r -a NODE_LIST <<<"$NODES"
else
  NODE_LIST=("${ALL_NODES[@]}")
fi
for n in "${NODE_LIST[@]}"; do
  known=0; for a in "${ALL_NODES[@]}"; do [ "$a" = "$n" ] && known=1; done
  [ "$known" -eq 1 ] || { echo "::error::节点 $n 不在 baritone-lock.json 的 10 节点全集内" >&2; exit 2; }
done

node_group() { python3 -c 'import json,sys;d=json.load(open(sys.argv[1]));print(next(n["group"] for n in d["nodes"] if n["mc"]==sys.argv[2]))' "$LOCK" "$1"; }

# 找已有产物：dist 目录优先，其次根工程 collect-jar.sh 的标准出口 versions/<node>/build/libs。
find_existing() {
  local node="$1" found=""
  if [ -n "$DIST" ]; then
    found="$(find "$DIST" -maxdepth 2 -type f \( -name "altoclef-${node}-*.jar" -o -name "altoclef-adapter-${node}.jar" \) \
      ! -name '*sources*' ! -name '*dev*' ! -name '*downgraded*' ! -name '*transformed*' ! -name '*javadoc*' \
      ! -name '*.sha256' | sort | head -1)"
  fi
  if [ -z "$found" ]; then
    found="$(find "$ROOT/versions/$node/build/libs" -maxdepth 1 -type f -name "altoclef-${node}-*.jar" \
      ! -name '*sources*' ! -name '*dev*' ! -name '*downgraded*' ! -name '*transformed*' ! -name '*javadoc*' \
      2>/dev/null | sort | head -1)"
  fi
  [ -n "$found" ] && printf '%s\n' "$found"
  return 0   # 空结果也是正常路径（缺件交由调用方告警），不让 set -e 误杀
}

# 仅调用现有链，不重写构建逻辑；失败不中断，留给下方缺节点告警。
build_node() {
  local node="$1" group="$2" target="$3"
  echo "[$node] 调用现有链：./gradlew :$node:build -Ptarget=$target"
  ( cd "$ROOT" && ./gradlew ":$node:build" "-Ptarget=$target" --no-daemon ${BUILD_ARGS:+"$BUILD_ARGS"} ) \
    || { echo "::warning::[$node] :$node:build 失败，保留缺件状态" >&2; return 1; }
  local args=(--mc "$node" --out "${DIST:-$STAGING/incoming}")
  [ "$group" = "modern" ] && args+=(--non-remap)
  ( cd "$ROOT" && bash .github/scripts/collect-jar.sh "${args[@]}" ) \
    || { echo "::warning::[$node] collect-jar.sh 失败" >&2; return 1; }
}

declare -a OK_NODES=() MISSING_NODES=()
for node in "${NODE_LIST[@]}"; do
  group="$(node_group "$node")"
  target="$TARGET"; [ "$TARGET" = "all" ] && target="$group"
  src="$(find_existing "$node")"
  if [ -z "$src" ] && [ "$DO_BUILD" -eq 1 ]; then
    build_node "$node" "$group" "$target" || true
    src="$(find_existing "$node")"
  fi
  if [ -z "$src" ] || [ ! -s "$src" ]; then
    MISSING_NODES+=("$node")
    echo "::warning::[$node] 分片缺失（group=$group）：未找到成功产物，manifest 该节点 sha256 保持占位，不伪装修齐" >&2
    continue
  fi
  dst="$STAGING/$ADAPTER_ROOT/altoclef-adapter-$node.jar"
  cp -f "$src" "$dst"
  if [ "$EMBED_BARITONE" -eq 1 ]; then
    brepo="${BARITONE_REPO:-$ROOT/local-maven/cabaletta/baritone-unoptimized-fabric}"
    bjar=""
    # artifact 解包目录层级不固定（node-dist/baritone-<mc>/... 或 local-maven/.../<mc>/...），
    # 故按节点名限定目录、按 artifactId 限定文件名递归找，排除 altoclef/adapter/sources/dev。
    for base in "$brepo" "${DIST:-/nonexistent}"; do
      [ -d "$base" ] || continue
      # -path 用精确目录段 */$node/*：* 不跨 /，故 1.21.1 不会误配 1.21.10/1.21.11 的 artifact。
      bjar="$(find "$base" -type f -name 'baritone*.jar' \
        -path "*/$node/*" ! -name '*sources*' ! -name '*javadoc*' ! -name '*dev*' \
        ! -name '*altoclef*' ! -name '*adapter*' 2>/dev/null | sort | head -1)"
      [ -n "$bjar" ] && break
      # artifact 解包后可能没有独立版本目录，退化为文件名带精确 -<node>.jar。
      bjar="$(find "$base" -type f -name "baritone*-$node.jar" \
        ! -name '*sources*' ! -name '*javadoc*' ! -name '*dev*' \
        ! -name '*altoclef*' ! -name '*adapter*' 2>/dev/null | sort | head -1)"
      [ -n "$bjar" ] && break
    done
    if [ -n "$bjar" ]; then
      if python3 "$ROOT/tools/embed-baritone.py" --adapter "$dst" --baritone "$bjar" \
          --out "$dst" --json "$STAGING/embed-$node.json"; then
        echo "[$node] 底座已内嵌: $bjar"
      else
        echo "::warning::[$node] 底座内嵌失败，分片保持原样（运行时可能缺 baritone.**）" >&2
      fi
    else
      echo "::warning::[$node] 未找到 baritone jar（已试 $brepo/$node/ 与 dist），分片未内嵌底座" >&2
    fi
  fi
  sum="$(sha256sum "$dst" | awk '{print $1}')"
  OK_NODES+=("$node")
  echo "[$node] $src -> $dst  sha256=$sum"
done

# 清掉上次运行遗留的「本次缺件节点」旧分片，避免 staging 里混入过期 jar 冒充齐备。
for node in "${MISSING_NODES[@]}"; do
  rm -f "$STAGING/$ADAPTER_ROOT/altoclef-adapter-$node.jar"
done

# 回填 manifest：只改 file / sha256（以及 lock 实值的 baritone.version / lockSha），
# 基于 universal 源 manifest 生成副本，schema / group / javaTarget / mapping 等保持原样。
python3 - "$MANIFEST_SRC" "$LOCK" "$STAGING/$ADAPTER_ROOT" "$STAGING/manifest.json" "${MISSING_NODES[@]}" <<'PY'
import json, hashlib, sys, pathlib
src, lock, adapters, out, *missing = sys.argv[1:]
m = json.load(open(src, encoding="utf-8"))
l = json.load(open(lock, encoding="utf-8"))
by_mc = {n["mc"]: n for n in l["nodes"]}
missing = set(missing)
for node, e in m["nodes"].items():
    e["file"] = f"altoclef-adapter-{node}.jar"
    lk = by_mc.get(node, {})
    if lk.get("baritone_version"):
        e.setdefault("baritone", {})["version"] = lk["baritone_version"]
    if lk.get("sha"):
        e.setdefault("baritone", {})["lockSha"] = lk["sha"]
    if node in missing:
        e["sha256"] = "待构建回填"
        e["status"] = "missing"
        continue
    p = pathlib.Path(adapters) / e["file"]
    if not p.is_file() or p.stat().st_size == 0:
        e["sha256"] = "待构建回填"
        e["status"] = "missing"
        continue
    e["sha256"] = hashlib.sha256(p.read_bytes()).hexdigest()
    e["status"] = "present"
m["generatedBy"] = "tools/build-adapters.sh"
m["complete"] = all(v.get("status") == "present" for v in m["nodes"].values())
m["note"] = (m.get("note", "") + " | 本副本由 tools/build-adapters.sh 依据 baritone-lock.json 实值回填；"
             "源文件 universal/src/main/resources/adapters/manifest.json 未被修改。")
pathlib.Path(out).write_text(json.dumps(m, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(f"manifest -> {out}  complete={m['complete']}")
PY
cp -f "$STAGING/manifest.json" "$STAGING/$ADAPTER_ROOT/manifest.json"

{
  echo "# build-adapters report"
  echo "staging=$STAGING"
  echo "present=${OK_NODES[*]:-none}"
  echo "missing=${MISSING_NODES[*]:-none}"
  echo "complete=$([ ${#MISSING_NODES[@]} -eq 0 ] && echo true || echo false)"
} | tee "$STAGING/build-adapters.report"

if [ ${#MISSING_NODES[@]} -gt 0 ]; then
  echo "::warning::分片不齐：缺 ${#MISSING_NODES[@]}/${#NODE_LIST[@]} 个节点 -> ${MISSING_NODES[*]}" >&2
  if [ "$REQUIRE_ALL" -eq 1 ]; then exit 3; fi
fi
exit 0
