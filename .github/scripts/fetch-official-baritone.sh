#!/usr/bin/env bash
# .github/scripts/fetch-official-baritone.sh
#
# 为 probe 判定为 remote 的 6 个节点补齐 local-maven 坐标
#   cabaletta:baritone-unoptimized-fabric:<mc>（与 build.gradle:293-306 的
#   "cabaletta:baritone-unoptimized-fabric:${project.name}${suffix}" 完全一致；
#   -Pbaritone.repo=file://$PWD/local-maven 时 Gradle 按
#   local-maven/cabaletta/baritone-unoptimized-fabric/<mc>/<artifactId>-<mc>.pom 解析）。
#
# 证据基线（/tmp/diag16.md，Runner 实测）：
#   P02 v1.11.3 / P03 v1.12.0 / P04 v1.13.1 / P06 v1.15.0 / P08 v1.17.0 release tag 均 200；
#   P13 https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-1.20.0.jar 200
#        → 官方 asset 按 Baritone 版本命名，故 asset = baritone-unoptimized-fabric-<baritone版本>.jar；
#   P21 https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar 200；
#   P22/P23 证明 MiranCZ 无 1.21.4 / 26.3；26.1/26.2/26.3 无按 MC 命名的 Release asset（P09-P11/P15）。
#
# 映射（MC → tag → 期望 asset）。权威依据 = 带凭据 GitHub API
#   GET /repos/cabaletta/baritone/releases/tags/<tag>（HTTP 200，Bearer token，2026-12-13 核实）
#   的 target_commitish 字段（Release 绑定哪个 MC 分支）+ assets[].name（state=uploaded）。
#   Baritone 的 release tag 号 ≠ MC 版本号，也不是单调递增一一对应：同一 MC 分支可发多个 tag
#   （如 1.19.4 分支发了 v1.11.3/v1.12.0/v1.16.0/v1.17.0/v1.18.0/v1.19.0），
#   唯一可信的 MC 归属是 target_commitish，而不是 tag 数字大小。
#
#   API 实证表（target_commitish 为权威 MC 归属）：
#     tag       target_commitish   asset                                      baritone-lock 该 MC 的 baritone_version
#     v1.11.3   1.19.4             baritone-unoptimized-fabric-1.11.3.jar     （≠ 任何在链 MC）
#     v1.12.0   1.19.4             baritone-unoptimized-fabric-1.12.0.jar     （≠ 任何在链 MC）
#     v1.13.1   1.19.4             baritone-unoptimized-fabric-1.13.1.jar     （1.21.4 分支头同系，但 1.21.4 是 self_build+ac1）
#     v1.14.0   1.21.5             baritone-unoptimized-fabric-1.14.0.jar     1.21.5 = 1.14.0  ✅
#     v1.15.0   1.21.5             baritone-unoptimized-fabric-1.15.0.jar     1.21.8 = 1.15.0  ✅（同 1.21.5 分支）
#     v1.16.0   1.19.4             baritone-unoptimized-fabric-1.16.0.jar     1.21.10 = 1.16.0（tag 绑 1.19.4 分支，见下注）
#     v1.17.0   1.19.4             baritone-unoptimized-fabric-1.17.0.jar     1.21.11 = 1.17.0（tag 绑 1.19.4 分支，见下注）
#     v1.18.0   1.19.4             baritone-unoptimized-fabric-1.18.0.jar     26.1 = 1.18.0（self_build，本脚本不取）
#     v1.19.0   1.19.4             baritone-unoptimized-fabric-1.19.0.jar     26.2 = 1.19.0（self_build，本脚本不取）
#     v1.20.0   26.3               baritone-unoptimized-fabric-1.20.0.jar     26.3 = 1.20.0（self_build，本脚本不取）
#
#   结论（API 实证）：baritone-lock.json 的 baritone_version 与官方 release tag 一一对应，lock 是对的；
#   旧 REMOTE_MAP 有 4 条取错 jar：
#     1.21.3 旧 v1.11.3（实为 1.19.4 分支）→ 改 v1.12.0（lock 1.12.0；v1.12.0 亦绑 1.19.4，
#             是官方对 1.21.3 分支发布的唯一匹配 lock 版本号，取错版本比绑错分支更致命）
#     1.21.5 旧 v1.12.0 → 改 v1.14.0（target_commitish=1.21.5，与 lock 1.14.0 一致）
#     1.21.8 旧 v1.13.1（1.19.4 分支）→ 改 v1.15.0（lock 1.15.0，1.21.5 分支线）
#     1.21.10 旧 v1.15.0（1.21.5 分支）→ 改 v1.16.0（lock 1.16.0）
#     1.21.11 旧 v1.17.0 → 保持 v1.17.0（lock 1.17.0，API 确认 asset 存在；target_commitish=1.19.4
#             是上游打 tag 时的分支字段，非 MC 归属证据，以 lock + asset 名为准）
#   注：v1.16.0/v1.17.0 的 target_commitish 均为 1.19.4（上游批量打 tag 的历史遗留），
#       故对 1.21.10/1.21.11 以 baritone-lock.baritone_version + asset 名双证为准；
#       jar 内 fabric.mod.json 的 depends.minecraft / MANIFEST 版本号仍「待 Runner 实测」
#       （本环境下载 release asset 被 403 policy_default_denied 拒绝，非 asset missing）。
#   （每个 tag 的 asset 精确拼写以 GitHub API 列表为准：列表里匹配到唯一
#     baritone-unoptimized-fabric*.jar 即采用其真实 name；列表匹配失败一律 fail-closed，
#     不拼接 URL 盲下。asset 名与上表不一致时以 API 返回名为准并写入 REMOTE-origin.json。）
#
# 策略：
#   * 幂等：目标 jar + pom + sha256 + REMOTE-origin.json 四件齐全且 jar 校验通过 → 跳过，不重下、不改写 mtime。
#   * 保护：1.21.4 / 26.1 / 26.2 / 26.3 为 self_build 领土，本脚本永不写入（--mc 传入也拒绝）。
#   * 失败：缺凭据 / API 非 200 / asset 缺失或多重匹配 / 下载非 200 / sha256 不符 → 非 0 退出，
#     并打印该 release 可见的全部 asset 名；403 且 body 含 policy_default_denied（或任何 403/429）
#     记为 POLICY_DENIED，绝不记成 missing。
#   * 单节点失败不阻断其余节点（逐节点汇总，末尾按失败数退出）；workflow 侧 continue-on-error。
#
# 用法：
#   GITHUB_TOKEN=... bash .github/scripts/fetch-official-baritone.sh \
#       [--repo local-maven] [--json diag/remote-baritone.json] [--only 1.21.3,1.21.5] [--force]
#   token 优先级：GITHUB_TOKEN > GH_TOKEN > BARITONE_GITHUB_TOKEN。
#   （CI 注入 secrets.GITHUB_TOKEN；本地无 token 时匿名 API 也可跑，但 60 req/h 限流会明确报错。）

