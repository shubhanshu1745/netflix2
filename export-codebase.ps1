# ============================================================
# CODEBASE EXPORT SCRIPT
# Exports all source code files into a single codebase.txt file
# ============================================================

$OutputFile = "codebase.txt"
$RootPath = Get-Location

# File extensions to include
$Extensions = @("*.xml", "*.yml", "*.yaml", "*.java", "*.sql", "*.html", "*.ts", "*.css", "*.json", "*.properties", "*.conf")

# Directories to exclude (build artifacts, dependencies, IDE files)
$ExcludeDirs = @(
    "target",
    "node_modules",
    "dist",
    ".angular",
    ".idea",
    ".kiro",
    ".git",
    "build",
    ".gradle",
    "bin",
    "out"
)

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   CODEBASE EXPORT TOOL" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Clear or create output file
if (Test-Path $OutputFile) {
    try {
        # Try to remove the file
        Remove-Item $OutputFile -Force -ErrorAction Stop
    } catch {
        Write-Host "ERROR: Cannot access '$OutputFile' - it may be open in another program." -ForegroundColor Red
        Write-Host "Please close the file and try again." -ForegroundColor Yellow
        Write-Host ""
        Write-Host "Tip: Close the file in your IDE/editor, then run this script again." -ForegroundColor Cyan
        exit 1
    }
}

# Verify we can write to the file
try {
    [System.IO.File]::OpenWrite($OutputFile).Close()
} catch {
    Write-Host "ERROR: Cannot write to '$OutputFile' - file is locked." -ForegroundColor Red
    Write-Host "Please close any programs that have this file open." -ForegroundColor Yellow
    exit 1
}

# Write header
$Header = @"
================================================================================
                         FULL CODEBASE EXPORT
================================================================================
Generated: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")
Project Root: $RootPath
Extensions: $($Extensions -join ", ")
================================================================================

"@
Add-Content -Path $OutputFile -Value $Header -Encoding UTF8

# Function to check if path should be excluded
function Should-Exclude {
    param([string]$Path)
    foreach ($dir in $ExcludeDirs) {
        if ($Path -match "[\\/]$dir[\\/]" -or $Path -match "[\\/]$dir$") {
            return $true
        }
    }
    return $false
}

# Generate directory tree structure
Write-Host "Generating directory structure..." -ForegroundColor Yellow

$TreeHeader = @"
================================================================================
                         DIRECTORY STRUCTURE
================================================================================

"@
Add-Content -Path $OutputFile -Value $TreeHeader -Encoding UTF8

# Get all directories excluding unwanted ones
$AllDirs = Get-ChildItem -Path $RootPath -Directory -Recurse -ErrorAction SilentlyContinue | 
    Where-Object { -not (Should-Exclude $_.FullName) } |
    Sort-Object FullName

# Build tree structure
$TreeContent = ".\`n"
foreach ($dir in $AllDirs) {
    $relativePath = $dir.FullName.Replace($RootPath.Path + "\", "").Replace($RootPath.Path, "")
    $depth = ($relativePath.Split("\")).Count
    $indent = ("|   " * ($depth - 1)) + "+-- "
    $TreeContent += "$indent$($dir.Name)/`n"
}
Add-Content -Path $OutputFile -Value $TreeContent -Encoding UTF8
Add-Content -Path $OutputFile -Value "`n" -Encoding UTF8

# Collect all matching files
Write-Host "Scanning for source files..." -ForegroundColor Yellow

$AllFiles = @()
foreach ($ext in $Extensions) {
    $files = Get-ChildItem -Path $RootPath -Filter $ext -Recurse -File -ErrorAction SilentlyContinue |
        Where-Object { 
            -not (Should-Exclude $_.FullName) -and
            $_.Name -notmatch "package-lock\.json"
        }
    $AllFiles += $files
}

# Sort files by path for organized output
$AllFiles = $AllFiles | Sort-Object FullName

$TotalFiles = $AllFiles.Count
Write-Host "Found $TotalFiles source files to export" -ForegroundColor Green
Write-Host ""

# File index section
$IndexHeader = @"
================================================================================
                         FILE INDEX ($TotalFiles files)
================================================================================

"@
Add-Content -Path $OutputFile -Value $IndexHeader -Encoding UTF8

$FileIndex = ""
$counter = 1
foreach ($file in $AllFiles) {
    $relativePath = $file.FullName.Replace($RootPath.Path + "\", "")
    $FileIndex += "[$counter] $relativePath`n"
    $counter++
}
Add-Content -Path $OutputFile -Value $FileIndex -Encoding UTF8
Add-Content -Path $OutputFile -Value "`n" -Encoding UTF8

# Export each file with content
$SourceHeader = @"
================================================================================
                         SOURCE CODE FILES
================================================================================

"@
Add-Content -Path $OutputFile -Value $SourceHeader -Encoding UTF8

$counter = 1
foreach ($file in $AllFiles) {
    $relativePath = $file.FullName.Replace($RootPath.Path + "\", "")
    $percentage = [math]::Round(($counter / $TotalFiles) * 100)
    
    Write-Host "`r[$percentage%] Exporting: $relativePath                    " -NoNewline -ForegroundColor Gray
    
    $FileSeparator = @"

################################################################################
# FILE: $relativePath
# SIZE: $($file.Length) bytes
################################################################################

"@
    Add-Content -Path $OutputFile -Value $FileSeparator -Encoding UTF8
    
    try {
        $content = Get-Content -Path $file.FullName -Raw -ErrorAction Stop
        if ($content) {
            Add-Content -Path $OutputFile -Value $content -Encoding UTF8
        } else {
            Add-Content -Path $OutputFile -Value "# [EMPTY FILE]" -Encoding UTF8
        }
    } catch {
        Add-Content -Path $OutputFile -Value "# [ERROR READING FILE: $($_.Exception.Message)]" -Encoding UTF8
    }
    
    $counter++
}

Write-Host ""
Write-Host ""

# Add footer
$Footer = @"

================================================================================
                         END OF CODEBASE EXPORT
================================================================================
Total Files Exported: $TotalFiles
Export Completed: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")
================================================================================
"@
Add-Content -Path $OutputFile -Value $Footer -Encoding UTF8

# Get file size
$OutputSize = (Get-Item $OutputFile).Length
$SizeMB = [math]::Round($OutputSize / 1MB, 2)
$SizeKB = [math]::Round($OutputSize / 1KB, 2)

Write-Host "============================================" -ForegroundColor Green
Write-Host "   EXPORT COMPLETE!" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "Output File: $OutputFile" -ForegroundColor White
Write-Host "Total Files: $TotalFiles" -ForegroundColor White
if ($SizeMB -ge 1) {
    Write-Host "File Size:   $SizeMB MB" -ForegroundColor White
} else {
    Write-Host "File Size:   $SizeKB KB" -ForegroundColor White
}
Write-Host ""
Write-Host "The codebase has been exported to: $RootPath\$OutputFile" -ForegroundColor Cyan
