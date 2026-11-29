# BUG-102 · Commissione del bonifico istantaneo arrotondata male

**Segnalato da:** ufficio reclami · **Priorità:** alta

## Passi per riprodurre
1. Bonifico istantaneo da **1.234,56 €** da un conto STANDARD → commissione mostrata **2,46 €**.
2. Bonifico istantaneo da **1.002,50 €** → commissione mostrata **2,00 €**.

## Risultato atteso
0,2% arrotondato al centesimo con metà per eccesso: **2,47 €** e **2,01 €** (vedi `docs/dominio.md`).

## Note
Nel calcolo compare un `double`. Per gli importi il progetto usa solo `BigDecimal`.

## Test che falliscono
`CalcolatoreCommissioniTest.istantaneoArrotondaAlCentesimo`, `CalcolatoreCommissioniTest.istantaneoArrotondaMetaCentesimoPerEccesso`
