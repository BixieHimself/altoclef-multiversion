#!/usr/bin/env python3
# .github/scripts/stage-release.py —— 汇总 10 个 altoclef jar + SHA256SUMS + BUILD-info.json，渲染两段式 release body
# 用法：python3 stage-release.py --dist dist --probe probe/probe.json --tag v0.19-mv1 --out release [--baritone-dir baritone-maven]
import argparse, hashlib, json, os, shutil, sys, datetime

NODES = ["1.21.1", "1.21.3", "1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11", "26.1", "26.2", "26.3"]
MODERN = {"26.1", "26.2", "26.3"}


def main() -> int:
    p = argparse.ArgumentParser()
    p.add_argument("--dist", required=True)
    p.add_argument("--probe", required=True)
    p.add_argument("--tag", required=True)
    p.add_argument("--out", default="release")
    p.add_argument("--baritone-dir", default="")
    p.add_argument("--commit", default=os.environ.get("GITHUB_SHA", ""))
    p.add_argument("--run-url", default="")
    a = p.parse_args()
    os.makedirs(a.out, exist_ok=True)
    probe = json.load(open(a.probe, encoding="utf-8")) if os.path.exists(a.probe) else {}
    problems = []
    assets, verified, pending = [], [], []
    info = {
        "schema": "altoclef.release/1", "tag": a.tag, "commit": a.commit[:12],
        "built_at": datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "nodes": {}, "probe_result": probe.get("result", "unverified"),
        "signature": "unsigned: 本仓库不对 jar 做 GPG 签名；上游 Baritone 目标 tag 亦无 .asc 签名",
    }
    for mc in NODES:
        matches = []
        for root, _, files in os.walk(a.dist):
            for f in files:
                if f.startswith(f"altoclef-{mc}-") and f.endswith(".jar"):
                    matches.append(os.path.join(root, f))
        if len(matches) != 1:
            problems.append(f"{mc}: 期望 1 个 jar，实际 {len(matches)}")
            pending.append(f"- `{mc}`：产物缺失或重复（gate 不应放行，需人工复核）")
            continue
        src = matches[0]
        name = os.path.basename(src)
        dst = os.path.join(a.out, name)
        shutil.copy2(src, dst)
        h = hashlib.sha256(open(dst, "rb").read()).hexdigest()
        assets.append((name, h))
        n = (probe.get("nodes") or {}).get(mc, {})
        info["nodes"][mc] = {"asset": name, "sha256": h, "group": "modern" if mc in MODERN else "legacy",
                             "baritone_selected": n.get("selected", "unverified"),
                             "class_major": 69 if mc in MODERN else 65,
                             "runtime_smoke": "not_run_in_ci" if mc in MODERN else "not_run_in_ci"}
        if mc in MODERN:
            pending.append(f"- `{name}`：**experimental**。CI 已过配置期/任务图/class-major 69/jar 结构检查，"
                           "但未做 `runClient` 客户端冒烟，未验证 16 个按名注入点在运行时全部命中。")
        else:
            verified.append(f"- `{name}`：10 节点矩阵 `:build` 通过，class major 65，"
                            f"Baritone 来源 `selected={n.get('selected', 'unverified')}`，SHA256 见 SHA256SUMS。")
    if a.baritone_dir and os.path.isdir(a.baritone_dir):
        for root, _, files in os.walk(a.baritone_dir):
            for f in files:
                if f.endswith(".jar") or f == "BUILD-info.json":
                    rel = os.path.relpath(os.path.join(root, f), a.baritone_dir)
                    d = os.path.join(a.out, "baritone", rel)
                    os.makedirs(os.path.dirname(d), exist_ok=True)
                    shutil.copy2(os.path.join(root, f), d)
    with open(os.path.join(a.out, "SHA256SUMS"), "w", encoding="utf-8") as f:
        for name, h in sorted(assets):
            f.write(f"{h}  {name}\n")
    info["asset_count"] = len(assets)
    json.dump(info, open(os.path.join(a.out, "BUILD-info.json"), "w", encoding="utf-8"),
              ensure_ascii=False, indent=2)
    ctrl = probe.get("controls", {})
    verified.append(f"- 汇总 `SHA256SUMS` 覆盖全部 {len(assets)} 个 asset，可用 `sha256sum -c SHA256SUMS` 复核。")
    verified.append(f"- probe P01–P26：`result={probe.get('result', 'unverified')}`，"
                    f"对照 P01={ctrl.get('P01_cabaletta', 'n/a')} / P18={ctrl.get('P18_mirancz', 'n/a')}，"
                    f"5 条负向对照（P12/P15/P22/P23/P26）见 probe.json。")
    pending.append("- 未对任何 jar 做 GPG 签名或验签：上游 Baritone 目标 tag（v1.11.3–v1.20.0）各 13 个 asset 均无 `.asc`，"
                   "本仓库同样不产出签名；完整性仅由 SHA256SUMS 保证。")
    pending.append("- Actions artifacts 保留期约 89 天，只作同 run 中转；长期可复现依赖 gh-pages `maven/` 与本 Release asset。")
    for mc, n in (probe.get("nodes") or {}).items():
        if n.get("selected") == "unverified":
            pending.append(f"- `{mc}`：probe 对照失效，`selected=unverified`，本 run 以锁 commit 全量自建；"
                           "远端可用性未核实（不代表远端不存在）。")
        elif n.get("selected") == "self_build":
            verified.append(f"- `{mc}`：Baritone 同 run 自建（锁 commit，`:fabric:remapJar`/`jar`，未跑 ProGuard），"
                            "已发布到 gh-pages `maven/`。")
    body = "\n".join([
        f"AltoClef multiversion {a.tag} — {len(assets)}/10 节点产物。", "",
        "## 已核实", "", *verified, "",
        "## 待实测 / 未核实", "", *pending, "",
        "26.1 / 26.2 / 26.3 标记为 experimental；未跑客户端的节点不代表运行时已验证。",
        f"构建：{a.run_url or ('commit ' + a.commit[:12])}", "",
    ])
    open(os.path.join(a.out, "RELEASE_BODY.md"), "w", encoding="utf-8").write(body)
    if problems:
        print("::error::" + "; ".join(problems), file=sys.stderr)
        return 1
    print(body)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
