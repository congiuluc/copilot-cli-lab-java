# BUG-R-01 · Dopo l'ordinamento si apre il dettaglio del movimento sbagliato

**Segnalato da:** assistenza clienti online · **Priorità:** media · **Progetto:** `react-web/` (percorso C)

## Passi per riprodurre
1. Apri il conto di Mario Rossi.
2. Premi **Dettagli** sulla riga "Spesa supermercato": compare "Movimento n. 6".
3. Inverti l'ordinamento con il pulsante nell'intestazione **Data**.

## Risultato atteso
Resta aperto il dettaglio del movimento n. 6, sulla riga "Spesa supermercato" (ora in un'altra posizione).

## Risultato ottenuto
Il dettaglio aperto resta nella **stessa posizione** della tabella e mostra un altro movimento.

## Test che fallisce
`react-web/test/TabellaMovimenti.test.tsx` › `BUG-R-01 · la riga espansa resta la stessa dopo il cambio di ordinamento`
