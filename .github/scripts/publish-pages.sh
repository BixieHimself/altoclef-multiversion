#!/usr/bin/env bash
# .github/scripts/publish-pages.sh —— 幂等发布到 gh-pages 的 maven/ 子目录
# 规则：同名文件字节相同 → no-op；字节不同 → 拒绝覆盖（exit 3），必须换不可变版本串；并发冲突 retry 3 次。
set -euo pipefail
src="repo"; branch="gh-pages"; target="maven"; retries=3
while [ $# -gt 0 ]; do
  case "$1" in
    --src) src="$2"; shift 2;; --branch) branch="$2"; shift 2;; --target) target="$2"; shift 2;;
    --retries) retries="$2"; shift 2;; *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
command -v gh >/dev/null || { echo "gh CLI required" >&2; exit 2; }
work="$(mktemp -d)"; trap 'rm -rf "$work"' EXIT
for attempt in $(seq 1 "$retries"); do
  rm -rf "$work/checkout"; mkdir -p "$work/checkout"
  if ! gh repo clone "$(gh repo view --json nameWithOwner -q .nameWithOwner)" "$work/checkout" \
        -- --branch "$branch" --depth 1 2>"$work/clone.err"; then
    # 分支尚不存在：从空树初始化
    mkdir -p "$work/checkout"; git -C "$work/checkout" init -q -b "$branch"
    echo "branch $branch not found, initializing empty tree"
  fi
  mkdir -p "$work/checkout/$target"
  conflict=0
  while IFS= read -r -d '' f; do
    rel="${f#$src/}"; dst="$work/checkout/$target/$rel"
    if [ -e "$dst" ]; then
      if cmp -s "$f" "$dst"; then echo "no-op (identical): $rel"; continue; fi
      case "$rel" in
        maven-metadata.xml|*/maven-metadata.xml|SHA256SUMS|*/SHA256SUMS)
          echo "::warning::mutable metadata $rel differs; regenerating from merged tree" >&2; rm -f "$dst";;
        *)
          echo "::error::immutable file $rel already exists with different bytes — 拒绝覆盖，请换版本串" >&2
          conflict=1;;
      esac
      continue
    fi
    mkdir -p "$(dirname "$dst")"; cp "$f" "$dst"; echo "add: $rel"
  done < <(find "$src" -type f -print0)
  [ "$conflict" -eq 0 ] || exit 3
  # 合并后重算根 SHA256SUMS 与根 metadata（只含实际存在的版本）
  ( cd "$work/checkout/$target" && find . -type f ! -name 'SHA256SUMS' -print0 | sort -z | xargs -0 sha256sum > SHA256SUMS )
  python3 - "$work/checkout/$target" <<'PY' || exit 3
import os,sys,re
root=sys.argv[1]; base=os.path.join(root,"cabaletta","baritone-unoptimized-fabric")
if not os.path.isdir(base): raise SystemExit
vers=sorted((d for d in os.listdir(base) if os.path.isdir(os.path.join(base,d))
             and any(f.endswith(".pom") for f in os.listdir(os.path.join(base,d)))),
            key=lambda v: tuple(int(x) if x.isdigit() else x for x in re.split(r'[.\-+]',v)))
if not vers: raise SystemExit("no versions")
meta=f'''<?xml version="1.0" encoding="UTF-8"?>
<metadata>
  <groupId>cabaletta</groupId>
  <artifactId>baritone-unoptimized-fabric</artifactId>
  <versioning>
    <latest>{vers[-1]}</latest>
    <release>{vers[-1]}</release>
    <versions>
{chr(10).join(f"    <version>{v}</version>" for v in vers)}
    </versions>
    <lastUpdated>X</lastUpdated>
  </versioning>
</metadata>
'''
import datetime
meta=meta.replace("X",datetime.datetime.now(datetime.timezone.utc).strftime("%Y%m%d%H%M%S"))
open(os.path.join(base,"maven-metadata.xml"),"w").write(meta)
print("root metadata versions:",vers)
PY
  git -C "$work/checkout" add -A
  if git -C "$work/checkout" diff --cached --quiet; then echo "nothing to publish"; exit 0; fi
  git -C "$work/checkout" -c user.name="ci[bot]" -c user.email="ci@users.noreply.github.com" \
      commit -q -m "ci: publish self-built baritone to $target/ (run ${GITHUB_RUN_ID:-local})"
  if git -C "$work/checkout" push origin "HEAD:$branch" 2>"$work/push.err"; then
    echo "published to $branch/$target/"
    exit 0
  fi
  echo "push conflict (attempt $attempt/$retries): $(tail -1 "$work/push.err")" >&2
  sleep $((attempt * 5))
done
echo "::error::publish failed after $retries retries" >&2
exit 4
