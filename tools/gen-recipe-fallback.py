#!/usr/bin/env python3
"""gen-recipe-fallback.py —— 从本地 MC client/server jar 导出原版配方 JSON 离线保底清单。

不联网、不下载 jar：--jar 指向 versions/<ver>/<ver>.jar（或任意含
data/minecraft/recipe/ 的 jar / 目录）。1.21 起目录为单数 recipe/，
1.20.4 及以前为 recipes/，两者都自动识别。

产物：--out-dir/recipe-fallback-<mc>.json，字段与门面
FacadeTypes.RecipeEntry 逐项对齐（RecipeSnapshotBuilder.fromFallbackJson 的解析口径一致）：

    {
      "schema": "altoclef.recipe-fallback/1",
      "mc": "26.3", "node": 26030, "group": "modern",
      "warning": "离线保底，非运行时真值：配方 ID 来自 jar 内文件名，不是服务端下发的真实 ID；
                  1.21.2+ 服务端专有配方/数据包覆盖均不在此清单内，hasTrustedIds() 恒 false。",
      "sourceJar": "...", "sourceJarSha256": "...",
      "recipeRoot": "data/minecraft/recipe/",
      "generatedAt": "...", "fileCount": N, "entryCount": N,
      "sha256": "<本文件 recipes 数组规范化序列化后的 sha256>",
      "entries": [ {id, networkRecipeId:null, type, ingredientIds, outputId, outputCount,
                    displayName:"", unresolvedIngredients:[]} ]
    }

ingredient 四种形态全部支持：ID 字符串、"#tag"、内联对象 {"item"|"tag"|"ingredient":...}、
混合数组（数组内可再含上述任意形态，26.3 的 strict/loose 包装也能剥开）。
result 支持 id（26.x）/ item（旧版）字符串或对象 + 可选 count + components（只记录不解释）。
cooking 类（smelting/blasting/smoking/campfire_cooking）26.3 起 cookingtime 必填：
缺失时按各类型默认（smelting/blasting/smoking 200，campfire_cooking 100）补齐并计入
normalizations，绝不静默丢弃整条配方。

用法示例：
  python3 tools/gen-recipe-fallback.py --jar versions/26.3/26.3.jar --mc 26.3 --out-dir build/recipe-fallback
  python3 tools/gen-recipe-fallback.py --jar versions/1.21.1/1.21.1-client.jar --mc 1.21.1 --list-only

退出码：0 成功；1 运行失败（jar 内无配方目录、JSON 全解析失败等）；2 参数错误。
"""

from __future__ import annotations

import argparse
import datetime as _dt
import hashlib
import json
import os
import sys
import zipfile
from pathlib import Path
from typing import Any

SCHEMA = "altoclef.recipe-fallback/1"

# 与 universal/RuntimeVersion 的 nodeVersion 逐字一致（未列出的版本 --node 可手动给）
NODE_BY_MC = {
    "1.21.1": 12101, "1.21.3": 12103, "1.21.4": 12104, "1.21.5": 12105,
    "1.21.8": 12108, "1.21.10": 12110, "1.21.11": 12111,
    "26.1": 26010, "26.2": 26020, "26.3": 26030,
}
GROUP_BY_NODE = lambda n: "legacy" if n < 26010 else "modern"

RECIPE_ROOTS = ("data/minecraft/recipe/", "data/minecraft/recipes/")
COOKING_DEFAULT_TICKS = {
    "minecraft:smelting": 200,
    "minecraft:blasting": 200,
    "minecraft:smoking": 200,
    "minecraft:campfire_cooking": 100,
}
COOKING_TYPE_SUFFIXES = tuple(k.split(":")[1] for k in COOKING_DEFAULT_TICKS)

WARNING = (
    "离线保底，非运行时真值：配方 ID 来自 jar 内文件名而非服务端下发，RecipeEntry.hasTrustedIds() "
    "恒 false；1.21.2+ 配方存于服务端、vanilla 只同步展示数据，服务端数据包覆盖/自定义配方/JEI 与 "
    "fabric:recipe_sync 下发的配方均不在此清单内。仅用于断网、服务端未装同步模组时的本地兜底。"
)


