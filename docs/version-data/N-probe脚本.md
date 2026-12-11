# N 线定稿：P01–P26 probe 脚本与 F 线 job step 顺序

本章交付三样可直接落地的东西：一份能整段贴进 `scripts/ci/probe-baritone.sh` 的完整 bash（内嵌 curl 取原始状态码 + python3 断言与写盘）、F 线 `probe` / `baritone-build` / `build-modern` 三个 job 的最终 step 顺序、以及「只有 GitHub Runner 或实编能定」的逐条最小命令草案。设计约束来自 K 线 P01–P26 与 F 线第四章，并加严三条：对照失败整批降级、403-policy 与 404 严格分离、任何路径下 `unverified` 都不可能被写成 `available`。

## 一、probe 脚本的设计约定

状态值域固定为 `available | missing | blocked_by_policy | access_controlled | unreachable | html_instead_of_artifact | unverified | self_build`，与 F 线 `update-matrix-csv.py` 的值域对齐（新增 `html_instead_of_artifact`，需同步给该脚本的白名单，否则它应拒写而非静默丢弃）。分类只认四类硬信号：

- HTTP 200 且 `content_type` 不是 html 且 `size > 0` → `available`；200 但 body 以 `<!doctype html`/`<html` 开头或 Content-Type 为 `text/html` → `html_instead_of_artifact`（Pages 的软 404、captive portal 都属于这类，绝不能算 available）；
- HTTP 403 且 body 含 `policy_default_denied`（或 `API rate limit exceeded` 归 `access_controlled`）→ `blocked_by_policy`；403 但无该标记 → `access_controlled`；
- HTTP 404 **且同批对照成功** → `missing`；对照失败 → `unverified`；
- 000（curl 自身失败、DNS/TLS/超时）→ `unreachable`，回写矩阵时映射为 `unverified`。

对照分两级：全局对照 P01（`cabaletta/baritone` 仓库自身）与 P18（`MiranCZ/maven` 仓库自身）先跑，任一非 200 则该对照辖下所有条目的 404 全部降为 `unverified`；Pages 域（P21/P22/P23/P26）另以 P18 作对照，因为 Pages 部署状态与源仓库 API 是两条独立链路，API 200 不能证明 Pages 活着——所以 Pages 条目的 404 在 P18=200 时判 `missing`，在 P18 非 200 时判 `unverified`。

负向对照共 5 条，与 K 线一致：P12（不存在的 tag `v1.13.0` → 期望 404）、P15（tag 内不存在的 asset 名 `baritone-unoptimized-fabric-26.3.jar` → 期望 404，证明 asset 按 Baritone `mod_version` 命名而非 MC 版本）、P22（Pages 上 1.21.4 jar → 期望 404）、P23（Pages 上 26.3 jar → 期望 404）、P26（历史布局 `baritone-unoptimized/${project.name}` → 期望 404，坐实 I-53 应删该 `artifactUrls` 行）。负向对照的作用是证伪「脚本把什么都判成 available」：任何一条负向对照实际返回 200，脚本以 exit 2 失败并要求人工复核，不允许静默通过。

写回纪律：`probe.json` 永远写（含 `selected`、`status`、`evidence`）；矩阵 CSV 只在 `GITHUB_EVENT_NAME == push && GITHUB_REF == refs/heads/main && controls_ok` 时由 `update-matrix-csv.py` 更新，且以 PR 形式提交，CI 不直推 main；PR / tag / dispatch 触发时脚本加 `--no-write`，只产 JSON。`selected` 的取值只有 `remote | self_build | unverified`，凡 status 不是 `available` 的节点一律 `self_build`（这是安全默认：宁可多编，不可引用不存在的坐标），控制面整体失败时为 `unverified` 且 baritone-build job 全量自建。

## 二、完整 probe 脚本（可直接贴为 scripts/ci/probe-baritone.sh）

