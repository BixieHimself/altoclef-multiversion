#!/usr/bin/env python3
"""从 Loom 产出的官方 tiny v2 映射自动生成 preprocessor ExtraMapping 条目。

用途：**仅在** `:1.21.11:preprocessCode` 报 `Failed to find mapping for ...` 时，
按真实映射数据补极少数自动对齐失败的符号，禁止手工推断/猜测名字。

输入是两个 tiny v2 文件（由 PreprocessPlugin 从 Loom 的 mappings 配置生成，路径可从
`--info` 日志的 generateSourceMappings / generateDestinationMappings 任务取得）：
  --src   Yarn(1.21.10) 侧，含 intermediary + named 命名空间
  --dst   Mojmap(1.21.11) 侧，含 intermediary + official/named 命名空间

两端通过共同的 intermediary 命名空间对齐（与 ExtraMapping.resolve 的 sharedNamespace 一致）。
输出格式为 ExtraMapping 解析器的行格式：
  类改名        旧FQN 新FQN
  方法改名      接收者FQN old() new()
  字段改名      接收者FQN oldField newField

默认只输出「两端 named 名不一致且能在 intermediary 对齐」的条目；这类条目通常已被
resolve 自动处理，所以真正需要挂回 link 的只有 --unmatched 模式列出的、在 dst 侧
按 intermediary 找不到对应类的符号。
"""
import argparse
import sys
from pathlib import Path


def parse_tiny(path: Path):
    """返回 (namespaces, classes)，classes: intermediary -> {name, fields, methods}。"""
    lines = path.read_text(encoding="utf-8").splitlines()
    if not lines or not lines[0].startswith("tiny\t2\t"):
        raise ValueError(f"{path}: 不是 tiny v2 文件")
    ns = lines[0].split("\t")[2:]
    if "intermediary" not in ns:
        raise ValueError(f"{path}: 缺少 intermediary 命名空间，实际={ns}")
    inter_id = ns.index("intermediary")
    named_ids = [i for i, n in enumerate(ns) if n not in ("intermediary", "official")]
    if not named_ids:
        named_ids = [i for i, n in enumerate(ns) if n == "named"]
    if not named_ids:
        raise ValueError(f"{path}: 无 named 命名空间")
    named_id = named_ids[0]

    classes = {}
    cur = None
    for raw in lines[1:]:
        if not raw:
            continue
        parts = raw.split("\t")
        indent = len(parts) - len(parts.lstrip(["\t"])) if False else (len(raw) - len(raw.lstrip("\t")))
        p = [x for x in parts if x != ""] if False else raw.lstrip("\t").split("\t")
        kind = p[0]
        if indent == 1 and kind == "c":
            inter = p[1]
            names = p[2:]
            cur = classes.setdefault(inter, {"inter": inter, "named": names[named_id - 1] if named_id - 1 < len(names) else None,
                                             "fields": {}, "methods": {}})
        elif indent == 2 and kind == "f" and cur is not None:
            names = p[3:]
            cur["fields"][p[1]] = {"desc": p[1], "named": names[named_id - 1] if named_id - 1 < len(names) else None}
        elif indent == 2 and kind == "m" and cur is not None:
            names = p[3:]
            cur["methods"][(p[1], p[2])] = {"named": names[named_id - 1] if named_id - 1 < len(names) else None}
    return ns, classes


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--src", type=Path, required=True, help="源侧 tiny v2")
    ap.add_argument("--dst", type=Path, required=True, help="目标侧 tiny v2")
    ap.add_argument("--unmatched", action="store_true", help="只列 dst 侧无法按 intermediary 对齐的类")
    ap.add_argument("--out", type=Path, help="写入文件（默认 stdout）")
    a = ap.parse_args()

    src_ns, src = parse_tiny(a.src)
    dst_ns, dst = parse_tiny(a.dst)
    print(f"# src namespaces={src_ns} classes={len(src)}", file=sys.stderr)
    print(f"# dst namespaces={dst_ns} classes={len(dst)}", file=sys.stderr)

    out = []
    if a.unmatched:
        missing = [c["named"] for k, c in src.items() if k not in dst and c["named"]]
        out.append(f"# 源侧有、目标侧按 intermediary 找不到的类（{len(missing)} 个），需人工核实后补类改名")
        for n in sorted(x for x in missing if x):
            out.append(f"# {n} -> ???")
    else:
        out.append("# 由官方 tiny v2 生成；两端按 intermediary 对齐，仅列 named 名不一致者")
        out.append("# 格式：类改名 / 方法改名 / 字段改名；写入前逐条核对，禁止猜测")
        n = 0
        for inter, sc in src.items():
            dc = dst.get(inter)
            if dc is None or not sc["named"] or not dc["named"]:
                continue
            if sc["named"] == dc["named"]:
                continue
            out.append(f"{sc['named']} {dc['named']}")
            n += 1
        print(f"# 类改名 {n} 条", file=sys.stderr)

    text = "\n".join(out) + "\n"
    if a.out:
        a.out.write_text(text, encoding="utf-8")
        print(f"# 已写入 {a.out}", file=sys.stderr)
    else:
        sys.stdout.write(text)


if __name__ == "__main__":
    main()
