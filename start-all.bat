@echo off
setlocal
title Happy Tails Alliance — Full-Stack Launcher

set PROFILE=%1
if "%PROFILE%"=="" set PROFILE=test

echo ==================================================
echo   Happy Tails Alliance - Starting Backend + Demo UI
echo   Backend Profile: %PROFILE% (pass "dev" for PostgreSQL)
echo ==================================================
echo.

start "Happy Tails Backend (Port 8080)" cmd /k "cd /d "%~dp0backend" && mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=%PROFILE%"
start "Happy Tails Frontend Demo (Port 3000)" cmd /k "cd /d "%~dp0frontend-demo" && npm run dev"

echo Waiting a few seconds before opening http://localhost:3000 ...
timeout /t 5 /nobreak > nul
start http://localhost:3000

echo Both servers launched in separate windows.
endlocal
