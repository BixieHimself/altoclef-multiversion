#!/usr/bin/env bash
# 从本仓库历史 Actions artifacts 恢复缺失的 baritone-<mc> maven 目录。
#
# 背景：settings.gradle.kts 恒 include 10 节点，任一 job 配置期都会解析全部 10 条
# cabaletta:baritone-unoptimized-fabric:<mc> 坐标。若某条 baritone-build 腿因 429 偶发失败，
# same-run artifact 缺该节点 → 下游 10 个 job 一起崩。历史 artifact 保留 14 天，
# 坐标不可变（同名 jar 字节一致，publish-pages.sh 也按此约束），可安全用于补齐。
set -uo pipefail

REPO_DIR="local-maven"
while [ $# -gt 0 ]; do
  case "$1" in
    --repo) REPO_DIR="$2"; shift 2;;
    -h|--help) sed -n '2,/^set -uo pipefail/p' "$0" | sed '$d'; exit 0;;
    *) echo "FATAL unknown arg: $1" >&2; exit 2;;
  esac
done

NODES=(1.21.1 1.21.3 1.21.4 1.21.5 1.21.8 1.21.10 1.21.11 26.1 26.2 26.3)
BASE="$REPO_DIR/cabaletta/baritone-unoptimized-fabric"
TOKEN="${GITHUB_TOKEN:-${GH_TOKEN:-}}"
REPO_SLUG="${GITHUB_REPOSITORY:-BixieHimself/altoclef-multiversion}"
API="https://api.github.com"

missing=()
for mc in "${NODES[@]}"; do
  if compgen -G "$BASE/$mc/baritone-unoptimized-fabric-$mc.jar" > /dev/null; then continue; fi
  missing+=("$mc")
done
if [ "${#missing[@]}" -eq 0 ]; then
  echo "[SCRIPT] 10 节点 baritone 坐标齐全，无需恢复"
  exit 0
fi
echo "[SCRIPT] 缺失节点: ${missing[*]}"
if [ -z "$TOKEN" ]; then
  echo "::warning::无 GITHUB_TOKEN，跳过历史 artifact 恢复（匿名 API 限流 60/h）"
  exit 0
fi

AUTH=(-H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json")
TMP="$(mktemp -d "${TMPDIR:-/tmp}/recover-baritone.XXXXXX")"
trap 'rm -rf "$TMP"' EXIT
curl -s "${AUTH[@]}" "$API/repos/$REPO_SLUG/actions/artifacts?per_page=100" -o "$TMP/artifacts.json"
[ -s "$TMP/artifacts.json" ] || { echo "::warning::artifacts API 无响应，跳过恢复"; exit 0; }

python3 - "$TMP/artifacts.json" "$TMP/plan.tsv" "${missing[@]}" <<'PY'
import json,sys
out,plan,*want=sys.argv[1:]
try:
    d=json.load(open(out))
except Exception as e:
    print("parse failed",e); sys.exit(0)
arts=d.get("artifacts",[])
# 只认未过期、且名字恰为 baritone-<mc> 的产物；按创建时间倒序取每个节点最新一份
rows=[]
for mc in want:
    cand=[a for a in arts if a.get("name")=="baritone-"+mc and not a.get("expired",False)]
    cand.sort(key=lambda a:a.get("created_at",""),reverse=True)
    if cand: rows.append((mc,cand[0]["id"],cand[0].get("archive_download_url","")))
with open(plan,"w") as f:
    for mc,aid,url in rows: f.write(f"{mc}\t{aid}\t{url}\n")
print("[SCRIPT] 可恢复节点:",[r[0] for r in rows],"历史 artifact 总数",len(arts))
PY

recovered=0
while IFS=$'\t' read -r mc aid url; do
  [ -n "$mc" ] || continue
  echo "[SCRIPT] 恢复 $mc (artifact $aid)"
  if ! curl -sL "${AUTH[@]}" "$url" -o "$TMP/$mc.zip"; then echo "::warning::$mc 下载失败"; continue; fi
  if ! unzip -tq "$TMP/$mc.zip" >/dev/null 2>&1; then echo "::warning::$mc zip 损坏，跳过"; continue; fi
  mkdir -p "$TMP/x-$mc" && (cd "$TMP/x-$mc" && unzip -oq "$TMP/$mc.zip")
  # artifact 内是标准 maven 树（cabaletta/baritone-unoptimized-fabric/<mc>/...），
  # 直接合并到 local-maven 根；旧实现误把它塞进 $BASE/$mc 造成多套一层（Runner 实证）。
  mkdir -p "$BASE/$mc"
  if [ -d "$TMP/x-$mc/cabaletta/baritone-unoptimized-fabric/$mc" ]; then
    cp -r "$TMP/x-$mc/cabaletta/baritone-unoptimized-fabric/$mc"/. "$BASE/$mc"/
  else
    cp -r "$TMP/x-$mc"/. "$REPO_DIR"/
  fi
  if [ -s "$BASE/$mc/baritone-unoptimized-fabric-$mc.jar" ]; then
    echo "[SCRIPT] $mc 恢复完成"
    recovered=$((recovered+1))
  else
    echo "::warning::$mc artifact 内无目标 jar，未视为恢复"
  fi
done < "$TMP/plan.tsv"

echo "[SCRIPT] recover summary: recovered=$recovered missing_before=${#missing[@]}"
