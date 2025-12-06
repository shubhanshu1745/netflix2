# ========================================================================
#  Netflix Microservices - Health Check
# ========================================================================

Write-Host "`n=== CHECKING DOCKER SERVICES HEALTH ===`n" -ForegroundColor Cyan

# Check if Docker is running
$dockerRunning = docker info 2>$null
if (-not $dockerRunning) {
    Write-Host "Docker is not running!" -ForegroundColor Red
    exit 1
}

# Get all running containers
$containers = docker compose ps --format json | ConvertFrom-Json

if ($containers.Count -eq 0) {
    Write-Host "No containers are running!" -ForegroundColor Red
    Write-Host "Run 'powershell -File run-only.ps1' to start services" -ForegroundColor Yellow
    exit 1
}

Write-Host "Container Status:" -ForegroundColor Yellow
Write-Host ("=" * 80) -ForegroundColor Gray

foreach ($container in $containers) {
    $name = $container.Service
    $state = $container.State
    $status = $container.Status
    
    $statusColor = switch ($state) {
        "running" { "Green" }
        "exited" { "Red" }
        "restarting" { "Yellow" }
        default { "Gray" }
    }
    
    $icon = switch ($state) {
        "running" { "[OK]" }
        "exited" { "[FAIL]" }
        "restarting" { "[RESTART]" }
        default { "[?]" }
    }
    
    Write-Host "$icon " -NoNewline -ForegroundColor $statusColor
    Write-Host "$name" -NoNewline -ForegroundColor White
    Write-Host " -> " -NoNewline -ForegroundColor Gray
    Write-Host "$state" -NoNewline -ForegroundColor $statusColor
    Write-Host " ($status)" -ForegroundColor Gray
}

Write-Host "`n" -NoNewline

# Count services by state
$running = ($containers | Where-Object { $_.State -eq "running" }).Count
$total = $containers.Count

if ($running -eq $total) {
    Write-Host "All $total services are running!" -ForegroundColor Green
} else {
    Write-Host "Only $running/$total services are running!" -ForegroundColor Yellow
}

Write-Host "`n=== QUICK ACTIONS ===`n" -ForegroundColor Cyan
Write-Host "View logs:           powershell -File logs.ps1" -ForegroundColor White
Write-Host "Restart services:    docker compose restart" -ForegroundColor White
Write-Host "Stop services:       docker compose down" -ForegroundColor White
Write-Host "View details:        docker compose ps" -ForegroundColor White
