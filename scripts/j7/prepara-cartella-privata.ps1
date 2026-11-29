# Crea la cartella PRIVATA del percorso B (fuori dal repository) partendo dal modello lab-assets/java7/privato.
# Contiene AGENTS.md e docs\ (documenti di sviluppo): non deve MAI finire in un repository git.
# Non sovrascrive file gia' presenti.
# Uso: ./scripts/j7/prepara-cartella-privata.ps1 [cartella]   (default: $env:HB_PRIVATO oppure C:\progetti\hb-privato)
# Compatibile con Windows PowerShell 5.1 e PowerShell 7.
param([string]$Cartella = '')
$radice = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$modello = Join-Path $radice 'lab-assets/java7/privato'
if (-not $Cartella) { $Cartella = if ($env:HB_PRIVATO) { $env:HB_PRIVATO } else { 'C:\progetti\hb-privato' } }

# La cartella non deve stare dentro un repository git: si controlla la prima cartella esistente del percorso.
$controllo = $Cartella
while ($controllo -and -not (Test-Path $controllo -PathType Container)) { $controllo = Split-Path -Parent $controllo }
if ($controllo -and (Get-Command git -ErrorAction SilentlyContinue)) {
    $top = (& git -C $controllo rev-parse --show-toplevel 2>$null)
    if ($LASTEXITCODE -eq 0 -and $top) {
        Write-Host "La cartella $Cartella e' dentro un repository git ($top)." -ForegroundColor Red
        Write-Host "Scegli una cartella fuori da ogni repository, per esempio C:\progetti\hb-privato."
        exit 1
    }
}

New-Item -ItemType Directory -Force -Path (Join-Path $Cartella 'docs') | Out-Null
function Copia([string]$Origine, [string]$Destinazione) {
    if (Test-Path $Destinazione) {
        Write-Host "Gia' presente, non modificato: $Destinazione" -ForegroundColor Yellow
    } else {
        Copy-Item $Origine $Destinazione
        Write-Host "Creato: $Destinazione" -ForegroundColor Green
    }
}
Copia (Join-Path $modello 'AGENTS.md') (Join-Path $Cartella 'AGENTS.md')
Copia (Join-Path $modello 'docs/_TEMPLATE.md') (Join-Path $Cartella 'docs\_TEMPLATE.md')
Write-Host ""
Write-Host "Cartella privata pronta: $((Resolve-Path $Cartella).Path)"
if ($Cartella -ne 'C:\progetti\hb-privato') {
    Write-Host "Usi una cartella diversa da C:\progetti\hb-privato: imposta  `$env:HB_PRIVATO = '$Cartella'  prima degli script j7."
}