def die_args(parser: argparse.ArgumentParser, msg: str) -> "NoReturn":
    parser.error(msg)


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def normalize_id(value: str, default_ns: str = "minecraft") -> str:
    v = value.strip()
    if v.startswith("#"):
        inner = v[1:]
        return "#" + (inner if ":" in inner else f"{default_ns}:{inner}")
    return v if ":" in v else f"{default_ns}:{v}"


def collect_ingredient(node: Any, out: list[str], unresolved: list[str]) -> None:
    """递归展开 ingredient 的四种形态，顺序与 RecipeSnapshotBuilder.collectJsonIds 一致。"""
    if node is None:
        return
    if isinstance(node, list):
        for child in node:
            collect_ingredient(child, out, unresolved)
        return
    if isinstance(node, str):
        if node.startswith("#") or ":" in node:
            out.append(normalize_id(node))
        elif node:
            unresolved.append(node)
        return
    if isinstance(node, dict):
        # 26.3 的 {strict: ...} / {loose: ...} 包装
        for wrapper in ("strict", "loose"):
            if wrapper in node:
                collect_ingredient(node[wrapper], out, unresolved)
        for key in ("item", "tag"):
            if key in node and isinstance(node[key], str):
                raw = node[key]
                out.append(normalize_id("#" + raw) if key == "tag" else normalize_id(raw))
        if "ingredient" in node:
            collect_ingredient(node["ingredient"], out, unresolved)
        return
    unresolved.append(repr(node))


def parse_result(root: dict[str, Any], normalizations: list[str], name: str) -> tuple[str | None, int, dict[str, Any] | None]:
    result = root.get("result")
    components: dict[str, Any] | None = None
    if isinstance(result, str):
        return normalize_id(result), 1, None
    if not isinstance(result, dict):
        # 例如 crafting 特例无 result 的损坏数据：保留 outputId=null，不伪造
        normalizations.append(f"{name}: result 缺失或非对象，outputId=null")
        return None, 1, None
    raw_id = result.get("id", result.get("item"))
    output_id = normalize_id(raw_id) if isinstance(raw_id, str) else None
    count = result.get("count", 1)
    try:
        count = max(1, int(count))
    except (TypeError, ValueError):
        normalizations.append(f"{name}: count 非法({count!r})，按 1 处理")
        count = 1
    components = result.get("components")
    if components is not None and not isinstance(components, dict):
        normalizations.append(f"{name}: components 非对象，原样保留不解释")
    return output_id, count, components


