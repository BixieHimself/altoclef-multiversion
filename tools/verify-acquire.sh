#!/usr/bin/env bash
# tools/verify-acquire.sh —— 「获得物品」大升级层的静态自检（不编译、不启动游戏）。
#
# 覆盖：命令语法（ID + 可选数量）、配方依赖图、来源解析、结构证据与 provenance 保守默认、
# 玩家建筑痕迹、版本化数据索引抽取与注入、零写死 ID、跨映射域零编译期引用。
# 与 verify-universal.sh 分工：那个管通用壳接线，本脚本专管获取链路。
#
# 用法：bash tools/verify-acquire.sh [--root <repo>] [--json <report>] [--quiet]

set -uo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JSON_REPORT=""
QUIET=0
while [ $# -gt 0 ]; do
  case "$1" in
    --root) ROOT="$2"; shift 2;;
    --json) JSON_REPORT="$2"; shift 2;;
    --quiet) QUIET=1; shift;;
    -h|--help) sed -n '2,10p' "${BASH_SOURCE[0]}"; exit 0;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
[ -d "$ROOT" ] || { echo "::error::--root 不存在"; exit 2; }

FAIL=0; PASSED=0; ITEMS=()
err() { FAIL=1; ITEMS+=("FAIL $1"); echo "::error::[verify-acquire] $1" >&2; }
ok() { PASSED=$((PASSED+1)); ITEMS+=("OK $1"); [ "$QUIET" = 1 ] || echo "[OK]   $1"; }
has() { grep -qF -- "$2" "$1" 2>/dev/null; }
exists() { [ -f "$1" ] || err "缺文件 $1"; }

ACQ="$ROOT/src/main/java/adris/altoclef/multiversion/acquire"
CMD="$ROOT/src/main/java/adris/altoclef/commands"
ARGS="$ROOT/src/main/java/adris/altoclef/commandsystem/args"
WF="$ROOT/.github/workflows/universal.yml"

echo "== verify-acquire.sh root=$ROOT =="

# ---- 1 文件齐备
for f in AcquisitionPlan RecipeGraph MiniJson VanillaDataPack StructureIndex \
         StructureProvenanceGuard PlayerBuildTracker EntityDropIndex SourceResolver AcquisitionPlanner \
         SearchRequest SearchResult SearchInvoker LocalSnapshotInvoker; do
  exists "$ACQ/$f.java"; done
exists "$CMD/GetCommand.java"; exists "$CMD/AcquireCommand.java"
exists "$ARGS/DynamicCountArg.java"; exists "$ARGS/DynamicItemArg.java"
exists "$ROOT/tools/extract-vanilla-data.py"
ok "获取计划层文件齐备（13 Java + 1 Python + 2 命令 + 2 参数）"

# ---- 2 命令语法：ID + 可选数量，默认 1
has "$CMD/GetCommand.java" "new DynamicItemArg(\"id\")" || err "@get 缺动态 ID 参数"
has "$CMD/GetCommand.java" "new DynamicCountArg(\"count\", 1)" || err "@get 缺默认 1 的数量参数"
has "$CMD/GetCommand.java" "planner.plan(id" || err "@get 未调用规划器"
has "$CMD/AcquireCommand.java" "new DynamicCountArg(\"count\", 1)" || err "@acquire 缺数量参数"
has "$ARGS/DynamicCountArg.java" "MAX_COUNT" || err "数量参数无上限保护"
has "$ARGS/DynamicCountArg.java" "BadCommandSyntaxException" || err "非法数量未报语法错误"
grep -qF "new AcquireCommand()" "$ROOT/src/main/java/adris/altoclef/AltoClefCommands.java" \
  || err "@acquire 未注册"
ok "命令语法断言完成（<id> [count]，无数字默认 1）"