```bash
#!/usr/bin/env bash
# scripts/ci/probe-baritone.sh —— P01–P26 供应链实测，输出 probe.json，条件回写矩阵 CSV
# 依赖：bash 4+、curl、python3（GitHub ubuntu-latest 自带）。无需 jq。
set -uo pipefail
export LC_ALL=C

JSON="${JSON:-probe.json}"
CSV="${CSV:-docs/agent/D-依赖供应链-矩阵.csv}"
UPDATER="${UPDATER:-scripts/ci/update-matrix-csv.py}"
RAW="$(mktemp -d)"; trap 'rm -rf "$RAW"' EXIT
CHECKED_AT="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
API="https://api.github.com"
TOKEN="${GITHUB_TOKEN:-${BARITONE_PROBE_TOKEN:-}}"

# ---- 写回门禁：仅 main 上的 push，且显式未禁写 ----
WRITE=0
if [ "${NO_WRITE:-0}" != "1" ] && [ "${GITHUB_EVENT_NAME:-}" = "push" ] \
   && [ "${GITHUB_REF:-}" = "refs/heads/main" ]; then WRITE=1; fi
echo "write_back=$WRITE event=${GITHUB_EVENT_NAME:-local} ref=${GITHUB_REF:-local}"

# ---- 取原始状态码 + body + content-type + size，不跟随重定向（302 单独记录）----
# 输出：code|effective_code|content_type|size|final_url|body_file
probe_url() {
  local id="$1" url="$2" follow="${3:-0}" args=() code eff ct size final
  args=(-sS -o "$RAW/$id.body" -D "$RAW/$id.hdr" -w '%{http_code} %{content_type} %{size_download} %{url_effective}'
        --max-time 25 --connect-timeout 8 --retry 1)
  [ "$follow" = "1" ] && args+=(-L)
  if [ -n "$TOKEN" ] && case "$url" in "$API"/*) true;; *) false;; esac; then
    args+=(-H "Authorization: Bearer $TOKEN")
  fi
  args+=(-H "Accept: application/vnd.github+json" -H "User-Agent: altoclef-probe/1.0")
  read -r code ct size final < <(curl "${args[@]}" "$url" 2>"$RAW/$id.err" || echo "000 - 0 $url")
  eff="$code"
  # 跟随重定向后若终点是 release-assets 且 403-policy，保留 final_url 供证据
  echo "$code|$eff|${ct:-}-|${size:-0}|$final|$RAW/$id.body"
}

record() { # id url expect role follow -> 追加一行 TSV 供 python 汇总
  local id="$1" url="$2" expect="$3" role="${4:-positive}" follow="${5:-0}" line
  line="$(probe_url "$id" "$url" "$follow")"
  printf '%s\t%s\t%s\t%s\t%s\n' "$id" "$url" "$expect" "$role" "$line" >> "$RAW/records.tsv"
  echo "[$id] expect=$expect got=$(echo "$line" | cut -d'|' -f1) $url"
}
: > "$RAW/records.tsv"

# ===== 阶段 0：两级对照先跑，对照失败即整批降级 =====
record P01 "$API/repos/cabaletta/baritone" 200 control
record P18 "$API/repos/MiranCZ/maven" 200 control
CTL_CAB=$(awk -F'\t' '$1=="P01"{split($6,a,"|");print a[1]}' "$RAW/records.tsv")
CTL_MIR=$(awk -F'\t' '$1=="P18"{split($6,a,"|");print a[1]}' "$RAW/records.tsv")
echo "control cabaletta=$CTL_CAB mirancz=$CTL_MIR"

# ===== P02–P11：10 个官方 tag 的 release 元数据（asset 按 mod_version 命名）=====
i=2
for tag in v1.11.3 v1.12.0 v1.13.1 v1.14.0 v1.15.0 v1.16.0 v1.17.0 v1.18.0 v1.19.0 v1.20.0; do
  id=$(printf 'P%02d' "$i")
  record "$id" "$API/repos/cabaletta/baritone/releases/tags/$tag" 200 release "tag=$tag"
  i=$((i+1))
done
# ===== P12：负向对照——不存在的 tag =====
record P12 "$API/repos/cabaletta/baritone/releases/tags/v1.13.0" 404 negative_control
# ===== P13/P14/P15：资产实体下载（跟随 302 到 release-assets）+ 负向 asset 名 =====
record P13 "https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-1.20.0.jar" 200 artifact 1
record P14 "https://github.com/cabaletta/baritone/releases/download/v1.20.0/checksums.txt" 200 artifact 1
record P15 "https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-26.3.jar" 404 negative_control 1
# ===== P16/P17：Actions artifact（id 动态取，禁止硬编码）=====
record P16 "$API/repos/cabaletta/baritone/actions/artifacts?per_page=100" 200 actions
ART_ID="$(python3 - "$RAW/P16.body" <<'PY'
import json,sys
try: d=json.load(open(sys.argv[1]))
except Exception: print(""); raise SystemExit
arts=d.get("artifacts") or []
ok=[a for a in arts if not a.get("expired") and a.get("name")=="Artifacts"]
if not ok: ok=[a for a in arts if not a.get("expired")]
print(ok[0]["id"] if ok else "")
PY
)"
if [ -n "$ART_ID" ]; then
  record P17 "$API/repos/cabaletta/baritone/actions/artifacts/$ART_ID/zip" 200 actions 1
else
  printf 'P17\t%s\t200\tactions\t000|000|-|0|%s|%s\n' "$API/repos/cabaletta/baritone/actions/artifacts/<no-live-id>/zip" "-" "$RAW/P17.body" >> "$RAW/records.tsv"
  echo "[P17] no non-expired artifact id from P16 → unverified"
fi
# ===== P19/P20/P24/P25：MiranCZ 源仓库树、metadata、补丁与 Release =====
record P19 "$API/repos/MiranCZ/maven/git/trees/main?recursive=1" 200 tree
record P20 "$API/repos/MiranCZ/maven/contents/cabaletta/baritone-unoptimized-fabric/maven-metadata-local.xml" 200 metadata
record P24 "$API/repos/MiranCZ/baritone_altoclef/contents/patches?ref=1.21.4" 200 patches
record P25 "$API/repos/MiranCZ/baritone_altoclef/releases" 200 releases
# ===== P21/P22/P23/P26：Pages 实体（沙盒必为 policy，Runner 才有真值）=====
MIR="https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric"
record P21 "$MIR/1.21.1/baritone-unoptimized-fabric-1.21.1.jar" 200 pages 1
record P22 "$MIR/1.21.4/baritone-unoptimized-fabric-1.21.4.jar" 404 negative_control 1
record P23 "$MIR/26.3/baritone-unoptimized-fabric-26.3.jar" 404 negative_control 1
record P26 "https://mirancz.github.io/maven/cabaletta/baritone-unoptimized/1.21.1/" 404 negative_control 1

# ===== 汇总、断言、写 probe.json =====
python3 - "$RAW/records.tsv" "$JSON" "$CHECKED_AT" "$CTL_CAB" "$CTL_MIR" <<'PY'
import json,sys,os,re
tsv,out,checked,cab,mir=sys.argv[1:6]
rows=[l.rstrip("\n").split("\t") for l in open(tsv) if l.strip()]
MC_BY_PROBE={"P02":"1.11.3","P03":"1.12.0","P04":"1.13.1","P05":"1.14.0","P06":"1.15.0",
 "P07":"1.16.0","P08":"1.17.0","P09":"1.18.0","P10":"1.19.0","P11":"1.20.0"}
NODES=["1.21.1","1.21.3","1.21.4","1.21.5","1.21.8","1.21.10","1.21.11","26.1","26.2","26.3"]
def body(p):
    try: return open(p,"rb").read()
    except Exception: return b""
def classify(code,ctype,size,b,control_ok,expect):
    b=(b or b"").lower()
    if code=="000": return "unreachable"
    if code=="200":
        if b"<!doctype html" in b[:512] or b"<html" in b[:512] or "html" in (ctype or "").lower():
            return "html_instead_of_artifact"
        if int(size or 0)<=0: return "unverified"
        return "available"
    if code=="403":
        return "blocked_by_policy" if (b"policy_default_denied" in b or b"policy" in b and b"denied" in b) else "access_controlled"
    if code=="429": return "access_controlled"
    if code=="404": return "missing" if control_ok else "unverified"
    return "unverified"
recs={}; problems=[]
for r in rows:
    pid,url,expect,role,raw=r[:5]
    code,eff,ct,size,final,bfile=(raw.split("|")+[""]*6)[:6]
    ct="" if ct=="-" else ct
    domain_pages = "mirancz.github.io" in url
    control_ok = (mir=="200") if domain_pages else ((cab=="200") if "cabaletta/baritone" in url else (cab=="200" and mir=="200"))
    st=classify(code,ct,size,body(bfile),control_ok,expect)
    ev={"source":"curl raw HTTP","url":url,"http":int(code) if code.isdigit() else code,
        "content_type":ct or None,"size_download":int(size or 0),"final_url":final or None,
        "control":"P18(MiranCZ/maven)=%s"%mir if domain_pages else "P01(cabaletta/baritone)=%s"%cab,
        "expect":int(expect),"role":role,"checked_at":checked}
    if b"policy_default_denied" in body(bfile).lower(): ev["body_marker"]="policy_default_denied"
    recs[pid]={"id":pid,"status":st,"evidence":ev}
    if role=="negative_control":
        if st in ("available",) : problems.append(f"{pid} 负向对照返回 available，命名/布局假设已失效")
        elif expect=="404" and st=="missing": ev["negative_control"]="passed"
        elif st in ("blocked_by_policy","unreachable","unverified"): ev["negative_control"]="inconclusive_kept_unverified"
        else: problems.append(f"{pid} 负向对照状态异常: {st}")
    elif role!="control" and st=="available" and expect=="200": ev["assert"]="passed"
    elif role!="control" and st not in ("available","blocked_by_policy","unreachable","unverified","access_controlled","html_instead_of_artifact"):
        problems.append(f"{pid} 正向条目未达 available: {st}")

# release asset 命名断言：asset 名必须等于 tag 去 v
for pid,mv in MC_BY_PROBE.items():
    r=recs.get(pid)
    if not r: continue
    try: d=json.load(open(r["evidence"].get("_body","/dev/null")))
    except Exception: d=None
    bfile = os.path.join(os.path.dirname(tsv), pid+".body")
    try:
        d=json.load(open(bfile)); names=[a.get("name") for a in d.get("assets",[])]
        want=f"baritone-unoptimized-fabric-{mv}.jar"
        r["asset_name_expected"]=want
        if r["status"]=="available":
            r["asset_name_ok"]= want in names
            if not r["asset_name_ok"]: problems.append(f"{pid} asset 命名不符，期望 {want}，实际 {names}")
            r["asset_count"]=len(names)
    except Exception:
        r["asset_name_ok"]=None
# P13 sha256 与 P14 checksums.txt 比对（仅两者都 available 时）
if recs.get("P13",{}).get("status")=="available" and recs.get("P14",{}).get("status")=="available":
    import hashlib
    d=os.path.dirname(tsv)
    h=hashlib.sha256(open(os.path.join(d,"P13.body"),"rb").read()).hexdigest()
    txt=open(os.path.join(d,"P14.body"),"rb").read().decode("utf-8","ignore")
    recs["P13"]["sha256"]=h; recs["P14"]["checksums_matches"]= h in txt
    if h not in txt: problems.append("P13 sha256 不在 P14 checksums.txt 中")
# P16 生命周期断言
if recs.get("P16",{}).get("status")=="available":
    try:
        d=json.load(open(os.path.join(os.path.dirname(tsv),"P16.body")))
        arts=d.get("artifacts") or []
        days=[(_dt(a["created_at"])-_dt(a["expires_at"])).days if False else None for a in arts]  # 仅记录，不硬断言
        recs["P16"]["artifact_count"]=len(arts)
        recs["P16"]["names"]=sorted({a.get("name") for a in arts})
        recs["P16"]["ttl_days_observed"]=sorted({round((__import__("datetime").datetime.fromisoformat(a["expires_at"].replace("Z","+00:00"))-__import__("datetime").datetime.fromisoformat(a["created_at"].replace("Z","+00:00"))).total_seconds()/86400) for a in arts})
    except Exception as e: recs["P16"]["parse_note"]=str(e)
# P19 树断言
if recs.get("P19",{}).get("status")=="available":
    try:
        d=json.load(open(os.path.join(os.path.dirname(tsv),"P19.body")))
        paths={t["path"] for t in d.get("tree",[])}
        want="cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar"
        recs["P19"]["truncated"]=d.get("truncated"); recs["P19"]["target_in_tree"]= want in paths
        if d.get("truncated"): problems.append("P19 tree truncated=true，不能据树判 missing")
    except Exception as e: recs["P19"]["parse_note"]=str(e)
# P20 metadata
if recs.get("P20",{}).get("status")=="available":
    txt=open(os.path.join(os.path.dirname(tsv),"P20.body"),"rb").read().decode("utf-8","ignore")
    m=re.search(r"<release>([^<]+)</release>",txt); recs["P20"]["release"]=m.group(1) if m else None
    recs["P20"]["dynamic_version_allowed"]=False  # 无论 release 值如何都禁动态版本，锁实值
# P24 补丁数
if recs.get("P24",{}).get("status")=="available":
    try:
        d=json.load(open(os.path.join(os.path.dirname(tsv),"P24.body")))
        names=[x["name"] for x in d] if isinstance(d,list) else []
        recs["P24"]["patch_names"]=names; recs["P24"]["count"]=len(names)
        if len(names)!=4: problems.append(f"P24 补丁数 {len(names)}≠4，M 线签名需重核")
    except Exception as e: recs["P24"]["parse_note"]=str(e)
# P25 必须为空数组
if recs.get("P25",{}).get("status")=="available":
    txt=open(os.path.join(os.path.dirname(tsv),"P25.body"),"rb").read().decode("utf-8","ignore").strip()
    recs["P25"]["is_empty_list"]= txt in ("[]",)
# ---- 节点级结论：available 才 remote，否则一律 self_build；控制面挂 → unverified ----
ctl_ok = cab=="200" and mir=="200"
nodes={}
mirror_nodes={"1.21.1","1.21.4"}
for n in NODES:
    if not ctl_ok:
        nodes[n]={"selected":"unverified","mirancz":"unverified","official_release":"unverified","reason":"control_failed"}
        continue
    p21=recs.get("P21",{}).get("status")
    if n in mirror_nodes:
        ms = p21 if n=="1.21.1" else recs.get("P22",{}).get("status")
        if ms=="available": nodes[n]={"selected":"remote","mirancz":"available","official_release":recs.get("P05" if n=="1.21.4" else "P02",{}).get("status"),"source":"MiranCZ/baritone_altoclef patched dist"}
        elif ms=="missing": nodes[n]={"selected":"self_build","mirancz":"missing","official_release":recs.get("P05" if n=="1.21.4" else "P02",{}).get("status"),"source":"self_build_from_locked_branch"}
        else: nodes[n]={"selected":"self_build","mirancz":ms,"official_release":"unverified","source":"self_build_from_locked_branch (probe inconclusive)"}
    else:
        pid={"1.21.3":"P02","1.21.5":"P03","1.21.8":"P04","1.21.10":"P06","1.21.11":"P08","26.1":"unverified","26.2":"unverified","26.3":"unverified"}[n]
        rs = recs.get(pid,{}).get("status","unverified") if pid!="unverified" else "unverified"  # 26.x 官方无 Release，恒 self_build
        if pid=="unverified":
            nodes[n]={"selected":"self_build","mirancz":"missing","official_release":"missing","source":"self_build (26.x 无官方 Release，K 线 P23 实证)"}
        elif rs=="available":
            nodes[n]={"selected":"remote","mirancz":"missing","official_release":"available","probe":pid}
        else:
            nodes[n]={"selected":"self_build","mirancz":"missing","official_release":rs,"probe":pid,"source":"self_build_from_locked_branch"}
# 硬不变量：unverified/blocked 永不写成 available
for n,v in nodes.items():
    if v["selected"]=="remote" and not (v.get("official_release")=="available" or v.get("mirancz")=="available"):
        problems.append(f"{n} selected=remote 但无 available 证据")
doc={"schema":"altoclef.probe/1","checked_at":checked,"runner":os.environ.get("RUNNER_OS"),
     "commit":os.environ.get("GITHUB_SHA"),"event":os.environ.get("GITHUB_EVENT_NAME"),
     "write_back_allowed":os.environ.get("WRITE_BACK","0")=="1",
     "controls":{"P01_cabaletta":cab,"P18_mirancz":mir,"all_ok":ctl_ok},
     "probes":recs,"nodes":nodes,
     "negative_controls":["P12","P15","P22","P23","P26"],
     "problems":problems,"result":"pass" if not problems else "fail"}
json.dump(doc,open(out,"w"),ensure_ascii=False,indent=2)
print("probe result:",doc["result"],"problems:",problems)
print("nodes:",json.dumps(nodes,ensure_ascii=False))
sys.exit(2 if problems else 0)
PY
rc=$?

# ---- 条件回写矩阵（仅 main push + 对照全绿 + probe pass）----
if [ "$WRITE" = "1" ] && [ "${CTL_CAB:-}" = "200" ] && [ "${CTL_MIR:-}" = "200" ] && [ "$rc" -eq 0 ]; then
  python3 "$UPDATER" --csv "$CSV" --json "$JSON" --out "$CSV.new" \
    && mv "$CSV.new" "$CSV" \
    && echo "matrix updated; open PR via peter-evans/create-pull-request" \
    || echo "::warning::matrix update failed; probe.json kept, CSV untouched"
else
  echo "matrix write skipped (write_back=$WRITE controls=$CTL_CAB/$CTL_MIR probe_rc=$rc); probe.json only"
fi
if [ "${GITHUB_OUTPUT:-}" ]; then
  printf 'result=%s\n' "$(python3 -c "import json;print(json.load(open('$JSON'))['result'])" 2>/dev/null || echo unverified)" >> "$GITHUB_OUTPUT"
fi
exit "$rc"
```

