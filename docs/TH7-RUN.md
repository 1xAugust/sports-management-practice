# TH7 run (Windows PowerShell)

Stop all previous Java processes and compose projects without -v. Clone branch th7 into TH7.
```powershell
java scripts/Th5Keys.java
docker compose -p sports-th7 -f compose.th5.yml up -d
```
Run registry first in separate terminal: mvn -f service-registry/pom.xml spring-boot:run.
Run auth, athlete, match, tournament each in separate terminal, first dot-source . .\scripts\th5-env.ps1 then mvn -f <name>-service/pom.xml spring-boot:run.
Wait for first Tournament to initialize schema; in second tournament terminal:
```powershell
. .\scripts\th5-env.ps1
$env:SERVER_PORT="8091"
$env:EUREKA_INSTANCE_ID="tournament-service:8091"
mvn -f tournament-service/pom.xml spring-boot:run
```
Notification optional for registry demo but included in complete TH8 deployment; to run locally start RabbitMQ with a local broker and then mvn -f notification-service/pom.xml spring-boot:run. Registry should show the started services. Dashboard http://localhost:8761.
```powershell
.\scripts\th7-setup.ps1
$id=(Get-Content .th5-local/th7-context.json -Raw|ConvertFrom-Json).tournamentId
.\scripts\th7-probe.ps1 -TournamentId $id -Count 20 -RequireBoth -Label baseline
```
Stop 8091 terminal using Ctrl+C, wait for dashboard update and client fetch; run:
```powershell
.\scripts\th7-probe.ps1 -TournamentId $id -Count 10 -ExpectedInstance "tournament-service:8081" -Label one-down
```
Stop 8081 too, wait for registry convergence:
```powershell
.\scripts\th7-probe.ps1 -TournamentId $id -Count 3 -ExpectedStatus 503 -Label all-down
```
Restart both and wait for registration:
```powershell
.\scripts\th7-probe.ps1 -TournamentId $id -Count 20 -RequireBoth -Label recovery
```
Capture screenshots of registry, instance info, setup result, baseline distribution, single instance, both down and 503, recovery and DB persistence. Import postman/TH7.postman_collection.json for additional API proof. Set demoPassword locally and tournamentId from context, never export populated secrets. TH6 collection still applies with registry and fault flags enabled only in the lab.
