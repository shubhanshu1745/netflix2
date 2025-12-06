# ========================================================================
#  Netflix Microservices - Check Prerequisites
# ========================================================================

Write-Host "`n=== CHECKING PREREQUISITES ===`n" -ForegroundColor Cyan

$allGood = $true

# Check Java
Write-Host "Checking Java..." -NoNewline
try {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    if ($javaVersion -match "version") {
        Write-Host " OK" -ForegroundColor Green
        Write-Host "  $javaVersion" -ForegroundColor Gray
    } else {
        Write-Host " FAILED" -ForegroundColor Red
        Write-Host "  Java not found or not working properly" -ForegroundColor Red
        $allGood = $false
    }
} catch {
    Write-Host " FAILED" -ForegroundColor Red
    Write-Host "  Java is not installed" -ForegroundColor Red
    Write-Host "  Download from: https://adoptium.net/" -ForegroundColor Yellow
    $allGood = $false
}

# Check Maven
Write-Host "`nChecking Maven..." -NoNewline
try {
    $mavenVersion = mvn --version 2>&1 | Select-Object -First 1
    if ($mavenVersion -match "Apache Maven") {
        Write-Host " OK" -ForegroundColor Green
        Write-Host "  $mavenVersion" -ForegroundColor Gray
    } else {
        Write-Host " FAILED" -ForegroundColor Red
        Write-Host "  Maven not found or not working properly" -ForegroundColor Red
        $allGood = $false
    }
} catch {
    Write-Host " FAILED" -ForegroundColor Red
    Write-Host "  Maven is not installed" -ForegroundColor Red
    Write-Host "  Download from: https://maven.apache.org/download.cgi" -ForegroundColor Yellow
    $allGood = $false
}

# Check Docker
Write-Host "`nChecking Docker..." -NoNewline
$dockerPaths = @(
    "C:\Program Files\Docker\Docker\Docker Desktop.exe",
    "$env:ProgramFiles\Docker\Docker\Docker Desktop.exe",
    "${env:ProgramFiles(x86)}\Docker\Docker\Docker Desktop.exe"
)

$dockerPath = $dockerPaths | Where-Object { Test-Path $_ } | Select-Object -First 1

if ($dockerPath) {
    Write-Host " OK" -ForegroundColor Green
    Write-Host "  Docker Desktop found at: $dockerPath" -ForegroundColor Gray
    
    # Check if Docker is running
    Write-Host "`nChecking Docker status..." -NoNewline
    $dockerRunning = docker info 2>$null
    if ($dockerRunning) {
        Write-Host " OK" -ForegroundColor Green
        Write-Host "  Docker is running" -ForegroundColor Gray
    } else {
        Write-Host " WARNING" -ForegroundColor Yellow
        Write-Host "  Docker Desktop is installed but not running" -ForegroundColor Yellow
        Write-Host "  The scripts will start it automatically" -ForegroundColor Gray
    }
} else {
    Write-Host " FAILED" -ForegroundColor Red
    Write-Host "  Docker Desktop is not installed" -ForegroundColor Red
    Write-Host "  Download from: https://www.docker.com/products/docker-desktop" -ForegroundColor Yellow
    $allGood = $false
}

# Check PowerShell version
Write-Host "`nChecking PowerShell..." -NoNewline
$psVersion = $PSVersionTable.PSVersion
if ($psVersion.Major -ge 5) {
    Write-Host " OK" -ForegroundColor Green
    Write-Host "  PowerShell $($psVersion.Major).$($psVersion.Minor)" -ForegroundColor Gray
} else {
    Write-Host " WARNING" -ForegroundColor Yellow
    Write-Host "  PowerShell version is old: $($psVersion.Major).$($psVersion.Minor)" -ForegroundColor Yellow
    Write-Host "  Consider upgrading to PowerShell 7+" -ForegroundColor Gray
}

# Check execution policy
Write-Host "`nChecking PowerShell Execution Policy..." -NoNewline
$executionPolicy = Get-ExecutionPolicy
if ($executionPolicy -eq "Restricted") {
    Write-Host " WARNING" -ForegroundColor Yellow
    Write-Host "  Execution policy is Restricted" -ForegroundColor Yellow
    Write-Host "  Run this command to enable scripts:" -ForegroundColor Yellow
    Write-Host "  Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser" -ForegroundColor Cyan
} else {
    Write-Host " OK" -ForegroundColor Green
    Write-Host "  Execution policy: $executionPolicy" -ForegroundColor Gray
}

# Check if docker-compose.yml exists
Write-Host "`nChecking docker-compose.yml..." -NoNewline
if (Test-Path "docker-compose.yml") {
    Write-Host " OK" -ForegroundColor Green
    Write-Host "  Found in current directory" -ForegroundColor Gray
} else {
    Write-Host " FAILED" -ForegroundColor Red
    Write-Host "  docker-compose.yml not found in current directory" -ForegroundColor Red
    Write-Host "  Make sure you are running this from the project root" -ForegroundColor Yellow
    $allGood = $false
}

# Check if pom.xml exists (parent)
Write-Host "`nChecking Maven project structure..." -NoNewline
if (Test-Path "pom.xml") {
    Write-Host " OK" -ForegroundColor Green
    Write-Host "  Parent pom.xml found" -ForegroundColor Gray
    
    # Count service directories
    $services = Get-ChildItem -Directory | Where-Object { Test-Path "$($_.FullName)\pom.xml" }
    Write-Host "  Found $($services.Count) microservices" -ForegroundColor Gray
} else {
    Write-Host " WARNING" -ForegroundColor Yellow
    Write-Host "  No parent pom.xml found (this is okay if services are independent)" -ForegroundColor Yellow
}

# Final summary
Write-Host "`n" -NoNewline
Write-Host ("=" * 60) -ForegroundColor Gray
if ($allGood) {
    Write-Host "`nALL PREREQUISITES MET!`n" -ForegroundColor Green
    Write-Host "You are ready to run:" -ForegroundColor Cyan
    Write-Host "  powershell -File build-and-run.ps1`n" -ForegroundColor White
} else {
    Write-Host "`nSOME PREREQUISITES ARE MISSING`n" -ForegroundColor Yellow
    Write-Host "Please install the missing components and try again.`n" -ForegroundColor Yellow
}

Write-Host ("=" * 60) -ForegroundColor Gray
Write-Host ""
