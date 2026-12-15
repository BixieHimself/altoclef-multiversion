#!/usr/bin/env bash
# .github/scripts/build-baritone.sh
# 按 .github/scripts/baritone-lock.json 锁 commit 检出 cabaletta/baritone，只跑 :fabric:remapJar 出未混淆 jar。
#
# 口径裁决（V 线，2026-12-12）：
#   上游 10 分支 fabric/build.gradle 均无 unoptimizedJar / 无裸 jar 产物任务；真实链为
#     shadowJar(classifier=dev-shadow) -> remapJar(archiveClassifier=null) -> proguard -> createDist
#     build.finalizedBy(createDist)
#   remapJar 是 proguard 之前最后一个未混淆产物（26.x Unimined 仅 mojmap()，remap 为恒等但仍走该任务）。
#   证据：GET /repos/cabaletta/baritone/contents/fabric/build.gradle?ref=1.21.1 与 ?ref=26.3 → HTTP 200（逐字读取）。
#   故本脚本唯一允许的任务是 :fabric:remapJar；不再有 unoptimizedJar>jar 优先级，也不再把 remapJar 拉黑（旧逻辑会让 26.x 必然 exit 4）。
#   尚未在 Runner 实跑：任务注册表最终以 `./gradlew :fabric:tasks --all`（lock.task_probe.required）复核；本脚本在任务表缺 remapJar 时 fail-closed，不猜测替代任务。
#
# 禁止任务（含其依赖链入口）：build / proguard / api / standalone / remapSourcesJar / downgradeJar / createDist / shadowJar(仅作 remapJar 依赖，不得单独作为出口)
#
# ============================================================================
# 补丁阶段路径裁决：A（检出到补丁基准 commit）+ B（该基准完整可及，3-way 有 blob）
# ----------------------------------------------------------------------------
# 以下均为 API 实证（2026-12-13，Bearer token 认证，非 anonymous；对照请求均 200）：
# 1) GET /repos/MiranCZ/baritone_altoclef/branches/1.21.4 → 200
#      commit.sha=daddf21733b043d19d9a99600e44bab4618317b0 "1.21.4 changes"（2025-06-26）
# 2) GET /repos/MiranCZ/baritone_altoclef/contents/baritone?ref=1.21.4 → 200
#      type=submodule, sha=c630969aa5803af5e17a7ab2b9ab9cb31d8526c3,
#      submodule_git_url=https://github.com/cabaletta/baritone.git  ← 补丁真正基准
# 3) GET /repos/MiranCZ/baritone_altoclef/contents/.gitmodules?ref=1.21.4 → 200
#      "[submodule \"baritone\"] path = baritone / url = .../cabaletta/baritone.git / branch = 1.21.4"
# 4) GET /repos/MiranCZ/baritone_altoclef/contents/apply_patches.bat?ref=1.21.4 → 200
#      "cd baritone" + "git apply \"%%F\""（作者本机就是在该 submodule 指针上直接 apply，无 --3way）
# 5) GET /repos/MiranCZ/baritone_altoclef/contents/README.md?ref=1.21.4 → 200
#      "This repository contains AltoClef patches for baritone."
# 6) 补丁头（contents/patches/000{1,2,3,4}-*.patch?ref=1.21.4，均 200）：
#      0001 From 238fd5e965540e645cfbbc121ed0620e1453ab59 "Add altoclef options"
#      0002 From 5577990e9263295e0361259ae2139bb72186801d "AltoClef changes"
#           CalculationContext.java index e84188a7..2e05e6fd / MovementHelper.java index 0fa326d5..
#      0003 From 4ae02874d133793410c125bf44833999e1c7d37f "BuilderProcess changes"
#      0004 From 811a0ff7f1817e1c4ceef36ee31cd330e2612647 "Properties changes"（改 build.gradle/gradle.properties）
#      From 行是补丁作者本地提交号，不是上游基准；基准以上面 submodule 指针为准。
# 7) GET /repos/cabaletta/baritone/commits/c630969aa5803af5e17a7ab2b9ab9cb31d8526c3 → 200
#      "Merge branch '1.21.3' into 1.21.4"（2025-04-22），确认基准在上游仓库真实存在。
# 8) GET /repos/cabaletta/baritone/compare/c630969aa5...eb8894d660a4 → 200
#      status=ahead, ahead_by=351, behind_by=0；CalculationContext/MovementHelper/MovementDescend/
#      MovementFall/ToolSet/BuilderProcess/build.gradle 全在差异文件表中 → 旧脚本在 lock.sha 上打补丁
#      必然大面积 hunk 失配（与 Runner 3b 段实测一致）。
# 9) contents/.../CalculationContext.java?ref=<base> → blob ad4cd5390b6717e10babde78d3b51352ac7807d6
#    contents/.../CalculationContext.java?ref=<lock.sha> → blob b9c3309dc47c34abe68b358a22953c9d0f9af33b
#    基准 blob ≠ 锁点 blob，故「只 fetch --unshallow 但仍停在 lock.sha」不够，必须换检出点（A）。
#
# 为什么不选 C（直接取现成带 hooks 的 1.21.4 jar）——全部 API 实证：
#   GET /repos/MiranCZ/baritone_altoclef/releases → 200 但 body 为 []（零 release，零 asset）
#   GET /repos/MiranCZ/baritone_altoclef/tags → 200 但为 []
#   GET /repos/MiranCZ/maven/contents/cabaletta/baritone-unoptimized-fabric → 200，
#       版本仅 1.7/1.16.1/1.16.5/1.17.1/1.18/1.18.2/1.19.4/1.20.1/1.20.2/1.20.4/1.20.5/1.20.6/1.21/1.21.1（无 1.21.4）
#   GET /repos/MiranCZ/altoclef/releases?per_page=100 → 200，最高 asset 为 altoclef-1.21.1-0.19.jar，无 1.21.4、无独立 baritone jar
#   GET /repos/cabaletta/baritone/releases/tags/v1.13.1 → 200，有 baritone-unoptimized-fabric-1.13.1.jar，
#       但为上游未打补丁产物（K 线实测），不含 AltoClef hooks，不可替代。
#   （403 policy_default_denied 属策略拒绝，不得记作 missing；以上均为 200 空集/200 清单，非 403。）
#
# 静态推断（待 Runner 实测）：基准 c630969a 属 1.21.4 分支历史，fabric/build.gradle 仍为
#   shadowJar -> remapJar(no classifier) -> proguard -> createDist，故出口仍固定 :fabric:remapJar；
#   若基准上任务表无 remapJar，脚本 fail-closed，不猜替代任务。
# ============================================================================
set -euo pipefail

