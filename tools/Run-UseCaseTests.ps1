param(
    [ValidateRange(1,30)][int]$FromUC = 11,
    [ValidateRange(1,30)][int]$ToUC = 20,
    [ValidateSet('ALL','API','UI')][string]$Channel = 'ALL',
    [string]$CaseIds,
    [string]$ResumeDirectory,
    [ValidateSet('all','failed')][string]$ResumeMode = 'all',
    [string]$KatalonHome = (Join-Path $env:USERPROFILE '.katalon\packages\KS-11.7.0')
)
$ErrorActionPreference = 'Stop'
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
if ($FromUC -gt $ToUC) { throw 'FromUC must not exceed ToUC.' }
$automationRoot = [System.IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
# Native TC Scripts must run through Studio, not the historical JSON dispatcher.
$nativeScripts = Get-ChildItem -LiteralPath (Join-Path $automationRoot 'Scripts') -Filter '*.groovy' -Recurse -File |
    Select-String -SimpleMatch 'NativeContext.begin(' -List | Select-Object -First 1
if ($nativeScripts) { throw 'This project uses native TC Scripts. Run the Test Suites in Katalon Studio; this legacy metadata dispatcher cannot verify native Scripts. See docs/NATIVE_KEYWORD_MIGRATION.md.' }
$java = Join-Path $KatalonHome 'jre\bin\java.exe'
if (-not (Test-Path -LiteralPath $java)) { throw 'Katalon Java not found; specify KatalonHome.' }
$classes = Join-Path $automationRoot '.local\sdk-runner\classes'
New-Item -ItemType Directory -Force -Path $classes | Out-Null
$sdk = "$KatalonHome\plugins\*;$KatalonHome\plugins\org.codehaus.groovy_3.0.25.v202609301323-e2609\lib\*;$automationRoot\Drivers\*"
$keywords = @(Get-ChildItem -LiteralPath (Join-Path $automationRoot 'Keywords\qa') -Filter '*.groovy' -File | ForEach-Object { $_.FullName })
& $java '-Dfile.encoding=UTF-8' '-cp' $sdk 'org.codehaus.groovy.tools.FileSystemCompiler' '-d' $classes @keywords
if ($LASTEXITCODE -ne 0) { throw 'Keyword compilation failed.' }
$resume = 'none'
if ($ResumeDirectory) {
    $folder = (Resolve-Path -LiteralPath $ResumeDirectory).Path
    if (-not $folder.StartsWith((Join-Path $automationRoot 'Reports') + [System.IO.Path]::DirectorySeparatorChar, [System.StringComparison]::OrdinalIgnoreCase)) { throw 'ResumeDirectory must be a run inside this project Reports directory.' }
    $resume = $ResumeMode
} else {
    $folder = Join-Path $automationRoot ('Reports\KeywordSDK\' + (Get-Date -Format 'yyyyMMdd_HHmmssfff') + ('_UC{0:00}_UC{1:00}_{2}' -f $FromUC,$ToUC,$Channel))
}
New-Item -ItemType Directory -Force -Path $folder | Out-Null
Write-Host "SDK results: $folder"
Write-Host 'This runs the same project keywords against local HTTP APIs and Selenium, outside the native Studio runner.'
$arguments = @('-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8', '-Dstderr.encoding=UTF-8', '-Djava.awt.headless=true', '-Dqa.standalone=true',
    '-Dqa.executionSource=Katalon keyword SDK (Selenium/HTTP)', "-Dqa.projectDir=$automationRoot",
    "-Dqa.fromUc=$FromUC", "-Dqa.toUc=$ToUC", "-Dqa.channel=$Channel", "-Dqa.runFolder=$folder", "-Dqa.resume=$resume",
    "-Dqa.caseIds=$CaseIds", '-cp', "$classes;$sdk", 'groovy.ui.GroovyMain', (Join-Path $PSScriptRoot 'Run-UseCaseTests.groovy'))
& $java @arguments 2>&1 | Tee-Object -FilePath (Join-Path $folder ('console-' + (Get-Date -Format 'yyyyMMdd_HHmmssfff') + '.log'))
if ($LASTEXITCODE -ne 0) { throw "Test runner stopped unexpectedly. Inspect $folder; checkpoint is preserved." }
Write-Host "Run complete. Open $folder\TemplateReport\TestCases.pdf and execution.json for actual results."
