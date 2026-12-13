#!/usr/bin/env bash
# .github/scripts/pack-maven.sh —— 把自建 baritone jar 打成标准 maven 布局（.pom + 每版本与根 maven-metadata.xml + SHA256SUMS + BUILD-info.json）
set -euo pipefail
mc=""; src="staging"; repo="repo"; group="cabaletta"; artifact="baritone-unoptimized-fabric"
while [ $# -gt 0 ]; do
  case "$1" in
    --mc) mc="$2"; shift 2;; --src) src="$2"; shift 2;; --repo) repo="$2"; shift 2;;
    --group) group="$2"; shift 2;; --artifact) artifact="$2"; shift 2;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
[ -n "$mc" ] || { echo "--mc required" >&2; exit 2; }
jar="$(find "$src" -maxdepth 1 -type f -name "${artifact}-*.jar" | head -1)"
[ -n "$jar" ] || { echo "no jar in $src" >&2; exit 1; }
# 硬约束：坐标为 cabaletta:baritone-unoptimized-fabric:<mc>。
# 自建 jar 原名带 Baritone 版本号（1.13.1+ac1 等），只是产物文件名，不能当 Maven 版本目录。
base="${artifact}-${mc}"; ver="${mc}"
gpath="${group//.//}"; vdir="$repo/$gpath/$artifact/$ver"
mkdir -p "$vdir"
cp "$jar" "$vdir/$base.jar"
[ -f "$src/BUILD-info.json" ] && cp "$src/BUILD-info.json" "$vdir/BUILD-info.json"
STAMP="$(date -u +%Y%m%d%H%M%S)"

cat > "$vdir/$base.pom" <<POM
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>$group</groupId>
  <artifactId>$artifact</artifactId>
  <version>$ver</version>
  <packaging>jar</packaging>
  <name>Baritone unoptimized fabric for Minecraft $mc (AltoClef self-build)</name>
  <description>Self-built from locked upstream commit; ProGuard disabled; see BUILD-info.json</description>
</project>
POM

cat > "$vdir/maven-metadata.xml" <<META
<?xml version="1.0" encoding="UTF-8"?>
<metadata>
  <groupId>$group</groupId>
  <artifactId>$artifact</artifactId>
  <versioning>
    <latest>$ver</latest>
    <release>$ver</release>
    <versions><version>$ver</version></versions>
    <lastUpdated>$STAMP</lastUpdated>
  </versioning>
</metadata>
META

# 根 metadata：汇总所有已打包版本（多次 leg 合并到同一 repo 时保持幂等）
python3 - "$repo/$gpath/$artifact" "$group" "$artifact" "$STAMP" <<'PY'
import os,sys,re
root,group,artifact,stamp=sys.argv[1:5]
vers=sorted({d for d in os.listdir(root) if os.path.isdir(os.path.join(root,d))
             and any(f.endswith(".pom") for f in os.listdir(os.path.join(root,d)))})
if not vers: sys.exit("no version dirs")
def key(v):
    return tuple(int(x) if x.isdigit() else x for x in re.split(r'[.\-+]',v))
vers.sort(key=key)
body=f'''<?xml version="1.0" encoding="UTF-8"?>
<metadata>
  <groupId>{group}</groupId>
  <artifactId>{artifact}</artifactId>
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
open(os.path.join(root,"maven-metadata.xml"),"w",encoding="utf-8").write(body)
print("versions:",vers)
PY

# SHA256SUMS：仓库根汇总（相对路径），每版本目录也放一份
( cd "$repo" && find . -type f ! -name 'SHA256SUMS' -print0 | sort -z | xargs -0 sha256sum > SHA256SUMS )
( cd "$vdir" && sha256sum "$base.jar" "$base.pom" > SHA256SUMS )
echo "maven layout ready at $repo (coordinate $group:$artifact:$ver)"