die() { echo "::error::$*" >&2; exit 1; }
need() { command -v "$1" >/dev/null 2>&1 || die "缺少必需命令 '$1'（$2）；CI 请确认 runner 镜像/actions/setup-java 已提供，本地请先安装"; }

mc=""; workdir="baritone-src"; out="staging"; lock="${LOCK:-.github/scripts/baritone-lock.json}"
while [ $# -gt 0 ]; do
  case "$1" in
    --mc) mc="${2:-}"; shift 2;; --workdir) workdir="${2:-}"; shift 2;; --out) out="${2:-}"; shift 2;;
    --lock) lock="${2:-}"; shift 2;; -h|--help) sed -n '2,14p' "$0"; exit 0;;
    *) die "未知参数 $1（用法: build-baritone.sh --mc <MC> [--workdir DIR] [--out DIR] [--lock FILE]）";;
  esac
done
[ -n "$mc" ] || die "必须传 --mc（lock.nodes[].mc）"

# ---- 0. 前置依赖检查（缺 git/curl 等给明确错误，不落到晦涩的 command not found）----
need git "检出锁定 commit 必需"
need curl "lock 漂移复核（GitHub Branches API）必需"
need python3 "解析 baritone-lock.json 必需"
need unzip "产物完整性 + BaritoneAPI.class 断言必需"
need javap "class major version 断言必需（随 setup-java 的 JDK 提供）"
need sha256sum "产物摘要必需"
[ -f "$lock" ] || die "lock 文件不存在: $lock"
git config --global --get protocol.file.allow >/dev/null 2>&1 || true

# ---- 1. 读 lock 节点 ----
N="$(python3 - "$lock" "$mc" <<'PY'
import json,sys
d=json.load(open(sys.argv[1],encoding="utf-8"))
n=next((x for x in d["nodes"] if x["mc"]==sys.argv[2]),None)
if n is None: sys.exit(f"lock 中无节点 {sys.argv[2]}")
print(json.dumps(n))
PY
)" || die "解析 lock 失败: $lock"
jget() { python3 -c "import json,sys;v=json.loads(sys.argv[1]).get('$1');print('' if v is None else v)" "$N"; }
repo="$(jget repo)"; branch="$(jget branch)"; sha="$(jget sha)"; jdk="$(jget jdk)"
dist="$(jget distribution)"; bver="$(jget baritone_version)"; suffix="$(jget version_suffix)"
expected_mc="$(jget expected_mc)"; group="$(jget group)"; locked_task="$(jget task)"
patches_repo="$(jget patches_repo)"; patches_ref="$(jget patches_ref)"
# 可选字段（旧 lock 无此项时为空 → 回退到补丁仓库 submodule 指针，见第 4 段）：
#   patches_base      : 补丁基准 upstream commit（40 位 hex），优先使用
#   patches_base_src  : 该值的来源标注（lock / submodule-pointer / api）
#   patches_ref_sha   : 补丁仓库 patches_ref 分支头（仅记录，不用于检出）
patches_base="$(jget patches_base)"; patches_base_src="$(jget patches_base_src)"; patches_ref_sha="$(jget patches_ref_sha)"
[ -n "$repo" ] && [ -n "$branch" ] && [ -n "$jdk" ] && [ -n "$dist" ] || die "lock 节点字段不全（repo/branch/jdk/distribution）"
case "$patches_base" in
  ''|*[!0-9a-f]*) [ -z "$patches_base" ] || die "lock.patches_base 非法（须 40 位 hex 或空）: $patches_base";;
  *) [ "${#patches_base}" -eq 40 ] || die "lock.patches_base 非完整 40 位: $patches_base";;
esac
case "$group:$jdk:$dist" in
  legacy:21:temurin|modern:25:zulu) ;;
  *) die "lock 的 group/jdk/distribution 组合非实值（legacy=21/temurin，modern=25/zulu）：$group/$jdk/$dist";;
