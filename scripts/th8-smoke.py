"""Live TH7/TH8 integration and failure checks. Use ONLY on the local lab stack.
Creates demo data, stops/restarts containers, never deletes volumes or prints tokens.
Run after docker compose up -d --build --wait. No third-party Python packages.
"""
import collections, csv, datetime, json, pathlib, subprocess, time, urllib.request, urllib.error
ROOT=pathlib.Path(__file__).resolve().parents[1]
OUT=ROOT/".th5-local"/"evidence"
OUT.mkdir(parents=True,exist_ok=True)
rows=[]
probes=[]
ports={"service-registry":8761,"auth-service":8083,"athlete-service":8086,"tournament-service":8081,"tournament-service-2":8091,"match-service":8082,"notification-service":8084}
pwd=(ROOT/".th5-local"/"demo-password.txt").read_text().strip()
def compose(*args):
    subprocess.run(["docker","compose",*args],cwd=ROOT,check=True)
def api(port,path,method="GET",body=None,token=None,headers=None):
    h={"Accept":"application/json"}
    if token:h["Authorization"]="Bearer "+token
    if body is not None:h["Content-Type"]="application/json"
    if headers:h.update(headers)
    r=urllib.request.Request("http://127.0.0.1:"+str(port)+path,headers=h,method=method,data=json.dumps(body).encode() if body is not None else None)
    try:
        with urllib.request.urlopen(r,timeout=8) as resp:
            data=resp.read()
            return resp.status,json.loads(data) if data else None
    except urllib.error.HTTPError as ex:
        return ex.code,None
    except (urllib.error.URLError,TimeoutError,ConnectionError):
        return 0,None
def expect(port,path,status,**kw):
    actual,data=api(port,path,**kw)
    if actual!=status:raise AssertionError(f"{kw.get('method','GET')} :{port}{path}: expected {status}, got {actual}")
    return data
def wait_for(label,check,timeout=150):
    until=time.monotonic()+timeout
    while time.monotonic()<until:
        try:
            if check():return
        except (TypeError,KeyError,AttributeError,AssertionError):pass
        time.sleep(3)
    raise AssertionError(label+" did not converge")
def health():
    return all(api(p,"/actuator/health")[0]==200 for p in ports.values())
def registry():
    code,data=api(8761,"/eureka/apps")
    if code!=200 or not data:return {}
    apps=data["applications"].get("application",[])
    if isinstance(apps,dict):apps=[apps]
    result={}
    for app in apps:
        instances=app.get("instance",[])
        if isinstance(instances,dict):instances=[instances]
        result[app["name"]]=[x["instanceId"] for x in instances if x.get("status")=="UP"]
    return result
def registry_ready():
    reg=registry()
    return all(reg.get(x.upper()) for x in ("auth-service","athlete-service","tournament-service","match-service","notification-service")) and len(reg["TOURNAMENT-SERVICE"])==2
def login(name):
    return expect(8083,"/api/v1/auth/login",200,method="POST",body={"username":name,"password":pwd})["accessToken"]
def mark(case,detail):
    rows.append({"case":case,"result":"PASS","detail":detail})
    print(case,"PASS",detail,flush=True)
def record_probe(tid,token,label,count,expected=200,instance=None,both=False):
    found=[]
    for i in range(count):
        code,data=api(8082,"/api/v1/matches/discovery/tournament-instance?tournamentId="+str(tid),token=token)
        actual=data.get("instanceId") if isinstance(data,dict) else None
        probes.append({"phase":label,"request":i+1,"http":code,"instance":actual or ""})
        if code!=expected or (expected==200 and (not actual or (instance and actual!=instance))):
            raise AssertionError(f"{label} request {i+1}: HTTP {code}, instance {actual}")
        if actual:found.append(actual)
    if both and set(found)!={"tournament-service:8081","tournament-service:8091"}:raise AssertionError("Both instances not selected")
    return dict(collections.Counter(found))
def sql_count(service,table):
    n=service.replace("-db","")
    result=subprocess.check_output(["docker","compose","exec","-T",service,"psql","-U",n+"_app","-d",n+"_db","-Atc","SELECT COUNT(*) FROM "+table],cwd=ROOT,text=True)
    return int(result.strip())
