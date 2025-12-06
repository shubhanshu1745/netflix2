# ========================================================================
#  Netflix Microservices - Stop All Services
# ========================================================================

Write-Host "`n=== STOPPING ALL DOCKER SERVICES ===`n" -ForegroundColor Yellow

# Check if Docker is running
$dockerRunning = docker info 2>$null
if (-not $dockerRunning) {
    Write-Host "Docker is not running!" -ForegroundColor Red
    exit 1
}

# Stop and remove containers
docker compose down

if ($LASTEXITCODE -eq 0) {
    Write-Host "`nAll services stopped successfully!`n" -ForegroundColor Green
} else {
    Write-Host "`nFailed to stop services!`n" -ForegroundColor Red
    exit 1
}

Write-Host "Run 'powershell -File run-only.ps1' to start services again" -ForegroundColor Cyan
