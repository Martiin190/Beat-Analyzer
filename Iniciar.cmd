@echo off
setlocal
cd /d "%~dp0"
set "APP_JAR=%~dp0dist\ProyectoTfg.jar"
if not exist "%APP_JAR%" set "APP_JAR=%~dp0target\ProyectoTfg.jar"
if not exist "%APP_JAR%" (
    echo Compila primero el proyecto desde NetBeans o ejecuta Compilar.ps1.
    pause
    exit /b 1
)
if exist "C:\Program Files\Apache NetBeans\jdk\bin\javaw.exe" (
    start "" "C:\Program Files\Apache NetBeans\jdk\bin\javaw.exe" "-Dproyectotfg.home=%~dp0." -jar "%APP_JAR%"
) else (
    start "" javaw.exe "-Dproyectotfg.home=%~dp0." -jar "%APP_JAR%"
)
