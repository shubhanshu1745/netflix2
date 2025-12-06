# ========================================================================
#  Netflix Microservices - Build All JARs + Run Docker Stack
# ========================================================================

Write-Host "`n=== CLEANING OLD BUILDS ===`n" -ForegroundColor Yellow

# Cleanup old target folders
Get-ChildItem -Directory -Recurse | Where-Object { $_.Name -eq "target" } | ForEach-Object {
    Remove-Item $_.FullName -Recurse -Force -ErrorAction SilentlyContinue
}

Write-Host "`n=== STARTING MAVEN BUILD FOR ALL SERVICES ===`n" -ForegroundColor Cyan

# Build from parent pom (builds all modules at once)
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "`nERROR: Build failed!" -ForegroundColor Red
    exit 1
}

Write-Host "`n=== VERIFYING BUILD OUTPUT ===`n" -ForegroundColor Yellow

# Find all service directories with pom.xml (exclude parent)
$services = Get-ChildItem -Directory | Where-Object { 
    (Test-Path "$($_.FullName)\pom.xml") -and ($_.Name -ne "target")
}

# Confirm each service produced a JAR
$buildFailed = $false
foreach ($service in $services) {
    $serviceName = $service.Name
    $target = "$($service.FullName)\target"
    
    if (Test-Path "$target") {
        $jars = Get-ChildItem "$target" -Filter "*.jar" | Where-Object { 
            $_.Name -notlike "*-sources.jar" -and 
            $_.Name -notlike "*-javadoc.jar" -and 
            $_.Name -notlike "*.jar.original"
        }
        if ($jars -and $jars.Count -gt 0) {
            $jar = $jars | Select-Object -First 1
            Write-Host "SUCCESS: $serviceName -> $($jar.Name)" -ForegroundColor Green
        } else {
            Write-Host "ERROR: No JAR found for $serviceName!" -ForegroundColor Red
            $buildFailed = $true
        }
    } else {
        Write-Host "ERROR: No target folder for $serviceName!" -ForegroundColor Red
        $buildFailed = $true
    }
}

if ($buildFailed) {
    Write-Host "`nBUILD VERIFICATION FAILED - Some JARs are missing!`n" -ForegroundColor Red
    exit 1
}

Write-Host "`n=== BUILD PROCESS COMPLETED ===`n" -ForegroundColor Cyan

# ========================================================================
#  START DOCKER DESKTOP (If Not Running)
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
} else {
    Write-Host "`nDocker Compose failed to start!`n" -ForegroundColor Red
    exit 1
}
