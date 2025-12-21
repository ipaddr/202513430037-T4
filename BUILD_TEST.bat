#!/bin/bash
# Direct gradle build using full path - Windows Batch version

@echo off
setlocal enabledelayedexpansion

REM Get the directory where this script is
cd /d "%~dp0"

echo.
echo ==========================================
echo Lost & Found - Direct Build Test
echo ==========================================
echo.
echo Current directory: %cd%
echo.

REM List files to verify we're in the right place
echo Checking for gradlew.bat...
if exist gradlew.bat (
    echo ✓ gradlew.bat found
) else (
    echo ✗ gradlew.bat NOT found
    echo.
    echo Listing files:
    dir
    pause
    exit /b 1
)

echo.
echo Checking for app directory...
if exist app (
    echo ✓ app directory found
) else (
    echo ✗ app directory NOT found
    pause
    exit /b 1
)

echo.
echo ==========================================
echo Starting gradle build...
echo ==========================================
echo.

REM Run the actual build
call gradlew.bat clean build

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo ✓ BUILD SUCCESSFUL!
    echo ==========================================
) else (
    echo.
    echo ==========================================
    echo ✗ BUILD FAILED
    echo Check error message above
    echo ==========================================
)

pause
endlocal

