#!/usr/bin/env bash
# .github/scripts/probe.sh —— P01–P26 供应链实测（N-probe脚本.md 第二章全文落地）
# 输出 probe.json（恒写，含 selected/status/evidence）；矩阵 CSV 仅在 main push + 双对照 200 + probe pass 时经 update-matrix-csv.py 生成 diff 供 PR 回写。
# 依赖：bash 4+、curl、python3。无需 jq。用法：bash .github/scripts/probe.sh [--json probe.json] [--csv <csv>] [--no-write]
set -uo pipefail
export LC_ALL=C

JSON="probe.json"; CSV="docs/agent/D-依赖供应链-矩阵.csv"; NO_WRITE=0
while [ $# -gt 0 ]; do
  case "$1" in
    --json) JSON="${2:?}"; shift 2;;
    --csv) CSV="${2:?}"; shift 2;;
    --no-write) NO_WRITE=1; shift;;
    *) echo "unknown arg: $1" >&2; exit 2;;
  esac
done
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
UPDATER="${UPDATER:-$HERE/update-matrix-csv.py}"
RAW="$(mktemp -d)"; trap 'rm -rf "$RAW"' EXIT
CHECKED_AT="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
API="https://api.github.com"
TOKEN="${GITHUB_TOKEN:-${BARITONE_PROBE_TOKEN:-}}"

# ---- 写回门禁：仅 main 上的 push，且显式未禁写 ----
WRITE=0
if [ "$NO_WRITE" != "1" ] && [ "${NO_WRITE:-0}" != "1" ] \
   && [ "${GITHUB_EVENT_NAME:-}" = "push" ] && [ "${GITHUB_REF:-}" = "refs/heads/main" ]; then WRITE=1; fi
echo "write_back=$WRITE event=${GITHUB_EVENT_NAME:-local} ref=${GITHUB_REF:-local}"

