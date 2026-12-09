@echo off
setlocal EnableExtensions
cd /d "%~dp0"

set "ACTION=start"
set "BUILD_FLAG="
set "RESET_DB=0"
set "NO_PAUSE=0"

for %%A in (%*) do (
    if /i "%%~A"=="stop" set "ACTION=stop"
    if /i "%%~A"=="--build" set "BUILD_FLAG=--build"
    if /i "%%~A"=="--reset" set "RESET_DB=1"
    if /i "%%~A"=="--no-pause" set "NO_PAUSE=1"
    if /i "%%~A"=="--help" goto :usage
    if /i "%%~A"=="-h" goto :usage
    if "%%~A"=="/?" goto :usage
)

docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Desktop is not running. Start Docker Desktop and try again.
    if "%NO_PAUSE%"=="0" pause
    exit /b 1
)
docker compose version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Compose is unavailable. Update Docker Desktop and try again.
    if "%NO_PAUSE%"=="0" pause
    exit /b 1
)

if /i "%ACTION%"=="stop" (
    docker compose -f docker-compose.demo.yml down
    if errorlevel 1 (
        echo [ERROR] Failed to stop Aralytics backend containers.
        if "%NO_PAUSE%"=="0" pause
        exit /b 1
    )
    echo [OK] Aralytics backend stopped ^(database volume preserved^).
    if "%NO_PAUSE%"=="0" pause
    exit /b 0
)

if not exist "%~dp0.env" if exist "%~dp0.env.example" (
    copy /y "%~dp0.env.example" "%~dp0.env" >nul
    echo [OK] Created .env from .env.example.
)

if exist "%~dp0.env" (
    for /f "usebackq eol=# tokens=1,* delims==" %%A in ("%~dp0.env") do (
        if not "%%A"=="" if not "%%B"=="" set "%%A=%%B"
    )
)
if "%BACKEND_PORT%"=="" set "BACKEND_PORT=8080"

docker rm -f aralytics-frontend aralytics-demo-frontend aralytics-backend >nul 2>&1

if "%RESET_DB%"=="1" (
    echo Resetting demo database volume...
    docker compose -f docker-compose.demo.yml down -v
    if errorlevel 1 (
        echo [ERROR] Failed to reset demo database volume.
        if "%NO_PAUSE%"=="0" pause
        exit /b 1
    )
)

echo.
echo Starting PostgreSQL and backend ^(dev,seed^) via Docker Compose...
docker compose -f docker-compose.demo.yml up -d %BUILD_FLAG% db backend
if errorlevel 1 (
    echo.
    echo [ERROR] Docker Compose startup failed. Check Docker logs or port %BACKEND_PORT% conflicts.
    if "%NO_PAUSE%"=="0" pause
    exit /b 1
)

echo.
echo Waiting for backend readiness ^(port %BACKEND_PORT%^)...
powershell -NoProfile -Command "$deadline = (Get-Date).AddSeconds(90); while ((Get-Date) -lt $deadline) { try { $r = Invoke-WebRequest -Uri 'http://localhost:%BACKEND_PORT%/actuator/health/readiness' -UseBasicParsing -TimeoutSec 2; if ($r.StatusCode -eq 200) { Write-Host '[OK] Backend is ready.' -ForegroundColor Green; exit 0 } } catch {}; Start-Sleep -Seconds 2 }; Write-Host '[!] Timed out waiting for backend readiness after 90s; check logs with: docker compose -f docker-compose.demo.yml logs backend' -ForegroundColor Yellow; exit 0"

echo.
echo Aralytics Backend is running:
echo   API:        http://localhost:%BACKEND_PORT%
echo   Swagger UI: http://localhost:%BACKEND_PORT%/swagger-ui.html
echo   Readiness:  http://localhost:%BACKEND_PORT%/actuator/health/readiness
echo.
echo Demo credentials:
echo   Student: miguel@school.edu.ph / student123
echo   Teacher: maria.santos@university.edu.ph / teacher123
echo.
echo Run frontend locally with hot reload: cd frontend ^&^& npm run dev
echo Stop: backend.bat stop   ^|   Rebuild: backend.bat --build   ^|   Reset DB: backend.bat --reset
echo.
if "%NO_PAUSE%"=="0" pause
exit /b 0

:usage
echo.
echo Usage: backend.bat [stop] [--build] [--reset] [--no-pause]
echo   ^(no args^)   Start PostgreSQL + backend ^(dev,seed^) only; keeps port 3000 free
echo   stop        Stop backend and db containers ^(preserves database volume^)
echo   --build     Rebuild the backend Docker image before starting
echo   --reset     Wipe the demo database volume ^(down -v^) before starting
echo   --no-pause  Exit immediately without pausing at the end
echo.
exit /b 0
