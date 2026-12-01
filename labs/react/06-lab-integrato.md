# Lab R-6 · Lab integrato: FR-R-02 dal piano alla pull request

**Modulo del deck:** 7 · Lab integrato e chiusura (slide "Prompt efficaci", "Sessioni, contesto e AI credits", "Plan, Autopilot e Fleet") · **Durata:** 30' · **Livello:** principiante

Requisito: [FR-R-02 · Form del bonifico](../../docs/richieste/FR-R-02-form-bonifico.md). I test di accettazione non dipendono da FR-R-01.

## Cosa imparerai

- Mettere insieme tutto il metodo: piano, implementazione, verifica, review, consegna.
- Lasciare lavorare Copilot in **autopilot** con un tetto di AI credits.
- Verificare un form React con test, lint, build e, se vuoi, nel browser.
- Fare una review a due livelli: `/review` e l'agente `revisore-react` del Lab R-5.

## Prima di iniziare

- [ ] Hai completato il [Lab R-5](05-automazione-e-personalizzazione.md): sei sul branch `fix/bug-r-01-03` con le correzioni e le personalizzazioni in `.github/`.
- [ ] Nessuna sessione di Copilot è aperta (`/exit`) e `git status` non mostra modifiche in sospeso.
- [ ] Hai letto gli 11 criteri di accettazione di [FR-R-02](../../docs/richieste/FR-R-02-form-bonifico.md).

> [!NOTE]
> Puoi partire anche da `main`: i 7 test di FR-R-02 passano lo stesso, ma `npm --prefix react-web test` mostrerà ancora i 3 test falliti del Lab R-3 e l'agente `revisore-react` non ci sarà.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| Istruzioni, agenti, skill, hook, MCP nella CLI | ✓ | ✓ (funzioni della CLI GA) |
| Autopilot e `/autopilot ... --max-ai-credits` | ✓ | ✓ (funzioni della CLI GA) |
| `/pr` (pull request dalla CLI) | ✓ | non documentato |
| `/delegate` (cloud agent) | ✓ | ✓ |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md).

## Passi

### 1. Crea il branch

**Perché:** FR-R-02 è una nuova funzione: lavori su un ramo dedicato, partendo dalle correzioni dei lab precedenti.

**Dove:** nel terminale.

```powershell
PS> git switch -c feature/fr-r-02-bonifico
```

**Cosa dovresti vedere:** `Switched to a new branch 'feature/fr-r-02-bonifico'`.

### 2. Avvia la sessione `fr-r-02`

**Perché:** una sessione con nome si riprende con `copilot --resume=fr-r-02`.

**Dove:** nel terminale.

```powershell
PS> copilot -n fr-r-02 --allow-tool='shell(npm:*)' --max-ai-credits 20
```

**Cosa dovresti vedere:** il prompt di Copilot. Comandi e scorciatoie: [cheatsheet](../../corso/cheatsheet-copilot-cli.md).

**Leggi i parametri:** `-n` dà un nome alla sessione; `--allow-tool='shell(npm:*)'` autorizza npm (che esegue gli script del progetto, quindi solo su un repository fidato); l'hook del Lab R-4 continua a negare `npm install <pacchetto>` e `npm publish`. `--max-ai-credits 20` è un limite morbido, non un budget economico rigido: concorda il valore con il trainer.

### 3. Chiedi un piano con il criterio di verifica

**Perché:** prompt = compito + vincoli + verifica. Il piano lo controlli tu prima di dare autonomia a Copilot.

**Dove:** nel prompt di Copilot.

```text
> /plan Implementa FR-R-02 (@docs/richieste/FR-R-02-form-bonifico.md) in
  @react-web/src/componenti/FormBonifico.tsx usando le utilità già presenti.
  Rispetta le istruzioni del repository, nessuna nuova dipendenza.
  Verifica: test di accettazione FR-R-02 con LAB_R6=true, poi npm --prefix react-web test, run lint e run build.
```

**Cosa dovresti vedere:** un piano che copre le etichette esatte dei campi, i messaggi di errore, `aria-invalid` e `aria-describedby`, il **focus sul primo campo con errore**, nessuna chiamata all'API con errori, il pulsante disabilitato con `Invio in corso…`, l'esito con `role="status"` e gli errori dell'API con `role="alert"`. Se manca un punto, scrivilo:

```text
> Nel piano manca il criterio 6: il focus deve andare sul primo campo con errore, nell'ordine dei campi.
  Aggiorna il piano.
```

Non accettare ancora il piano: passa al passo 4.

### 4. Lascia lavorare l'autopilot con un tetto di spesa

**Perché:** in **autopilot** Copilot continua da solo fino all'obiettivo; il tetto di AI credits limita il costo.

**Dove:** nel prompt di Copilot. La variabile `LAB_R6` va indicata nella sintassi della shell che usi.

**Windows (PowerShell)**

```text
> /autopilot Implementa il piano e fai passare i test di FR-R-02 eseguendo
  $env:LAB_R6 = "true"; npm --prefix react-web test -- FR-R-02 --max-ai-credits 20
```

**Codespaces / Linux / macOS (bash)**

```text
> /autopilot Implementa il piano e fai passare i test di FR-R-02 eseguendo
  LAB_R6=true npm --prefix react-web test -- FR-R-02 --max-ai-credits 20
```

**Cosa dovresti vedere:** Copilot modifica `FormBonifico.tsx`, esegue i test e corregge i fallimenti. In autopilot le richieste di strumenti non autorizzati possono essere negate: se manca un permesso, torna in standard e approva solo l'azione necessaria. Non aggiungere `--allow-all` per sbloccare tutto.

**Alternativa guidata:** accetta il piano scegliendo l'implementazione in modalità standard, oppure torna in standard con `Shift+Tab` e scrivi `Implementa il piano, fermati dopo i test e mostrami il diff`.

> [!TIP]
> Vuoi fermarlo? Premi `Esc` (due volte interrompe il turno). Se il risultato non ti piace, `/rewind` annulla l'ultimo turno e ripristina i file.

### 5. Verifica con test, lint e build

**Perché:** decidono i test, non l'autopilot. Il lint con `jsx-a11y` e la build TypeScript trovano problemi che i test non vedono.

**Dove:** in un secondo terminale nella stessa cartella.

**Windows (PowerShell)**

```powershell
PS> $env:LAB_R6 = "true"; npm --prefix react-web test -- FR-R-02; Remove-Item Env:LAB_R6
PS> npm --prefix react-web test
PS> npm --prefix react-web run lint
PS> npm --prefix react-web run build
```

**Codespaces / Linux / macOS (bash)**

```bash
$ LAB_R6=true npm --prefix react-web test -- FR-R-02
$ npm --prefix react-web test
$ npm --prefix react-web run lint
$ npm --prefix react-web run build
```

**Cosa dovresti vedere:** i **7 test** di FR-R-02 eseguiti e verdi; poi la suite base senza test falliti (i test di accettazione non abilitati restano saltati), il lint senza errori né warning e la build completata. Con l'helper facoltativo fai tutto in un colpo: `./scripts/verifica-lab-react.ps1 6` oppure `bash scripts/verifica-lab-react.sh 6`.

Se un test fallisce, dai a Copilot il nome:

```text
> Il test "segnala tutti i campi obbligatori, sposta il focus sul primo errore e non invia" di FR-R-02
  fallisce. Trova la causa confrontando il codice con @docs/richieste/FR-R-02-form-bonifico.md. Non modificare il test.
```

Facoltativo: apri <http://localhost:5173>, scegli il conto di Mario Rossi → **Nuovo bonifico** e invia un bonifico istantaneo di `1.234,56` verso `IT60X0542811101000000123456`. Atteso: `Bonifico eseguito: commissione 2,47 €`. Con il server MCP del Lab R-5 puoi chiederlo a Copilot.

### 6. Fai la review a due livelli

**Perché:** prima l'agente di code review generico, poi il tuo agente React in sola lettura.

**Dove:** nel prompt di Copilot, poi nel secondo terminale.

```text
> /review
```

**Cosa dovresti vedere:** osservazioni su `FormBonifico`, oppure nessun problema rilevante. Poi nel secondo terminale:

```powershell
PS> copilot --agent revisore-react -p "Rivedi react-web/src/componenti/FormBonifico.tsx rispetto a docs/richieste/FR-R-02-form-bonifico.md e segnala solo problemi reali." --allow-all-tools -s
```