esac
java -version 2>&1 | head -1 | grep -q "\"$jdk" || echo "::warning::当前 JVM 非 lock jdk=$jdk（$(java -version 2>&1 | head -1)）；CI 须按 matrix 走 actions/setup-java distribution=$dist java-version=$jdk"
[ -z "$locked_task" ] || [ "$locked_task" = ":fabric:remapJar" ] || die "lock.task=$locked_task 非允许任务；上游真实未混淆产物任务为 :fabric:remapJar"
mkdir -p "$out" "$workdir"
echo "node=$mc repo=$repo branch=$branch sha=${sha:-<unpinned>} jdk=$jdk/$dist task=:fabric:remapJar (lock.task=${locked_task:-null})"

# ---- 2. 按分支锁 commit 检出（禁止分支名浮动引用）----
git -C "$workdir" rev-parse --is-inside-work-tree >/dev/null 2>&1 || git -C "$workdir" init -q
git -C "$workdir" remote get-url origin >/dev/null 2>&1 \
  && git -C "$workdir" remote set-url origin "https://github.com/${repo}.git" \
  || git -C "$workdir" remote add origin "https://github.com/${repo}.git"
# 有补丁的节点必须能同时取到 lock.sha（漂移复核/溯源）与补丁基准（检出 + 3-way blob），
# 故直接走完整历史 fetch；无补丁节点维持 --depth=1，Runner 耗时不变。
if [ -n "$patches_repo" ]; then
  echo "::notice::${mc} 声明补丁仓库 $patches_repo，改用完整历史 fetch（3-way merge 需要基准 blob）"
  git -C "$workdir" fetch --no-tags --unshallow origin "+refs/heads/${branch}:refs/remotes/origin/${branch}" 2>/dev/null \
    || git -C "$workdir" fetch --no-tags origin "+refs/heads/${branch}:refs/remotes/origin/${branch}" \
    || die "完整历史 fetch 分支 $branch 失败（补丁节点禁止 shallow 降级）"
  if ! git -C "$workdir" rev-parse --is-shallow-repository | grep -q '^false$'; then
    # 偶发：refspec 形式的 fetch 未解除 shallow 标记，再按分支名显式 unshallow 一次。
    echo "::warning::补丁节点仍为 shallow，按分支名重试 --unshallow origin $branch"
    git -C "$workdir" fetch --no-tags --unshallow origin "$branch" 2>/dev/null || true
  fi
  git -C "$workdir" rev-parse --is-shallow-repository | grep -q '^false$' \
    || die "补丁节点仓库仍为 shallow，拒绝继续（apply --3way 会退化为 direct application 并大面积 hunk 失配）"
else
  git -C "$workdir" fetch --depth=1 --no-tags origin "refs/heads/${branch}" || die "fetch 分支 $branch 失败"
fi

CHECKOUT_TARGET=""
if [ -n "$patches_repo" ] && [ -n "$patches_base" ]; then
  CHECKOUT_TARGET="$patches_base"   # 路径 A：补丁基准优先于 lock.sha
elif [ -n "$sha" ]; then
  CHECKOUT_TARGET="$sha"
fi

if [ -n "$CHECKOUT_TARGET" ]; then
  case "$CHECKOUT_TARGET" in (*[!0-9a-f]*|'') die "检出目标非法（须 40 位 hex）: $CHECKOUT_TARGET";; esac
  [ "${#CHECKOUT_TARGET}" -eq 40 ] || die "检出目标非完整 40 位: $CHECKOUT_TARGET"
  if [ -n "$patches_repo" ] && [ "$CHECKOUT_TARGET" = "$patches_base" ]; then
    git -C "$workdir" cat-file -e "${CHECKOUT_TARGET}^{commit}" 2>/dev/null \
      || git -C "$workdir" fetch --no-tags origin "$CHECKOUT_TARGET" \
      || die "fetch 补丁基准 $CHECKOUT_TARGET 失败（上游可能 GC，需 bump lock.patches_base）"
    echo "::notice::${mc} 补丁节点检出 patches_base=$CHECKOUT_TARGET（src=${patches_base_src:-unset}），非 lock.sha=${sha:-null}"
  else
    case "$sha" in (*[!0-9a-f]*|'') die "lock.sha 非法（须 40 位 hex）: $sha";; esac
    [ "${#sha}" -eq 40 ] || die "lock.sha 非完整 40 位: $sha（请按 Branches API 回填完整 SHA）"
    git -C "$workdir" cat-file -e "${CHECKOUT_TARGET}^{commit}" 2>/dev/null \
      || git -C "$workdir" fetch --depth=1 --no-tags origin "$CHECKOUT_TARGET" \
      || die "fetch 锁定 commit $sha 失败（commit 可能已被 GC/force-push，需 bump lock）"
  fi
  git -C "$workdir" checkout -q --detach "$CHECKOUT_TARGET" \
    || die "checkout $CHECKOUT_TARGET 失败；实际 HEAD=$(git -C "$workdir" rev-parse HEAD 2>/dev/null || echo '<none>')"
  RESOLVED="$(git -C "$workdir" rev-parse HEAD)"
  [ "$RESOLVED" = "$CHECKOUT_TARGET" ] || die "checkout 漂移：期望 $CHECKOUT_TARGET 实得 $RESOLVED"
  if [ -n "$patches_repo" ] && [ -n "$patches_base" ]; then
    PINNED=true; PINNED_AT_BUILD=false
    [ "$RESOLVED" = "$sha" ] && LOCK_SHA_MATCH=true || LOCK_SHA_MATCH=false
  else
    PINNED=true; DRIFT=false; PINNED_AT_BUILD=false; LOCK_SHA_MATCH=true
  fi
