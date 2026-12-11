#!/usr/bin/env bash
# .github/scripts/build-baritone.sh —— 按 lock 锁 commit 检出 Baritone，探测 :fabric: task，只跑 unoptimized jar
# 禁止 task：build / proguard / api / standalone / remapSourcesJar / downgradeJar。26.x 解析到 remapJar 直接失败。
set -euo pipefail
mc=""; workdir="baritone-src"; out="staging"; lock="${LOCK:-.github/scripts/baritone-lock.json}"
while [ $# -gt 0 ]; do
  case "$1" in
    --mc) mc="$2"; shift 2;; --workdir) workdir="$2"; shift 2;; --out) out="$2"; shift 2;;
    --lock) lock="$2"; shift 2;; *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
[ -n "$mc" ] || { echo "--mc required" >&2; exit 2; }
N="$(python3 - "$lock" "$mc" <<'PY'
import json,sys
d=json.load(open(sys.argv[1]))
n=next((x for x in d["nodes"] if x["mc"]==sys.argv[2]),None)
if n is None: sys.exit("lock 中无节点 "+sys.argv[2])
print(json.dumps(n))
PY
)"
jget() { python3 -c "import json,sys;print(json.loads(sys.argv[1]).get('$1') or '')" "$N"; }
repo="$(jget repo)"; branch="$(jget branch)"; sha="$(jget sha)"; jdk="$(jget jdk)"
dist="$(jget distribution)"; bver="$(jget baritone_version)"; suffix="$(jget version_suffix)"
expected_mc="$(jget expected_mc)"; group="$(jget group)"; locked_task="$(jget task)"
patches_repo="$(jget patches_repo)"; patches_ref="$(jget patches_ref)"
mkdir -p "$out" "$workdir"
echo "node=$mc repo=$repo branch=$branch sha=${sha:-<unpinned>} jdk=$jdk/$dist task_lock=${locked_task:-auto}"

# ---- 1. 按分支锁 commit 检出（不用分支名浮动引用）----
git -C "$workdir" init -q
git -C "$workdir" remote add origin "https://github.com/${repo}.git" 2>/dev/null || \
  git -C "$workdir" remote set-url origin "https://github.com/${repo}.git"
if [ -n "$sha" ]; then
  git -C "$workdir" fetch --depth=1 --no-tags origin "$sha"
  git -C "$workdir" checkout -q --detach FETCH_HEAD
  RESOLVED="$(git -C "$workdir" rev-parse HEAD)"
  PINNED=true
else
  git -C "$workdir" fetch --depth=1 --no-tags origin "refs/heads/${branch}"
  git -C "$workdir" checkout -q --detach FETCH_HEAD
  RESOLVED="$(git -C "$workdir" rev-parse HEAD)"
  PINNED=false
  echo "::warning::${mc} lock.sha 为空，产物冻结于本次构建 FETCH_HEAD=${RESOLVED}（pinned_at_build_time）"
fi
[ "$(git -C "$workdir" rev-parse HEAD)" = "$RESOLVED" ] || { echo "checkout 漂移" >&2; exit 1; }

