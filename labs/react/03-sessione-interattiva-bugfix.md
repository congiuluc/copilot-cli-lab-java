# Lab R-3 · Sessione interattiva: tre bug di React

**Modulo del deck:** 4 · Sessione interattiva (slide "Nella sessione: contesto, modalità e comandi", "Esempio: una sessione di lavoro nel terminale", "Sessioni, worktree e collegamento con VS Code") · **Durata:** 25' · **Livello:** principiante

Bug: [BUG-R-01](../../docs/issues/BUG-R-01-dettaglio-dopo-ordinamento.md) · [BUG-R-02](../../docs/issues/BUG-R-02-movimenti-cambio-conto.md) · [BUG-R-03](../../docs/issues/BUG-R-03-sessione-bloccata.md)

## Cosa imparerai

- Correggere un bug partendo dal test che fallisce, senza modificare il test.
- Riconoscere tre errori classici di React: `key` instabile, dipendenze di `useEffect` mancanti, stale closure.
- Annullare una modifica indesiderata con `/rewind`, fare domande a lato con `/ask`, riprendere una sessione con `--resume`.
- Usare il lint come indizio e chiudere con test e lint puliti.

## Prima di iniziare

- [ ] Hai completato il [Lab R-2](02-plan-implement-verify-review.md) e fatto il commit.
- [ ] Hai chiuso la sessione precedente con `/exit`.
- [ ] Ricordi i 3 test falliti e il warning di lint del [Lab R-0](00-setup.md): sono i bug di oggi.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| `/rewind`, `/ask`, `--resume`, `/compact`, `/review` | ✓ | ✓ (funzioni della CLI GA) |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md).

## Passi

### 1. Crea il branch dei bug

**Perché:** i bug si correggono partendo da `main`, indipendentemente da FR-R-01.

**Dove:** nel terminale.

```powershell
PS> git switch main
PS> git switch -c fix/bug-r-01-03
```

**Cosa dovresti vedere:** `Switched to a new branch 'fix/bug-r-01-03'`. Le istruzioni del Lab R-1 ci sono già: le hai committate su `main`.

### 2. Avvia la sessione `bugfix-react`

**Perché:** le darai un nome per riprenderla al passo 8.

**Dove:** nel terminale.

```powershell
PS> copilot -n bugfix-react
```

**Cosa dovresti vedere:** il prompt di Copilot.

### 3. Correggi BUG-R-01 partendo dal test

**Perché:** il test descrive il comportamento giusto; il codice deve adeguarsi, non il contrario.

**Dove:** nel prompt di Copilot.

```text
> Il test "BUG-R-01 · la riga espansa resta la stessa dopo il cambio di ordinamento" in
  react-web/test/TabellaMovimenti.test.tsx fallisce (vedi @docs/issues/BUG-R-01-dettaglio-dopo-ordinamento.md).
  Trova la causa, correggi il componente senza modificare il test, esegui solo quel file di test
  con npm --prefix react-web test -- TabellaMovimenti e riassumi la modifica in 2 righe.
```

**Cosa dovresti vedere:** una richiesta di permesso per modificare `TabellaMovimenti.tsx` (sì), poi per eseguire `npm` (sì per la sessione va bene). La causa è `key={indice}`: dopo l'ordinamento React riusa lo stato della riga nella stessa **posizione**, non dello stesso movimento. I 5 test di `TabellaMovimenti` diventano verdi.

### 4. Controlla il diff

**Perché:** una correzione piccola deve avere un diff piccolo.

**Dove:** nel prompt di Copilot.

```text
> /diff
```

**Cosa dovresti vedere:** una sola riga cambiata: `key={indice}` diventa `key={movimento.id}` (e sparisce il parametro `indice` se non serve più). `Esc` per uscire.

### 5. Torna indietro con `/rewind`

**Perché:** impari ad annullare un turno che non ti piace, file compresi.

**Dove:** nel prompt di Copilot. Chiedi apposta una modifica che non vuoi tenere:

```text
> Converti TabellaMovimenti in un componente classe.
```

Rispondi sì, guarda il risultato con `/diff`, poi annulla:

```text
> /rewind
```

**Cosa dovresti vedere:** Copilot ripristina i file che quel turno aveva modificato (se chiede cosa ripristinare, scegli conversazione **e** file). Controlla:

```text
> !git diff --stat
```

Deve restare solo la correzione di BUG-R-01 (1 file, poche righe).

> [!WARNING]
> `/rewind` ripristina i file, ma non annulla comandi già eseguiti (per esempio un commit). Se il file non è tornato com'era, `!git restore react-web/src/componenti/TabellaMovimenti.tsx` lo riporta all'ultimo commit: in quel caso ripeti il passo 3.

### 6. Fai una domanda a lato con `/ask`

**Perché:** una domanda veloce che non entra nella cronologia della sessione.

**Dove:** nel prompt di Copilot.

```text
> /ask Perché disattivare la regola react-hooks/exhaustive-deps con eslint-disable è pericoloso? Rispondi in 3 righe.
```

**Cosa dovresti vedere:** tre righe sul rischio di usare valori vecchi o di non rieseguire l'effetto. La risposta non entra nella conversazione.

### 7. Correggi BUG-R-02

**Perché:** un bug di dipendenze: il commento nel codice dice una cosa sbagliata e il lint è stato zittito.

**Dove:** nel prompt di Copilot.

```text
> Correggi BUG-R-02 (@docs/issues/BUG-R-02-movimenti-cambio-conto.md) in @react-web/src/hook/useMovimenti.ts:
  dipendenze di useEffect complete, togli eslint-disable e il commento fuorviante.
  Esegui npm --prefix react-web test -- DettaglioConto.
```