else
  echo "::warning::${mc} lock.sha 为空且无 patches_base，退化为分支头快照（pinned_at_build_time=true），不可复现；请用 Branches API 回填"
  git -C "$workdir" checkout -q --detach FETCH_HEAD || die "checkout FETCH_HEAD 失败"
  RESOLVED="$(git -C "$workdir" rev-parse HEAD)"; PINNED=false; DRIFT=true; PINNED_AT_BUILD=true; LOCK_SHA_MATCH=false
fi
echo "checkout: target=$CHECKOUT_TARGET actual_HEAD=$RESOLVED lock_sha=${sha:-null} lock_sha_match=${LOCK_SHA_MATCH:-n/a} shallow=$(git -C "$workdir" rev-parse --is-shallow-repository)"

# ---- 3. lock 漂移复核（有 token 时对照 GitHub Branches API，仅告警不静默跟随）----
LOCK_DRIFT="unknown"; API_CODE="skipped"; API_URL="skipped"
if [ -n "${GITHUB_TOKEN:-}" ]; then
  API_URL="https://api.github.com/repos/${repo}/branches/${branch}"
  API_CODE="$(curl -sS -o "${out}/branch-api-${mc}.json" -w '%{http_code}' \
      -H "Authorization: Bearer ${GITHUB_TOKEN}" -H 'Accept: application/vnd.github+json' "$API_URL")" || die "Branches API 请求失败"
  if [ "$API_CODE" = "200" ]; then
    HEAD_NOW="$(python3 -c "import json;print(json.load(open('${out}/branch-api-${mc}.json'))['commit']['sha'])")"
    if [ -n "$patches_repo" ] && [ -n "$patches_base" ]; then
      # 补丁节点刻意停在 patches_base，分支头前进属预期，不算锁漂移。
      if [ "$HEAD_NOW" = "$sha" ]; then LOCK_DRIFT="none（补丁节点检出 patches_base，lock.sha 仍与分支头一致）";
      else LOCK_DRIFT="branch_ahead_of_lock（补丁节点；lock.sha=$sha，分支头=$HEAD_NOW，检出=$RESOLVED）"
        echo "::notice::补丁节点按 patches_base 构建；分支头=$HEAD_NOW lock.sha=$sha 仅作溯源，不跟随"; fi
    elif [ "$HEAD_NOW" = "$RESOLVED" ]; then LOCK_DRIFT="none";
    else LOCK_DRIFT="drifted"; echo "::warning::分支头已前进到 $HEAD_NOW，本构建仍用锁点 $RESOLVED（可复现优先；月度 bump lock）"; fi
  else
    echo "::warning::Branches API http=$API_CODE（$API_URL），漂移判定 unknown；403 不等于分支缺失"
  fi
else
  echo "::notice::无 GITHUB_TOKEN，跳过远端漂移复核"
fi

