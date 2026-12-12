#!/usr/bin/env bash
# tools/verify-adapter.sh —— 逐分片硬校验，失败点名节点，不静默跳过。
#
# 对每个 manifest 节点依次检查：
#   1. adapters/<file> 存在且非空；
#   2. zip 完整（unzip -tqq，且能列出条目）；
#   3. sha256 与 manifest 一致（占位「待构建回填」= 失败，报节点名）；
#   4. javap 读 class major：legacy(1.21.x)=65(Java 21)，modern(26.x)=69(Java 25)；
#      无 class 的分片（纯资源占位）报 INVALID，不冒充通过；
#   5. 26.x 分片内不得出现 net/minecraft/class_*（intermediary 残留，modern 必须 mojmap）。
# 额外：manifest 节点数必须=10、file 与约定 altoclef-adapter-<node>.jar 一致、
#       group/javaTarget 与 baritone-lock.json 一致（防手改错 1.21.11→modern）。
#
# 用法：bash tools/verify-adapter.sh [--staging <dir>] [--manifest <file>] [--adapters <dir>]
#                                    [--nodes <csv>] [--json <report.json>] [--allow-missing]
# 退出码：0 全通过；1 有校验失败；2 参数/环境错误。
# --allow-missing 仅把「缺件」降级为 WARN（供不完整包流程），其它失败仍 exit 1。

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
STAGING="$ROOT/build/universal-staging"
MANIFEST=""
ADAPTERS=""
NODES=""
JSON_REPORT=""
ALLOW_MISSING=0
LOCK="$ROOT/.github/scripts/baritone-lock.json"

while [ $# -gt 0 ]; do
  case "$1" in
    --staging) STAGING="$2"; shift 2;;
    --manifest) MANIFEST="$2"; shift 2;;
    --adapters) ADAPTERS="$2"; shift 2;;
    --nodes) NODES="$2"; shift 2;;
    --json) JSON_REPORT="$2"; shift 2;;
    --allow-missing) ALLOW_MISSING=1; shift;;
    -h|--help) sed -n '2,20p' "${BASH_SOURCE[0]}"; exit 0;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
MANIFEST="${MANIFEST:-$STAGING/manifest.json}"
[ -f "$MANIFEST" ] || MANIFEST="$ROOT/universal/src/main/resources/adapters/manifest.json"
ADAPTERS="${ADAPTERS:-$STAGING/adapters}"
[ -f "$MANIFEST" ] || { echo "::error::manifest 不存在: $MANIFEST" >&2; exit 2; }
[ -f "$LOCK" ] || { echo "::error::lock 不存在: $LOCK" >&2; exit 2; }
command -v python3 >/dev/null && command -v unzip >/dev/null || { echo "::error::需要 python3 与 unzip" >&2; exit 2; }

TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
JAVAP="$(command -v javap || true)"
if [ -z "$JAVAP" ]; then
  for c in "${JAVA_HOME:-/nonexistent}/bin/javap" /usr/lib/jvm/*/bin/javap /usr/local/openjdk-*/bin/javap; do
    [ -x "$c" ] && { JAVAP="$c"; break; }
  done
fi

FAIL=0
declare -a RESULTS=()
fail_node() { local node="$1"; shift; echo "::error::[节点 $node] $*" >&2; FAIL=1; RESULTS+=("$node|FAIL|$*"); }
warn_node() { local node="$1"; shift; echo "::warning::[节点 $node] $*" >&2; RESULTS+=("$node|WARN|$*"); }
pass_node() { local node="$1"; shift; echo "[节点 $node] OK  $*"; RESULTS+=("$node|PASS|$*"); }

# manifest 结构 + lock 交叉校验（节点全集、族、javaTarget、文件名）
python3 - "$MANIFEST" "$LOCK" >"$TMP/plan.tsv" <<'PY' || { echo "::error::manifest/lock 结构校验失败" >&2; exit 2; }
import json,sys,re
m=json.load(open(sys.argv[1],encoding="utf-8")); l=json.load(open(sys.argv[2],encoding="utf-8"))
lock={n["mc"]:n for n in l["nodes"]}
nodes=m.get("nodes",{})
if set(nodes)!=set(lock):
    print(f"MANIFEST_NODES_MISMATCH manifest={sorted(nodes)} lock={sorted(lock)}",file=sys.stderr); sys.exit(2)
if len(nodes)!=10:
    print(f"MANIFEST_NODE_COUNT={len(nodes)} expected 10",file=sys.stderr); sys.exit(2)
for k,e in nodes.items():
    want=f"altoclef-adapter-{k}.jar"
    if e.get("file")!=want: print(f"FILE_FIELD_MISMATCH {k}: {e.get('file')} != {want}",file=sys.stderr); sys.exit(2)
    if e.get("group")!=lock[k]["group"]: print(f"GROUP_MISMATCH {k}",file=sys.stderr); sys.exit(2)
    jt=21 if lock[k]["group"]=="legacy" else 25
    if e.get("javaTarget")!=jt: print(f"JAVA_TARGET_MISMATCH {k}: {e.get('javaTarget')} != {jt}",file=sys.stderr); sys.exit(2)
    print("\t".join([k,e["file"],str(e.get("sha256","")),lock[k]["group"],str(jt)]))
