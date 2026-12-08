$ErrorActionPreference="Stop"
$pwd=(Get-Content .th5-local/demo-password.txt -Raw).Trim()
$login=Invoke-RestMethod -Method Post -Uri "http://localhost:8083/api/v1/auth/login" -ContentType "application/json" -Body (@{username="organizer01";password=$pwd}|ConvertTo-Json)
$headers=@{Authorization="Bearer "+$login.accessToken}
$d=Get-Date
$t=Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/tournaments" -Headers $headers -ContentType "application/json" -Body (@{name="TH7 Discovery Cup";description="Demo";location="Ha Noi";status="OPEN";startDate=$d.AddDays(5).ToString("yyyy-MM-dd");endDate=$d.AddDays(10).ToString("yyyy-MM-dd");registrationStartDate=$d.AddDays(-1).ToString("yyyy-MM-dd");registrationEndDate=$d.AddDays(3).ToString("yyyy-MM-dd")}|ConvertTo-Json)
$m=Invoke-RestMethod -Method Post -Uri "http://localhost:8082/api/matches" -Headers $headers -ContentType "application/json" -Body (@{tournamentId=$t.id;round="Round 1";matchTime=$d.AddDays(6).ToString("yyyy-MM-dd")+"T09:00:00";location="Ha Noi";participant1="Team A";participant2="Team B"}|ConvertTo-Json)
@{tournamentId=$t.id;matchId=$m.id}|ConvertTo-Json|Set-Content .th5-local/th7-context.json
Write-Host "201 workflow: tournamentId=$($t.id), matchId=$($m.id)"
