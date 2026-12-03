param([string]$JavaHome = 'C:\Program Files\Apache NetBeans\jdk')
$ErrorActionPreference = 'Stop'
Push-Location -LiteralPath $PSScriptRoot
try {
    $env:JAVA_HOME = $JavaHome
    $maven = Get-Command mvn.cmd -ErrorAction SilentlyContinue
    $executable = if ($maven) { $maven.Source } else { 'C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd' }
    & $executable --no-transfer-progress package
    if ($LASTEXITCODE -ne 0) { throw 'No se ha podido compilar.' }
    New-Item -ItemType Directory -Path (Join-Path $PSScriptRoot 'dist') -Force | Out-Null
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'target\ProyectoTfg.jar') -Destination (Join-Path $PSScriptRoot 'dist\ProyectoTfg.jar') -Force
} finally { Pop-Location }
