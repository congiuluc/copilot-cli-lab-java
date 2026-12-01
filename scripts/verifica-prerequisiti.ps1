# Verifica i prerequisiti dei laboratori (Windows, PowerShell 6+; consigliato PowerShell 7).
# Uso: ./scripts/verifica-prerequisiti.ps1
$script:tuttoOk = $true

function Test-Strumento {
    param([string]$Nome, [string]$Comando, [string[]]$Argomenti)
    if (-not (Get-Command $Comando -ErrorAction SilentlyContinue)) {
        Write-Host ("[MANCA] {0}: '{1}' non trovato nel PATH" -f $Nome, $Comando) -ForegroundColor Red
        $script:tuttoOk = $false
        return
    }
    $versione = & $Comando @Argomenti 2>&1 | Select-Object -First 1
    Write-Host ("[OK]    {0}: {1}" -f $Nome, $versione) -ForegroundColor Green
}

$ps = $PSVersionTable.PSVersion
if ($ps.Major -ge 7) {
    Write-Host "[OK]    PowerShell: $ps" -ForegroundColor Green
} elseif ($ps.Major -ge 6) {
    Write-Host "[OK]    PowerShell: $ps (consigliato PowerShell 7)" -ForegroundColor Yellow
} else {
    Write-Host "[ATTENZIONE] PowerShell ${ps}: per i lab usare PowerShell 7 (pwsh)" -ForegroundColor Yellow
}

Test-Strumento 'Git' 'git' @('--version')
Test-Strumento 'Java (runtime)' 'java' @('-version')
Test-Strumento 'Java (compilatore javac)' 'javac' @('-version')
Test-Strumento 'Maven' 'mvn' @('-v')
Test-Strumento 'GitHub Copilot CLI' 'copilot' @('version')

# Percorso C (React): Node 22 LTS o successivo. Facoltativo per i percorsi A e B.
if (Get-Command node -ErrorAction SilentlyContinue) {
    $nodeVer = (& node --version) -as [string]
    $nodeMajor = [int](($nodeVer -replace '^v', '').Split('.')[0])
    if ($nodeMajor -ge 22) {
        Write-Host "[OK]    Node.js (percorso C): $nodeVer, npm $(& npm --version)" -ForegroundColor Green
    } else {
        Write-Host "[ATTENZIONE] Node.js ${nodeVer}: il percorso C richiede Node 22 LTS o successivo" -ForegroundColor Yellow
    }
} else {
    Write-Host "[FACOLTATIVO] Node.js non trovato: serve solo per il percorso C (React), vedi labs/react/00-setup.md" -ForegroundColor Yellow
}

if (-not $env:JAVA_HOME) {
    Write-Host "[ATTENZIONE] JAVA_HOME non impostata (Maven la usa per trovare il JDK)" -ForegroundColor Yellow
}
if (Get-Command git -ErrorAction SilentlyContinue) {
    if (-not (git config user.name) -or -not (git config user.email)) {
        Write-Host "[ATTENZIONE] git user.name / user.email non configurati" -ForegroundColor Yellow
    }
}

if ($script:tuttoOk) {
    Write-Host "`nPrerequisiti OK. Prossimo passo: ./scripts/verifica-lab.ps1 0" -ForegroundColor Green
} else {
    Write-Host "`nMancano strumenti: vedi labs/00-setup.md" -ForegroundColor Red
    exit 1
}
