#!/usr/bin/env bash
# Eseguito una sola volta alla creazione del codespace (postCreateCommand).
# Scarica in anticipo dipendenze e plugin Maven dei due percorsi, così i lab partono subito.
# Non interrompe la creazione del codespace se qualcosa fallisce: stampa cosa fare.
set -u
cd "$(dirname "$0")/../.."

echo "== Preparazione del codespace per il workshop =="
find scripts tools -name '*.sh' -exec chmod +x {} + 2>/dev/null

ok=1
echo "-> Percorso A (Java 8): dipendenze e compilazione"
mvn -B -ntp -q test-compile || { ok=0; echo "   Attenzione: compilazione del percorso A non riuscita (rete o mirror Maven?)."; }

echo "-> Percorso B (Java 7, release 7): dipendenze e compilazione"
mvn -B -ntp -q -f java7-rad/pom.xml test-compile || { ok=0; echo "   Attenzione: compilazione del percorso B non riuscita."; }

echo "-> Generatore del sito (facoltativo)"
python3 -m pip install --quiet --user -r sito/requirements.txt >/dev/null 2>&1 || echo "   Generatore del sito non installato: serve solo per l'anteprima locale."

echo
if command -v copilot >/dev/null 2>&1; then
  echo "Copilot CLI installata: $(copilot version 2>/dev/null | head -n 1)"
else
  echo "Copilot CLI non trovata: ricrea il codespace oppure esegui 'npm install -g @github/copilot'."
fi
if [ "$ok" = 1 ]; then
  echo "Pronto. Apri labs/README.md e parti dal Lab 0 (percorso A) o dal Lab J7-0 (percorso B)."
else
  echo "Preparazione parziale: rilancia 'bash scripts/codespaces/post-create.sh' quando la rete è disponibile."
fi
exit 0
