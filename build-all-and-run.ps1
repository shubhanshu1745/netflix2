#!/usr/bin/env pwsh
# ============================================================
# BUILD ALL SERVICES AND RUN WITH DOCKER
# ============================================================
# This script builds all backend services, builds the frontend,
# and starts everything with Docker Compose
# ============================================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  NETFLIX MICROSERVICES - FULL BUILD" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$ErrorActionPreference = "Stop"

# Step 1: Build Backend Services
Write-Host "========================================" -ForegroundColor Yellow
Write-Host "STEP 1: Building Backend Services" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow
Write-Host ""

try {
    & .\build-only.ps1
    if ($LASTEXITCODE -ne 0) {
        throw "Backend build failed"
    }
} catch {
    Write-Host "✗ Backend build failed!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "✓ Backend services built successfully" -ForegroundColor Green
Write-Host ""

# Step 2: Build Frontend
Write-Host "========================================" -ForegroundColor Yellow
Write-Host "STEP 2: Building Frontend Application" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow
Write-Host ""

try {
    & .\build-frontend.ps1
    if ($LASTEXITCODE -ne 0) {
        throw "Frontend build failed"
    }
} catch {
    Write-Host "✗ Frontend build failed!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "✓ Frontend built successfully" -ForegroundColor Green
Write-Host ""

# Step 3: Stop existing containers
Write-Host "========================================" -ForegroundColor Yellow
Write-Host "STEP 3: Stopping Existing Containers" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow
Write-Host ""

try {
    docker-compose down
    Write-Host "✓ Existing containers stopped" -ForegroundColor Green
} catch {
    Write-Host "⚠ No existing containers to stop" -ForegroundColor Yellow
}

Write-Host ""

# Step 4: Start all services with Docker Compose
Write-Host "========================================" -ForegroundColor Yellow
Write-Host "STEP 4: Starting All Services" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow
Write-Host ""

try {
    docker-compose up -d
    if ($LASTEXITCODE -ne 0) {
        throw "Docker Compose failed to start"
    }
} catch {
    Write-Host "✗ Failed to start services!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "✓ All services started successfully" -ForegroundColor Green
Write-Host ""

# Step 5: Wait for services to be ready
Write-Host "========================================" -ForegroundColor Yellow
Write-Host "STEP 5: Waiting for Services to Start" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow
Write-Host ""
Write-Host "Waiting 60 seconds for services to initialize..." -ForegroundColor Gray

Start-Sleep -Seconds 60

Write-Host "✓ Services should now be ready" -ForegroundColor Green
Write-Host ""

# Display service status
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  SERVICE STATUS" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

try {
    docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
} catch {
    Write-Host "⚠ Could not retrieve container status" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  DEPLOYMENT COMPLETE!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Access Points:" -ForegroundColor Cyan
Write-Host "  • Frontend:           http://localhost" -ForegroundColor White
Write-Host "  • API Gateway:        http://localhost:8222" -ForegroundColor White
Write-Host "  • Eureka Dashboard:   http://localhost:8840" -ForegroundColor White
Write-Host "  • Grafana:            http://localhost:3000 (admin/admin123)" -ForegroundColor White
Write-Host "  • Prometheus:         http://localhost:9090" -ForegroundColor White
Write-Host "  • Zipkin:             http://localhost:9411" -ForegroundColor White
Write-Host "  • Jaeger:             http://localhost:16686" -ForegroundColor White
Write-Host ""
Write-Host "Useful Commands:" -ForegroundColor Cyan
Write-Host "  • View logs:          docker-compose logs -f [service-name]" -ForegroundColor White
Write-Host "  • Stop all:           docker-compose down" -ForegroundColor White
Write-Host "  • Restart service:    docker-compose restart [service-name]" -ForegroundColor White
Write-Host "  • Check status:       docker ps" -ForegroundColor White
Write-Host ""
