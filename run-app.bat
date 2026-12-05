@echo off
setlocal
cd /d "%~dp0"

if exist "%~dp0.env" (
    for /f "usebackq eol=# tokens=1,* delims==" %%A in ("%~dp0.env") do (
        if not "%%A"=="" set "%%A=%%B"
    )
)

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0check-env.ps1"
if errorlevel 1 (
    echo.
    echo Environment check failed. Fix the issues above and try again.
    pause
    exit /b 1
)

if /i not "%ENV%"=="production" if /i not "%ENV%"=="prod" (
    if "%GMAIL_USERNAME%"=="" set /p "GMAIL_USERNAME=Gmail address for password-reset mail (optional, Enter to skip): "
    if "%GMAIL_APP_PASSWORD%"=="" set /p "GMAIL_APP_PASSWORD=Gmail app password (optional, Enter to skip): "
)

set "PROFILE_TO_USE="
if /i "%ENV%"=="production" set "PROFILE_TO_USE=prod"
if /i "%ENV%"=="prod" set "PROFILE_TO_USE=prod"
if "%PROFILE_TO_USE%"=="" if "%SPRING_PROFILES_ACTIVE%"=="" set "PROFILE_TO_USE=dev,seed"
if not "%SPRING_PROFILES_ACTIVE%"=="" set "PROFILE_TO_USE=%SPRING_PROFILES_ACTIVE%"

set "PROFILE_ARG="
if not "%PROFILE_TO_USE%"=="" set "PROFILE_ARG= -Dspring-boot.run.profiles=%PROFILE_TO_USE%"
start "Aralytics Backend" /d "%~dp0backend" cmd /k ".\mvnw.cmd spring-boot:run%PROFILE_ARG%"
start "Aralytics Frontend" /d "%~dp0frontend" cmd /k "npm run dev"

echo.
if not "%PROFILE_TO_USE%"=="" (
    echo Backend starting on port 8080 with profile: %PROFILE_TO_USE%
) else (
    echo Backend starting on port 8080 with no explicit profile...
)
echo Frontend starting on port 3000... Close the newly opened windows to stop the app.
echo.
pause
endlocal