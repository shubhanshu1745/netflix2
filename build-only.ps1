# ========================================================================
#  Netflix Microservices - Build All JARs Only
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
            $size = [math]::Round($jar.Length / 1MB, 2)
            Write-Host "SUCCESS: $serviceName -> $($jar.Name) ($size MB)" -ForegroundColor Green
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
} else {
    Write-Host "`nALL BUILDS COMPLETED SUCCESSFULLY!`n" -ForegroundColor Green
    Write-Host "Run 'powershell -File run-only.ps1' to start Docker services" -ForegroundColor Cyan
}
