#!/usr/bin/env python3
"""构建可离线复用的 maven 仓库闭包。

与逐坐标清单不同，这里从种子坐标出发递归解析 POM 的 <parent> 与编译/运行期
<dependencies>，直到闭包不再增长。产物是标准 maven 布局（jar + pom），可整包
作为 Actions artifact 分发给下游 job，Gradle 的 file 仓库优先命中之后不再打
Maven Central，从根上消除并发冷缓存的 429 自激。

只接受确定性实值坐标：版本号含 ${...} 属性引用且无法从同一 POM 的
<properties> / <parent> 解析时跳过并记录，不臆测版本。
"""
from __future__ import annotations

import argparse
import os
import re
import sys
import time
import urllib.error
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path

CENTRAL = "https://repo.maven.apache.org/maven2"
MIRROR = "https://repo1.maven.org/maven2"
PORTAL = "https://plugins.gradle.org/m2"
NS = "{http://maven.apache.org/POM/4.0.0}"

# 这些 scope 不进入运行期依赖闭包；optional 依赖由使用方声明，不递归。
SKIP_SCOPE = {"test", "provided", "system", "import"}


def log(msg: str) -> None:
    print(msg, flush=True)


def warn(msg: str) -> None:
    print("::warning::offline-repo " + msg, flush=True)


def fetch(url: str, dest: Path, attempts: int = 3) -> bool:
    if dest.is_file() and dest.stat().st_size > 0:
        return True
    dest.parent.mkdir(parents=True, exist_ok=True)
    for i in range(1, attempts + 1):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": "altoclef-offline-repo"})
            with urllib.request.urlopen(req, timeout=30) as r:
                data = r.read()
            if not data:
                raise ValueError("empty body")
            tmp = dest.with_suffix(dest.suffix + ".tmp")
            tmp.write_bytes(data)
            tmp.replace(dest)
            return True
        except (urllib.error.URLError, urllib.error.HTTPError, OSError, ValueError) as e:
            warn(f"fetch 第 {i} 次失败 {url}: {type(e).__name__} {e}")
            if i < attempts:
                time.sleep(min(5 * i, 20))
    return False


def url_for(base: str, rel: str) -> str:
    return base.rstrip("/") + "/" + rel.lstrip("/")


def get_bytes(rel: str, bases: list[str]) -> bytes | None:
    for base in bases:
        try:
            req = urllib.request.Request(url_for(base, rel), headers={"User-Agent": "altoclef-offline-repo"})
            with urllib.request.urlopen(req, timeout=30) as r:
                return r.read()
        except Exception:
            continue
    return None


def txt(node: ET.Element | None, name: str) -> str:
    if node is None:
        return ""
    el = node.find(NS + name)
    if el is None:
        # 2009 年代的老 POM 不带 xmlns（如 javax.inject:1、oro:2.0.8），回退无命名空间查找
        el = node.find(name)
    return (el.text or "").strip() if el is not None else ""


def parse_pom(data: bytes) -> tuple[ET.Element, dict[str, str]]:
    root = ET.fromstring(data)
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
    return root, props


def resolve(value: str, props: dict[str, str], inherited: dict[str, str]) -> str | None:
    """解析 ${...}；先本地 properties，再父链属性。不可解析返回 None。"""
    if not value:
        return None
    seen = 0
    while "${" in value and seen < 8:
        seen += 1
        m = re.search(r"\$\{([^}]+)\}", value)
        if not m:
            break
        key = m.group(1)
        sub = props.get(key)
        if sub is None:
            sub = inherited.get(key)
        if sub is None:
            return None
        value = value[: m.start()] + sub + value[m.end():]
    return value if "${" not in value else None


