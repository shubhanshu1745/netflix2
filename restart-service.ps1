# ========================================================================
#  Netflix Microservices - Restart Specific Service
# ========================================================================

param(
    [Parameter(Mandatory=$true)]
    [string]$Service
)

Write-Host "`n=== RESTARTING SERVICE: $Service ===`n" -ForegroundColor Cyan

# Check if Docker is running
$dockerRunning = docker info 2>$null
if (-not $dockerRunning) {
    Write-Host "Docker is not running!" -ForegroundColor Red
    exit 1
}

# Restart the service
docker compose restart $Service

if ($LASTEXITCODE -eq 0) {
    Write-Host "`nService '$Service' restarted successfully!`n" -ForegroundColor Green
    Write-Host "Run 'powershell -File logs.ps1 -Service $Service -Follow' to view logs" -ForegroundColor Cyan
} else {
    Write-Host "`nFailed to restart service '$Service'!`n" -ForegroundColor Red
    Write-Host "Available services:" -ForegroundColor Yellow
    docker compose ps --services
    exit 1
}
