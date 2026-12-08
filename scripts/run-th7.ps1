param([switch]$KeepRunning,[switch]$SkipBuild)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$group = Join-Path $root "group-system"
& (Join-Path $PSScriptRoot "init-group-lab.ps1")
function Test-LabPort([int]$Port) {
    $tcp = New-Object Net.Sockets.TcpClient
    try { return $tcp.ConnectAsync("127.0.0.1",$Port).Wait(300) -and $tcp.Connected } catch { return $false } finally { $tcp.Dispose() }
}
foreach ($port in @(5432,5672,15672,8761,8080,8081,8091,8082,8083,8084,8085,8086,8087,8088)) {
    if (Test-LabPort $port) { throw "Port $port already occupied. Stop older labs first; do not terminate unknown processes." }
}
$config=@{}
foreach($line in Get-Content (Join-Path $group ".env")){
    if($line -match '^([A-Z][A-Z0-9_]*)=(.*)$'){$config[$matches[1]]=$matches[2]}
}
foreach($key in @("JWT_SECRET","RABBITMQ_USERNAME","RABBITMQ_PASSWORD","APP_DEMO_ENABLED","APP_DEMO_SEED_USERS","CORS_ALLOWED_ORIGINS")){
    if($config.ContainsKey($key)){[Environment]::SetEnvironmentVariable($key,$config[$key],"Process")}
}
if($env:APP_DEMO_ENABLED -ne "true" -or $env:APP_DEMO_SEED_USERS -ne "true"){throw "Enable demo mode in local .env for this lab."}
if($config["RABBITMQ_PORT"] -ne "5672" -or $config["RABBITMQ_MGMT_PORT"] -ne "15672"){throw "TH7 group script requires default RabbitMQ ports"}
$ev=Join-Path $root "evidence/th7"
New-Item -ItemType Directory -Force $ev | Out-Null
$brokerStarted=$false
Push-Location $group
try {
    & docker compose -p sports-practice-th7 up -d --wait --wait-timeout 120 rabbitmq
    if ($LASTEXITCODE -ne 0) { throw "RabbitMQ failed to start" }
    $brokerStarted=$true
    Push-Location source-code
    try {
        if(!$SkipBuild){
            & .\mvnw.cmd -B -ntp -DskipTests package
            if($LASTEXITCODE -ne 0){throw "Maven package failed"}
        }
        $args7=@("-NoProfile","-ExecutionPolicy","Bypass","-File",".\test_th7_service_discovery.ps1")
        if($KeepRunning){$args7+="-KeepRunning"}
        & powershell.exe @args7 | Tee-Object -FilePath (Join-Path $ev "th7-run.txt")
        if($LASTEXITCODE -ne 0){throw "Group TH7 test failed. Inspect source-code/logs."}
        Write-Host "Group TH7 script completed. Review TC01-TC06 and actual distribution in evidence/th7/th7-run.txt."
    } finally { Pop-Location }
} finally {
    if($brokerStarted -and !$KeepRunning){ & docker compose -p sports-practice-th7 down }
    Pop-Location
}
