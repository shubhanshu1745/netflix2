# ========================================================================
#  Netflix Microservices - Watch & Auto-Rebuild on Changes
# ========================================================================

param(
    [Parameter(Mandatory=$true)]
    [string]$Service
)

Write-Host "`n=== WATCHING SERVICE: $Service ===`n" -ForegroundColor Cyan

# Find the service directory
$serviceDir = Get-ChildItem -Directory | Where-Object { $_.Name -eq $Service } | Select-Object -First 1

if (-not $serviceDir) {
    Write-Host "Service directory '$Service' not found!" -ForegroundColor Red
    Write-Host "`nAvailable services:" -ForegroundColor Yellow
    Get-ChildItem -Directory | Where-Object { Test-Path "$($_.FullName)\pom.xml" } | ForEach-Object {
        Write-Host "  - $($_.Name)" -ForegroundColor White
    }
    exit 1
}

# Check if pom.xml exists
$pomPath = Join-Path $serviceDir.FullName "pom.xml"
if (-not (Test-Path $pomPath)) {
    Write-Host "No pom.xml found in '$Service'!" -ForegroundColor Red
    exit 1
}

$watchPath = Join-Path $serviceDir.FullName "src"
if (-not (Test-Path $watchPath)) {
    Write-Host "No src folder found in '$Service'!" -ForegroundColor Red
    exit 1
}

Write-Host "Watching for changes in: $watchPath" -ForegroundColor Yellow
Write-Host "Press Ctrl+C to stop watching`n" -ForegroundColor Gray

# Function to rebuild and restart
function Rebuild-Service {
    Write-Host "`n[$(Get-Date -Format 'HH:mm:ss')] Change detected! Rebuilding..." -ForegroundColor Yellow
    
    Push-Location $serviceDir.FullName
    mvn clean package -DskipTests -q
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "[$(Get-Date -Format 'HH:mm:ss')] Build successful" -ForegroundColor Green
        
        # Restart Docker container
        docker compose up -d --force-recreate --no-deps $Service 2>$null
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "[$(Get-Date -Format 'HH:mm:ss')] Service restarted" -ForegroundColor Green
        } else {
            Write-Host "[$(Get-Date -Format 'HH:mm:ss')] Failed to restart container" -ForegroundColor Red
        }
    } else {
        Write-Host "[$(Get-Date -Format 'HH:mm:ss')] Build failed" -ForegroundColor Red
    }
    
    Pop-Location
    Write-Host "`nWatching for changes..." -ForegroundColor Cyan
}

# Create file system watcher
$watcher = New-Object System.IO.FileSystemWatcher
$watcher.Path = $watchPath
$watcher.IncludeSubdirectories = $true
$watcher.EnableRaisingEvents = $true
$watcher.NotifyFilter = [System.IO.NotifyFilters]::LastWrite -bor [System.IO.NotifyFilters]::FileName

# Debounce mechanism
$lastRebuild = [DateTime]::MinValue
$debounceSeconds = 3

# Register event handlers
$action = {
    $global:lastChange = Get-Date
}

Register-ObjectEvent $watcher "Changed" -Action $action | Out-Null
Register-ObjectEvent $watcher "Created" -Action $action | Out-Null
Register-ObjectEvent $watcher "Deleted" -Action $action | Out-Null
Register-ObjectEvent $watcher "Renamed" -Action $action | Out-Null

Write-Host "Watcher started successfully!`n" -ForegroundColor Green

try {
    while ($true) {
        Start-Sleep -Seconds 1
        
        if ($global:lastChange -and ((Get-Date) - $global:lastChange).TotalSeconds -ge $debounceSeconds) {
            if ((Get-Date) - $lastRebuild).TotalSeconds -ge $debounceSeconds) {
                Rebuild-Service
                $lastRebuild = Get-Date
            }
            $global:lastChange = $null
        }
    }
}
finally {
    # Cleanup
    $watcher.EnableRaisingEvents = $false
    $watcher.Dispose()
    Get-EventSubscriber | Unregister-Event
    Write-Host "`nWatcher stopped" -ForegroundColor Yellow
}
