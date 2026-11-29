param(
    [Parameter(Mandatory = $true)]
    [string]$FrontendPath,
    [string]$NodePath = 'C:\Program Files\nodejs\node.exe'
)

$ErrorActionPreference = 'Stop'
$automationRoot = [System.IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$frontendRoot = (Resolve-Path -LiteralPath $FrontendPath).Path
$viteEntry = Join-Path $frontendRoot 'node_modules\vite\bin\vite.js'
$configurationPath = Join-Path $automationRoot '.local\config.json'
if (-not (Test-Path -LiteralPath $viteEntry)) { throw 'Vite is not installed in FrontendPath. Install application dependencies first.' }
if (-not (Test-Path -LiteralPath $NodePath)) { throw 'Node.js was not found. Supply -NodePath with the installed node.exe path.' }
$configuration = if (Test-Path -LiteralPath $configurationPath) { Get-Content -LiteralPath $configurationPath -Raw | ConvertFrom-Json } else { $null }
$apiAddress = if ($configuration.apiBaseUrl) { $configuration.apiBaseUrl } else { 'http://localhost:8080/vehicle-management/api' }
$webAddress = if ($configuration.webBaseUrl) { [Uri]$configuration.webBaseUrl } else { [Uri]'http://localhost:5173' }
if ($webAddress.Host -notin @('localhost', '127.0.0.1')) { throw 'This helper is intended for a loopback test frontend.' }
$probe = [System.Net.Sockets.TcpClient]::new()
try {
    try { $probe.Connect('127.0.0.1', $webAddress.Port) } catch [System.Net.Sockets.SocketException] { }
    if ($probe.Connected) { throw "Port $($webAddress.Port) is occupied. Choose the existing frontend or close it before starting this preview." }
} finally { $probe.Dispose() }

$buildDirectory = [System.IO.Path]::GetFullPath((Join-Path $automationRoot '.local\frontend-dist'))
if (-not $buildDirectory.StartsWith($automationRoot + [System.IO.Path]::DirectorySeparatorChar, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw 'Build directory must remain inside the automation project.'
}
New-Item -ItemType Directory -Path (Join-Path $automationRoot '.local') -Force | Out-Null
$previousApi = $env:VITE_API_BASE_URL
$previousRedirect = $env:VITE_OIDC_REDIRECT_URI
$previousLocation = Get-Location
try {
    Set-Location -LiteralPath $frontendRoot
    $env:VITE_API_BASE_URL = $apiAddress.TrimEnd('/')
    $env:VITE_OIDC_REDIRECT_URI = $webAddress.GetLeftPart([System.UriPartial]::Authority) + '/login'
    & $NodePath $viteEntry build --outDir $buildDirectory
    if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed.' }
    Write-Host 'Keep this terminal open while running Katalon. Stop preview with Ctrl+C.'
    & $NodePath $viteEntry preview --host 127.0.0.1 --port $webAddress.Port --strictPort --outDir $buildDirectory
} finally {
    $env:VITE_API_BASE_URL = $previousApi
    $env:VITE_OIDC_REDIRECT_URI = $previousRedirect
    Set-Location -LiteralPath $previousLocation
}
