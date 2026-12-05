<#
  Aralytics environment check.

  Run it directly:
      powershell -NoProfile -ExecutionPolicy Bypass -File .\check-env.ps1

  Or double-click run-app.bat, which calls this script with the same policy bypass.
#>

param(
    [ValidateSet('docker', 'local')]
    [string]$Mode = 'local',
    [int]$BackendPort = 8080
)

$root = $PSScriptRoot

function Fail($message) {
    Write-Host ""
    Write-Host "  $message" -ForegroundColor Red
    Write-Host ""
    exit 1
}

Write-Host ""
Write-Host "Aralytics environment check ($Mode mode)" -ForegroundColor Cyan
Write-Host "------------------------------------------"

if ($Mode -eq 'docker') {
    $docker = Get-Command docker -ErrorAction SilentlyContinue
    if (-not $docker) {
        Fail "Docker is required for docker mode."
    }
    $null = & docker compose version 2>&1
    if ($LASTEXITCODE -ne 0) {
        Fail "Docker Compose is required for docker mode (docker compose version failed)."
    }
    Write-Host "[OK] Docker Compose available (PostgreSQL 16 + backend will run in containers)" -ForegroundColor Green
} else {
    # 1. Java 21+
    $java = Get-Command java -ErrorAction SilentlyContinue
    if (-not $java) {
        Fail "Java 21+ is required. Please install it."
    }
    $javaOutput = (& java -version 2>&1 | Out-String)
    if ($javaOutput -notmatch 'version "(\d+)(?:\.(\d+))?') {
        Fail "Java 21+ is required. Please install it."
    }
    $javaMajor = [int]$Matches[1]
    if ($javaMajor -eq 1 -and $Matches[2]) {
        $javaMajor = [int]$Matches[2]
    }
    if ($javaMajor -lt 21) {
        Fail "Java 21+ is required. Please install it."
    }
    Write-Host "[OK] Java $javaMajor" -ForegroundColor Green
    if ($javaMajor -ge 24) {
        Write-Host "[!] Java $javaMajor detected. Spring Boot 3.4 may need a JDK 17-21; set JAVA_HOME to one if startup fails." -ForegroundColor Yellow
    }
}

# 2. Node.js 20+
$node = Get-Command node -ErrorAction SilentlyContinue
if (-not $node) {
    Fail "Node.js 20+ is required. Please install it."
}
$nodeVersion = (& node -v 2>&1 | Out-String).Trim()
if ($nodeVersion -notmatch '^v?(\d+)') {
    Fail "Node.js 20+ is required. Could not parse version '$nodeVersion'."
}
$nodeMajor = [int]$Matches[1]
if ($nodeMajor -lt 20) {
    Fail "Node.js 20+ is required (found $nodeVersion). Please upgrade Node.js."
}
Write-Host "[OK] Node $nodeVersion" -ForegroundColor Green

# 3. Frontend dependencies
$frontend = Join-Path $root "frontend"
if (-not (Test-Path (Join-Path $frontend "node_modules"))) {
    Write-Host "[..] frontend/node_modules is missing, running npm install..." -ForegroundColor Yellow
    Push-Location $frontend
    try {
        & npm install
    } finally {
        Pop-Location
    }
    if ($LASTEXITCODE -ne 0) {
        Fail "npm install failed. Check the output above."
    }
    Write-Host "[OK] Frontend dependencies installed" -ForegroundColor Green
} else {
    Write-Host "[OK] Frontend dependencies present" -ForegroundColor Green
}

if ($Mode -eq 'local') {
    # 4. PostgreSQL on 5432
    $dbPort = 5432
    if (-not (Test-NetConnection -ComputerName localhost -Port $dbPort -InformationLevel Quiet -WarningAction SilentlyContinue)) {
        Fail "PostgreSQL is not reachable on port $dbPort. Start Docker Desktop or local PostgreSQL 16 and try again."
    }
    Write-Host "[OK] PostgreSQL reachable on port $dbPort" -ForegroundColor Green

    # 5. Backend port available
    if (Test-NetConnection -ComputerName localhost -Port $BackendPort -InformationLevel Quiet -WarningAction SilentlyContinue) {
        Fail "Port $BackendPort is already in use. Stop the existing process or run 'docker compose down' and try again."
    }
    Write-Host "[OK] Backend port $BackendPort is available" -ForegroundColor Green
}

Write-Host ""
Write-Host "Environment looks good." -ForegroundColor Green
exit 0
