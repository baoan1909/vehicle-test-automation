param(
    [string]$BackendPath = 'C:/DiskD/VehicleManagementProject/vehicle-management-backend/vehicle-management'
)

$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
$backend = (Resolve-Path -LiteralPath $BackendPath).Path
$maven = Join-Path $backend 'mvnw.cmd'
$fixture = Join-Path $project '.local/qa-sepay-fixture.json'

if (!(Test-Path -LiteralPath $maven -PathType Leaf)) { throw 'The Maven wrapper is missing.' }
if (Test-Path -LiteralPath $fixture) { throw 'An existing SePay QA configuration is already present.' }
if (Get-NetTCPConnection -LocalPort 8082 -State Listen -ErrorAction SilentlyContinue) {
    throw 'The local simulation port 8082 is already in use.'
}
$secret = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
$settings = @{
    SERVER_ADDRESS = '127.0.0.1'
    SERVER_PORT = '8082'
    DB_HOST = '127.0.0.1'
    DB_PORT = '5434'
    DB_NAME = 'vehicle_management_db'
    SEPAY_ENABLED = 'true'
    SEPAY_QR_BASE_URL = 'http://127.0.0.1:8082/qa/qr-preview'
    SEPAY_BANK_CODE = 'MB'
    SEPAY_ACCOUNT_NUMBER = '0000000000'
    SEPAY_ACCOUNT_HOLDER = 'QA SIMULATION'
    SEPAY_TRANSFER_PREFIX = 'QA'
    SEPAY_WEBHOOK_SECRET = $secret
    SEPAY_MONTHLY_TRANSACTION_LIMIT = '1000'
    VNPAY_ENABLED = 'false'
    APP_MAIL_ENABLED = 'false'
    CORS_ALLOWED_ORIGINS = 'http://localhost:5173,http://127.0.0.1:5173,http://127.0.0.1:5174'
    SPRING_JPA_SHOW_SQL = 'false'
}
$previous = @{}
foreach ($item in $settings.GetEnumerator()) {
    $previous[$item.Key] = [Environment]::GetEnvironmentVariable($item.Key, 'Process')
    [Environment]::SetEnvironmentVariable($item.Key, $item.Value, 'Process')
}
Push-Location -LiteralPath $backend
try {
    @{base='http://127.0.0.1:8082/vehicle-management/api';bank='MB';account='0000000000';secret=$secret} |
        ConvertTo-Json -Compress | Set-Content -LiteralPath $fixture -Encoding utf8NoBOM
    & $maven -q '-Dmaven.test.skip=true' spring-boot:run
    if ($LASTEXITCODE) { throw "The local simulation stopped with exit $LASTEXITCODE." }
} finally {
    Pop-Location
    foreach ($item in $previous.GetEnumerator()) {
        [Environment]::SetEnvironmentVariable($item.Key, $item.Value, 'Process')
    }
    if (Test-Path -LiteralPath $fixture -PathType Leaf) {
        $saved = Get-Content -LiteralPath $fixture -Raw -Encoding utf8 | ConvertFrom-Json
        if ($saved.secret -eq $secret) { Remove-Item -LiteralPath $fixture -Force }
    }
}
