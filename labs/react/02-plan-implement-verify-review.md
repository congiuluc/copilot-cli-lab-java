# Lab R-2 · Plan → Implement → Verify → Review (FR-R-01)

**Modulo del deck:** 3 · Metodo di lavoro (slide "Come lavora un agente", "Il workflow: Plan → Implement → Verify → Review", "Esempi: prompt per l'agente con verifica") · **Durata:** 20' · **Livello:** principiante

Requisito: [FR-R-01 · Filtro dei movimenti](../../docs/richieste/FR-R-01-filtro-movimenti.md)

## Cosa imparerai

- Chiedere un piano con `/plan` e correggerlo **prima** che Copilot scriva codice.
- Far implementare un **custom hook** e un componente approvando le richieste di permesso.
- Attivare i test di accettazione con una variabile d'ambiente e aggiungere due test tuoi.
- Rivedere le modifiche con `/diff` e `/review` prima del commit.

## Prima di iniziare

- [ ] Hai completato il [Lab R-1](01-capire-il-codebase.md): le istruzioni `react-web.instructions.md` sono nel commit.
- [ ] Hai chiuso la sessione precedente con `/exit` e `git status` non mostra modifiche in sospeso.
- [ ] Hai letto i criteri di [FR-R-01](../../docs/richieste/FR-R-01-filtro-movimenti.md), in particolare 3, 7 e 8.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| `/plan`, `/diff`, `/review`, sessioni con nome | ✓ | ✓ (funzioni della CLI GA) |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md).

## Passi

### 1. Crea il branch

**Perché:** lavori su un ramo separato, così `main` resta pulito.

**Dove:** nel terminale.

```powershell
PS> git switch -c feature/fr-r-01-filtro
```

**Cosa dovresti vedere:** `Switched to a new branch 'feature/fr-r-01-filtro'`.

### 2. Avvia una sessione con nome

**Perché:** con un nome ritrovi la sessione più tardi (`copilot --resume=fr-r-01`).

**Dove:** nel terminale, nella root del repository.

```powershell
PS> copilot -n fr-r-01
```

**Cosa dovresti vedere:** il prompt di Copilot. `-n` (`--name`) identifica la conversazione, **non** crea un branch Git.

### 3. Chiedi un piano con `/plan`

**Perché:** in **plan mode** Copilot analizza e propone i passi senza modificare file. Correggere un piano costa meno che correggere codice.

**Dove:** nel prompt di Copilot.

```text
> /plan Implementa FR-R-01 descritta in @docs/richieste/FR-R-01-filtro-movimenti.md:
  completa @react-web/src/hook/useFiltroMovimenti.ts, crea il componente react-web/src/componenti/FiltroMovimenti.tsx
  e usalo in @react-web/src/componenti/DettaglioConto.tsx.
  Vincoli: non cambiare la forma di FiltroMovimenti, FILTRO_VUOTO e RisultatoFiltroMovimenti; nessuna dipendenza nuova;
  non modificare i test esistenti. Verifica: test di accettazione FR-R-01 con LAB_R2=true, poi npm run lint.
```

**Cosa dovresti vedere:** Copilot legge i file (può chiedere il permesso) e mostra un piano numerato, poi chiede come procedere. **Non accettare ancora.**

> [!TIP]
> Il plan mode si attiva anche con `Shift+Tab`, che cicla standard → plan → autopilot.

### 4. Controlla il piano prima di approvarlo

**Perché:** è qui che si scoprono gli errori tipici del modello.

**Dove:** nel prompt di Copilot.

Il piano deve:

- calcolare `risultato`, `totali` ed `errore` con `useMemo` a partire da `movimenti` e `filtro`, **senza ordinare o modificare** l'elenco ricevuto;
- trattare `dal` e `al` come **incluse** (le date ISO `AAAA-MM-GG` si confrontano anche come stringhe);
- calcolare le uscite come **numero positivo** in centesimi;
- restituire un risultato vuoto ed `errore` quando `dal` è successiva ad `al`;
- mostrare i controlli con le **etichette esatte** del criterio 10 e l'errore con `role="alert"`.

