param(
    [string]$ProjectRoot = 'C:\DiskD\test_automation\VehicleManagement_Automation',
    [string]$FrontendPath = 'C:\DiskD\VehicleManagementProject\vehicle-management-frontend\vehicle_management_react'
)
$ErrorActionPreference = 'Stop'
$configuration = Get-Content -LiteralPath (Join-Path $ProjectRoot '.local\config.json') -Raw | ConvertFrom-Json
$webAddress = [Uri]$configuration.webBaseUrl
if ($webAddress.Host -notin @('localhost', '127.0.0.1')) { throw 'Automatic recovery only supports a local frontend.' }
function Test-Frontend {
    try { return (Invoke-WebRequest -Uri $webAddress.AbsoluteUri -UseBasicParsing -TimeoutSec 3).StatusCode -eq 200 }
    catch { return $false }
}
if (Test-Frontend) { Write-Output 'FRONTEND_HEALTHY'; exit 0 }
$socket = [System.Net.Sockets.TcpClient]::new()
try {
    try { $socket.Connect('127.0.0.1', $webAddress.Port) } catch [System.Net.Sockets.SocketException] { }
    if ($socket.Connected) { throw 'Frontend port is occupied by an unresponsive service; recovery will not terminate it.' }
} finally { $socket.Dispose() }
$logDirectory = Join-Path $ProjectRoot '.local\frontend-recovery'
New-Item -ItemType Directory -Force -Path $logDirectory | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd-HHmmssfff'
$launcher = Join-Path $ProjectRoot 'tools\Start-TestFrontend.ps1'
$arguments = @('-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', ('"' + $launcher + '"'), '-FrontendPath', ('"' + $FrontendPath + '"'))
$process = Start-Process -FilePath 'powershell.exe' -ArgumentList $arguments -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logDirectory ($stamp + '.out.log')) -RedirectStandardError (Join-Path $logDirectory ($stamp + '.err.log'))
$event = @{ time = (Get-Date).ToUniversalTime().ToString('o'); event = 'frontend_restart'; processId = $process.Id; web = $webAddress.AbsoluteUri }
($event | ConvertTo-Json -Compress) | Add-Content -LiteralPath (Join-Path $logDirectory 'events.jsonl') -Encoding UTF8
for ($attempt = 0; $attempt -lt 240; $attempt++) {
    if (Test-Frontend) { Write-Output 'FRONTEND_RECOVERED'; exit 0 }
    $process.Refresh()
    if ($process.HasExited) { throw 'Frontend build or preview failed. Inspect .local/frontend-recovery logs.' }
    Start-Sleep -Milliseconds 500
}
throw 'Frontend did not become healthy within 120 seconds.'