脚本里三处实现细节是刻意的，改不得。其一，`probe_url` 不带 `-f`、不把 curl 非 2xx 当脚本失败，状态码原样落 TSV，分类全部交给 python，这样「403-policy」不会被 `set -e` 或 `curl -f` 提前掐死成无信息的失败。其二，P17 的 id 只从 P16 响应里筛 `expired == false` 且 `name == "Artifacts"` 的最新一条，取不到就写 `unverified` 而不是拿 K 线记录里的旧 id（89 天过期，硬编码必 404，会被误判成「Actions artifact 不存在」）。其三，P13 跟随 302 后终点是 `release-assets.githubusercontent.com`，Runner 上正常返回 200；若在自托管或受限网络拿到终点 403-policy，分类为 `blocked_by_policy` 且 `final_url` 留证，不判资产缺失——这正是 K 线点名的坑。

`update-matrix-csv.py` 需同步两处：值域白名单加入 `html_instead_of_artifact`（或统一映射为 `unverified` 后写入）；只接受 `nodes[*].selected == "remote"` 的行写 `available`，其余写 `self_build` / `unverified`，禁止从 `probes[*].status` 直接反推 available。

## 三、F 线三个 job 的最终 step 顺序

顺序原则：先证明「网络与对照可信」，再证明「工具链版本正确」，再列任务图判死 task 名，最后才编译、打包、上传。任何一步失败都停在本步，不带红灯前进。

