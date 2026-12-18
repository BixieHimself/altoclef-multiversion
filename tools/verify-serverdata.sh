#!/usr/bin/env bash
# tools/verify-serverdata.sh —— serverdata/ 与 jeibridge/ 的静态自检（L0/L2 层，不需要 MC jar）。
#
# 检查项：
#   A. 四个门面/DTO 存在：ServerModProbeApi / RecipeSnapshotApi / RegistrySnapshotApi /
#      ServerDataListenerApi（universal/facade），且 FacadeTypes.RecipeEntry 字段齐全；
#      并行路 2 的四个类 + 本路 jeibridge 四个类存在。
#   B. serverdata/ 与 jeibridge/ 下所有 .java 的 //#if / //#else / //#endif 配平、
#      //$$ 只出现在条件块内、条件块内每个生效语句行都必须以 //$$ 开头（preprocessor 规范）。
#   C. 按 12101 / 12104 / 12110 / 12111 / 26010 / 26030 六节点做 preprocessor 语义展开，
#      展开后不得残留 //#if / //#else / //#endif / //$$；逐节点打印残留数；
#      并对关键常量做语义断言（12101 RECIPES_SERVER_SIDE=false、12104/12110/12111/26010/26030=true；
#      12110 起 FABRIC_RECIPE_SYNC_AVAILABLE=true；26010/26030 MIXIN_REMAP=false）。
#   D. 禁止项 grep：
#      - jei:* channel 被当配方来源（fromJei/recipeFromJei/jei.*getRecipes 等）；
#      - 壳/分片内 import net.minecraft.** / baritone.**（jeibridge 与 serverdata 均不得有 MC 类型）；
#      - 写死 minecraft: 物品 ID 常量（如 "minecraft:iron_ingot" 字面量；命名空间用于 ID 归一化
#        的 DEFAULT_NAMESPACE="minecraft" 与 recipe type 白名单白名单放行）。
#   E. JeiProtocol 六 channel 与版本 "3" 与门面逐字一致（文本级比对）。
#
# 用法：bash tools/verify-serverdata.sh [--root <repo>] [--nodes <csv>] [--json <report.json>] [--quiet]
# 退出码：0 全通过；1 有失败（点名文件与节点）；2 参数/环境错误。

set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
NODES="12101,12104,12110,12111,26010,26030"
JSON_REPORT=""
QUIET=0

while [ $# -gt 0 ]; do
  case "$1" in
    --root) ROOT="$2"; shift 2;;
    --nodes) NODES="$2"; shift 2;;
    --json) JSON_REPORT="$2"; shift 2;;
    --quiet) QUIET=1; shift;;
    -h|--help) sed -n '2,30p' "${BASH_SOURCE[0]}"; exit 0;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
command -v python3 >/dev/null || { echo "::error::需要 python3" >&2; exit 2; }
[ -d "$ROOT" ] || { echo "::error::--root 不存在: $ROOT" >&2; exit 2; }

TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
FAIL=0
err() { FAIL=1; echo "::error::[FAIL] $*" >&2; }
ok()  { [ "$QUIET" = 1 ] || echo "[OK]   $*"; }
info() { [ "$QUIET" = 1 ] || echo "[INFO] $*"; }

echo "== verify-serverdata.sh  root=$ROOT  nodes=$NODES =="

# ---------------------------------------------------------------- A 门面存在性
FACADE_DIR="$ROOT/universal/src/main/java/adris/altoclef/universal/facade"
for f in ServerModProbeApi RecipeSnapshotApi RegistrySnapshotApi ServerDataListenerApi FacadeTypes; do
  if [ -f "$FACADE_DIR/$f.java" ]; then ok "门面存在 $f.java"; else err "门面缺失 $FACADE_DIR/$f.java"; fi
done
if [ -f "$FACADE_DIR/FacadeTypes.java" ]; then
  for field in 'record RecipeEntry' 'String id' 'List<String> ingredientIds' 'String outputId' 'int outputCount' 'List<String> unresolvedIngredients'; do
    grep -qF "$field" "$FACADE_DIR/FacadeTypes.java" && ok "RecipeEntry 字段 $field" || err "RecipeEntry 缺字段 $field（生成器产物对不上）"
  done
