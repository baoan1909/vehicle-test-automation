param(
    [string]$KatalonHome = (Join-Path $env:USERPROFILE '.katalon\packages\KS-11.7.0')
)
$ErrorActionPreference = 'Stop'
$automationRoot = [System.IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$javaLauncher = Join-Path $KatalonHome 'jre\bin\java.exe'
if (-not (Test-Path -LiteralPath $javaLauncher)) { throw 'Katalon Java runtime not found. Supply -KatalonHome.' }
$groovyBundle = Get-ChildItem -LiteralPath (Join-Path $KatalonHome 'plugins') -Directory -Filter 'org.codehaus.groovy_*' |
    Sort-Object Name -Descending | Select-Object -First 1
if (-not $groovyBundle) { throw 'Katalon Groovy bundle not found.' }
$sdkClassPath = "$KatalonHome\plugins\*;$($groovyBundle.FullName)\lib\*"
$arguments = @(
    '-Xmx2g', '-Dfile.encoding=UTF-8', '-Dgroovy.antlr4=false',
    "-Dqa.projectDir=$automationRoot", '-cp', $sdkClassPath,
    'groovy.ui.GroovyMain', (Join-Path $PSScriptRoot 'Validate-NativeScripts.groovy')
)
& $javaLauncher @arguments
if ($LASTEXITCODE -ne 0) { throw 'Native Script/Manual validation failed. Review the output above.' }
