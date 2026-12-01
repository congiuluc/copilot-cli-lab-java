# BUG-R-03 · Il conto alla rovescia della sessione si blocca a 4:59

**Segnalato da:** team sicurezza · **Priorità:** alta · **Progetto:** `react-web/` (percorso C)

## Passi per riprodurre
1. Apri l'applicazione con `npm run dev`.
2. Guarda l'indicatore "Sessione" in alto a destra per qualche secondo.

## Risultato atteso
Il conto alla rovescia scende di un secondo ogni secondo: 5:00, 4:59, 4:58… fino a "Sessione scaduta".

## Risultato ottenuto
Passa a 4:59 e resta fermo: la sessione non scade mai.

## Test che fallisce
`react-web/test/ScadenzaSessione.test.tsx` › `BUG-R-03 · il conto alla rovescia scende di un secondo ogni secondo`
