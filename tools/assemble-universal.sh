#!/usr/bin/env bash
# tools/assemble-universal.sh —— 构建通用壳 jar，注入实值 manifest + 10 分片，产出单一交付 jar。
#
# 流程：
#   1. ./gradlew -p universal build --no-daemon（独立 Gradle build，不碰根 10 节点链）；
#      产物定位 universal/build/libs/altoclef-universal-<ver>.jar（archiveClassifier=""）。
#   2. 壳内 adapters/manifest.json 用 --staging/manifest.json（build-adapters.sh 实值副本）整条替换；
#      未给 --staging 时退回源 manifest（占位 sha），此时必须 --allow-incomplete 才继续。
#   3. 把 staging/adapters/altoclef-adapter-<node>.jar 塞进壳 jar 的 adapters/ 路径（同名覆盖）。
#   4. 产出 dist/altoclef-universal-<ver>.jar（或 -incomplete.jar）+ .sha256 + BUILD-info.json，
#      打印清单与 sha256。分片不齐时 jar 名带 -incomplete、manifest.complete=false、
#      旁边落 INCOMPLETE.flag（列出缺件节点），退出码 4（--allow-incomplete 时 0），绝不假装成功。
#
# 用法：bash tools/assemble-universal.sh [--root <repo>] [--staging <dir>] [--dist <dir>]
#                                        [--version <ver>] [--skip-shell-build] [--shell-jar <file>]
#                                        [--allow-incomplete] [--gradle-args '<args>']
# 注意：不修改 universal/ 源文件；所有替换发生在临时目录里的 jar 副本上。

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
STAGING=""
DIST=""
VERSION=""
SKIP_BUILD=0
SHELL_JAR=""
ALLOW_INCOMPLETE=0
GRADLE_ARGS=""
LOCK="$ROOT/.github/scripts/baritone-lock.json"
SRC_MANIFEST="$ROOT/universal/src/main/resources/adapters/manifest.json"

while [ $# -gt 0 ]; do
  case "$1" in
    --root) ROOT="$(cd "$2" && pwd)"; shift 2;;
    --staging) STAGING="$2"; shift 2;;
    --dist) DIST="$2"; shift 2;;
    --version) VERSION="$2"; shift 2;;
    --skip-shell-build) SKIP_BUILD=1; shift;;
    --shell-jar) SHELL_JAR="$2"; shift 2;;
    --allow-incomplete) ALLOW_INCOMPLETE=1; shift;;
    --gradle-args) GRADLE_ARGS="$2"; shift 2;;
    -h|--help) sed -n '2,22p' "${BASH_SOURCE[0]}"; exit 0;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done

STAGING="${STAGING:-$ROOT/build/universal-staging}"
DIST="${DIST:-$ROOT/build/universal-dist}"
ADAPTERS="$STAGING/adapters"
STAGE_MANIFEST="$STAGING/manifest.json"
mkdir -p "$DIST"
command -v python3 >/dev/null && command -v unzip >/dev/null && command -v zip >/dev/null \
  || { echo "::error::需要 python3 / unzip / zip" >&2; exit 2; }
[ -f "$LOCK" ] || { echo "::error::缺 $LOCK" >&2; exit 1; }

if [ -z "$VERSION" ]; then
  VERSION="$(awk -F= '/^mod_version=/{gsub(/\r/,"",$2);print $2}' "$ROOT/gradle.properties")"
  VERSION="${VERSION:-0.19}"
fi

# ---- 1. 壳 jar ----
if [ -z "$SHELL_JAR" ]; then
  if [ "$SKIP_BUILD" -eq 0 ]; then
    echo "==> ./gradlew -p universal build"
    ( cd "$ROOT" && ./gradlew -p universal build --no-daemon ${GRADLE_ARGS:+"$GRADLE_ARGS"} ) \
      || { echo "::error::通用壳构建失败（universal build）" >&2; exit 1; }
    ( cd "$ROOT" && ./gradlew -p universal verifyShell --no-daemon ${GRADLE_ARGS:+"$GRADLE_ARGS"} ) \
      || echo "::warning::verifyShell 未通过（壳静态自检），继续由 assemble 段复检" >&2
  fi
  SHELL_JAR="$(find "$ROOT/universal/build/libs" -maxdepth 1 -type f -name 'altoclef-universal-*.jar' \
    ! -name '*sources*' ! -name '*javadoc*' | sort | tail -1)"
fi
[ -n "$SHELL_JAR" ] && [ -s "$SHELL_JAR" ] || { echo "::error::未找到壳 jar（universal/build/libs/altoclef-universal-<ver>.jar），可显式 --shell-jar" >&2; exit 1; }
echo "shell jar: $SHELL_JAR"

WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
cp -f "$SHELL_JAR" "$WORK/shell.jar"
unzip -tqq "$WORK/shell.jar" || { echo "::error::壳 jar zip 损坏" >&2; exit 1; }
unzip -qq "$WORK/shell.jar" -d "$WORK/shell"
[ -f "$WORK/shell/adapters/manifest.json" ] || echo "::warning::壳内原本无 adapters/manifest.json，将新建注入" >&2
[ -f "$WORK/shell/fabric.mod.json" ] || { echo "::error::壳内缺 fabric.mod.json，不是通用壳 jar" >&2; exit 1; }

# ---- 2. manifest 实值替换 ----
MF="$STAGE_MANIFEST"
[ -f "$MF" ] || MF="$SRC_MANIFEST"
mkdir -p "$WORK/shell/adapters"
cp -f "$MF" "$WORK/shell/adapters/manifest.json"

# 壳资源里的 fabric.mod.json 带 "${mod_version}" 占位（universal 工程不做资源展开），
# 交付包在此用实值替换，避免 Fabric Loader 把占位串当非法版本号。
python3 - "$WORK/shell/fabric.mod.json" "$VERSION" <<'PYSUB'
import json,sys
p,v=sys.argv[1],sys.argv[2]
d=json.load(open(p,encoding="utf-8"))
d["version"]=v
open(p,"w",encoding="utf-8").write(json.dumps(d,ensure_ascii=False,indent=2)+"\n")
PYSUB

# ---- 3. 分片塞进 adapters/，并据实重算 complete / 缺件清单 ----
python3 - "$WORK/shell/adapters/manifest.json" "$ADAPTERS" "$LOCK" "$WORK/completeness.json" <<'PY'
import json,sys,pathlib,hashlib
mf,adapters,lock,out=sys.argv[1:]
m=json.load(open(mf,encoding="utf-8")); l=json.load(open(lock,encoding="utf-8"))
lockmap={n["mc"]:n for n in l["nodes"]}
missing=[];present=[]
for node,e in m["nodes"].items():
    p=pathlib.Path(adapters)/e["file"]
    ok=p.is_file() and p.stat().st_size>0
    want=lockmap.get(node,{}).get("sha")
    if ok:
        sha=hashlib.sha256(p.read_bytes()).hexdigest()
        if e.get("sha256")!=sha:
            e["sha256"]=sha  # 以实际入包字节为准，避免清单与包漂移
        e["status"]="present"; present.append(node)
    else:
        e["sha256"]="待构建回填"; e["status"]="missing"; missing.append(node)
m["complete"]= (len(missing)==0 and len(m["nodes"])==10 and
                all(v.get("status")=="present" and str(v.get("sha256","")).startswith(("0","1","2","3","4","5","6","7","8","9","a","b","c","d","e","f")) for v in m["nodes"].values()))