### probe job（无 JDK，目标 60 秒内）

1. `actions/checkout@v4`（fetch-depth: 1，只需要脚本与 CSV）。
2. `Setup python3`（ubuntu-latest 自带，仅 `python3 --version` 断言 ≥3.10）。
3. `Preflight: token present`——断言 `GITHUB_TOKEN` 非空；缺失时置 `NO_WRITE=1` 并继续（只读模式），不直接 fail。
4. `Run probe`（`bash scripts/ci/probe-baritone.sh --json probe.json`，环境变量 `GITHUB_TOKEN`、`WRITE_BACK`），id 为 `probe`，`continue-on-error: false`（负向对照失效必须红）。
5. `Assert probe.json schema`——python 断言：26 条 P01–P26 齐全（P17 无 live id 时允许 status=unverified 但条目必须在）、`controls.all_ok` 为 bool、每个 node 都有 `selected`、值域合法、`unverified` 不出现在任何 `selected=remote` 行。
6. `Upload probe.json`（`actions/upload-artifact@v4`，name `baritone-probe`，retention 30 天，`if: always()`）。
7. `Write job summary`——把 nodes 表与 problems 写 `$GITHUB_STEP_SUMMARY`，并输出 `upstream_head_drift` 告警（读 `/commits?sha=<branch>&per_page=1` 与 `baritone-lock.json` 比对，不一致只告警）。
8. `Open matrix PR`（`if: steps.probe.outputs.result != '{}' && github.event_name == 'push' && github.ref == 'refs/heads/main'`，`peter-evans/create-pull-request`，分支 `ci/probe-matrix-<sha>`，只含 CSV 一个文件）。PR / dispatch / tag 下整步跳过。

