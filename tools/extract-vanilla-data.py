#!/usr/bin/env python3
"""从当前游戏 jar 抽取「版本化、机器可读、零写死」的原版数据索引。

用户口径：每个版本的大量信息（结构含哪些方块、实体掉落、合成配方）在维基上很准很全，
但维基页面不是构建期/运行期能直接消费的格式。真正对齐版本且随 jar 自动更新的来源是
client.jar 自带的三份数据包：
  data/minecraft/recipe/**.json          （1.21+ 为单数目录；1.21.2+ 原料是裸字符串/#tag/数组）
  data/minecraft/loot_table/entities/**.json
  data/minecraft/structure/**.nbt        （GZip NBT，palette/palettes 里是方块状态 Name）

本脚本只做抽取与归一化，产出 vanilla-data/index.json 供壳 jar 注入；不猜、不补、不写死任何 ID。
结构模板给出的是「该结构类型可能包含哪些方块」，不是「世界上某个坐标的方块一定由结构生成」，
后者必须由 StructureProvenanceGuard 另行证明（见 Java 侧）。

用法：
  python3 tools/extract-vanilla-data.py --jar <client-or-server.jar> --mc 1.21.11 \
      --out-dir build/universal-staging/vanilla-data
  python3 tools/extract-vanilla-data.py --jar ... --mc ... --out-dir ... --json diag/extract.json

失败语义：jar 无效 / 三类数据全缺 / 输出写不成 -> 非 0；单条坏 JSON/NBT 逐条告警并跳过。
"""
from __future__ import annotations

import argparse
import gzip
import io
import json
import re
import struct
import sys
import zipfile
from pathlib import Path

TAG_END = 0
TAG_BYTE = 1
TAG_SHORT = 2
TAG_INT = 3
TAG_LONG = 4
TAG_FLOAT = 5
TAG_DOUBLE = 6
TAG_BYTE_ARRAY = 7
TAG_STRING = 8
TAG_LIST = 9
TAG_COMPOUND = 10
TAG_INT_ARRAY = 11
TAG_LONG_ARRAY = 12


class NbtReader:
    """最小 NBT 读取器：只为取结构模板 palette 的方块状态 Name，不实现完整语义。"""

    def __init__(self, data: bytes):
        self.b = io.BytesIO(data)

    def read(self, n: int) -> bytes:
        v = self.b.read(n)
        if len(v) != n:
            raise ValueError("NBT 意外结束")
        return v

    def u1(self) -> int:
        return self.read(1)[0]

    def i2(self) -> int:
        return struct.unpack(">h", self.read(2))[0]

    def i4(self) -> int:
        return struct.unpack(">i", self.read(4))[0]

    def string(self) -> str:
        return self.read(struct.unpack(">H", self.read(2))[0]).decode("utf-8", "replace")

    def payload(self, tag: int):
        if tag == TAG_BYTE:
            return self.u1()
        if tag == TAG_SHORT:
            return self.i2()
        if tag == TAG_INT:
            return self.i4()
        if tag == TAG_LONG:
            return struct.unpack(">q", self.read(8))[0]
        if tag == TAG_FLOAT:
            return struct.unpack(">f", self.read(4))[0]
        if tag == TAG_DOUBLE:
            return struct.unpack(">d", self.read(8))[0]
        if tag == TAG_BYTE_ARRAY:
            return self.read(self.i4())
        if tag == TAG_STRING:
            return self.string()
        if tag == TAG_LIST:
            inner = self.u1()
            n = self.i4()
            return [self.payload(inner) for _ in range(max(0, min(n, 1_000_000)))]
        if tag == TAG_COMPOUND:
            out = {}
            while True:
                t = self.u1()
                if t == TAG_END:
                    return out
                name = self.string()
                out[name] = self.payload(t)
        if tag == TAG_INT_ARRAY:
            return [self.i4() for _ in range(self.i4())]
        if tag == TAG_LONG_ARRAY:
            return [struct.unpack(">q", self.read(8))[0] for _ in range(self.i4())]
        raise ValueError(f"未知 NBT tag {tag}")

    def root(self):
        t = self.u1()
        if t == TAG_END:
            return {}
        self.string()
        return self.payload(t)


def log(*a):
    print(*a, flush=True)


def ingredient_ids(v) -> list[str]:
    """1.21.2+ 的 ingredient：裸 ID / #tag / 数组；1.21~1.21.1 的 {item:}/{tag:} 也兼容。"""
    if isinstance(v, str):
        return [v]
    if isinstance(v, list):
        out = []
        for x in v:
            out.extend(ingredient_ids(x))
        return out
    if isinstance(v, dict):
        for k in ("item", "tag", "id"):
            if isinstance(v.get(k), str):
                return [("#" + v[k]) if k == "tag" else v[k]]
    return []


def result_of(obj: dict):
    r = obj.get("result")
    if isinstance(r, str):
        return r, 1
    if isinstance(r, dict):
        rid = r.get("id") or r.get("item")
        return rid, int(r.get("count") or 1)
    return None, 0