# ---- 4. AltoClef 补丁（仅 lock 声明 patches_repo 的节点，目前仅 1.21.4）----
# 策略：路径 A（检出 patches_base）+ 路径 B（完整历史 + --3way），任一补丁未落地即 fail-closed。
PATCHES_APPLIED=false; PATCH_BASE_RESOLVED=""; PATCH_MODE="none"; PATCH_LIST=""
patch_diag() {
  echo "===== PATCH DIAGNOSTICS (fail-closed) =====" >&2
  echo "patches_repo=$patches_repo patches_ref=$patches_ref patches_ref_sha=${patches_ref_sha:-null}" >&2
  echo "patches_base=${patches_base:-<null>} (src=${patches_base_src:-unset}) actual_HEAD=$(git -C "$workdir" rev-parse HEAD 2>/dev/null || echo '<none>')" >&2
  echo "lock_sha=${sha:-null} shallow=$(git -C "$workdir" rev-parse --is-shallow-repository 2>/dev/null || echo '?')" >&2
  echo "HEAD subject: $(git -C "$workdir" log -1 --pretty='%h %ad %s' --date=iso-strict 2>/dev/null || echo '<none>')" >&2
  for p in "${PATCH_PATHS[@]:-}" ; do [ -n "$p" ] || continue; echo "--- patch file: $p"; sed -n '1,12p' "$p"; done >&2
  echo "--- git status (conflicted paths carry U/UU):" >&2
  git -C "$workdir" status --short 2>&1 | head -40 >&2
  echo "--- unmerged/conflict markers in worktree:" >&2
  git -C "$workdir" diff --name-only --diff-filter=U 2>&1 | head -20 >&2
  grep -rlnE '^(<<<<<<<|=======|>>>>>>>)' "$workdir/src" "$workdir/fabric" 2>/dev/null | head -20 >&2
  echo "--- task table head (if already probed):" >&2
  [ -f "$workdir/tasks.txt" ] && sed -n '1,25p' "$workdir/tasks.txt" >&2 || echo "(tasks.txt 尚未生成，补丁阶段先于任务表核对)" >&2
  echo "===== END PATCH DIAGNOSTICS =====" >&2
}
if [ -n "$patches_repo" ]; then
  need git "应用 $patches_repo 补丁必需"
  [ -n "$patches_base" ] || die "补丁节点缺 lock.patches_base（API 实证 1.21.4 基准=c630969aa5803af5e17a7ab2b9ab9cb31d8526c3，取自补丁仓 submodule 指针；请回填 lock 后重试）"
  PATCH_BASE_RESOLVED="$(git -C "$workdir" rev-parse HEAD)"
  [ "$PATCH_BASE_RESOLVED" = "$patches_base" ] \
    || { echo "::error::HEAD($PATCH_BASE_RESOLVED) != patches_base($patches_base)，拒绝在错误基准上打补丁" >&2; patch_diag; exit 1; }
  [ "$(git -C "$workdir" rev-parse --is-shallow-repository)" = "false" ] \
    || { echo "::error::补丁节点仓库为 shallow，3-way 无 blob 可用" >&2; patch_diag; exit 1; }

  pdir="$(mktemp -d)"; PATCH_TMP="$pdir"; trap 'rm -rf "${PATCH_TMP:-}"' EXIT
  # 补丁文件优先走带凭据 Contents API（raw.githubusercontent 在部分 Runner 被限速/拦截），失败再退回 git clone。
  api_ok=false
  if [ -n "${GITHUB_TOKEN:-}" ]; then
    idx="$(curl -sS -m 60 -H "Authorization: Bearer ${GITHUB_TOKEN}" -H 'Accept: application/vnd.github+json' \
      -w '\n%{http_code}' "https://api.github.com/repos/${patches_repo}/contents/patches?ref=${patches_ref}")" || idx=""
    idx_code="$(printf '%s' "$idx" | tail -1)"; idx_body="$(printf '%s' "$idx" | sed '$d')"
    echo "patches index API: GET /repos/${patches_repo}/contents/patches?ref=${patches_ref} -> http=${idx_code}"
    if [ "$idx_code" = "200" ]; then
      PATCH_LIST="$(printf '%s' "$idx_body" | python3 -c 'import json,sys;d=json.load(sys.stdin);print(" ".join(sorted(x["name"] for x in d if x["name"].endswith(".patch"))))')"
      [ -n "$PATCH_LIST" ] || { echo "::error::patches 目录无 .patch 文件" >&2; patch_diag; exit 1; }
      for f in $PATCH_LIST; do
        code="$(curl -sS -m 60 -H "Authorization: Bearer ${GITHUB_TOKEN}" -H 'Accept: application/vnd.github+json' \
          -o "$pdir/$f" -w '%{http_code}' "https://api.github.com/repos/${patches_repo}/contents/patches/${f}?ref=${patches_ref}")" \
          || code="curl-failed"
        [ "$code" = "200" ] || { echo "::error::下载补丁 $f 失败 http=$code（403 policy_default_denied 为策略拒绝，非文件缺失）" >&2; patch_diag; exit 1; }
        python3 - "$pdir/$f" <<'PY' || { echo "::error::补丁 base64 解码失败" >&2; exit 1; }
