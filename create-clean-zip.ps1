# Script to create a clean project zip without build artifacts and dependencies

$projectName = "netflix-microservices-clean"
$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$zipName = "$projectName-$timestamp.zip"

Write-Host "Creating clean project archive..." -ForegroundColor Green

# Create temporary directory for clean copy
$tempDir = "temp-clean-project"
if (Test-Path $tempDir) {
    Remove-Item -Recurse -Force $tempDir
}
New-Item -ItemType Directory -Path $tempDir | Out-Null

# Folders/files to exclude
$excludePatterns = @(
    "node_modules",
    "target",
    "dist",
    ".angular",
    "logs",
    "*.log",
    ".idea",
    ".vscode",
    "*.class",
    "*.jar",
    "*.war",
    ".jqwik-database",
    "package-lock.json",
    ".tsbuildinfo",
    "*.md",
    "temp-clean-project",
    "*.zip",
    "create-clean-zip.ps1"
)

Write-Host "Copying project files (excluding build artifacts and dependencies)..." -ForegroundColor Yellow

# Copy files with exclusions
$excludeString = $excludePatterns | ForEach-Object { "*$_*" }

Get-ChildItem -Path . -Recurse | Where-Object {
    $item = $_
    $shouldExclude = $false
    
    foreach ($pattern in $excludePatterns) {
        if ($item.FullName -like "*$pattern*") {
            $shouldExclude = $true
            break
        }
    }
    
    -not $shouldExclude
} | ForEach-Object {
    $relativePath = $_.FullName.Substring((Get-Location).Path.Length + 1)
    $targetPath = Join-Path $tempDir $relativePath
    
    if ($_.PSIsContainer) {
        if (-not (Test-Path $targetPath)) {
            New-Item -ItemType Directory -Path $targetPath -Force | Out-Null
        }
    } else {
        $targetDir = Split-Path $targetPath -Parent
        if (-not (Test-Path $targetDir)) {
            New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
        }
        Copy-Item $_.FullName -Destination $targetPath -Force
    }
}

Write-Host "Creating zip archive..." -ForegroundColor Yellow

# Create zip file
Compress-Archive -Path "$tempDir\*" -DestinationPath $zipName -Force

# Cleanup
Remove-Item -Recurse -Force $tempDir

$zipSize = (Get-Item $zipName).Length / 1MB
Write-Host "`nSuccess! Created: $zipName" -ForegroundColor Green
Write-Host "Size: $([math]::Round($zipSize, 2)) MB" -ForegroundColor Cyan
Write-Host "`nExcluded:" -ForegroundColor Yellow
$excludePatterns | ForEach-Object { Write-Host "  - $_" -ForegroundColor Gray }
