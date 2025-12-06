#!/usr/bin/env pwsh
# ============================================================
# Netflix Microservices - FULL CLEAN REBUILD FROM SCRATCH
# ============================================================
# This script:
# 1. Stops and removes ALL Docker containers
# 2. Removes ALL project Docker images
# 3. Removes Docker volumes and cleans system
# 4. Deletes ALL local JAR files (target folders)
# 5. Cleans frontend build artifacts
# 6. Rebuilds ALL Java services from scratch
# 7. Rebuilds frontend from scratch
# 8. Rebuilds Docker images and starts containers
# ============================================================

param(
    [switch]$SkipFrontend = $false,
    [switch]$SkipBackend = $false
)

$ErrorActionPreference = "Continue"

Write-Host ""
Write-Host "========================================================" -ForegroundColor Magenta
Write-Host "   NETFLIX MICROSERVICES - FULL CLEAN REBUILD" -ForegroundColor Magenta
Write-Host "========================================================" -ForegroundColor Magenta
Write-Host ""
Write-Host "This will DELETE everything and rebuild from scratch!" -ForegroundColor Red
Write-Host ""

# ============================================================
# STEP 1: Stop all Docker containers
# ============================================================
Write-Host "[1/9] Stopping all Docker containers..." -ForegroundColor Yellow
docker-compose down -v 2>$null
docker stop $(docker ps -aq) 2>$null
Write-Host "      Done!" -ForegroundColor Green

# ============================================================
# STEP 2: Remove all project Docker containers
# ============================================================
Write-Host ""
Write-Host "[2/9] Removing Docker containers..." -ForegroundColor Yellow
docker rm $(docker ps -aq) -f 2>$null
Write-Host "      Done!" -ForegroundColor Green

# ============================================================
# STEP 3: Remove all project Docker images
# ============================================================
Write-Host ""
Write-Host "[3/9] Removing Docker images..." -ForegroundColor Yellow

# Remove specific project images
$projectImages = @(
    "netu1-frontend",
    "netu1-api-gateway",
    "netu1-discovery-server",
    "netu1-auth-service",
    "netu1-user-service",
    "netu1-video-catalog-service",
    "netu1-streaming-service",
    "netu1-subscription-service",
    "netu1-notification-service",
    "netu1-search-service",
    "netu1-recommendation-service",
    "netu1-analytics-service",
    "netu1-video-processing-service",
    "netu1-ai-service",
    "netu1-admin-monitoring-service"
)

foreach ($img in $projectImages) {
    docker rmi $img -f 2>$null
}

# Also remove any images matching netu1* pattern
docker images --format "{{.Repository}}" | Where-Object { $_ -like "netu1*" } | ForEach-Object {
    docker rmi $_ -f 2>$null
}
Write-Host "      Done!" -ForegroundColor Green

# ============================================================
# STEP 4: Clean Docker system (volumes, networks, cache)
# ============================================================
Write-Host ""
Write-Host "[4/9] Cleaning Docker system (volumes, networks, cache)..." -ForegroundColor Yellow
docker volume prune -f 2>$null
docker network prune -f 2>$null
docker system prune -f 2>$null
Write-Host "      Done!" -ForegroundColor Green

# ============================================================
# STEP 5: Delete ALL local JAR files (target folders)
# ============================================================
Write-Host ""
Write-Host "[5/9] Deleting ALL local JAR files (target folders)..." -ForegroundColor Yellow

$services = @(
    "common-library",
    "discovery-server",
    "api-gateway",
    "auth-service",
    "user-service",
    "video-catalog-service",
    "streaming-service",
    "subscription-service",
    "notification-service",
    "search-service",
    "recommendation-service",
    "analytics-service",
    "video-processing-service",
    "ai-service",
    "admin-monitoring-service"
)

foreach ($service in $services) {
    $targetPath = Join-Path $service "target"
    if (Test-Path $targetPath) {
        Write-Host "      Removing: $targetPath" -ForegroundColor Gray
        Remove-Item -Recurse -Force $targetPath -ErrorAction SilentlyContinue
    }
}

# Also clean any other target folders recursively
Get-ChildItem -Path . -Recurse -Directory -Filter "target" -ErrorAction SilentlyContinue | ForEach-Object {
    Write-Host "      Removing: $($_.FullName)" -ForegroundColor Gray
    Remove-Item -Recurse -Force $_.FullName -ErrorAction SilentlyContinue
}
Write-Host "      Done!" -ForegroundColor Green

