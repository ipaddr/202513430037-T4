@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0"

echo ========================================
echo Lost & Found App - Build & Debug
echo ========================================
echo.
echo Gradle Version Check...
call gradlew.bat --version
echo.
echo ========================================
echo Starting Clean Build...
echo ========================================
echo.

REM Run clean build with verbose output
call gradlew.bat clean build -v 2>&1

echo.
echo ========================================
if %ERRORLEVEL% EQU 0 (
    echo BUILD SUCCESSFUL!
) else (
    echo BUILD FAILED - Check errors above
)
echo ========================================
echo.

pause
endlocal

