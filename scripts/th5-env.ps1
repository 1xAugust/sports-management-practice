# Dot-source from repository root: . .\scripts\th5-env.ps1
$dir = (Resolve-Path ".th5-local").Path
$env:TH5_PUBLIC_KEY_PATH = Join-Path $dir "public.key"
$env:TH5_PRIVATE_KEY_PATH = Join-Path $dir "private.key"
$env:TH5_SERVICE_KEY = (Get-Content (Join-Path $dir "service.key") -Raw).Trim()
$env:TH5_DEMO_PASSWORD = (Get-Content (Join-Path $dir "demo-password.txt") -Raw).Trim()
