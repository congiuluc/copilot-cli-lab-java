# Apre una finestra di terminale con GitHub Copilot CLI nella root del repository che contiene il progetto,
# usando scripts/j7/avvia-copilot-j7.ps1: cosi' Copilot carica le istruzioni del repository (.github/)
# e l'AGENTS.md della cartella privata (C:\progetti\hb-privato o variabile HB_PRIVATO).
# Lanciato da RAD: Run > External Tools > "Copilot CLI - terminale nel repository".
# Compatibile con Windows PowerShell 5.1 e PowerShell 7.
param(
    [Parameter(Mandatory = $true)][string]$Cartella
)
$ErrorActionPreference = 'Continue'
if (-not (Test-Path $Cartella)) { Write-Host "Cartella non trovata: $Cartella"; exit 1 }
if (-not (Get-Command copilot -ErrorAction SilentlyContinue)) {
    Write-Host "Copilot CLI non trovata nel PATH. Installazione: winget install GitHub.Copilot (poi riavvia RAD)."
    exit 1
}
$radice = Split-Path -Parent $Cartella
if (Get-Command git -ErrorAction SilentlyContinue) {
    $top = (& git -C $Cartella rev-parse --show-toplevel 2>$null)
    if ($LASTEXITCODE -eq 0 -and $top) { $radice = ($top -replace '/', '\') }
}
$avvio = Join-Path $radice 'scripts\j7\avvia-copilot-j7.ps1'
if (-not (Test-Path $avvio)) { Write-Host "Script non trovato: $avvio"; exit 1 }
$shell = if (Get-Command pwsh -ErrorAction SilentlyContinue) { 'pwsh' } else { 'powershell' }
$argomenti = @('-NoExit', '-ExecutionPolicy', 'Bypass', '-File', "`"$avvio`"")
if (Get-Command wt -ErrorAction SilentlyContinue) {
    # Windows Terminal: nuova finestra nella root del repository
    Start-Process wt -ArgumentList (@('-d', "`"$radice`"", $shell) + $argomenti)
} else {
    Start-Process $shell -WorkingDirectory $radice -ArgumentList $argomenti
}
Write-Host "Copilot CLI avviata in una nuova finestra nella cartella $radice"
