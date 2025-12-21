@echo off
setlocal
cd /d "%~dp0"

echo ========================================
echo Lost & Found App - Build Script
echo ========================================
echo.
echo Cleaning and building project...
echo.

REM Run clean build
call gradlew.bat clean build --info

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo BUILD SUCCESSFUL!
    echo ========================================
    echo.
) else (
    echo.
    echo ========================================
    echo BUILD FAILED!
    echo ========================================
    echo.
)

pause
endlocal

