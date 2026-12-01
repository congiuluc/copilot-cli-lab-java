# Lab R-0 · Setup e primo avvio

**Modulo del deck:** 1 · Fondamenti e setup (slide "Prerequisiti per i laboratori", "Setup di GitHub Copilot CLI in 4 passi") · **Durata:** 15' · **Livello:** principiante

## Cosa imparerai

- Scegliere dove lavorare: Windows con PowerShell oppure GitHub Codespaces.
- Installare le dipendenze di `react-web` ed eseguire i test, con 3 test che falliscono di proposito.
- Aprire l'app nel browser con le API simulate.
- Avviare Copilot CLI, fare l'accesso e scrivere il primo prompt in sola lettura.

## Prima di iniziare

- [ ] Hai una licenza GitHub Copilot e la tua organizzazione ha attivato la policy **Copilot CLI**.
- [ ] Hai ricevuto dal trainer l'indirizzo del repository (o del template) del workshop.
- [ ] Hai letto la [panoramica del percorso C](README.md) e la sezione "Prima volta con Copilot? Parti da qui" della [guida ai laboratori](../README.md).

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| Accesso alla CLI | ✓ `copilot login` | ✓ `copilot login --host https://SUBDOMAIN.ghe.com` |
| GitHub Codespaces (inoltro della porta 5173) | ✓ (repository di organizzazione) | ✓ (repository di organizzazione) |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md). Codespaces su GHE.com: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

## Passi

### 1. Scegli dove lavorare

**Perché:** tutti i lab funzionano in due ambienti; decidi ora quale usare per tutta la giornata.

**Dove:** nel browser o sul tuo PC.

