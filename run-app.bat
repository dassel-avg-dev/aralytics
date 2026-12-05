@echo off
setlocal EnableExtensions
cd /d "%~dp0"

if not exist "%~dp0.env" if exist "%~dp0.env.example" (
    copy /y "%~dp0.env.example" "%~dp0.env" >nul
    echo [OK] Created .env from .env.example ^(ENV=development^).
)

if exist "%~dp0.env" (
    for /f "usebackq eol=# tokens=1,* delims==" %%A in ("%~dp0.env") do (
        if not "%%A"=="" if not "%%B"=="" set "%%A=%%B"
    )
)
if "%SERVER_PORT%"=="" set "SERVER_PORT=8080"

set "RUN_MODE=local"
docker info >nul 2>&1
if not errorlevel 1 (
    docker compose version >nul 2>&1
    if not errorlevel 1 set "RUN_MODE=docker"
)

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0check-env.ps1" -Mode %RUN_MODE% -BackendPort %SERVER_PORT%
if errorlevel 1 (
    echo.
    echo Environment check failed. Fix the issues above and try again.
    if /i not "%~1"=="--no-pause" pause
    exit /b 1
)

if /i "%RUN_MODE%"=="docker" (
    echo.
    echo Starting PostgreSQL and backend with Docker Compose...
    docker compose up -d --build
    if errorlevel 1 (
        echo.
        echo Docker Compose startup failed.
        if /i not "%~1"=="--no-pause" pause
        exit /b 1
    )
    goto :launch_frontend
)

set "PROFILE_TO_USE="
if /i "%ENV%"=="production" set "PROFILE_TO_USE=prod"
if /i "%ENV%"=="prod" set "PROFILE_TO_USE=prod"
if "%PROFILE_TO_USE%"=="" if not "%SPRING_PROFILES_ACTIVE%"=="" set "PROFILE_TO_USE=%SPRING_PROFILES_ACTIVE%"
if "%PROFILE_TO_USE%"=="" set "PROFILE_TO_USE=dev,seed"
start "Aralytics Backend" /d "%~dp0backend" cmd /k ".\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=%PROFILE_TO_USE%"

:launch_frontend
powershell -NoProfile -Command "if (Test-NetConnection -ComputerName localhost -Port 3000 -InformationLevel Quiet -WarningAction SilentlyContinue) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    start "Aralytics Frontend" /d "%~dp0frontend" cmd /k "npm run dev"
) else (
    echo [OK] Frontend already running on http://localhost:3000
)

echo.
echo Waiting for backend ^(port %SERVER_PORT%^) and frontend ^(port 3000^) to become ready...
powershell -NoProfile -Command "$deadline = (Get-Date).AddSeconds(90); $backendOk = $false; $frontendOk = $false; while ((Get-Date) -lt $deadline) { if (-not $backendOk) { try { $r = Invoke-WebRequest -Uri 'http://localhost:%SERVER_PORT%/actuator/health/readiness' -UseBasicParsing -TimeoutSec 2; if ($r.StatusCode -eq 200) { $backendOk = $true } } catch {} }; if (-not $frontendOk) { try { $r = Invoke-WebRequest -Uri 'http://localhost:3000' -UseBasicParsing -TimeoutSec 2; if ($r.StatusCode -eq 200) { $frontendOk = $true } } catch {} }; if ($backendOk -and $frontendOk) { Write-Host '[OK] Backend and frontend are ready.' -ForegroundColor Green; exit 0 }; Start-Sleep -Seconds 2 }; Write-Host '[!] Timed out waiting for services after 90s; opening browser anyway.' -ForegroundColor Yellow; exit 0"
start "" "http://localhost:3000"

echo.
echo Aralytics is ready:
echo   Frontend:   http://localhost:3000
echo   Swagger UI: http://localhost:%SERVER_PORT%/swagger-ui.html
echo.
echo Demo credentials:
echo   Student: miguel@school.edu.ph / student123
echo   Teacher: maria.santos@university.edu.ph / teacher123
echo.
if /i "%RUN_MODE%"=="docker" (
    echo To stop: run "docker compose down" and close the Frontend window.
) else (
    echo To stop: close the Aralytics Backend and Aralytics Frontend windows.
)
echo.
if /i not "%~1"=="--no-pause" pause
endlocal
