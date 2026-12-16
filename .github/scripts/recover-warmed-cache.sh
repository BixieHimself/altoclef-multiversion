#!/usr/bin/env bash
# 从历史 `baritone-deps` artifact 恢复预热仓库，供 warm-deps.sh 跳过重复下载。
#
# 背景：warm-deps.sh 的两个上游（repo.maven.apache.org / repo1.maven.org）会被 Runner
# 出站策略或限流同时拒绝（run 49822751093 的 fail=10）。完整性硬门禁会因此让整条链跳过。
# 上一轮成功的 baritone-deps artifact 保留 30 天，内含同一套标准 maven 布局的 jar+pom，
# 坐标不可变、字节一致，可安全复用（与 recover-baritone-artifacts.sh 同口径）。
set -uo pipefail

REPO_DIR="local-maven"
while [ $# -gt 0 ]; do
  case "$1" in
    --repo) REPO_DIR="$2"; shift 2;;
    -h|--help) sed -n '2,/^set -uo pipefail/p' "$0" | sed '$d'; exit 0;;
    *) echo "FATAL unknown arg: $1" >&2; exit 2;;
  esac
done

TOKEN="${GITHUB_TOKEN:-${GH_TOKEN:-}}"
REPO_SLUG="${GITHUB_REPOSITORY:-BixieHimself/altoclef-multiversion}"
API="https://api.github.com"
if [ -z "$TOKEN" ]; then
  echo "[SCRIPT] 无 GITHUB_TOKEN，跳过历史缓存恢复"
  exit 0
fi
AUTH=(-H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json")
TMP="$(mktemp -d "${TMPDIR:-/tmp}/recover-warmed.XXXXXX")"
trap 'rm -rf "$TMP"' EXIT

curl -s "${AUTH[@]}" "$API/repos/$REPO_SLUG/actions/artifacts?per_page=100" -o "$TMP/artifacts.json"
[ -s "$TMP/artifacts.json" ] || { echo "::warning::artifacts API 无响应，跳过恢复"; exit 0; }
AID=$(python3 - "$TMP/artifacts.json" <<'PY'
import json,sys
try: d=json.load(open(sys.argv[1]))
except Exception: print(""); raise SystemExit
c=[a for a in d.get("artifacts",[]) if a.get("name")=="baritone-deps" and not a.get("expired",False)]
c.sort(key=lambda a:a.get("created_at",""),reverse=True)
print(c[0]["id"] if c else "")
PY
)
if [ -z "$AID" ]; then echo "[SCRIPT] 无可用的历史 baritone-deps"; exit 0; fi
echo "[SCRIPT] 使用历史 baritone-deps artifact $AID"
if ! curl -sL "${AUTH[@]}" "$API/repos/$REPO_SLUG/actions/artifacts/$AID/zip" -o "$TMP/cache.zip"; then
  echo "::warning::历史缓存下载失败"; exit 0
fi
if ! unzip -tq "$TMP/cache.zip" >/dev/null 2>&1; then echo "::warning::历史缓存 zip 损坏，跳过"; exit 0; fi
mkdir -p "$TMP/x" "$REPO_DIR"
(cd "$TMP/x" && unzip -oq "$TMP/cache.zip")
# 只补缺失文件，不覆盖本轮已取到的新版本
cp -rn "$TMP/x"/. "$REPO_DIR"/ 2>/dev/null || true
JARS=$(find "$REPO_DIR" -name '*.jar' -size +0 | wc -l)
POMS=$(find "$REPO_DIR" -name '*.pom' -size +0 | wc -l)
echo "[SCRIPT] 恢复后预热仓库: jar=$JARS pom=$POMS"
exit 0
