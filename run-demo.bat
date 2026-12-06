@echo off
setlocal
cd /d "%~dp0"

for /f %%i in ('docker compose -f docker-compose.demo.yml ps --status running -q 2^>nul') do set "RUNNING=1"
if defined RUNNING (
    echo Demo is already running! Frontend: http://localhost:3000
    exit /b 0
)

echo Stopping local Java/Node processes (if running)...
taskkill /F /IM java.exe /T >nul 2>&1
taskkill /F /IM node.exe /T >nul 2>&1

echo Resetting demo Docker stack...
docker compose -f docker-compose.demo.yml down -v

echo Building demo images...
docker compose -f docker-compose.demo.yml build
if errorlevel 1 (
    echo Build failed. Retrying with cached images ^(offline mode^)...
)

echo Starting demo stack...
docker compose -f docker-compose.demo.yml up -d
if errorlevel 1 (
    echo Stack FAILED to start. Check Docker Desktop / port conflicts, then retry.
    pause
    exit /b 1
)

echo Waiting for backend...
timeout /t 5 /nobreak >nul
curl -sf http://localhost:8080/actuator/health >nul 2>&1
if errorlevel 1 (
    echo Backend is still starting... check logs if it takes too long.
) else (
    echo Backend is UP!
)

echo.
echo Demo is starting... Frontend: http://localhost:3000  Admin: http://localhost:3000/admin/login
echo.
pause
endlocal
