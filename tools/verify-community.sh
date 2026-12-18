#!/usr/bin/env bash
# 社区引用整合自检：出处/许可证/落地类/接线/纯 JDK 五项硬校验。
# 目的：确保"引用大量社区已有成果"是可核对的事实，而不是一句口号或一堆孤儿类。
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
COM="$ROOT/src/main/java/adris/altoclef/multiversion/community"
ACQ="$ROOT/src/main/java/adris/altoclef/multiversion/acquire"
SRV="$ROOT/src/main/java/adris/altoclef/multiversion/serverdata"
FAIL=0
PASSED=0
ok(){ echo "[OK]   $1"; PASSED=$((PASSED+1)); }
err(){ echo "::error:: $1"; echo "[FAIL] $1"; FAIL=$((FAIL+1)); }
has(){ grep -qF "$2" "$1" || err "缺 $2 : $(basename "$1")"; }
exists(){ [ -f "$1" ] || err "缺文件 $1"; }

# ---- 1 登记表与引用规模
REFS="$COM/CommunityReferences.java"
exists "$REFS"
N=$(grep -c '^        add("' "$REFS")
echo "[verify-community] 登记引用数=$N"
[ "$N" -ge 20 ] || err "社区引用不足 20 条（当前 $N）"
for c in COMPATIBLE WEAK_COPYLEFT STRONG_COPYLEFT UNVERIFIED; do
  grep -q "LicenseClass.$c" "$REFS" || err "缺许可证分组 $c"
done
for s in "all()" "byClass(" "diagnose()" "declaresIndependentRewrite("; do
  has "$REFS" "$s"
done
ok "登记表与引用规模断言完成"

# ---- 2 每条引用必须写清出处、许可证、采用/不采用、落地类
# 结构检查：每个 add(...) 块内应有 https 或明确的文档名，且 rejected 不为空
python3 - "$REFS" <<'PY' || FAIL=1
import re, sys
s = open(sys.argv[1], encoding='utf-8').read()
body = s.split('static {', 1)[1].split('    private CommunityReferences()', 1)[0]
blocks = re.split(r'\n\s*add\(', body)[1:]
print("[verify-community] 解析 add 块=%d" % len(blocks))
bad = []
for b in blocks:
    if 'https://' not in b and 'whitepaper' not in b and 'ARCHITECTURE' not in b and 'Pathing features' not in b:
        bad.append(('无出处', b[:60]))
    if '""' in b:
        bad.append(('存在空字段', b[:60]))
    if 'LicenseClass.' not in b:
        bad.append(('缺许可证分组', b[:60]))
    if b.count('"') < 8:
        bad.append(('字段不全', b[:60]))
for why, sample in bad:
    print("::error:: " + why + " : " + sample)
if bad: sys.exit(1)
PY
ok "逐条出处/字段完整性断言完成"

# ---- 3 许可证纪律：copyleft 项必须声明独立重写
python3 - "$REFS" <<'PY' || FAIL=1
import re, sys
s = open(sys.argv[1], encoding='utf-8').read()
body = s.split('static {', 1)[1].split('    private CommunityReferences()', 1)[0]
blocks = re.split(r'\n\s*add\(', body)[1:]
copyleft = 0
for b in blocks:
    if 'LicenseClass.WEAK_COPYLEFT' not in b and 'LicenseClass.STRONG_COPYLEFT' not in b:
        continue
    copyleft += 1
    if not any(k in b for k in ('不复制', '任何源码复制', '仅作外部构建工具', '不纳入交付 jar')):
        print("::error:: copyleft 项未声明独立重写: " + b[:70])
        sys.exit(1)
print("[verify-community] copyleft 项=%d 全部声明独立重写" % copyleft)
if copyleft < 6: sys.exit(1)
PY
ok "许可证纪律断言完成"

# ---- 4 落地组件存在且纯 JDK
for c in SccSolver CostLedger RecipeTreePolicy StockPruner SourcePriority \
         ProvenanceBitmap ServuxWire SearchApiShape LootTableShape CommandShape; do
  exists "$COM/$c.java"
done
# 世界扫描由既有 Baritone 依赖提供：不得在本仓再写第二套扫描规划/扫描器
[ ! -f "$COM/ChunkScanPlan.java" ] || err "出现重复的世界扫描规划类（Baritone 已有）"
if grep -rqE 'class .*(WorldScanner|ChunkScanPlan|ChunkSearcher)' "$COM" --include=*.java; then
  err "community 层出现自建扫描器（应直接复用 Baritone）"
else ok "世界扫描无重复实现（复用既有 Baritone 依赖）"; fi
if grep -rnE '^[[:space:]]*import[[:space:]]+(net\.minecraft\.|baritone\.)' "$COM" --include=*.java >/dev/null 2>&1; then
  err "community 层出现 MC/Baritone 编译期 import"
else ok "community 层纯 JDK"; fi
ok "落地组件与零 MC 依赖断言完成"

# ---- 5 真实接线（不是孤儿代码）
has "$ACQ/RecipeGraph.java" "new SccSolver("
has "$ACQ/RecipeGraph.java" "CostLedger.settle"
has "$ACQ/RecipeGraph.java" "RecipeTreePolicy.decide"
has "$ACQ/RecipeGraph.java" "StockPruner.prune"
has "$ACQ/SourceResolver.java" "SourcePriority.penalty"
has "$ACQ/StructureProvenanceGuard.java" "bitmap.check("
has "$ACQ/StructureProvenanceGuard.java" "ServuxWire.diagnose"
has "$ACQ/AcquisitionPlanner.java" "CommunityReferences.diagnose()"
has "$ACQ/AcquisitionPlanner.java" "SearchApiShape.diagnose()"
has "$ACQ/AcquisitionPlanner.java" "LootTableShape.diagnose()"
has "$ACQ/AcquisitionPlanner.java" "CommandShape.diagnose()"
has "$ACQ/AcquisitionPlanner.java" "Baritone IWorldScanner/CachedWorld/MineProcess"
has "$ACQ/ClientRecipeIndex.java" "PRODUCTION_TYPES"
has "$ACQ/ClientRecipeIndex.java" "CommunityReferences.count()"
ok "接线断言完成"

# ---- 6 语法层（编译器前端解析，classpath 缺失导致的缺符号不算错）
FILES=$(find "$COM" -name '*.java' | sort | tr '\n' ' ')
OUT=/tmp/community-syntax-check
mkdir -p "$OUT"
java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -d "$OUT" $FILES > "$OUT/log.txt" 2>&1
SYNTAX=$(grep -Ec 'expected|illegal start|reached end|not a statement|unclosed|class, interface|invalid method' "$OUT/log.txt" || true)
OTHER=$(grep 'error:' "$OUT/log.txt" | grep -vcE 'package .* does not exist|cannot find symbol|symbol:|location:' || true)
echo "[verify-community] 语法类错误=$SYNTAX 非缺符号错误=$OTHER"
[ "$SYNTAX" -eq 0 ] || err "community 层存在语法错误"
[ "$OTHER" -eq 0 ] || err "community 层存在非缺符号错误"
ok "语法解析断言完成"

echo "RESULT: $([ "$FAIL" -eq 0 ] && echo "PASS（$PASSED 项）" || echo "FAIL（$FAIL 项）")（运行行为仍待实机验证）"
exit "$FAIL"
