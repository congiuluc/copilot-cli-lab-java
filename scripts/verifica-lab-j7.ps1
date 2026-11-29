# Verifica il criterio di successo di un laboratorio del percorso B (Java 7 con RAD, caso Feedback distinta).
# Uso: ./scripts/verifica-lab-j7.ps1 0|3|6|tutti
#   0     prima build: attesi 2 test falliti (BUG-J7-01 e BUG-J7-02), controlla anche la cartella privata
#   3     dopo il Lab J7-3: nessun test fallito
#   6     dopo il Lab J7-6: anche i test di accettazione di FR-J7-01 (-Dj7lab6=true), nessun test fallito
#   tutti come 6, con l'output completo di Maven
# Compatibile con Windows PowerShell 5.1 e PowerShell 7.
param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('0', '3', '6', 'tutti')]
    [string]$Lab
)
$modulo = Join-Path (Split-Path -Parent $PSScriptRoot) 'java7-rad'
$pom = Join-Path $modulo 'pom.xml'
$report = Join-Path $modulo 'target/surefire-reports'

if (-not (Get-Command java -ErrorAction SilentlyContinue)) { Write-Host "Java non trovato nel PATH: installa un JDK 8, 11 o 17." -ForegroundColor Red; exit 1 }
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { Write-Host "Maven (mvn) non trovato nel PATH." -ForegroundColor Red; exit 1 }

# Il modulo si compila a livello Java 7: servono JDK 8, 11 o 17 (dal JDK 20 javac non supporta piu' la release 7).
$riga = (& java -version 2>&1 | Select-Object -First 1) -as [string]
if ($riga -match 'version "(\d+)(\.(\d+))?') {
    $major = [int]$Matches[1]
    if ($major -eq 1) { $major = [int]$Matches[3] }
    if ($major -ge 20) {
        Write-Host "JDK $major trovato: non compila per Java 7. Usa un JDK 8, 11 o 17 (es. winget install Microsoft.OpenJDK.17) e imposta JAVA_HOME." -ForegroundColor Red
        exit 1
    }
    Write-Host "JDK ${major}: ok per compilare a livello Java 7" -ForegroundColor DarkGray
}

function Get-Riepilogo {
    $file = @(Get-ChildItem -Path $report -Filter '*.txt' -ErrorAction SilentlyContinue)
    if ($file.Count -eq 0) {
        Write-Host "Nessun report dei test: la compilazione non e' riuscita (leggi gli errori sopra)." -ForegroundColor Red
        return $null
    }
    $eseguiti = 0; $falliti = 0; $saltati = 0
    $nomi = New-Object System.Collections.Generic.List[string]
    foreach ($f in $file) {
        foreach ($r in (Get-Content $f.FullName)) {
            if ($r -match '^Tests run: (\d+), Failures: (\d+), Errors: (\d+), Skipped: (\d+)') {
                $eseguiti += [int]$Matches[1]; $falliti += [int]$Matches[2] + [int]$Matches[3]; $saltati += [int]$Matches[4]
            } elseif ($r -match '^(\w+)\(([\w.]+)\).*<<< (FAILURE|ERROR)!') {
                $nomi.Add("  - $($Matches[2]).$($Matches[1])")
            }
        }
    }
    Write-Host ""
    Write-Host "Test eseguiti: $eseguiti, falliti: $falliti, saltati: $saltati"
    if ($falliti -gt 0) { Write-Host "Test falliti:"; $nomi | ForEach-Object { Write-Host $_ } }
    return $falliti
}

function Test-CartellaPrivata {
    $privato = if ($env:HB_PRIVATO) { $env:HB_PRIVATO } else { 'C:\progetti\hb-privato' }
    if ((Test-Path (Join-Path $privato 'AGENTS.md')) -and (Test-Path (Join-Path $privato 'docs'))) {
        Write-Host "Cartella privata: $privato (AGENTS.md e docs\ presenti)" -ForegroundColor Green
    } else {
        Write-Host "Cartella privata non trovata in ${privato}: creala con ./scripts/j7/prepara-cartella-privata.ps1 (Lab J7-0, passo 4)." -ForegroundColor Yellow
    }
}

if (Test-Path $report) { Remove-Item -Path $report -Recurse -Force }
switch ($Lab) {
    '0' {
        Write-Host "Lab J7-0: prima build. Sono attesi 2 test falliti (BUG-J7-01 e BUG-J7-02)." -ForegroundColor Cyan
        mvn -q -f $pom test
        $falliti = Get-Riepilogo
        if ($null -eq $falliti) { exit 1 }
        Test-CartellaPrivata
        if ($falliti -eq 2) { Write-Host "`nLab J7-0 OK: i 2 test falliti sono quelli di BUG-J7-01 e BUG-J7-02 (Lab J7-3)." -ForegroundColor Green; exit 0 }
        if ($falliti -eq 0) { Write-Host "`nNessun test fallito: i bug risultano gia' corretti." -ForegroundColor Yellow; exit 0 }
        Write-Host "`nLab J7-0: attesi 2 test falliti, trovati $falliti." -ForegroundColor Red
        exit 1
    }
    '3' {
        Write-Host "Lab J7-3: tutti i test devono passare (e nessuna API di Java 8)." -ForegroundColor Cyan
        mvn -q -f $pom test
    }
    '6' {
        Write-Host "Lab J7-6: test unitari e di accettazione FR-J7-01 (-Dj7lab6=true)." -ForegroundColor Cyan
        mvn -q -f $pom test "-Dj7lab6=true"
    }
    'tutti' {
        mvn -f $pom test "-Dj7lab6=true"
    }
}
$esito = $LASTEXITCODE
$null = Get-Riepilogo
if ($esito -eq 0) { Write-Host "`nLab J7-$Lab OK" -ForegroundColor Green } else { Write-Host "`nLab J7-${Lab}: build o test non superati (leggi sopra: test falliti, errori di compilazione o 'Undefined reference' di Animal Sniffer)" -ForegroundColor Red; exit 1 }
