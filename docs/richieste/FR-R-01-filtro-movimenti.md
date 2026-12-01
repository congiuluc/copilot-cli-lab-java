# FR-R-01 · Filtro dei movimenti

**Come** cliente **voglio** filtrare i movimenti del conto per periodo, tipo e testo **per** trovare subito una spesa e vedere entrate e uscite del periodo.

Progetto: `react-web/` (percorso C). Hook da completare: `src/hook/useFiltroMovimenti.ts` (oggi lancia "FR-R-01 non ancora implementata"). Le interfacce `FiltroMovimenti` e `RisultatoFiltroMovimenti` e la costante `FILTRO_VUOTO` sono già pronte: non cambiarne la forma.

## Criteri di accettazione

### Hook `useFiltroMovimenti(movimenti)`

1. Restituisce `{ filtro, aggiorna, azzera, risultato, totali, errore }`. Il filtro iniziale è `FILTRO_VUOTO` e il risultato contiene tutti i movimenti.
2. `aggiorna(modifiche)` cambia solo i campi indicati; `azzera()` riporta a `FILTRO_VUOTO`.
3. `dal` e `al` sono date ISO **incluse**; una data vuota non pone limiti.
4. `tipo` uguale a `'TUTTI'` non filtra; altrimenti tiene solo i movimenti di quel tipo.
5. `testo` cerca nella descrizione **senza distinguere maiuscole e minuscole**; vuoto = nessun filtro.
6. I filtri si combinano (tutti devono essere soddisfatti). Il risultato mantiene l'ordine ricevuto.
7. **Totali** del risultato in centesimi: `entrateCentesimi` = somma degli importi positivi; `usciteCentesimi` = somma dei valori assoluti degli importi negativi (numero positivo).
8. Se `dal` è successiva ad `al`: risultato vuoto ed `errore` = `La data iniziale non può essere successiva alla data finale`; altrimenti `errore` è `null`.
9. L'elenco ricevuto non viene modificato.

### Interfaccia in `DettaglioConto`

10. Sopra la tabella dei movimenti ci sono i controlli con queste etichette: **Dal**, **Al** (campi data), **Tipo movimento** (select con `TUTTI` e i valori di `TIPI_MOVIMENTO`), **Cerca nella descrizione**, pulsante **Azzera filtri**.
11. La tabella mostra solo `risultato`; sotto i filtri compaiono entrate e uscite del periodo.
12. L'errore sul periodo è mostrato con `role="alert"`.

## Esempio (conto di Mario Rossi)

Dal 05/03/2026 al 31/03/2026 → movimenti 2, 3, 5, 6; entrate **2.500,00 €**, uscite **471,00 €**.

## Verifica

**Windows (PowerShell)**

```powershell
PS> cd react-web
PS> $env:LAB_R2 = "true"; npm test -- FR-R-01; Remove-Item Env:LAB_R2
```

**Codespaces / Linux / macOS (bash)**

```bash
$ cd react-web
$ LAB_R2=true npm test -- FR-R-01
```

I test sono in `react-web/test/accettazione/FR-R-01.test.tsx`: 9 test, saltati finché `LAB_R2` non vale `true`.
