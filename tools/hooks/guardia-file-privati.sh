#!/usr/bin/env bash
# Hook preToolUse di GitHub Copilot CLI (bash) per il percorso B: i file PRIVATI non finiscono in un commit.
# File privati: AGENTS.md (in qualunque cartella), _TEMPLATE.md e i documenti di sviluppo docs/AAAAMMGG_*.md.
# Il loro posto e' la cartella privata FUORI dal repository (Lab J7-0); questo hook e' la rete di sicurezza.
#
# Regole (si applicano solo ai comandi git add / git stage / git commit):
#   1. git add che nomina un file privato                                   -> negato
#   2. aggiunta in blocco (git add -A | --all | . | * | :/ | docs, git commit -a)
#      mentre nel repository ci sono file privati nuovi o modificati          -> negato
#   3. git commit con un file privato gia' nell'area di staging              -> negato
#
# Nessuna dipendenza (niente jq ne' python): cerca nel testo della richiesta. Meglio un falso allarme
# che un commit sbagliato. Termina SEMPRE con exit 0 e stampa al massimo UN oggetto JSON: per preToolUse
# un errore o un codice di uscita diverso da 0 negherebbe ogni comando (fail-closed).
payload="$(cat)"
# toolArgs puo' essere un oggetto o una stringa JSON: le barre rovesciate (escape e percorsi Windows) diventano /,
# per questo le regole accettano un / prima delle virgolette di chiusura.
testo="$(printf '%s' "$payload" | tr '\\\r\n' '/  ')"

nega() {
  printf '{"permissionDecision":"deny","permissionDecisionReason":"%s"}\n' "$1"
  exit 0
}

git_cmd='git[[:space:]]+(-C[[:space:]]+[^[:space:]"]+[[:space:]]+)?'
printf '%s' "$testo" | grep -Eqi "${git_cmd}(add|stage|commit)(/?[[:space:]\"&;|]|/?$)" || exit 0

privati_testo='(^|[^A-Za-z0-9_.-])AGENTS\.md|_TEMPLATE\.md|docs/+[0-9]{8}_[^"[:space:]]*\.md'
privati_git='(^|[ /"])AGENTS\.md"?$|_TEMPLATE\.md"?$|(^|[ /"])docs/[0-9]{8}_[^/]*\.md"?$'

file_privati_nel_repository() {
  command -v git >/dev/null 2>&1 || return 1
  git status --porcelain --untracked-files=all 2>/dev/null | grep -Eiq "$privati_git"
}

# Regola 1: git add / git stage che nomina un file privato
if printf '%s' "$testo" | grep -Eqi "${git_cmd}(add|stage)[[:space:]]" \
   && printf '%s' "$testo" | grep -Eqi "$privati_testo"; then
  nega "I file privati (AGENTS.md, _TEMPLATE.md, docs/AAAAMMGG_*.md) non vanno in git: restano nella cartella privata fuori dal repository. Aggiungi per nome solo i file del lavoro."
fi

# Regola 2: aggiunta in blocco con file privati presenti nel repository
blocco_add="${git_cmd}(add|stage)[[:space:]]+([^\"]*[[:space:]])?(-A|--all|\\.|\\*|:/|docs/?)(/?[[:space:]\"&;|)]|/?$)"
blocco_commit="${git_cmd}commit[[:space:]]+([^\"]*[[:space:]])?(--all|-[A-Za-z]*a[A-Za-z]*)(/?[[:space:]\"&;|)]|/?$)"
if printf '%s' "$testo" | grep -Eqi -e "$blocco_add" -e "$blocco_commit"; then
  if file_privati_nel_repository; then
    nega "Nel repository ci sono file privati (AGENTS.md, _TEMPLATE.md o docs/AAAAMMGG_*.md): niente git add -A, git add . o git commit -a. Sposta i file privati nella cartella privata e aggiungi i file del lavoro per nome."
  fi
fi

# Regola 3: commit con un file privato gia' in staging
if printf '%s' "$testo" | grep -Eqi "${git_cmd}commit(/?[[:space:]\"&;|]|/?$)" && command -v git >/dev/null 2>&1; then
  if git diff --cached --name-only 2>/dev/null | grep -Eiq "$privati_git"; then
    nega "Nell'area di staging c'e' un file privato (AGENTS.md, _TEMPLATE.md o docs/AAAAMMGG_*.md): toglilo con git restore --staged <file> prima del commit."
  fi
fi
exit 0
