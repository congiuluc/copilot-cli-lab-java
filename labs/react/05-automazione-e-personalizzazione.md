# Lab R-5 · Automazione e personalizzazione per React

**Modulo del deck:** 6 · Automazione e personalizzazione (slide "Modalità programmatica: copilot -p negli script", "Le leve di personalizzazione", "Custom agents", "Agent skills e hooks", "MCP", "Personalizzare la CLI") · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- **Parte A · Modalità programmatica:** usare `copilot -p` come un comando, con permessi minimi e output JSONL.
- **Parte B · Personalizzazione:** aggiungere un custom agent di review React, una skill per i test con Testing Library e il server MCP Playwright per vedere l'applicazione nel browser.
- Controllare con `/env`, `/agent`, `/skills` e `/mcp` cosa ha caricato Copilot.

## Prima di iniziare

- [ ] Hai completato il [Lab R-4](04-permessi-e-sicurezza.md): sei sul branch `fix/bug-r-01-03`, con le istruzioni del Lab R-1 e l'hook del Lab R-4.
- [ ] Hai chiuso la sessione precedente con `/exit`.
- [ ] Il server di sviluppo è acceso in un secondo terminale (`npm --prefix react-web run dev`).
- [ ] Per il passo 6 (MCP) serve la rete per scaricare `@playwright/mcp` e il browser Chromium.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Modalità programmatica `copilot -p`, `--output-format json` | ✓ | ✓ (funzioni della CLI GA) |
| Istruzioni, agenti, skill, hook, MCP nella CLI | ✓ | ✓ (funzioni della CLI GA) |
| Server MCP locali (`npx`) | ✓ | ✓, se la policy MCP dell'organizzazione lo consente |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md).

## Passi

**Parte A · Modalità programmatica.**

### 1. Riassumi i commit del branch con permessi minimi

**Perché:** usi Copilot come un normale comando: un prompt, un risultato, nessuna conversazione aperta.

**Dove:** nel terminale.

```powershell
PS> copilot -p "Esegui git log main..HEAD --oneline e riassumi in italiano, in un elenco puntato, cosa è cambiato in react-web. Non modificare file." -s --allow-tool='shell(git log)' --deny-tool='write'
```

**Cosa dovresti vedere:** un elenco con le correzioni dei tre bug e dell'XSS, poi il ritorno al terminale.

| Opzione | Effetto |
|---|---|
| `-p "..."` | esegue la richiesta e termina; `-i "..."` lascia aperta la sessione |
| `-s` | nasconde le statistiche; omettilo per vedere anche il consumo |
| `--allow-tool='shell(git log)'` | autorizza solo quel sottocomando; in `-p` ogni richiesta non autorizzata viene negata |
| `--deny-tool='write'` | nega gli strumenti di modifica |

### 2. Produci un audit di accessibilità in JSONL

**Perché:** JSONL (un oggetto JSON per riga) si elabora facilmente in pipeline e CI.

**Dove:** nel terminale.

```powershell
PS> copilot -p "Esegui un audit di accessibilità dei componenti in react-web/src/componenti: etichette dei campi, nome accessibile dei pulsanti, intestazioni delle tabelle, messaggi di stato e di errore. Per ogni osservazione indica file, riga, criterio WCAG e correzione. Non modificare file." --available-tools='view,grep,glob' --allow-all-tools --output-format json > audit-a11y.jsonl
```

**Cosa dovresti vedere:** torna il prompt del terminale; il flusso è in `audit-a11y.jsonl`, ignorato da Git. `>` è una redirezione della **tua shell**, non un permesso di scrittura dato all'agente. Leggi i primi eventi:

**Windows (PowerShell)**

```powershell
PS> Get-Content audit-a11y.jsonl -TotalCount 3
```

**Codespaces / Linux / macOS (bash)**

```bash
$ head -n 3 audit-a11y.jsonl
```

`--output-format json` produce gli **eventi della CLI**, non un array di osservazioni con uno schema garantito: il testo del modello è dentro il flusso. Un'osservazione probabile: i pulsanti **Dettagli** di `RigaMovimento` hanno tutti lo stesso nome e non dicono se la riga è aperta (`aria-expanded`).

**Parte B · Personalizzazione.** Copi i file pronti di [`lab-assets/react/`](../../lab-assets/react/README.md) e verifichi che Copilot li carichi.