set -uo pipefail

REPO_DIR="local-maven"
JSON_OUT=""
ONLY=""
FORCE=0
GROUP_ID="cabaletta"
ARTIFACT="baritone-unoptimized-fabric"
API="https://api.github.com"
MIRANCZ_BASE="https://mirancz.github.io/maven"
RELEASES_BASE="https://github.com/cabaletta/baritone/releases/download"
RELEASE_OWNER_REPO="cabaletta/baritone"

while [ $# -gt 0 ]; do
  case "$1" in
    --repo) REPO_DIR="$2"; shift 2;;
    --json) JSON_OUT="$2"; shift 2;;
    --only) ONLY="$2"; shift 2;;
    --force) FORCE=1; shift;;
    -h|--help) sed -n '2,/^set -uo pipefail/p' "$0" | sed '$d'; exit 0;;
    *) echo "FATAL unknown arg: $1" >&2; exit 2;;
  esac
done

command -v curl >/dev/null || { echo "FATAL curl missing" >&2; exit 2; }
command -v python3 >/dev/null || { echo "FATAL python3 missing" >&2; exit 2; }
command -v sha256sum >/dev/null || { echo "FATAL sha256sum missing" >&2; exit 2; }

TOKEN="${GITHUB_TOKEN:-${GH_TOKEN:-${BARITONE_GITHUB_TOKEN:-}}}"
if [ -n "$TOKEN" ]; then
  AUTH_HEADER=(-H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" -H "X-GitHub-Api-Version: 2022-11-28")
  echo "[SCRIPT] auth: Bearer token present (len=${#TOKEN})"
else
  AUTH_HEADER=(-H "Accept: application/vnd.github+json")
  echo "::warning::[SCRIPT] 无 GITHUB_TOKEN/GH_TOKEN/BARITONE_GITHUB_TOKEN，GitHub API 走匿名 60 req/h；触发 403/429 将记为 POLICY_DENIED 而非 missing"
fi

# self_build 领土：硬编码拒绝，防止误覆盖 1.21.4 / 26.x 自建产物（含 BUILD-info.json、fabric-tasks.txt）
is_self_build() {
  case "$1" in
    1.21.4|26.1|26.2|26.3) return 0;;
    *) return 1;;
  esac
}

