@echo off
REM Windows batch script for parsing Finvoice XML files
REM Usage: parse-invoice.bat <xml-file-path>

setlocal
cd /d "%~dp0"

if "%1"=="" (
    echo Usage: parse-invoice.bat ^<xml-file-path^>
    echo.
    echo Available sample files:
    dir /b samples\*.xml
    exit /b 1
)

gradlew.bat parseFinvoice --args="%1" --console=plain -q
