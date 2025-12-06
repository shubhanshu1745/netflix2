# ========================================================================
#  Netflix Microservices - Run Docker Stack Only
# ========================================================================

Write-Host "`n=== CHECKING DOCKER DESKTOP ===`n" -ForegroundColor Yellow

# Check if Docker is already running
$dockerRunning = docker info 2>$null
if (-not $dockerRunning) {
    Write-Host "Docker is not running. Starting Docker Desktop..." -ForegroundColor Yellow
    
    # Try common Docker Desktop paths
    $dockerPaths = @(
        "C:\Program Files\Docker\Docker\Docker Desktop.exe",
        "$env:ProgramFiles\Docker\Docker\Docker Desktop.exe",
        "${env:ProgramFiles(x86)}\Docker\Docker\Docker Desktop.exe"
    )
    
    $dockerPath = $dockerPaths | Where-Object { Test-Path $_ } | Select-Object -First 1
    
    if ($dockerPath) {
        Start-Process $dockerPath
        Write-Host "Waiting for Docker to be ready..." -ForegroundColor Yellow
        
        $timeout = 120
        $elapsed = 0
        while (-not (docker info 2>$null) -and $elapsed -lt $timeout) {
            Start-Sleep -Seconds 2
            $elapsed += 2
            Write-Host "." -NoNewline
        }
        Write-Host ""
        
        if ($elapsed -ge $timeout) {
            Write-Host "Docker failed to start within $timeout seconds!" -ForegroundColor Red
            exit 1
        }
    } else {
        Write-Host "Docker Desktop not found! Please install Docker Desktop." -ForegroundColor Red
        exit 1
    }
}

Write-Host "Docker is ready!" -ForegroundColor Green

# ========================================================================
#  RUN DOCKER COMPOSE
# ========================================================================

Write-Host "`n=== STARTING DOCKER COMPOSE STACK ===`n" -ForegroundColor Cyan

docker compose down
docker compose up -d --force-recreate

if ($LASTEXITCODE -eq 0) {
    Write-Host "`nALL SERVICES ARE UP & RUNNING!`n" -ForegroundColor Green
    Write-Host "Run 'powershell -File logs.ps1' to view logs" -ForegroundColor Cyan
    Write-Host "Run 'powershell -File health-check.ps1' to check service health" -ForegroundColor Cyan
    Write-Host "Run 'docker compose ps' to see running containers" -ForegroundColor Cyan
} else {
    Write-Host "`nDocker Compose failed to start!`n" -ForegroundColor Red
    exit 1
}
