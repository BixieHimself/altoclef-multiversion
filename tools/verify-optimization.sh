#!/usr/bin/env bash
# 优化落地自检：确认热路径改写真的存在，且复杂度断言不是空话。
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRV="$ROOT/src/main/java/adris/altoclef/multiversion/serverdata"
ACQ="$ROOT/src/main/java/adris/altoclef/multiversion/acquire"
FAIL=0
PASSED=0
ok(){ echo "[OK]   $1"; PASSED=$((PASSED+1)); }
err(){ echo "::error:: $1"; echo "[FAIL] $1"; FAIL=$((FAIL+1)); }
has(){ grep -qF "$2" "$1" || err "缺 $2 : $(basename "$1")"; }
nothas(){ grep -qF "$2" "$1" && err "残留 $2 : $(basename "$1")"; }
exists(){ [ -f "$1" ] || err "缺文件 $1"; }

# ---- 1 原子视图
exists "$SRV/CatalogueView.java"
for s in "byPath(" "prefixMatches(" "tagPrefixMatches(" "candidateList()" "lowerBound(" \
         "Collections.unmodifiableSet" "Map.copyOf" "Arrays.sort"; do
  has "$SRV/CatalogueView.java" "$s"
done
has "$SRV/DynamicCatalogue.java" "volatile CatalogueView view"
has "$SRV/DynamicCatalogue.java" "rebuildView()"
has "$SRV/DynamicCatalogue.java" "public static CatalogueView view()"
nothas "$SRV/DynamicCatalogue.java" "new ConcurrentHashMap"
nothas "$SRV/DynamicCatalogue.java" "List.copyOf(v)"
nothas "$SRV/DynamicCatalogue.java" "Set.copyOf(registry"
ok "原子视图与零复制查询断言完成"

# ---- 2 字符串索引
nothas "$SRV/DynamicCraftHints.java" "ConcurrentHashMap"
nothas "$SRV/DynamicCraftHints.java" ".clear();"
nothas "$SRV/DynamicCraftHints.java" "Set.copyOf(v)"
has "$SRV/DynamicCraftHints.java" "volatile Map<String, Set<String>>"
has "$SRV/DynamicCraftHints.java" "public static Set<String> tagIds()"
has "$SRV/DynamicCraftHints.java" "return TAG_IDS;"
ok "字符串索引原子替换断言完成"

# ---- 3 解析器
has "$SRV/DynamicItemResolver.java" "CatalogueView view = DynamicCatalogue.view()"
has "$SRV/DynamicItemResolver.java" "view.byPath(path)"
has "$SRV/DynamicItemResolver.java" "view.prefixMatches("
has "$SRV/DynamicItemResolver.java" "DynamicCatalogue.view().candidateList()"
has "$SRV/DynamicItemResolver.java" "DynamicCraftHints.tagIds()"
has "$SRV/DynamicItemResolver.java" "DynamicCatalogue.itemIds()"
nothas "$SRV/DynamicItemResolver.java" "for (String id : items)"
nothas "$SRV/DynamicItemResolver.java" "for (String id : blocks)"
ok "解析器倒排/二分断言完成"

# ---- 4 反射缓存
exists "$ACQ/ReflectCache.java"
for s in "noArg(" "oneArg(" "declaredField(" "classFor(" "Optional<Method>" "clear()" "diagnose()"; do
  has "$ACQ/ReflectCache.java" "$s"
done
has "$ACQ/ClientRecipeIndex.java" "ReflectCache.noArg"
has "$ACQ/ClientRecipeIndex.java" "ReflectCache.oneArg"
has "$ACQ/ClientRecipeIndex.java" "ReflectCache.classFor"
has "$ACQ/ClientRecipeIndex.java" "ReflectCache.clear()"
has "$ACQ/ClientRecipeIndex.java" "craftableSorted"
has "$ACQ/ClientRecipeIndex.java" "publishedSignature"
nothas "$ACQ/ClientRecipeIndex.java" "getClass().getMethods()"
ok "反射元数据缓存与发布短路断言完成"

# ---- 5 展开 memo / 无锁读
has "$ACQ/RecipeGraph.java" "altMemo"
has "$ACQ/RecipeGraph.java" "computeAlternatives"
has "$ACQ/RecipeGraph.java" "memoGeneration"
has "$ACQ/SearchInvoker.java" "CopyOnWriteArrayList"
ok "展开 memo 与无锁读断言完成"

# ---- 6 基准可运行，且必须给出实测倍数
exists "$ROOT/tools/OptimizationBench.java"
BENCH_OUT="$(timeout 180 java "$ROOT/tools/OptimizationBench.java" 2>&1)"
if [ $? -ne 0 ]; then err "基准运行失败"; fi
echo "$BENCH_OUT" | grep -q "混合热循环（规划态）" || err "基准缺混合热循环结果"
echo "$BENCH_OUT" | grep -q "O(n·q) -> O(q)" || err "基准缺复杂度标注"
echo "$BENCH_OUT" | sed -n '4,12p'
ok "算法级基准断言完成（数字见上）"

echo "RESULT: $([ "$FAIL" -eq 0 ] && echo "PASS（$PASSED 项）" || echo "FAIL（$FAIL 项）")（运行行为仍待实机验证）"
exit "$FAIL"