`baritone-build` 的 job 级 `if` 保留 `needs.probe.outputs.result != '{}'`；10 条 leg 全量声明，leg 内第一步读 probe.json，若 `nodes[mc].selected != "self_build"` 则 `echo skip >> $GITHUB_OUTPUT` 早退且不上传 artifact（Actions 矩阵无法按上一步输出增删 leg，这是标准取舍）。

### baritone-build job（每条 leg，按节点分档 JDK）

1. `Checkout upstream @ locked SHA`——`actions/checkout@v4`，仓库按 lock 的 `repo` 字段（`cabaletta/baritone` 或 `MiranCZ/baritone_altoclef`），`ref: ${{ matrix.lock.sha }}`（**不用分支名**，依据 N 线 I-22 六分支均活跃）。
2. `Apply Altoclef patches`（仅 MiranCZ 源跳过；自建源执行 `git apply --3way ../patches/*.patch`，失败即红并打印冲突 hunk，供 B 线 I-38/I-39 回填）。
3. `Setup JDK`——**1.21.3/1.21.5/1.21.8/1.21.10/1.21.11 用 `java-version: '21', distribution: 'temurin'`（N 线实测上游 workflow 实值）；26.1/26.2/26.3 用 `java-version: '25', distribution: 'zulu'`（含 jmods，Ostinato main `java_version=25`）**。这一步是 N 线对 F 草案最实质的修正：草案曾倾向统一 25。
4. `Setup Gradle`（`gradle/actions/setup-gradle@v4`，cache 读 `baritone-<mc>`）。
5. `Assert wrapper/loom 组合`——读 `gradle/wrapper/gradle-wrapper.properties` 与 `gradle.properties`，断言 loom 1.18 ↔ Gradle 9.7.0、插件 JVM 25（26.x）、`minecraft_version` 与 lock 一致（26.1 必须 `26.1.2`、1.21.1 必须 `1.21`，L 线实值）；不符即 fail，防止上游 wrapper 漂移。
6. **`Discover fabric task`（判死 26.x 产物 task 名）**——`./gradlew :fabric:tasks --all --no-daemon -q > tasks.txt`，python 从输出里解析候选，选择优先级严格为 `unoptimizedJar > jar > remapJar`（26.x 非 remap loom 下不应出现 remapJar；若 26.x 腿解析到 `remapJar` 直接 fail 并打印全表，说明 L 线判断有误需回改）；**显式黑名单** `build`、`proguard`、`api`、`standalone`、`remapSourcesJar`、`downgradeJar`，命中即 fail（ProGuard 读 jmods 在 JDK 25 会挂，api 只含接口、standalone 全混淆，都不能被 AltoClef include）。选中 task 写入 BUILD-info.json 的 `task` 字段并随 artifact 上传，后续 lock 固定该值，不再每次探测。
7. `Build unoptimized only`——`./gradlew :fabric:<selected-task> --no-daemon -Pmod_version=<locked>`，绝不跑 `:fabric:build`。
8. `Jar asserts`——`unzip -l` 断言含 `baritone/api/BaritoneAPI.class`；`javap -verbose` 取 class major（legacy 65 / modern 69）；26.x 额外断言 jar 内 MC 引用为 official 名（`unzip -p | strings | grep -c 'net/minecraft'` 命中即 fail，intermediary `net/minecraft/class_` 命中即 fail）。
9. `Upload baritone-<mc>`（`actions/upload-artifact@v4`，retention 14 天）+ 上传 BUILD-info.json（含 `proguard:false`、`class_major`、选中 task、lock SHA、JDK）。

