# FR-002 · Esportazione dell'estratto conto in CSV

**Come** cliente **voglio** scaricare l'estratto conto in un file aperto correttamente da Excel in italiano.

Classe da completare: `it.workshop.banca.export.EsportatoreCsvEstratto#esporta(EstrattoConto estratto)` → restituisce il testo CSV.

## Formato

```
# Estratto conto IT69X9999901600100000000001 dal 01/03/2026 al 31/03/2026
data;descrizione;tipo;importo
02/03/2026;Bolletta luce;ADDEBITO;-45,90
05/03/2026;"Bonifico affitto; marzo";BONIFICO_USCITA;-350,00
...
;Saldo iniziale;;3097,00
;Saldo finale;;5080,10
```

## Criteri di accettazione

1. Prima riga: `# Estratto conto <IBAN> dal <dd/MM/yyyy> al <dd/MM/yyyy>`; seconda riga: intestazione `data;descrizione;tipo;importo`.
2. Una riga per movimento, **nell'ordine dell'estratto**: data `dd/MM/yyyy`, descrizione, nome del tipo (`ADDEBITO`, ...), importo.
3. Importi: 2 decimali, **virgola** decimale, segno `-` per i negativi, **nessun separatore delle migliaia** (es. `1234567,80`).
4. Descrizioni con `;`, `"` o a capo vanno tra virgolette doppie e le virgolette interne si raddoppiano (RFC 4180).
5. Ultime due righe: `;Saldo iniziale;;<importo>` e `;Saldo finale;;<importo>`.
6. Fine riga `\n`, anche dopo l'ultima riga.
7. `esporta(null)` → `IllegalArgumentException`.

## Verifica

```powershell
./scripts/verifica-lab.ps1 6      # equivale a: mvn -q test "-Dlab6=true" "-Dtest=EsportatoreCsvEstrattoTest"
```

## Estensione facoltativa

Comando della CLI demo `estratto <iban> <dal> <al>` che stampa il CSV (richiede FR-001).
