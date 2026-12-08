param([Parameter(Mandatory=$true)][long]$TournamentId,[int]$Count=20,[int]$ExpectedStatus=200,[string]$ExpectedInstance="",[switch]$RequireBoth,[string]$Label="baseline")
$ErrorActionPreference="Stop"
$pwd=(Get-Content .th5-local/demo-password.txt -Raw).Trim()
$login=Invoke-RestMethod -Method Post -Uri "http://localhost:8083/api/v1/auth/login" -ContentType "application/json" -Body (@{username="organizer01";password=$pwd}|ConvertTo-Json)
if(!$login.accessToken){throw "Login failed"}
$headers=@{Authorization="Bearer "+$login.accessToken}
$rows=for($i=1;$i -le $Count;$i++){
  $status=200;$instance=""
  try{$res=Invoke-RestMethod -Uri "http://localhost:8082/api/v1/matches/discovery/tournament-instance?tournamentId=$TournamentId" -Headers $headers -TimeoutSec 10;$instance=$res.instanceId}
  catch{if($_.Exception.Response){$status=[int]$_.Exception.Response.StatusCode}else{$status=0}}
  [pscustomobject]@{Request=$i;HTTP=$status;Instance=$instance;PASS=($status -eq $ExpectedStatus -and ($ExpectedStatus -ne 200 -or ($instance -and (!$ExpectedInstance -or $instance -eq $ExpectedInstance))))}
}
$rows|Format-Table -AutoSize
New-Item -ItemType Directory -Force .th5-local/evidence|Out-Null
$rows|Export-Csv ".th5-local/evidence/th7-$Label.csv" -NoTypeInformation
$rows|Group-Object HTTP,Instance|Select-Object Count,Name|Format-Table -AutoSize
if(($rows|Where-Object {!$_.PASS}) -or ($RequireBoth -and (@($rows|Where-Object {$_.HTTP -eq 200}|Select-Object -ExpandProperty Instance -Unique).Count -lt 2))){throw "Discovery check failed; inspect registry and results"}
Write-Host "PASS: $Count/$Count requests ($Label)"
