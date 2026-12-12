@echo off
title Happy Tails Alliance - Full-Stack Launcher

set "PROFILE=%~1"
if not "%PROFILE%"=="" goto :launch

if not "%DB_PASSWORD%"=="" (
    set "PROFILE=dev"
    goto :launch
)

set /p "DB_PASSWORD=Enter PostgreSQL password for happy_tails_db [leave blank for H2 test mode]: "
if "%DB_PASSWORD%"=="" (
    set "PROFILE=test"
) else (
    set "PROFILE=dev"
)

:launch
echo.
echo ==================================================
echo   Happy Tails Alliance - Starting Backend + Frontend
echo   Backend Profile: %PROFILE%
echo ==================================================
echo.

start "Happy Tails Backend (Port 8080)" cmd /k "cd /d "%~dp0backend" && mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=%PROFILE%"
start "Happy Tails Frontend (Port 3000)" cmd /k "cd /d "%~dp0frontend-demo" && npm run dev"

echo Waiting 5 seconds before opening http://localhost:3000 ...
timeout /t 5 /nobreak > nul
start http://localhost:3000

echo Both servers launched in separate windows.
pause
