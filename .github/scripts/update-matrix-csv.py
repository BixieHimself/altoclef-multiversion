#!/usr/bin/env python3
"""update-matrix-csv.py —— 只改 D 矩阵 CSV 的 4 个状态列 + 追加 probed_at/probe_commit。

纪律：只接受 nodes[*].selected == "remote" 且存在 available 证据的行写 available；
其余一律 self_build / unverified / blocked_by_policy 等原状态，绝不从 probes[*].status 反推 available。
"""
import argparse, csv, json, sys, datetime

ALLOWED = {"available", "missing", "blocked_by_policy", "access_controlled", "unreachable",
           "html_instead_of_artifact", "unverified", "self_build"}
STATUS_COLS = ["MiranCZ_maven_status", "official_release_status", "recommended_source", "fallback"]


def main() -> int:
    p = argparse.ArgumentParser()
    p.add_argument("--csv", required=True)
    p.add_argument("--json", required=True)
    p.add_argument("--out", required=True)
    a = p.parse_args()
    doc = json.load(open(a.json, encoding="utf-8"))
    if doc.get("result") != "pass" or not doc.get("controls", {}).get("all_ok"):
        print("probe not pass or controls failed: refuse to write matrix", file=sys.stderr)
        return 3
    nodes = doc.get("nodes", {})
    with open(a.csv, newline="", encoding="utf-8") as f:
        rows = list(csv.reader(f))
    if not rows:
        return 3
    header = rows[0]
    mc_col = next((i for i, h in enumerate(header) if h.strip().lower() in ("mc", "minecraft", "version", "节点")), 0)
    idx = {}
    for c in STATUS_COLS:
        idx[c] = header.index(c) if c in header else None
    for c in ("probed_at", "probe_commit"):
        if c not in header:
            header.append(c)
            for r in rows[1:]:
                r.append("")
    out_rows = [header]
    for r in rows[1:]:
        r = r + [""] * (len(header) - len(r))
        mc = r[mc_col].strip()
        n = nodes.get(mc)
        if n is None:
            out_rows.append(r)
            continue
        sel = n.get("selected")
        if sel not in ("remote", "self_build", "unverified"):
            print(f"{mc}: invalid selected={sel}", file=sys.stderr)
            return 3
        if sel == "remote":
            mir = "available" if n.get("mirancz") == "available" else "unverified"
            rel = "available" if n.get("official_release") == "available" else "unverified"
            if mir == "unverified" and rel == "unverified":
                print(f"{mc}: remote without available evidence: refuse", file=sys.stderr)
                return 3
            rec, fb = n.get("source", "remote"), "self_build"
        elif sel == "unverified":
            mir = rel = "unverified"
            rec, fb = "unverified", "unverified"
        else:
            mir = n.get("mirancz", "unverified")
            rel = n.get("official_release", "unverified")
            mir = mir if mir in ALLOWED else "unverified"
            rel = rel if rel in ALLOWED else "unverified"
            rec, fb = "self_build", "self_build_from_locked_branch"
        vals = {STATUS_COLS[0]: mir, STATUS_COLS[1]: rel, STATUS_COLS[2]: rec, STATUS_COLS[3]: fb}
        for c, v in vals.items():
            if idx.get(c) is not None:
                r[idx[c]] = v
        r[header.index("probed_at")] = doc.get("checked_at", "")
        r[header.index("probe_commit")] = (doc.get("commit") or "")[:12]
        out_rows.append(r)
    with open(a.out, "w", newline="", encoding="utf-8") as f:
        csv.writer(f).writerows(out_rows)
    print(f"wrote {a.out}: {len(out_rows)-1} rows")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
