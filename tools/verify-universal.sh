#!/usr/bin/env bash
# tools/verify-universal.sh —— 通用壳架构接线的静态自检（不需要 MC jar、不需要 Gradle）。
#
# 与 verify-serverdata.sh 的分工：后者管门面/宏/协议常量/禁止项，本脚本管"新写的那些层
# 是否真的接上了"——壳探测层、catalogSnapshot 签名、分片回灌、核心消费点、命令注册、
# 自包含分片、离线依赖闭包、构建触发门禁。避免写完一堆类却留着零调用方的孤儿代码。
#
# 用法：bash tools/verify-universal.sh [--root <repo>] [--json <report.json>] [--quiet]
# 退出码：0 全通过；1 有失败（逐项点名）；2 参数/环境错误。

set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JSON_REPORT=""
QUIET=0
while [ $# -gt 0 ]; do
  case "$1" in
    --root) ROOT="$2"; shift 2;;
    --json) JSON_REPORT="$2"; shift 2;;
    --quiet) QUIET=1; shift;;
    -h|--help) sed -n '2,12p' "${BASH_SOURCE[0]}"; exit 0;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
[ -d "$ROOT" ] || { echo "::error::--root 不存在: $ROOT" >&2; exit 2; }

FAIL=0
PASSED=0
ITEMS=()
err() { FAIL=1; ITEMS+=("FAIL $1"); echo "::error::[verify-universal] $1" >&2; }
ok() { PASSED=$((PASSED+1)); ITEMS+=("OK $1"); [ "$QUIET" = 1 ] || echo "[OK]   $1"; }
has() { grep -qF -- "$2" "$1" 2>/dev/null; }
exists() { [ -f "$1" ] || err "缺文件 $1"; }

UNI="$ROOT/universal/src/main/java/adris/altoclef/universal"
SRV="$ROOT/src/main/java/adris/altoclef/multiversion/serverdata"
CMD="$ROOT/src/main/java/adris/altoclef/commands"
ARGS="$ROOT/src/main/java/adris/altoclef/commandsystem/args"
WF="$ROOT/.github/workflows"

echo "== verify-universal.sh root=$ROOT =="

# ---------------------------------------------------------------- 1 壳探测层
for f in ReflectNames RegistryProbe RecipeProbe TagProbe; do
  exists "$UNI/probe/$f.java"; done
has "$UNI/probe/RegistryProbe.java" "enumerateFields(" && ok "RegistryProbe.enumerateFields 存在" \
  || err "RegistryProbe 缺 enumerateFields"
has "$UNI/probe/TagProbe.java" "enumerate(" && ok "TagProbe.enumerate 存在" \
  || err "TagProbe 缺 enumerate"
has "$UNI/probe/RecipeProbe.java" "resolveHolder(" && ok "RecipeProbe.resolveHolder 存在" \
  || err "RecipeProbe 缺 resolveHolder"
if grep -rnE '^[[:space:]]*import[[:space:]]+(net\.minecraft\.|baritone\.)' "$UNI" --include=*.java >/dev/null 2>&1; then
  err "通用壳出现 MC/Baritone 编译期 import"
else
  ok "通用壳零 MC/Baritone 编译期 import"
fi

# ---------------------------------------------------------------- 2 catalogSnapshot 签名 ↔ 分片反射签名
ENTRY="$UNI/UniversalEntrypoint.java"
BRIDGE="$SRV/RuntimeCatalogueBridge.java"
has "$ENTRY" "catalogSnapshot(" || err "壳缺 catalogSnapshot"
has "$BRIDGE" 'getMethod("catalogSnapshot"' || err "分片桥未反射 catalogSnapshot"
sig_count=$(grep -o 'String\[\]\.class' "$BRIDGE" 2>/dev/null | wc -l)
[ "$sig_count" -eq 5 ] && ok "分片反射签名含 5 个 String[]（与壳 7 参一致）" \
  || err "分片反射签名 String[] 数=$sig_count，期望 5"
has "$ENTRY" "TagProbe.enumerate(" && ok "catalogSnapshot 接入标签探测" \
  || err "catalogSnapshot 未接入标签探测"
has "$ENTRY" "serverItemIds" && ok "catalogSnapshot 推断服务端专有物品" \
  || err "catalogSnapshot 缺服务端专有物品推断"