### 3. Aggiungi l'agente `revisore-react`

**Perché:** un custom agent ha un ruolo, una checklist e strumenti limitati: questo legge e cerca soltanto.

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/agents | Out-Null
PS> Copy-Item lab-assets/react/github/agents/revisore-react.agent.md .github/agents/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/agents
$ cp lab-assets/react/github/agents/revisore-react.agent.md .github/agents/
```

**Cosa dovresti vedere:** il file `.github/agents/revisore-react.agent.md`. Aprilo: `tools: ["read", "search"]` nell'intestazione limita gli strumenti, il corpo contiene la checklist (hook e dipendenze, `key`, accessibilità, sicurezza, test).

### 4. Usa l'agente in modalità programmatica

**Perché:** la stessa review si può lanciare da uno script prima di ogni pull request.

**Dove:** nel terminale.

```powershell
PS> copilot --agent revisore-react -p "Rivedi @react-web/src/componenti/TabellaMovimenti.tsx @react-web/src/hook/useMovimenti.ts @react-web/src/componenti/ScadenzaSessione.tsx @react-web/src/componenti/RigaMovimento.tsx con la tua checklist. Chiudi con una tabella: gravità, file, riga, problema." --available-tools='view,grep,glob' --allow-all-tools -s --share=review-react.md
```

**Cosa dovresti vedere:** il report e la sessione esportata in `review-react.md` (ignorato da Git). I bug del Lab R-3 risultano corretti; restano probabilmente osservazioni su `aria-expanded` e sui problemi lasciati aperti nel Lab R-4 (chiave API, token, `console.info`). Per discutere i risultati usa `copilot --agent revisore-react` oppure `/agent revisore-react` in una sessione.

### 5. Aggiungi la skill `test-componenti-rtl` e usala

**Perché:** una skill è un insieme di istruzioni che Copilot carica solo quando servono, qui per scrivere test come li scrive il team.

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/skills | Out-Null
PS> Copy-Item -Recurse lab-assets/react/github/skills/test-componenti-rtl .github/skills/
PS> copilot --allow-tool='shell(npm:*)'
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/skills
$ cp -r lab-assets/react/github/skills/test-componenti-rtl .github/skills/
$ copilot --allow-tool='shell(npm:*)'
```

```text
> /skills
```

```text
> Usa la skill test-componenti-rtl per scrivere i test di @react-web/src/componenti/RigaMovimento.tsx:
  descrizione con markup mostrata come testo, dettaglio che si apre e si chiude con il pulsante.
  Esegui solo quel file di test.
```

**Cosa dovresti vedere:** `/skills` elenca `test-componenti-rtl`. Copilot crea `react-web/test/RigaMovimento.test.tsx` con query per ruolo (`getByRole('button', { name: 'Dettagli' })`) e `userEvent`, ed esegue `npm --prefix react-web test -- RigaMovimento`: tutti verdi. Il codice di produzione non cambia.

> [!NOTE]
> L'hook del Lab R-4 controlla anche i test di `react-web/`: se Copilot scrive la parola `dangerouslySetInnerHTML` in un commento del test, la scrittura viene negata. Chiedi di riformulare il commento.

Esci con `/exit`.

### 6. Guarda l'applicazione con il server MCP Playwright

**Perché:** un server MCP dà a Copilot nuovi strumenti. Con Playwright Copilot apre la pagina in un browser senza interfaccia e legge l'albero di accessibilità, come farebbe un lettore di schermo.

**Dove:** nel terminale, poi nel prompt di Copilot. Controlla che `.mcp.json` non esista già nella radice del repository.

**Windows (PowerShell)**

```powershell
PS> Copy-Item lab-assets/react/mcp.json .mcp.json
PS> copilot
```

**Codespaces / Linux / macOS (bash)**

```bash
$ cp lab-assets/react/mcp.json .mcp.json
$ copilot
```

```text
> /mcp
```

**Cosa dovresti vedere:** il server `playwright` connesso, con strumenti come `browser_navigate` e `browser_snapshot`. Il primo avvio può richiedere qualche secondo per scaricare il pacchetto. Poi:

```text
> Con il server playwright apri http://localhost:5173, apri il conto di Mario Rossi e fai uno snapshot.
  Dimmi se ogni pulsante ha un nome accessibile distinguibile e se la tabella dei movimenti ha
  intestazioni di colonna. Non modificare file.
```

