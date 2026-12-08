$ErrorActionPreference="Stop"
java scripts/Th5Keys.java
if($LASTEXITCODE -ne 0){throw "Key generation failed"}
if(Test-Path .env){Write-Host ".env already exists; preserving database credentials.";exit 0}
$rng=[System.Security.Cryptography.RandomNumberGenerator]::Create()
function New-Secret { $b=New-Object byte[] 24;$rng.GetBytes($b);return ([Convert]::ToBase64String($b)).Replace("+","-").Replace("/","_").TrimEnd("=") }
$lines=@()
foreach($name in @("AUTH_DB_PASSWORD","ATHLETE_DB_PASSWORD","TOURNAMENT_DB_PASSWORD","MATCH_DB_PASSWORD","NOTIFICATION_DB_PASSWORD","RABBITMQ_PASSWORD")){$lines+="$name=$(New-Secret)"}
$lines+="TH5_SERVICE_KEY="+(Get-Content .th5-local/service.key -Raw).Trim()
$lines+="TH5_DEMO_PASSWORD="+(Get-Content .th5-local/demo-password.txt -Raw).Trim()
$lines+="TH6_LAB_FAULTS=false"
$lines|Set-Content .env -Encoding ascii
$rng.Dispose()
Write-Host "TH8 local keys and .env ready. Never commit secrets."
