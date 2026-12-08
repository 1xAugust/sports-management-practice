param([switch]$SkipBuild,[switch]$KeepRunning)
$ErrorActionPreference = "Stop"
$root=Split-Path -Parent $PSScriptRoot
$group=Join-Path $root "group-system"
& (Join-Path $PSScriptRoot "init-group-lab.ps1")
$ev=Join-Path $root "evidence/th8"
New-Item -ItemType Directory -Force $ev | Out-Null
Push-Location $group
try {
    & docker compose -p sports-practice-th8 --env-file .env config -q
    if($LASTEXITCODE -ne 0){throw "Invalid Compose configuration"}
    $a=@("-NoProfile","-ExecutionPolicy","Bypass","-File",".\test_th8_deployment.ps1","-ComposeProjectName","sports-practice-th8","-EnvFile",".env","-ResultsDir",$ev)
    if($SkipBuild){$a+="-SkipBuild"}
    if($KeepRunning){$a+="-KeepRunning"}
    & powershell.exe @a | Tee-Object -FilePath (Join-Path $ev "th8-run.txt")
    if($LASTEXITCODE -ne 0){throw "Group TH8 test failed; inspect actual results and container logs"}
    Write-Host "Review evidence/th8/summary.json. Only actual successful cases count."
} finally { Pop-Location }
