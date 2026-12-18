#!/usr/bin/env bash
# tools/verify-probes.sh —— 壳探测层纯 JDK 自测的驱动（编译阶段调用）。
#
# 默认 --check 只做静态结构检查，不编译、不起 Gradle（与"写够代码再编译"的口径一致）；
# --run 才用 javac 编译 universal/src/main/java/.../probe 与 ProbeSelfTest 并跑断言。
#
# 用法：bash tools/verify-probes.sh [--root <repo>] [--run] [--out <dir>]
# 退出码：0 通过；1 失败；2 参数/环境错误。

set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RUN=0
OUT=""
while [ $# -gt 0 ]; do
  case "$1" in
    --root) ROOT="$2"; shift 2;;
    --run) RUN=1; shift;;
    --out) OUT="$2"; shift 2;;
    -h|--help) sed -n '2,10p' "${BASH_SOURCE[0]}"; exit 0;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
[ -d "$ROOT" ] || { echo "::error::--root 不存在: $ROOT" >&2; exit 2; }

PROBE="$ROOT/universal/src/main/java/adris/altoclef/universal/probe"
TEST="$ROOT/universal/src/test/java/adris/altoclef/universal/ProbeSelfTest.java"
FAIL=0
err() { FAIL=1; echo "::error::[verify-probes] $*" >&2; }
ok() { echo "[OK]   $*"; }

for f in ReflectNames RegistryProbe RecipeProbe TagProbe; do
  [ -f "$PROBE/$f.java" ] || err "缺探测类 $f.java"; done
[ -f "$TEST" ] || err "缺 ProbeSelfTest.java"
grep -qF 'public static void main' "$TEST" || err "ProbeSelfTest 缺 main 入口"
grep -qF 'System.exit(1)' "$TEST" || err "ProbeSelfTest 失败未以非 0 退出"
grep -qF 'assert' "$TEST" 2>/dev/null && err "ProbeSelfTest 不应依赖 -ea 的 assert 关键字" || true
if grep -rnE '^[[:space:]]*import[[:space:]]+(net\.minecraft\.|net\.fabricmc\.|baritone\.)' \
    "$PROBE" "$TEST" --include=*.java >/dev/null 2>&1; then
  err "探测层/自测出现 MC/Fabric/Baritone 编译期 import"
fi
[ "$FAIL" -eq 0 ] && ok "静态结构检查通过（探测层零 MC 依赖、自测入口齐备）"

if [ "$RUN" -eq 1 ]; then
  command -v javac >/dev/null || { err "缺 javac"; echo "RESULT: FAIL"; exit 1; }
  OUT="${OUT:-$ROOT/build/probe-test}"
  mkdir -p "$OUT"
  mapfile -t SRCS < <(find "$PROBE" -name '*.java' | sort)
  if ! javac -encoding UTF-8 -d "$OUT" "${SRCS[@]}" "$TEST"; then
    err "javac 编译探测层/自测失败"
    echo "RESULT: FAIL"; exit 1
  fi
  ok "javac 编译通过（$(( ${#SRCS[@]} + 1 )) 个源文件）"
  if java -cp "$OUT" adris.altoclef.universal.ProbeSelfTest; then
    ok "ProbeSelfTest 全部断言通过"
  else
    err "ProbeSelfTest 断言失败"
  fi
fi

if [ "$FAIL" -ne 0 ]; then echo "RESULT: FAIL"; exit 1; fi
echo "RESULT: PASS$([ "$RUN" -eq 1 ] && echo '（含运行期断言）' || echo '（仅静态检查，未编译）')"
exit 0
