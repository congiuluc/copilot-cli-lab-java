# FR-001 · Estratto conto per periodo

**Come** cliente **voglio** l'estratto conto di un periodo **per** controllare entrate, uscite e saldi.

Classe da completare: `it.workshop.banca.servizi.EstrattoContoService#genera(String iban, LocalDate dal, LocalDate al)`
Modello già pronto: `it.workshop.banca.model.EstrattoConto` (non modificarlo).

## Criteri di accettazione

1. `dal` e `al` sono obbligatori; `dal` non può essere successiva ad `al` → `IllegalArgumentException`.
2. Il periodo massimo è di **366 giorni**, estremi inclusi → altrimenti `IllegalArgumentException`.
3. Conto inesistente → `BancaException` con codice `CONTO_NON_TROVATO`.
4. L'estratto contiene i movimenti del conto con data **compresa tra `dal` e `al` (estremi inclusi)**, ordinati per **data crescente** e, a parità di data, per **id crescente**. Il repository restituisce i movimenti in ordine di inserimento, non ordinati.
5. **Saldo iniziale** = saldo attuale del conto − somma degli importi di tutti i movimenti con data ≥ `dal` (compresi quelli successivi ad `al`).
6. **Totale entrate** = somma degli importi positivi del periodo; **totale uscite** = somma dei valori assoluti degli importi negativi del periodo (numero positivo).
7. **Saldo finale** = saldo iniziale + entrate − uscite.
8. Periodo senza movimenti: lista vuota, saldo iniziale = saldo finale, totali a zero.

## Esempio (dati di `src/main/resources/dati`, conto di Mario Rossi, saldo attuale 5.000,00 €)

Periodo 01/03/2026 – 31/03/2026 → 5 movimenti (id 4, 3, 5, 2, 6), saldo iniziale **3.097,00**, entrate **2.500,00**, uscite **516,90**, saldo finale **5.080,10**.

## Verifica

```powershell
./scripts/verifica-lab.ps1 2      # equivale a: mvn -q test "-Dlab2=true" "-Dtest=EstrattoContoServiceTest"
```