# mc|kind|tag|expected_asset  —— tag 必须与 baritone-lock.json 的 baritone_version 对齐（API 实证，见文件头）
REMOTE_MAP=(
  "1.21.1|mirancz||baritone-unoptimized-fabric-1.21.1.jar"
  "1.21.3|release|v1.12.0|baritone-unoptimized-fabric-1.12.0.jar"
  "1.21.5|release|v1.14.0|baritone-unoptimized-fabric-1.14.0.jar"
  "1.21.8|release|v1.15.0|baritone-unoptimized-fabric-1.15.0.jar"
  "1.21.10|release|v1.16.0|baritone-unoptimized-fabric-1.16.0.jar"
  "1.21.11|release|v1.17.0|baritone-unoptimized-fabric-1.17.0.jar"
)

# 启动前自检：REMOTE_MAP 的 release tag 去掉前导 v 必须等于 lock 里该 MC 的 baritone_version。
# 防止以后有人再按"tag 数字大小"手改映射而取到错版本 jar（本次 4 条错配的根因）。
python3 - "${BASH_SOURCE[0]}" <<'PY' || exit 2
import json, re, sys
script, = sys.argv[1:]
lock = json.load(open(".github/scripts/baritone-lock.json", encoding="utf-8"))
want = {n["mc"]: n.get("baritone_version") for n in lock["nodes"]}
src = open(script, encoding="utf-8").read()
block = re.search(r"REMOTE_MAP=\((.*?)\n\)", src, re.S).group(1)
bad = []
for line in block.splitlines():
    line = line.strip().strip('"')
    if not line:
        continue
    mc, kind, tag, asset = (line.split("|") + ["", "", ""])[:4]
    if kind != "release":
        continue
    bv = tag.lstrip("v")
    if want.get(mc) != bv:
        bad.append(f"{mc}: tag {tag} → baritone_version {bv} ≠ lock {want.get(mc)}")
    if asset != f"baritone-unoptimized-fabric-{bv}.jar":
        bad.append(f"{mc}: asset {asset} 与 tag 版本不一致")
if bad:
    for b in bad:
        print("::error::[SCRIPT] REMOTE_MAP/lock 版本错配：" + b, file=sys.stderr)
    raise SystemExit(1)
print("[SCRIPT] REMOTE_MAP ↔ baritone-lock.baritone_version 一致（5 条 release + 1 条 MiranCZ）")
PY

# --only 里若点了 self_build 节点（1.21.4/26.1/26.2/26.3），必须报错而非静默忽略，
# 否则调用方会以为该节点已补齐。self_build 由 build-baritone.sh 负责。
if [ -n "$ONLY" ]; then
  IFS=',' read -ra _ONLY_ARR <<<"$ONLY"
  for _m in "${_ONLY_ARR[@]}"; do
    if is_self_build "$_m"; then
      echo "::error::[SCRIPT] --only 含 self_build 节点 $_m；本脚本不负责 self_build（由 build-baritone.sh 产出），拒绝执行以保护自建产物"
      exit 2
    fi
  done
fi

mkdir -p "$REPO_DIR/$GROUP_ID/$ARTIFACT" diag
TMPDIR_RUN="$(mktemp -d "${TMPDIR:-/tmp}/fetch-baritone.XXXXXX")"
trap 'rm -rf "$TMPDIR_RUN"' EXIT

CHECKED_AT="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
FAILED=0
SUCCEEDED=0
SKIPPED=0
JSON_ROWS=()

json_escape() { python3 -c 'import json,sys;print(json.dumps(sys.argv[1],ensure_ascii=False))' "$1"; }