import base64,json,sys
p=sys.argv[1];d=json.load(open(p));raw=d["content"] if not d.get("encoding")=="none" else None
open(p,"wb").write(base64.b64decode(raw) if raw else open(p,"rb").read())
PY
        echo "  fetched $f ($(wc -c < "$pdir/$f") bytes)"
      done
      api_ok=true
    else
      echo "::warning::patches 索引 API http=$idx_code，退回 git clone（补丁仍须落在 patches_base）"
    fi
  fi
  if [ "$api_ok" != "true" ]; then
    git clone -q --no-checkout --branch "$patches_ref" "https://github.com/${patches_repo}.git" "$pdir/clone" \
      || { echo "::error::补丁仓库克隆失败 $patches_repo@$patches_ref" >&2; patch_diag; exit 1; }
    [ -n "${patches_ref_sha:-}" ] && git -C "$pdir/clone" cat-file -e "${patches_ref_sha}^{commit}" 2>/dev/null \
      && git -C "$pdir/clone" checkout -q --detach "$patches_ref_sha" || true
    cp "$pdir/clone"/patches/*.patch "$pdir/" || { echo "::error::$patches_repo@$patches_ref 无 patches/*.patch" >&2; patch_diag; exit 1; }
    PATCH_LIST="$(cd "$pdir" && ls *.patch | tr '\n' ' ')"
  fi

  # 补丁文件落在 pdir（mktemp -d），而 git apply 在 workdir 执行：必须用绝对路径，
  # 否则报 "can't open patch '0001-...patch': No such file or directory"（上一轮 3b-1 实测 rc=128）。
  PATCH_PATHS=()
  for f in $PATCH_LIST; do PATCH_PATHS+=("$pdir/$f"); done
  [ "${#PATCH_PATHS[@]}" -gt 0 ] || { echo "::error::补丁路径列表为空" >&2; patch_diag; exit 1; }

  # 先 dry-run 全量校验：任一补丁不能干净落地即终止，绝不留下半打补丁的工作树。
  set +e
  git -C "$workdir" apply --check --3way "${PATCH_PATHS[@]}" >"$out/patch-check-${mc}.log" 2>&1
  check_rc=$?
  set -e
  if [ "$check_rc" -ne 0 ]; then
    echo "::error::patch --check --3way 失败 rc=$check_rc（$patches_repo@$patches_ref on patches_base=$PATCH_BASE_RESOLVED）" >&2
    cat "$out/patch-check-${mc}.log" >&2; patch_diag; exit 1
  fi
  # 实际落地：--3way 在基准上应逐个 "Applied patch ... cleanly"；出现 "Falling back to direct application" 即视为异常信号。
  set +e
  git -C "$workdir" apply --3way --verbose "${PATCH_PATHS[@]}" >"$out/patch-apply-${mc}.log" 2>&1
  apply_rc=$?
  set -e
  cat "$out/patch-apply-${mc}.log"
  if [ "$apply_rc" -ne 0 ] || git -C "$workdir" diff --name-only --diff-filter=U | grep -q .; then
    echo "::error::patch apply 失败 rc=$apply_rc（$patches_repo@$patches_ref），存在未合并路径；禁止降级为无补丁上游 jar" >&2
    patch_diag; exit 1
  fi
  # 3way 在个别 blob 不在本地时会回退直接应用；只要 rc=0、无 U 状态、无冲突标记且最终
  # "Applied patch ... cleanly"，就属成功（上一轮 3b-1 实测 gradle.properties 正是这种情形，
  # 旧逻辑一律判死过严）。冲突标记与未合并路径仍为硬失败。
  fb_count="$(grep -c 'Falling back to direct application' "$out/patch-apply-${mc}.log" || true)"
  [ "$fb_count" = "0" ] || echo "::notice::3way 回退直接应用 ${fb_count} 次（rc=0 且逐个 cleanly，接纳；U 状态/冲突标记另作硬校验）"
  if grep -R -nE '^(<<<<<<<|=======|>>>>>>>)' "$workdir/src" "$workdir/build.gradle" "$workdir/gradle.properties" 2>/dev/null | grep -q .; then
    echo "::error::补丁后工作树残留冲突标记，拒绝视为成功" >&2; patch_diag; exit 1
  fi
  applied_count="$(grep -c 'Applied patch .* cleanly' "$out/patch-apply-${mc}.log" || true)"
  echo "patches applied: files=${#PATCH_PATHS[@]} cleanly_reported=$applied_count"
  # 内容级断言：补丁必须真的改到 AltoClef 依赖的 API/实现，防止「空补丁」冒充成功。
  grep -q 'altoclef' "$workdir/src/main/java/baritone/altoclef/AltoClefSettings.java" 2>/dev/null \
    || { echo "::error::补丁后缺 src/main/java/baritone/altoclef/AltoClefSettings.java（0001 未落地）" >&2; patch_diag; exit 1; }
  grep -q 'IBuilderProcess' "$workdir/src/api/java/baritone/api/process/IBuilderProcess.java" \
    || { echo "::error::补丁后 IBuilderProcess 内容异常" >&2; patch_diag; exit 1; }
  grep -qE 'getAzimuthTo|getCompassDirection|hasMovementFinished|isSneakingFor|hasPassedVerticalThreshold|RayTrace|canWalkOn' \
    "$workdir/src/main/java/baritone/pathing/movement/MovementHelper.java" 2>/dev/null \
    || echo "::warning::MovementHelper 未命中预期 AltoClef 方法名（补丁版本可能变化，需人工复核 patch-apply 日志）"
  PATCHES_APPLIED=true; PATCH_MODE="A+3way(base=${PATCH_BASE_RESOLVED})"
else
  echo "::notice::${mc} 无 patches_repo，走上游 lock.sha 直构（remote 节点）"
fi

# ---- 4b. 本地预热依赖注入上游构建（用户口径：依赖落地，不再每次打 Maven Central 触发 429）----
# 上游 clone 的 baritone 不读本仓 build.gradle/settings.gradle.kts，故用 Gradle init script 把
# warm-deps.sh 预取的 local-maven 提到所有 project / buildscript / pluginManagement 仓库首位。
LOCAL_MAVEN="$(cd "$(dirname "$workdir")" 2>/dev/null && pwd)/local-maven"
if [ ! -d "$LOCAL_MAVEN" ]; then LOCAL_MAVEN="$(pwd)/local-maven"; fi
INIT_GRADLE="$out/local-repo-init.gradle"
mkdir -p "$out"
if [ -d "$LOCAL_MAVEN" ]; then
  cat > "$INIT_GRADLE" <<EOF
// 自动生成：把随 artifact 分发的预热依赖仓库置于所有仓库列表首位，避免 Maven Central 429
def warmed = new File("${LOCAL_MAVEN}").toURI()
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
  INIT_ABS="$(cd "$(dirname "$INIT_GRADLE")" && pwd)/$(basename "$INIT_GRADLE")"
  GRADLE_INIT=(-I "$INIT_ABS")
  echo "::notice::上游构建注入预热仓库: $LOCAL_MAVEN (init=$INIT_ABS)"
else
  GRADLE_INIT=()
  echo "::warning::无 local-maven，上游构建按原仓库解析（429 退避重试仍生效）"
fi

# ---- 5. wrapper / MC / JDK 契约断言（防上游漂移）----
WRAPPER_VER="$(grep -oE 'gradle-[0-9]+\.[0-9]+(\.[0-9]+)?(-[a-z]+)?' "$workdir/gradle/wrapper/gradle-wrapper.properties" | head -1 || true)"
echo "upstream wrapper=${WRAPPER_VER:-<unknown>}（上游 ./gradlew 自解析，不要求与本仓 9.8.0 一致；仅记录不拦截）"
[ -n "$WRAPPER_VER" ] || echo "::warning::无法解析上游 wrapper 版本，继续由上游 ./gradlew 自解析"
actual_mc="$(grep -E '^minecraft_version=' "$workdir/gradle.properties" | cut -d= -f2 | tr -d '\r')"
[ "$actual_mc" = "$expected_mc" ] || echo "::warning::上游 minecraft_version=$actual_mc 与 lock expected_mc=$expected_mc 不同，如实记录，由 Runner 产物断言兜底"
actual_jdk="$(grep -E '^java_version=' "$workdir/gradle.properties" | cut -d= -f2 | tr -d '\r')"
[ -z "$actual_jdk" ] || [ "$actual_jdk" = "$jdk" ] || echo "::warning::上游 java_version=$actual_jdk 与 lock jdk=$jdk 不同，以 lock/CI setup-java 为准"
grep -q 'unoptimizedJar' "$workdir/fabric/build.gradle" \
  && echo "::warning::上游新增 unoptimizedJar 任务，可评估切换；本轮仍走 remapJar"

# ---- 6. 任务表核对：remapJar 必须在 :fabric: 任务表中；缺失即 fail-closed，不回退到 jar/build ----
# Runner 实证：10 个 job 并发冷缓存时 Maven Central 持续 429，:fabric:tasks --all 探测
# 会连带整条 baritone 腿失败（26.3 腿重试一次仍 429），并使下游所有节点的坐标解析崩掉。
# 这里最多 3 次退避重试；仍失败只告警不 die —— 后面仍只调用 :fabric:remapJar，
# 且由"产物存在/zip 完整/BaritoneAPI.class/补丁 hook/class major"五级断言 fail-closed 兜底，
# 并不回退到 :fabric:build/:fabric:jar，原语义不变。
for _attempt in 1 2 3; do
  if ( cd "$workdir" && ./gradlew "${GRADLE_INIT[@]}" :fabric:tasks --all --no-daemon -q > tasks.txt 2> tasks-err.txt ); then break; fi
  echo "::warning:::fabric:tasks --all 第 $_attempt 次失败（多为 429），$((_attempt*20))s 后重试"
  tail -6 "$workdir/tasks-err.txt" >&2 || true
  [ "$_attempt" -lt 3 ] && sleep $((_attempt*20))
done
if [ ! -s "$workdir/tasks.txt" ]; then
  echo "::warning:::fabric:tasks --all 三次均失败，跳过任务表预检，由 remapJar 产物断言兜底"
  : > "$workdir/tasks.txt"
fi
cp "$workdir/tasks.txt" "$out/fabric-tasks.txt"
grep -qE '^[[:space:]]*remapJar([[:space:]]|$)' "$workdir/tasks.txt" \
  || echo "::warning:::fabric: 任务表未列出 remapJar（探测可能受 429 影响），仍只调用 :fabric:remapJar；产物断言兜底"
TASK="remapJar"
for b in build proguard api standalone remapSourcesJar downgradeJar createDist; do
  grep -qE "^[[:space:]]*${b}([[:space:]]|$)" "$workdir/tasks.txt" \
    && echo "::notice::$b 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist"
done
echo "selected task: :fabric:$TASK（未混淆；proguard 之后不可用于本项目）"

# ---- 7. 只跑 :fabric:remapJar（其依赖 shadowJar dev-shadow；绝不 :fabric:build / :fabric:createDist）----
# 10 条腿并发时 Maven Central 持续 429，单次失败会让该节点 artifact 缺失，
# 而 settings 恒 include 10 节点 → 下游所有 job 配置期解析缺的那条坐标全崩（Runner 实证 b2862b9）。
# 对仓库限流做 3 次退避重试；失败判定不变，仍由后续五级产物断言 fail-closed。
BUILD_OK=0
for _r in 1 2 3; do
  if ( cd "$workdir" && ./gradlew "${GRADLE_INIT[@]}" ":fabric:${TASK}" --no-daemon --stacktrace -Pmod_version="${bver}${suffix}" )        > "$out/remap-${_r}.log" 2>&1; then BUILD_OK=1; break; fi
  echo "::warning:::fabric:remapJar 第 $_r 次失败，$((_r*30))s 后重试" >&2
  tail -20 "$out/remap-${_r}.log" >&2 || true
  [ "$_r" -lt 3 ] && sleep $((_r*30))
done
if [ "$BUILD_OK" -ne 1 ]; then
  echo "::error::remapJar 首因: $(grep -aE 'What went wrong|Could not|error:|FAILURE|429|Too Many Requests|Caused by' "$out/remap-1.log" 2>/dev/null | head -10 | tr '\n' ' ' | cut -c1-1400)" >&2
  echo "::error::tasks 探测首因: $(grep -aE 'What went wrong|Could not|error:|FAILURE|429|Too Many Requests|Caused by' "$workdir/tasks-err.txt" 2>/dev/null | head -8 | tr '\n' ' ' | cut -c1-1000)" >&2
  die ":fabric:remapJar 构建失败（3 次重试均失败）"
fi

# ---- 8. 定位产物（remapJar 无 classifier，落 fabric/build/libs；dist/ 为 proguard 后产物，不取）----
# 上游 26.3 实测产物名为 baritone-fabric-<ver>.jar（archives_base_name=baritone，Unimined 命名），
# 而补丁节点 0004 改 properties 后可能产出 baritone-unoptimized-fabric-<ver>.jar；两者都认，
# 一律排除 dev/dev-shadow/sources/minified/javadoc。
jar="$(find "$workdir/fabric/build/libs" -maxdepth 1 -type f \
        \( -name 'baritone-fabric-*.jar' -o -name 'baritone-unoptimized-fabric-*.jar' \) \
        ! -name '*sources*' ! -name '*dev*' ! -name '*minified*' ! -name '*javadoc*' 2>/dev/null | sort | head -1)"
if [ -z "$jar" ] && [ -d "$workdir/dist" ]; then
  echo "::error::仅在 dist/ 找到产物，说明已跑过 proguard/createDist，混淆产物不可用于 AltoClef" >&2; exit 1
fi
if [ -z "$jar" ]; then
  echo "::error::未找到 :fabric:remapJar 产物 baritone-unoptimized-fabric-<ver>.jar（fabric/build/libs）；HEAD=$(git -C "$workdir" rev-parse HEAD)，补丁模式=$PATCH_MODE" >&2
  ls -la "$workdir/fabric/build/libs" 2>&1 >&2 || true
  echo "--- gradle log tail:" >&2; tail -40 "$workdir/"*.log 2>/dev/null >&2 || true
  if [ "$PATCHES_APPLIED" = "true" ]; then
    echo "::error::禁止以无补丁上游 jar 顶替（patches_applied 必须为 true）" >&2
  else
    echo "::error::无补丁节点（26.x）同样必须产出上游 remapJar 产物，不得空手发布" >&2
  fi
  exit 1
fi
echo "jar(from gradle)=$jar"
unzip -tq "$jar" >/dev/null || die "jar 损坏: $jar（zip 完整性断言失败）"
unzip -l "$jar" | grep -q 'baritone/api/BaritoneAPI.class' || die "缺 baritone/api/BaritoneAPI.class，疑为混淆/错误产物"
if [ "$PATCHES_APPLIED" != "true" ]; then
  echo "::notice::本节点无 patches_repo（26.x）：上游 Ostinato 分支自带 AltoClef hooks，不要求 AltoClefSettings.class；仅由 class major 与无 intermediary 名兜底"
fi
if [ "$PATCHES_APPLIED" = "true" ]; then
  unzip -l "$jar" | grep -q 'baritone/altoclef/AltoClefSettings.class' \
    || { echo "::error::产物内缺 baritone/altoclef/AltoClefSettings.class —— 补丁未进入 jar，拒绝发布无补丁上游 jar" >&2; patch_diag; exit 1; }
  echo "patch hook verified in jar: baritone/altoclef/AltoClefSettings.class"
fi
tmp="$(mktemp -d)"; ( cd "$tmp" && unzip -qo "$jar" baritone/api/BaritoneAPI.class )
major="$(javap -verbose "$tmp/baritone/api/BaritoneAPI.class" | awk '/major version/{print $3}')"
rm -rf "$tmp"
expect=65; [ "$group" = "modern" ] && expect=69
[ "$major" = "$expect" ] || die "BaritoneAPI.class major=$major != $expect（legacy=Java21/modern=Java25），JDK 选错或产物串版"
if [ "$group" = "modern" ]; then
  unzip -p "$jar" | strings | grep -qE 'net/minecraft/(class_[A-Za-z0-9]+|[A-Za-z0-9_]+/class_)' \
    && die "26.x jar 内残留 intermediary(net/minecraft/class_*) 名，与仅 mojmap() 不符"
fi
final="$out/baritone-unoptimized-fabric-${bver}${suffix}.jar"
cp "$jar" "$final"
SHA="$(sha256sum "$final" | cut -d' ' -f1)"
sha256sum "$final" | tee "$final.sha256"
JAVA_ACTUAL="$(java -version 2>&1 | head -1)"

# ---- 9. BUILD-info.json（pack-maven.sh 会原样带入版本目录）----
cat > "$out/BUILD-info.json" <<JSON
{
  "schema": "altoclef.baritone-build/1",
  "mc": "$mc", "group": "$group", "repo": "$repo", "branch": "$branch",
  "lock_sha": "${sha:-null}", "commit": "$RESOLVED", "pinned": $PINNED,
  "pinned_at_build_time": $PINNED_AT_BUILD, "lock_drift": "$LOCK_DRIFT",
  "branch_api": {"url": "$API_URL", "http": "$API_CODE"},
  "jdk": "$jdk", "distribution": "$dist", "java_version_actual": "$JAVA_ACTUAL",
  "task": ":fabric:$TASK", "upstream_chain": "shadowJar(dev-shadow) -> remapJar(no classifier) [-> proguard -> createDist 未执行]",
  "proguard": false, "class_major": "$major",
  "patches_repo": "${patches_repo:-null}", "patches_ref": "${patches_ref:-null}", "patches_ref_sha": "${patches_ref_sha:-null}",
  "patches_base": "${patches_base:-null}", "patches_base_src": "${patches_base_src:-null}",
  "patches_base_resolved": "${PATCH_BASE_RESOLVED:-null}", "patches_mode": "$PATCH_MODE",
  "lock_sha_match": "${LOCK_SHA_MATCH:-n/a}", "patches_applied": $PATCHES_APPLIED,
  "coordinate": "cabaletta:baritone-unoptimized-fabric:${bver}${suffix}",
  "mod_version": "${bver}${suffix}",
  "jar": "$(basename "$final")", "sha256": "$SHA",
  "built_at": "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
}
JSON
echo "built $final (sha256=$SHA)"
