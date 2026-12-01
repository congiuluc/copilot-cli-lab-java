# FR-R-02 · Form del bonifico

**Come** cliente **voglio** compilare un bonifico con controlli chiari e accessibili **per** non sbagliare beneficiario o importo.

Progetto: `react-web/` (percorso C). Componente da completare: `src/componenti/FormBonifico.tsx` (oggi mostra "Funzione non ancora disponibile (FR-R-02)"). Le props `PropsFormBonifico` (`conto`, `onEseguito`) sono già pronte. Utilità già disponibili: `ibanValido` e `normalizzaIban` in `src/utilita/iban.ts`, `analizzaImporto` e `formattaImporto` in `src/utilita/importi.ts`, `api.inviaBonifico` in `src/api/client.ts`.

## Criteri di accettazione

### Campi (etichette esatte)

1. **IBAN beneficiario**, **Intestatario beneficiario**, **Importo (€)**, **Causale** (campi di testo), **Bonifico istantaneo** (casella di spunta), pulsante **Invia bonifico**.

### Validazione all'invio

2. IBAN non valido (formato o cifre di controllo) → `IBAN non valido`. IBAN uguale a quello del conto ordinante → `Il beneficiario deve essere diverso dall'ordinante`. Spazi e minuscole sono ammessi.
3. Intestatario vuoto → `Intestatario obbligatorio`.
4. Importo non interpretabile o non maggiore di zero → `Importo non valido`. Formati ammessi: `1234,56`, `1.234,56`, `1234.56`, `1234`.
5. Causale vuota → `Causale obbligatoria`; più di 140 caratteri → `Causale troppo lunga (max 140 caratteri)`.
6. Ogni campo con errore ha `aria-invalid="true"` e `aria-describedby` che punta al messaggio; il **focus** va sul primo campo con errore (nell'ordine dei campi).
7. Se c'è almeno un errore **non parte nessuna chiamata** all'API.

### Invio

8. Chiama `POST /api/bonifici` con `ibanOrdinante`, `ibanBeneficiario` normalizzato, `intestatarioBeneficiario` e `causale` senza spazi agli estremi, `importoCentesimi`, `istantaneo`.
9. Durante l'invio il pulsante è disabilitato e mostra `Invio in corso…`.
10. Esito positivo: messaggio con `role="status"` `Bonifico eseguito: commissione X €` (commissione restituita dall'API, formattata con `formattaImporto`), chiamata a `onEseguito(esito)` e form svuotato.
11. Errore dell'API (ad esempio `Saldo insufficiente`): messaggio con `role="alert"`, valori del form conservati, `onEseguito` non chiamato.

## Esempio (conto di Mario Rossi, STANDARD)

Bonifico istantaneo di 1.234,56 € verso un'altra banca → `Bonifico eseguito: commissione 2,47 €` (regole in [dominio.md](../dominio.md)).

## Verifica

**Windows (PowerShell)**

```powershell
PS> cd react-web
PS> $env:LAB_R6 = "true"; npm test -- FR-R-02; Remove-Item Env:LAB_R6
```

**Codespaces / Linux / macOS (bash)**

```bash
$ cd react-web
$ LAB_R6=true npm test -- FR-R-02
```

I test sono in `react-web/test/accettazione/FR-R-02.test.tsx`: 7 test, saltati finché `LAB_R6` non vale `true`.
