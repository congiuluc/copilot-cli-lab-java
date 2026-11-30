# Avvia GitHub Copilot CLI per il percorso B dalla ROOT del repository, con la cartella privata:
#  - COPILOT_CUSTOM_INSTRUCTIONS_DIRS=<cartella privata>  -> carica il suo AGENTS.md ("Nested AGENTS.md")
#  - --add-dir <cartella privata>                          -> Copilot puo' leggere e scrivere i documenti in docs\
# Partendo dalla root del repository git la CLI carica anche .github\ (istruzioni, hook, agenti, skill).
# Uso: ./scripts/j7/avvia-copilot-j7.ps1 [sola-lettura] [altre opzioni di copilot]
#      sola-lettura = solo gli strumenti view, grep e glob (Copilot non puo' modificare file ne' eseguire comandi)
# Cartella privata: $env:HB_PRIVATO oppure C:\progetti\hb-privato (crearla con ./scripts/j7/prepara-cartella-privata.ps1).
# Compatibile con Windows PowerShell 5.1 e PowerShell 7.
$radice = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$privato = if ($env:HB_PRIVATO) { $env:HB_PRIVATO } else { 'C:\progetti\hb-privato' }

if (-not (Test-Path (Join-Path $privato 'AGENTS.md'))) {
    Write-Host "Cartella privata non trovata ($privato\AGENTS.md)." -ForegroundColor Red
    Write-Host "Creala con ./scripts/j7/prepara-cartella-privata.ps1 oppure imposta `$env:HB_PRIVATO."
    exit 1
}
$privato = (Resolve-Path $privato).Path
$radice = [System.IO.Path]::GetFullPath($radice).TrimEnd([System.IO.Path]::DirectorySeparatorChar, [System.IO.Path]::AltDirectorySeparatorChar)
$privato = [System.IO.Path]::GetFullPath($privato).TrimEnd([System.IO.Path]::DirectorySeparatorChar, [System.IO.Path]::AltDirectorySeparatorChar)
if ($privato.Equals($radice, [System.StringComparison]::OrdinalIgnoreCase) -or
    $privato.StartsWith($radice + [System.IO.Path]::DirectorySeparatorChar, [System.StringComparison]::OrdinalIgnoreCase)) {
    Write-Host "La cartella privata $privato deve restare fuori dal repository: spostala fuori (es. C:\progetti\hb-privato)." -ForegroundColor Red
    exit 1
}
if (-not (Get-Command copilot -ErrorAction SilentlyContinue)) { Write-Host "Copilot CLI non trovata nel PATH (vedi Lab J7-0)." -ForegroundColor Red; exit 1 }

$opzioni = @('--add-dir', $privato)
$altri = @($args)
if ($altri.Count -gt 0 -and $altri[0] -eq 'sola-lettura') {
    $opzioni += '--available-tools=view,grep,glob'
    $altri = @($altri | Select-Object -Skip 1)
}

$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = $privato
Set-Location $radice
Write-Host "Copilot CLI nella root del repository: $radice"
Write-Host "Cartella privata (AGENTS.md e docs\): $privato"
& copilot @opzioni @altri
exit $LASTEXITCODE