### build-legacy / build-modern job

1. Checkout（本仓，`fetch-depth: 0`，preprocessor 需要 tag 描述）。
2. Setup JDK 25 / zulu（**两组统一 25**，H 裁决第三条；legacy 的 Java 21 由 toolchain 与 `options.release` 承担）。
3. Setup Gradle + 断言 root Gradle 9.7.0、loom 变体与节点组一致（legacy=`fabric-loom-remap`，modern=`fabric-loom`；1.21.11 物理留 legacy 但 `namespace=mojmap`，加配置期断言 `namespace == "mojmap"`，见 N 线 I-31 结论）。
4. `Download same-run baritone`（`actions/download-artifact@v4`，`name: baritone-<mc>`，`continue-on-error: true`；缺失则由依赖解析走远端或 flatDir）。
5. `Pre-build contract checks`：`:<mc>:tasks --all` 断言 modern 组**不存在** `remapJar`/`downgradeJar`/`replaceJar` 且 `build.dependsOn jar`；legacy 组存在 `shadowJar → remapJar` 链；`altoclef.mixins.json` 按节点生成 `compatibilityLevel`（1.21.5–1.21.11 = JAVA_21，26.x = JAVA_25）；I-43 表中 16 个注入点在 26.x 产物上用 `javap`/字符串扫描核对 Mojmap 名，两个低置信点（MixinLocalPlayer、SlotClickMixin）允许 `require=0` 但必须在 summary 里列为待 runClient 项。
6. `Compile`——`:<mc>:compileJava`（先编译，错误列表直接产出 I-42/I-39 的真实签名清单并上传为 artifact，供 B/G 回填）。
7. `Build`——`:<mc>:build`（modern 实为 jar）；`-Ptarget=modern/legacy` 按组传入。
8. `Jar asserts`——fabric.mod.json 存在、`mixins[].config` 指向本节点生成的文件、class major 符合分组、无 intermediary 名残留（modern）。
9. `Optional runClient smoke`（`if: 节点属于 {1.21.11, 26.1, 26.3}`，需 xvfb 或 TenorClef port-check 式 headless 审计）；断言 `defaultRequire=1` 下 14 类 mixin 全注入、无 MixinApplyError、两个 `require=0` 点实际命中；未跑的节点在 summary 明写「未做客户端冒烟」。
10. `Upload altoclef-<mc>`（v4，独立命名，retention 14 天）。

