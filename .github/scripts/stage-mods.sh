#!/usr/bin/env bash
# .github/scripts/stage-mods.sh —— 把构建产物中的 altoclef-<mc>-*.jar 幂等 stage 到 run/mods
#
# 用法: bash .github/scripts/stage-mods.sh --mc 1.21.4 --dist dist --out run/mods
#
# 契约：
#   * 白名单只认 altoclef-<mc>-*.jar（--dist 递归查找），排除 sources/javadoc/dev-shadow/
#     downgraded/transformed/原 jar；必须恰好命中 1 个，否则失败（避免把 dev 产物当发行版跑）。
#   * 幂等：目标目录已存在时先清掉本 MC 的旧 altoclef-<mc>-*.jar 与清单再写入，重复执行结果一致。
#   * 校验：源文件非空、目标非空、unzip -tq 通过（有 unzip 时）。
#   * 输出：阶段清单 manifest.txt（文件名 + 字节数）与 <jar>.sha256，并打印到 stdout。
#   * Baritone 不单独 stage：build.gradle 用 include(baritoneNotation) 把它原字节嵌进主 jar 的
#     META-INF/jars/，run/mods 里只能有主 jar，重复放 baritone-unoptimized-fabric-*.jar 会双加载。

set -euo pipefail

mc=""; dist=""; out="run/mods"
while [ $# -gt 0 ]; do
  case "$1" in
    --mc)   mc="${2:-}"; shift 2;;
    --dist) dist="${2:-}"; shift 2;;
    --out)  out="${2:-}"; shift 2;;
    -h|--help) sed -n '2,12p' "$0"; exit 0;;
    *) echo "stage-mods.sh: 未知参数: $1" >&2; exit 2;;
  esac
done

[ -n "$mc" ]   || { echo "stage-mods.sh: 缺 --mc" >&2; exit 2; }
[ -n "$dist" ] || { echo "stage-mods.sh: 缺 --dist" >&2; exit 2; }
[ -d "$dist" ] || { echo "stage-mods.sh: --dist 不是目录: $dist" >&2; exit 1; }
case "$mc" in
  *[!0-9A-Za-z.]*) echo "stage-mods.sh: --mc 含非法字符: $mc" >&2; exit 2;;
esac

# 白名单 + 排除集，与 collect-jar.sh 保持同一口径
mapfile -t candidates < <(
  find "$dist" -type f -name "altoclef-${mc}-*.jar" \
    ! -name '*sources*' ! -name '*javadoc*' ! -name '*dev*' \
    ! -name '*downgraded*' ! -name '*transformed*' \
    -print | sort
)

if [ "${#candidates[@]}" -eq 0 ]; then
  echo "stage-mods.sh: 在 $dist 下未找到 altoclef-${mc}-*.jar（构建产物缺失或 MC 不匹配）" >&2
  find "$dist" -type f -name '*.jar' -printf '  可见候选: %p\n' >&2 || true
  exit 1
fi
if [ "${#candidates[@]}" -gt 1 ]; then
  echo "stage-mods.sh: 命中多个发行版 jar，拒绝猜测：" >&2
  printf '  %s\n' "${candidates[@]}" >&2
  exit 1
fi

src="${candidates[0]}"
[ -f "$src" ] && [ -s "$src" ] || { echo "stage-mods.sh: 源 jar 不存在或为空: $src" >&2; exit 1; }
if command -v unzip >/dev/null 2>&1; then
  unzip -tq "$src" >/dev/null || { echo "stage-mods.sh: jar 损坏（unzip -t 失败）: $src" >&2; exit 1; }
fi

# 幂等：建目录并清理本 MC 的旧产物（不动其他 MC 的 jar，支持共用 run/mods）
mkdir -p "$out"
find "$out" -maxdepth 1 -type f -name "altoclef-${mc}-*.jar" -delete
find "$out" -maxdepth 1 -type f -name "altoclef-${mc}-*.jar.sha256" -delete
rm -f "$out/manifest-${mc}.txt"

dst="$out/$(basename "$src")"
cp "$src" "$dst"
[ -s "$dst" ] || { echo "stage-mods.sh: stage 后目标为空: $dst" >&2; exit 1; }

sha256sum "$dst" > "${dst}.sha256"
bytes="$(wc -c < "$dst" | tr -d ' ')"
{
  echo "# mc=${mc} staged_at=$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  echo "$(basename "$dst")	${bytes}	$(awk '{print $1}' "${dst}.sha256")"
} > "$out/manifest-${mc}.txt"

echo "staged: $dst (${bytes} bytes)"
cat "${dst}.sha256"
cat "$out/manifest-${mc}.txt"
echo "run/mods 内容（应仅含本 MC 主 jar + 校验文件）:"
find "$out" -maxdepth 1 -type f -printf '  %f\n' | sort