# ============================================================
# STEP 6: Clean frontend build artifacts
# ============================================================
Write-Host ""
Write-Host "[6/9] Cleaning frontend build artifacts..." -ForegroundColor Yellow
$frontendPaths = @(
    "netflix-frontend\dist",
    "netflix-frontend\.angular",
    "netflix-frontend\node_modules\.cache"
)

foreach ($path in $frontendPaths) {
    if (Test-Path $path) {
        Write-Host "      Removing: $path" -ForegroundColor Gray
        Remove-Item -Recurse -Force $path -ErrorAction SilentlyContinue
    }
}
Write-Host "      Done!" -ForegroundColor Green

# ============================================================
# STEP 7: Rebuild ALL Java services
# ============================================================
if (-not $SkipBackend) {
    Write-Host ""
    Write-Host "[7/9] Rebuilding ALL Java services (Maven clean install)..." -ForegroundColor Yellow
    Write-Host "      This may take several minutes..." -ForegroundColor Gray
    
    mvn clean package -DskipTests
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host ""
        Write-Host "ERROR: Maven build failed!" -ForegroundColor Red
        exit 1
    }
    Write-Host "      Done!" -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "[7/9] Skipping backend build (--SkipBackend flag)" -ForegroundColor DarkGray
}

# ============================================================
# STEP 8: Rebuild frontend
# ============================================================
if (-not $SkipFrontend) {
    Write-Host ""
    Write-Host "[8/9] Rebuilding frontend application..." -ForegroundColor Yellow
    Write-Host "      This may take a few minutes..." -ForegroundColor Gray
    
    Push-Location netflix-frontend
    
    # Install dependencies
    Write-Host "      Installing npm dependencies..." -ForegroundColor Gray
    npm ci
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host ""
        Write-Host "ERROR: npm install failed!" -ForegroundColor Red
        Pop-Location
        exit 1
    }
    
    # Build for production
    Write-Host "      Building Angular app for production..." -ForegroundColor Gray
    npm run build -- --configuration=production
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host ""
        Write-Host "ERROR: Frontend build failed!" -ForegroundColor Red
        Pop-Location
        exit 1
    }
    
    Pop-Location
    Write-Host "      Done!" -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "[8/9] Skipping frontend build (--SkipFrontend flag)" -ForegroundColor DarkGray
}

# ============================================================
# STEP 9: Build Docker images and start containers
# ============================================================
Write-Host ""
Write-Host "[9/9] Building Docker images and starting containers..." -ForegroundColor Yellow
Write-Host "      Building images (no cache)..." -ForegroundColor Gray

docker-compose build --no-cache

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERROR: Docker build failed!" -ForegroundColor Red
    exit 1
}

Write-Host "      Starting containers..." -ForegroundColor Gray
docker-compose up -d

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERROR: Docker Compose failed!" -ForegroundColor Red
    exit 1
}

Write-Host "      Done!" -ForegroundColor Green

# ============================================================
# Wait for services to start
# ============================================================
Write-Host ""
Write-Host "Waiting 60 seconds for services to initialize..." -ForegroundColor Yellow
Start-Sleep -Seconds 60

# ============================================================
# Show final status
# ============================================================
Write-Host ""
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "   CONTAINER STATUS" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host ""
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

Write-Host ""
Write-Host "========================================================" -ForegroundColor Green
Write-Host "   FULL CLEAN REBUILD COMPLETE!" -ForegroundColor Green
Write-Host "========================================================" -ForegroundColor Green
Write-Host ""
Write-Host "Access Points:" -ForegroundColor Cyan
Write-Host "  Frontend:         http://localhost" -ForegroundColor White
Write-Host "  API Gateway:      http://localhost:8222" -ForegroundColor White
Write-Host "  Eureka Dashboard: http://localhost:8840" -ForegroundColor White
Write-Host "  Grafana:          http://localhost:3000 (admin/admin123)" -ForegroundColor White
Write-Host "  Prometheus:       http://localhost:9090" -ForegroundColor White
Write-Host "  Zipkin:           http://localhost:9411" -ForegroundColor White
Write-Host ""
