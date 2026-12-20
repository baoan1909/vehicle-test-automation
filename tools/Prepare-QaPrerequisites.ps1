param(
 [Parameter(Mandatory=$true)][string]$BackendEnvFile,
 [ValidateSet("All", "PhysicalCard", "DisposableCustomer", "Inventory", "AcceptanceCustomers")][string]$Fixture = "All",
 [string]$KatalonHome="$env:USERPROFILE\.katalon\packages\KS-11.7.0"
)
$ErrorActionPreference='Stop'
$taskProject=Split-Path -Parent $PSScriptRoot
$taskEnv=(Resolve-Path -LiteralPath $BackendEnvFile).Path
$taskScratch=Join-Path ([IO.Path]::GetTempPath()) ('katalon-qa-setup-'+[guid]::NewGuid().ToString('N'))
$taskScratch=[IO.Path]::GetFullPath($taskScratch)
$taskTemp=[IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd('\')+'\'
if(-not $taskScratch.StartsWith($taskTemp,[StringComparison]::OrdinalIgnoreCase)){throw 'Unsafe scratch path'}
New-Item -ItemType Directory -Path $taskScratch | Out-Null
try {
 $taskGroovy=Get-ChildItem -LiteralPath "$KatalonHome\plugins" -Directory -Filter 'org.codehaus.groovy_*' | Select-Object -First 1
 if(-not $taskGroovy){throw 'Katalon Groovy runtime not found'}
 $taskCp="$KatalonHome\plugins\*;$($taskGroovy.FullName)\lib\*;$taskProject\Drivers\*"
 $taskSources=@(Get-ChildItem -LiteralPath "$taskProject\Keywords" -Recurse -Filter '*.groovy' | ForEach-Object {$_.FullName})
 & "$KatalonHome\jre\bin\java.exe" '-Dfile.encoding=UTF-8' '-Dgroovy.antlr4=false' '-cp' $taskCp org.codehaus.groovy.tools.FileSystemCompiler '--encoding' 'UTF-8' '-d' "$taskScratch\classes" @taskSources
 if($LASTEXITCODE -ne 0){throw 'QA keyword compilation failed'}
 & "$KatalonHome\jre\bin\java.exe" '-Dfile.encoding=UTF-8' '-Dgroovy.antlr4=false' "-Dqa.projectDir=$taskProject" "-Dqa.backendEnvFile=$taskEnv" "-Dqa.fixture=$Fixture" '-cp' "$taskScratch\classes;$taskCp" groovy.ui.GroovyMain "$PSScriptRoot\Prepare-QaPrerequisites.groovy"
 if($LASTEXITCODE -ne 0){throw 'QA bootstrap failed; existing private ownership checkpoints were retained.'}
} finally {
 if([IO.Path]::GetFullPath($taskScratch).StartsWith($taskTemp,[StringComparison]::OrdinalIgnoreCase)){
  Remove-Item -LiteralPath $taskScratch -Recurse -Force
 }
}
