$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$group = Join-Path $root "group-system"
$expected = "6b6680de8f2e76286382b563066aa8e593a3d07e"
if (!(Test-Path (Join-Path $group "source-code/pom.xml"))) {
    & git -C $root submodule update --init --recursive
    if ($LASTEXITCODE -ne 0) { throw "Cannot initialize group submodule" }
}
$actual = (& git -C $group rev-parse HEAD).Trim()
if ($actual -ne $expected) { throw "Group snapshot mismatch: $actual. Run git submodule update --init --recursive." }
$envFile = Join-Path $group ".env"
if (Test-Path $envFile) { Write-Host "Existing .env preserved. Verify demo mode and default ports."; return }
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
function New-LabSecret {
    $bytes = New-Object byte[] 36
    $rng.GetBytes($bytes)
    [Convert]::ToBase64String($bytes).Replace("+","-").Replace("/","_").TrimEnd("=")
}
$cfg = Get-Content (Join-Path $group ".env.example") -Raw
$cfg = $cfg -replace '(?m)^JWT_SECRET=.*$', ("JWT_SECRET=" + (New-LabSecret))
$cfg = $cfg -replace '(?m)^DB_PASSWORD=.*$', ("DB_PASSWORD=" + (New-LabSecret))
$cfg = $cfg -replace '(?m)^RABBITMQ_USERNAME=.*$', 'RABBITMQ_USERNAME=sportslab'
$cfg = $cfg -replace '(?m)^RABBITMQ_PASSWORD=.*$', ("RABBITMQ_PASSWORD=" + (New-LabSecret))
$cfg = $cfg -replace '(?m)^APP_DEMO_ENABLED=.*$', 'APP_DEMO_ENABLED=true'
$cfg = $cfg -replace '(?m)^APP_DEMO_SEED_USERS=.*$', 'APP_DEMO_SEED_USERS=true'
$cfg = $cfg -replace '(?m)^GRAFANA_ADMIN_PASSWORD=.*$', ("GRAFANA_ADMIN_PASSWORD=" + (New-LabSecret))
$cfg = $cfg -replace '(?m)^APP_TEST_FAULT_INJECTION_ENABLED=.*$', 'APP_TEST_FAULT_INJECTION_ENABLED=false'
[System.IO.File]::WriteAllText($envFile,$cfg,[System.Text.UTF8Encoding]::new($false))
$rng.Dispose()
Write-Host "Group snapshot verified; local .env created. Never commit or screenshot secrets."