# ---- 取原始状态码 + body + content-type + size，不默认跟随重定向（302 单独记录）----
# 输出：code|effective_code|content_type|size|final_url|body_file
probe_url() {
  local id="$1" url="$2" follow="${3:-0}" args=() code ct size final eff
  args=(-sS -o "$RAW/$id.body" -D "$RAW/$id.hdr" -w '%{http_code} %{size_download} %{url_effective}'
        --max-time 25 --connect-timeout 8 --retry 1)
  [ "$follow" = "1" ] && args+=(-L)
  if [ -n "$TOKEN" ] && case "$url" in "$API"/*) true;; *) false;; esac; then
    args+=(-H "Authorization: Bearer $TOKEN")
  fi
  args+=(-H "Accept: application/vnd.github+json" -H "User-Agent: altoclef-probe/1.0")
  read -r code size final < <(curl "${args[@]}" "$url" 2>"$RAW/$id.err" || echo "000 0 $url")
  ct="$(tr -d '\r' < "$RAW/$id.hdr" 2>/dev/null | grep -i '^content-type:' | head -1 | cut -d: -f2- | cut -d';' -f1 | tr -d ' ' || true)"
  [ -n "$ct" ] || ct="-"
  eff="$code"
  echo "$code|$eff|$ct|${size:-0}|$final|$RAW/$id.body"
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
CTL_CAB=$(awk -F'\t' '$1=="P01"{split($5,a,"|");print a[1]}' "$RAW/records.tsv")
CTL_MIR=$(awk -F'\t' '$1=="P18"{split($5,a,"|");print a[1]}' "$RAW/records.tsv")
echo "control cabaletta=$CTL_CAB mirancz=$CTL_MIR"

# ===== P02–P11：10 个官方 tag 的 release 元数据（asset 按 Baritone mod_version 命名）=====
i=2
for tag in v1.11.3 v1.12.0 v1.13.1 v1.14.0 v1.15.0 v1.16.0 v1.17.0 v1.18.0 v1.19.0 v1.20.0; do
  id=$(printf 'P%02d' "$i")
  record "$id" "$API/repos/cabaletta/baritone/releases/tags/$tag" 200 release
  i=$((i+1))
done
# ===== P12：负向对照 1/5——不存在的 tag v1.13.0 =====
record P12 "$API/repos/cabaletta/baritone/releases/tags/v1.13.0" 404 negative_control
# ===== P13/P14/P15：资产实体下载（跟随 302 到 release-assets）+ 负向 asset 名 =====
record P13 "https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-1.20.0.jar" 200 artifact 1
record P14 "https://github.com/cabaletta/baritone/releases/download/v1.20.0/checksums.txt" 200 artifact 1
# 负向对照 2/5：官方 asset 按 mod_version 命名，不存在按 MC 版本命名的 26.3 asset
record P15 "https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-26.3.jar" 404 negative_control 1
# ===== P16/P17：Actions artifact（id 动态取，禁止硬编码；89 天过期）=====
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
# ===== P21/P22/P23/P26：Pages 实体（受控网络常为 policy，Runner 才有真值）=====
MIR="https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric"
record P21 "$MIR/1.21.1/baritone-unoptimized-fabric-1.21.1.jar" 200 pages 1
# 负向对照 3/5、4/5：maven 只到 1.21/1.21.1，1.21.4 补丁产物与 26.3 均不应存在
record P22 "$MIR/1.21.4/baritone-unoptimized-fabric-1.21.4.jar" 404 negative_control 1
record P23 "$MIR/26.3/baritone-unoptimized-fabric-26.3.jar" 404 negative_control 1
# 负向对照 5/5：历史布局 baritone-unoptimized（无 -fabric）不存在
record P26 "https://mirancz.github.io/maven/cabaletta/baritone-unoptimized/1.21.1/" 404 negative_control 1

# ===== 汇总、四级分类、断言、写 probe.json =====
python3 - "$RAW/records.tsv" "$JSON" "$CHECKED_AT" "$CTL_CAB" "$CTL_MIR" <<'PY'
import json,sys,os,re,hashlib,datetime
tsv,out,checked,cab,mir=sys.argv[1:6]
rows=[l.rstrip("\n").split("\t") for l in open(tsv) if l.strip()]
MC_BY_PROBE={"P02":"1.11.3","P03":"1.12.0","P04":"1.13.1","P05":"1.14.0","P06":"1.15.0",
 "P07":"1.16.0","P08":"1.17.0","P09":"1.18.0","P10":"1.19.0","P11":"1.20.0"}
NODES=["1.21.1","1.21.3","1.21.4","1.21.5","1.21.8","1.21.10","1.21.11","26.1","26.2","26.3"]
VALID={"available","missing","blocked_by_policy","access_controlled","unreachable",
       "html_instead_of_artifact","unverified","self_build"}
def body(p):
    try: return open(p,"rb").read()
    except Exception: return b""
def classify(code,ctype,size,b,control_ok):
    """四级硬信号：200=available/软404；403=policy/access；404=missing/unverified；000=unreachable。"""
    b=(b or b"").lower()
    if code=="000": return "unreachable"
    if code in ("301","302","303","307","308"): return "unverified"  # 未跟随的重定向不判 available
    if code=="200":
        if b"<!doctype html" in b[:512] or b"<html" in b[:512] or "html" in (ctype or "").lower():
            return "html_instead_of_artifact"
        if int(size or 0)<=0: return "unverified"
        return "available"
    if code=="403":
        return "blocked_by_policy" if (b"policy_default_denied" in b or (b"policy" in b and b"denied" in b)) else "access_controlled"
    if code=="429": return "access_controlled"
    if code=="404": return "missing" if control_ok else "unverified"
    return "unverified"
recs={}; problems=[]
for r in rows:
    pid,url,expect,role,raw=(r+[""]*5)[:5]
    code,eff,ct,size,final,bfile=(raw.split("|")+[""]*6)[:6]
    ct="" if ct=="-" else ct
    domain_pages = "mirancz.github.io" in url
    control_ok = (mir=="200") if domain_pages else ((cab=="200") if "cabaletta/baritone" in url else (cab=="200" and mir=="200"))
    st=classify(code,ct,size,body(bfile),control_ok)
    ev={"source":"curl raw HTTP","url":url,"http":int(code) if code.isdigit() else code,
        "content_type":ct or None,"size_download":int(size or 0),"final_url":final or None,
        "control":"P18(MiranCZ/maven)=%s"%mir if domain_pages else "P01(cabaletta/baritone)=%s"%cab,
        "expect":int(expect),"role":role,"checked_at":checked}
    if b"policy_default_denied" in body(bfile).lower(): ev["body_marker"]="policy_default_denied"
    recs[pid]={"id":pid,"status":st,"evidence":ev}
    if st not in VALID: problems.append(f"{pid} 状态越界: {st}")
    if role=="negative_control":
        if st=="available": problems.append(f"{pid} 负向对照返回 available，命名/布局假设已失效")
        elif expect=="404" and st=="missing": ev["negative_control"]="passed"
        elif st in ("blocked_by_policy","unreachable","unverified","access_controlled","html_instead_of_artifact"):
            ev["negative_control"]="inconclusive_kept_unverified"
        else: problems.append(f"{pid} 负向对照状态异常: {st}")
    elif role not in ("control",) and expect=="200" and st!="available":
        ev["positive_note"]=f"正向条目未达 available（{st}），下游按 self_build 处理"

# release asset 命名断言：asset 名必须等于 tag 去 v（baritone-unoptimized-fabric-<mod_version>.jar）
for pid,mv in MC_BY_PROBE.items():
    r=recs.get(pid)
    if not r: continue
    bfile=os.path.join(os.path.dirname(tsv), pid+".body")
    want=f"baritone-unoptimized-fabric-{mv}.jar"
    r["asset_name_expected"]=want
    try:
        d=json.load(open(bfile)); names=[a.get("name") for a in d.get("assets",[])]
        r["asset_count"]=len(names)
        if r["status"]=="available":
            r["asset_name_ok"]= want in names
            if not r["asset_name_ok"]: problems.append(f"{pid} asset 命名不符，期望 {want}，实际 {names}")
    except Exception:
        r["asset_name_ok"]=None
# P13 sha256 与 P14 checksums.txt 比对（仅两者都 available 时）
if recs.get("P13",{}).get("status")=="available" and recs.get("P14",{}).get("status")=="available":
    d=os.path.dirname(tsv)
    h=hashlib.sha256(open(os.path.join(d,"P13.body"),"rb").read()).hexdigest()
    txt=open(os.path.join(d,"P14.body"),"rb").read().decode("utf-8","ignore")
    recs["P13"]["sha256"]=h; recs["P14"]["checksums_matches"]= h in txt
    if h not in txt: problems.append("P13 sha256 不在 P14 checksums.txt 中")
# P16 生命周期（89 天，仅记录不硬断言）
if recs.get("P16",{}).get("status")=="available":
    try:
        d=json.load(open(os.path.join(os.path.dirname(tsv),"P16.body")))
        arts=d.get("artifacts") or []
        recs["P16"]["artifact_count"]=len(arts)
        recs["P16"]["names"]=sorted({a.get("name") for a in arts})
        ttl=set()
        for a in arts:
            try:
                f=lambda s: datetime.datetime.fromisoformat(s.replace("Z","+00:00"))
                ttl.add(round((f(a["expires_at"])-f(a["created_at"])).total_seconds()/86400))
            except Exception: pass
        recs["P16"]["ttl_days_observed"]=sorted(ttl)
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
# P20 metadata（只记录，动态版本一律禁）
if recs.get("P20",{}).get("status")=="available":
    txt=open(os.path.join(os.path.dirname(tsv),"P20.body"),"rb").read().decode("utf-8","ignore")
    m=re.search(r"<release>([^<]+)</release>",txt); recs["P20"]["release"]=m.group(1) if m else None
    recs["P20"]["dynamic_version_allowed"]=False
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
# ---- 节点级结论：只有 available 才 remote；凡非 available 一律 self_build；控制面挂 → unverified ----
ctl_ok = cab=="200" and mir=="200"
nodes={}
mirror_nodes={"1.21.1","1.21.4"}
NODE_PROBE={"1.21.3":"P02","1.21.5":"P03","1.21.8":"P04","1.21.10":"P06","1.21.11":"P08"}
for n in NODES:
    if not ctl_ok:
        nodes[n]={"selected":"unverified","mirancz":"unverified","official_release":"unverified","reason":"control_failed"}
        continue
    p21=recs.get("P21",{}).get("status")
    if n in mirror_nodes:
        ms = p21 if n=="1.21.1" else recs.get("P22",{}).get("status")
        rs = recs.get("P05" if n=="1.21.4" else "P02",{}).get("status")
        if ms=="available":
            nodes[n]={"selected":"remote","mirancz":"available","official_release":rs,"source":"MiranCZ/baritone_altoclef patched dist"}
        else:
            nodes[n]={"selected":"self_build","mirancz":ms,"official_release":rs,
                      "source":"self_build_from_locked_branch" + (" (probe inconclusive)" if ms!="missing" else "")}
    elif n in NODE_PROBE:
        pid=NODE_PROBE[n]; rs=recs.get(pid,{}).get("status","unverified")
        if rs=="available":
            nodes[n]={"selected":"remote","mirancz":"missing","official_release":"available","probe":pid}
        else:
            nodes[n]={"selected":"self_build","mirancz":"missing","official_release":rs,"probe":pid,
                      "source":"self_build_from_locked_branch"}
    else:  # 26.x 官方无按 MC 命名的 asset（P23/P15 实证），恒自建模
        nodes[n]={"selected":"self_build","mirancz":"missing","official_release":"missing",
                  "source":"self_build (26.x 无按 MC 命名的官方 Release asset)"}
# 硬不变量：selected=remote 必须有 available 证据；unverified 永不写成 available
for n,v in nodes.items():
    if v["selected"]=="remote" and not (v.get("official_release")=="available" or v.get("mirancz")=="available"):
        problems.append(f"{n} selected=remote 但无 available 证据")
    if v["selected"] not in ("remote","self_build","unverified"):
        problems.append(f"{n} selected 越界: {v['selected']}")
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

# ---- 条件回写矩阵（仅 main push + 双对照 200 + probe pass）：生成 .new 供 PR 使用，CI 不直推 main ----
if [ "$WRITE" = "1" ] && [ "${CTL_CAB:-}" = "200" ] && [ "${CTL_MIR:-}" = "200" ] && [ "$rc" -eq 0 ]; then
  python3 "$UPDATER" --csv "$CSV" --json "$JSON" --out "$CSV.new" \
    && echo "matrix diff prepared at $CSV.new; open PR via peter-evans/create-pull-request" \
    || echo "::warning::matrix update failed; probe.json kept, CSV untouched"
else
  echo "matrix write skipped (write_back=$WRITE controls=$CTL_CAB/$CTL_MIR probe_rc=$rc); probe.json only"
fi
if [ "${GITHUB_OUTPUT:-}" ]; then
  printf 'result=%s\n' "$(python3 -c "import json;print(json.load(open('$JSON'))['result'])" 2>/dev/null || echo unverified)" >> "$GITHUB_OUTPUT"
fi
exit "$rc"
