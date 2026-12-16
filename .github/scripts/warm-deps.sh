#!/usr/bin/env bash
# .github/scripts/warm-deps.sh —— 把高频限流依赖预取到 local-maven 标准 maven 布局。
#
# 目的（用户口径）：把依赖下载到本地/别处，使每次构建不再频繁打 Maven Central 触发 429。
# 本脚本只在 probe job 串行执行一次（带退避重试），产物作为 artifact 分发给下游 10 个 job；
# build.gradle 的 repositories 首位挂 file 仓库，Gradle 优先命中本地，mavenCentral 仅兜底。
#
# 坐标清单来自 Runner 诊断日志中反复出现 429 的 jar；新增坐标只需往 DEPS 里加一行。
# org.spongepowered:mixin:0.8.7 不在 Maven Central / repo1（属 repo.spongepowered.org），
# 曾误列入 DEPS 导致两大主机各取一次必失败、完整性门禁恒红；构建脚本已声明 sponge 仓库。
# 生成最小 .pom（Gradle 的 maven 仓库解析对这些 jar 只要求文件存在与路径一致）。
set -uo pipefail

REPO_DIR="local-maven"
CENTRAL="https://repo.maven.apache.org/maven2"
MIRROR="https://repo1.maven.org/maven2"
PORTAL="https://plugins.gradle.org/m2"
while [ $# -gt 0 ]; do
  case "$1" in
    --repo) REPO_DIR="$2"; shift 2;;
    -h|--help) sed -n '2,/^set -uo pipefail/p' "$0" | sed '$d'; exit 0;;
    *) echo "FATAL unknown arg: $1" >&2; exit 2;;
  esac
done

DEPS=(
  "central|com.google.errorprone:error_prone_annotations:2.27.0"
  "central|com.google.code.gson:gson:2.13.2"
  "central|io.netty:netty-buffer:4.2.16.Final"
  "central|com.google.guava:guava:33.4.8-jre"
  "central|org.apache.commons:commons-lang3:3.17.0"
  "central|org.ow2.asm:asm:9.7.1"
  "central|org.ow2.asm:asm-tree:9.7.1"
  "central|com.google.code.findbugs:jsr305:3.0.2"
  "central|org.checkerframework:checker-qual:3.42.0"
  "central|com.google.j2objc:j2objc-annotations:3.0.0"
  # run 49867848284 的 1.21.5 契约检查：plugins.gradle.org/m2 下 Kotlin 插件传递依赖
  # kotlinx-coroutines-core-jvm-1.8.0.jar 未预热，回退 Central 时撞 429。
  "portal|org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.8.0"
  # run 49919538452 的 26.1 self-build：minecraftLibraries 冷缓存撞 429 的三件。
  "central|at.yawk.lz4:lz4-java:1.10.1"
  "central|com.azure:azure-json:1.4.0"
  "central|com.github.oshi:oshi-core:6.9.0"
)

fetch() {
  local url="$1" dest="$2"
  local n
  # 快失败 + 备用主机：单坐标最多两次短超时尝试，第二次走 repo1 镜像。
  # 缺件不再由 mavenCentral 兜底（那正是 429 自激的来源），改由下方完整性门禁在
  # probe 阶段一次性失败，下游 10 个 job 直接跳过而不是各打一次限流主机。
  local alt="${url/$CENTRAL/$MIRROR}"
  for n in 1 2; do
    local try="$url"; [ "$n" -eq 2 ] && [ "$alt" != "$url" ] && try="$alt"
    if curl -fsSL --max-time 25 --connect-timeout 8 "$try" -o "$dest.tmp"; then
      mv "$dest.tmp" "$dest"
      return 0
    fi
    echo "::warning::warm-deps 第 $n 次失败: $try"
    [ "$n" -lt 2 ] && sleep 5
  done
  rm -f "$dest.tmp"
  return 1
}

