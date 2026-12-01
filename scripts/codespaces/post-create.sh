#!/usr/bin/env bash
# Eseguito una sola volta alla creazione del codespace (postCreateCommand).
# Scarica in anticipo le dipendenze (Maven o npm) del percorso scelto, così i lab partono subito.
# Uso: post-create.sh [a|b|c|tutti]   (predefinito: tutti)
# Non interrompe la creazione del codespace se qualcosa fallisce: stampa cosa fare.
set -u
cd "$(dirname "$0")/../.."

percorso="${1:-tutti}"
case "$percorso" in
  a|b|c|tutti) ;;
  *) echo "Percorso sconosciuto: '$percorso' (usa a, b, c o tutti). Preparo tutti i percorsi."; percorso=tutti ;;
esac

echo "== Preparazione del codespace per il workshop (percorso: $percorso) =="
find scripts tools -name '*.sh' -exec chmod +x {} + 2>/dev/null

ok=1
if [ "$percorso" = a ] || [ "$percorso" = tutti ]; then
  echo "-> Percorso A (Java 8): dipendenze e compilazione"
  mvn -B -ntp -q test-compile || { ok=0; echo "   Attenzione: compilazione del percorso A non riuscita (rete o mirror Maven?)."; }
fi

if [ "$percorso" = b ] || [ "$percorso" = tutti ]; then
  echo "-> Percorso B (Java 7, release 7): dipendenze e compilazione"
  mvn -B -ntp -q -f java7-rad/pom.xml test-compile || { ok=0; echo "   Attenzione: compilazione del percorso B non riuscita."; }
fi

if [ "$percorso" = c ] || [ "$percorso" = tutti ]; then
  echo "-> Percorso C (React): dipendenze npm di react-web"
  if command -v npm >/dev/null 2>&1; then
    npm ci --prefix react-web --no-audit --no-fund --fetch-retries=5 || { ok=0; echo "   Attenzione: npm ci non riuscito (rete o registro npm?)."; }
  else
    ok=0; echo "   Attenzione: npm non trovato: il percorso C richiede Node 22 LTS."
  fi
fi

echo "-> Generatore del sito (facoltativo)"
python3 -m pip install --quiet --user -r sito/requirements.txt >/dev/null 2>&1 || echo "   Generatore del sito non installato: serve solo per l'anteprima locale."

echo
if command -v copilot >/dev/null 2>&1; then
  echo "Copilot CLI installata: $(copilot version 2>/dev/null | head -n 1)"
else
  echo "Copilot CLI non trovata: ricrea il codespace oppure esegui 'npm install -g @github/copilot'."
fi
if [ "$ok" = 1 ]; then
  case "$percorso" in
    a) echo "Pronto. Apri labs/00-setup.md e parti dal Lab 0 (percorso A)." ;;
    b) echo "Pronto. Apri labs/java7-rad/00-ambiente-rad.md e parti dal Lab J7-0 (percorso B)." ;;
    c) echo "Pronto. Apri labs/react/00-setup.md e parti dal Lab R-0 (percorso C)." ;;
    *) echo "Pronto. Apri labs/README.md e parti dal Lab 0 (percorso A), J7-0 (percorso B) o R-0 (percorso C)." ;;
  esac
else
  echo "Preparazione parziale: rilancia 'bash scripts/codespaces/post-create.sh $percorso' quando la rete è disponibile."
fi
exit 0