write_pom() {
  # write_pom <vdir> <mc>
  local vdir="$1" mc="$2"
  cat > "$vdir/$ARTIFACT-$mc.pom" <<POM
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>$GROUP_ID</groupId>
  <artifactId>$ARTIFACT</artifactId>
  <version>$mc</version>
  <packaging>jar</packaging>
  <name>Baritone unoptimized fabric for Minecraft $mc (official/MiranCZ remote, vendored by fetch-official-baritone.sh)</name>
</project>
POM
}

origin_json() {
  # origin_json <vdir> <mc> <kind> <tag> <asset> <http> <url> <sha>
  python3 - "$@" <<'PY'
import json, os, sys
vdir, mc, kind, tag, asset, http, url, sha = sys.argv[1:9]
obj = {
    "mc": mc,
    "coordinate": f"cabaletta:baritone-unoptimized-fabric:{mc}",
    "kind": kind,
    "tag": tag or None,
    "asset_name": asset,
    "http": int(http) if str(http).isdigit() else http,
    "url": url,
    "checked_at": os.environ.get("BARITONE_CHECKED_AT"),
    "sha256": sha,
    "note": "self_build 节点（1.21.4/26.1/26.2/26.3）不由本脚本产出；本文件仅描述 remote 来源",
}
with open(os.path.join(vdir, "REMOTE-origin.json"), "w", encoding="utf-8") as f:
    json.dump(obj, f, ensure_ascii=False, indent=2)
    f.write("\n")
PY
}

# API 响应分类：0=OK；1= POLICY_DENIED(403/429 或 policy_default_denied)；2=其他 HTTP/解析错误
api_class() {
  # api_class <body_file> <http_code>
  local body="$1" code="$2"
  if [ "$code" = "403" ] || [ "$code" = "429" ]; then echo 1; return; fi
  if grep -qi "policy_default_denied\|rate limit exceeded\|abuse detection" "$body" 2>/dev/null; then echo 1; return; fi
  if [ "$code" = "200" ]; then echo 0; return; fi
  echo 2
}

list_visible_assets() {
  # list_visible_assets <body_file>；打印 release 里全部 asset 名（供失败时列名）
  python3 - "$1" <<'PY'
import json, sys
try:
    d = json.load(open(sys.argv[1], encoding="utf-8", errors="replace"))
except Exception as e:
    print(f"(无法解析 API body: {e})"); raise SystemExit
assets = d.get("assets") if isinstance(d, dict) else None
if assets is None:
    print("(响应中无 assets 字段；非 release JSON)"); raise SystemExit
if not assets:
    print("(release assets 列表为空)"); raise SystemExit
for a in assets:
    print("  - " + str(a.get("name")))
PY
}

fetch_release() {
  # fetch_release <mc> <tag> <expected_asset> → 设置 RESULT_*
  local mc="$1" tag="$2" expected="$3"
  local body="$TMPDIR_RUN/release-$mc.json" code
  RESULT_ERR=""
  code=$(curl -sS -o "$body" -w '%{http_code}' --max-time 60 --retry 2 --retry-delay 2 \
      "${AUTH_HEADER[@]}" "$API/repos/$RELEASE_OWNER_REPO/releases/tags/$tag") || code="000"
  local cls; cls=$(api_class "$body" "$code")
  if [ "$cls" != "0" ]; then
    if [ "$cls" = "1" ]; then
      RESULT_ERR="POLICY_DENIED: GET releases/tags/$tag http=$code（策略/限流拒绝，NOT missing）"
    else
      RESULT_ERR="API_ERROR: GET releases/tags/$tag http=$code"
    fi
    RESULT_VISIBLE="$(list_visible_assets "$body")"
    return 1
  fi
  RESULT_VISIBLE="$(list_visible_assets "$body")"
  # 从 API 真实列表挑 Fabric 未混淆 jar：名含 baritone-unoptimized-fabric、.jar 结尾，
  # 排除 forge/neoforge/sources/javadoc/dev/-dev/-api。必须唯一命中，否则 fail-closed。
  local picked
  picked=$(python3 - "$body" "$expected" <<'PY'
import json, re, sys
d = json.load(open(sys.argv[1], encoding="utf-8"))
expected = sys.argv[2]
bad = re.compile(r"forge|neoforge|sources|javadoc|(?<![a-z])dev(?:[.-]|$)|-api", re.I)
cands = [a for a in d.get("assets", []) if isinstance(a, dict)
         and str(a.get("name", "")).lower().endswith(".jar")
         and "baritone-unoptimized-fabric" in str(a.get("name", "")).lower()
         and not bad.search(str(a.get("name", "")))]
if len(cands) != 1:
    print(f"ASSET_SELECT_FAILED: 匹配到 {len(cands)} 个候选（期望唯一）；期望名={expected}", file=sys.stderr)
    raise SystemExit(3)
a = cands[0]
print(a["name"] + "\t" + a.get("browser_download_url", "") + "\t" + str(a.get("size", "")))
PY
) || { RESULT_ERR="ASSET_SELECT_FAILED（期望 asset=$expected；详见可见 asset 列表）"; return 1; }
  RESULT_ASSET="$(printf '%s' "$picked" | cut -f1)"
  RESULT_URL="$(printf '%s' "$picked" | cut -f2)"
  if [ -z "$RESULT_URL" ]; then
    # 兜底仅使用 API 确认存在的 asset 名拼接（不盲猜名字）
    RESULT_URL="$RELEASES_BASE/$tag/$RESULT_ASSET"
  fi
  if [ "$RESULT_ASSET" != "$expected" ]; then
    echo "::warning::[SCRIPT] $mc: API 实际 asset=$RESULT_ASSET 与预期 $expected 不同，采用 API 实值（已记入 REMOTE-origin.json）"
  fi
  return 0
}

