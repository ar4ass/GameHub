@echo off
setlocal
rem Selalu bekerja dari folder tempat file ini berada,
rem supaya database.db selalu berada di samping GameHub.jar.
cd /d "%~dp0"

if not exist "GameHub.jar" (
    echo GameHub.jar belum ada di folder ini.
    echo Build dulu dengan:  mvnw.cmd clean package
    pause
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo Java tidak ditemukan di PATH. Pasang JDK 25 atau lebih baru.
    pause
    exit /b 1
)

java --enable-native-access=ALL-UNNAMED -Dgamehub.database=database.db -jar GameHub.jar
set "KODE=%errorlevel%"

if not "%KODE%"=="0" (
    echo.
    echo GameHub berhenti dengan kode kesalahan %KODE%.
    pause
)