def parse_entry(name: str, text: str, normalizations: list[str]) -> dict[str, Any] | None:
    try:
        root = json.loads(text)
    except (json.JSONDecodeError, UnicodeDecodeError) as exc:
        normalizations.append(f"{name}: JSON 解析失败({exc.__class__.__name__})，跳过")
        return None
    if not isinstance(root, dict):
        normalizations.append(f"{name}: 顶层非对象，跳过")
        return None

    recipe_id = name[:-5] if name.endswith(".json") else name
    if ":" not in recipe_id:
        recipe_id = "minecraft:" + recipe_id
    rtype = root.get("type", "minecraft:crafting_shaped")
    if isinstance(rtype, str) and ":" not in rtype:
        rtype = "minecraft:" + rtype

    ingredients: list[str] = []
    unresolved: list[str] = []
    ing = root.get("ingredients", root.get("ingredient"))
    if ing is None and isinstance(root.get("key"), dict):
        # shaped 配方的成分在 key{符号: ingredient} 里，按 key 顺序展开（与 Java 侧 collectJsonIds 对齐）
        ing = list(root["key"].values())
        normalizations.append(f"{name}: ingredient 取自 shaped key（无 ingredients/ingredient 字段）")
    collect_ingredient(ing, ingredients, unresolved)
    # 保序去重（与 Java List.copyOf 口径一致，不排序，便于对照 jar 内顺序）
    ingredients = list(dict.fromkeys(ingredients))

    output_id, output_count, components = parse_result(root, normalizations, name)
    if components is not None:
        normalizations.append(f"{name}: result.components 已保留在 resultComponents，RecipeEntry 无对应字段")

    # cookingtime 必填兼容（26.3+）：缺失补默认并标注，不丢配方
    cookingtime = root.get("cookingtime")
    if any(rtype.endswith(":" + s) for s in COOKING_TYPE_SUFFIXES):
        default = COOKING_DEFAULT_TICKS.get(rtype, 200)
        if cookingtime is None:
            normalizations.append(f"{name}: cookingtime 缺失，按 {rtype} 默认 {default} tick 补齐（26.3 必填）")
            cookingtime = default
        else:
            try:
                cookingtime = int(cookingtime)
            except (TypeError, ValueError):
                normalizations.append(f"{name}: cookingtime 非法，按 {default} 处理")
                cookingtime = default

    entry: dict[str, Any] = {
        "id": recipe_id,
        "networkRecipeId": None,
        "type": rtype,
        "ingredientIds": ingredients,
        "outputId": output_id,
        "outputCount": output_count,
        "displayName": "",
        "unresolvedIngredients": unresolved,
    }
    if cookingtime is not None:
        entry["cookingtime"] = cookingtime
    if components is not None:
        entry["resultComponents"] = components
    return entry


def read_recipes(jar: Path) -> tuple[list[tuple[str, str]], str, int]:
    """返回 [(jar内路径, 文本)], 实际使用的 recipe 根, 文件数。支持 jar 与目录。"""
    if jar.is_dir():
        root = next((r for r in RECIPE_ROOTS if (jar / r).is_dir()), None)
        if root is None:
            raise RuntimeError(f"目录内找不到 data/minecraft/recipe 或 recipes: {jar}")
        files = sorted((jar / root).rglob("*.json"))
        return [(str(p.relative_to(jar / root)), p.read_text(encoding="utf-8")) for p in files], root, len(files)
    if not zipfile.is_zipfile(jar):
        raise RuntimeError(f"不是合法 jar/zip: {jar}")
    with zipfile.ZipFile(jar) as zf:
        names = zf.namelist()
        root = next((r for r in RECIPE_ROOTS if any(n.startswith(r) for n in names)), None)
        if root is None:
            raise RuntimeError(f"jar 内找不到 {RECIPE_ROOTS}: {jar}")
        members = sorted(n for n in names if n.startswith(root) and n.endswith(".json") and not n.endswith("/"))
        out = []
        for n in members:
            rel = n[len(root):]
            try:
                out.append((rel, zf.read(n).decode("utf-8")))
            except UnicodeDecodeError:
                out.append((rel, ""))
        return out, root, len(members)


def build_parser() -> argparse.ArgumentParser:
    p = argparse.ArgumentParser(
        prog="gen-recipe-fallback.py",
        description="从本地 MC jar 导出离线原版配方保底 JSON（不联网、不下载 jar），字段对齐 RecipeSnapshotApi.RecipeEntry。",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog=__doc__.split("用法示例：", 1)[-1],
    )
    p.add_argument("--jar", required=True, metavar="PATH",
                   help="必填：本地 client/server jar（或已解包目录），内含 data/minecraft/recipe/")
    p.add_argument("--mc", required=True, metavar="VER",
                   help="必填：MC 版本串，如 1.21.1 / 26.3（决定输出名 recipe-fallback-<mc>.json 与 node）")
    p.add_argument("--node", type=int, default=None, metavar="N",
                   help="覆盖 nodeVersion（默认按 --mc 查表，如 26.3 -> 26030）")
    p.add_argument("--out-dir", default="build/recipe-fallback", metavar="DIR",
                   help="输出目录（默认 build/recipe-fallback），按版本分目录存放")
    p.add_argument("--versioned-dir", action="store_true",
                   help="额外按版本分目录：<out-dir>/<mc>/recipe-fallback-<mc>.json（CI 多版本汇总用）")
    p.add_argument("--list-only", action="store_true",
                   help="只列出 jar 内配方文件与解析摘要，不写文件")
    p.add_argument("--indent", type=int, default=2, help="输出 JSON 缩进（默认 2，0 为紧凑）")
    return p


