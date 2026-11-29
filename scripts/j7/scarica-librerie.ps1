# Scarica con Maven i jar del progetto RAD hb-feedback-j7 in java7-rad/lib (classpath di .classpath).
# Uso: ./scripts/j7/scarica-librerie.ps1   (dalla root del repository; serve la rete verso Maven Central o il mirror)
# Compatibile con Windows PowerShell 5.1 e PowerShell 7.
$radice = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { Write-Host "Maven (mvn) non trovato nel PATH." -ForegroundColor Red; exit 1 }
Push-Location $radice
try {
    mvn -q -f java7-rad/pom.xml dependency:copy-dependencies "-DoutputDirectory=lib" "-DincludeScope=test"
    if ($LASTEXITCODE -ne 0) { Write-Host "Download non riuscito: controlla rete, proxy e settings.xml di Maven." -ForegroundColor Red; exit 1 }
    Write-Host "Jar copiati in java7-rad\lib:" -ForegroundColor Green
    Get-ChildItem java7-rad/lib -Filter *.jar | ForEach-Object { Write-Host "  $($_.Name)" }
    Write-Host "In RAD: tasto destro sul progetto hb-feedback-j7 > Refresh (F5)."
} finally {
    Pop-Location
}
