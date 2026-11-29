#!/usr/bin/env bash
# Verifica il criterio di successo di un laboratorio.
# Uso: ./scripts/verifica-lab.sh 0|2|3|6|tutti
set -u
lab="${1:-}"
case "$lab" in
  0)
    echo "Lab 0: prima build. Sono attesi 5 test falliti (i bug del Lab 3)."
    if mvn -q test; then echo; echo "Nessun test fallito: i bug risultano gia' corretti."; else echo; echo "OK: i test falliti sono quelli dei bug BUG-101, BUG-102, BUG-103."; fi
    exit 0 ;;
  2) echo "Lab 2: test di accettazione FR-001"; mvn -q test -Dlab2=true -Dtest=EstrattoContoServiceTest ;;
  3) echo "Lab 3: tutti i test unitari devono passare"; mvn -q test ;;
  6) echo "Lab 6: test di accettazione FR-002"; mvn -q test -Dlab6=true -Dtest=EsportatoreCsvEstrattoTest ;;
  tutti) mvn test -Dlab2=true -Dlab6=true ;;
  *) echo "Uso: $0 0|2|3|6|tutti"; exit 2 ;;
esac
if [ $? -eq 0 ]; then echo; echo "Lab $lab OK"; else echo; echo "Lab $lab: ci sono test che falliscono"; exit 1; fi