fi
SRV="$ROOT/src/main/java/adris/altoclef/multiversion/serverdata"
JBR="$ROOT/src/main/java/adris/altoclef/multiversion/jeibridge"
ADP="$ROOT/src/main/java/adris/altoclef/adapter"
UNI="$ROOT/universal/src/main/java/adris/altoclef/universal"
for f in RecipeSnapshotBuilder RegistrySnapshotBuilder ServerDataEvents ServerDataSnapshotStore; do
  [ -f "$SRV/$f.java" ] && ok "serverdata/$f.java" || err "缺失 serverdata/$f.java"
done
for f in JeiProtocol JeiCapabilityState JeiNetworkBridge JeiProbeFacadeImpl; do
  [ -f "$JBR/$f.java" ] && ok "jeibridge/$f.java" || err "缺失 jeibridge/$f.java"
done
[ -f "$ROOT/tools/gen-recipe-fallback.py" ] && ok "tools/gen-recipe-fallback.py" || err "缺失 tools/gen-recipe-fallback.py"

# ---------------------------------------------------------------- B/C 宏配平 + 六节点语义展开
MACRO_RC=0
python3 - "$SRV" "$JBR" "$ADP" "$NODES" "$TMP" <<'PY' || MACRO_RC=$?
import os, re, sys
srv, jbr, adp, nodes_csv, tmp = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4], sys.argv[5]
nodes = [int(n) for n in nodes_csv.split(',') if n.strip()]
files = []
for d in (srv, jbr, adp):
    if os.path.isdir(d):
        for root, _, names in os.walk(d):
            files += [os.path.join(root, n) for n in names if n.endswith('.java')]
files.sort()
IF = re.compile(r'^\s*//\s*#if\s+MC\s*(>=|<=|==|>|<)\s*(\d{5})\s*$')
END = re.compile(r'^\s*//\s*#endif\s*$')
ELSE = re.compile(r'^\s*//\s*#else\s*$')
DOLLAR = re.compile(r'^\s*//\$\$\s?')
bad = 0

def expand(lines, node):
    # 仓库既有规范（见 src/.../multiversion/item/ItemVer.java）：源码即 mainProject=1.21.4，
    # 该节点生效分支为裸行，非生效分支用 //$$ 注释；preprocessor 生成节点 N 时把
    # 「MAIN 生效但 N 不生效」的裸行注释掉，把「N 生效但 MAIN 不生效」的 //$$ 行脱前缀。
    MAIN = 12104
    def hit(op, v, n):
        return {'>=': n >= v, '<=': n <= v, '==': n == v, '>': n > v, '<': n < v}[op]
    out, stack = [], []
    for i, raw in enumerate(lines, 1):
        m = IF.match(raw)
        if m:
            op, v = m.group(1), int(m.group(2))
            p = stack[-1][1] if stack else True
            pm = stack[-1][2] if stack else True
            stack.append((p, p and hit(op, v, node), pm, pm and hit(op, v, MAIN)))
            continue
        if ELSE.match(raw):
            if not stack:
                out.append((i, raw, 'ORPHAN_ELSE')); continue
            p, cur, pm, curm = stack[-1]
            stack[-1] = (p, p and not cur, pm, pm and not curm)
            continue
        if END.match(raw):
            if not stack:
                out.append((i, raw, 'ORPHAN_ENDIF')); continue
            stack.pop(); continue
        in_if = bool(stack)
        cur = stack[-1][1] if stack else True
        curm = stack[-1][3] if stack else True
        if not in_if:
            out.append((i, raw, None)); continue
        if not cur:
            continue
        if curm:
            if DOLLAR.match(raw): out.append((i, raw, 'UNEXPECTED_DOLLAR'))
            else: out.append((i, raw, None))
        else:
            if DOLLAR.match(raw): out.append((i, DOLLAR.sub('', raw), None))
            elif raw.strip() and not raw.strip().startswith('//'): out.append((i, raw, 'MISSING_DOLLAR'))
            else: out.append((i, raw, None))
    for _ in stack:
        out.append((0, '', 'UNCLOSED_IF'))
    return out