**Cosa dovresti vedere:** un breve report con tabella finale. L'agente può solo leggere e cercare (`tools: ["read", "search"]`), per questo `--allow-all-tools` non gli permette di modificare file.

### 7. Consegna: commit e pull request

**Perché:** il lavoro è finito solo quando è condiviso.

**Dove:** nel prompt di Copilot.

```text
> !git add react-web/src && git commit -m "FR-R-02: form del bonifico"
```

**Cosa dovresti vedere:** git conferma il commit. Senza repository su GitHub **fermati qui**. Con GitHub, pubblica il branch e apri la pull request:

```text
> !git push -u origin feature/fr-r-02-bonifico
```

```text
> /pr
```

**Cosa dovresti vedere:** se Copilot propone di creare la pull request, conferma e controlla che la descrizione segua `.github/pull_request_template.md`. In alternativa aprila dalla pagina del repository su GitHub.

### 8. Salva e rileggi la sessione

**Perché:** rileggere la sessione ti mostra dove hai perso tempo e crediti.

**Dove:** nel prompt di Copilot.

```text
> /usage
```

```text
> /share
```

**Cosa dovresti vedere:** con `/usage` le statistiche della sessione; con `/share` scegli il file Markdown e, se chiede un nome, usa `sessione-fr-r-02.md` (git lo ignora). Rileggi: quanti turni, quante correzioni, quanti crediti?

## Verifica finale

- [ ] Il comando mirato mostra 7 test di FR-R-02 verdi, non saltati.
- [ ] La suite base non ha test falliti; lint e build sono puliti.
- [ ] Hai fatto `/review` e la review con `revisore-react`.
- [ ] Hai una pull request oppure un commit su `feature/fr-r-02-bonifico`.

**Prova tu:** spiega quando preferiresti il flusso guidato all'autopilot e confronta `/usage` con un collega.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| i 7 test risultano saltati | `LAB_R6` non impostata nella stessa riga o nello stesso terminale | ricopia il comando del passo 5 per la tua shell |
| un test non trova un campo | etichetta diversa da quella del criterio 1 | chiedi di usare le etichette esatte di FR-R-02 |
| fallisce il test del focus | focus non spostato o spostato sull'ultimo campo con errore | chiedi di applicare il criterio 6 con un `ref` per campo |
| il lint segnala `jsx-a11y/label-has-associated-control` | `label` senza `htmlFor` o campo senza `id` | chiedi di associare ogni etichetta al suo campo |
| la suite base mostra 3 test falliti | branch creato da `main` senza le correzioni del Lab R-3 | segui "Se sei rimasto indietro" del [Lab R-3](03-sessione-interattiva-bugfix.md) |
| Copilot vuole installare una libreria di form | l'hook del Lab R-4 la nega | va bene così: il requisito chiede nessuna nuova dipendenza |
| `git push` o `/pr` falliscono | repository non su GitHub o permessi mancanti | fermati al commit |
| l'autopilot si ferma prima della fine | tetto di AI credits raggiunto | controlla con `/usage`, poi continua in modalità standard |

## Se sei rimasto indietro

Il branch `soluzioni` contiene FR-R-02 completa. Copia il componente e verifica:

```powershell
PS> git fetch origin
PS> git checkout origin/soluzioni -- react-web/src/componenti/FormBonifico.tsx
PS> git commit -m "FR-R-02 (da soluzioni)"
```

Poi esegui i comandi del passo 5.

## Per approfondire

- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [React: reagire all'input con lo stato](https://react.dev/learn/reacting-to-input-with-state)
- [WAI: moduli accessibili e messaggi di errore](https://www.w3.org/WAI/tutorials/forms/notifications/)

## Extra per chi finisce prima

- `/delegate Aggiungi al form del bonifico un riepilogo da confermare prima dell'invio, con test`: Copilot cloud agent apre una pull request. Serve il repository su GitHub con la policy "Copilot in the cloud".
- `/fleet` su due attività indipendenti: test di `useConti` e correzione di `aria-expanded` nei pulsanti **Dettagli**.
- Con il server MCP Playwright, chiedi di inviare un bonifico con l'IBAN sbagliato e di dirti dove finisce il focus.