# ---------------------------------------------------------------- 3 回灌链
has "$BRIDGE" "ServerDataEvents.runtimeCatalogueArrived" || err "桥未回灌 runtimeCatalogueArrived"
has "$BRIDGE" "ServerDataEvents.tagsArrived" || err "桥未回灌 tagsArrived"
has "$BRIDGE" "ServerDataEvents.serverItemsArrived" || err "桥未回灌 serverItemsArrived"
has "$SRV/ServerDataEvents.java" "runtimeCatalogueArrived(" || err "ServerDataEvents 缺 runtimeCatalogueArrived"
has "$SRV/ServerDataEvents.java" "deepCopyTags(" || err "ServerDataEvents 缺 pendingTags 深拷贝"
has "$SRV/ServerDataCoreBridge.java" "DynamicCraftHints.install()" || err "核心桥未挂载 DynamicCraftHints"
has "$SRV/ServerDataCoreBridge.java" "DynamicCraftHints.clear()" || err "核心桥 reset 未清理索引"
has "$UNI/facade/EventApi.java" "SERVER_ITEMS_UPDATED" || err "EventApi 缺 SERVER_ITEMS_UPDATED"
has "$SRV/ServerDataSnapshotStore.java" 'SERVER_ITEMS_UPDATED("server_items_updated")' \
  || err "Store 缺 SERVER_ITEMS_UPDATED 通道"
has "$SRV/ServerDataSnapshotStore.java" "dispatch(Channel.SERVER_ITEMS_UPDATED" \
  || err "publishServerItems 未派发新通道"
has "$SRV/ServerDataCoreBridge.java" "ServerItemsUpdatedEvent" || err "核心桥未转新事件"
has "$SRV/DynamicCraftHints.java" "ServerItemsUpdatedEvent" || err "字符串索引未消费新事件"
has "$SRV/DynamicCatalogue.java" "ServerItemsUpdatedEvent" || err "动态目录未消费新事件"
has "$SRV/RecipeSnapshotBuilder.java" "fromRuntimeRows(" || err "缺 RUNTIME_PROBE 配方行入口"
has "$SRV/RegistrySnapshotBuilder.java" "ingestKinds(" || err "缺运行期注册表灌入口"
has "$UNI/facade/RecipeSnapshotApi.java" "RUNTIME_PROBE" || err "门面缺 RUNTIME_PROBE 来源"
ok "回灌链结构断言完成"

# ---------------------------------------------------------------- 4 核心消费点 / 命令
has "$SRV/DynamicCraftHints.java" "tagIds()" || err "DynamicCraftHints 缺 tagIds"
has "$SRV/DynamicItemResolver.java" "DynamicCraftHints.tagIds()" || err "解析器未消费标签索引"
has "$SRV/DynamicItemResolver.java" "DynamicCatalogue.itemIds()" || err "解析器未消费物品注册表"
for f in DynamicItemArg DynamicTagArg DynamicOutputArg; do
  exists "$ARGS/$f.java"; done
for f in CatalogueCommand ShellDiagCommand ResolveCommand FindCommand; do
  exists "$CMD/$f.java"
  has "$ROOT/src/main/java/adris/altoclef/AltoClefCommands.java" "new $f()" \
    || err "AltoClefCommands 未注册 $f"; done
ok "命令与动态参数注册断言完成"

# ---------------------------------------------------------------- 5 分片自包含
exists "$ROOT/tools/embed-baritone.py"
has "$ROOT/tools/build-adapters.sh" "--embed-baritone" || err "build-adapters.sh 缺 --embed-baritone"
has "$ROOT/tools/build-adapters.sh" "embed-baritone.py" || err "build-adapters.sh 未调用合并器"
has "$UNI/AdapterLoader.java" "extractNestedJars(" || err "AdapterLoader 缺嵌套 jar 装载"
has "$UNI/AdapterLoader.java" "urls.toArray" || err "AdapterLoader 未把嵌套 jar 纳入 URL 列表"
has "$WF/universal.yml" "--embed-baritone" || err "universal.yml 未启用自包含分片"
has "$WF/universal.yml" "--pattern 'baritone-*'" || err "universal.yml 未下载 baritone artifacts"
ok "分片自包含接线断言完成"

# ---------------------------------------------------------------- 6 离线依赖闭包
exists "$ROOT/.github/scripts/offline_repo.py"
exists "$ROOT/.github/scripts/verify_offline_repo.py"
exists "$ROOT/.github/scripts/warm-deps.seeds"
has "$ROOT/.github/scripts/warm-deps.sh" "offline_repo.py" || err "warm-deps 未驱动闭包生成"
has "$ROOT/.github/scripts/warm-deps.sh" "verify_offline_repo.py" || err "warm-deps 未做闭包校验"
has "$ROOT/settings.gradle.kts" 'uri(file("local-maven"))' || err "pluginManagement 未优先 local-maven"
ok "离线依赖闭包接线断言完成"

# ---------------------------------------------------------------- 7 构建触发门禁 / 预处理
if grep -qE '^[[:space:]]+branches: \[main\]' "$WF/build.yml"; then
  err "build.yml 又被普通 push/PR 触发编译（应只有 tags + workflow_dispatch）"