`gate` job `needs: [build-legacy, build-modern, probe]`，只做汇总断言（10 个 `altoclef-*.jar` 齐全、MC 集合等于期望、26.x 均标 experimental 除非 runClient 通过）；`release` job `needs: [gate, probe]`，stage-release 从 probe.json + 各 BUILD-info 渲染 body，未核实字段一律落第二段「未核实/未能验证/不代表不存在」。

## 四、probe 与矩阵回写的失败模式表

| 实际情形 | 分类 | 矩阵写入 | selected | 是否红 |
|---|---|---|---|---|
| Runner 直连 Pages 200 且是 jar | available | available-from-maven | remote | 否 |
| Pages 404 + P18=200 | missing | missing | self_build | 否 |
| Pages 403 policy | blocked_by_policy | blocked_by_policy | self_build | 否 |
| Pages 200 但返回 HTML 软 404 | html_instead_of_artifact | unverified | self_build | 否（summary 告警） |
| P01 或 P18 非 200 | unverified（整批） | 不写 | unverified | 是（对照失效） |
| P12/P15/P22/P23/P26 任一返回 200 | problems 非空 | 不写 | — | 是（exit 2，人工复核） |
| P19 truncated=true | problems 非空 | 不写 | — | 是 |
| P24 补丁数≠4 | problems 非空 | 不写 | — | 是 |
| PR / tag / dispatch 触发 | 正常分类 | 不写（--no-write 语义） | 照常计算 | 否 |

最后一行是防环的关键：CI 只在 main push 上以 PR 形式回写 CSV，PR 自身触发的 workflow 走只读路径，不会出现「CI 改 CI 输入」。

## 五、只有 GitHub Runner 或实编能定的项（逐条最小命令）

下表的共同点是：结论依赖 Runner 的网络位置（沙盒出站被策略拒）、依赖 Gradle 任务注册表、或依赖真实 JVM/客户端运行时，普通出网读取无法替代。每条给最小可执行命令与期望产物，按 S 序列排期。

