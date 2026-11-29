# Hook preToolUse di GitHub Copilot CLI (PowerShell, Windows) per il percorso B.
# Nega le modifiche ai file .java del modulo java7-rad (java7-rad/**/*.java) che introducono costrutti o API
# di Java 8 e successivi, e spiega a Copilot l'alternativa compatibile con Java 7.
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

$modulo = '(^|[\\/])java7-rad[\\/].+\.java$'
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
    @{ P = '->';                                                         C = 'le espressioni lambda';             A = 'una classe anonima (le variabili locali catturate vanno dichiarate final)' },
    @{ P = '[\w)\]>]::[\w<]';                                            C = 'i method reference';                A = 'una classe anonima' },
    @{ P = 'java\.time\.|\b(LocalDate|LocalDateTime|LocalTime|ZonedDateTime|OffsetDateTime|DateTimeFormatter|ChronoUnit|YearMonth)\b'; C = 'java.time'; A = 'java.util.Date, Calendar e SimpleDateFormat (per sommare giorni Calendar.add, mai i millisecondi)' },
    @{ P = 'java\.util\.stream|\.stream\(\)|\.parallelStream\(\)|\bCollectors\.'; C = 'la Stream API';        A = 'un ciclo for' },
    @{ P = '\bOptional\b';                                               C = 'Optional';                          A = 'un controllo esplicito su null' },
    @{ P = '\.forEach\(|\.removeIf\(|\.getOrDefault\(|\.computeIfAbsent\(|\.computeIfPresent\(|(?<!Collections)(?<!Arrays)\.sort\('; C = 'i metodi default delle collezioni di Java 8'; A = 'Iterator o un ciclo for, Collections.sort con un Comparator' },
    @{ P = 'Comparator\.(comparing\w*|naturalOrder|reverseOrder|nullsFirst|nullsLast)\b|\.thenComparing\w*\(|\.reversed\(\)'; C = 'i metodi di Comparator di Java 8'; A = 'un Comparator anonimo con compare()' },
    @{ P = 'String\.join\(';                                             C = 'String.join';                       A = 'uno StringBuilder in un ciclo' },
    @{ P = 'ThreadLocal\.withInitial';                                   C = 'ThreadLocal.withInitial';           A = 'una sottoclasse anonima di ThreadLocal che ridefinisce initialValue()' },
    @{ P = '@FunctionalInterface|\bdefault\s+[\w<>\[\], ]+\s+\w+\s*\('; C = 'interfacce funzionali e metodi default'; A = 'una classe astratta o un metodo statico di utilita' },
    @{ P = '\b(List|Set|Map)\.of\(|\bvar\s+\w+\s*=';                     C = 'API e sintassi di Java 9 e successivi'; A = 'tipi espliciti e new ArrayList<>(Arrays.asList(...))' },
    @{ P = 'java\.util\.Base64|Math\.(floorMod|floorDiv|addExact|subtractExact|multiplyExact|toIntExact)\(|Files\.lines\(|\.chars\(\)|\bCompletableFuture\b'; C = 'API introdotte in Java 8'; A = "l'equivalente di Java 7 indicato in docs/java7-vincoli.md" }
)
foreach ($regola in $regole) {
    if ($testo -cmatch $regola.P) {
        $motivo = "Il modulo java7-rad deve compilare ed eseguire su Java 7: non usare $($regola.C). " +
                  "Riscrivi la modifica usando $($regola.A). Vincoli completi: docs/java7-vincoli.md"
        @{ permissionDecision = 'deny'; permissionDecisionReason = $motivo } | ConvertTo-Json -Compress
        exit 0
    }
}
exit 0
