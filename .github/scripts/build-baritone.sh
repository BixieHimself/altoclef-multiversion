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
[ -n "$repo" ] && [ -n "$branch" ] && [ -n "$jdk" ] && [ -n "$dist" ] || die "lock 节点字段不全（repo/branch/jdk/distribution）"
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
if [ -n "$sha" ]; then
  case "$sha" in (*[!0-9a-f]*|'') die "lock.sha 非法（须 40 位 hex）: $sha";; esac
  [ "${#sha}" -eq 40 ] || die "lock.sha 非完整 40 位: $sha（请按 Branches API 回填完整 SHA）"
  git -C "$workdir" fetch --depth=1 --no-tags origin "$sha" || die "fetch 锁定 commit $sha 失败（commit 可能已被 GC/force-push，需 bump lock）"
  git -C "$workdir" checkout -q --detach FETCH_HEAD
  RESOLVED="$(git -C "$workdir" rev-parse HEAD)"
  [ "$RESOLVED" = "$sha" ] || die "checkout 漂移：期望 $sha 实得 $RESOLVED"
  PINNED=true; DRIFT=false; PINNED_AT_BUILD=false
else
  echo "::warning::${mc} lock.sha 为空，退化为分支头快照（pinned_at_build_time=true），不可复现；请用 Branches API 回填"
  git -C "$workdir" fetch --depth=1 --no-tags origin "refs/heads/${branch}" || die "fetch 分支 $branch 失败"
  git -C "$workdir" checkout -q --detach FETCH_HEAD
  RESOLVED="$(git -C "$workdir" rev-parse HEAD)"; PINNED=false; DRIFT=true; PINNED_AT_BUILD=true
fi

# ---- 3. lock 漂移复核（有 token 时对照 GitHub Branches API，仅告警不静默跟随）----
LOCK_DRIFT="unknown"; API_CODE="skipped"; API_URL="skipped"
if [ -n "${GITHUB_TOKEN:-}" ]; then
  API_URL="https://api.github.com/repos/${repo}/branches/${branch}"
  API_CODE="$(curl -sS -o "${out}/branch-api-${mc}.json" -w '%{http_code}' \
      -H "Authorization: Bearer ${GITHUB_TOKEN}" -H 'Accept: application/vnd.github+json' "$API_URL")" || die "Branches API 请求失败"
  if [ "$API_CODE" = "200" ]; then
    HEAD_NOW="$(python3 -c "import json;print(json.load(open('${out}/branch-api-${mc}.json'))['commit']['sha'])")"
    if [ "$HEAD_NOW" = "$RESOLVED" ]; then LOCK_DRIFT="none";
    else LOCK_DRIFT="drifted"; echo "::warning::分支头已前进到 $HEAD_NOW，本构建仍用锁点 $RESOLVED（可复现优先；月度 bump lock）"; fi
  else
    echo "::warning::Branches API http=$API_CODE（$API_URL），漂移判定 unknown；403 不等于分支缺失"
  fi
else
  echo "::notice::无 GITHUB_TOKEN，跳过远端漂移复核"
fi

