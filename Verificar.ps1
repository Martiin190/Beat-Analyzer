param([switch]$Descargar)
$ErrorActionPreference = 'Stop'
Push-Location -LiteralPath $PSScriptRoot
try {
    & (Join-Path $PSScriptRoot 'Compilar.ps1')
    $java = 'C:\Program Files\Apache NetBeans\jdk\bin\java.exe'
    $arguments = @('-cp', 'target/test-classes;target/classes', 'es.tfg.proyectotfg.service.PruebasDescarga')
    if ($Descargar) { $arguments += '--descargar' }
    & $java @arguments
    if ($LASTEXITCODE -ne 0) { throw 'Han fallado las comprobaciones.' }
} finally { Pop-Location }