Se manca qualcosa, correggi il piano con un messaggio. Prompt di riserva:

```text
> Nel piano manca il criterio 8: se dal è successiva ad al il risultato è vuoto ed errore vale
  "La data iniziale non può essere successiva alla data finale". Aggiorna il piano.
```

```text
> Il piano ordina i movimenti: il criterio 6 chiede di mantenere l'ordine ricevuto e il 9 di non modificare l'elenco. Correggi.
```

**Cosa dovresti vedere:** un piano aggiornato che copre tutti i punti.

### 5. Approva il piano e lascia implementare

**Perché:** ora Copilot scrive il codice seguendo il piano che hai controllato.

**Dove:** nel prompt di Copilot. Accetta il piano dal menu; se il menu non compare, torna in modalità standard con `Shift+Tab` e scrivi `Implementa il piano.`

**Cosa dovresti vedere:** richieste di permesso per modificare `useFiltroMovimenti.ts` e `DettaglioConto.tsx` e per creare `FiltroMovimenti.tsx` (rispondi sì), poi per eseguire `npm` (puoi scegliere sì per la sessione). Copilot riporta l'esito.

> [!IMPORTANT]
> Se Copilot vuole modificare un file in `react-web/test/` o `package.json`, rispondi **no** e ricordagli il vincolo. Se una modifica è già stata applicata, `/rewind` annulla l'ultimo turno.

### 6. Verifica con i test di accettazione

**Perché:** il giudizio finale lo danno i test, non la risposta di Copilot.

**Dove:** in un secondo terminale nella root del repository (oppure con `!` dentro Copilot, ma la variabile va impostata nella stessa riga).

**Windows (PowerShell)**

```powershell
PS> $env:LAB_R2 = "true"; npm --prefix react-web test -- FR-R-01; Remove-Item Env:LAB_R2
```

**Codespaces / Linux / macOS (bash)**

```bash
$ LAB_R2=true npm --prefix react-web test -- FR-R-01
```

**Cosa dovresti vedere:** `Tests  9 passed (9)` per `test/accettazione/FR-R-01.test.tsx`, **nessun test saltato**.

**Leggi i parametri:** `LAB_R2=true` attiva i test di questa richiesta (senza, risultano `skipped`); `-- FR-R-01` passa a Vitest un filtro sul nome del file. In PowerShell `Remove-Item Env:LAB_R2` toglie la variabile, che altrimenti resterebbe attiva nel terminale.

Se qualcosa fallisce, dai a Copilot **il nome del test**:

```text
> Il test "segnala un periodo non valido e non mostra movimenti" di FR-R-01 fallisce. Trova la causa
  confrontando il codice con @docs/richieste/FR-R-01-filtro-movimenti.md. Non modificare il test.
```

Poi controlla in un'unica esecuzione lint e tipi:

```powershell
PS> npm --prefix react-web run typecheck
PS> npm --prefix react-web run lint
```

**Cosa dovresti vedere:** nessun errore; resta solo il warning del Lab R-0 (BUG-R-03).

### 7. Guarda il filtro nel browser

**Perché:** i test controllano il comportamento, tu controlli che l'interfaccia abbia senso.

**Dove:** nel browser su http://localhost:5173 (se il server di `npm run dev` è spento, riavvialo in un secondo terminale).

Apri il conto di **Mario Rossi** e imposta **Dal** 05/03/2026 e **Al** 31/03/2026.

**Cosa dovresti vedere:** 4 movimenti; entrate **2.500,00 €** e uscite **471,00 €**. Con **Dal** successiva ad **Al** compare il messaggio di errore e la tabella è vuota.

### 8. Aggiungi due test tuoi

**Perché:** i test di accettazione non coprono tutto; Copilot ti aiuta a scrivere i casi limite.