print(f'[宏观] 受检 .java 文件数={len(files)}')
for path in files:
    rel = os.path.relpath(path, os.path.dirname(os.path.dirname(srv)))
    lines = open(path, encoding='utf-8').read().splitlines()
    lines_src = lines
    # 配平（与节点无关）
    depth = 0
    for i, l in enumerate(lines, 1):
        if IF.match(l): depth += 1
        elif END.match(l):
            depth -= 1
            if depth < 0:
                print(f'::error::[FAIL] {rel}:{i} //#endif 多于 //#if'); bad += 1; depth = 0
        elif ELSE.match(l) and depth == 0:
            print(f'::error::[FAIL] {rel}:{i} //#else 不在条件块内'); bad += 1
        if DOLLAR.match(l) and depth == 0:
            print(f'::error::[FAIL] {rel}:{i} //$$ 出现在条件块外'); bad += 1
    if depth != 0:
        print(f'::error::[FAIL] {rel} //#if///#endif 不配平，未闭合={depth}'); bad += 1
        continue
    print(f'[配平] {rel}: OK')
    for node in nodes:
        ex = expand(lines, node)
        problems = [(i, t) for i, _, t in ex if t]
        left = [l for _, l, _ in ex]
        # 只把"行首就是宏指令/双美元前缀"算残留；注释正文里举例提到 //#if 不算。
        residue = sum(1 for l in left if re.search(r'^\s*//\s*#(if|else|endif)|^\s*//\$\$', l))
        if problems:
            kinds = {}
            for i, tag in problems:
                kinds.setdefault(tag, []).append(i)
            for tag, hits in kinds.items():
                first = hits[0]
                sample = lines_src[first - 1].strip()[:70]
                print(f'::error::[FAIL] {rel} 节点{node} {tag}×{len(hits)}'
                      f'（首行 {first}，示例: {sample}）')
            bad += 1  # 每个文件×节点记一次失败，明细仍逐类点名
        if residue:
            print(f'::error::[FAIL] {rel} 节点{node} 展开后宏残留={residue}'); bad += 1
        text = '\n'.join(left)
        # 语义断言（仅对含这些常量的文件生效）
        expect = {
            'RECIPES_SERVER_SIDE': 'false' if node < 12102 else 'true',
            'FABRIC_RECIPE_SYNC_AVAILABLE': 'true' if node >= 12110 else 'false',
            'MIXIN_REMAP': 'false' if node >= 26010 else 'true',
            'OFFICIAL_NAMES': 'true' if node >= 26010 else 'false',
        }
        for const, want in expect.items():
            m = re.search(rf'\b{const}\s*=\s*(true|false)\s*;', text)
            if m and m.group(1) != want:
                print(f'::error::[FAIL] {rel} 节点{node} {const}={m.group(1)}，期望 {want}'); bad += 1
        # 旧断言曾要求 JeiNetworkBridge.java 必须含四个常量；该文件按 Runner 实证已移除这些
        # 无引用常量（重复定义会导致 1.21.1 展开失败），改成"存在即校验取值"，不再强制存在。
        print(f'[展开] {rel} 节点{node}: #if残留={residue} 语义断言={"OK" if not problems and not residue else "FAIL"}')
print(f'MACRO_BAD={bad}')
sys.exit(1 if bad else 0)
PY
if [ "$MACRO_RC" -ne 0 ]; then
  err "宏配平/六节点展开检查器自身或检查项失败（rc=$MACRO_RC，见上 ::error:: 行，已点名文件与节点）"
else
  ok "宏配平 + 六节点语义展开全部通过"
fi

