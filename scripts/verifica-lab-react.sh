#!/usr/bin/env bash
# Verifica il criterio di successo di un laboratorio del percorso C (React, Banca Demo Web).
# Uso: ./scripts/verifica-lab-react.sh 0|2|3|6|tutti
#   0     prima esecuzione: attesi 3 test falliti (BUG-R-01, BUG-R-02, BUG-R-03)
#   2     dopo il Lab R-2: i 9 test di accettazione di FR-R-01 (LAB_R2=true) eseguiti e verdi
#   3     dopo il Lab R-3: nessun test fallito e lint pulito
#   6     dopo il Lab R-6: i 7 test di FR-R-02 (LAB_R6=true), nessun test fallito, lint e build
#   tutti LAB_R2 e LAB_R6 insieme, lint e build (branch soluzioni)
set -u
lab="${1:-}"
case "$lab" in 0|2|3|6|tutti) ;; *) echo "Uso: $0 0|2|3|6|tutti"; exit 2 ;; esac

radice="$(cd "$(dirname "$0")/.." && pwd)"
progetto="$radice/react-web"
cartella_tmp="$(mktemp -d)"
risultati="$cartella_tmp/risultati.json"
trap 'rm -rf "$cartella_tmp"' EXIT

if ! command -v node >/dev/null 2>&1; then echo "Node.js non trovato nel PATH: installa Node 22 LTS o successivo."; exit 1; fi
if ! command -v npm >/dev/null 2>&1; then echo "npm non trovato nel PATH."; exit 1; fi
major="$(node -p 'process.versions.node.split(".")[0]')"
if [ "$major" -lt 22 ]; then echo "Node $major trovato: serve Node 22 LTS o successivo."; exit 1; fi
if [ ! -d "$progetto/node_modules" ]; then echo "Dipendenze mancanti: esegui npm ci --prefix react-web (Lab R-0)."; exit 1; fi

# esegui_test "VARIABILI" "FILTRO": imposta passati, falliti, saltati
esegui_test() {
  rm -f "$risultati"
  local ambiente=()
  for v in $1; do ambiente+=("$v=true"); done
  env ${ambiente[@]+"${ambiente[@]}"} npm --prefix "$progetto" test -- $2 --reporter=default --reporter=json "--outputFile.json=$risultati"
  if [ ! -s "$risultati" ]; then echo "Nessun risultato dei test: leggi gli errori sopra."; return 1; fi
  set -- $(node -e '
    const r = require(process.argv[1]);
    console.log(r.numPassedTests, r.numFailedTests, r.numPendingTests + r.numTodoTests);' "$risultati")
  passati="$1"; falliti="$2"; saltati="$3"
  echo
  echo "Test superati: $passati, falliti: $falliti, saltati: $saltati"
  if [ "$falliti" -gt 0 ]; then
    echo "Test falliti:"
    node -e '
      const r = require(process.argv[1]);
      for (const f of r.testResults) for (const a of f.assertionResults)
        if (a.status === "failed") console.log("  - " + a.fullName);' "$risultati"
  fi
}

esegui_npm() {
  echo; echo "npm run $1"
  npm --prefix "$progetto" run "$1"
}

ok=0
case "$lab" in
  0)
    echo "Lab R-0: prima esecuzione. Sono attesi 3 test falliti (BUG-R-01, BUG-R-02, BUG-R-03)."
    esegui_test "" "" || exit 1
    if [ "$falliti" -eq 3 ]; then echo; echo "Lab R-0 OK: i 3 test falliti sono quelli dei bug del Lab R-3."; exit 0; fi
    if [ "$falliti" -eq 0 ]; then echo; echo "Nessun test fallito: i bug risultano gia' corretti."; exit 0; fi
    echo; echo "Lab R-0: attesi 3 test falliti, trovati $falliti."; exit 1 ;;
  2)
    echo "Lab R-2: test di accettazione FR-R-01 (LAB_R2=true)."
    esegui_test "LAB_R2" "FR-R-01" && [ "$falliti" -eq 0 ] && [ "$saltati" -eq 0 ] && [ "$passati" -ge 9 ] || ok=1 ;;
  3)
    echo "Lab R-3: nessun test fallito e lint pulito."
    esegui_test "" "" && [ "$falliti" -eq 0 ] || ok=1
    esegui_npm lint || ok=1 ;;
  6)
    echo "Lab R-6: test di accettazione FR-R-02 (LAB_R6=true), suite completa, lint e build."
    esegui_test "LAB_R6" "FR-R-02" && [ "$falliti" -eq 0 ] && [ "$saltati" -eq 0 ] && [ "$passati" -ge 7 ] || ok=1
    esegui_test "" "" && [ "$falliti" -eq 0 ] || ok=1
    esegui_npm lint || ok=1
    esegui_npm build || ok=1 ;;
  tutti)
    echo "Tutti i test (LAB_R2 e LAB_R6), lint e build."
    esegui_test "LAB_R2 LAB_R6" "" && [ "$falliti" -eq 0 ] || ok=1
    esegui_npm lint || ok=1
    esegui_npm build || ok=1 ;;
esac
if [ "$ok" -eq 0 ]; then echo; echo "Lab R-$lab OK"; else echo; echo "Lab R-$lab: verifica non superata (leggi sopra: test falliti o saltati, lint o build)."; exit 1; fi
