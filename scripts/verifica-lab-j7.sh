#!/usr/bin/env bash
# Verifica il criterio di successo di un laboratorio del percorso B (Java 7 con RAD, caso Feedback distinta).
# Uso: ./scripts/verifica-lab-j7.sh 0|3|6|tutti
#   0     prima build: attesi 2 test falliti (BUG-J7-01 e BUG-J7-02), controlla anche la cartella privata
#   3     dopo il Lab J7-3: nessun test fallito
#   6     dopo il Lab J7-6: anche i test di accettazione di FR-J7-01 (-Dj7lab6=true), nessun test fallito
#   tutti come 6, con l'output completo di Maven
set -u
lab="${1:-}"
case "$lab" in 0|3|6|tutti) ;; *) echo "Uso: $0 0|3|6|tutti"; exit 2 ;; esac

radice="$(cd "$(dirname "$0")/.." && pwd)"
modulo="$radice/java7-rad"
pom="$modulo/pom.xml"
report="$modulo/target/surefire-reports"

if ! command -v java >/dev/null 2>&1; then echo "Java non trovato nel PATH: installa un JDK 8, 11 o 17."; exit 1; fi
if ! command -v mvn >/dev/null 2>&1; then echo "Maven (mvn) non trovato nel PATH."; exit 1; fi

# Il modulo si compila a livello Java 7: servono JDK 8, 11 o 17 (dal JDK 20 javac non supporta piu' la release 7).
versione="$(java -version 2>&1 | head -n 1 | sed -E 's/.*version "([0-9]+)(\.([0-9]+))?.*/\1 \3/')"
set -- $versione
if [ "${1:-0}" = "1" ]; then major="${2:-0}"; else major="${1:-0}"; fi
if [ "$major" -ge 20 ] 2>/dev/null; then
  echo "JDK $major trovato: non compila per Java 7. Usa un JDK 8, 11 o 17 e imposta JAVA_HOME."
  exit 1
fi
echo "JDK $major: ok per compilare a livello Java 7"

riepilogo() {
  if ! ls "$report"/*.txt >/dev/null 2>&1; then
    echo "Nessun report dei test: la compilazione non e' riuscita (leggi gli errori sopra)."
    return 1
  fi
  set -- $(awk -F'[:,]' '/^Tests run:/ {t+=$2; f+=$4; e+=$6; s+=$8} END {print t+0, f+e, s+0}' "$report"/*.txt)
  eseguiti="$1"; falliti="$2"; saltati="$3"
  echo
  echo "Test eseguiti: $eseguiti, falliti: $falliti, saltati: $saltati"
  if [ "$falliti" -gt 0 ]; then
    echo "Test falliti:"
    grep -h -E '<<< (FAILURE|ERROR)!' "$report"/*.txt | grep -v '^Tests run' | sed -E 's/^([A-Za-z0-9_]+)\(([A-Za-z0-9_.]+)\).*/  - \2.\1/'
  fi
  return 0
}

controlla_privata() {
  privato="${HB_PRIVATO:-$HOME/hb-privato}"
  if [ -f "$privato/AGENTS.md" ] && [ -d "$privato/docs" ]; then
    echo "Cartella privata: $privato (AGENTS.md e docs/ presenti)"
  else
    echo "Cartella privata non trovata in $privato: creala con ./scripts/j7/prepara-cartella-privata.sh (Lab J7-0, passo 4)."
  fi
}

rm -rf "$report"
case "$lab" in
  0)
    echo "Lab J7-0: prima build. Sono attesi 2 test falliti (BUG-J7-01 e BUG-J7-02)."
    mvn -q -f "$pom" test
    riepilogo || exit 1
    controlla_privata
    if [ "$falliti" -eq 2 ]; then echo; echo "Lab J7-0 OK: i 2 test falliti sono quelli di BUG-J7-01 e BUG-J7-02 (Lab J7-3)."; exit 0; fi
    if [ "$falliti" -eq 0 ]; then echo; echo "Nessun test fallito: i bug risultano gia' corretti."; exit 0; fi
    echo; echo "Lab J7-0: attesi 2 test falliti, trovati $falliti."; exit 1 ;;
  3)
    echo "Lab J7-3: tutti i test devono passare (e nessuna API di Java 8)."
    mvn -q -f "$pom" test; esito=$? ;;
  6)
    echo "Lab J7-6: test unitari e di accettazione FR-J7-01 (-Dj7lab6=true)."
    mvn -q -f "$pom" test -Dj7lab6=true; esito=$? ;;
  tutti)
    mvn -f "$pom" test -Dj7lab6=true; esito=$? ;;
esac
riepilogo
if [ "$esito" -eq 0 ]; then echo; echo "Lab J7-$lab OK"; else echo; echo "Lab J7-$lab: build o test non superati (leggi sopra: test falliti, errori di compilazione o 'Undefined reference' di Animal Sniffer)"; exit 1; fi
