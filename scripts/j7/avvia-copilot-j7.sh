#!/usr/bin/env bash
# Avvia GitHub Copilot CLI per il percorso B dalla ROOT del repository, con la cartella privata:
#  - COPILOT_CUSTOM_INSTRUCTIONS_DIRS=<cartella privata>  -> carica il suo AGENTS.md ("Nested AGENTS.md")
#  - --add-dir <cartella privata>                          -> Copilot puo' leggere e scrivere i documenti in docs/
# Partendo dalla root del repository git la CLI carica anche .github/ (istruzioni, hook, agenti, skill).
# Uso: ./scripts/j7/avvia-copilot-j7.sh [sola-lettura] [altre opzioni di copilot]
#      sola-lettura = solo gli strumenti view, grep e glob (Copilot non puo' modificare file ne' eseguire comandi)
# Cartella privata: $HB_PRIVATO oppure ~/hb-privato (crearla con ./scripts/j7/prepara-cartella-privata.sh).
set -u
radice="$(cd "$(dirname "$0")/../.." && pwd -P)"
privato="${HB_PRIVATO:-$HOME/hb-privato}"

if [ ! -f "$privato/AGENTS.md" ]; then
  echo "Cartella privata non trovata ($privato/AGENTS.md)."
  echo "Creala con ./scripts/j7/prepara-cartella-privata.sh oppure imposta HB_PRIVATO."
  exit 1
fi
privato="$(cd "$privato" && pwd -P)"
case "$privato" in
  "$radice"|"$radice"/*) echo "La cartella privata $privato deve restare fuori dal repository (es. ~/hb-privato)."; exit 1 ;;
esac
command -v copilot >/dev/null 2>&1 || { echo "Copilot CLI non trovata nel PATH (vedi Lab J7-0)."; exit 1; }

opzioni=(--add-dir "$privato")
if [ "${1:-}" = "sola-lettura" ]; then
  opzioni+=(--available-tools=view,grep,glob)
  shift
fi

export COPILOT_CUSTOM_INSTRUCTIONS_DIRS="$privato"
cd "$radice"
echo "Copilot CLI nella root del repository: $radice"
echo "Cartella privata (AGENTS.md e docs/): $privato"
exec copilot "${opzioni[@]}" "$@"
