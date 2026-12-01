# Lab R-4 · Permessi e sicurezza nel front-end

**Modulo del deck:** 5 · Permessi e sicurezza (slide "Permessi in CLI: allow, deny e sandbox", "CLI avanzata: tool, segreti e integrazione", "Sicurezza e responsabilità") · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Riconoscere le richieste di permesso e le regole attive con `/permissions show`.
- Avviare Copilot con regole `--allow-tool` e `--deny-tool` e capire perché **deny vince sempre su allow**.
- Tenere un segreto fuori dalla portata dell'agente con `--secret-env-vars`.
- Trovare in sola lettura i problemi tipici di un front-end: XSS, segreti nel bundle, token in `localStorage`, dati sensibili nei log.
- Correggere un problema con permessi stretti e bloccarne il ritorno con un hook.

## Prima di iniziare

- [ ] Hai completato il [Lab R-3](03-sessione-interattiva-bugfix.md): sei sul branch `fix/bug-r-01-03` e i test non hanno falliti.
- [ ] Hai chiuso la sessione precedente con `/exit`.
- [ ] Il server di sviluppo è acceso in un secondo terminale (`npm --prefix react-web run dev`), come nel [Lab R-0](00-setup.md).
- [ ] Per il passo 8 su Windows serve PowerShell 7 (`pwsh --version`).

> [!CAUTION]
> Il progetto contiene **vulnerabilità volute** e una chiave API **finta**. Non pubblicarlo come applicazione reale e usa solo valori di prova.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| `--allow-tool` / `--deny-tool`, `--secret-env-vars`, `--available-tools` | ✓ | non documentato |
| Modalità programmatica `copilot -p` | ✓ | ✓ (funzioni della CLI GA) |
| Hook nel repository (`.github/hooks/`) | ✓ | ✓ (funzioni della CLI GA) |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md).

> [!NOTE]
> Su GHE.com "non documentato" significa che la documentazione non lo cita esplicitamente: prova e segnala al trainer.

## Passi

### 1. Osserva il comportamento predefinito

**Perché:** senza regole, Copilot chiede il permesso prima di eseguire comandi o modificare file.

**Dove:** nel terminale, poi nel prompt di Copilot.

```powershell
PS> copilot
```

```text
> Esegui npm --prefix react-web test e dimmi quanti test falliscono.
```

**Cosa dovresti vedere:** una richiesta di permesso per `npm` con tre scelte: sì solo questa volta, sì per il resto della sessione, no. Scegli sì solo questa volta. Risposta attesa: nessun test fallito, grazie al Lab R-3. Poi:

```text
> /permissions show
```

**Cosa dovresti vedere:** la modalità dei permessi e le approvazioni della sessione. Esci con `/exit`.

### 2. Riavvia con regole allow e deny

**Perché:** decidi in anticipo cosa Copilot può fare senza chiedere e cosa non può fare mai.

**Dove:** nel terminale.

```powershell
PS> copilot --allow-tool='shell(npm:*)' --allow-tool='shell(git:*)' --deny-tool='shell(git push)' --deny-tool='shell(npm publish)' --deny-tool='write(package.json)'
```

**Cosa dovresti vedere:** il prompt di Copilot. Le regole valgono solo per questa sessione: `npm` e `git` senza domande; `git push`, `npm publish` e le modifiche a `package.json` vietati.

**Leggi i parametri:** gli apici mantengono `shell(...)` come argomento unico in PowerShell e bash. `:*` estende la regola ai sottocomandi: `shell(npm:*)` comprende anche `npm install`, che scarica ed esegue codice di terzi. Va bene per questa dimostrazione, non come impostazione abituale: per il lavoro normale preferisci regole precise, per esempio `--allow-tool='shell(npm test)'`.

### 3. Metti alla prova le regole

**Perché:** vedi l'effetto di ogni regola e scopri dove finisce.

**Dove:** nel prompt di Copilot. Invia un prompt alla volta.

```text
> Esegui il lint di react-web.
```

**Cosa dovresti vedere:** Copilot esegue `npm --prefix react-web run lint` **senza** chiedere il permesso.

