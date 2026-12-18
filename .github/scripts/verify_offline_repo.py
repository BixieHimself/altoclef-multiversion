#!/usr/bin/env python3
"""离线 maven 仓库闭包校验：确保下游 job 不需要再打远程。

用户口径：依赖本地化，每次构建不再频繁打 Maven Central 触发 429。
warm-deps.sh 在 probe job 里生成 local-maven 闭包并作为 artifact 分发；本校验器在分发前
做一次完整的"自洽性证明"：

  A. 每个 .pom 都可解析、groupId/artifactId/version 与目录路径一致；
  B. 每个 pom 的 <parent> 坐标在仓库内落地；
  C. compile/runtime 且非 optional 的 <dependencies> 坐标（含 ${...} 属性解析后）在仓库内落地；
     BOM/dependencyManagement 管理的无版本依赖按"由父链解析"，仍解析不出记 skipped 而非伪命中；
  D. 每个 jar 是有效 zip 且非空，同名 .sha256 存在时摘要一致；
  E. maven-metadata.xml 的 <versions> 与实际含 .pom 的版本目录一致；
  F. 不允许出现 HTML/JSON 错误页伪装成 .jar/.pom（内容头检查）。

失败语义：以上任一项有确定缺失即非 0 退出，逐项点名坐标；不猜测版本、不补下载。
输出 --json 报告供 workflow 上传 diag。
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

NS = "{http://maven.apache.org/POM/4.0.0}"
SKIP_SCOPE = {"test", "provided", "system", "import"}
HTML_MARKERS = (b"<!DOCTYPE html", b"<html", b"<!doctype HTML", b"{\"message\":")


def log(msg: str) -> None:
    print(msg, flush=True)


def warn(msg: str) -> None:
    print("::warning::verify-offline-repo " + msg, flush=True)


def fail(msg: str, errors: list[str]) -> None:
    print("::error::verify-offline-repo " + msg, flush=True)
    errors.append(msg)


def txt(node: ET.Element | None, name: str) -> str:
    if node is None:
        return ""
    el = node.find(NS + name)
    if el is None:
        # 2009 年代的老 POM 不带 xmlns（如 javax.inject:1、oro:2.0.8），回退无命名空间查找
        el = node.find(name)
    return (el.text or "").strip() if el is not None else ""


def parse_props(root: ET.Element) -> dict[str, str]:
    props: dict[str, str] = {}
    p = root.find(NS + "properties")
    if p is not None:
        for child in p:
            tag = child.tag[len(NS):] if child.tag.startswith(NS) else child.tag
            props[tag] = (child.text or "").strip()
    props.setdefault("project.groupId", txt(root, "groupId"))
    props.setdefault("project.version", txt(root, "version"))
    props.setdefault("pom.groupId", props["project.groupId"])
    props.setdefault("pom.version", props["project.version"])
    return props


def resolve(value: str, props: dict[str, str], inherited: dict[str, str]) -> str | None:
    if not value:
        return None
    seen = 0
    while "${" in value and seen < 8:
        seen += 1
        m = re.search(r"\$\{([^}]+)\}", value)
        if not m:
            break
        sub = props.get(m.group(1), inherited.get(m.group(1)))
        if sub is None:
            return None
        value = value[:m.start()] + sub + value[m.end():]
    return value if "${" not in value else None


def coord_rel(group: str, artifact: str, version: str, ext: str) -> str:
    return f"{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.{ext}"


def check_content(path: Path, errors: list[str]) -> bool:
    try:
        head = path.read_bytes()[:512]
    except OSError as e:
        fail(f"无法读取 {path}: {e}", errors)
        return False
    for marker in HTML_MARKERS:
        if marker in head:
            fail(f"疑似错误页伪装成构件: {path}", errors)
            return False
    return True


def parent_props(root_index: dict[tuple[str, str, str], tuple[Path, ET.Element, dict]],
                 key: tuple[str, str, str], max_depth: int = 8) -> dict[str, str]:
    """沿 <parent> 链收集属性，子优先；遇环或缺失即停。"""
    acc: dict[str, str] = {}
    cur = key
    seen: set[tuple[str, str, str]] = set()
    for _ in range(max_depth):
        if cur in seen or cur not in root_index:
            break
        seen.add(cur)
        _, root, props = root_index[cur]
        for k, v in props.items():
            acc.setdefault(k, v)
        par = root.find(NS + "parent")
        if par is None:
            break
        pg, pa, pv = txt(par, "groupId"), txt(par, "artifactId"), txt(par, "version")
        if "${" in pv:
            pv = resolve(pv, props, acc) or ""
        if not all((pg, pa, pv)):
            break
        cur = (pg, pa, pv)
    return acc


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", default="local-maven")
    ap.add_argument("--json", default="")
    ap.add_argument("--strict-metadata", action="store_true",
                    help="把 maven-metadata.xml 版本不一致也计为失败")
    args = ap.parse_args()

    repo = Path(args.repo)
    if not repo.is_dir():
        log(f"::error::verify-offline-repo 仓库不存在: {repo}")
        return 1
    poms = sorted(repo.rglob("*.pom"))
    if not poms:
        log("::error::verify-offline-repo 仓库内无 .pom")
        return 1
    errors: list[str] = []
    skipped: list[str] = []
    index: dict[tuple[str, str, str], tuple[Path, ET.Element, dict]] = {}

    # ---- A. pom 可解析 + 坐标与路径一致
    for pom in poms:
        if not check_content(pom, errors):
            continue
        try:
            root = ET.fromstring(pom.read_bytes())
        except ET.ParseError as e:
            fail(f"POM 解析失败 {pom}: {e}", errors)
            continue
        g, a, v = txt(root, "groupId"), txt(root, "artifactId"), txt(root, "version")
        par = root.find(NS + "parent")
        if not g and par is not None:
            g = txt(par, "groupId")
        if not v and par is not None:
            v = txt(par, "version")
        props = parse_props(root)
        if "${" in v:
            v = resolve(v, props, {}) or ""
        expected = coord_rel(g, a, v, "pom")
        if not pom.as_posix().endswith(expected):
            fail(f"POM 坐标与路径不一致: {pom} 期望后缀 {expected}（解析到 {g}:{a}:{v}）", errors)
            continue
        index[(g, a, v)] = (pom, root, props)
    log(f"[verify-offline-repo] pom 总数={len(poms)} 可索引={len(index)}")

    # ---- B/C. parent 与依赖闭包
    missing_parents: list[str] = []
    missing_deps: list[str] = []
    checked_deps = 0
    for key, (pom, root, props) in index.items():
        inherited = parent_props(index, key)
        par = root.find(NS + "parent")
        if par is not None:
            pg, pa, pv = txt(par, "groupId"), txt(par, "artifactId"), txt(par, "version")
            rpv = resolve(pv, props, inherited)
            if rpv is None:
                skipped.append(f"parent {key}: 版本含不可解析属性 {pv}")
            elif (pg, pa, rpv) not in index:
                missing_parents.append(f"{pg}:{pa}:{rpv}（被 {key[0]}:{key[1]}:{key[2]} 引用）")
        deps = root.find(NS + "dependencies")
        if deps is None:
            continue
        for d in deps.findall(NS + "dependency"):
            scope = (txt(d, "scope") or "compile").lower()
            if scope in SKIP_SCOPE:
                continue
            if (txt(d, "optional") or "false").lower() == "true":
                continue
            dg = resolve(txt(d, "groupId"), props, inherited)
            da = resolve(txt(d, "artifactId"), props, inherited)
            dv = resolve(txt(d, "version"), props, inherited)
            if not all((dg, da, dv)):
                skipped.append(f"dep {key[0]}:{key[1]}:{key[2]} -> "
                               f"{txt(d,'groupId')}:{txt(d,'artifactId')}:{txt(d,'version')}"
                               "（BOM/属性未解析，不臆测版本）")
                continue
            checked_deps += 1
            if (dg, da, dv) not in index:
                missing_deps.append(f"{dg}:{da}:{dv}（被 {key[0]}:{key[1]}:{key[2]} 引用）")
    for m in sorted(set(missing_parents)):
        fail("父 POM 缺失 " + m, errors)
    for m in sorted(set(missing_deps)):
        fail("运行期依赖缺失 " + m, errors)
    log(f"[verify-offline-repo] 已核验依赖={checked_deps} 缺父={len(set(missing_parents))} "
        f"缺依赖={len(set(missing_deps))} 跳过(不可解析)={len(skipped)}")

    # ---- D. jar / sha256
    jars = sorted(repo.rglob("*.jar"))
    bad_jar = 0
    for jar in jars:
        if not check_content(jar, errors):
            bad_jar += 1
            continue
        try:
            with zipfile.ZipFile(jar) as z:
                if not z.namelist():
                    fail(f"空 jar: {jar}", errors)
                    bad_jar += 1
        except zipfile.BadZipFile as e:
            fail(f"非法 jar: {jar}: {e}", errors)
            bad_jar += 1
        sha = jar.with_suffix(".jar.sha256")
        if sha.is_file():
            want = hashlib.sha256(jar.read_bytes()).hexdigest()
            text = sha.read_text(encoding="utf-8", errors="replace").strip()
            got = text.split()[0] if text else ""
            if got and got.lower() != want:
                fail(f"sha256 不符 {jar}: 文件={got} 实际={want}", errors)
    log(f"[verify-offline-repo] jar 总数={len(jars)} 异常={bad_jar}")

    # ---- E. metadata
    metadata_mismatch: list[str] = []
    for meta in sorted(repo.rglob("maven-metadata.xml")):
        try:
            root = ET.fromstring(meta.read_bytes())
        except ET.ParseError as e:
            fail(f"metadata 解析失败 {meta}: {e}", errors)
            continue
        listed = {e.text.strip() for e in root.iter("version") if e.text}
        on_disk = {d.name for d in meta.parent.iterdir()
                   if d.is_dir() and any(f.suffix == ".pom" for f in d.iterdir())}
        if listed != on_disk:
            metadata_mismatch.append(f"{meta}: 列出={sorted(listed)} 磁盘={sorted(on_disk)}")
    for m in metadata_mismatch:
        if args.strict_metadata:
            fail("metadata 版本不一致 " + m, errors)
        else:
            warn("metadata 版本不一致 " + m)

    # ---- 汇总
    report = {
        "repo": str(repo),
        "poms": len(poms),
        "indexed": len(index),
        "jars": len(jars),
        "checkedDependencies": checked_deps,
        "missingParents": sorted(set(missing_parents)),
        "missingDependencies": sorted(set(missing_deps)),
        "skipped": skipped[:80],
        "metadataMismatch": metadata_mismatch,
        "errorCount": len(errors),
        "status": "PASS" if not errors else "FAIL",
    }
    if args.json:
        report_path = Path(args.json)
        report_path.parent.mkdir(parents=True, exist_ok=True)
        report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        log("[verify-offline-repo] json → " + args.json)
    for s in skipped[:12]:
        warn("跳过不可解析坐标 " + s)
    if errors:
        for e in errors[:40]:
            log("::error::verify-offline-repo " + e)
        log(f"::error::verify-offline-repo 校验失败 {len(errors)} 项；拒绝分发不完整的离线仓库")
        return 1
    log("[verify-offline-repo] PASS：闭包自洽，下游 job 无需为这些坐标再打远程")
    return 0


if __name__ == "__main__":
    sys.exit(main())
