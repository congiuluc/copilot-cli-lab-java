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
        mvn -q test
        if ($LASTEXITCODE -ne 0) { Write-Host "`nOK: i test falliti sono quelli dei bug BUG-101, BUG-102, BUG-103." -ForegroundColor Green; exit 0 }
        Write-Host "`nNessun test fallito: i bug risultano gia' corretti." -ForegroundColor Yellow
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