def flatten_shaped(obj: dict) -> list[str]:
    keys = obj.get("key") or {}
    out: list[str] = []
    for row in obj.get("pattern") or []:
        for ch in row:
            if ch == " ":
                continue
            out.extend(ingredient_ids(keys.get(ch)))
    return out


def extract_recipes(z: zipfile.ZipFile) -> dict:
    rows = []
    names = [n for n in z.namelist()
             if re.match(r"data/minecraft/(recipe|recipes)/.+\.json$", n)]
    for n in names:
        try:
            obj = json.loads(z.read(n))
        except (json.JSONDecodeError, UnicodeDecodeError) as e:
            log(f"::warning::坏配方 JSON {n}: {e}")
            continue
        rid = "minecraft:" + n.rsplit("/", 1)[-1][:-5]
        rtype = str(obj.get("type") or "")
        result, count = result_of(obj)
        if not result:
            continue
        if rtype.endswith("crafting_shaped"):
            ing = flatten_shaped(obj)
        elif rtype.endswith("crafting_shapeless"):
            ing = []
            for v in obj.get("ingredients") or []:
                ing.extend(ingredient_ids(v))
        elif rtype.endswith("crafting_transmute"):
            ing = ingredient_ids(obj.get("input")) + ingredient_ids(obj.get("material"))
        elif rtype.endswith("smelting") or rtype.endswith("blasting") \
                or rtype.endswith("smoking") or rtype.endswith("campfire_cooking"):
            ing = ingredient_ids(obj.get("ingredient"))
        elif rtype.endswith("stonecutting"):
            ing = ingredient_ids(obj.get("ingredient"))
        elif rtype.endswith("smithing_transform") or rtype.endswith("smithing_trim"):
            ing = sum((ingredient_ids(obj.get(k)) for k in ("template", "base", "addition")), [])
        else:
            ing = []
        rows.append({
            "id": rid,
            "type": rtype,
            "output": result if ":" in str(result) else "minecraft:" + str(result),
            "count": max(1, count),
            "ingredients": sorted(set(i for i in ing if i)),
            "category": obj.get("category") or "",
            "group": obj.get("group") or "",
        })
    rows.sort(key=lambda r: r["id"])
    return {"count": len(rows), "rows": rows}


def walk_items(node, out: set[str]) -> None:
    """递归捞战利品表 JSON 里的 item 名（只用于「该实体可能掉什么」，不模拟概率）。"""
    if isinstance(node, dict):
        for k, v in node.items():
            if k in ("name", "item", "id") and isinstance(v, str) and (":" in v or "/" not in v):
                if not v.startswith("minecraft:"):
                    v = "minecraft:" + v
                if not any(x in v for x in ("loot_table", "recipe", "advancement")):
                    out.add(v)
            else:
                walk_items(v, out)
    elif isinstance(node, list):
        for v in node:
            walk_items(v, out)


def loot_rel(n: str) -> str:
    marker = "loot_table/" if "loot_table/" in n else "loot_tables/"
    return n.split(marker, 1)[1][:-5]


def extract_entity_drops(z: zipfile.ZipFile) -> dict:
    """entities/<entity>/<variant>.json 归并为同一实体（羊的 16 种颜色是变体，不是 16 种实体）。"""
    names = [n for n in z.namelist()
             if re.match(r"data/minecraft/(loot_table|loot_tables)/entities/.+\.json$", n)]
    grouped: dict[str, set[str]] = {}
    tables: dict[str, set[str]] = {}
    for n in names:
        try:
            obj = json.loads(z.read(n))
        except (json.JSONDecodeError, UnicodeDecodeError) as e:
            log(f"::warning::坏战利品表 {n}: {e}")
            continue
        rel = loot_rel(n).split("/", 1)[1]  # remove "entities/"
        eid = rel.split("/", 1)[0] if "/" in rel else rel
        items: set[str] = set()
        walk_items(obj, items)
        grouped.setdefault(eid, set()).update(items)
        tables.setdefault(eid, set()).add("minecraft:" + loot_rel(n))
    rows = [{"entity": "minecraft:" + e, "lootTables": sorted(tables[e]), "items": sorted(grouped[e])}
            for e in sorted(grouped)]
    return {"count": len(rows), "rows": rows, "variantFileCount": len(names)}


def extract_chest_loot(z: zipfile.ZipFile) -> dict:
    """结构容器战利品表：只列 item 名，不模拟概率；用于"结构近且有需要的东西"的战利品证据。"""
    names = [n for n in z.namelist()
             if re.match(r"data/minecraft/(loot_table|loot_tables)/chests/.+\.json$", n)]
    rows = []
    for n in names:
        try:
            obj = json.loads(z.read(n))
        except (json.JSONDecodeError, UnicodeDecodeError) as e:
            log(f"::warning::坏箱子战利品表 {n}: {e}")
            continue
        items: set[str] = set()
        walk_items(obj, items)
        rows.append({
            "lootTable": "minecraft:" + loot_rel(n),
            # 家族 = chests 下第一段（village / ancient_city / ...），用于与结构 ID 关联
            "family": loot_rel(n).split("/", 1)[1].split("/", 1)[0],
            "items": sorted(items),
        })
    rows.sort(key=lambda r: r["lootTable"])
    return {"count": len(rows), "rows": rows}


