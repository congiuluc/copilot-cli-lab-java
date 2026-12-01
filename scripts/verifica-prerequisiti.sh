#!/usr/bin/env bash
# Verifica i prerequisiti dei laboratori (macOS / Linux).
# Uso: ./scripts/verifica-prerequisiti.sh
ok=1
controlla() {
  nome="$1"; shift
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "[MANCA] $nome: '$1' non trovato nel PATH"; ok=0; return
  fi
  echo "[OK]    $nome: $("$@" 2>&1 | head -n 1)"
}
controlla "Git" git --version
controlla "Java (runtime)" java -version
controlla "Java (compilatore javac)" javac -version
controlla "Maven" mvn -v
controlla "GitHub Copilot CLI" copilot version
# Percorso C (React): Node 22 LTS o successivo. Facoltativo per i percorsi A e B.
if command -v node >/dev/null 2>&1; then
  node_major="$(node -p 'process.versions.node.split(".")[0]')"
  if [ "$node_major" -ge 22 ]; then
    echo "[OK]    Node.js (percorso C): $(node --version), npm $(npm --version 2>/dev/null)"
  else
    echo "[ATTENZIONE] Node.js $(node --version): il percorso C richiede Node 22 LTS o successivo"
  fi
else
  echo "[FACOLTATIVO] Node.js non trovato: serve solo per il percorso C (React), vedi labs/react/00-setup.md"
fi
[ -z "${JAVA_HOME:-}" ] && echo "[ATTENZIONE] JAVA_HOME non impostata"
if command -v git >/dev/null 2>&1; then
  { [ -z "$(git config user.name)" ] || [ -z "$(git config user.email)" ]; } && echo "[ATTENZIONE] git user.name / user.email non configurati"
fi
if [ "$ok" = 1 ]; then echo; echo "Prerequisiti OK. Prossimo passo: ./scripts/verifica-lab.sh 0"; else echo; echo "Mancano strumenti: vedi labs/00-setup.md"; exit 1; fi