PY

mapfile -t PLAN < "$TMP/plan.tsv"
[ "${#PLAN[@]}" -eq 10 ] || { echo "::error::计划表节点数=${#PLAN[@]}，期望 10" >&2; exit 2; }
WANT_NODES="$(cut -f1 "$TMP/plan.tsv" | tr '\n' ' ')"
[ -n "${NODES:-}" ] && echo "::notice::--nodes=$NODES 仅作选择性复核；manifest 10 节点结构仍全量校验（全集：$WANT_NODES）"

for row in "${PLAN[@]}"; do
  IFS=$'\t' read -r node file sha group jtarget <<<"$row"
  if [ -n "$NODES" ]; then
    sel=0; IFS=',' read -r -a selarr <<<"$NODES"; for s in "${selarr[@]}"; do [ "$s" = "$node" ] && sel=1; done
    [ "$sel" -eq 1 ] || continue
  fi
  jar="$ADAPTERS/$file"
  want_major=65; [ "$group" = "modern" ] && want_major=69

  if [ ! -e "$jar" ]; then
    if [ "$ALLOW_MISSING" -eq 1 ]; then warn_node "$node" "缺文件 $jar（--allow-missing，产物不完整）";
    else fail_node "$node" "缺文件 $jar（期望路径 adapters/$file）"; fi
    continue
  fi
  if [ ! -s "$jar" ]; then fail_node "$node" "空文件 $jar"; continue; fi

  if ! unzip -tqq "$jar" >/dev/null 2>&1; then fail_node "$node" "zip 完整性失败（unzip -t）: $jar"; continue; fi
  entries="$(unzip -Z1 "$jar" 2>/dev/null | wc -l)"
  [ "$entries" -gt 0 ] || { fail_node "$node" "zip 无条目"; continue; }

  if [[ ! "$sha" =~ ^[0-9a-fA-F]{64}$ ]]; then
    fail_node "$node" "manifest sha256 非 64 位实值（占位『${sha:-空}』），拒绝视为校验通过"
  else
    actual="$(sha256sum "$jar" | awk '{print $1}')"
    if [ "${actual,,}" != "${sha,,}" ]; then
      fail_node "$node" "sha256 不一致：manifest=$sha actual=$actual（$file）"
    else
      echo "[$node] sha256 OK ${actual:0:16}…"
    fi
  fi

  # class major：取分片内第一个 .class，用 javap -verbose 读 major version（不依赖 JDK 版本跑 class）。
  cls="$(unzip -Z1 "$jar" | grep -m1 '\.class$' || true)"
  if [ -z "$cls" ]; then
    fail_node "$node" "分片内无 .class，无法判定 class major（期望 $want_major）"
  elif [ -z "$JAVAP" ]; then
    fail_node "$node" "未找到 javap，无法校验 class major（$cls）；请配置 JAVA_HOME 或安装 JDK"
  else
    rm -rf "$TMP/cls"; mkdir -p "$TMP/cls"
    if ! unzip -qq -o "$jar" "$cls" -d "$TMP/cls" >/dev/null 2>&1; then
      fail_node "$node" "解出 $cls 失败"
    else
      major="$( "$JAVAP" -verbose "$TMP/cls/$cls" 2>/dev/null | awk '/major version/{print $3; exit}' )"
      if [ -z "$major" ]; then
        fail_node "$node" "javap 未读出 major（$cls）"
      elif [ "$major" != "$want_major" ]; then
        fail_node "$node" "class major=$major，期望 $want_major（group=$group / Java $jtarget），样本 $cls"
      else
        echo "[$node] class major=$major OK（$cls）"
      fi
    fi
  fi

  # modern 分片不得含 intermediary 名（net/minecraft/class_*）。
  if [ "$group" = "modern" ]; then
    hits="$(unzip -Z1 "$jar" | grep -m5 -E '(^|/)net/minecraft/class_[^/]*(\.class)?$' || true)"
    if [ -n "$hits" ]; then
      fail_node "$node" "26.x 分片含 net/minecraft/class_* 中间名残留: $(echo "$hits" | tr '\n' ' ')"
    else
      echo "[$node] 无 net/minecraft/class_* 残留 OK"
    fi
  fi

  if [ "$FAIL" -eq 0 ]; then pass_node "$node" "$file group=$group major=$want_major"; fi
done

if [ "$FAIL" -ne 0 ]; then
  echo "::error::分片校验失败节点：$(printf '%s\n' "${RESULTS[@]}" | awk -F'|' '$2=="FAIL"{print $1}' | tr '\n' ' ')" >&2
fi
[ -n "$JSON_REPORT" ] && {
  mkdir -p "$(dirname "$JSON_REPORT")"
  python3 - "$JSON_REPORT" "${RESULTS[@]}" <<'PY'
import json,sys
out=sys.argv[1]; rows=sys.argv[2:]
d={"ok":all(r.split("|",1)[1].split("|",1)[0]!="FAIL" for r in rows) if rows else True,
   "results":[{"node":r.split("|")[0],"status":r.split("|")[1],"detail":r.split("|",2)[2]} for r in rows]}
open(out,"w",encoding="utf-8").write(json.dumps(d,ensure_ascii=False,indent=2)+"\n")
PY
}
exit "$FAIL"