def palette_names(root: dict) -> set[str]:
    out: set[str] = set()

    def take(p):
        if isinstance(p, dict):
            n = p.get("Name")
            if isinstance(n, str):
                out.add(n if ":" in n else "minecraft:" + n)
        elif isinstance(p, list):
            for x in p:
                take(x)

    take(root.get("palette"))
    palettes = root.get("palettes")
    if isinstance(palettes, list):
        for p in palettes:
            take(p)
    return out


def extract_structures(z: zipfile.ZipFile) -> dict:
    rows = []
    names = [n for n in z.namelist()
             if re.match(r"data/minecraft/(structure|structures)/.+\.nbt$", n)]
    grouped: dict[str, set[str]] = {}
    for n in names:
        try:
            raw = z.read(n)
            try:
                data = gzip.decompress(raw)
            except (OSError, gzip.BadGzipFile):
                data = raw
            root = NbtReader(data).root()
            if not isinstance(root, dict):
                continue
            blocks = palette_names(root)
            # 结构家族 = 顶层目录（ancient_city / village / pillager_outpost ...）
            rel = n.split("structure" if "/structure/" in n else "structures", 1)[1].lstrip("/")
            family = rel.split("/", 1)[0] if "/" in rel else rel[:-4]
            grouped.setdefault(family, set()).update(blocks)
        except Exception as e:  # noqa: BLE001 - 单文件损坏不应阻断整包
            log(f"::warning::结构模板解析失败 {n}: {e}")
            continue
    for family, blocks in sorted(grouped.items()):
        rows.append({
            "structure": "minecraft:" + family,
            "blocks": sorted(b for b in blocks if b),
            "templateFiles": sum(1 for n in names
                                 if (n.split("structure" if "/structure/" in n else "structures", 1)[1]
                                     .lstrip("/").split("/", 1)[0]) == family),
        })
    return {"count": len(rows), "rows": rows, "templateFileCount": len(names)}


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--jar", required=True)
    ap.add_argument("--mc", required=True)
    ap.add_argument("--out-dir", required=True)
    ap.add_argument("--json", default="")
    args = ap.parse_args()

    jar = Path(args.jar)
    out = Path(args.out_dir)
    if not jar.is_file():
        log(f"::error::jar 不存在: {jar}")
        return 1
    try:
        z = zipfile.ZipFile(jar)
    except zipfile.BadZipFile as e:
        log(f"::error::不是有效 jar: {jar}: {e}")
        return 1

    recipes = extract_recipes(z)
    drops = extract_entity_drops(z)
    chests = extract_chest_loot(z)
    structures = extract_structures(z)
    log(f"[extract] {args.mc}: recipes={recipes['count']} entityLootTables={drops['count']} "
        f"chestLootTables={chests['count']} structureFamilies={structures['count']} "
        f"templates={structures['templateFileCount']}")

    if recipes["count"] == 0 and drops["count"] == 0 and structures["count"] == 0:
        log("::error::jar 内三类数据全缺（不是游戏 jar 或目录布局已变化），拒绝产出空索引")
        return 1

    index = {
        "schema": "altoclef-vanilla-data-1",
        "mc": args.mc,
        "sourceJar": jar.name,
        "note": "由 tools/extract-vanilla-data.py 从游戏 jar 抽取；结构模板只描述『该类型可能含哪些方块』，"
                "不构成某个坐标由结构生成的证据。配方与战利品表以服务器实际下发为准，本索引仅作版本化参照。",
        "recipes": recipes,
        "entityDrops": drops,
        "chestLoot": chests,
        "structures": structures,
    }
    out.mkdir(parents=True, exist_ok=True)
    # 通用壳单 jar 内带 10 个节点的版本化索引；运行期按当前节点加载 index-<mc>.json，
    # 不用一份"代表版本"的数据去糊 1.21~26.3 的全部配方/结构差异。
    safe_mc = re.sub(r"[^0-9A-Za-z._-]", "_", args.mc)
    target = out / f"index-{safe_mc}.json"
    target.write_text(json.dumps(index, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    log("[extract] -> " + str(target))
    if args.json:
        p = Path(args.json)
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(json.dumps({
            "mc": args.mc, "jar": str(jar), "index": str(target),
            "recipes": recipes["count"], "entityDrops": drops["count"],
            "chestLoot": chests["count"],
            "structures": structures["count"], "templates": structures["templateFileCount"],
        }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    sys.exit(main())
