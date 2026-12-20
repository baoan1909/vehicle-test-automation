param(
    [string]$ResultsFile,
    [string]$ReportDirectory,
    [string]$OutputDirectory,
    [string]$KatalonHome=(Join-Path $env:USERPROFILE '.katalon\packages\KS-11.7.0')
)
$ErrorActionPreference='Stop'
$automationRoot=[System.IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
if($ResultsFile -and $ReportDirectory) { throw 'Use ResultsFile or ReportDirectory, not both.' }
if($ReportDirectory) { $ResultsFile=Join-Path ((Resolve-Path -LiteralPath $ReportDirectory).Path) 'JUnit_Report.xml' }
if(-not $ResultsFile) { throw 'Supply ResultsFile (JSON/JUnit) or ReportDirectory containing JUnit_Report.xml.' }
$source=(Resolve-Path -LiteralPath $ResultsFile).Path
if(-not $OutputDirectory) { $OutputDirectory=Join-Path (Split-Path -Parent $source) 'BugReports' }
$OutputDirectory=[System.IO.Path]::GetFullPath($OutputDirectory)
$java=Join-Path $KatalonHome 'jre\bin\java.exe'
if(-not(Test-Path -LiteralPath $java)) { throw 'Katalon Java runtime not found. Supply KatalonHome.' }
$groovy=Get-ChildItem -LiteralPath (Join-Path $KatalonHome 'plugins') -Directory -Filter 'org.codehaus.groovy_*' | Sort-Object Name -Descending | Select-Object -First 1
if(-not $groovy) { throw 'Katalon Groovy runtime not found.' }
$sdk="$KatalonHome\plugins\*;$($groovy.FullName)\lib\*;$automationRoot\Drivers\*"
$compileRoot=Join-Path ([System.IO.Path]::GetTempPath()) ('vehicle-bug-export-'+[guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $compileRoot -Force | Out-Null
try {
    $keywords=@(Get-ChildItem -LiteralPath (Join-Path $automationRoot 'Keywords\qa') -File -Filter '*.groovy' | ForEach-Object { $_.FullName })
    & $java '-Dfile.encoding=UTF-8' '-cp' $sdk 'org.codehaus.groovy.tools.FileSystemCompiler' '-d' $compileRoot @keywords
    if($LASTEXITCODE -ne 0) { throw 'Cannot compile bug exporter. Check compiler output.' }
    & $java '-Dfile.encoding=UTF-8' "-Dqa.projectDir=$automationRoot" "-Dqa.bugs.results=$source" "-Dqa.bugs.output=$OutputDirectory" '-cp' "$compileRoot;$sdk" 'groovy.ui.GroovyMain' (Join-Path $PSScriptRoot 'Export-BugReports.groovy')
    if($LASTEXITCODE -ne 0) { throw 'Bug report export failed.' }
} finally {
    $resolvedCompile=[System.IO.Path]::GetFullPath($compileRoot)
    $tempParent=[System.IO.Path]::GetFullPath([System.IO.Path]::GetTempPath()).TrimEnd('\')
    if(([System.IO.Path]::GetDirectoryName($resolvedCompile) -eq $tempParent) -and ([System.IO.Path]::GetFileName($resolvedCompile) -like 'vehicle-bug-export-*')) { Remove-Item -LiteralPath $resolvedCompile -Recurse -Force }
}
