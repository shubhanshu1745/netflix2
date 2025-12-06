# ========================================================================
#  Netflix Microservices - Rebuild & Restart Specific Service
# ========================================================================

param(
    [Parameter(Mandatory=$true)]
    [string]$Service
)

Write-Host "`n=== REBUILDING SERVICE: $Service ===`n" -ForegroundColor Cyan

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

# Build the service
Write-Host "Building $Service..." -ForegroundColor Yellow
Push-Location $serviceDir.FullName
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "`nBuild failed for $Service!" -ForegroundColor Red
    Pop-Location
    exit 1
}
Pop-Location

# Verify JAR was created
$target = Join-Path $serviceDir.FullName "target"
$jar = Get-ChildItem "$target" -Filter "*.jar" -Exclude "*-sources.jar", "*-javadoc.jar" | Select-Object -First 1

if ($jar) {
    Write-Host "Build successful: $($jar.Name)" -ForegroundColor Green
} else {
    Write-Host "No JAR found after build!" -ForegroundColor Red
    exit 1
}

# Restart the Docker service
Write-Host "`nRestarting Docker container..." -ForegroundColor Yellow
docker compose up -d --force-recreate --no-deps $Service

if ($LASTEXITCODE -eq 0) {
    Write-Host "`nService '$Service' rebuilt and restarted successfully!`n" -ForegroundColor Green
    Write-Host "Run 'powershell -File logs.ps1 -Service $Service -Follow' to view logs" -ForegroundColor Cyan
} else {
    Write-Host "`nFailed to restart Docker container!`n" -ForegroundColor Red
    exit 1
}
