#!/usr/bin/env bash
# Hook preToolUse di GitHub Copilot CLI (bash: Codespaces, Linux, macOS) per il percorso B.
# Nega le modifiche ai file .java del modulo java7-rad (java7-rad/**/*.java) che introducono costrutti
# o API di Java 8 e successivi, e spiega a Copilot l'alternativa compatibile con Java 7.
# Con python3 controlla solo il testo NUOVO (non old_str e non le righe tolte da una patch);
# senza python3 usa un controllo semplificato con grep su tutta la richiesta.
# Termina SEMPRE con exit 0: per preToolUse un errore dell'hook nega ogni modifica (fail-closed).
payload="$(cat)"
if command -v python3 >/dev/null 2>&1; then
  printf '%s' "$payload" | python3 -c '
import json, re, sys
try:
    evento = json.load(sys.stdin)
except Exception:
    sys.exit(0)
argomenti = evento.get("toolArgs") if isinstance(evento, dict) else None
if isinstance(argomenti, str):
    try:
        argomenti = json.loads(argomenti)
    except Exception:
        pass
MODULO = re.compile(r"(^|[\\/])java7-rad[\\/].+\.java$")
stato = {"percorso": None, "patch": None, "nuovi": []}
def visita(valore, nome=""):
    if isinstance(valore, str):
        if re.search(r"\*\*\* (Begin Patch|Update File:|Add File:)", valore):
            stato["patch"] = valore
        elif re.match(r"^(path|file_?path|filename|file|target_?file)$", nome, re.I):
            stato["percorso"] = valore
        elif not nome.lower().startswith("old"):
            stato["nuovi"].append(valore)
    elif isinstance(valore, dict):
        for k, v in valore.items():
            visita(v, k)
    elif isinstance(valore, list):
        for v in valore:
            visita(v, nome)
visita(argomenti)
righe = []
if stato["patch"]:
    corrente = ""
    for riga in stato["patch"].splitlines():
        m = re.match(r"^\*\*\* (Add|Update) File:\s*(.+)$", riga)
        if m:
            corrente = m.group(2).strip()
            continue
        if riga.startswith("***"):
            corrente = ""
            continue
        if MODULO.search(corrente) and riga.startswith("+"):
            righe.append(riga[1:])
elif stato["percorso"] and MODULO.search(stato["percorso"]):
    righe = stato["nuovi"]
testo = "\n".join(righe)
if not testo:
    sys.exit(0)
REGOLE = [
    (r"->", "le espressioni lambda", "una classe anonima (le variabili locali catturate vanno dichiarate final)"),
    (r"[\w)\]>]::[\w<]", "i method reference", "una classe anonima"),
    (r"java\.time\.|\b(LocalDate|LocalDateTime|LocalTime|ZonedDateTime|OffsetDateTime|DateTimeFormatter|ChronoUnit|YearMonth)\b", "java.time", "java.util.Date, Calendar e SimpleDateFormat (per sommare giorni Calendar.add, mai i millisecondi)"),
    (r"java\.util\.stream|\.stream\(\)|\.parallelStream\(\)|\bCollectors\.", "la Stream API", "un ciclo for"),
    (r"\bOptional\b", "Optional", "un controllo esplicito su null"),
    (r"\.forEach\(|\.removeIf\(|\.getOrDefault\(|\.computeIfAbsent\(|\.computeIfPresent\(|(?<!Collections)(?<!Arrays)\.sort\(", "i metodi default delle collezioni di Java 8", "Iterator o un ciclo for, Collections.sort con un Comparator"),
    (r"Comparator\.(comparing\w*|naturalOrder|reverseOrder|nullsFirst|nullsLast)\b|\.thenComparing\w*\(|\.reversed\(\)", "i metodi di Comparator di Java 8", "un Comparator anonimo con compare()"),
    (r"String\.join\(", "String.join", "uno StringBuilder in un ciclo"),
    (r"ThreadLocal\.withInitial", "ThreadLocal.withInitial", "una sottoclasse anonima di ThreadLocal che ridefinisce initialValue()"),
    (r"@FunctionalInterface|\bdefault\s+[\w<>\[\], ]+\s+\w+\s*\(", "interfacce funzionali e metodi default", "una classe astratta o un metodo statico di utilita"),
    (r"\b(List|Set|Map)\.of\(|\bvar\s+\w+\s*=", "API e sintassi di Java 9 e successivi", "tipi espliciti e new ArrayList<>(Arrays.asList(...))"),
    (r"java\.util\.Base64|Math\.(floorMod|floorDiv|addExact|subtractExact|multiplyExact|toIntExact)\(|Files\.lines\(|\.chars\(\)|\bCompletableFuture\b", "API introdotte in Java 8", "l equivalente di Java 7 indicato in docs/java7-vincoli.md"),
]
for schema, costrutto, alternativa in REGOLE:
    if re.search(schema, testo):
        motivo = ("Il modulo java7-rad deve compilare ed eseguire su Java 7: non usare " + costrutto +
                  ". Riscrivi la modifica usando " + alternativa + ". Vincoli completi: docs/java7-vincoli.md")
        print(json.dumps({"permissionDecision": "deny", "permissionDecisionReason": motivo}))
        break
' 2>/dev/null || true
else
  # Controllo semplificato (senza python3): guarda tutto il payload se riguarda un file .java di java7-rad.
  if printf '%s' "$payload" | grep -Eq 'java7-rad[\\/][^"]*\.java'; then
    if printf '%s' "$payload" | grep -Eq -- '->|[A-Za-z)]::[A-Za-z<]|java\.time\.|java\.util\.stream|\.stream\(\)|Optional<|Comparator\.comparing|String\.join\(|ThreadLocal\.withInitial|\.forEach\(|\.getOrDefault\(|\.removeIf\(|(List|Set|Map)\.of\(|@FunctionalInterface'; then
      printf '%s\n' '{"permissionDecision":"deny","permissionDecisionReason":"Il modulo java7-rad deve compilare ed eseguire su Java 7: la modifica contiene costrutti o API di Java 8 (lambda, java.time, stream, Optional...). Riscrivila in Java 7, vedi docs/java7-vincoli.md"}'
    fi
  fi
fi
exit 0
