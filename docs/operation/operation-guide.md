# TH8 Windows operation
Stop earlier Java processes and Compose projects (no -v). Clone th8 in a separate TH8 folder. Open Docker Desktop. Root PowerShell:
```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\th8-init.ps1
docker compose config -q
docker compose up -d --build --wait --wait-timeout 240
docker compose ps
Start-Process "http://localhost:8761"
```
Alternative initialization: py -3 scripts/th8-init.py. Use default ports when running scripts. Do not print full compose config (secrets). If PC has limited memory, close other applications, use Docker Desktop WSL2, and run sequential builds with docker compose build --parallel 1 only if supported by installed Compose; otherwise docker compose --parallel 1 build.
```powershell
8761,8083,8086,8081,8091,8082,8084 | ForEach-Object { $p=$_; "$p : $((Invoke-RestMethod "http://localhost:$p/actuator/health").status)" }
docker compose logs --tail 60 match-service
docker compose logs --tail 60 notification-service
```
Automated live verification (creates demo records, stops/restarts providers and DB, downs/ups stack without deleting volumes):
```powershell
py -3 scripts/th8-smoke.py
Get-Content .th5-local/evidence/th8-results.json
Import-Csv .th5-local/evidence/th8-load-balancing.csv | Group-Object phase,http,instance | Select-Object Count,Name
docker compose ps
```
Manual evidence: use TH7 setup/probe scripts; docker compose stop tournament-service-2, wait registry convergence, probe survivor; stop both, probe 503; docker compose up -d --wait tournament-service tournament-service-2, probe recovery; docker compose restart tournament-db; check same tournament and registration IDs; docker compose down then docker compose up -d --wait (no -v). Capture status, dashboard, health, log, test results, SQL and CI. Script retains safe results under .th5-local/evidence; copy only sanitized result files to docs/test/test-results.
```powershell
docker compose exec tournament-db psql -U tournament_app -d tournament_db -P pager=off -c "SELECT id, athlete_id, tournament_id, status FROM registrations ORDER BY id;"
docker compose exec notification-db psql -U notification_app -d notification_db -P pager=off -c "SELECT match_id, tournament_id, event FROM notifications ORDER BY match_id;"
docker compose down
```
Never run down -v when testing persistence. No screenshots of .env, Docker inspect environment, private keys, tokens or password hashes. If initialized .env exists, preserve it with the original named volumes and key files. Rotating credentials requires a planned DB password migration.
