# BUG-R-02 · Cambiando conto restano i movimenti del conto precedente

**Segnalato da:** filiale di Bologna · **Priorità:** alta · **Progetto:** `react-web/` (percorso C)

## Passi per riprodurre
1. Apri il conto di Mario Rossi.
2. Nel menu **Conto** scegli Giulia Bianchi.

## Risultato atteso
Intestazione "Conto di Giulia Bianchi" e i movimenti di Giulia (ad esempio "Borsa di studio").

## Risultato ottenuto
L'intestazione e il saldo cambiano, ma la tabella mostra ancora i movimenti di Mario Rossi.

## Test che fallisce
`react-web/test/DettaglioConto.test.tsx` › `BUG-R-02 · cambiando conto mostra i movimenti del nuovo conto`