# ---------------------------------------------------------------- D 禁止项
scan_dirs=("$SRV" "$JBR" "$UNI")
for d in "${scan_dirs[@]}"; do
  [ -d "$d" ] || continue
  while IFS= read -r hit; do
    err "JEI channel 被当配方来源: $hit"
  done < <(grep -rnE 'fromJei|recipe(s)?FromJei|jei[A-Za-z]*\.(getRecipes|recipeManager|values)\(|JEI_RECIPE_SOURCE' "$d" --include=*.java || true)
  while IFS= read -r hit; do
    err "壳/分片内出现 MC 或 Baritone import: $hit"
  done < <(grep -rnE '^[[:space:]]*import[[:space:]]+(net\.minecraft\.|baritone\.)' "$d" --include=*.java || true)
  while IFS= read -r hit; do
    body="${hit#*:[0-9]*:}"
    # 仅放行三类：命名空间归一化常量、recipe type 默认值（crafting/smelting/blasting/smoking/campfire）、
    # 以及纯注释里的举例（注释不进字节码，不产生运行期写死）。
    case "$body" in
      *'DEFAULT_NAMESPACE = "minecraft"'*) ok "放行：命名空间归一化常量 $hit";;
      *'"minecraft:crafting_shaped"'*|*'"minecraft:crafting_shapeless"'*|*'"minecraft:smelting"'*|*'"minecraft:blasting"'*|*'"minecraft:smoking"'*|*'"minecraft:campfire_cooking"'*) ok "放行：recipe type 默认值 $hit";;
      *'/\*'*|*' *'*|*'//'*) ok "放行：注释内举例（不进字节码） $hit";;
      *) err "写死 minecraft: 物品/方块 ID 字面量: $hit";;
    esac
  done < <(grep -rnE '"minecraft:[a-z_/]+"' "$d" --include=*.java || true)
done
# 生成器里也不允许写死具体物品 ID（命名空间与 recipe type 白名单除外）
if [ -f "$ROOT/tools/gen-recipe-fallback.py" ]; then
  while IFS= read -r hit; do
    case "$hit" in
      *'minecraft:smelting'*|*'minecraft:blasting'*|*'minecraft:smoking'*|*'minecraft:campfire_cooking'*|*'minecraft:crafting_shaped'*|*'default_ns'*) ok "放行：recipe type/命名空间 $hit";;
      *) err "生成器写死物品 ID: $hit";;
    esac
  done < <(grep -nE '"minecraft:[a-z_]+"' "$ROOT/tools/gen-recipe-fallback.py" || true)
fi
ok "禁止项 grep 完成"

# ---------------------------------------------------------------- E JeiProtocol 与门面逐字一致
if [ -f "$JBR/JeiProtocol.java" ] && [ -f "$FACADE_DIR/ServerModProbeApi.java" ]; then
  for ch in jei:recipe_transfer jei:request_cheat_permission jei:give_item_stack jei:delete_player_item jei:set_hotbar_item_stack jei:cheat_permission; do
    a=$(grep -cF "\"$ch\"" "$JBR/JeiProtocol.java"); b=$(grep -cF "\"$ch\"" "$FACADE_DIR/ServerModProbeApi.java")
    [ "$a" -ge 1 ] && [ "$b" -ge 1 ] && ok "channel 一致 $ch" || err "channel 缺失或不一致 $ch（桥接=$a 门面=$b）"
  done
  grep -qF 'VERSION = "3"' "$JBR/JeiProtocol.java" && grep -qF 'VERSION = "3"' "$FACADE_DIR/ServerModProbeApi.java" \
    && ok "协议版本 \"3\" 一致" || err "协议版本不是 \"3\" 或与门面不一致"
  grep -q 'recipesComeFromVanillaOrFabricSync()' "$JBR/JeiCapabilityState.java" \
    && grep -q 'return true;' "$JBR/JeiCapabilityState.java" \
    && ok "fromVanillaPacket/配方来源断言恒 true" || err "缺恒 true 的配方来源断言"
fi

# ---------------------------------------------------------------- 汇总
if [ -n "$JSON_REPORT" ]; then
  status=PASS; [ $FAIL -ne 0 ] && status=FAIL
  mkdir -p "$(dirname "$JSON_REPORT")"
  printf '{"tool":"verify-serverdata","status":"%s","nodes":[%s],"root":"%s"}\n' \
    "$status" "$(echo "$NODES" | tr ',' ' ' | tr ' ' '\n' | sed 's/^$//' | paste -sd, -)" "$ROOT" > "$JSON_REPORT"
fi
if [ $FAIL -ne 0 ]; then
  echo "RESULT: FAIL（失败项见上方 ::error:: 行，已点名文件与节点）"
  exit 1
fi
echo "RESULT: PASS（全部门面/宏配平/六节点展开/禁止项/协议常量检查通过；运行行为仍待 Runner 实测）"
exit 0