**Cosa dovresti vedere:** le richieste di permesso per gli strumenti `playwright` (sì per la sessione), poi una descrizione basata sullo snapshot: la tabella con le sue intestazioni e una serie di pulsanti tutti chiamati **Dettagli**. Confrontala con l'audit del passo 2: lì Copilot leggeva il codice, qui la pagina.

> [!TIP]
> Se Copilot segnala che il browser non è installato, chiedi `Installa il browser con lo strumento browser_install`. In Codespaces, se mancano librerie di sistema: `npx -y playwright install-deps chromium` (facoltativo). Se `/mcp` non si connette, il passo è facoltativo: saltalo.

Esci con `/exit`.

### 7. Controlla e salva

**Perché:** `/env` mostra tutto ciò che Copilot ha caricato; confrontalo con il Lab R-0.

**Dove:** nel terminale, poi nel prompt di Copilot.

```powershell
PS> copilot
```

```text
> /env
```

**Cosa dovresti vedere:** le istruzioni `react-web.instructions.md`, l'agente `revisore-react`, la skill `test-componenti-rtl`, l'hook `preToolUse` e, se hai fatto il passo 6, il server `playwright`. Poi salva:

```text
> !git add .github/agents .github/skills .mcp.json react-web/test/RigaMovimento.test.tsx
```

```text
> !git commit -m "Lab R-5: agente revisore-react, skill test-componenti-rtl, MCP Playwright"
```

Se hai saltato il passo 6, togli `.mcp.json` dal comando `git add`.

## Verifica finale

- [ ] Hai eseguito `copilot -p` con permessi minimi e prodotto `audit-a11y.jsonl`.
- [ ] `review-react.md` contiene la review dell'agente con una tabella finale.
- [ ] `react-web/test/RigaMovimento.test.tsx` esiste e i suoi test sono verdi.
- [ ] `/env` mostra istruzioni, agente, skill e hook (MCP solo se configurato).
- [ ] Sai spiegare la differenza tra istruzione, skill, agente, hook e server MCP.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| il comando del passo 1 o 4 segnala un permesso negato | in modalità `-p` nessuno approva | controlla di aver copiato le regole `--allow-tool` o `--allow-all-tools` |
| l'agente `revisore-react` non compare | CLI non riavviata o file nella cartella sbagliata | `.github/agents/revisore-react.agent.md`, poi riavvia |
| `/skills` non mostra `test-componenti-rtl` | cartella copiata male | deve esistere `.github/skills/test-componenti-rtl/SKILL.md` |
| `/mcp` mostra `playwright` non connesso | rete, proxy o policy MCP | il passo è facoltativo: saltalo |
| Playwright non raggiunge `localhost:5173` | server di sviluppo spento | `npm --prefix react-web run dev` nel secondo terminale |
| **ogni** strumento viene negato con "hook errored" | hook del Lab R-4 che non parte | `pwsh --version`; in bash `chmod +x tools/hooks/guardia-react.sh` |

## Se sei rimasto indietro

I file pronti sono in [`lab-assets/react/`](../../lab-assets/react/README.md): copia quelli dei passi 3, 5 e 6, riavvia Copilot e controlla con `/env`. Poi esegui almeno il comando del passo 2: copiare configurazioni non sostituisce la pratica con la CLI.

## Per approfondire

- [Custom agents nella CLI](https://docs.github.com/en/copilot/how-tos/use-copilot-agents/use-copilot-cli)
- [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- [Playwright MCP](https://github.com/microsoft/playwright-mcp)
- [Testing Library: quale query usare](https://testing-library.com/docs/queries/about#priority)
- [Esempi: istruzioni, agenti, skill, hook e plugin](../../docs/esempi-personalizzazione-copilot.md)

## Extra per chi finisce prima

- Chiedi a Copilot di correggere `aria-expanded` e il nome dei pulsanti **Dettagli** (per esempio `Dettagli movimento 12`), aggiornare il test del passo 5 e verificare il risultato con lo snapshot Playwright.
- Con Playwright, chiedi di aprire il conto di Giulia e di dirti cosa mostra la causale del movimento 12 dopo la correzione del Lab R-4.
- Scrivi uno script di poche righe che esegue il comando del passo 4 e salva il report con la data nel nome.