# ---- 3 配方依赖图：递归、标签/数组、循环、数量换算、可信 ID
has "$ACQ/RecipeGraph.java" "expandStep(" || err "缺递归展开"
has "$ACQ/RecipeGraph.java" "alternativesOf(" || err "缺标签/数组候选展开"
has "$ACQ/RecipeGraph.java" "路径" || err "缺循环检测说明"
{ grep -qF "Math.ceil" "$ACQ/RecipeGraph.java" || grep -qF "CostLedger.multiplier" "$ACQ/RecipeGraph.java"; } \
  || err "缺按每次产出换算合成次数"
has "$ACQ/RecipeGraph.java" "CostLedger.settle" || err "代价账本未接入展开层"
has "$ACQ/RecipeGraph.java" "chosen.id() == null" || err "未处理 1.21.2+ 无可信配方 ID"
has "$ACQ/RecipeGraph.java" "chooseRecipe(" || err "未按可得性选配方"
ok "配方依赖图断言完成"

# ---- 4 provenance 保守默认：绝不误挖玩家建筑
has "$ACQ/StructureProvenanceGuard.java" "allowStructureHarvest" || err "缺显式开关"
has "$ACQ/StructureProvenanceGuard.java" "PRECISE" || err "缺精确标记层"
has "$ACQ/StructureProvenanceGuard.java" "mayHarvestByEvidence" || err "缺 /locate 证据级判定"
has "$ACQ/StructureProvenanceGuard.java" "PlayerBuildTracker.isTouched" || err "未接玩家痕迹一票否决"
has "$ACQ/PlayerBuildTracker.java" "saturated()" || err "痕迹集饱和未退化拒绝"
has "$ACQ/StructureIndex.java" "LOCATE_PATTERN" || err "缺 /locate 回包解析"
has "$ACQ/StructureIndex.java" "PRECISE_MARKER" || err "缺精确标记证据等级"
if grep -qE 'allowStructureHarvest\s*=\s*true' "$ACQ/StructureProvenanceGuard.java"; then
  err "结构采集开关默认被设为 true（必须默认 false）"
else ok "结构本体采集默认关闭（保守不误挖玩家建筑）"; fi
ok "provenance 断言完成"

# ---- 5 来源排序：结构近远进入 score，不是写死 if-else
has "$ACQ/SourceResolver.java" "EntityDropIndex.sourcesFor" || err "未接实体掉落"
has "$ACQ/SourceResolver.java" "chestsContaining" || err "未接结构容器战利品"
has "$ACQ/SourceResolver.java" "STRUCTURE_BLOCK" || err "未接结构内方块候选（带 provenance）"
has "$ACQ/SourceResolver.java" "score()" || err "来源未按统一 score 排序"
has "$ACQ/AcquisitionPlan.java" "distance * 0.02" || err "距离未进入排序分"
has "$ACQ/AcquisitionPlan.java" "harvestAllowed ? 250.0 : 1_000_000.0" \
  || err "破坏性来源未加惩罚"
ok "来源解析与排序断言完成"

# ---- 6 版本化数据索引：抽取 -> 注入 -> 运行期加载
has "$ROOT/tools/extract-vanilla-data.py" "data/minecraft/(recipe|recipes)" || err "抽取器缺配方目录"
has "$ROOT/tools/extract-vanilla-data.py" "loot_table|loot_tables)/entities" || err "抽取器缺实体战利品表"
has "$ROOT/tools/extract-vanilla-data.py" "chests/" || err "抽取器缺箱子战利品表"
has "$ROOT/tools/extract-vanilla-data.py" "structure|structures" || err "抽取器缺结构模板"
has "$ROOT/tools/extract-vanilla-data.py" "index-" || err "索引未按节点分文件"
has "$ROOT/tools/assemble-universal.sh" '$WORK/shell/vanilla-data/' || err "组装脚本未注入索引"
has "$WF" "Gen vanilla-data index" || err "CI 未生成版本化索引"
has "$ACQ/VanillaDataPack.java" "index-\" + nodeId" || err "运行期未按节点选索引"
ok "版本化索引链路断言完成"

# ---- 7 启动链接线
has "$ROOT/src/main/java/adris/altoclef/adapter/AdapterBase.java" "AcquisitionPlanner.install(" \
  || err "分片启动链未安装获取计划层"