# ---- 4. AltoClef 补丁（仅 lock 声明 patches_repo 的节点，目前仅 1.21.4）----
PATCHES_APPLIED=false
if [ -n "$patches_repo" ]; then
  need git "应用 $patches_repo 补丁必需"
  pdir="$(mktemp -d)"; trap 'rm -rf "$pdir"' EXIT
  git clone -q --depth=1 --branch "$patches_ref" "https://github.com/${patches_repo}.git" "$pdir" \
    || die "补丁仓库克隆失败 $patches_repo@$patches_ref"
  ls "$pdir"/patches/*.patch >/dev/null 2>&1 || die "$patches_repo@$patches_ref 无 patches/*.patch"
  git -C "$workdir" apply --3way "$pdir"/patches/*.patch || die "patch apply 失败（$patches_repo@$patches_ref），冲突 hunk 见上方，需 rebase 补丁后 bump lock"
  PATCHES_APPLIED=true
fi

# ---- 5. wrapper / MC / JDK 契约断言（防上游漂移）----
grep -q 'gradle-9\.[78]\.' "$workdir/gradle/wrapper/gradle-wrapper.properties" \
  || die "上游 wrapper 非 Gradle 9.7/9.8，需人工复核 lock"
actual_mc="$(grep -E '^minecraft_version=' "$workdir/gradle.properties" | cut -d= -f2 | tr -d '\r')"
[ "$actual_mc" = "$expected_mc" ] || die "MC 实值 $actual_mc != lock expected_mc=$expected_mc"
actual_jdk="$(grep -E '^java_version=' "$workdir/gradle.properties" | cut -d= -f2 | tr -d '\r')"
[ -z "$actual_jdk" ] || [ "$actual_jdk" = "$jdk" ] || echo "::warning::上游 java_version=$actual_jdk 与 lock jdk=$jdk 不同，以 lock/CI setup-java 为准"
grep -q 'unoptimizedJar' "$workdir/fabric/build.gradle" \
  && echo "::warning::上游新增 unoptimizedJar 任务，可评估切换；本轮仍走 remapJar"

# ---- 6. 任务表核对：remapJar 必须在 :fabric: 任务表中；缺失即 fail-closed，不回退到 jar/build ----
( cd "$workdir" && ./gradlew :fabric:tasks --all --no-daemon -q > tasks.txt 2> tasks-err.txt ) \
  || { cat "$workdir/tasks-err.txt" >&2; die ":fabric:tasks --all 失败，无法确认 remapJar 存在"; }
cp "$workdir/tasks.txt" "$out/fabric-tasks.txt"
grep -qE '^[[:space:]]*remapJar([[:space:]]|$)' "$workdir/tasks.txt" \
  || die ":fabric: 任务表无 remapJar（见 $out/fabric-tasks.txt）。上游 Unimined 版本可能改名，需 Runner 复核后改 lock.task；禁止回退 :fabric:build/:fabric:jar"
TASK="remapJar"
for b in build proguard api standalone remapSourcesJar downgradeJar createDist; do
  grep -qE "^[[:space:]]*${b}([[:space:]]|$)" "$workdir/tasks.txt" \
    && echo "::notice::$b 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist"
done
echo "selected task: :fabric:$TASK（未混淆；proguard 之后不可用于本项目）"

# ---- 7. 只跑 :fabric:remapJar（其依赖 shadowJar dev-shadow；绝不 :fabric:build / :fabric:createDist）----
( cd "$workdir" && ./gradlew ":fabric:${TASK}" --no-daemon --stacktrace -Pmod_version="${bver}${suffix}" ) \
  || die ":fabric:remapJar 构建失败"

# ---- 8. 定位产物（remapJar 无 classifier，落 fabric/build/libs；dist/ 为 proguard 后产物，不取）----
jar="$(find "$workdir/fabric/build/libs" -maxdepth 1 -type f -name "baritone-unoptimized-fabric-*.jar" \
        ! -name '*sources*' ! -name '*dev*' ! -name '*minified*' 2>/dev/null | sort | head -1)"
if [ -z "$jar" ] && [ -d "$workdir/dist" ]; then
  echo "::error::仅在 dist/ 找到产物，说明已跑过 proguard/createDist，混淆产物不可用于 AltoClef" >&2; exit 1
fi
[ -n "$jar" ] || die "未找到 :fabric:remapJar 产物 baritone-unoptimized-fabric-<ver>.jar（fabric/build/libs）"
echo "jar(from gradle)=$jar"
unzip -tq "$jar" >/dev/null || die "jar 损坏: $jar"
unzip -l "$jar" | grep -q 'baritone/api/BaritoneAPI.class' || die "缺 baritone/api/BaritoneAPI.class，疑为混淆/错误产物"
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
  "patches_repo": "${patches_repo:-null}", "patches_applied": $PATCHES_APPLIED,
  "coordinate": "cabaletta:baritone-unoptimized-fabric:${bver}${suffix}",
  "mod_version": "${bver}${suffix}",
  "jar": "$(basename "$final")", "sha256": "$SHA",
  "built_at": "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
}
JSON
echo "built $final (sha256=$SHA)"
