# ============================================================
# Netflix Microservices - Complete Docker Clean & Rebuild
# ============================================================
# This script:
# 1. Stops all containers
# 2. Removes containers, images, and volumes
# 3. Cleans all build artifacts (JARs, dist folders)
# 4. Rebuilds everything from scratch
# 5. Starts the full stack
# ============================================================

param(
    [switch]$SkipMaven = $false,
    [switch]$SkipFrontend = $false
)

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  NETFLIX MICROSERVICES CLEAN REBUILD" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Step 1: Stop all containers
Write-Host "[1/7] Stopping all containers..." -ForegroundColor Yellow
docker-compose down -v 2>$null
Write-Host "Done!" -ForegroundColor Green

# Step 2: Remove project images
Write-Host "`n[2/7] Removing Docker images..." -ForegroundColor Yellow
docker rmi netu1-frontend -f 2>$null
docker rmi $(docker images -q "netu1*") -f 2>$null
Write-Host "Done!" -ForegroundColor Green

# Step 3: Clean Docker system
Write-Host "`n[3/7] Cleaning Docker system..." -ForegroundColor Yellow
docker system prune -f 2>$null
Write-Host "Done!" -ForegroundColor Green

# Step 4: Clean Maven target folders
Write-Host "`n[4/7] Cleaning Maven target folders..." -ForegroundColor Yellow
Get-ChildItem -Path . -Recurse -Directory -Filter "target" -ErrorAction SilentlyContinue | 
    ForEach-Object { 
        Remove-Item -Recurse -Force $_.FullName -ErrorAction SilentlyContinue 
    }
Write-Host "Done!" -ForegroundColor Green

# Step 5: Clean frontend build artifacts
Write-Host "`n[5/7] Cleaning frontend build artifacts..." -ForegroundColor Yellow
Remove-Item -Recurse -Force .\netflix-frontend\dist -ErrorAction SilentlyContinue
Remove-Item -Recurse -Force .\netflix-frontend\.angular -ErrorAction SilentlyContinue
Remove-Item -Recurse -Force .\netflix-frontend\node_modules\.cache -ErrorAction SilentlyContinue
Write-Host "Done!" -ForegroundColor Green

# Step 6: Rebuild Java services
if (-not $SkipMaven) {
    Write-Host "`n[6/7] Building Java services (this may take a few minutes)..." -ForegroundColor Yellow
    mvn clean package -DskipTests -q
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Maven build failed!" -ForegroundColor Red
        exit 1
    }
    Write-Host "Done!" -ForegroundColor Green
} else {
    Write-Host "`n[6/7] Skipping Maven build..." -ForegroundColor DarkGray
}

# Step 7: Build and start Docker containers
Write-Host "`n[7/7] Building and starting Docker containers..." -ForegroundColor Yellow
docker-compose build --no-cache
docker-compose up -d

# Wait for services to start
Write-Host "`nWaiting for services to start (60 seconds)..." -ForegroundColor Yellow
Start-Sleep -Seconds 60

# Show status
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  CONTAINER STATUS" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

Write-Host "`n========================================" -ForegroundColor Green
Write-Host "  BUILD COMPLETE!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host "`nAccess points:" -ForegroundColor White
Write-Host "  Frontend:    http://localhost" -ForegroundColor Cyan
Write-Host "  API Gateway: http://localhost:8222" -ForegroundColor Cyan
Write-Host "  Eureka:      http://localhost:8840" -ForegroundColor Cyan
Write-Host "  Grafana:     http://localhost:3000" -ForegroundColor Cyan
Write-Host ""
