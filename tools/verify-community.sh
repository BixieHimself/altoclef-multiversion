#!/usr/bin/env bash
# 社区引用自检：出处/许可证/落地/接线/零死代码/纯 JDK/语法/运行行为 八项硬校验。
# 原则：登记表只登记真实落地的引用；community 层每个 public static 成员都必须有消费点；
# 纯 JDK 层必须能编译并实跑（防止"静态断言全过、一跑就抛异常"）。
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

COMPONENTS="SccSolver CostLedger RecipeTreePolicy StockPruner SourcePriority CommunityReferences"
REFS="$COM/CommunityReferences.java"

# ---- 1 登记表与引用规模
exists "$REFS"
N=$(grep -c '^        add("' "$REFS")
echo "[verify-community] 登记引用数=$N"
[ "$N" -ge 12 ] || err "落地引用不足 12 条（当前 $N）"
for c in COMPATIBLE WEAK_COPYLEFT STRONG_COPYLEFT UNVERIFIED; do
  grep -q "LicenseClass.$c" "$REFS" || err "缺许可证分组 $c"
done
for s in "byClass(" "diagnose()"; do has "$REFS" "$s"; done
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

# ---- 4 落地组件集合封闭 + 零展示壳 + 零自建扫描器 + 纯 JDK
for c in $COMPONENTS; do exists "$COM/$c.java"; done
ALLOWED=$(echo "$COMPONENTS" | tr ' ' '\n' | sed 's/$/.java/' | sort)
ACTUAL=$(find "$COM" -name '*.java' -printf '%f\n' | sort)
[ "$ALLOWED" = "$ACTUAL" ] || err "community 层出现计划外的类（实际: $(echo "$ACTUAL" | tr '\n' ' ')）"
if grep -rqE 'class .*(WorldScanner|ChunkScanPlan|ChunkSearcher|Shape|Wire|Bitmap)' "$COM" --include=*.java; then
  err "community 层出现自建扫描器/展示壳/无数据源位图"
else ok "无展示壳/重复扫描器/死位图"; fi
if grep -rnE '^[[:space:]]*import[[:space:]]+(net\.minecraft\.|baritone\.)' "$COM" --include=*.java >/dev/null 2>&1; then
  err "community 层出现 MC/Baritone 编译期 import"
else ok "community 层纯 JDK"; fi
ok "落地组件封闭与零 MC 依赖断言完成"

# ---- 5 真实接线（含两处排序口径统一、库存剪枝的真实 have 来源）
has "$ACQ/RecipeGraph.java" "new SccSolver("
has "$ACQ/RecipeGraph.java" "CostLedger.settle"
has "$ACQ/RecipeGraph.java" "RecipeTreePolicy.decide"
has "$ACQ/RecipeGraph.java" "ledger.craftTimes"
has "$ACQ/SourceResolver.java" "SourcePriority.penalty"
has "$ACQ/SourceResolver.java" "public void sortSources("
has "$ACQ/AcquisitionPlanner.java" "resolver.sortSources(sources)"
has "$ACQ/AcquisitionPlanner.java" "resolver.knownIds()"
has "$ACQ/AcquisitionPlanner.java" "RecipeGraph.leafIds(skeleton)"
has "$ACQ/AcquisitionPlanner.java" "StockPruner.prune("
has "$ACQ/AcquisitionPlanner.java" "CommunityReferences.diagnose()"
# 反例：剪枝不得再拿补全候选全集冒充库存
if grep -qF "StockPruner.prune(leafIds(root)" "$ACQ/RecipeGraph.java"; then
  err "剪枝仍错用补全候选全集作为 have"; fi
ok "接线断言完成"

# ---- 6 零死代码：每个 public static 成员必须有真实消费点（注释不算）
python3 - "$ROOT" <<'PY' || FAIL=1
import re, sys, pathlib
root = pathlib.Path(sys.argv[1])
com = root/'src/main/java/adris/altoclef/multiversion/community'
comfiles = list(com.glob('*.java'))
others = [p for p in (root/'src').rglob('*.java') if p not in comfiles]
alltext = [p.read_text(encoding='utf-8') for p in others]
def strip_comments(t):
    t = re.sub(r'/\*.*?\*/', '', t, flags=re.S)
    return '\n'.join(l for l in t.splitlines() if not l.lstrip().startswith('//') and not l.lstrip().startswith('*'))
