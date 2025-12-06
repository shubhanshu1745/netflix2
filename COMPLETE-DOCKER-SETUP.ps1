#!/usr/bin/env pwsh
$ErrorActionPreference = "Stop"

Write-Host ""
Write-Host "================================================================" -ForegroundColor Cyan
Write-Host "        NETFLIX MICROSERVICES - COMPLETE DOCKER SETUP          " -ForegroundColor Cyan
Write-Host "================================================================" -ForegroundColor Cyan
Write-Host ""

# Detect docker compose command
$dockerComposeCmd = "docker-compose"
try {
    docker compose version > $null 2>&1
    $dockerComposeCmd = "docker compose"
} catch {}

# ============================================================
# STEP 1: CHECK PREREQUISITES
# ============================================================
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host "  STEP 1/8: Checking Prerequisites" -ForegroundColor Yellow
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host ""

# ---------- Java ----------
Write-Host "[1.1] Checking Java..." -ForegroundColor Gray
$javaCheck = Get-Command java -ErrorAction SilentlyContinue

if ($javaCheck) {
    try {
        $javaOutput = & java -version 2>&1
        $javaVersion = ($javaOutput | Select-String "version").ToString()
        Write-Host "OK Java installed: $javaVersion" -ForegroundColor Green
    } catch {
        Write-Host "ERROR Unable to read Java version! Install JDK 17+" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "ERROR Java not found! Please install JDK 17+" -ForegroundColor Red
    exit 1
}

# ---------- Maven ----------
Write-Host "[1.2] Checking Maven..." -ForegroundColor Gray
$mavenCheck = Get-Command mvn -ErrorAction SilentlyContinue

if ($mavenCheck) {
    try {
        $mvnOut = mvn -version 2>&1
        $mvnVersion = ($mvnOut | Select-String "Apache Maven").ToString()
        Write-Host "OK Maven installed: $mvnVersion" -ForegroundColor Green
    } catch {
        Write-Host "ERROR Cannot read Maven version! Install Maven 3.8+" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "ERROR Maven not found!" -ForegroundColor Red
    exit 1
}

# ---------- Node ----------
Write-Host "[1.3] Checking Node.js..." -ForegroundColor Gray
$nodeCheck = Get-Command node -ErrorAction SilentlyContinue

if ($nodeCheck) {
    try {
        $nodeVersion = node --version
        Write-Host "OK Node.js installed: $nodeVersion" -ForegroundColor Green
    } catch {
        Write-Host "ERROR Cannot read Node version! Install Node 18+" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "ERROR Node.js not found!" -ForegroundColor Red
    exit 1
}

# ---------- Docker ----------
Write-Host "[1.4] Checking Docker..." -ForegroundColor Gray
$dockerCheck = Get-Command docker -ErrorAction SilentlyContinue

if ($dockerCheck) {
    try {
        $dockerVersion = docker --version
        Write-Host "OK Docker installed: $dockerVersion" -ForegroundColor Green
    } catch {
        Write-Host "ERROR Unable to run Docker! Start Docker Desktop." -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "ERROR Docker not found! Install Docker Desktop" -ForegroundColor Red
    exit 1
}

# ---------- Docker Running ----------
Write-Host "[1.5] Checking Docker status..." -ForegroundColor Gray
try {
    docker ps > $null
    Write-Host "OK Docker is running" -ForegroundColor Green
} catch {
    Write-Host "ERROR Docker not running! Start Docker Desktop" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "OK All prerequisites met!" -ForegroundColor Green
Write-Host ""

# ============================================================
# STEP 2: CLEAN OLD BUILDS
# ============================================================
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host "  STEP 2/8: Cleaning Old Builds" -ForegroundColor Yellow
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host ""

Write-Host "Stopping old containers..." -ForegroundColor Gray
try {
    & $dockerComposeCmd down -v 2>&1 | Out-Null
    Write-Host "OK Old containers removed" -ForegroundColor Green
} catch {
    Write-Host "WARNING No previous containers found" -ForegroundColor Yellow
}

Write-Host ""

# ============================================================
# STEP 3: BUILD BACKEND SERVICES
# ============================================================
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host "  STEP 3/8: Building Backend Services" -ForegroundColor Yellow
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host ""

if (Test-Path "./build-only.ps1") {
    try {
        & ./build-only.ps1
        if ($LASTEXITCODE -ne 0) {
            throw "Backend build failed"
        }
    } catch {
        Write-Host "ERROR Backend build failed!" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "ERROR script build-only.ps1 not found!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "OK Backend built successfully!" -ForegroundColor Green
Write-Host ""

# ============================================================
# STEP 4: BUILD FRONTEND
# ============================================================
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host "  STEP 4/8: Building Frontend" -ForegroundColor Yellow
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host ""

if (Test-Path "./build-frontend.ps1") {
    try {
        & ./build-frontend.ps1
        if ($LASTEXITCODE -ne 0) {
            throw "Frontend build failed"
        }
    } catch {
        Write-Host "ERROR Frontend build failed!" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "ERROR script build-frontend.ps1 not found!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "OK Frontend built successfully!" -ForegroundColor Green
Write-Host ""

# ============================================================
# STEP 5: START DOCKER SERVICES
# ============================================================
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host "  STEP 5/8: Starting Docker Services" -ForegroundColor Yellow
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host ""

try {
    & $dockerComposeCmd up -d
} catch {
    Write-Host "ERROR Failed to start Docker services!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "OK Docker services started!" -ForegroundColor Green
Write-Host ""

# ============================================================
# STEP 6: WAIT FOR INITIALIZATION
# ============================================================
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host "  STEP 6/8: Waiting 60 Sec for Services" -ForegroundColor Yellow
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host ""

for ($i = 60; $i -gt 0; $i--) {
    Write-Host "`rTime remaining: $i sec..." -NoNewline -ForegroundColor Cyan
    Start-Sleep 1
}

Write-Host ""
Write-Host "OK Initialization completed!" -ForegroundColor Green
Write-Host ""

# ============================================================
# STEP 7: VERIFY DEPLOYMENT
# ============================================================
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host "  STEP 7/8: Verifying Deployment" -ForegroundColor Yellow
Write-Host "================================================================" -ForegroundColor Yellow
Write-Host ""

# Container count
try {
    $cnt = (docker ps --format "{{.Names}}" | Measure-Object).Count
    Write-Host "OK $cnt containers running" -ForegroundColor Green
} catch {
    Write-Host "WARNING Could not read container list" -ForegroundColor Yellow
}

# Eureka
try {
    $res = Invoke-WebRequest "http://localhost:8840/actuator/health" -TimeoutSec 5
    if ($res.StatusCode -eq 200) {
        Write-Host "OK Eureka running at http://localhost:8840" -ForegroundColor Green
    }
} catch {
    Write-Host "WARNING Eureka not responding yet" -ForegroundColor Yellow
}

# API Gateway
try {
    $res = Invoke-WebRequest "http://localhost:8222/actuator/health" -TimeoutSec 5
    if ($res.StatusCode -eq 200) {
        Write-Host "OK API Gateway running at http://localhost:8222" -ForegroundColor Green
    }
} catch {
    Write-Host "WARNING API Gateway not responding yet" -ForegroundColor Yellow
}

# Frontend
try {
    $res = Invoke-WebRequest "http://localhost" -TimeoutSec 5
    if ($res.StatusCode -eq 200) {
        Write-Host "OK Frontend running at http://localhost" -ForegroundColor Green
    }
} catch {
    Write-Host "WARNING Frontend not up yet" -ForegroundColor Yellow
}

# ============================================================
# STEP 8: SUMMARY
# ============================================================
Write-Host ""
Write-Host "================================================================" -ForegroundColor Green
Write-Host "              DEPLOYMENT COMPLETE!" -ForegroundColor Green
Write-Host "================================================================" -ForegroundColor Green
Write-Host ""

Write-Host "✔ Frontend:       http://localhost" -ForegroundColor Yellow
Write-Host "✔ API Gateway:    http://localhost:8222" -ForegroundColor Yellow
Write-Host "✔ Eureka:         http://localhost:8840" -ForegroundColor Yellow
Write-Host "✔ Grafana:        http://localhost:3000" -ForegroundColor Yellow
Write-Host "✔ Prometheus:     http://localhost:9090" -ForegroundColor Yellow
Write-Host "✔ Zipkin:         http://localhost:9411" -ForegroundColor Yellow
Write-Host "✔ Jaeger:         http://localhost:16686" -ForegroundColor Yellow

Write-Host ""
Write-Host "All services ready. Happy coding!" -ForegroundColor Green
Write-Host ""
