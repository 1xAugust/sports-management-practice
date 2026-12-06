import argparse, json, csv, time
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.error import HTTPError, URLError
p = argparse.ArgumentParser(); p.add_argument('phase', choices=['normal','down','recovery','messaging'], nargs='?', default='normal'); args=p.parse_args()
root=Path(__file__).resolve().parents[1]; out=root/'docs'/'Minh_chung';out.mkdir(parents=True,exist_ok=True)
plan=json.loads((root/'scripts'/'test_plan.json').read_text(encoding='utf-8'))[args.phase]
match_id=None; results=[]
for name,method,port,path,body,expected in plan:
    url=f'http://localhost:{port}'+path.replace('{{matchId}}',str(match_id))
    req=Request(url, data=json.dumps(body).encode() if body is not None else None, method=method, headers={'Content-Type':'application/json','Accept':'application/json'})
    if name.startswith('17'): time.sleep(2)
    start=time.monotonic()
    try:
        with urlopen(req, timeout=15) as r: actual=r.status; raw=r.read().decode()
    except HTTPError as e: actual=e.code; raw=e.read().decode()
    except (URLError,TimeoutError) as e: actual=None; raw=str(e)
    try: payload=json.loads(raw)
    except ValueError: payload=raw
    ok=actual==expected
    if name[:2] in ('03','14','15') and actual==201:
        match_id=payload.get('id');ok=ok and match_id is not None and payload.get('tournamentId')==1
    if name.startswith('04') and ok: ok=isinstance(payload,dict) and payload.get('id')==match_id
    if name.startswith('09') and ok: ok=payload.get('tournamentId')==1
    if name.startswith('13') and ok: ok=payload.get('attempts')==3 and payload.get('code')=='TEMPORARILY_UNAVAILABLE'
    if name.startswith('16') and ok: ok=payload.get('status')=='FINISHED'
    if name.startswith('17') and ok: ok=isinstance(payload,list) and any(e.get('matchId')==match_id and e.get('event')=='MATCH_FINISHED' for e in payload)
    row=dict(test=name,method=method,url=url,expected=expected,actual=actual,result='PASS' if ok else 'FAIL',elapsed_ms=round((time.monotonic()-start)*1000),response=payload);results.append(row)
    print(f"{name}: expected={expected}, actual={actual}, {row['result']}")
(out/f'ket_qua_{args.phase}.json').write_text(json.dumps(results,ensure_ascii=False,indent=2),encoding='utf-8')
with (out/f'bang_kiem_thu_{args.phase}.csv').open('w',newline='',encoding='utf-8-sig') as f:
    w=csv.DictWriter(f,fieldnames=['test','method','url','expected','actual','result','elapsed_ms'],extrasaction='ignore');w.writeheader();w.writerows(results)
print(f"Ket qua: {sum(r['result']=='PASS' for r in results)}/{len(results)}. {out}")
raise SystemExit(0 if all(r['result']=='PASS' for r in results) else 1)
