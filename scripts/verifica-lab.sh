#!/usr/bin/env bash
# Verifica il criterio di successo di un laboratorio.
# Uso: ./scripts/verifica-lab.sh 0|2|3|6|tutti
set -u
lab="${1:-}"
case "$lab" in
  0)
    echo "Lab 0: prima build. Sono attesi 5 test falliti (i bug del Lab 3)."
    command -v mvn >/dev/null 2>&1 || { echo "Maven (mvn) non trovato nel PATH."; exit 1; }
    rm -rf target/surefire-reports
    mvn -q clean test
    mvn_esito=$?
    if [ ! -d target/surefire-reports ]; then
      echo "Nessun report dei test: la build o la compilazione non e' riuscita."
      exit 1
    fi
    attesi="$(printf '%s\n' \
      'it.workshop.banca.servizi.BonificoServiceTest.accettaIbanOrdinanteFormattato' \
      'it.workshop.banca.servizi.CalcolatoreCommissioniTest.istantaneoArrotondaAlCentesimo' \
      'it.workshop.banca.servizi.CalcolatoreCommissioniTest.istantaneoArrotondaMetaCentesimoPerEccesso' \
      'it.workshop.banca.servizi.CalcolatoreCommissioniTest.ordinarioGiovaniGratuitoEsattamenteAllaSoglia' \
      'it.workshop.banca.servizi.IbanValidatorTest.accettaIbanConSpaziEMinuscole' | sort)"
    trovati="$(grep -hE '^[A-Za-z0-9_]+\([A-Za-z0-9_.]+\).*<<< (FAILURE|ERROR)!' target/surefire-reports/*.txt 2>/dev/null \
      | sed -E 's/^([A-Za-z0-9_]+)\(([A-Za-z0-9_.]+)\).*<<< (FAILURE|ERROR)!.*/\2.\1/' | sort)"
    if [ "$mvn_esito" -eq 0 ] && [ -z "$trovati" ]; then
      echo; echo "Nessun test fallito: i bug risultano gia' corretti."
      exit 0
    fi
    if [ "$mvn_esito" -ne 0 ] && [ "$trovati" = "$attesi" ]; then
      echo; echo "OK: sono falliti solo i 5 test attesi dei bug BUG-101, BUG-102 e BUG-103."
      exit 0
    fi
    echo "Esito non atteso. Test falliti trovati:"
    printf '%s\n' "$trovati"
    exit 1 ;;
  2) echo "Lab 2: test di accettazione FR-001"; mvn -q test -Dlab2=true -Dtest=EstrattoContoServiceTest ;;
  3) echo "Lab 3: tutti i test unitari devono passare"; mvn -q test ;;
  6) echo "Lab 6: test di accettazione FR-002"; mvn -q test -Dlab6=true -Dtest=EsportatoreCsvEstrattoTest ;;
  tutti) mvn test -Dlab2=true -Dlab6=true ;;
  *) echo "Uso: $0 0|2|3|6|tutti"; exit 2 ;;
esac
if [ $? -eq 0 ]; then echo; echo "Lab $lab OK"; else echo; echo "Lab $lab: ci sono test che falliscono"; exit 1; fi
