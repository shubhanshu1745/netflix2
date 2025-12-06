# ========================================================================
#  Netflix Microservices - Clean Everything
# ========================================================================

Write-Host "`n=== CLEANING ALL BUILD ARTIFACTS & DOCKER RESOURCES ===`n" -ForegroundColor Yellow

# Stop all containers first
Write-Host "Stopping Docker containers..." -ForegroundColor Cyan
docker compose down -v 2>$null

# Clean Maven build artifacts
Write-Host "`nCleaning Maven target folders..." -ForegroundColor Cyan
Get-ChildItem -Directory -Recurse | Where-Object { $_.Name -eq "target" } | ForEach-Object {
    Write-Host "  Removing: $($_.FullName)" -ForegroundColor Gray
    Remove-Item $_.FullName -Recurse -Force -ErrorAction SilentlyContinue
}

# Clean Docker resources (optional - uncomment if needed)
# Write-Host "`nCleaning Docker images..." -ForegroundColor Cyan
# docker system prune -af --volumes

Write-Host "`nCleanup completed!`n" -ForegroundColor Green
Write-Host "Run 'powershell -File build-and-run.ps1' to rebuild and start services" -ForegroundColor Cyan
