#!/usr/bin/env bash
# .github/scripts/collect-jar.sh —— 收集单节点最终 mod jar，改名 altoclef-<mc>-<ver>.jar 并断言 class major
set -euo pipefail
mc=""; ver=""; out="out"; non_remap=0
while [ $# -gt 0 ]; do
  case "$1" in
    --mc) mc="$2"; shift 2;; --version) ver="$2"; shift 2;; --out) out="$2"; shift 2;;
    --non-remap) non_remap=1; shift;; *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
[ -n "$mc" ] || { echo "--mc required" >&2; exit 2; }
libdir="versions/$mc/build/libs"
[ -d "$libdir" ] || { echo "no libs dir: $libdir" >&2; exit 1; }
if [ -z "$ver" ]; then ver="$(grep -E '^mod_version=' gradle.properties | cut -d= -f2 | tr -d '\r')"; fi
# 精确名优先：不依赖 "-all.jar" 之类的 shadow 约定（命名漂移会误伤最终 jar）。
preferred="$libdir/altoclef-${mc}-${ver}.jar"
if [ -f "$preferred" ]; then
  candidates=("$preferred")
else
  # 兜底白名单：只认 altoclef-<mc>-*.jar，排除 sources/dev/downgraded/transformed/javadoc/shadow
  mapfile -t candidates < <(find "$libdir" -maxdepth 1 -type f -name "altoclef-${mc}-*.jar" \
    ! -name '*sources*' ! -name '*dev*' ! -name '*downgraded*' \
    ! -name '*transformed*' ! -name '*javadoc*' ! -name '*-shadow.jar' | sort)
fi
[ "${#candidates[@]}" -eq 1 ] || { echo "expected 1 final jar, got ${#candidates[@]}: ${candidates[*]:-none}" >&2; exit 1; }
src="${candidates[0]}"
echo "source jar: $src"
if [ "$non_remap" -eq 1 ]; then
  # 26.x：产物来自 :<mc>:jar（非 remap loom 无 remapJar），不得是 remap/intermediary 产物
  unzip -l "$src" | grep -q 'fabric.mod.json' || { echo "not a mod jar" >&2; exit 1; }
  unzip -l "$src" | grep -qE 'net/minecraft/class_|net/minecraft/(server|world)/class_' && {
    echo "::error::modern jar 含 intermediary 名" >&2; exit 1; } || true
fi
mkdir -p "$out"
dst="$out/altoclef-${mc}-${ver}.jar"
cp "$src" "$dst"
unzip -tq "$dst" >/dev/null
unzip -p "$dst" fabric.mod.json | grep -q "$mc" || echo "::warning::fabric.mod.json 未显式含 $mc，人工复核" >&2
# class major：必须取本模组自己的类；jar 内含 Jackson 等 multi-release 依赖
# （META-INF/versions/11/... major 55），取"任意 .class"会误判（Runner 实证 1.21.3/4/5/8）。
cls="$(unzip -Z1 "$dst" | grep -m1 '^adris/altoclef/.*\.class$')"
[ -n "$cls" ] || { echo "::error::jar 内无 adris/altoclef 业务类，无法校验 class major" >&2; exit 1; }
major="$(unzip -p "$dst" "$cls" | od -An -tu1 -j6 -N2 | awk '{print $1*256+$2}')"
expect=65; [ "$non_remap" -eq 1 ] && expect=69
[ "$major" = "$expect" ] || { echo "::error::class major $major != $expect ($cls)" >&2; exit 1; }
sha256sum "$dst" | tee "$dst.sha256"
echo "collected: $dst (class major $major, expected $expect)"