**Cosa dovresti vedere:** nel diff le dipendenze passano da `[]` a `[iban]` e spariscono il commento e `eslint-disable-next-line`. La variabile `annullato` nella cleanup c'era già: ora serve davvero, perché scarta la risposta di un conto già lasciato. I test di `DettaglioConto` sono verdi.

### 8. Esci e riprendi la sessione

**Perché:** puoi chiudere il terminale e ripartire più tardi con tutta la conversazione.

**Dove:** prima nel prompt di Copilot, poi nel terminale.

```text
> /exit
```

```powershell
PS> copilot --resume=bugfix-react
```

```text
> Riassumi cosa abbiamo corretto finora e cosa manca.
```

**Cosa dovresti vedere:** Copilot ricorda BUG-R-01 e BUG-R-02 e indica che manca BUG-R-03. `--resume` senza valore apre il selettore; `--continue` riprende la più recente. Riprendere la conversazione non cambia branch: controlla `!git status`.

### 9. Usa il lint come indizio per BUG-R-03

**Perché:** il warning del Lab R-0 indica proprio la causa del terzo bug.

**Dove:** nel prompt di Copilot.

```text
> Esegui npm --prefix react-web run lint, spiegami il warning e collegalo a
  @docs/issues/BUG-R-03-sessione-bloccata.md. Poi correggi ScadenzaSessione senza aggiungere secondi
  alle dipendenze dell'effetto (l'intervallo deve partire una sola volta) ed esegui npm --prefix react-web test -- ScadenzaSessione.
```

**Cosa dovresti vedere:** la spiegazione della **stale closure**: la funzione dell'intervallo vede sempre `secondi = 300` e imposta ogni volta 299, quindi il timer resta a 4:59. La correzione usa la forma funzionale `setSecondi(s => s - 1)` (o equivalente); il warning sparisce e i test di `ScadenzaSessione` sono verdi.

> [!TIP]
> Prompt di riserva se Copilot aggiunge `secondi` alle dipendenze: `Così l'intervallo viene ricreato ogni secondo. Usa l'aggiornamento funzionale di setSecondi e lascia le dipendenze vuote.`

### 10. Fai la review

**Perché:** un secondo sguardo sulle modifiche di tutto il lab.

**Dove:** nel prompt di Copilot.

```text
> /review
```

**Cosa dovresti vedere:** osservazioni su `TabellaMovimenti`, `useMovimenti` e `ScadenzaSessione`, oppure nessun problema rilevante.

### 11. Verifica e fai il commit

**Perché:** chiudi il lab solo con tutti i test verdi e il lint pulito.

**Dove:** nel prompt di Copilot.

```text
> Esegui npm --prefix react-web test e npm --prefix react-web run lint e distingui test superati, falliti e saltati.
```

**Cosa dovresti vedere:** `Tests  35 passed | 16 skipped (51)` e il lint senza warning. Poi:

```text
> !git add react-web/src && git commit -m "Fix BUG-R-01, BUG-R-02, BUG-R-03"
```

## Verifica finale

- [ ] `npm --prefix react-web test` non ha test falliti e sai spiegare i 16 saltati.
- [ ] `npm --prefix react-web run lint` non segnala né errori né warning.
- [ ] Il diff tocca solo `TabellaMovimenti.tsx`, `useMovimenti.ts` e `ScadenzaSessione.tsx` ed è nel commit (`!git log --oneline -1 --stat`).
- [ ] Sai spiegare con parole tue i tre bug e distinguere `/rewind` da un ripristino Git.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| BUG-R-01 resta rosso | `key` con indice o con un valore non univoco (per esempio la data) | chiedi di usare `movimento.id` |
| BUG-R-02 passa ma compare un warning di lint | dipendenze incomplete o `eslint-disable` rimasto | chiedi di togliere `eslint-disable` e completare le dipendenze |
| il timer di BUG-R-03 scende di due secondi alla volta | intervallo creato due volte senza cleanup (StrictMode) | chiedi di restituire `clearInterval` dalla funzione di cleanup |
| BUG-R-03 corretto con `[secondi]` nelle dipendenze | funziona, ma ricrea l'intervallo ogni secondo | prompt di riserva del passo 9 |
| Copilot ha modificato un test | vincolo non rispettato | `/rewind`, poi ripeti il prompt con "senza modificare il test" |
| `--resume=bugfix-react` non trova la sessione | nome diverso | `copilot --resume` e scegli dall'elenco |

## Se sei rimasto indietro

Il branch `soluzioni` contiene i tre file corretti. Esci da Copilot con `/exit` e copiali:

```powershell
PS> git fetch origin
PS> git checkout origin/soluzioni -- react-web/src/componenti/TabellaMovimenti.tsx react-web/src/hook/useMovimenti.ts react-web/src/componenti/ScadenzaSessione.tsx
PS> git commit -m "Fix BUG-R-01, BUG-R-02, BUG-R-03 (da soluzioni)"
```

## Per approfondire

- [React: rendere le liste e scegliere la key](https://react.dev/learn/rendering-lists)
- [React: sincronizzare con gli effetti](https://react.dev/learn/synchronizing-with-effects)
- [React: aggiornare lo stato in base al precedente](https://react.dev/reference/react/useState#updating-state-based-on-the-previous-state)

## Extra per chi finisce prima

- `/compact focus sui bug corretti` e poi `/context`: confronta l'uso del contesto prima e dopo.
- Chiedi a Copilot di proporre 3 commit separati, uno per bug, e di eseguirli con il tuo permesso.
- Chiedi un test che dimostri che `useMovimenti` ignora una risposta lenta del conto precedente (MSW con `delay`).