# ---- 2. AltoClef 补丁（仅声明了 patches_repo 的节点）----
PATCHES_APPLIED=false
if [ -n "$patches_repo" ]; then
  pdir="$(mktemp -d)"; trap 'rm -rf "$pdir"' EXIT
  git clone -q --depth=1 --branch "$patches_ref" "https://github.com/${patches_repo}.git" "$pdir"
  git -C "$workdir" apply --3way "$pdir"/patches/*.patch || {
    echo "::error::patch apply 失败（$patches_repo@$patches_ref），冲突 hunk 见上方，交 B 线重写" >&2; exit 1; }
  PATCHES_APPLIED=true
fi

# ---- 3. wrapper / MC 版本契约断言（防上游漂移）----
grep -q 'gradle-9\.[78]\.' "$workdir/gradle/wrapper/gradle-wrapper.properties" || {
  echo "::error::上游 wrapper 非 Gradle 9.7.x，需人工复核 lock" >&2; exit 1; }
actual_mc="$(grep -E '^minecraft_version=' "$workdir/gradle.properties" | cut -d= -f2 | tr -d '\r')"
[ "$actual_mc" = "$expected_mc" ] || { echo "::error::MC 实值 $actual_mc != lock $expected_mc" >&2; exit 1; }
actual_jdk="$(grep -E '^java_version=' "$workdir/gradle.properties" | cut -d= -f2 | tr -d '\r')"
[ -z "$actual_jdk" ] || [ "$actual_jdk" = "$jdk" ] || echo "::warning::上游 java_version=$actual_jdk 与 lock jdk=$jdk 不同，以 lock 为准"

# ---- 4. 列任务图，判死 task 名（优先级 unoptimizedJar > jar；黑名单命中即 fail）----
( cd "$workdir" && ./gradlew :fabric:tasks --all --no-daemon -q > tasks.txt 2> tasks-err.txt ) || {
  cat "$workdir/tasks-err.txt" >&2; echo "::error:::fabric:tasks --all 失败" >&2; exit 1; }
TASK="$(python3 - "$workdir/tasks.txt" "$group" "$locked_task" <<'PY'
import re,sys
txt=open(sys.argv[1],encoding="utf-8",errors="ignore").read()
group=sys.argv[2]; locked=sys.argv[3]
names={m.group(1) for m in re.finditer(r'^\s*([A-Za-z][\w:-]*)\s*(?:-\s.*)?$',txt,re.M)}
black={"build","proguard","api","standalone","remapSourcesJar","downgradeJar"}
def has(n): return n in names or re.search(r'(?m)^\s*'+re.escape(n)+r'\b',txt) is not None
if group=="modern" and has("remapJar"):
    print("::error::26.x 解析到 remapJar，与 L 线非 remap loom 判断冲突，需回改 lock/build 文件",file=sys.stderr)
    open("/dev/stderr","w").write(txt[-4000:])
    sys.exit(4)
if locked:
    if locked not in ("unoptimizedJar","jar") or not has(locked):
        print(f"::error::lock task {locked} 不在任务表中或属黑名单",file=sys.stderr); sys.exit(4)
    print(locked); raise SystemExit
for c in ("unoptimizedJar","jar"):
    if has(c): print(c); raise SystemExit
print("::error:::fabric: 无 unoptimizedJar/jar 候选",file=sys.stderr); sys.exit(4)
PY
)"
echo "selected task: :fabric:$TASK"
case "$TASK" in unoptimizedJar|jar) ;; *) echo "blacklisted task: $TASK" >&2; exit 4;; esac
cp "$workdir/tasks.txt" "$out/fabric-tasks.txt"

# ---- 5. 只跑选中的 unoptimized jar（绝不 :fabric:build）----
( cd "$workdir" && ./gradlew ":fabric:${TASK}" --no-daemon --stacktrace -Pmod_version="${bver}${suffix}" )

# ---- 6. 定位产物并断言 ----
jar="$(find "$workdir/fabric/build/libs" -maxdepth 1 -type f -name "baritone-unoptimized-fabric-*.jar" \
        ! -name '*sources*' ! -name '-dev*' | sort | head -1)"
[ -n "$jar" ] || { echo "::error::未找到 baritone unoptimized jar" >&2; exit 1; }
unzip -tq "$jar" >/dev/null
unzip -l "$jar" | grep -q 'baritone/api/BaritoneAPI.class' || { echo "::error::缺 BaritoneAPI.class" >&2; exit 1; }
tmp="$(mktemp -d)"; ( cd "$tmp" && unzip -qo "$OLDPWD/$jar" baritone/api/BaritoneAPI.class )
major="$(javap -verbose "$tmp/baritone/api/BaritoneAPI.class" | awk '/major version/{print $3}')"
rm -rf "$tmp"
expect=65; [ "$group" = "modern" ] && expect=69
[ "$major" = "$expect" ] || { echo "::error::baritone class major $major != $expect" >&2; exit 1; }
if [ "$group" = "modern" ]; then
  if unzip -p "$jar" | strings | grep -qE 'net/minecraft/(class_[A-Za-z0-9]+|[A-Za-z0-9_]+/class_)'; then
    echo "::error::26.x baritone jar 内残留 intermediary(net/minecraft/class_*) 名" >&2; exit 1; fi
fi
final="$out/baritone-unoptimized-fabric-${bver}${suffix}.jar"
cp "$jar" "$final"
sha256sum "$final" | tee "$final.sha256"
JAVA_ACTUAL="$(java -version 2>&1 | head -1)"
cat > "$out/BUILD-info.json" <<JSON
{
  "schema": "altoclef.baritone-build/1",
  "mc": "$mc", "group": "$group", "repo": "$repo", "branch": "$branch",
  "lock_sha": "${sha:-null}", "commit": "$RESOLVED", "pinned": $PINNED,
  "pinned_at_build_time": $([ "$PINNED" = true ] && echo false || echo true),
  "jdk": "$jdk", "distribution": "$dist", "java_version_actual": "$JAVA_ACTUAL",
  "task": ":fabric:$TASK", "proguard": false, "class_major": "$major",
  "patches_repo": "${patches_repo:-null}", "patches_applied": $PATCHES_APPLIED,
  "coordinate": "cabaletta:baritone-unoptimized-fabric:${mc}${suffix}",
  "jar": "$(basename "$final")", "sha256": "$(sha256sum "$final" | cut -d' ' -f1)",
  "built_at": "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
}
JSON
echo "built $final"
