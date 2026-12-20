param(
    [string]$KatalonHome = (Join-Path $env:USERPROFILE '.katalon\packages\KS-11.7.0')
)
$ErrorActionPreference='Stop'
$automationRoot=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$javaLauncher=Join-Path $KatalonHome 'jre\bin\java.exe'
if(-not (Test-Path -LiteralPath $javaLauncher)){throw 'Katalon runtime not found. Supply -KatalonHome.'}
$groovyBundle=Get-ChildItem -LiteralPath (Join-Path $KatalonHome 'plugins') -Directory -Filter 'org.codehaus.groovy_*' | Sort-Object Name -Descending | Select-Object -First 1
if(-not $groovyBundle){throw 'Katalon Groovy bundle not found.'}
$taskTempRoot=[IO.Path]::GetFullPath([IO.Path]::GetTempPath())
$taskScratch=Join-Path $taskTempRoot ('katalon-bug-check-'+[guid]::NewGuid().ToString('N'))
$taskClasses=Join-Path $taskScratch 'classes'
$taskFixture=Join-Path $taskScratch 'fixture-project'
$proofRoot=Join-Path $automationRoot '.local\validation\bug-reports'
$sdkClassPath="$KatalonHome\plugins\*;$($groovyBundle.FullName)\lib\*;$automationRoot\Drivers\*"
try {
    New-Item -ItemType Directory -Force -Path $taskClasses,"$taskFixture\Include",$proofRoot | Out-Null
    Copy-Item -LiteralPath "$automationRoot\Include\data" -Destination "$taskFixture\Include" -Recurse
    Copy-Item -LiteralPath "$automationRoot\Include\steps" -Destination "$taskFixture\Include" -Recurse
    New-Item -ItemType Directory -Force -Path "$taskFixture\Include\templates" | Out-Null
    Copy-Item -LiteralPath "$automationRoot\Include\templates\BugReportTemplate.docx" -Destination "$taskFixture\Include\templates\BugReportTemplate.docx"
    $sources=@(Get-ChildItem -LiteralPath "$automationRoot\Keywords" -Recurse -Filter '*.groovy' | ForEach-Object {$_.FullName})
    $sources+=Join-Path $automationRoot 'Test Listeners\TemplateReportListener.groovy'
    & $javaLauncher '-Xmx2g' '-Dfile.encoding=UTF-8' '-Dgroovy.antlr4=false' '-cp' $sdkClassPath org.codehaus.groovy.tools.FileSystemCompiler '--encoding' 'UTF-8' '-d' $taskClasses @sources *> "$taskScratch\compile.log"
    if($LASTEXITCODE -ne 0){Get-Content -LiteralPath "$taskScratch\compile.log" -Tail 35;throw 'Keyword compilation failed.'}
    & $javaLauncher '-Xmx2g' '-Dfile.encoding=UTF-8' '-Dgroovy.antlr4=false' "-Dqa.projectDir=$taskFixture" '-cp' "$taskClasses;$sdkClassPath" groovy.ui.GroovyMain (Join-Path $PSScriptRoot 'Validate-BugReports.groovy') *> "$taskScratch\check.log"
    if($LASTEXITCODE -ne 0){Get-Content -LiteralPath "$taskScratch\check.log" -Tail 20;throw 'Isolated bug report regression failed.'}
    Copy-Item -LiteralPath "$taskFixture\nonpass-validation.json" -Destination "$proofRoot\validation.json" -Force
    Write-Output 'PASS: four-status bug report selection, status preservation and export regression checks. No business test executed.'
    Write-Output "Evidence: $proofRoot\validation.json"
} finally {
    # Only remove this invocation's absolute, verified temporary child directory.
    $taskResolved=[IO.Path]::GetFullPath($taskScratch)
    if($taskResolved.StartsWith($taskTempRoot,[StringComparison]::OrdinalIgnoreCase) -and (Split-Path -Leaf $taskResolved) -like 'katalon-bug-check-*' -and $taskResolved -ne $taskTempRoot -and (Test-Path -LiteralPath $taskResolved)){
        Remove-Item -LiteralPath $taskResolved -Recurse -Force
    }
}
