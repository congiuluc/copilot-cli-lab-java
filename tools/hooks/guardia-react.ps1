# Hook preToolUse di GitHub Copilot CLI (PowerShell, Windows) per il percorso C.
# 1. Nega le modifiche ai sorgenti di react-web (react-web/**/*.{ts,tsx,js,jsx} e react-web/.env*) che introducono
#    pattern pericolosi: dangerouslySetInnerHTML, innerHTML/outerHTML, eval, new Function, segreti in variabili VITE_*.
# 2. Nega i comandi della shell che pubblicano pacchetti (npm publish) o installano dipendenze nuove
#    (npm install <pacchetto>, yarn add, pnpm add); npm install e npm ci senza pacchetti sono permessi.
# Controlla solo il testo NUOVO (non old_str e non le righe tolte da una patch).
# Termina SEMPRE con exit 0: per preToolUse un errore dell'hook nega ogni modifica (fail-closed).
$ErrorActionPreference = 'SilentlyContinue'
$raw = [Console]::In.ReadToEnd()
try { $evento = $raw | ConvertFrom-Json } catch { exit 0 }
if ($null -eq $evento) { exit 0 }
$argomenti = $evento.toolArgs
if ($argomenti -is [string]) {
    $testoArgomenti = $argomenti
    try { $argomenti = $argomenti | ConvertFrom-Json } catch { $argomenti = $testoArgomenti }
}

function Nega([string]$motivo) {
    @{ permissionDecision = 'deny'; permissionDecisionReason = $motivo } | ConvertTo-Json -Compress
    exit 0
}

# --- Comandi della shell ---
$strumento = "$($evento.toolName)".ToLowerInvariant()
if ($strumento -in @('bash', 'powershell', 'shell')) {
    $comando = if ($argomenti -is [string]) { $argomenti } else { "$($argomenti.command)" }
    $opzioniConValore = @('--prefix', '-C', '--workspace', '-w', '--dir')
    foreach ($segmento in ($comando -split '&&|\|\||[;|\n]')) {
        $parole = @($segmento -split '\s+' | Where-Object { $_ })
        for ($i = 0; $i -lt $parole.Count; $i++) {
            $gestore = $parole[$i].ToLowerInvariant()
            if ($gestore -notin @('npm', 'npm.cmd', 'yarn', 'pnpm')) { continue }
            $resto = @($parole | Select-Object -Skip ($i + 1))
            while ($resto.Count -ge 2 -and $resto[0] -in $opzioniConValore) { $resto = @($resto | Select-Object -Skip 2) }
            while ($resto.Count -gt 0 -and $resto[0].StartsWith('-')) { $resto = @($resto | Select-Object -Skip 1) }
            if ($resto.Count -eq 0) { continue }
            $azione = $resto[0].ToLowerInvariant()
            if ($gestore.StartsWith('npm') -and $azione -eq 'publish') {
                Nega 'Nel workshop non si pubblicano pacchetti npm. Se serve una release, chiedi allo sviluppatore.'
            }
            if ($azione -in @('install', 'i', 'in', 'add', 'isntall')) {
                $salta = $false
                foreach ($argomento in ($resto | Select-Object -Skip 1)) {
                    if ($salta) { $salta = $false; continue }
                    if ($argomento.StartsWith('-')) { $salta = $argomento -in $opzioniConValore; continue }
                    Nega ("Nel progetto react-web non si aggiungono dipendenze senza approvazione del team ($argomento). " +
                          'Proponi la dipendenza nella risposta e risolvi con il codice e le librerie già presenti; ' +
                          'npm install e npm ci senza nomi di pacchetti sono permessi.')
                }
            }
        }
    }
    exit 0
}

# --- Modifiche ai file ---
$modulo = '(^|[\\/])react-web[\\/](?!node_modules[\\/])(.+\.(ts|tsx|js|jsx|mjs|cjs)|\.env[^\\/]*)$'
$script:percorso = $null
$script:patch = $null
$script:nuovi = New-Object System.Collections.Generic.List[string]

function Visita($valore, [string]$nome) {
    if ($null -eq $valore) { return }
    if ($valore -is [string]) {
        if ($valore -match '\*\*\* (Begin Patch|Update File:|Add File:)') { $script:patch = $valore; return }
        if ($nome -match '^(path|file_?path|filename|file|target_?file)$') { $script:percorso = $valore; return }
        if ($nome -notmatch '^old') { $script:nuovi.Add($valore) }
        return
    }
    if ($valore -is [System.ValueType]) { return }
    if ($valore -is [System.Collections.IEnumerable]) { foreach ($elemento in $valore) { Visita $elemento $nome }; return }
    foreach ($proprieta in $valore.PSObject.Properties) { Visita $proprieta.Value $proprieta.Name }
}
Visita $argomenti ''

$righe = New-Object System.Collections.Generic.List[string]
if ($script:patch) {
    $corrente = ''
    foreach ($riga in ($script:patch -split "`r?`n")) {
        if ($riga -match '^\*\*\* (Add|Update) File:\s*(.+)$') { $corrente = $Matches[2].Trim(); continue }
        if ($riga.StartsWith('***')) { $corrente = ''; continue }
        if ($corrente -match $modulo -and $riga.StartsWith('+')) { $righe.Add($riga.Substring(1)) }
    }
} elseif ($script:percorso -and ($script:percorso -match $modulo)) {
    foreach ($t in $script:nuovi) { $righe.Add($t) }
}
if ($righe.Count -eq 0) { exit 0 }
$testo = $righe -join "`n"

$regole = @(
    @{ P = 'dangerouslySetInnerHTML'; Ci = $false; C = 'dangerouslySetInnerHTML'; A = "il testo normale in JSX ({valore}): React esegue già l'escape. Se serve davvero HTML, chiedi una libreria di sanificazione approvata" },
    @{ P = '\.(innerHTML|outerHTML)\s*=|insertAdjacentHTML\('; Ci = $false; C = 'innerHTML, outerHTML o insertAdjacentHTML'; A = 'JSX oppure textContent' },
    @{ P = '\beval\s*\(|\bnew\s+Function\s*\('; Ci = $false; C = 'eval o new Function'; A = 'codice esplicito (ad esempio una mappa di funzioni)' },
    @{ P = 'VITE_\w*(SECRET|KEY|TOKEN|PASSWORD|PWD)\w*'; Ci = $true; C = 'segreti in variabili VITE_* (finiscono nel bundle pubblico)'; A = 'una chiamata a un back-end che custodisce il segreto; nel front-end non devono esserci chiavi' }
)
foreach ($regola in $regole) {
    $trovato = if ($regola.Ci) { $testo -match $regola.P } else { $testo -cmatch $regola.P }
    if ($trovato) {
        Nega ("Regola di sicurezza del front-end react-web: non usare $($regola.C). Usa $($regola.A). " +
              'Regole complete: .github/instructions/react-web.instructions.md')
    }
}
exit 0