def coord_rel(group: str, artifact: str, version: str, ext: str) -> str:
    return f"{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.{ext}"


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", default="local-maven")
    ap.add_argument("--seeds", required=True, help="文件：每行 group:artifact:version[:portal]")
    ap.add_argument("--max-depth", type=int, default=12)
    ap.add_argument("--max-artifacts", type=int, default=400)
    args = ap.parse_args()

    repo = Path(args.repo)
    repo.mkdir(parents=True, exist_ok=True)
    seeds = []
    for line in Path(args.seeds).read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        parts = line.split(":")
        if len(parts) < 3:
            warn(f"忽略非法种子行: {line}")
            continue
        g, a, v = parts[0], parts[1], parts[2]
        portal = len(parts) > 3 and parts[3] == "portal"
        seeds.append((g, a, v, portal))
    if not seeds:
        log("::error::offline-repo 无种子坐标")
        return 1

    # 队列元素: (group, artifact, version, portal, depth)
    queue: list[tuple[str, str, str, bool, int]] = [(g, a, v, p, 0) for g, a, v, p in seeds]
    visited: set[tuple[str, str, str]] = set()
    failures: list[str] = []
    count = 0

    while queue and count < args.max_artifacts:
        g, a, v, portal, depth = queue.pop(0)
        key = (g, a, v)
        if key in visited:
            continue
        visited.add(key)
        count += 1
        bases = [PORTAL, CENTRAL, MIRROR] if portal else [CENTRAL, MIRROR]
        pom_rel = coord_rel(g, a, v, "pom")
        jar_rel = coord_rel(g, a, v, "jar")
        pom_dest = repo / pom_rel

        pom_data = get_bytes(pom_rel, bases)
        if pom_data is None:
            warn(f"POM 不可达 {g}:{a}:{v}")
            failures.append(f"pom:{g}:{a}:{v}")
            continue
        tmp = pom_dest.with_suffix(".pom.tmp")
        pom_dest.parent.mkdir(parents=True, exist_ok=True)
        tmp.write_bytes(pom_data)
        tmp.replace(pom_dest)

        # pom 打包类型的父 POM 没有 jar，只落 pom。
        try:
            root, props = parse_pom(pom_data)
        except ET.ParseError as e:
            warn(f"POM 解析失败 {g}:{a}:{v}: {e}")
            failures.append(f"parse:{g}:{a}:{v}")
            continue
        packaging = txt(root, "packaging") or "jar"
        if packaging == "pom":
            jar_ok = True
        else:
            jar_data = get_bytes(jar_rel, bases)
            if jar_data is None:
                warn(f"JAR 不可达 {g}:{a}:{v}")
                failures.append(f"jar:{g}:{a}:{v}")
                continue
            jar_dest = repo / jar_rel
            jt = jar_dest.with_suffix(".jar.tmp")
            jt.write_bytes(jar_data)
            jt.replace(jar_dest)
            jar_ok = True
        if not jar_ok:
            continue
        log(f"[offline-repo] {g}:{a}:{v} depth={depth} packaging={packaging}")

        if depth >= args.max_depth:
            continue

        inherited: dict[str, str] = dict(props)
        parent = root.find(NS + "parent")
        if parent is not None:
            pg, pa, pv = txt(parent, "groupId"), txt(parent, "artifactId"), resolve(txt(parent, "version"), props, {})
            if all((pg, pa, pv)):
                queue.append((pg, pa, pv, portal, depth + 1))
                # 父 POM 的属性对子 POM 的 ${...} 可见；读取父 POM 补进 inherited。
                pdata = get_bytes(coord_rel(pg, pa, pv, "pom"), bases)
                if pdata:
                    try:
                        proot, pprops = parse_pom(pdata)
                        for k, val in pprops.items():
                            inherited.setdefault(k, val)
                        gp = proot.find(NS + "parent")
                        if gp is not None:
                            inherited.setdefault("project.parent.version", txt(gp, "version"))
                    except ET.ParseError:
                        pass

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
                # 常见于由 dependencyManagement/BOM 管理的版本；不臆测，记录后跳过。
                warn(f"跳过无实值依赖 {g}:{a}:{v} -> {txt(d,'groupId')}:{txt(d,'artifactId')}:{txt(d,'version')}")
                continue
            if (dg, da, dv) not in visited:
                queue.append((dg, da, dv, portal, depth + 1))

    log(f"[offline-repo] 闭包完成: artifacts={count} pom/jar 已落地 repo={repo}")
    # 统计产物规模，便于门禁与诊断
    jars = sum(1 for _ in repo.rglob("*.jar"))
    poms = sum(1 for _ in repo.rglob("*.pom"))
    log(f"[offline-repo] 仓库规模: jar={jars} pom={poms}")
    if failures:
        log("::error::offline-repo 失败项 " + " ".join(failures[:40]))
        return 1
    if jars == 0 or poms == 0:
        log("::error::offline-repo 产物为空")
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