| 编号 | 待定项 | 最小命令草案 | 运行环境 | 判据 | 排期 |
|---|---|---|---|---|---|
| R-01 | P13/P14/P17 真实字节与 sha256、Pages P21–P26 真值 | `bash scripts/ci/probe-baritone.sh --json probe.json`（第二章全文） | GitHub-hosted Runner，main push 或 workflow_dispatch | probe.json result=pass，5 条负向对照 passed/inconclusive | S20 |
| R-02 | 26.x `:fabric:` 产物 task 名（remapJar 是否存在） | `./gradlew :26.1:tasks --all --no-daemon -q \| grep -iE 'jar\|proguard'` 与 `:fabric:tasks --all`（在 baritone 26.1 检出目录、JDK 25/zulu 下） | Runner，baritone-build leg 26.1/26.2 | 无 remapJar/remapSourcesJar/downgradeJar；选中 unoptimizedJar 或 jar；黑名单不命中 | S16 前，随首条 26.x leg |
| R-03 | I-43 两个低置信注入点运行时可注入 | `./gradlew :26.1:runClient`（xvfb-run 或 TenorClef port-check），日志 grep `MixinApplyError` 与 `require=0` 命中数 | Runner 或本地有 MC 26.1 客户端 | getPitch/getYaw、internalOnSlotClick 实际命中；未命中即按 N 表改 wrote名 | S11 / S16 闸门 |
| R-04 | I-31 残留成员级差异（mapping-26.1 是否真一个条目都不需要） | `./gradlew :26.1:compileJava --no-daemon 2>&1 \| tee compile-26.1.log` | Runner，JDK 25 | 零错误→不建文件；仅「成员改名」错误→建稀疏 mapping-26.1-1.21.11.txt | S12 |
| R-05 | I-42/I-39 1.21.11 与 26.x 真实签名（DimensionType、PlayerInventory、SlotActionType→ClickType、PortalManager、CalculationContext、MovementTraverse、ToolSet） | `./gradlew :1.21.11:compileJava :26.1:compileJava --continue 2>&1 \| tee` + 对 MC jar `javap -p -classpath <mc.jar> net.minecraft.world.entity.player.Player` 等 | Runner/本地，需 MC jar（loom 已下载） | 错误列表 + javap 输出落成签名表，回写 mapping 与 @Pattern | S07 / S11 |
| R-06 | I-08 `builtBy classes` 可用、modern 组任务图 | `./gradlew :26.3:tasks --all --no-daemon -q && ./gradlew :26.3:build --dry-run` | Runner，JDK 25 | 任务图无 remapJar/downgradeJar/replaceJar，build→jar→classes | S13 |
| R-07 | I-29 多 loom 大版本同根 classloader 冲突 | `./gradlew :1.21.1:help :26.1:help --no-daemon`（根工程同时 apply loom 1.7 与 1.18） | Runner | 配置期无 `Could not load`/`NoSuchMethodError`；若冲突则启用 included build 物理隔离 | S03 后首次双组构建 |
| R-08 | I-30 `createNode("26.x", …, "")` 空串标签被 preprocessor 接受 | `./gradlew :26.1:compileJava --no-daemon`（配置期即判） | Runner | 不报 unknown namespace；否则改 `"mojmap"` 并重跑 R-04 | S13 |
| R-09 | I-38 MiranCZ 4 patch 在 1.21.5/1.21.8/1.21.10 的 rebase 冲突量 | `git apply --3way patches/*.patch; echo $?`（在 cabaletta 对应分支检出上） | Runner baritone-build leg 或 B 线本地 | 0 → 直接产出；非 0 → 记录冲突 hunk 交 B 重写 | S04–S08 |
| R-10 | shadow 8.1.1 / jvmdg 1.2.2 在 Gradle 9.7.0 + JDK 25 可用 | `./gradlew :26.1:shadowJar --no-daemon`（jvmdg 仅在 legacy 腿触发：`./gradlew :1.21.1:remapJar --no-daemon`） | Runner，JDK 25（Gradle JVM） | 无 `Unsupported class file major version 69`；legacy class major 65 | S03 / S13 |
| R-11 | I-58 `compatibilityLevel JAVA_8` 在 Java 25 被拒与否 | 随 R-03 的 runClient 日志断言 Mixin 配置解析 | Runner | 无 `Unsupported compatibility level`；按节点 JAVA_21/JAVA_25 | S11/S16 |
| R-12 | I-24 1.21.6 复用 1.21.8 jar（协议 771 vs 772）安全性 | 起 1.21.6 服务端 + 1.21.8 客户端冒烟，或直接在 BASELINE 降级为「声明支持」 | Runner，需 MC server/client | 能进世界→可用；否则文档只承诺编译通过 | 发布前，可永久降为声明支持 |
| R-13 | I-48 concurrency 表达式在 release 触发下不误取消 | `gh workflow run build.yml -f release=v1.21.4`，同时推一个普通 commit 观察 cancel 行为 | GitHub Runner（真实 Actions 调度） | release run 不被 cancel；不稳则拆 `release.yml` | S22 |
| R-14 | I-59 `:1.21.4:javadoc` 产物路径 | `./gradlew :1.21.4:javadoc --no-daemon && find . -path '*javadoc*index.html'` | Runner 或本地 | 路径与 F javadoc-publish 草案一致，否则改草案 | S19 前任意时机 |
| R-15 | Actions artifact 真实下载端点（K 线 `unverified_for_real_id`） | 由 R-01 的 P16→P17 动态 id 链路覆盖，不单独跑 | Runner | P17 status=available 且 zip 可 unzip -t | S20 |
| R-16 | 26.x 嵌套 Baritone jar 内 MC 引用为 official 名（H 裁决第四条的「待实测」前提） | `unzip -p baritone-26.1.jar <MC-class>.class \| javap -p -` 或 strings 扫 `class_` 前缀 | Runner，baritone-build 26.x leg | 零 intermediary 名；命中即改 `implementation+include` 为不 include + experimental | S16 闸门 |

R-02 与 R-16 是整条 26.x 线的命门：J 线读构建脚本判为 `:fabric:remapJar`、L 线判非混淆 loom 不注册 remapJar，两者只能由同一次 `:fabric:tasks --all` 裁决，所以第三章 baritone-build 第 6 步被放在编译之前、且解析到 remapJar 直接 fail——宁可第一条 26.x leg 红着停住，也不能让一个错误的 task 名产出一个看似成功、实则全混淆的 jar 被 include 进 AltoClef。

R-03/R-11 是唯一能证明「26.x 真的能进世界」的手段，class-major 与 jar 结构自检替代不了；在它们通过前，F 线 release body 必须保留 experimental 与「未做客户端冒烟」两段措辞，这条已写进 F 第六章模板，不允许删改。

## 六、交付边界

本轮只产出 `docs/version-data/N-剩余核实.json`、`N-采集记录.md`、`N-probe脚本.md` 三个文件。未改 BASELINE.md、baritone-versions.json、docs/agent/ 下 A–I 任何报告、J/K/L/M 线输出、任何构建脚本与 .github 文件；未 git commit / push / 切分支。脚本为待落盘文本，需在 S20 由 F 线写入 `scripts/ci/probe-baritone.sh` 并同步 `update-matrix-csv.py` 的值域白名单后首次 dispatch 验证；在 Runner 实跑出 probe.json 之前，K 线矩阵所有 `mirancz` / `official_release` 列继续保持 `unverified` / `blocked_by_policy`。