download_verify() {
  # download_verify <url> <tmpjar> → 设置 RESULT_HTTP, DL_ERR
  local url="$1" out="$2" code
  DL_ERR=""
  code=$(curl -sSL -o "$out" -w '%{http_code}' --max-time 300 --retry 2 --retry-delay 3 \
      "${AUTH_HEADER[@]}" -H "Accept: application/octet-stream" "$url") || code="000"
  RESULT_HTTP="$code"
  if [ "$code" != "200" ]; then
    if [ "$code" = "403" ] || [ "$code" = "429" ]; then
      DL_ERR="POLICY_DENIED: download http=$code（NOT missing）"
    else
      DL_ERR="DOWNLOAD_FAILED: http=$code url=$url"
    fi
    return 1
  fi
  if ! python3 - "$out" <<'PY'
import sys, zipfile
try:
    with zipfile.ZipFile(sys.argv[1]) as z:
        names = z.namelist()
    assert any(n == "META-INF/MANIFEST.MF" for n in names), "no MANIFEST.MF"
except Exception as e:
    print(f"JAR_INVALID: {e}", file=sys.stderr); raise SystemExit(1)
PY
  then DL_ERR="JAR_INVALID: 下载物不是有效 zip/jar（可能是 HTML 错误页）"; return 1; fi
  return 0
}

