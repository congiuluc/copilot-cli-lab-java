#!/usr/bin/env bash
# Crea la cartella PRIVATA del percorso B (fuori dal repository) partendo dal modello lab-assets/java7/privato.
# Contiene AGENTS.md e docs/ (documenti di sviluppo): non deve MAI finire in un repository git.
# Non sovrascrive file gia' presenti.
# Uso: ./scripts/j7/prepara-cartella-privata.sh [cartella]    (default: $HB_PRIVATO oppure ~/hb-privato)
set -eu
radice="$(cd "$(dirname "$0")/../.." && pwd)"
modello="$radice/lab-assets/java7/privato"
privato="${1:-${HB_PRIVATO:-$HOME/hb-privato}}"

# La cartella non deve stare dentro un repository git: si controlla la prima cartella esistente del percorso.
controllo="$privato"
while [ ! -d "$controllo" ]; do controllo="$(dirname "$controllo")"; done
if command -v git >/dev/null 2>&1 && git -C "$controllo" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  echo "La cartella $privato e' dentro un repository git ($(git -C "$controllo" rev-parse --show-toplevel))."
  echo "Scegli una cartella fuori da ogni repository, per esempio ~/hb-privato."
  exit 1
fi

mkdir -p "$privato/docs"
copia() {
  if [ -e "$2" ]; then
    echo "Gia' presente, non modificato: $2"
  else
    cp "$1" "$2"
    echo "Creato: $2"
  fi
}
copia "$modello/AGENTS.md" "$privato/AGENTS.md"
copia "$modello/docs/_TEMPLATE.md" "$privato/docs/_TEMPLATE.md"
echo
echo "Cartella privata pronta: $(cd "$privato" && pwd)"
if [ "$privato" != "$HOME/hb-privato" ]; then
  echo "Usi una cartella diversa da ~/hb-privato: imposta  export HB_PRIVATO=\"$privato\"  prima degli script j7."
fi