ok=0; fail=0
for entry in "${DEPS[@]}"; do
  src="${entry%%|*}"; coord="${entry#*|}"
  IFS=: read -r group artifact version <<<"$coord"
  gpath="${group//.//}"
  base="$CENTRAL"; [ "$src" = "portal" ] && base="$PORTAL"
  dir="$REPO_DIR/$gpath/$artifact/$version"
  mkdir -p "$dir"
  jar="$dir/$artifact-$version.jar"
  pom="$dir/$artifact-$version.pom"
  if [ -s "$jar" ] && [ -s "$pom" ]; then echo "[SCRIPT] 已存在 $coord"; ok=$((ok+1)); continue; fi
  echo "[SCRIPT] 预取 $coord"
  if fetch "$base/$gpath/$artifact/$version/$artifact-$version.jar" "$jar"; then
    # 优先官方 pom；无 pom 时写最小占位（依赖元数据由 Gradle 缓存/其它仓库补足）
    if ! fetch "$base/$gpath/$artifact/$version/$artifact-$version.pom" "$pom"; then
      cat > "$pom" <<POM
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>$group</groupId><artifactId>$artifact</artifactId><version>$version</version>
</project>
POM
    fi
    ok=$((ok+1))
  else
    echo "::warning::warm-deps 放弃 $coord（mavenCentral 仍作兜底）"
    rm -f "$jar" "$pom"
    fail=$((fail+1))
  fi
done
# ---------------------------------------------------------------------------
# 父 POM 补齐：Runner 实证（run 49862818816）预热的 jsr305 POM 引用
# org.sonatype.oss:oss-parent:7，Gradle 解析该 POM 时会去 Central 取父 POM，
# 撞 429 后 ":fabric:remapJar" 三次重试全败。这里从已落地 POM 提取 <parent>，
# 递归取回（最多 3 层），只下 .pom，不要求 jar。
# ---------------------------------------------------------------------------
python3 - "$REPO_DIR" > parent-poms.tsv <<'PY'
import sys, re, pathlib
repo = pathlib.Path(sys.argv[1])
# Netty 的 <parent> 顺序是 artifactId/groupId/version（Maven Central 实产），
# 旧正则假定 groupId 在前，导致 netty-parent-4.2.16.Final.pom 未被补齐。
BLOCK = re.compile(r"<parent[^>]*>(.*?)</parent>", re.S | re.I)
def tag(block, name):
    m = re.search(rf"<{name}>([^<]+)</{name}>", block, re.S | re.I)
    return m.group(1).strip() if m else None
for depth in range(5):
    seen = set()
    for pom in list(repo.rglob("*.pom")):
        try: text = pom.read_text(encoding="utf-8")
        except Exception: continue
        m = BLOCK.search(text)
        if not m: continue
        g, a, v = tag(m.group(1), "groupId"), tag(m.group(1), "artifactId"), tag(m.group(1), "version")
        if not all((g, a, v)) or "${" in v: continue
        rel = f"{g.replace('.', '/')}/{a}/{v}/{a}-{v}.pom"
        dest = repo / rel
        if dest.exists() and dest.stat().st_size > 0: continue
        if rel in seen: continue
        seen.add(rel)
        print(rel)
    if not seen: break
PY
parent_fail=0
while IFS= read -r rel; do
  [ -n "$rel" ] || continue
  dest="$REPO_DIR/$rel"
  mkdir -p "$(dirname "$dest")"
  if fetch "$CENTRAL/$rel" "$dest"; then
    echo "[SCRIPT] 父 POM 补齐: $rel"
  else
    echo "::error::父 POM 补齐失败: $rel"
    parent_fail=$((parent_fail+1))
  fi
done < parent-poms.tsv
rm -f parent-poms.tsv
if [ "$parent_fail" -ne 0 ]; then
  echo "::error::warm-deps 父 POM 补齐不完整（fail=$parent_fail）"
  exit 1
fi
echo "[SCRIPT] 父 POM 补齐完成"

echo "[SCRIPT] warm-deps summary: ok=$ok fail=$fail repo=$REPO_DIR"
# 硬门禁：预热不完整必须让 probe 失败，而不是让 10 个下游 job 各自去撞 429。
# 下游全部 needs probe，probe 失败即整条链跳过，避免对已限流主机再放大 10 倍请求。
if [ "$fail" -ne 0 ]; then
  echo "::error::warm-deps 不完整（fail=$fail），终止分发；请重跑 probe 而非让下游各自兜底"
  exit 1
fi
exit 0
