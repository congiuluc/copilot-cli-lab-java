#!/usr/bin/env bash
# Hook preToolUse di GitHub Copilot CLI (bash: Codespaces, Linux, macOS) per il percorso C.
# 1. Nega le modifiche ai sorgenti di react-web (react-web/**/*.{ts,tsx,js,jsx} e react-web/.env*) che introducono
#    pattern pericolosi: dangerouslySetInnerHTML, innerHTML/outerHTML, eval, new Function, segreti in variabili VITE_*.
# 2. Nega i comandi della shell che pubblicano pacchetti (npm publish) o installano dipendenze nuove
#    (npm install <pacchetto>, yarn add, pnpm add); npm install e npm ci senza pacchetti sono permessi.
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
if not isinstance(evento, dict):
    sys.exit(0)
def nega(motivo):
    print(json.dumps({"permissionDecision": "deny", "permissionDecisionReason": motivo}))
    sys.exit(0)
argomenti = evento.get("toolArgs")
if isinstance(argomenti, str):
    try:
        argomenti = json.loads(argomenti)
    except Exception:
        pass
strumento = str(evento.get("toolName") or "").lower()

# --- Comandi della shell ---
if strumento in ("bash", "powershell", "shell"):
    comando = argomenti.get("command", "") if isinstance(argomenti, dict) else str(argomenti or "")
    for segmento in re.split(r"&&|\|\||[;|\n]", comando):
        parole = segmento.split()
        for i, parola in enumerate(parole):
            gestore = parola.lower()
            if gestore not in ("npm", "npm.cmd", "yarn", "pnpm"):
                continue
            resto = parole[i + 1:]
            while len(resto) >= 2 and resto[0] in ("--prefix", "-C", "--workspace", "-w", "--dir"):
                resto = resto[2:]
            while resto and resto[0].startswith("-"):
                resto = resto[1:]
            if not resto:
                continue
            azione = resto[0].lower()
            if gestore.startswith("npm") and azione == "publish":
                nega("Nel workshop non si pubblicano pacchetti npm. Se serve una release, chiedi allo sviluppatore.")
            if azione in ("install", "i", "in", "add", "isntall"):
                salta = False
                for argomento in resto[1:]:
                    if salta:
                        salta = False
                        continue
                    if argomento.startswith("-"):
                        salta = argomento in ("--prefix", "-C", "--workspace", "-w", "--dir")
                        continue
                    nega("Nel progetto react-web non si aggiungono dipendenze senza approvazione del team (" + argomento +
                         "). Proponi la dipendenza nella risposta e risolvi con il codice e le librerie già presenti; " +
                         "npm install e npm ci senza nomi di pacchetti sono permessi.")
    sys.exit(0)

# --- Modifiche ai file ---
MODULO = re.compile(r"(^|[\\/])react-web[\\/](?!node_modules[\\/])(.+\.(ts|tsx|js|jsx|mjs|cjs)|\.env[^\\/]*)$")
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
    (r"dangerouslySetInnerHTML", "dangerouslySetInnerHTML",
     "il testo normale in JSX ({valore}): React esegue già l escape. Se serve davvero HTML, chiedi una libreria di sanificazione approvata"),
    (r"\.(innerHTML|outerHTML)\s*=|insertAdjacentHTML\(", "innerHTML, outerHTML o insertAdjacentHTML",
     "JSX oppure textContent"),
    (r"\beval\s*\(|\bnew\s+Function\s*\(", "eval o new Function", "codice esplicito (ad esempio una mappa di funzioni)"),
    (r"VITE_\w*(SECRET|KEY|TOKEN|PASSWORD|PWD)\w*", "segreti in variabili VITE_* (finiscono nel bundle pubblico)",
     "una chiamata a un back-end che custodisce il segreto; nel front-end non devono esserci chiavi"),
]
for schema, costrutto, alternativa in REGOLE:
    if re.search(schema, testo, re.I if costrutto.startswith("segreti") else 0):
        nega("Regola di sicurezza del front-end react-web: non usare " + costrutto + ". Usa " + alternativa +
             ". Regole complete: .github/instructions/react-web.instructions.md")
' 2>/dev/null || true
else
  # Controllo semplificato (senza python3).
  if printf '%s' "$payload" | grep -Eq '"toolName"[[:space:]]*:[[:space:]]*"(bash|powershell)"'; then
    if printf '%s' "$payload" | grep -Eq 'npm(\.cmd)?[[:space:]]+publish|(npm(\.cmd)?[[:space:]]+(install|i|add)|yarn[[:space:]]+add|pnpm[[:space:]]+(add|install|i))([[:space:]]+-[^[:space:]"]*)*[[:space:]]+[^-[:space:]"&|;]'; then
      printf '%s\n' '{"permissionDecision":"deny","permissionDecisionReason":"Nel progetto react-web non si pubblicano pacchetti e non si aggiungono dipendenze senza approvazione del team: npm install e npm ci senza nomi di pacchetti sono permessi."}'
    fi
  elif printf '%s' "$payload" | grep -Eq 'react-web[\\/][^"]*\.(tsx?|jsx?)"|react-web[\\/]\.env'; then
    if printf '%s' "$payload" | grep -Eqi 'dangerouslySetInnerHTML|\.(inner|outer)HTML[[:space:]]*=|eval[[:space:]]*\(|new[[:space:]]+Function[[:space:]]*\(|VITE_[A-Z0-9_]*(SECRET|KEY|TOKEN|PASSWORD)'; then
      printf '%s\n' '{"permissionDecision":"deny","permissionDecisionReason":"Regola di sicurezza del front-end react-web: niente dangerouslySetInnerHTML, innerHTML, eval, new Function o segreti in variabili VITE_*. Regole: .github/instructions/react-web.instructions.md"}'
    fi
  fi
fi
exit 0
