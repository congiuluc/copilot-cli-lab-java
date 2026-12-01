# Lab R-1 · Capire il codebase React

**Modulo del deck:** 2 · Capire il codebase (slide "Quale comando CLI per quale compito", "Nella sessione: contesto, modalità e comandi", "Modelli in Copilot") · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Dare a Copilot il contesto giusto con `@file`, `@cartella` e `#numero`.
- Esplorare il progetto in sola lettura limitando gli strumenti con `--available-tools`.
- Distinguere `!comando` (lo esegui tu) da un comando eseguito da Copilot (l'output entra nel contesto).
- Scrivere istruzioni per percorso (`applyTo: "react-web/**"`) e documentare l'architettura, rivedendo il diff prima del commit.

## Prima di iniziare

- [ ] Hai completato il [Lab R-0](00-setup.md): 3 test falliti attesi e `/user` mostra il tuo account.
- [ ] Il terminale è nella root del repository, sul branch `main` (`git status` lo conferma).
- [ ] Hai sotto mano la [cheatsheet](../../corso/cheatsheet-copilot-cli.md).

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione (`@file`, `!comando`, `/diff`) | ✓ | ✓ |
| `--available-tools`, `copilot instruction list` | ✓ | non documentato |
| Selezione del modello `/model` | ✓ | ✓ solo modelli della regione con la policy di data residency |
| `#numero` per issue e PR | ✓ | non documentato |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md).

## Passi

### 1. Avvia una sessione in sola lettura

**Perché:** per capire un codice non servono modifiche né comandi. Con `--available-tools` il modello **vede** solo gli strumenti di lettura e ricerca: non può scrivere, qualunque cosa gli chiedi.

**Dove:** nel terminale, nella root del repository.

```powershell
PS> copilot --available-tools='view,grep,glob'
```

**Cosa dovresti vedere:** il prompt di Copilot, come sempre. La differenza emerge al passo 3.

### 2. Porta file e cartelle nel contesto con `@`

**Perché:** con `@` Copilot legge proprio quel file prima di rispondere, invece di cercarlo da solo.

**Dove:** nel prompt di Copilot. Dopo `@` compare un elenco di file: scegli con le frecce e `Invio`.

```text
> Partendo da @react-web/src/App.tsx descrivi la navigazione dell'app: quali viste esistono,
  quale stato le controlla, quali componenti mostrano. Usa un elenco numerato.
```

```text
> Disegna la mappa delle dipendenze fra @react-web/src/componenti e @react-web/src/hook:
  per ogni componente gli hook che usa e per ogni hook le chiamate di api in client.ts. Usa una tabella.
```

**Cosa dovresti vedere:** tre viste (conti, conto, bonifico) gestite con `useState` in `App`; una tabella in cui `DettaglioConto` usa `useConto` e `useMovimenti`, e gli hook chiamano `api.conti`, `api.conto`, `api.movimenti`.

### 3. Chiedi una modifica: cosa succede?

**Perché:** verifichi che la sessione sia davvero in sola lettura.

**Dove:** nel prompt di Copilot.

```text
> Aggiungi un commento in cima a react-web/src/App.tsx.
```

**Cosa dovresti vedere:** Copilot risponde che non ha strumenti per modificare file (al massimo propone il testo da incollare). Nessuna richiesta di permesso: lo strumento di modifica non esiste in questa sessione. Esci con `/exit`.

**Parametri e alternative:** `--available-tools` decide quali strumenti il modello vede; `--deny-tool` (Lab R-4) blocca uno strumento visibile. Un prompt "non modificare file" è un'indicazione, non un limite tecnico.

### 4. Confronta `!comando` e un comando eseguito da Copilot

**Perché:** con `!` esegui un comando nella tua shell senza passare da Copilot; quando lo esegue Copilot, l'output entra nel contesto.

**Dove:** nel terminale, poi nel prompt di Copilot. Avvia una sessione normale:

```powershell
PS> copilot
```

```text
> !npm --prefix react-web test
```