**Dove:** nel prompt di Copilot.

```text
> Aggiungi react-web/test/useFiltroMovimenti.casiLimite.test.ts con due casi non coperti:
  un tipo senza movimenti dà risultato vuoto e totali a zero; il testo trova anche una parola a metà descrizione.
  Usa renderHook di Testing Library e i dati di src/mocks/dati.ts. Esegui solo questo file e riporta il risultato.
```

**Cosa dovresti vedere:** il nuovo file con 2 test dai nomi in italiano, eseguiti e verdi. Questo file non dipende da `LAB_R2`: si esegue sempre.

### 9. Rivedi con `/diff` e `/review`

**Perché:** leggi tu ogni riga, poi chiedi un secondo parere all'agente di code review.

**Dove:** nel prompt di Copilot.

```text
> /diff
```

**Cosa dovresti vedere:** `useFiltroMovimenti.ts`, `DettaglioConto.tsx`, il nuovo `FiltroMovimenti.tsx` e il tuo file di test. Poi:

```text
> /review
```

**Cosa dovresti vedere:** osservazioni (per esempio su `useMemo` o sulle etichette), oppure nessun problema rilevante. Valuta tu cosa accettare.

### 10. Fai il commit

**Perché:** salvi FR-R-01 sul branch.

**Dove:** nel prompt di Copilot.

```text
> !git add react-web && git commit -m "FR-R-01: filtro dei movimenti"
```

**Cosa dovresti vedere:** git conferma un commit con 4 file.

## Verifica finale

- [ ] Il comando del passo 6 mostra 9 test di FR-R-01 verdi, non saltati.
- [ ] Il tuo file di casi limite ha 2 test verdi.
- [ ] Typecheck e lint non hanno errori; il diff tocca solo i file attesi ed è nel commit.

**Prova tu:** esegui `npm --prefix react-web test` **senza** variabile e spiega perché vedi ancora 3 test falliti e 16 saltati.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| fallisce "filtra per periodo con date incluse" | confronto con `<` invece di `<=`, oppure date convertite con fuso orario | chiedi di confrontare le stringhe ISO con date incluse (criterio 3) |
| fallisce "non modifica l'elenco ricevuto" | `sort` o `reverse` sull'array originale | chiedi di non ordinare e di lavorare su copie (criteri 6 e 9) |
| i totali delle uscite sono negativi | somma degli importi negativi senza valore assoluto | criterio 7 |
| i test risultano `skipped` | variabile `LAB_R2` non impostata nella stessa riga o nello stesso terminale | ripeti il comando del passo 6 |
| il test dell'interfaccia non trova un campo | etichetta diversa da quella richiesta | usa le etichette esatte del criterio 10 |
| Copilot ha modificato un test di accettazione | vincolo ignorato | `/rewind`, oppure `!git restore react-web/test/accettazione` |

## Se sei rimasto indietro

Il branch `soluzioni` contiene FR-R-01 completa. Esci da Copilot e copia i tre file:

```powershell
PS> git fetch origin
PS> git checkout origin/soluzioni -- react-web/src/hook/useFiltroMovimenti.ts react-web/src/componenti/FiltroMovimenti.tsx react-web/src/componenti/DettaglioConto.tsx
PS> git commit -m "FR-R-01 (da soluzioni)"
```

Poi esegui il comando del passo 6.

## Per approfondire

- [React: riutilizzare la logica con i custom hook](https://react.dev/learn/reusing-logic-with-custom-hooks)
- [Testing Library: renderHook](https://testing-library.com/docs/react-testing-library/api/#renderhook)
- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)

## Extra per chi finisce prima

- Chiedi a Copilot di spiegare perché `useMemo` qui è utile e quando invece sarebbe superfluo.
- Prova `copilot --plan -n prova-autopilot` su un compito piccolo (per esempio un pulsante "Solo uscite" nel filtro) su un branch di prova e confronta con il flusso guidato.
