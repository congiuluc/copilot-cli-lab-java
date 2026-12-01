#!/usr/bin/env bash
# Crea nel TUO repository GitHub le issue #1-#13 usate nei lab (richiede GitHub CLI 'gh' autenticata).
# #1-#5 percorso A, #6-#8 percorso B (Java 7 con RAD, caso Feedback distinta),
# #9-#13 percorso C (React, Banca Demo Web).
# Uso: ./scripts/crea-issue.sh [host-ghe]     es. ./scripts/crea-issue.sh contoso.ghe.com
set -e
if [ -n "${1:-}" ]; then export GH_HOST="$1"; fi
command -v gh >/dev/null 2>&1 || { echo "GitHub CLI (gh) non trovata: nei lab usa i file in docs/ con @"; exit 1; }
crea() { gh issue create --title "$1" --body-file "$2"; }
crea "BUG-101 Bonifico GIOVANI da 5.000 euro addebitato 0,50 euro" "docs/issues/BUG-101-soglia-giovani.md"
crea "BUG-102 Commissione del bonifico istantaneo arrotondata male" "docs/issues/BUG-102-arrotondamento-istantaneo.md"
crea "BUG-103 IBAN con spazi o in minuscolo rifiutato" "docs/issues/BUG-103-iban-formattato.md"
crea "FR-001 Estratto conto per periodo" "docs/richieste/FR-001-estratto-conto.md"
crea "FR-002 Esportazione dell'estratto conto in CSV" "docs/richieste/FR-002-export-csv.md"
crea "BUG-J7-01 Feedback distinta: funziona in locale, non in collaudo parallelo" "docs/issues/BUG-J7-01-config-ambiente-mancante.md"
crea "BUG-J7-02 Feedback distinta: query costruita per concatenazione" "docs/issues/BUG-J7-02-sql-concatenato.md"
crea "FR-J7-01 Campagne di rilevazione del feedback" "docs/richieste/FR-J7-01-campagne-feedback.md"
crea "BUG-R-01 Banca Demo Web: dopo l'ordinamento si apre il dettaglio sbagliato" "docs/issues/BUG-R-01-dettaglio-dopo-ordinamento.md"
crea "BUG-R-02 Banca Demo Web: cambiando conto restano i movimenti del precedente" "docs/issues/BUG-R-02-movimenti-cambio-conto.md"
crea "BUG-R-03 Banca Demo Web: il conto alla rovescia della sessione si blocca" "docs/issues/BUG-R-03-sessione-bloccata.md"
crea "FR-R-01 Banca Demo Web: filtro dei movimenti" "docs/richieste/FR-R-01-filtro-movimenti.md"
crea "FR-R-02 Banca Demo Web: form del bonifico" "docs/richieste/FR-R-02-form-bonifico.md"
echo "Issue create: #1 BUG-101, #2 BUG-102, #3 BUG-103, #4 FR-001, #5 FR-002, #6 BUG-J7-01, #7 BUG-J7-02, #8 FR-J7-01, #9 BUG-R-01, #10 BUG-R-02, #11 BUG-R-03, #12 FR-R-01, #13 FR-R-02"
