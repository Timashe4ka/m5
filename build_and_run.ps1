$ErrorActionPreference = "Stop"
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "  Compilation and Run: Custom Sorting System (Java 25)" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan

if (-not (Test-Path "target/classes")) {
    New-Item -ItemType Directory -Path "target/classes" -Force | Out-Null
}

$sources = Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
if ($sources.Length -eq 0) {
    Write-Host "[ERROR] No source files found!" -ForegroundColor Red
    exit 1
}

Write-Host "Compiling Java files..." -ForegroundColor Yellow
javac -encoding UTF-8 -d target/classes $sources

Write-Host "[SUCCESS] Compilation completed!" -ForegroundColor Green
Write-Host "Running application..." -ForegroundColor Cyan

java -cp target/classes "-Dfile.encoding=UTF-8" com.sorting.Main @args