has "$ROOT/src/main/java/adris/altoclef/multiversion/serverdata/ServerDataCoreBridge.java" \
  "installReflectionBridges" || err "缺反射聊天/痕迹桥"
has "$ROOT/src/main/java/adris/altoclef/multiversion/serverdata/ServerDataCoreBridge.java" \
  "onDisconnect()" || err "断线未清理结构坐标（会跨服串数据）"
ok "启动链断言完成"

# ---- 7.5 服务端下发 / 客户端依然可用（Where Is It 机制移植）
has "$ACQ/SearchInvoker.java" "COMMAND_ID = -1L" || err "缺通用下发通道 id"
has "$ACQ/SearchInvoker.java" "newRequestId" || err "缺请求 id 分配"
has "$ACQ/SearchInvoker.java" "ConcurrentMap<Long" || err "缺请求/响应配对表"
has "$ACQ/SearchInvoker.java" "removePending" || err "缺 10 秒超时清理"
has "$ACQ/SearchInvoker.java" "anyStarted |=" || err "缺多发起者 hasAnySucceeded 语义"
has "$ACQ/SearchInvoker.java" "fireResults" || err "缺统一结果事件"
has "$ACQ/SearchInvoker.java" "setServerChannelAvailable" || err "缺 canSend 能力位"
has "$ACQ/LocalSnapshotInvoker.java" "public boolean ingest(" || err "本地快照缺真实喂入口"
has "$ACQ/LocalSnapshotInvoker.java" "worldKey" || err "快照未按世界/服务器隔离"
has "$ACQ/LocalSnapshotInvoker.java" "stale" || err "快照未标陈旧"
has "$ACQ/AcquisitionPlanner.java" "registerInvoker(localSnapshots)" || err "本地路径未注册"
has "$ACQ/AcquisitionPlanner.java" "registerResultListener" || err "结果事件未回灌"
has "$ACQ/SourceResolver.java" "ingestSearchResults" || err "来源排序未消费统一结果"
BRIDGE="$ROOT/src/main/java/adris/altoclef/multiversion/serverdata/ServerDataCoreBridge.java"
has "$BRIDGE" "probeServerSearchChannel" || err "缺 canSend 能力探测桥"
has "$BRIDGE" "installContainerSnapshotBridge" || err "缺容器快照喂入桥"
has "$BRIDGE" "refreshPlayerPosition" || err "缺玩家坐标刷新"
has "$CMD/GetCommand.java" "requestSearch" || err "@get 未发起搜索"
has "$ACQ/SearchInvoker.java" "LGPL-3.0" || err "未注明参考来源许可证"
has "$ACQ/SearchInvoker.java" "未复制其源码" || err "未声明独立重写（MIT 与 LGPL 不兼容）"
ok "服务端下发/客户端可用双路径断言完成"

# ---- 7.6 客户端本地全量配方索引（Recipe-search 逆向所得机制，交互/高亮一概不搬）
exists "$ACQ/ClientRecipeIndex.java"
for f in ClientRecipeIndex; do exists "$ACQ/$f.java"; done
has "$ACQ/ClientRecipeIndex.java" "getSingleplayerServer" || err "缺单机 manager 复用"
has "$ACQ/ClientRecipeIndex.java" "\"prepare\"" || err "缺本地 RecipeManager 重建"
has "$ACQ/ClientRecipeIndex.java" "finalizeRecipeLoading" || err "缺 finalizeRecipeLoading"
has "$ACQ/ClientRecipeIndex.java" "PRODUCTION_TYPES" || err "缺七类生产配方白名单"
has "$ACQ/ClientRecipeIndex.java" "placementInfo" || err "原料未走 placementInfo"
has "$ACQ/ClientRecipeIndex.java" "resolveForStacks" || err "产物未走 display 解析"
has "$ACQ/ClientRecipeIndex.java" "recycles" || err "缺自循环排除"
has "$ACQ/ClientRecipeIndex.java" "signature" || err "缺原料签名去重"
has "$ACQ/ClientRecipeIndex.java" "searchByScore" || err "缺名称打分搜索"
has "$ACQ/ClientRecipeIndex.java" "onResourcesReloaded" || err "缺资源重载 epoch 失效"
has "$ACQ/ClientRecipeIndex.java" "installReloadListener" || err "缺资源重载监听器"
has "$ACQ/ClientRecipeIndex.java" "LOCAL_INDEX" || err "未回灌 LOCAL_INDEX 来源"
has "$ACQ/ClientRecipeIndex.java" "未复制其源码" || err "未声明独立重写"
has "$ROOT/universal/src/main/java/adris/altoclef/universal/facade/RecipeSnapshotApi.java" "LOCAL_INDEX" \
  || err "门面枚举缺 LOCAL_INDEX"
