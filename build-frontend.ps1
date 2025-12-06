#!/usr/bin/env pwsh
# ============================================================
# BUILD ANGULAR FRONTEND FOR DOCKER
# ============================================================
# This script builds the Angular frontend application
# and prepares it for Docker deployment
# ============================================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  BUILDING ANGULAR FRONTEND FOR DOCKER" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$ErrorActionPreference = "Stop"

# Check if Node.js is installed
Write-Host "[1/4] Checking Node.js installation..." -ForegroundColor Yellow
try {
    $nodeVersion = node --version
    Write-Host "[OK] Node.js version: $nodeVersion" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Node.js is not installed!" -ForegroundColor Red
    Write-Host "Please install Node.js from https://nodejs.org/" -ForegroundColor Red
    exit 1
}

# Check if npm is installed
try {
    $npmVersion = npm --version
    Write-Host "[OK] npm version: $npmVersion" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] npm is not installed!" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Navigate to frontend directory
Write-Host "[2/4] Navigating to frontend directory..." -ForegroundColor Yellow
if (-not (Test-Path "netflix-frontend")) {
    Write-Host "[ERROR] Frontend directory not found!" -ForegroundColor Red
    exit 1
}

Set-Location netflix-frontend
Write-Host "[OK] Changed to netflix-frontend directory" -ForegroundColor Green
Write-Host ""

# Install dependencies
Write-Host "[3/4] Installing npm dependencies..." -ForegroundColor Yellow
Write-Host "This may take a few minutes..." -ForegroundColor Gray
try {
    npm ci
    Write-Host "[OK] Dependencies installed successfully" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Failed to install dependencies" -ForegroundColor Red
    Set-Location ..
    exit 1
}

Write-Host ""

# Build for production
Write-Host "[4/4] Building Angular application for production..." -ForegroundColor Yellow
Write-Host "This may take a few minutes..." -ForegroundColor Gray
try {
    npm run build -- --configuration=production
    Write-Host "[OK] Frontend built successfully" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Failed to build frontend" -ForegroundColor Red
    Set-Location ..
    exit 1
}

# Return to root directory
Set-Location ..

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  FRONTEND BUILD COMPLETED!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "The frontend is now ready for Docker deployment." -ForegroundColor Cyan
Write-Host "Run 'docker-compose up -d' to start all services." -ForegroundColor Cyan
Write-Host ""
