# Verifica il criterio di successo di un laboratorio.
# Uso: ./scripts/verifica-lab.ps1 0|2|3|6|tutti
param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('0', '2', '3', '6', 'tutti')]
    [string]$Lab
)

switch ($Lab) {
    '0' {
        Write-Host "Lab 0: prima build. Sono attesi 5 test falliti (i bug del Lab 3)." -ForegroundColor Cyan
        if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
            Write-Host "Maven (mvn) non trovato nel PATH." -ForegroundColor Red
            exit 1
        }
        if (Test-Path 'target/surefire-reports') {
            Remove-Item -Path 'target/surefire-reports' -Recurse -Force
        }
        mvn -q clean test
        $esitoMaven = $LASTEXITCODE
        $report = @(Get-ChildItem -Path 'target/surefire-reports' -Filter '*.txt' -ErrorAction SilentlyContinue)
        if ($report.Count -eq 0) {
            Write-Host "Nessun report dei test: la build o la compilazione non e' riuscita." -ForegroundColor Red
            exit 1
        }
        $falliti = New-Object System.Collections.Generic.List[string]
        foreach ($file in $report) {
            foreach ($riga in (Get-Content $file.FullName)) {
                if ($riga -match '^(\w+)\(([\w.]+)\).*<<< (FAILURE|ERROR)!') {
                    $falliti.Add("$($Matches[2]).$($Matches[1])")
                }
            }
        }
        $attesi = @(
            'it.workshop.banca.servizi.BonificoServiceTest.accettaIbanOrdinanteFormattato',
            'it.workshop.banca.servizi.CalcolatoreCommissioniTest.istantaneoArrotondaAlCentesimo',
            'it.workshop.banca.servizi.CalcolatoreCommissioniTest.istantaneoArrotondaMetaCentesimoPerEccesso',
            'it.workshop.banca.servizi.CalcolatoreCommissioniTest.ordinarioGiovaniGratuitoEsattamenteAllaSoglia',
            'it.workshop.banca.servizi.IbanValidatorTest.accettaIbanConSpaziEMinuscole'
        )
        $ordinati = @($falliti | Sort-Object)
        $differenze = @(Compare-Object ($attesi | Sort-Object) $ordinati)
        if ($esitoMaven -eq 0 -and $falliti.Count -eq 0) {
            Write-Host "`nNessun test fallito: i bug risultano gia' corretti." -ForegroundColor Yellow
            exit 0
        }
        if ($esitoMaven -ne 0 -and $differenze.Count -eq 0) {
            Write-Host "`nOK: sono falliti solo i 5 test attesi dei bug BUG-101, BUG-102 e BUG-103." -ForegroundColor Green
            exit 0
        }
        Write-Host "`nEsito non atteso. Test falliti trovati:" -ForegroundColor Red
        $ordinati | ForEach-Object { Write-Host "  $_" -ForegroundColor Red }
        exit 1
    }
    '2' {
        Write-Host "Lab 2: test di accettazione FR-001" -ForegroundColor Cyan
        mvn -q test "-Dlab2=true" "-Dtest=EstrattoContoServiceTest"
    }
    '3' {
        Write-Host "Lab 3: tutti i test unitari devono passare" -ForegroundColor Cyan
        mvn -q test
    }
    '6' {
        Write-Host "Lab 6: test di accettazione FR-002" -ForegroundColor Cyan
        mvn -q test "-Dlab6=true" "-Dtest=EsportatoreCsvEstrattoTest"
    }
    'tutti' {
        Write-Host "Tutti i test, compresi quelli di accettazione dei lab 2 e 6" -ForegroundColor Cyan
        mvn test "-Dlab2=true" "-Dlab6=true"
    }
}
if ($LASTEXITCODE -eq 0) { Write-Host "`nLab $Lab OK" -ForegroundColor Green } else { Write-Host "`nLab ${Lab}: ci sono test che falliscono" -ForegroundColor Red; exit 1 }
