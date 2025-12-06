# ========================================================================
#  Netflix Microservices - View Logs (Stable for Windows Docker Desktop)
# ========================================================================

param(
    [string]$Service = "",
    [switch]$Follow = $false,
    [int]$Tail = 100
)

Write-Host "`n=== DOCKER LOGS ===`n" -ForegroundColor Cyan

# Check if Docker is running
try {
    $dockerCheck = docker info 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Docker is not running or not responding." -ForegroundColor Red
        Write-Host "Please start Docker Desktop and try again." -ForegroundColor Yellow
        exit 1
    }
} catch {
    Write-Host "ERROR: Docker is not available." -ForegroundColor Red
    exit 1
}

# ============================================================
# If a specific service is requested
# ============================================================
if ($Service -ne "") {

    Write-Host "Showing logs for service: $Service" -ForegroundColor Yellow

    # Use direct container name (matches docker-compose container_name)
    $container = $Service

    # Check if container exists
    $containerExists = docker ps -a --format "{{.Names}}" | Where-Object { $_ -eq $Service }
    
    if (-not $containerExists) {
        Write-Host "ERROR: No container found for '$Service'" -ForegroundColor Red
        Write-Host "Available containers:" -ForegroundColor Yellow
        docker ps -a --format "table {{.Names}}\t{{.Status}}" | Select-Object -First 20
        exit 1
    }

    if ($Follow) {
        docker logs -f --tail $Tail $container
    } else {
        docker logs --tail $Tail $container
    }

} else {
    # ============================================================
    # No service mentioned → Show ALL logs
    # ============================================================
    Write-Host "Showing logs for all services..." -ForegroundColor Yellow

    # List running containers first
    Write-Host "`nRunning containers:" -ForegroundColor DarkGray
    docker ps --format "table {{.Names}}\t{{.Status}}" | Select-Object -First 25
    Write-Host ""

    if ($Follow) {
        docker compose logs -f --tail $Tail
    } else {
        docker compose logs --tail $Tail
    }
}

# ============================================================
# Usage Examples
# ============================================================
Write-Host "`n=== USAGE EXAMPLES ===`n" -ForegroundColor Cyan
Write-Host "View all logs:              powershell -File logs.ps1" -ForegroundColor White
Write-Host "View specific service:      powershell -File logs.ps1 -Service api-gateway" -ForegroundColor White
Write-Host "Follow logs (live):         powershell -File logs.ps1 -Follow" -ForegroundColor White
Write-Host "Follow specific service:    powershell -File logs.ps1 -Service auth-service -Follow" -ForegroundColor White
Write-Host "Show last 50 lines:         powershell -File logs.ps1 -Tail 50" -ForegroundColor White
