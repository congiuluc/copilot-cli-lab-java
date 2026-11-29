# Hook preToolUse di GitHub Copilot CLI (PowerShell) per il percorso B: i file PRIVATI non finiscono in un commit.
# File privati: AGENTS.md (in qualunque cartella), _TEMPLATE.md e i documenti di sviluppo docs/AAAAMMGG_*.md.
# Il loro posto e' la cartella privata FUORI dal repository (Lab J7-0); questo hook e' la rete di sicurezza.
#
# Regole (si applicano solo ai comandi git add / git stage / git commit):
#   1. git add che nomina un file privato                                   -> negato
#   2. aggiunta in blocco (git add -A | --all | . | * | :/ | docs, git commit -a)
#      mentre nel repository ci sono file privati nuovi o modificati          -> negato
#   3. git commit con un file privato gia' nell'area di staging              -> negato
#
# Termina SEMPRE con exit 0 e stampa al massimo UN oggetto JSON: per preToolUse un errore o un codice
# di uscita diverso da 0 negherebbe ogni comando (fail-closed).
$ErrorActionPreference = 'SilentlyContinue'
$raw = [Console]::In.ReadToEnd()

# Testo del comando: toolArgs.command se si riesce a leggerlo, altrimenti tutta la richiesta.
$testo = $raw
try {
    $evento = $raw | ConvertFrom-Json
    $argomenti = $evento.toolArgs
    if ($argomenti -is [string]) { try { $argomenti = $argomenti | ConvertFrom-Json } catch { $argomenti = $null } }
    if ($argomenti -and $argomenti.command) { $testo = [string]$argomenti.command }
} catch { $testo = $raw }
$testo = $testo -replace '\\', '/'

function Nega([string]$Motivo) {
    @{ permissionDecision = 'deny'; permissionDecisionReason = $Motivo } | ConvertTo-Json -Compress
    exit 0
}

$gitCmd = 'git\s+(-C\s+\S+\s+)?'
if ($testo -notmatch ($gitCmd + '(add|stage|commit)(\s|["&;|]|$)')) { exit 0 }

$privatiTesto = '(^|[^A-Za-z0-9_.-])AGENTS\.md|_TEMPLATE\.md|docs/+\d{8}_[^"\s]*\.md'
$privatiGit = '(^|[ /"])AGENTS\.md"?$|_TEMPLATE\.md"?$|(^|[ /"])docs/\d{8}_[^/]*\.md"?$'
$haGit = [bool](Get-Command git -ErrorAction SilentlyContinue)

function Test-FilePrivatiNelRepository {
    if (-not $haGit) { return $false }
    $stato = @(& git status --porcelain --untracked-files=all 2>$null)
    return [bool]($stato | Where-Object { $_ -match $privatiGit })
}

# Regola 1: git add / git stage che nomina un file privato
if (($testo -match ($gitCmd + '(add|stage)\s')) -and ($testo -match $privatiTesto)) {
    Nega "I file privati (AGENTS.md, _TEMPLATE.md, docs/AAAAMMGG_*.md) non vanno in git: restano nella cartella privata fuori dal repository. Aggiungi per nome solo i file del lavoro."
}

# Regola 2: aggiunta in blocco con file privati presenti nel repository
$bloccoAdd = $gitCmd + '(add|stage)\s+([^"]*\s)?(-A|--all|\.|\*|:/|docs/?)(\s|["&;|)]|$)'
$bloccoCommit = $gitCmd + 'commit\s+([^"]*\s)?(--all|-[A-Za-z]*a[A-Za-z]*)(\s|["&;|)]|$)'
if ((($testo -match $bloccoAdd) -or ($testo -match $bloccoCommit)) -and (Test-FilePrivatiNelRepository)) {
    Nega "Nel repository ci sono file privati (AGENTS.md, _TEMPLATE.md o docs/AAAAMMGG_*.md): niente git add -A, git add . o git commit -a. Sposta i file privati nella cartella privata e aggiungi i file del lavoro per nome."
}

# Regola 3: commit con un file privato gia' in staging
$commit = $gitCmd + 'commit(\s|["&;|]|$)'
if (($testo -match $commit) -and $haGit) {
    $staging = @(& git diff --cached --name-only 2>$null)
    if ($staging | Where-Object { $_ -match $privatiGit }) {
        Nega "Nell'area di staging c'e' un file privato (AGENTS.md, _TEMPLATE.md o docs/AAAAMMGG_*.md): toglilo con git restore --staged <file> prima del commit."
    }
}
exit 0