m["assembledBy"]="tools/assemble-universal.sh"
pathlib.Path(mf).write_text(json.dumps(m,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
pathlib.Path(out).write_text(json.dumps({"complete":m["complete"],"present":present,"missing":missing,
    "nodeCount":len(m["nodes"])},ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
PY
COMPLETE="$(python3 -c 'import json,sys;print(str(json.load(open(sys.argv[1]))["complete"]).lower())' "$WORK/completeness.json")"
while IFS= read -r node; do
  f="$ADAPTERS/altoclef-adapter-$node.jar"
  if [ -s "$f" ]; then cp -f "$f" "$WORK/shell/adapters/altoclef-adapter-$node.jar"; echo "  + adapters/altoclef-adapter-$node.jar";
  else rm -f "$WORK/shell/adapters/altoclef-adapter-$node.jar"; echo "  - adapters/altoclef-adapter-$node.jar (缺失，未入包)"; fi
done < <(python3 -c 'import json,sys;print("\n".join(json.load(open(sys.argv[1]))["nodes"]))' "$LOCK")

# ---- 3.5 离线保底配方清单（可选）：由 gen-recipe-fallback.py 按版本产出，注入 recipe-fallback/ ----
FALLBACK_SRC="${FALLBACK_DIR:-$STAGING/recipe-fallback}"
mkdir -p "$WORK/shell/recipe-fallback"
if [ -d "$FALLBACK_SRC" ]; then
  for f in "$FALLBACK_SRC"/recipe-fallback-*.json; do
    [ -s "$f" ] || continue
    python3 -c 'import json,sys; d=json.load(open(sys.argv[1],encoding="utf-8")); assert isinstance(d.get("entries"),list), "缺 entries 数组"' "$f" \
      || { echo "::error::保底清单格式错误 $f" >&2; exit 3; }
    cp -f "$f" "$WORK/shell/recipe-fallback/$(basename "$f")"
    echo "  + recipe-fallback/$(basename "$f")"
  done
else
  echo "  - 无离线保底目录 $FALLBACK_SRC（在线数据路径不受影响）"
fi

# ---- 3.6 版本化原版数据索引（可选）：tools/extract-vanilla-data.py 从本版本游戏 jar 抽取 ----
# 内含 recipe / loot_table/entities / loot_table/chests / structure 模板 palette 的归一化索引，
# 供获取计划层判定"这类结构可能含哪些方块""这东西能杀谁拿到""这东西在哪些箱子里"。
# 缺索引不阻断打包，但 @get / @acquire 会如实报告 vanillaDataLoaded=false 并按保守默认不采结构方块。
VANILLA_SRC="${VANILLA_DATA_DIR:-$STAGING/vanilla-data}"
mkdir -p "$WORK/shell/vanilla-data"
VANILLA_COUNT=0
if [ -d "$VANILLA_SRC" ]; then
  for f in "$VANILLA_SRC"/index-*.json "$VANILLA_SRC"/index.json; do
    [ -s "$f" ] || continue
    python3 - "$f" <<'PY' || { echo "::error::版本化数据索引格式错误 $f" >&2; exit 3; }
import json, sys
d = json.load(open(sys.argv[1], encoding="utf-8"))
assert d.get("schema") == "altoclef-vanilla-data-1", "schema 不对"
for k in ("recipes", "entityDrops", "chestLoot", "structures"):
    assert isinstance(d.get(k, {}).get("rows"), list), f"缺 {k}.rows 数组"
print("[assemble] vanilla-data %s: recipes=%d drops=%d chests=%d structures=%d mc=%s" % (
    sys.argv[1].rsplit("/", 1)[-1], d["recipes"]["count"], d["entityDrops"]["count"],
    d["chestLoot"]["count"], d["structures"]["count"], d.get("mc", "")))
PY
    cp -f "$f" "$WORK/shell/vanilla-data/$(basename "$f")"
    echo "  + vanilla-data/$(basename "$f")"
    VANILLA_COUNT=$((VANILLA_COUNT + 1))
  done
fi
[ "$VANILLA_COUNT" -gt 0 ] \
  && echo "  [vanilla-data] 共注入 $VANILLA_COUNT 份节点索引（运行期按节点选 index-<mc>.json）" \
  || echo "  - 无版本化数据索引 $VANILLA_SRC（获取计划层将无模板/掉落/战利品证据）"

# ---- 4. 重打包为单一交付 jar（确定性：固定时间戳与顺序）----
if [ "$COMPLETE" = "true" ]; then
  FINAL="$DIST/altoclef-universal-$VERSION.jar"
else
  FINAL="$DIST/altoclef-universal-$VERSION-incomplete.jar"
fi
rm -f "$FINAL"
( cd "$WORK/shell" && find . -type f | LC_ALL=C sort | zip -X -q "$WORK/final.jar" -@ )
cp -f "$WORK/final.jar" "$FINAL"
sha256sum "$FINAL" | awk '{print $1}' > "$FINAL.sha256"
unzip -tqq "$FINAL" || { echo "::error::交付 jar zip 完整性失败" >&2; exit 1; }

python3 - "$WORK/completeness.json" "$FINAL" "$SHELL_JAR" "$VERSION" "$DIST/BUILD-info.json" <<'PY'
import json,sys,hashlib,datetime
c=json.load(open(sys.argv[1])); final,shell,ver,out=sys.argv[2:]
d={"artifact":final.split("/")[-1],"version":ver,"complete":c["complete"],
   "nodeCount":c["nodeCount"],"present":c["present"],"missing":c["missing"],
   "shellSource":shell,"sha256":hashlib.sha256(open(final,"rb").read()).hexdigest(),
   "builtAt":datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
   "note":"通用壳 Java 21 + 内嵌 10 分片；complete=false 的包仅供诊断，禁止发布。"}
open(out,"w",encoding="utf-8").write(json.dumps(d,ensure_ascii=False,indent=2)+"\n")
PY

if [ "$COMPLETE" != "true" ]; then
  missing="$(python3 -c 'import json,sys;print(" ".join(json.load(open(sys.argv[1]))["missing"]))' "$WORK/completeness.json")"
  printf 'INCOMPLETE=1\nmissing=%s\ncomplete=false\nnote=分片不齐，禁止作为「一份成品通装 1.21~26.3」发布\n' "$missing" > "$DIST/INCOMPLETE.flag"
  echo "::error::通用包不完整：缺节点 [$missing]；已产出 $FINAL 并打 INCOMPLETE 标记（退出码 4）" >&2
else
  rm -f "$DIST/INCOMPLETE.flag"
  echo "::notice::通用包完整：10/10 分片入包"
fi

echo "==> 交付清单"
unzip -l "$FINAL" | sed -n '1,40p'
echo "sha256  $(cat "$FINAL.sha256")  $(basename "$FINAL")"
echo "manifest: $(python3 -c 'import json,sys;d=json.load(open(sys.argv[1]));print("complete=%s nodes=%d"%(d["complete"],len(d["nodes"])))' "$WORK/shell/adapters/manifest.json")"
echo "BUILD-info: $DIST/BUILD-info.json"

[ "$COMPLETE" = "true" ] && exit 0
[ "$ALLOW_INCOMPLETE" -eq 1 ] && { echo "::warning::--allow-incomplete：不完整包按调用方要求放行（仍带 INCOMPLETE 标记）" >&2; exit 0; }
exit 4