has "$ACQ/RecipeGraph.java" "ClientRecipeIndex.recycles" || err "配方图未排除自循环"
has "$ACQ/RecipeGraph.java" "seenSignatures" || err "配方图未做签名去重"
has "$BRIDGE" "ClientRecipeIndex.install" || err "启动链未挂载本地索引"
has "$BRIDGE" "ClientRecipeIndex.invalidate" || err "断线未失效本地索引"
has "$ACQ/ClientRecipeIndex.java" "没有按键" || err "未声明不搬交互/高亮特性"
ok "客户端本地全量配方索引断言完成"

# ---- 8 零写死 ID / 零跨映射域引用（acquire 层）
if grep -rnE '^[[:space:]]*import[[:space:]]+(net\.minecraft\.|baritone\.)' "$ACQ" --include=*.java >/dev/null 2>&1; then
  err "acquire 层出现 MC/Baritone 编译期 import"
else ok "acquire 层零 MC/Baritone 编译期 import"; fi
BAD_ID=0
while IFS= read -r hit; do
  case "$hit" in
    *'/*'*|*' *'*|*'//'*) ;;   # 注释里的举例不进字节码
    *) err "acquire 层写死 minecraft: 字面量: $hit"; BAD_ID=1;;
  esac
done < <(grep -rnE '"minecraft:[a-z_/]+"' "$ACQ" --include=*.java || true)
[ "$BAD_ID" -eq 0 ] && ok "acquire 层零写死物品/方块/结构 ID"
has "$ROOT/tools/extract-vanilla-data.py" "不猜、不补、不写死" \
  || err "抽取器缺零写死声明"
ok "零写死断言完成"

# ---- 9 语法层
for f in "$ROOT"/tools/extract-vanilla-data.py; do
  python3 -c "import ast,sys;ast.parse(open(sys.argv[1],encoding='utf-8').read())" "$f" \
    || err "Python 语法错误 $f"; done
bash -n "$ROOT/tools/assemble-universal.sh" || err "assemble-universal.sh 语法错误"
python3 - "$ROOT" <<'PY' || FAIL=1
import pathlib, sys
root = pathlib.Path(sys.argv[1])
files = sorted((root/"src/main/java/adris/altoclef/multiversion/acquire").glob("*.java"))
bad = []
for f in files:
    s = f.read_text()
    if s.count('{') != s.count('}'):
        bad.append((f.name, s.count('{'), s.count('}')))
print("[verify-acquire] Java 文件数=%d 括号不平=%s" % (len(files), bad))
if bad: sys.exit(1)
PY
ok "语法层检查完成"

if [ -n "$JSON_REPORT" ]; then
  mkdir -p "$(dirname "$JSON_REPORT")"
  python3 - "$JSON_REPORT" "$FAIL" "$PASSED" "${ITEMS[@]}" <<'PY'
import json, sys
out, fail, passed, *items = sys.argv[1:]
json.dump({"tool":"verify-acquire","status":"FAIL" if fail!="0" else "PASS",
           "passed":int(passed),"items":items}, open(out,"w",encoding="utf-8"),
          ensure_ascii=False, indent=2)
PY
fi
[ "$FAIL" -eq 0 ] && echo "RESULT: PASS（$PASSED 项断言通过；运行行为仍待实机验证）" \
  || echo "RESULT: FAIL（见 ::error:: 行）"
exit "$FAIL"
