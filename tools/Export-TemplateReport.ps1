param(
    [string]$KatalonHome = (Join-Path $env:USERPROFILE '.katalon\packages\KS-11.7.0'),
    [string]$ReportDirectory,
    [string]$OutputDirectory
)

$ErrorActionPreference = 'Stop'
$automationRoot = [System.IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$javaLauncher = Join-Path $KatalonHome 'jre\bin\java.exe'
if (-not (Test-Path -LiteralPath $javaLauncher)) { throw 'Katalon Java runtime not found. Supply -KatalonHome with the installed Studio directory.' }
if ($ReportDirectory) {
    $junitPath = Join-Path ((Resolve-Path -LiteralPath $ReportDirectory).Path) 'JUnit_Report.xml'
    if (-not (Test-Path -LiteralPath $junitPath)) { throw 'ReportDirectory must contain JUnit_Report.xml.' }
} else {
    $latest = Get-ChildItem -LiteralPath (Join-Path $automationRoot 'Reports') -Filter JUnit_Report.xml -Recurse -File |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (-not $latest) { throw 'No suite report found. Run a Test Suite in Katalon Studio first.' }
    $junitPath = $latest.FullName
}
if (-not $OutputDirectory) { $OutputDirectory = Join-Path (Split-Path -Parent $junitPath) 'TemplateReport' }
$OutputDirectory = [System.IO.Path]::GetFullPath($OutputDirectory)
$classDirectory = Join-Path $automationRoot '.local\report-export\classes'
New-Item -ItemType Directory -Path $classDirectory -Force | Out-Null
$sdkClassPath = "$KatalonHome\plugins\*;$KatalonHome\plugins\org.codehaus.groovy_3.0.25.v202609301323-e2609\lib\*;$automationRoot\Drivers\*"
$keywordFiles = @(Get-ChildItem -LiteralPath (Join-Path $automationRoot 'Keywords\qa') -Filter '*.groovy' -File | ForEach-Object { $_.FullName })
& $javaLauncher '-cp' $sdkClassPath 'org.codehaus.groovy.tools.FileSystemCompiler' '-d' $classDirectory @keywordFiles
if ($LASTEXITCODE -ne 0) { throw 'Could not compile report exporter. Review the compiler output above.' }
$arguments = @(
    '-Djava.awt.headless=true',
    "-Dqa.projectDir=$automationRoot",
    '-Dqa.standalone=true',
    "-Dqa.junit=$junitPath",
    "-Dqa.output=$OutputDirectory",
    '-cp', "$classDirectory;$sdkClassPath",
    'groovy.ui.GroovyMain',
    (Join-Path $PSScriptRoot 'Export-TemplateReport.groovy')
)
& $javaLauncher @arguments
if ($LASTEXITCODE -ne 0) { throw 'Template report export failed. Review the error above.' }
Write-Host "Template CSV/PDF saved in: $OutputDirectory"
