#!/usr/bin/env bash
# 社区引用自检：出处/许可证/落地/接线/零死代码/纯 JDK/语法 七项硬校验。
# 原则：登记表只登记真实落地的引用；community 层每个类、每个公共方法都必须有消费点。
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
COM="$ROOT/src/main/java/adris/altoclef/multiversion/community"
ACQ="$ROOT/src/main/java/adris/altoclef/multiversion/acquire"
FAIL=0
PASSED=0
ok(){ echo "[OK]   $1"; PASSED=$((PASSED+1)); }
err(){ echo "::error:: $1"; echo "[FAIL] $1"; FAIL=$((FAIL+1)); }
has(){ grep -qF "$2" "$1" || err "缺 $2 : $(basename "$1")"; }
exists(){ [ -f "$1" ] || err "缺文件 $1"; }

COMPONENTS="SccSolver CostLedger RecipeTreePolicy StockPruner SourcePriority ProvenanceBitmap CommunityReferences"

# ---- 1 登记表与引用规模
REFS="$COM/CommunityReferences.java"
exists "$REFS"
N=$(grep -c '^        add("' "$REFS")
echo "[verify-community] 登记引用数=$N"
[ "$N" -ge 13 ] || err "落地引用不足 13 条（当前 $N）"
for c in COMPATIBLE WEAK_COPYLEFT STRONG_COPYLEFT UNVERIFIED; do
  grep -q "LicenseClass.$c" "$REFS" || err "缺许可证分组 $c"
done
for s in "count()" "byClass(" "diagnose()"; do has "$REFS" "$s"; done
ok "登记表与引用规模断言完成"

# ---- 2 逐条出处/字段完整性
python3 - "$REFS" <<'PY' || FAIL=1
import re, sys
s = open(sys.argv[1], encoding='utf-8').read()
body = s.split('static {', 1)[1].split('    private CommunityReferences()', 1)[0]
blocks = re.split(r'\n\s*add\(', body)[1:]
print("[verify-community] 解析 add 块=%d" % len(blocks))
bad = []
for b in blocks:
    if 'https://' not in b and 'whitepaper' not in b and 'ARCHITECTURE' not in b:
        bad.append(('无出处', b[:60]))
    if '""' in b: bad.append(('存在空字段', b[:60]))
    if 'LicenseClass.' not in b: bad.append(('缺许可证分组', b[:60]))
    if b.count('"') < 8: bad.append(('字段不全', b[:60]))
for why, sample in bad: print("::error:: " + why + " : " + sample)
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
        print("::error:: copyleft 项未声明独立重写: " + b[:70]); sys.exit(1)
print("[verify-community] copyleft 项=%d 全部声明独立重写" % copyleft)
if copyleft < 4: sys.exit(1)
PY
ok "许可证纪律断言完成"

# ---- 4 落地组件集合封闭 + 零展示壳 + 零自建扫描器
for c in $COMPONENTS; do exists "$COM/$c.java"; done
ALLOWED=$(echo "$COMPONENTS" | tr ' ' '\n' | sed 's/$/.java/' | sort)
ACTUAL=$(find "$COM" -name '*.java' -printf '%f\n' | sort)
[ "$ALLOWED" = "$ACTUAL" ] || err "community 层出现计划外的类（实际: $(echo "$ACTUAL" | tr '\n' ' ')）"
if grep -rqE 'class .*(WorldScanner|ChunkScanPlan|ChunkSearcher|Shape|Wire)' "$COM" --include=*.java; then
  err "community 层出现自建扫描器或诊断展示壳"
else ok "无展示壳/重复扫描器"; fi
if grep -rnE '^[[:space:]]*import[[:space:]]+(net\.minecraft\.|baritone\.)' "$COM" --include=*.java >/dev/null 2>&1; then
  err "community 层出现 MC/Baritone 编译期 import"
else ok "community 层纯 JDK"; fi
ok "落地组件封闭与零 MC 依赖断言完成"

# ---- 5 真实接线
has "$ACQ/RecipeGraph.java" "new SccSolver("
has "$ACQ/RecipeGraph.java" "CostLedger.settle"
has "$ACQ/RecipeGraph.java" "RecipeTreePolicy.decide"
has "$ACQ/RecipeGraph.java" "StockPruner.prune"
has "$ACQ/RecipeGraph.java" "CommunityReferences.count()"
has "$ACQ/SourceResolver.java" "SourcePriority.penalty"
has "$ACQ/StructureProvenanceGuard.java" "bitmap.check("
has "$ACQ/AcquisitionPlanner.java" "CommunityReferences.diagnose()"
has "$ACQ/AcquisitionPlanner.java" "Baritone IWorldScanner/CachedWorld/MineProcess"
ok "接线断言完成"

# ---- 6 零死代码：每个 public static 方法/常量必须有消费点
python3 - "$ROOT" <<'PY' || FAIL=1
import re, sys, pathlib
root = pathlib.Path(sys.argv[1])
com = root/'src/main/java/adris/altoclef/multiversion/community'
src = root/'src'
comfiles = list(com.glob('*.java'))
others = [p for p in src.rglob('*.java') if p not in comfiles]
alltext = [(str(p), p.read_text(encoding='utf-8')) for p in others]
dead = []
for f in comfiles:
    body = f.read_text(encoding='utf-8')
    cls = f.stem
    members = set(re.findall(r'public static (?:final )?[\w<>, ?\[\]]+ (\w+)\s*\(', body))
    members |= set(re.findall(r'public static final [\w<>, ?\[\]]+ (\w+)\s*=', body))
    for m in sorted(members):
        # 类限定外部调用
        ext = any(re.search(r'\b'+re.escape(cls)+r'\.'+re.escape(m)+r'\b', t) for _,t in alltext)
        # 类内自调用（排除声明行本身）
        decl = re.search(r'public static[^\n]*\b'+re.escape(m)+r'\b', body)
        rest = body.replace(decl.group(0),'') if decl else body
        internal = re.search(r'\b'+re.escape(m)+r'\s*\(', rest) or re.search(r'\b'+re.escape(m)+r'\b', rest)
        if not ext and not internal:
            dead.append(cls+'.'+m)
print("[verify-community] 公共成员=%d 死成员=%d" % (
    sum(len(set(re.findall(r'public static (?:final )?[\w<>, ?\[\]]+ (\w+)\s*\(', f.read_text(encoding='utf-8')))
        | set(re.findall(r'public static final [\w<>, ?\[\]]+ (\w+)\s*=', f.read_text(encoding='utf-8')))) for f in comfiles),
    len(dead)))
for d in dead: print("::error:: 死成员（无消费点）: " + d)
if dead: sys.exit(1)
PY
ok "零死成员断言完成"

# ---- 7 语法层（编译器前端解析，classpath 缺失导致的缺符号不算错）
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
