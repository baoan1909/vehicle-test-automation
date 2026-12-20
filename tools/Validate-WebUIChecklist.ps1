param([string]$KatalonHome=(Join-Path $env:USERPROFILE '.katalon\packages\KS-11.7.0'))
$ErrorActionPreference='Stop'
$automationRoot=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$javaLauncher=Join-Path $KatalonHome 'jre\bin\java.exe'
if(-not (Test-Path -LiteralPath $javaLauncher)){throw 'Katalon Java runtime not found. Supply -KatalonHome.'}
$groovyBundle=Get-ChildItem -LiteralPath (Join-Path $KatalonHome 'plugins') -Directory -Filter 'org.codehaus.groovy_*' | Sort-Object Name -Descending | Select-Object -First 1
if(-not $groovyBundle){throw 'Katalon Groovy bundle not found.'}
$sdkClassPath="$KatalonHome\plugins\*;$($groovyBundle.FullName)\lib\*;$automationRoot\Drivers\*"
$taskTempRoot=[IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd('\')
$taskClasses=[IO.Path]::GetFullPath((Join-Path $taskTempRoot ('katalon-checklist-'+[guid]::NewGuid().ToString('N'))))
if(-not $taskClasses.StartsWith($taskTempRoot+'\',[StringComparison]::OrdinalIgnoreCase)){throw 'Unexpected temporary path'}
New-Item -ItemType Directory -Path $taskClasses | Out-Null
try {
    $keywordFiles=@(Get-ChildItem -LiteralPath (Join-Path $automationRoot 'Keywords\qa') -Filter '*.groovy' -File | ForEach-Object {$_.FullName})
    & $javaLauncher '-Dfile.encoding=UTF-8' '-Dgroovy.antlr4=false' '-cp' $sdkClassPath 'org.codehaus.groovy.tools.FileSystemCompiler' '-d' $taskClasses @keywordFiles
    if($LASTEXITCODE -ne 0){throw 'Keyword compilation failed.'}
    & $javaLauncher '-Xmx2g' '-Dfile.encoding=UTF-8' '-Dgroovy.antlr4=false' "-Dqa.projectDir=$automationRoot" '-cp' "$taskClasses;$sdkClassPath" 'groovy.ui.GroovyMain' (Join-Path $PSScriptRoot 'Validate-WebUIChecklist.groovy')
    if($LASTEXITCODE -ne 0){throw 'WebUI checklist validation failed.'}
} finally {
    $taskResolved=[IO.Path]::GetFullPath($taskClasses)
    if($taskResolved.StartsWith($taskTempRoot+'\katalon-checklist-',[StringComparison]::OrdinalIgnoreCase) -and (Split-Path -Leaf $taskResolved) -match '^katalon-checklist-[a-f0-9]{32}$'){
        Remove-Item -LiteralPath $taskResolved -Recurse -Force
    }
}
