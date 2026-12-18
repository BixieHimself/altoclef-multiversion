#!/usr/bin/env python3
"""把某节点的 Baritone 未混淆 jar 合并进该节点的通用壳分片，使分片自包含。

背景（源仓库 README 口径）：上游需要同时复制两个 jar —— altoclef jar 与 baritone jar。
通用壳形态只交付一个 jar，因此必须把底座随分片一起带走；否则 1.21~26.3 任意版本安装后，
分片入口第一次引用 baritone.** 就会 NoClassDefFoundError。

合并策略（不改写任何 class，只做 zip 条目级合并）：
  - 分片条目优先，Baritone 条目在同名时跳过（避免覆盖 AltoClef 自己的类与资源）。
  - 跳过 Baritone 的签名文件、MANIFEST.MF 与 fabric.mod.json：分片不是独立 mod，
    不能让 Fabric Loader 把嵌套的 mod 元数据当第二份 mod 注册。
  - 保留 Baritone 的 mixin 配置/refmap/资源与全部 class，供分片 ClassLoader 读取。
  - 冲突条目逐条记录，输出 JSON 摘要（含两边条目数、跳过数、最终 sha256）。

失败语义：输入不是有效 jar、输出写不成、合并后条目为空 → 非 0 退出，绝不产出半截分片。
"""
from __future__ import annotations

import argparse
import hashlib
import json
import sys
import zipfile
from pathlib import Path

SKIP_EXACT = {
    "META-INF/MANIFEST.MF",
    "fabric.mod.json",
}
SKIP_SUFFIX = (".SF", ".RSA", ".DSA", ".EC")


def load(path: Path) -> tuple[zipfile.ZipFile, dict[str, bytes]]:
    if not path.is_file() or path.stat().st_size == 0:
        raise SystemExit(f"::error::embed-baritone 输入不存在或为空: {path}")
    try:
        z = zipfile.ZipFile(path)
    except zipfile.BadZipFile as e:
        raise SystemExit(f"::error::embed-baritone 输入不是有效 jar: {path}: {e}")
    entries: dict[str, bytes] = {}
    for info in z.infolist():
        if info.is_dir():
            continue
        try:
            entries[info.filename] = z.read(info.filename)
        except (zipfile.BadZipFile, OSError) as e:
            raise SystemExit(f"::error::embed-baritone 读取条目失败 {path}:{info.filename}: {e}")
    return z, entries


def should_skip(name: str) -> bool:
    if name in SKIP_EXACT:
        return True
    upper = name.upper()
    if upper.startswith("META-INF/") and upper.endswith(SKIP_SUFFIX):
        return True
    return False


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--adapter", required=True, help="该节点的 altoclef-adapter-<node>.jar")
    ap.add_argument("--baritone", required=True, help="该节点的 baritone-unoptimized-fabric-<node>.jar")
    ap.add_argument("--out", required=True, help="合并后的分片路径（可与 --adapter 相同，走临时文件原子替换）")
    ap.add_argument("--json", default="", help="可选：把合并摘要写成 JSON")
    args = ap.parse_args()

    adapter = Path(args.adapter)
    baritone = Path(args.baritone)
    out = Path(args.out)

    za, a_entries = load(adapter)
    zb, b_entries = load(baritone)
    za.close()
    zb.close()

    merged = dict(a_entries)
    conflicts: list[str] = []
    skipped: list[str] = []
    added = 0
    for name, data in b_entries.items():
        if should_skip(name):
            skipped.append(name)
            continue
        if name in merged:
            conflicts.append(name)
            continue
        merged[name] = data
        added += 1
    if not merged:
        raise SystemExit("::error::embed-baritone 合并后条目为空，拒绝产出")

    out.parent.mkdir(parents=True, exist_ok=True)
    tmp = out.with_name(out.name + ".embed.tmp")
    try:
        with zipfile.ZipFile(tmp, "w", compression=zipfile.ZIP_DEFLATED) as z:
            for name, data in merged.items():
                z.writestr(name, data)
    except OSError as e:
        raise SystemExit(f"::error::embed-baritone 写出失败 {tmp}: {e}")
    # 自校验：产出必须能作为 jar 打开且条目数与合并结果一致
    try:
        with zipfile.ZipFile(tmp) as z:
            names = [i.filename for i in z.infolist() if not i.is_dir()]
    except zipfile.BadZipFile as e:
        tmp.unlink(missing_ok=True)
        raise SystemExit(f"::error::embed-baritone 产出不是有效 jar: {e}")
    if len(names) != len(merged):
        tmp.unlink(missing_ok=True)
        raise SystemExit("::error::embed-baritone 产出条目数与合并结果不一致")
    tmp.replace(out)

    digest = hashlib.sha256(out.read_bytes()).hexdigest()
    summary = {
        "adapter": str(adapter),
        "baritone": str(baritone),
        "out": str(out),
        "adapterEntries": len(a_entries),
        "baritoneEntries": len(b_entries),
        "added": added,
        "conflicts": conflicts[:40],
        "conflictCount": len(conflicts),
        "skipped": skipped[:40],
        "finalEntries": len(merged),
        "sha256": digest,
    }
    print("[embed-baritone] " + json.dumps({k: v for k, v in summary.items()
                                           if k not in ("conflicts", "skipped")}, ensure_ascii=False))
    if conflicts:
        print("[embed-baritone] 同名条目（分片优先，已跳过 Baritone 侧）: " + ", ".join(conflicts[:12]))
    if args.json:
        Path(args.json).write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    sys.exit(main())