dead, total = [], 0
for f in comfiles:
    body = f.read_text(encoding='utf-8')
    cls = f.stem
    members = set(re.findall(r'public static (?:final )?[\w<>, ?\[\]]+ (\w+)\s*\(', body))
    members |= set(re.findall(r'public static final [\w<>, ?\[\]]+ (\w+)\s*=', body))
    total += len(members)
    rest = strip_comments(body)
    for m in sorted(members):
        rest = re.sub(r'public static[^\n]*\b'+re.escape(m)+r'\b', '', rest)
    for m in sorted(members):
        ext = any(re.search(r'\b'+re.escape(cls)+r'\.'+re.escape(m)+r'\b', t) for t in alltext)
        internal = re.search(r'\b'+re.escape(m)+r'\s*\(', rest) or re.search(r'\b'+re.escape(m)+r'\b', rest)
        if not ext and not internal: dead.append(cls+'.'+m)
print("[verify-community] 公共成员=%d 死成员=%d" % (total, len(dead)))
for d in dead: print("::error:: 死成员（无消费点）: " + d)
if dead: sys.exit(1)
PY
ok "零死成员断言完成"

# ---- 7 语法层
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

# ---- 8 运行行为实跑：纯 JDK 层编译后真跑，覆盖环图/自环/剪枝/排序/策略
cat > "$OUT/CommunityProbe.java" <<'EOF'
import adris.altoclef.multiversion.community.*;
import java.util.*;
public class CommunityProbe {
  static void check(boolean c, String msg) { if (!c) throw new AssertionError(msg); }
  public static void main(String[] args) {
    // 递归配方环：SCC 求解器曾经在 computeIfAbsent 里改 memo 抛 CME
    Map<String,Set<String>> cyc = new HashMap<>();
    cyc.put("A", new LinkedHashSet<>(List.of("B")));
    cyc.put("B", new LinkedHashSet<>(List.of("A")));
    cyc.put("C", new LinkedHashSet<>(List.of("A")));
    SccSolver.Result r = new SccSolver(cyc).solve();
    check(r.cyclic.size() == 1, "环分量应为 1");
    check(r.components.size() == 2, "分量应为 2");
    check(r.memoSize >= 2, "memo 应覆盖环内节点");
    Map<String,Set<String>> self = new HashMap<>();
    self.put("X", new LinkedHashSet<>(List.of("X")));
    check(new SccSolver(self).solve().cyclic.size() == 1, "自环应判环");
    check(new SccSolver(Map.of()).solve().components.isEmpty(), "空图应为空");
    // 代价账本：整数上取整与硬上限
    check(CostLedger.multiplier(7, 3) == 3, "上取整");
    check(CostLedger.settle(7, 3, List.of("a","a","b")).craftTimes == 3, "次数一致");
    check(CostLedger.settle(7, 3, List.of("a","a","b")).slots > 0, "槽位");
    // 树策略：加工形状不跟随、crafting 优先
    check(!RecipeTreePolicy.decide("crafting", "mod:iron_ore_crushing").follow, "选矿应不跟随");
    check(RecipeTreePolicy.decide("crafting", "minecraft:stick").rank
          < RecipeTreePolicy.decide("smelting", "minecraft:iron_ingot").rank, "crafting 优先");
    // 库存剪枝：have 必须是真实小集合，不能是补全全集
    StockPruner.Pruned p = StockPruner.prune(
        Set.of("minecraft:iron_ingot", "minecraft:iron_ore", "minecraft:stick"),
        Set.of("minecraft:iron_ingot"));
    check(p.satisfied.size() == 1, "已有一个");
    check(p.needed.size() == 2, "仍需两个");
    check(p.oreTerminals.contains("minecraft:iron_ore"), "矿石终止");
    check(StockPruner.shoppingList(p).size() == 2, "购物清单");
    check(SourcePriority.penalty(SourcePriority.Stage.ALREADY_IN_INVENTORY)
          < SourcePriority.penalty(SourcePriority.Stage.STRUCTURE_BLOCK), "阶段单调");
    check(((Number) CommunityReferences.diagnose().get("references")).intValue() >= 12, "登记表");
    System.out.println("PROBE_OK");
  }
}
EOF
java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -cp "$OUT" -d "$OUT" \
     "$OUT/CommunityProbe.java" > "$OUT/probe-compile.txt" 2>&1
if grep -q "error:" "$OUT/probe-compile.txt"; then
  err "运行探针编译失败"; head -10 "$OUT/probe-compile.txt"
else
  PROBE_OUT=$(java -cp "$OUT" CommunityProbe 2>&1)
  echo "[verify-community] 实跑输出: $PROBE_OUT"
  echo "$PROBE_OUT" | grep -q "PROBE_OK" || err "运行探针失败：$PROBE_OUT"
  ok "运行行为实跑断言完成"
fi

echo "RESULT: $([ "$FAIL" -eq 0 ] && echo "PASS（$PASSED 项）" || echo "FAIL（$FAIL 项）")（运行行为仅覆盖纯 JDK 层，模组整体仍待实机验证）"
exit "$FAIL"