else
  ok "build.yml 普通推送不触发编译"
fi
has "$ROOT/preprocessor/src/main/kotlin/com/replaymod/gradle/preprocess/PreprocessTask.kt" \
  "拒绝静默跳过 remap" || err "PreprocessTask 缺 fail-closed remap"
has "$ROOT/preprocessor/src/main/kotlin/com/replaymod/gradle/preprocess/PreprocessPlugin.kt" \
  "[PREPROCESS-MAP][CFG]" || err "PreprocessPlugin 缺映射分支诊断"
has "$ROOT/preprocessor/src/main/kotlin/com/replaymod/gradle/preprocess/PreprocessPlugin.kt" \
  '!name.endsWith("Code")' || err "PreprocessPlugin 未把 mappings 限定到 code 任务"
ok "构建门禁与预处理断言完成"

# ---------------------------------------------------------------- 7.5 获取物品大升级层
ACQ="$ROOT/src/main/java/adris/altoclef/multiversion/acquire"
exists "$ACQ/AcquisitionPlanner.java"; exists "$ACQ/RecipeGraph.java"
exists "$ACQ/StructureProvenanceGuard.java"; exists "$ACQ/VanillaDataPack.java"
exists "$ROOT/tools/extract-vanilla-data.py"; exists "$ROOT/tools/verify-acquire.sh"
has "$ROOT/src/main/java/adris/altoclef/commands/GetCommand.java" \
  "new DynamicCountArg(\"count\", 1)" || err "@get 未升级为 <id> [count]"
has "$ROOT/src/main/java/adris/altoclef/adapter/AdapterBase.java" \
  "AcquisitionPlanner.install(" || err "启动链未安装获取计划层"
has "$ROOT/tools/assemble-universal.sh" '$WORK/shell/vanilla-data/' \
  || err "壳 jar 未注入版本化原版数据索引"
has "$WF/universal.yml" "Gen vanilla-data index" || err "CI 未生成版本化索引"
if grep -rnE '^[[:space:]]*import[[:space:]]+(net\.minecraft\.|baritone\.)' "$ACQ" --include=*.java >/dev/null 2>&1; then
  err "获取计划层出现 MC/Baritone 编译期 import"
fi
ok "获取计划层接线断言完成"

# ---------------------------------------------------------------- 8 节点表一致
python3 - "$ROOT" <<'PY' || FAIL=1
import json, re, sys, pathlib
root = pathlib.Path(sys.argv[1])
lock = json.load(open(root/".github/scripts/baritone-lock.json", encoding="utf-8"))
nodes = [n["mc"] for n in lock["nodes"]]
manifest = json.load(open(root/"universal/src/main/resources/adapters/manifest.json", encoding="utf-8"))
mf = set(manifest["nodes"])
if mf != set(nodes):
    print(f"::error::[verify-universal] manifest 节点 != lock 节点: manifest={sorted(mf)} lock={sorted(nodes)}", file=sys.stderr)
    sys.exit(1)
settings = (root/"settings.gradle.kts").read_text(encoding="utf-8")
declared = set(re.findall(r'"((?:1\.21\.\d+|26\.\d+))"', settings))
if not set(nodes).issubset(declared):
    print(f"::error::[verify-universal] settings 缺节点: {sorted(set(nodes)-declared)}", file=sys.stderr)
    sys.exit(1)
for cfg in ("altoclef-legacy.mixins.json", "altoclef-modern.mixins.json"):
    d = json.load(open(root/"universal/src/main/resources"/cfg, encoding="utf-8"))
    if d.get("plugin") != "adris.altoclef.universal.VersionMixinPlugin":
        print(f"::error::[verify-universal] {cfg} plugin 不对", file=sys.stderr); sys.exit(1)
print("[OK]   节点表/manifest/mixins plugin 一致")
PY

# ---------------------------------------------------------------- 汇总
if [ -n "$JSON_REPORT" ]; then
  mkdir -p "$(dirname "$JSON_REPORT")"
  python3 - "$JSON_REPORT" "$FAIL" "$PASSED" "${ITEMS[@]}" <<'PY'
import json, sys
out, fail, passed, *items = sys.argv[1:]
json.dump({"tool":"verify-universal","status":"FAIL" if fail!="0" else "PASS",
           "passed":int(passed),"items":items},
          open(out,"w",encoding="utf-8"), ensure_ascii=False, indent=2)
PY
fi
if [ "$FAIL" -ne 0 ]; then
  echo "RESULT: FAIL（失败项见上方 ::error:: 行）"
  exit 1
fi
echo "RESULT: PASS（$PASSED 项结构断言通过；运行行为仍待实机验证）"
exit 0
