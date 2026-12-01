# Verifica il criterio di successo di un laboratorio del percorso C (React, Banca Demo Web).
# Uso: ./scripts/verifica-lab-react.ps1 0|2|3|6|tutti
#   0     prima esecuzione: attesi 3 test falliti (BUG-R-01, BUG-R-02, BUG-R-03)
#   2     dopo il Lab R-2: i 9 test di accettazione di FR-R-01 (LAB_R2=true) eseguiti e verdi
#   3     dopo il Lab R-3: nessun test fallito e lint pulito
#   6     dopo il Lab R-6: i 7 test di FR-R-02 (LAB_R6=true), nessun test fallito, lint e build
#   tutti LAB_R2 e LAB_R6 insieme, lint e build (branch soluzioni)
# Compatibile con Windows PowerShell 5.1 e PowerShell 7.
param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('0', '2', '3', '6', 'tutti')]
    [string]$Lab
)
$radice = Split-Path -Parent $PSScriptRoot
$progetto = Join-Path $radice 'react-web'
$risultati = Join-Path ([System.IO.Path]::GetTempPath()) 'verifica-lab-react.json'

if (-not (Get-Command node -ErrorAction SilentlyContinue)) { Write-Host "Node.js non trovato nel PATH: installa Node 22 LTS o successivo." -ForegroundColor Red; exit 1 }
if (-not (Get-Command npm -ErrorAction SilentlyContinue)) { Write-Host "npm non trovato nel PATH." -ForegroundColor Red; exit 1 }
$major = [int](((& node --version) -replace '^v', '').Split('.')[0])
if ($major -lt 22) { Write-Host "Node $major trovato: serve Node 22 LTS o successivo." -ForegroundColor Red; exit 1 }
if (-not (Test-Path (Join-Path $progetto 'node_modules'))) {
    Write-Host "Dipendenze mancanti: esegui npm ci --prefix react-web (Lab R-0)." -ForegroundColor Red; exit 1
}

function Invoke-Test([string[]]$Variabili, [string]$Filtro) {
    foreach ($v in $Variabili) { Set-Item -Path "Env:$v" -Value 'true' }
    if (Test-Path $risultati) { Remove-Item $risultati -Force }
    $argomenti = @('--prefix', $progetto, 'test', '--')
    if ($Filtro) { $argomenti += $Filtro }
    $argomenti += @('--reporter=default', '--reporter=json', "--outputFile.json=$risultati")
    try { & npm @argomenti } finally { foreach ($v in $Variabili) { Remove-Item -Path "Env:$v" -ErrorAction SilentlyContinue } }
    if (-not (Test-Path $risultati)) { Write-Host "Nessun risultato dei test: leggi gli errori sopra." -ForegroundColor Red; return $null }
    $json = Get-Content $risultati -Raw | ConvertFrom-Json
    $esito = [pscustomobject]@{ Passati = [int]$json.numPassedTests; Falliti = [int]$json.numFailedTests; Saltati = [int]$json.numPendingTests + [int]$json.numTodoTests }
    Write-Host ""
    Write-Host "Test superati: $($esito.Passati), falliti: $($esito.Falliti), saltati: $($esito.Saltati)"
    if ($esito.Falliti -gt 0) {
        Write-Host "Test falliti:"
        foreach ($f in $json.testResults) { foreach ($a in $f.assertionResults) { if ($a.status -eq 'failed') { Write-Host "  - $($a.fullName)" } } }
    }
    return $esito
}

function Invoke-Npm([string]$Script) {
    Write-Host "`nnpm run $Script" -ForegroundColor Cyan
    & npm --prefix $progetto run $Script
    return ($LASTEXITCODE -eq 0)
}

$ok = $true
switch ($Lab) {
    '0' {
        Write-Host "Lab R-0: prima esecuzione. Sono attesi 3 test falliti (BUG-R-01, BUG-R-02, BUG-R-03)." -ForegroundColor Cyan
        $e = Invoke-Test @() ''
        if ($null -eq $e) { exit 1 }
        if ($e.Falliti -eq 3) { Write-Host "`nLab R-0 OK: i 3 test falliti sono quelli dei bug del Lab R-3." -ForegroundColor Green; exit 0 }
        if ($e.Falliti -eq 0) { Write-Host "`nNessun test fallito: i bug risultano gia' corretti." -ForegroundColor Yellow; exit 0 }
        Write-Host "`nLab R-0: attesi 3 test falliti, trovati $($e.Falliti)." -ForegroundColor Red
        exit 1
    }
    '2' {
        Write-Host "Lab R-2: test di accettazione FR-R-01 (LAB_R2=true)." -ForegroundColor Cyan
        $e = Invoke-Test @('LAB_R2') 'FR-R-01'
        $ok = ($null -ne $e) -and $e.Falliti -eq 0 -and $e.Saltati -eq 0 -and $e.Passati -ge 9
    }
    '3' {
        Write-Host "Lab R-3: nessun test fallito e lint pulito." -ForegroundColor Cyan
        $e = Invoke-Test @() ''
        $ok = ($null -ne $e) -and $e.Falliti -eq 0
        $ok = (Invoke-Npm 'lint') -and $ok
    }
    '6' {
        Write-Host "Lab R-6: test di accettazione FR-R-02 (LAB_R6=true), suite completa, lint e build." -ForegroundColor Cyan
        $e = Invoke-Test @('LAB_R6') 'FR-R-02'
        $ok = ($null -ne $e) -and $e.Falliti -eq 0 -and $e.Saltati -eq 0 -and $e.Passati -ge 7
        $e = Invoke-Test @() ''
        $ok = ($null -ne $e) -and $e.Falliti -eq 0 -and $ok
        $ok = (Invoke-Npm 'lint') -and $ok
        $ok = (Invoke-Npm 'build') -and $ok
    }
    'tutti' {
        Write-Host "Tutti i test (LAB_R2 e LAB_R6), lint e build." -ForegroundColor Cyan
        $e = Invoke-Test @('LAB_R2', 'LAB_R6') ''
        $ok = ($null -ne $e) -and $e.Falliti -eq 0
        $ok = (Invoke-Npm 'lint') -and $ok
        $ok = (Invoke-Npm 'build') -and $ok
    }
}
if (Test-Path $risultati) { Remove-Item $risultati -Force }
if ($ok) { Write-Host "`nLab R-$Lab OK" -ForegroundColor Green } else { Write-Host "`nLab R-${Lab}: verifica non superata (leggi sopra: test falliti o saltati, lint o build)." -ForegroundColor Red; exit 1 }