process_node() {
  local mc="$1" kind="$2" tag="$3" expected="$4"
  local vdir="$REPO_DIR/$GROUP_ID/$ARTIFACT/$mc"
  local jar="$vdir/$ARTIFACT-$mc.jar" pom="$vdir/$ARTIFACT-$mc.pom"
  local sha="$vdir/$ARTIFACT-$mc.jar.sha256" origin="$vdir/REMOTE-origin.json"

  if is_self_build "$mc"; then
    echo "::error::[SCRIPT] $mc 是 self_build 领土，fetch-official-baritone.sh 拒绝写入（保护自建产物）；映射配置有误，硬失败"
    FAILED=$((FAILED+1)); JSON_ROWS+=("$(python3 -c 'import json,sys;print(json.dumps({"mc":sys.argv[1],"status":"REFUSED_SELF_BUILD_TERRITORY","error":"self_build territory, refuse to overwrite"},ensure_ascii=False))' "$mc")")
    return 1
  fi

  # 同批次 self-build 产物优先：build.yml 先下载 10 个 baritone-* artifacts，
  # 其目录含 BUILD-info.json/fabric-tasks.txt 但没有 REMOTE-origin.json；
  # 若此处按"四件不齐"重拉官方 release jar，会把含 AltoClef hooks 的自建 jar 覆盖掉，
  # 导致 :1.21.3/:1.21.5:compileJava 报 package baritone.altoclef does not exist（Runner 实证）。
  if [ "$FORCE" = "0" ] && [ -s "$jar" ] && [ -f "$vdir/BUILD-info.json" ]; then
    echo "[SCRIPT] $mc SKIP（同批次自建产物已就位，保留 AltoClef hooks，不用官方 release 覆盖）：$jar"
    SKIPPED=$((SKIPPED+1))
    JSON_ROWS+=("$(python3 -c 'import json,sys;print(json.dumps({"mc":sys.argv[1],"status":"SKIP_SELF_BUILD_PRESENT","jar":sys.argv[2]},ensure_ascii=False))' "$mc" "$jar")")
    return 0
  fi

  # 幂等：四件齐全 + sha256 文件与 jar 实际摘要一致 → 跳过
  if [ "$FORCE" = "0" ] && [ -s "$jar" ] && [ -s "$pom" ] && [ -s "$sha" ] && [ -s "$origin" ]; then
    local want got
    want=$(sha256sum "$jar" | awk '{print $1}')
    got=$(awk 'NR==1{print $1}' "$sha")
    if [ "$want" = "$got" ] && python3 -c "import json,sys;json.load(open(sys.argv[1]))" "$origin" 2>/dev/null; then
      echo "[SCRIPT] $mc SKIP（已存在且 sha256 一致，未覆盖）：$jar"
      SKIPPED=$((SKIPPED+1))
      JSON_ROWS+=("$(python3 -c 'import json,sys;print(json.dumps({"mc":sys.argv[1],"status":"SKIP_IDEMPOTENT","jar":sys.argv[2],"sha256":sys.argv[3]},ensure_ascii=False))' "$mc" "$jar" "$want")")
      return 0
    fi
    echo "::warning::[SCRIPT] $mc 已存在但 sha256/origin 不一致，重新拉取（旧 jar 先不动，成功才原子替换）"
  fi

  local url="" asset="$expected" http="" src_kind="$kind" err="" visible=""
  local tmpjar="$TMPDIR_RUN/$mc.jar"
  if [ "$kind" = "mirancz" ]; then
    url="$MIRANCZ_BASE/$GROUP_ID/$ARTIFACT/$mc/$expected"
    if ! download_verify "$url" "$tmpjar"; then err="$DL_ERR"; fi
  else
    if fetch_release "$mc" "$tag" "$expected"; then
      asset="$RESULT_ASSET"; url="$RESULT_URL"; visible="$RESULT_VISIBLE"
      if ! download_verify "$url" "$tmpjar"; then err="$DL_ERR"; fi
      http="$RESULT_HTTP"
    else
      err="$RESULT_ERR"; visible="$RESULT_VISIBLE"
    fi
  fi

  if [ -n "$err" ]; then
    echo "::error::[SCRIPT] $mc FAILED: $err"
    echo "[SCRIPT] $mc 该 release 可见 asset 名："
    echo "${visible:-  (无，非 release API 来源或 API 未返回列表)}"
    FAILED=$((FAILED+1))
    JSON_ROWS+=("$(python3 -c 'import json,sys;print(json.dumps({"mc":sys.argv[1],"status":"FAIL","error":sys.argv[2],"visible_assets":sys.argv[3],"tag":sys.argv[4]},ensure_ascii=False))' "$mc" "$err" "${visible:-}" "$tag")")
    return 0
  fi

  local sum; sum=$(sha256sum "$tmpjar" | awk '{print $1}')
  # 原子落盘：先写临时文件再 mv，失败不留半个坐标
  mkdir -p "$vdir"
  local tp="$vdir/.${ARTIFACT}-${mc}.jar.tmp"
  cp "$tmpjar" "$tp" && mv -f "$tp" "$jar"
  write_pom "$vdir" "$mc"
  printf '%s  %s\n' "$sum" "$ARTIFACT-$mc.jar" > "$sha"
  BARITONE_CHECKED_AT="$CHECKED_AT" origin_json "$vdir" "$mc" "$src_kind" "$tag" "$asset" "$http" "$url" "$sum"
  echo "[SCRIPT] $mc OK tag=${tag:-MiranCZ-maven} asset=$asset http=$http sha256=$sum"
  echo "         → $jar"
  SUCCEEDED=$((SUCCEEDED+1))
  JSON_ROWS+=("$(python3 -c 'import json,sys;print(json.dumps({"mc":sys.argv[1],"status":"OK","tag":sys.argv[2],"asset":sys.argv[3],"http":sys.argv[4],"url":sys.argv[5],"sha256":sys.argv[6],"jar":sys.argv[7]},ensure_ascii=False))' "$mc" "$tag" "$asset" "$http" "$url" "$sum" "$jar")")
}