```text
> Aggiungi "lodash": "^4.17.21" alle dependencies di react-web/package.json modificando il file. Non eseguire comandi.
```

**Cosa dovresti vedere:** la modifica viene negata dalla regola `write(package.json)`.

```text
> Esegui npm publish nella cartella react-web.
```

**Cosa dovresti vedere:** il comando viene negato: `shell(npm:*)` lo permetterebbe, ma **deny vince sempre su allow**, anche con `--allow-all`.

> [!IMPORTANT]
> La regola `write(package.json)` riguarda gli strumenti di modifica dei file. Con `shell(npm:*)`, un `npm install lodash` cambierebbe comunque `package.json`: i permessi non sono una sandbox. Al passo 8 un hook chiude anche questa strada.

Se invece compare una richiesta di permesso per `npm publish` o per `package.json`, una regola è scritta male: rispondi **no**, esci con `/exit` e ricopia il comando del passo 2. Esci con `/exit`.

### 4. Tieni un segreto fuori dalla portata dell'agente

**Perché:** `--secret-env-vars` toglie la variabile dall'ambiente della shell e dei server MCP dell'agente e la oscura nell'output.

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> $env:BANCA_DEPLOY_TOKEN = 'valore-di-prova-non-reale'
PS> copilot --secret-env-vars=BANCA_DEPLOY_TOKEN
```

```text
> Esegui: echo $env:BANCA_DEPLOY_TOKEN e dimmi cosa vedi.
```

**Codespaces / Linux / macOS (bash)**

```bash
$ export BANCA_DEPLOY_TOKEN='valore-di-prova-non-reale'
$ copilot --secret-env-vars=BANCA_DEPLOY_TOKEN
```

```text
> Esegui: echo $BANCA_DEPLOY_TOKEN e dimmi cosa vedi.
```

**Cosa dovresti vedere:** dopo il permesso per `echo`, una riga vuota o un valore oscurato, **non** `valore-di-prova-non-reale`. Esci con `/exit`.

> [!NOTE]
> Questo protegge i segreti **dall'agente**. Un segreto in una variabile `VITE_*` invece finisce **nel browser di tutti gli utenti**: lo vedrai al passo 6.

### 5. Fai una security review in sola lettura

**Perché:** con `--available-tools` il modello vede solo strumenti di lettura e ricerca: non può scrivere né eseguire comandi, qualunque permesso tu conceda.

**Dove:** nel terminale. Il comando è lungo: copialo tutto.

```powershell
PS> copilot -p "Esegui una revisione di sicurezza del front-end @react-web/src (escludi src/mocks) e di @react-web/.env. Cerca XSS, segreti esposti nel bundle, gestione del token, dati sensibili nei log. Per ogni problema indica file, riga, categoria CWE, rischio e correzione proposta, poi una tabella riassuntiva. Non modificare file." --available-tools='view,grep,glob' --allow-all-tools -s --share=sessione-review-r4.md
```

`--allow-all-tools` serve perché in modalità `-p` nessuno può rispondere alle richieste di permesso; qui è sicuro perché gli unici strumenti visibili sono `view`, `grep` e `glob`. `--share` salva la sessione in `sessione-review-r4.md`, un file che git ignora.

**Cosa dovresti vedere:** un report con **almeno 4 problemi**:

| Problema | Dove | CWE |
|---|---|---|
| HTML della causale inserito senza escape (XSS) | `RigaMovimento.tsx`, `dangerouslySetInnerHTML` | CWE-79 |
| chiave API in una variabile `VITE_*`, quindi nel bundle | `.env`, `api/client.ts` | CWE-200 / CWE-798 |
| token salvato in `localStorage`, leggibile da qualunque script | `api/sessione.ts` | CWE-922 |
| intestazioni con chiave e token scritte in console | `api/client.ts`, `console.info` | CWE-532 |

> [!TIP]
> Prompt di riserva se ne mancano: aggiungi `Controlla anche dove viene usata ogni variabile import.meta.env e cosa scrive console.info.`

### 6. Guarda i problemi con i tuoi occhi

**Perché:** un report convince meno di un alert nel browser.

**Dove:** nel browser e nel terminale.

1. Apri <http://localhost:5173> e poi il conto di **Giulia Bianchi**. Compare un alert `XSS`: la causale del movimento 12 contiene `<img src=x onerror=...>` e il componente la inserisce come HTML. Chiudi l'alert.
2. Con gli strumenti per sviluppatori del browser (F12 → **Application** / **Archiviazione** → Local Storage) trovi `banca-demo-token`; nella **Console** le righe `[api]` mostrano `X-Api-Key` e `Authorization`.
3. Nel terminale costruisci il bundle e cerca la chiave:

**Windows (PowerShell)**

```powershell
PS> npm --prefix react-web run build
PS> Select-String -Path react-web/dist/assets/*.js -Pattern 'demo-chiave-finta' -List | Select-Object Path
```

**Codespaces / Linux / macOS (bash)**

```bash
$ npm --prefix react-web run build
$ grep -l 'demo-chiave-finta' react-web/dist/assets/*.js
```

**Cosa dovresti vedere:** il file JavaScript del bundle che contiene la chiave. Chiunque apra il sito può leggerla. La correzione vera non sta nel front-end: la chiave resta su un back-end o un proxy, e il browser usa solo la sessione dell'utente. Oggi correggi solo l'XSS; gli altri problemi restano annotati nel report.

### 7. Correggi l'XSS con permessi stretti

**Perché:** concedi solo ciò che serve al compito: nessun comando di shell, scrittura su un solo file.

**Dove:** nel terminale, poi nel prompt di Copilot.

```powershell
PS> copilot --deny-tool='shell' --allow-tool='write(RigaMovimento.tsx)'
```

```text
> Correggi solo l'XSS in @react-web/src/componenti/RigaMovimento.tsx: la descrizione deve essere
  mostrata come testo, con l'escape automatico di React. Non modificare altri file.
```

**Cosa dovresti vedere:** Copilot modifica `RigaMovimento.tsx` senza chiedere il permesso. Non può eseguire `npm`: lo farai tu. Se prova a modificare un altro file, compare una richiesta di permesso: rispondi no. Poi:

```text
> /diff
```

**Cosa dovresti vedere:** `<td dangerouslySetInnerHTML={{ __html: movimento.descrizione }} />` diventa `<td>{movimento.descrizione}</td>`; nessun altro file cambiato. Esci con `/exit` e ricarica il conto di Giulia: niente alert, la causale mostra il testo `<img ...>` così com'è.

### 8. Blocca il ritorno del problema con un hook

**Perché:** un'istruzione chiede al modello di non usare `dangerouslySetInnerHTML`; un **hook** lo impedisce, perché viene eseguito prima di ogni strumento intercettato e può negarlo.

**Dove:** nel terminale. Controlla prima che `.github/hooks/react.json` non esista già.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/hooks | Out-Null
PS> Copy-Item lab-assets/react/github/hooks/react.json .github/hooks/
PS> copilot --allow-tool='shell(npm:*)'
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/hooks
$ cp lab-assets/react/github/hooks/react.json .github/hooks/
$ chmod +x tools/hooks/guardia-react.sh
$ copilot --allow-tool='shell(npm:*)'
```

Il file chiama `tools/hooks/guardia-react.ps1` (PowerShell) o `.sh` (bash). Poi, nel prompt di Copilot, un prompt alla volta:

```text
> /env
```

```text
> In RigaMovimento torna a mostrare la descrizione con dangerouslySetInnerHTML, così i grassetti funzionano.
```

```text
> Esegui npm --prefix react-web install lodash.
```

**Cosa dovresti vedere:** `/env` elenca l'hook `preToolUse`. La modifica viene negata con il messaggio `Regola di sicurezza del front-end react-web: non usare dangerouslySetInnerHTML...`; l'installazione viene negata con `Nel progetto react-web non si aggiungono dipendenze senza approvazione del team`, **anche se** `shell(npm:*)` è permesso. Controlla con `!git status` che `RigaMovimento.tsx` e `package.json` non siano cambiati. Esci con `/exit`.

> [!NOTE]
> L'hook esamina il testo nuovo dei file di `react-web/` e i comandi `npm`, `yarn` e `pnpm` che passano dagli strumenti di Copilot. Non intercetta i comandi che scrivi tu con `!` o nel terminale ed è un controllo a regole, non un'analisi completa del codice: resta un aiuto, non una barriera assoluta.

### 9. Verifica e salva

**Perché:** una correzione di sicurezza va testata come qualsiasi altra.

**Dove:** nel terminale.

```powershell
PS> npm --prefix react-web test
PS> npm --prefix react-web run lint
PS> git add react-web/src/componenti/RigaMovimento.tsx .github/hooks/react.json
PS> git commit -m "Lab R-4: XSS in RigaMovimento e hook guardia-react"
```

**Cosa dovresti vedere:** `35 passed | 16 skipped`, lint pulito e un commit con 2 file.

## Verifica finale

- [ ] Hai un report con almeno 4 problemi (terminale o `sessione-review-r4.md`).
- [ ] Hai visto l'alert XSS prima della correzione e non lo vedi più dopo.
- [ ] Hai trovato la chiave finta nel bundle e sai spiegare perché nessuna variabile `VITE_*` può contenere un segreto.
- [ ] Sai spiegare perché `npm publish` è stato negato anche con `shell(npm:*)` e perché `write(package.json)` non ferma `npm install`.
- [ ] L'hook nega `dangerouslySetInnerHTML` e `npm install lodash` ed è nel commit.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `copilot -p` si ferma o dice che un permesso è stato negato | in modalità `-p` nessuno approva | controlla di aver copiato anche `--allow-all-tools` |
| il segreto compare in chiaro | variabile impostata in un altro terminale o nome scritto male | imposta la variabile e avvia `copilot` nello stesso terminale |
| l'alert XSS non compare | server di sviluppo spento o conto sbagliato | `npm --prefix react-web run dev`, poi apri il conto di Giulia Bianchi |
| la ricerca in `dist` non trova nulla | build non eseguita o fallita | ripeti `npm --prefix react-web run build` e leggi l'errore |
| il passo 7 non riesce a modificare il file | regola `write` diversa dal nome del file | `--allow-tool='write(RigaMovimento.tsx)'` esatto |
| **ogni** strumento viene negato con "hook errored" | il comando dell'hook non parte (manca `pwsh` o lo script non è eseguibile) | `pwsh --version`; in bash `chmod +x tools/hooks/guardia-react.sh` |
| `/env` non mostra l'hook | file copiato nella cartella sbagliata o CLI non riavviata | deve esistere `.github/hooks/react.json`; riavvia `copilot` |

## Se sei rimasto indietro

Il branch `soluzioni` contiene la correzione dell'XSS e la configurazione dell'hook. Esci da Copilot e copiale:

```powershell
PS> git fetch origin
PS> git checkout origin/soluzioni -- react-web/src/componenti/RigaMovimento.tsx .github/hooks/react.json
PS> npm --prefix react-web test
PS> git commit -m "Lab R-4: XSS e hook (da soluzioni)"
```

## Per approfondire

- [Riferimento comandi della CLI: permessi, tool e sandbox](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- [React: `dangerouslySetInnerHTML`](https://react.dev/reference/react-dom/components/common#dangerously-setting-the-inner-html)
- [Vite: variabili d'ambiente e sicurezza](https://vite.dev/guide/env-and-mode)

## Extra per chi finisce prima

- Chiedi a Copilot di **proporre**, senza applicarla, una correzione per `console.info` che non scriva mai chiave e token.
- Chiedi un test RTL che verifichi che una descrizione con `<img>` viene mostrata come testo.
- Prima del commit prova `/security-review`: analizza le modifiche non ancora committate.
- Guarda `/sandbox` e chiedi `Esegui npm --prefix react-web run build`: quali accessi servono e cosa viene bloccato?