def main(argv: list[str] | None = None) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)
    if not args.jar:
        die_args(parser, "--jar 不能为空")
    if not args.mc:
        die_args(parser, "--mc 不能为空")
    jar = Path(args.jar).expanduser()
    if not jar.exists():
        print(f"error: --jar 不存在: {jar}", file=sys.stderr)
        return 2
    node = args.node if args.node is not None else NODE_BY_MC.get(args.mc)
    if node is None:
        print(f"error: 未知 --mc {args.mc!r}，请用 --node 显式给 nodeVersion（如 26030）", file=sys.stderr)
        return 2

    try:
        raw, recipe_root, file_count = read_recipes(jar)
    except RuntimeError as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 1

    normalizations: list[str] = []
    entries: list[dict[str, Any]] = []
    for name, text in raw:
        e = parse_entry(name, text, normalizations)
        if e is not None:
            entries.append(e)
    if not entries and file_count:
        print("error: jar 内有配方文件但全部解析失败，拒绝产出空保底清单", file=sys.stderr)
        return 1

    entries.sort(key=lambda e: (e["id"] or ""))
    canonical = json.dumps(entries, ensure_ascii=False, sort_keys=True, separators=(",", ":"))
    jar_sha = sha256_file(jar) if jar.is_file() else ""

    doc: dict[str, Any] = {
        "schema": SCHEMA,
        "mc": args.mc,
        "node": node,
        "group": GROUP_BY_NODE(node),
        "warning": WARNING,
        "sourceJar": str(jar.resolve()),
        "sourceJarSha256": jar_sha,
        "recipeRoot": recipe_root,
        "generatedAt": _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds"),
        "fileCount": file_count,
        "entryCount": len(entries),
        "sha256": sha256_bytes(canonical.encode("utf-8")),
        "sha256Note": "entries 按 id 排序后 sort_keys+无空格序列化的 sha256，用于 CI 比对同版本 jar 是否漂移",
        "normalizations": normalizations,
        "entries": entries,
    }

    if args.list_only:
        print(f"[jar] {jar}  sha256={jar_sha[:16]}…  root={recipe_root}")
        print(f"[配方文件] {file_count}  [有效 RecipeEntry] {len(entries)}  [规范化处理] {len(normalizations)}")
        for e in entries[:10]:
            print(f"  {e['id']}  type={e['type']}  out={e['outputId']}x{e['outputCount']}  ing={e['ingredientIds']}")
        if len(entries) > 10:
            print(f"  … 其余 {len(entries) - 10} 条略（去掉 --list-only 写全量）")
        for n in normalizations[:10]:
            print(f"  [norm] {n}")
        return 0

    out_dir = Path(args.out_dir).expanduser()
    if args.versioned_dir:
        out_dir = out_dir / args.mc
    out_dir.mkdir(parents=True, exist_ok=True)
    out_file = out_dir / f"recipe-fallback-{args.mc}.json"
    indent = args.indent if args.indent > 0 else None
    out_file.write_text(json.dumps(doc, ensure_ascii=False, indent=indent) + "\n", encoding="utf-8")
    written_sha = sha256_file(out_file)
    print(f"[OK] {out_file}")
    print(f"  mc={args.mc} node={node} group={doc['group']} root={recipe_root}")
    print(f"  fileCount={file_count} entryCount={len(entries)} normalizations={len(normalizations)}")
    print(f"  entries.sha256={doc['sha256']}")
    print(f"  output.sha256={written_sha}")
    print("  注意：离线保底，非运行时真值；1.21.2+ 服务端专有配方不在清单内，hasTrustedIds()=false")
    return 0


if __name__ == "__main__":
    sys.exit(main())