**Cosa dovresti vedere:** l'output di Vitest con i 3 test falliti, stampato direttamente. Nessuna richiesta di permesso. Ora:

```text
> Esegui i test di react-web e per ciascun test fallito indica il file sorgente e la riga sospetta.
  Non modificare file.
```

**Cosa dovresti vedere:** una **richiesta di permesso** per eseguire `npm` (scegli sì una volta). Poi Copilot collega i fallimenti a `TabellaMovimenti.tsx` (key), `useMovimenti.ts` (dipendenze) e `ScadenzaSessione.tsx` (timer). Se propone di correggere, rispondi no: lo farai nel Lab R-3.

### 5. Porta una issue nel contesto con `#`

**Perché:** con `#` e un numero Copilot legge una issue del tuo repository su GitHub.

**Dove:** nel prompt di Copilot. Usa il numero effettivo del Lab R-0 (con gli helper del trainer BUG-R-02 è #10):

```text
> Riassumi #10 e spiega quale regola degli hook di React viene violata. Non modificare file.
```

Senza issue su GitHub usa il file:

```text
> Riassumi @docs/issues/BUG-R-02-movimenti-cambio-conto.md e spiega quale regola degli hook di React viene violata. Non modificare file.
```

**Cosa dovresti vedere:** il riferimento alle dipendenze di `useEffect` in `useMovimenti` e al commento `eslint-disable` che nasconde il problema.

### 6. Controlla modello e contesto

**Perché:** il modello cambia qualità, velocità e costo; il contesto ha un limite.

**Dove:** nel prompt di Copilot.

```text
> /model
```

Scegli `auto` (o lascia il modello attuale con `Esc`). Poi:

```text
> /context
```

**Cosa dovresti vedere:** quanta parte della finestra di contesto stai usando. `@react-web/src` porta molto più materiale di `@react-web/src/hook/useMovimenti.ts`: scegli il riferimento più stretto che basta.

### 7. Scrivi le istruzioni per i file di `react-web`

**Perché:** le istruzioni sono regole che Copilot legge a ogni prompt. Con `applyTo` valgono solo per i file indicati: utile in un repository con più progetti (qui Java e React).

**Dove:** nel prompt di Copilot.

```text
> Crea .github/instructions/react-web.instructions.md con intestazione YAML applyTo: "react-web/**"
  e queste regole, in italiano e in meno di 40 righe:
  React 18 con componenti funzione e TypeScript strict senza any; custom hook in src/hook;
  HTTP solo tramite api di src/api/client.ts; importi interi in centesimi con formattaImporto;
  key delle liste uguale all'id; dipendenze di useEffect complete, mai eslint-disable di exhaustive-deps;
  setX(x => ...) quando lo stato dipende dal precedente; etichette e aria-* per l'accessibilità;
  mai dangerouslySetInnerHTML, eval, segreti in VITE_* o token in localStorage; nessuna dipendenza nuova;
  dopo ogni modifica npm run typecheck, npm run lint e npm test in react-web;
  test con Testing Library (getByRole, getByLabelText, userEvent) e nomi in italiano.
```

**Cosa dovresti vedere:** una richiesta di permesso per creare il file e, dopo il sì, le regole raggruppate. Confrontalo con il modello [lab-assets/react/github/instructions/react-web.instructions.md](../../lab-assets/react/github/instructions/react-web.instructions.md): se ti piace di più, puoi copiare il modello al suo posto.

> [!NOTE]
> `/init` genera invece `.github/copilot-instructions.md`, valido per **tutto** il repository: in un repository con più progetti conviene tenere le regole React in un file con `applyTo`.

### 8. Controlla che le istruzioni siano caricate

**Perché:** un file nella cartella sbagliata o con l'intestazione scritta male viene ignorato senza errori.

**Dove:** esci con `/exit`, poi nel terminale.

```powershell
PS> copilot instruction list
```

**Cosa dovresti vedere:** `.github/instructions/react-web.instructions.md` nell'elenco (insieme ad altre istruzioni già presenti, se ci sono).

### 9. Documenta l'architettura

**Perché:** Copilot è utile anche per documentare codice esistente senza toccarlo.

**Dove:** nel terminale, poi nel prompt di Copilot.

```powershell
PS> copilot
```

```text
> Crea react-web/docs/ARCHITETTURA.md (massimo 60 righe): cartelle e responsabilità, flusso dati
  componenti → hook → api → MSW come diagramma Mermaid, dove sono le regole su importi e IBAN,
  come si attivano i test di accettazione. Non modificare il codice.
```

**Cosa dovresti vedere:** il nuovo file con le cartelle `componenti`, `hook`, `api`, `mocks`, `utilita` e un blocco `mermaid`. Le istruzioni del passo 7 sono attive: se Copilot chiede di eseguire lint o test dopo la modifica, è il segno che le sta seguendo.

### 10. Rivedi il diff e fai il commit

**Perché:** prima di salvare controlli esattamente cosa è cambiato.

**Dove:** nel prompt di Copilot.

```text
> /diff
```

**Cosa dovresti vedere:** solo `.github/instructions/react-web.instructions.md` e `react-web/docs/ARCHITETTURA.md`. Se un file `.ts` o `.tsx` risulta modificato, usa `/rewind` oppure `!git restore PERCORSO-DEL-FILE`.

```text
> !git add .github/instructions/react-web.instructions.md react-web/docs/ARCHITETTURA.md && git commit -m "Istruzioni Copilot e architettura di react-web"
```

**Cosa dovresti vedere:** git conferma un commit con 2 file.

## Verifica finale

- [ ] `copilot instruction list` mostra `react-web.instructions.md`.
- [ ] `react-web/docs/ARCHITETTURA.md` esiste, è sotto le 60 righe e l'hai letto.
- [ ] Il commit c'è (`!git log --oneline -1 --stat`).
- [ ] Sai spiegare la differenza fra `--available-tools` e un prompt "non modificare file".

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| al passo 3 compare una richiesta di permesso per modificare | sessione avviata senza `--available-tools` o apici persi | rispondi no, `/exit` e ricopia il comando del passo 1 |
| `#10` non trovato | issue non create o numerate diversamente | usa `@docs/issues/BUG-R-02-movimenti-cambio-conto.md` |
| `copilot instruction list` non mostra il file | cartella o nome sbagliati, intestazione YAML non valida | il file deve essere `.github/instructions/react-web.instructions.md` e iniziare con `---` |
| Copilot inizia a correggere i bug | il prompt non vietava le modifiche | `Esc`, poi `/rewind`; ripeti con "Non modificare file" |
| `git commit` fallisce con "Please tell me who you are" | git senza nome ed email | `!git config --global user.name "Nome Cognome"` e `!git config --global user.email "tu@azienda.it"` |

## Se sei rimasto indietro

Copia il modello delle istruzioni e fai il commit; il documento di architettura è facoltativo:

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/instructions | Out-Null
PS> Copy-Item lab-assets/react/github/instructions/react-web.instructions.md .github/instructions/
PS> git add .github/instructions/react-web.instructions.md
PS> git commit -m "Istruzioni Copilot per react-web (dal modello)"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/instructions
$ cp lab-assets/react/github/instructions/react-web.instructions.md .github/instructions/
$ git add .github/instructions/react-web.instructions.md
$ git commit -m "Istruzioni Copilot per react-web (dal modello)"
```

## Per approfondire

- [Istruzioni personalizzate per Copilot](https://docs.github.com/en/copilot/how-tos/configure-custom-instructions/add-repository-instructions)
- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [React: le regole degli hook](https://react.dev/reference/rules/rules-of-hooks)

## Extra per chi finisce prima

- `/ask Perché React chiede una key stabile nelle liste? Rispondi in 3 righe.`: la risposta non entra nella cronologia.
- Chiedi a Copilot di aggiungere JSDoc in italiano alle funzioni di `src/utilita/iban.ts` **senza cambiare il codice**, verifica con `/diff` e annulla con `/rewind` se non vuoi tenerli.