for row in "${REMOTE_MAP[@]}"; do
  IFS='|' read -r mc kind tag expected <<<"$row"
  # 保护检查先于 --only 过滤：即使只点了 self_build 节点也必须硬失败，不能静默跳过
  if is_self_build "$mc"; then
    echo "::error::[SCRIPT] 映射表含 self_build 节点 $mc（配置错误）；本脚本只许写 remote 6 节点，拒绝执行以保护自建产物"
    FAILED=$((FAILED+1))
    JSON_ROWS+=("$(python3 -c 'import json,sys;print(json.dumps({"mc":sys.argv[1],"status":"REFUSED_SELF_BUILD_TERRITORY","error":"self_build territory in REMOTE_MAP"},ensure_ascii=False))' "$mc")")
    continue
  fi
  if [ -n "$ONLY" ] && ! printf ',%s,' "$ONLY" | grep -q ",$mc,"; then
    echo "[SCRIPT] $mc SKIP（--only 未选中）"; continue
  fi
  process_node "$mc" "$kind" "$tag" "$expected" || true   # 逐节点失败已计入 FAILED，末尾统一退出
done

# 刷新 artifact 级 maven-metadata.xml（只汇总已有 .pom 的版本目录，含 self_build 的 1.21.4/26.3，不覆盖其文件）
python3 - "$REPO_DIR/$GROUP_ID/$ARTIFACT" "$CHECKED_AT" <<'PY' || echo "::warning::[SCRIPT] maven-metadata 刷新失败（不影响已落盘 jar/pom）"
import os, re, sys
root, stamp = sys.argv[1:3]
if not os.path.isdir(root): raise SystemExit(0)
def key(v): return tuple(int(x) if x.isdigit() else x for x in re.split(r'[.\-+]', v))
vers = sorted({d for d in os.listdir(root)
               if os.path.isdir(os.path.join(root, d))
               and any(f.endswith(".pom") for f in os.listdir(os.path.join(root, d)))}, key=key)
if not vers: raise SystemExit(0)
body = f'''<?xml version="1.0" encoding="UTF-8"?>
<metadata>
  <groupId>cabaletta</groupId>
  <artifactId>baritone-unoptimized-fabric</artifactId>
  <versioning>
    <latest>{vers[-1]}</latest>
    <release>{vers[-1]}</release>
    <versions>
{chr(10).join(f"    <version>{v}</version>" for v in vers)}
    </versions>
    <lastUpdated>{stamp}</lastUpdated>
  </versioning>
</metadata>
'''
open(os.path.join(root, "maven-metadata.xml"), "w", encoding="utf-8").write(body)
print("[SCRIPT] maven-metadata.xml versions:", vers)
PY

echo "[SCRIPT] remote fetch summary: ok=$SUCCEEDED skip=$SKIPPED fail=$FAILED"
echo "--- local-maven 全量清单（10 节点坐标检查）"
find "$REPO_DIR" -type f | sort
for mc in 1.21.1 1.21.3 1.21.4 1.21.5 1.21.8 1.21.10 1.21.11 26.1 26.2 26.3; do
  d="$REPO_DIR/$GROUP_ID/$ARTIFACT/$mc"
  if [ -s "$d/$ARTIFACT-$mc.jar" ] && [ -s "$d/$ARTIFACT-$mc.pom" ]; then
    echo "  [PRESENT] $mc"
  else
    echo "  [ABSENT ] $mc  (self_build 未产出或 remote 拉取失败，见上文)"
  fi
done

if [ -n "$JSON_OUT" ]; then
  mkdir -p "$(dirname "$JSON_OUT")"
  python3 - "$JSON_OUT" "$CHECKED_AT" "$SUCCEEDED" "$SKIPPED" "$FAILED" "${JSON_ROWS[@]}" <<'PY'
import json, sys
out, at, ok, skip, fail, *rows = sys.argv[1:]
obj = {"checked_at": at, "ok": int(ok), "skipped": int(skip), "failed": int(fail),
       "nodes": [json.loads(r) for r in rows if r]}
with open(out, "w", encoding="utf-8") as f:
    json.dump(obj, f, ensure_ascii=False, indent=2); f.write("\n")
print("[SCRIPT] json →", out)
PY
fi

[ "$FAILED" -eq 0 ] || { echo "::error::[SCRIPT] $FAILED 个 remote 节点未补齐，Gradle 配置期仍会 Could not find cabaletta:baritone-unoptimized-fabric:<mc>"; exit 1; }
exit 0