- **Opzione A · Windows locale.** Usi PowerShell 7 sul tuo PC. Ti servono Git, **Node.js 22 LTS** o successivo (con npm) e Copilot CLI. Apri PowerShell e prosegui dal passo 2.
- **Opzione B · GitHub Codespaces.** Lavori in un computer Linux nel cloud, dal browser. Fai clic su [![Open in GitHub Codespaces · percorso C](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-c%2Fdevcontainer.json) (oppure, nella copia della tua organizzazione, **Code › Codespaces › … › New with options** e configurazione **Percorso C**). Il dev container installa Node 22 e Copilot CLI ed esegue già `npm ci` in `react-web`. Segui la [guida a Codespaces](../../corso/codespaces.md), poi apri il terminale (bash) in basso.

**Cosa dovresti vedere:** un terminale aperto. In Codespaces il terminale è già nella cartella del repository (`/workspaces/...`).

### 2. Prendi il repository

**Perché:** ti serve una copia tua del progetto su cui lavorare.

**Dove:** nel terminale. Solo Windows: in Codespaces il repository è già presente, passa al passo 3.

```powershell
PS> git clone URL-DEL-TUO-REPOSITORY
PS> cd copilot-cli-lab-java
```

**Cosa dovresti vedere:** la cartella del repository con dentro `react-web/`, `labs/` e `docs/`. Il nome della cartella può cambiare se il tuo repository ha un altro nome.

### 3. Verifica i prerequisiti

**Perché:** riconosci gli strumenti che userai e impari a consultare l'aiuto della CLI.

**Dove:** nel terminale, nella root del repository.

```powershell
PS> git --version
PS> node --version
PS> npm --version
PS> copilot --version
PS> copilot --help
```

**Cosa dovresti vedere:** le versioni degli strumenti (Node **v22** o successivo) e l'elenco di comandi e opzioni di Copilot. I comandi sono identici anche in Codespaces.

**Parametri e alternative:** `--version` mostra la versione senza aprire una sessione; `--help` elenca le opzioni di avvio. Per gli slash command usa `copilot help commands` dal terminale oppure `/help` nella sessione.

> [!TIP]
> Mancano strumenti su Windows? [Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli) (`winget install GitHub.Copilot`), Node.js LTS (`winget install OpenJS.NodeJS.LTS`), [PowerShell 7](https://learn.microsoft.com/en-us/powershell/scripting/install/installing-powershell-on-windows). Dopo l'installazione chiudi e riapri il terminale.

### 4. Crea le issue del workshop (facoltativo)

**Perché:** con una issue su GitHub potrai citarla in Copilot con `#numero`. Puoi anche saltare questo passo e usare `@file`.

**Dove:** nel terminale. Serve il tuo repository su GitHub e la GitHub CLI (`gh`) autenticata. Non creare duplicati se il trainer ha già preparato le issue.

```powershell
PS> gh issue create --title "BUG-R-01 Dopo l'ordinamento si apre il dettaglio sbagliato" --body-file docs/issues/BUG-R-01-dettaglio-dopo-ordinamento.md
```

**Cosa dovresti vedere:** l'URL della issue creata: annota il **numero effettivo**. Con gli helper del trainer (`scripts/crea-issue.ps1` o `.sh`) le issue del percorso C sono #9-#13: BUG-R-01, BUG-R-02, BUG-R-03, FR-R-01, FR-R-02.

### 5. Installa le dipendenze

**Perché:** `npm ci` installa esattamente le versioni fissate in `package-lock.json`, come farebbe una pipeline.

**Dove:** nel terminale, nella root del repository. In Codespaces l'ha già fatto il dev container: puoi rieseguirlo, è veloce.

```powershell
PS> npm ci --prefix react-web
```

**Cosa dovresti vedere:** `added NNN packages` senza errori. La prima volta può servire qualche minuto.

**Parametri e alternative:** `--prefix react-web` esegue npm nella cartella `react-web` senza cambiare directory: userai la stessa forma in tutto il percorso. `npm install` aggiornerebbe anche il lock file: nel workshop usa `npm ci`.

### 6. Esegui i test

**Perché:** conosci lo stato di partenza: alcuni test falliscono di proposito.

**Dove:** nel terminale.

```powershell
PS> npm --prefix react-web test
```

**Cosa dovresti vedere:** il riepilogo di Vitest con `Tests  3 failed | 32 passed | 16 skipped (51)` e un codice di uscita diverso da zero. È voluto: sono i bug che correggerai nel Lab R-3. Controlla che i falliti siano proprio questi:

```text
TabellaMovimenti > BUG-R-01 · la riga espansa resta la stessa dopo il cambio di ordinamento
DettaglioConto > BUG-R-02 · cambiando conto mostra i movimenti del nuovo conto
ScadenzaSessione > BUG-R-03 · il conto alla rovescia scende di un secondo ogni secondo
```

I 16 test saltati sono quelli di accettazione dei Lab R-2 e R-6. Poi il lint:

```powershell
PS> npm --prefix react-web run lint
```

**Cosa dovresti vedere:** nessun errore e **1 warning** `react-hooks/exhaustive-deps` in `ScadenzaSessione.tsx`. Tienilo a mente: è un indizio.

### 7. Apri l'app nel browser

**Perché:** vedi cosa stai per modificare. Le API sono simulate da MSW direttamente nel browser.

**Dove:** in un **secondo terminale**, nella root del repository.

```powershell
PS> npm --prefix react-web run dev
```

**Cosa dovresti vedere:** Vite indica `Local: http://localhost:5173/`. Aprilo (in Codespaces compare la notifica della porta inoltrata: **Open in Browser**). Vedi tre conti; apri quello di **Mario Rossi**: movimenti, saldo e, in alto, il conto alla rovescia della sessione. Lascia il server acceso: lo userai nei prossimi lab. Si ferma con `Ctrl+C`.

> [!NOTE]
> Il conto alla rovescia si blocca a 4:59 e c'è un conto che, aperto, mostra un avviso del browser: non è un errore del tuo ambiente, li troverai nei Lab R-3 e R-4.

### 8. Avvia Copilot CLI e accedi

**Perché:** apri la tua prima **sessione** legata a questa cartella.

**Dove:** nel primo terminale, nella root del repository (non dentro `react-web`: così Copilot vede anche `docs/` e la futura `.github/`).

```powershell
PS> copilot
```

**Cosa dovresti vedere:** la prima volta Copilot chiede se ti fidi dei file di questa cartella: scegli di procedere e ricordare la cartella. Se ti segnala che non hai fatto l'accesso:

```text
> /login
```

Apri https://github.com/login/device, incolla il codice e autorizza. Su **GHE.com** esci con `/exit` e usa `copilot login --host https://SUBDOMAIN.ghe.com`. Poi controlla:

```text
> /user
```

**Cosa dovresti vedere:** il tuo account.

### 9. Scrivi il primo prompt in sola lettura

**Perché:** provi un prompt che non tocca nessun file.

**Dove:** nel prompt di Copilot.

```text
> Leggi @react-web/package.json e descrivi in 5 righe stack, script npm e framework di test del progetto. Non modificare file.
```

**Cosa dovresti vedere:** una risposta che cita React 18, TypeScript, Vite, Vitest, Testing Library e MSW. Se Copilot chiede il permesso di leggere file, rispondi sì una volta. Il testo cambia da persona a persona: è normale.

### 10. Controlla l'ambiente caricato

**Perché:** vedi cosa Copilot ha caricato dal repository; lo confronterai con il Lab R-5.

**Dove:** nel prompt di Copilot.

```text
> /env
```

**Cosa dovresti vedere:** nessuna istruzione, agente, skill o hook del percorso C. Li aggiungerai nei lab R-1, R-4 e R-5. Esci con `/exit`.

## Verifica finale

- [ ] `npm --prefix react-web test` fallisce solo con i 3 test dei bug; 16 test saltati.
- [ ] Il lint segnala 1 warning e nessun errore.
- [ ] L'app si apre su http://localhost:5173 e mostra tre conti.
- [ ] `/user` mostra il tuo account e Copilot risponde citando React, Vite e Vitest.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `node` non trovato o versione < 22 | Node non installato o vecchio | `winget install OpenJS.NodeJS.LTS`, poi riapri il terminale; oppure Codespaces |
| `npm ci` va in timeout o dà `ECONNRESET` | rete, proxy o registry aziendale | riprova; configura il proxy o il registry con `npm config set registry URL` come indicato dall'IT |
| `npm ci` dice che il lock file non è sincronizzato | `package.json` modificato | `git restore react-web/package.json react-web/package-lock.json` e riprova |
| falliscono molti più di 3 test | dipendenze installate male o Node vecchio | cancella `react-web/node_modules` e ripeti `npm ci`; controlla `node --version` |
| la porta 5173 è occupata | un altro server Vite acceso | chiudi l'altro terminale oppure usa l'indirizzo con la porta proposta da Vite |
| `copilot` non trovato | PATH non aggiornato | chiudi e riapri il terminale dopo l'installazione |

## Se sei rimasto indietro

Questo lab non ha un branch di recupero: chiedi aiuto al trainer. Se il PC locale non collabora (proxy, Node), passa a Codespaces (passo 1, opzione B): l'ambiente è già pronto.

## Per approfondire

- [Installare GitHub Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli)
- [Vite: guida introduttiva](https://vite.dev/guide/)
- [Mock Service Worker](https://mswjs.io/docs/)
- [Panoramica di GitHub Codespaces](https://docs.github.com/en/codespaces/overview)

## Extra per chi finisce prima

- Prova `copilot -i "Spiega come src/main.tsx avvia le API simulate prima di React. Non modificare file."`: `-i` invia il primo prompt e lascia aperta la sessione.
- Apri gli strumenti per sviluppatori del browser (scheda Network) e osserva le richieste `/api/...` intercettate da MSW.