def main():
    wait_for("health",health)
    wait_for("registry",registry_ready)
    mark("DEP01","All five business IDs registered; Tournament 2 UP; "+str(registry()))
    for name,p in ports.items():
        data=expect(p,"/actuator/health",200)
        assert data["status"]=="UP"
        print(f"{name} :{p} health UP")
    mark("DEP02","7 Java containers report UP")
    org,user,admin=login("organizer01"),login("user01"),login("admin01")
    day=datetime.datetime.now(datetime.timezone(datetime.timedelta(hours=7))).date()
    d=lambda n:(day+datetime.timedelta(days=n)).isoformat()
    t=expect(8081,"/api/tournaments",201,method="POST",token=org,body={"name":"TH8 Deployment Cup","description":"Lab","location":"Ha Noi","startDate":d(5),"endDate":d(10),"registrationStartDate":d(-1),"registrationEndDate":d(3),"status":"OPEN"})
    tid=t["id"]
    assert expect(8091,f"/api/tournaments/{tid}",200)["id"]==tid
    a=expect(8086,"/api/v1/athletes",201,method="POST",token=user,body={"fullName":"TH8 Demo Athlete","dateOfBirth":"2000-01-01","gender":"MALE","phone":"0901234567"})
    aid=a["id"]
    expect(8086,f"/api/v1/athletes/{aid}",200,method="PATCH",token=org,body={"healthStatus":"QUALIFIED"})
    regbody={"athleteId":aid,"tournamentId":tid}
    key={"Idempotency-Key":"th8-"+str(time.time_ns())}
    registration=expect(8081,"/api/v1/registrations",201,method="POST",body=regbody,token=user,headers=key)
    rid=registration["id"]
    assert expect(8091,"/api/v1/registrations",200,method="POST",body=regbody,token=user,headers=key)["id"]==rid
    matchbody={"tournamentId":tid,"round":"Round 1","matchTime":d(6)+"T09:00:00","location":"Ha Noi","participant1":"Team A","participant2":"Team B"}
    m=expect(8082,"/api/matches",201,method="POST",token=org,body=matchbody)
    mid=m["id"]
    assert expect(8082,f"/api/matches/{mid}/finish",200,method="POST",token=admin)["status"]=="FINISHED"
    wait_for("RabbitMQ event",lambda:any(x.get("matchId")==mid for x in (api(8084,"/api/notifications")[1] or [])))
    mark("BUS01",f"Registration {rid}, match {mid}, notification persisted; cross-instance idempotent replay")
    mark("TC03","20 real Consumer requests: "+str(record_probe(tid,org,"baseline",20,both=True)))
    before=sql_count("match-db","matches")
    compose("stop","tournament-service-2")
    wait_for("single Tournament",lambda:registry().get("TOURNAMENT-SERVICE")==["tournament-service:8081"])
    wait_for("consumer single",lambda:api(8082,f"/api/v1/matches/discovery/tournament-instance?tournamentId={tid}",token=org)[0]==200)
    time.sleep(5)
    mark("DEP03a","One provider stopped: "+str(record_probe(tid,org,"one-down",10,instance="tournament-service:8081")))
    compose("stop","tournament-service")
    wait_for("no Tournament",lambda:not registry().get("TOURNAMENT-SERVICE"))
    wait_for("consumer unavailable",lambda:api(8082,f"/api/v1/matches/discovery/tournament-instance?tournamentId={tid}",token=org)[0]==503)
    record_probe(tid,org,"all-down",3,expected=503)
    expect(8082,"/api/matches",503,method="POST",body=matchbody,token=org)
    assert sql_count("match-db","matches")==before
    mark("DEP03b","Both providers stopped: 503, no new match")
    compose("up","-d","--wait","--wait-timeout","240","tournament-service","tournament-service-2")
    wait_for("registry recovered",registry_ready)
    time.sleep(5)
    mark("DEP04","Provider recovery: "+str(record_probe(tid,org,"recovery",20,both=True)))
    compose("restart","tournament-db","notification-service")
    wait_for("DB and notification health",health)
    wait_for("persisted tournament",lambda:api(8081,f"/api/tournaments/{tid}")[0]==200)
    assert expect(8081,f"/api/v1/registrations/{rid}",200,token=user)["id"]==rid
    assert any(x["matchId"]==mid for x in expect(8084,"/api/notifications",200))
    mark("DEP05","Tournament DB restart and notification restart retain data")
    compose("down")
    compose("up","-d","--wait","--wait-timeout","240")
    wait_for("full stack health",health)
    wait_for("full registry",registry_ready)
    user=login("user01")
    assert expect(8086,f"/api/v1/athletes/{aid}",200,token=user)["id"]==aid
    assert expect(8091,f"/api/v1/registrations/{rid}",200,token=user)["id"]==rid
    assert expect(8082,f"/api/matches/{mid}",200)["status"]=="FINISHED"
    assert any(x["matchId"]==mid for x in expect(8084,"/api/notifications",200))
    mark("DEP06","Compose down/up without -v; athlete, registration, match, notification all retained")
    print("ALL LIVE CHECKS PASSED",flush=True)
try:
    main()
except Exception as ex:
    rows.append({"case":"failure","result":"FAIL","detail":str(ex)})
    raise
finally:
    (OUT/"th8-results.json").write_text(json.dumps(rows,indent=2),encoding="utf-8")
    with (OUT/"th8-load-balancing.csv").open("w",newline="",encoding="utf-8") as out:
        w=csv.DictWriter(out,fieldnames=["phase","request","http","instance"]);w.writeheader();w.writerows(probes)
