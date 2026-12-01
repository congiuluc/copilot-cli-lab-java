# Regole di dominio della Banca Demo

> Regole **fittizie**, pensate per il workshop. Non rappresentano condizioni reali.

## Conti

| Tipo | Per chi |
|---|---|
| STANDARD | conto base |
| PREMIUM | professionisti e aziende |
| GIOVANI | clienti fino a 30 anni |

## IBAN

- Si accettano solo IBAN **italiani**: 27 caratteri, prefisso `IT`, cifre di controllo valide (ISO 13616, mod 97). Il CIN non viene verificato.
- L'IBAN può arrivare **con spazi o in minuscolo** (copiato dall'home banking): va normalizzato (niente spazi, maiuscolo) prima di validarlo e di cercare il conto.
- Gli IBAN della Banca Demo hanno ABI `99999`.

## Bonifici

1. L'importo deve essere positivo e avere al massimo 2 decimali.
2. Ordinante e beneficiario devono essere IBAN validi e diversi.
3. Il conto ordinante deve esistere.
4. Il saldo deve coprire **importo + commissione**.
5. Se il beneficiario è un cliente della Banca Demo è un **giroconto**: gratuito e accreditato subito al beneficiario.
6. Si registrano i movimenti: uscita (importo negativo), commissione (se > 0), entrata sul conto del beneficiario (solo giroconto).

## Commissioni (bonifici verso altre banche)

Tutti gli importi sono `BigDecimal` con 2 decimali. Gli arrotondamenti si fanno **al centesimo, metà per eccesso** (`RoundingMode.HALF_UP`). Mai `double` per gli importi.

### Bonifico ordinario

| Tipo conto | Commissione |
|---|---|
| STANDARD | 1,00 € |
| PREMIUM | gratuito |
| GIOVANI | gratuito fino a **5.000,00 € inclusi**; oltre: 0,50 € |

### Bonifico istantaneo

- 0,2% dell'importo, arrotondato al centesimo (HALF_UP);
- minimo 0,50 €, massimo 5,00 €;
- PREMIUM: sconto del 50% sulla commissione così calcolata, arrotondato al centesimo (HALF_UP);
- GIOVANI: come STANDARD.

Esempi: 1.234,56 € → 2,47 € · 1.002,50 € → 2,01 € · 100,00 € → 0,50 € (minimo) · 10.000,00 € → 5,00 € (massimo), PREMIUM 2,50 €.

## Banca Demo Web (percorso C)

Il front-end React in `react-web/` usa le stesse regole e gli stessi dati di fantasia, con alcune differenze tecniche:

- gli importi sono **interi in centesimi** (`saldoCentesimi`, `importoCentesimi`): mai numeri decimali per i calcoli; `formattaImporto` produce `1.234,56 €`;
- non c'è un back-end: le API (`GET /api/conti`, `GET /api/conti/:iban`, `GET /api/conti/:iban/movimenti`, `POST /api/bonifici`) sono simulate con **MSW** in `src/mocks/`, sia nel browser (`npm run dev`) sia nei test;
- `POST /api/bonifici` calcola la commissione con le regole sopra (giroconto gratuito), risponde `201` con `{ id, commissioneCentesimi, giroconto }`, `422` con `Saldo insufficiente` se il saldo non copre importo + commissione; non registra movimenti;
- i movimenti dimostrativi sono quelli di `movimenti.csv` più il movimento 12 di Giulia Bianchi, un bonifico in entrata la cui causale arriva da una banca esterna e **non è controllata** (serve al Lab R-4).
