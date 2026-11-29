# BUG-101 · Bonifico GIOVANI da 5.000,00 € addebitato 0,50 €

**Segnalato da:** filiale di Firenze · **Priorità:** media

## Passi per riprodurre
1. Conto di tipo GIOVANI.
2. Bonifico ordinario verso un'altra banca di **5.000,00 €** esatti.

## Risultato atteso
Commissione **0,00 €**: le condizioni dicono "gratuito fino a 5.000,00 € inclusi" (vedi `docs/dominio.md`).

## Risultato ottenuto
Commissione 0,50 €.

## Test che fallisce
`CalcolatoreCommissioniTest.ordinarioGiovaniGratuitoEsattamenteAllaSoglia`
