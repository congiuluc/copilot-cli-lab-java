# Lab 5 · Automazione e personalizzazione

**Modulo del deck:** 6 · Automazione e personalizzazione (slide "Modalità programmatica: copilot -p negli script", "Le leve di personalizzazione", "Custom agents", "Agent skills e hooks", "MCP", "Personalizzare la CLI") · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Usare direttamente `copilot -p` dal terminale, concedendo solo i permessi necessari.
- Ottenere un output strutturato (JSONL) da usare in pipeline e CI.
- Aggiungere al repository istruzioni per percorso, un custom agent e una skill.
- Capire la differenza tra un'istruzione e un hook, con una prova facoltativa del controllo.
- Provare facoltativamente un plugin locale senza installazione persistente.

## Prima di iniziare

- [ ] Hai completato il [Lab 4](04-permessi-e-sicurezza.md) e sei ancora sul branch `fix/bug-101-103`.
- [ ] Nessuna sessione di Copilot è aperta (`/exit`).
- [ ] Se fai il passo facoltativo sugli hook, su Windows hai PowerShell 7 (`pwsh`).
- [ ] Le cartelle `lab-assets/lab5/` e `lab-assets/esempi/` contengono i file pronti: `github` è senza punto apposta, così Copilot non li carica finché non li copi.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| Modalità programmatica `copilot -p`, `--output-format json`, `--share` | ✓ | ✓ (funzioni della CLI GA) |
| Istruzioni, agenti, skill, hook, MCP nella CLI | ✓ | ✓ (funzioni della CLI GA) |
| Server MCP Microsoft Learn | ✓ se la policy MCP lo consente | non documentato |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md). Codespaces su GHE.com: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

## Passi

**Parte A · Comandi diretti con `copilot -p`.** Un prompt, una risposta, poi la CLI termina. Nessuno approva i permessi: per questo si concedono solo quelli necessari. Non serve creare o eseguire uno script.

### 1. Riassumi i commit con permessi minimi

**Perché:** usi Copilot come un normale comando, senza un wrapper che nasconda prompt e opzioni.

**Dove:** nel terminale.

```powershell
PS> copilot -p "Esegui git log -5 --oneline e riassumi in italiano i cinque commit. Non modificare file." -s --allow-tool='shell(git log)' --deny-tool='write'
```

**Cosa dovresti vedere:** un riassunto dei cinque commit, poi il ritorno al terminale. Non c'è una conversazione aperta.

| Opzione | Effetto e alternativa |
|---|---|
| `-p "..."` / `--prompt "..."` | esegue la richiesta e termina; `-i "..."` lascia aperta la sessione per i follow-up |
| `-s` / `--silent` | nasconde le statistiche; omettilo per vedere anche il consumo |
| `--allow-tool='shell(git log)'` | autorizza quel sottocomando, non tutto Git; senza regola, in `-p` una richiesta di approvazione viene negata |
| `--deny-tool='write'` | nega i tool di modifica; non limita da solo una shell autorizzata |

**Prova tu:** riesegui senza `-s`, poi usa `-i` al posto di `-p` e fai una domanda su un commit. Esci con `/exit`. Quale modalità sceglieresti per un confronto ragionato e quale per una singola richiesta ripetibile?

### 2. Produci un output strutturato (JSONL)

**Perché:** JSONL (un oggetto JSON per riga) si elabora facilmente in pipeline e CI.

**Dove:** nel terminale.

```powershell
PS> copilot -p "Elenca i commenti TODO presenti in src/ indicando file, riga e testo. Non modificare file." --available-tools='view,grep,glob' --allow-all-tools --output-format json > report-todo.jsonl
```

**Cosa dovresti vedere:** torna il prompt del terminale; il flusso JSONL è in `report-todo.jsonl`, ignorato da Git. `>` è una redirezione della **tua shell** (sovrascrive il file), non un tool di scrittura concesso all'agente.

**Leggi i parametri:** `--output-format json` produce eventi della CLI, **non** un array di TODO con uno schema applicativo garantito. Il contenuto della risposta del modello è dentro il flusso. Il formato predefinito `text` è più comodo per una persona; JSONL serve per elaborare gli eventi. `--available-tools` espone solo lettura e ricerca; qui `--allow-all-tools` approva solo questi tool, non riabilita shell o modifiche.

Apri il file nell'editor oppure leggi i primi eventi:

**Windows (PowerShell)**

```powershell
PS> Get-Content report-todo.jsonl -TotalCount 3
```

**Codespaces / Linux / macOS (bash)**

```bash
$ head -n 3 report-todo.jsonl
```

**Parte B · Personalizzazione.** Copi i file pronti in `.github/` e verifichi che Copilot li carichi. Le cartelle e i file della CLI sono riassunti nella [cheatsheet](../corso/cheatsheet-copilot-cli.md).

### 3. Aggiungi istruzioni per percorso

**Perché:** un file `.instructions.md` con `applyTo` vale solo per alcuni file, qui i test Java.

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/instructions | Out-Null
PS> Copy-Item lab-assets/lab5/github/instructions/test-java.instructions.md .github/instructions/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/instructions
$ cp lab-assets/lab5/github/instructions/test-java.instructions.md .github/instructions/
```

Poi elenca le istruzioni senza aprire una sessione:

```powershell
PS> copilot instruction list
```

**Cosa dovresti vedere:** `.github/copilot-instructions.md` (Lab 1) e `.github/instructions/test-java.instructions.md`.

### 4. Aggiungi un custom agent in sola lettura

**Perché:** un agente è un "collega specializzato" con un ruolo e strumenti limitati: questo può solo leggere e cercare.

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/agents | Out-Null
PS> Copy-Item lab-assets/lab5/github/agents/revisore-sicurezza.agent.md .github/agents/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/agents
$ cp lab-assets/lab5/github/agents/revisore-sicurezza.agent.md .github/agents/
```

**Cosa dovresti vedere:** il file `.github/agents/revisore-sicurezza.agent.md`. Aprilo: nell'intestazione `tools: ["read", "search"]` limita gli strumenti.

### 5. Esegui una review con l'agente

**Perché:** selezioni esplicitamente il revisore dalla riga di comando e salvi la conversazione.

**Dove:** nel terminale.

```powershell
PS> copilot --agent revisore-sicurezza -p "Rivedi src/main/java/it/workshop/banca/legacy. Riporta file, riga, rischio e rimedio in una tabella. Non modificare file." --available-tools='view,grep,glob' --allow-all-tools -s --share=review-sicurezza.md
```

**Cosa dovresti vedere:** il report e la sessione esportata in `review-sicurezza.md`. `--agent` sceglie il ruolo; `--share=...` salva la sessione, mentre `>` salverebbe lo standard output. Per discutere i risultati usa invece `copilot --agent revisore-sicurezza`, oppure `/agent revisore-sicurezza` dentro una sessione.

### 6. Aggiungi e usa una skill

**Perché:** una skill è una procedura riusabile che Copilot applica quando serve, qui per scrivere test JUnit 4.

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/skills | Out-Null
PS> Copy-Item -Recurse lab-assets/lab5/github/skills/test-junit4 .github/skills/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/skills
$ cp -r lab-assets/lab5/github/skills/test-junit4 .github/skills/
```

Avvia Copilot (skill e agenti si caricano all'avvio) e controlla:

```powershell
PS> copilot
```

```text
> /skills
```

**Cosa dovresti vedere:** `test-junit4` nell'elenco. `Esc` per chiudere. Poi:

```text
> Usa la skill test-junit4 per aggiungere i test mancanti per InMemoryMovimentoRepository.
```

**Cosa dovresti vedere:** richieste di permesso per creare `src/test/java/it/workshop/banca/repository/InMemoryMovimentoRepositoryTest.java` e per eseguire `mvn -q test "-Dtest=InMemoryMovimentoRepositoryTest"`; test verdi con nomi in italiano. Esci con `/exit`.

### 7. Aggiungi un hook di conferma (approfondimento facoltativo)

**Perché:** un'istruzione orienta il modello; un hook interviene sugli strumenti intercettati. Questo esempio chiede conferma per i tool shell senza uno script esterno e si prova con un comando innocuo. Se il tempo è poco, osserva la demo del trainer e prosegui.

**Dove:** nel terminale, poi nel prompt di Copilot. Prima della copia controlla che `.github/hooks/conferma-shell.json` non esista già, per non sovrascrivere un file del team.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/hooks | Out-Null
PS> Copy-Item lab-assets/esempi/github/hooks/conferma-shell.json .github/hooks/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/hooks
$ cp lab-assets/esempi/github/hooks/conferma-shell.json .github/hooks/
```

Riavvia Copilot preapprovando soltanto `git status` nel sistema dei permessi. L'hook `preToolUse` chiede comunque conferma per i tool shell intercettati:

```powershell
PS> copilot --allow-tool='shell(git status)'
```

```text
> Esegui solo git status --short e riassumi il risultato, senza modificare file.
```

**Cosa dovresti vedere:** se Copilot invoca il tool shell con `git status --short`, l'hook richiede una conferma nonostante la regola di permesso. Verifica il comando proposto prima di autorizzarlo. Se Copilot non invoca il tool, non hai osservato l'hook; `/env` aiuta a controllare che sia caricato. L'esempio chiede conferma per ogni tool shell: prima del commit puoi rimuovere la copia se non vuoi mantenerlo attivo, seguendo la sezione di rimozione del catalogo.

> [!WARNING]
> L'hook non esamina il contenuto del comando e non intercetta la shell dell'utente o `!`. In modalità non interattiva `ask` può negare la chiamata; un timeout può lasciare proseguire il normale controllo dei permessi. È una demo, non una barriera completa: vedi [limiti e rimozione](../docs/esempi-personalizzazione-copilot.md#4-hook-chiedere-conferma-per-i-tool-shell).

### 8. Collega un server MCP (facoltativo)

**Perché:** un server MCP dà a Copilot nuovi strumenti, qui la ricerca nella documentazione Microsoft Learn. Serve accesso a Internet.

**Dove:** nel terminale, poi nel prompt di Copilot. Esci con `/exit` e copia il file:

**Windows (PowerShell)**

```powershell
PS> Copy-Item lab-assets/lab5/mcp.json .mcp.json
PS> copilot
```

**Codespaces / Linux / macOS (bash)**

```bash
$ cp lab-assets/lab5/mcp.json .mcp.json
$ copilot
```

```text
> /mcp
```

```text
> Usa il server microsoft-learn per trovare la pagina ufficiale su come installare Microsoft Build of OpenJDK
  con winget e riassumila in 3 righe con il link.
```

**Cosa dovresti vedere:** `microsoft-learn` fra i server; poi una richiesta di permesso per lo strumento MCP e un riassunto con un link a learn.microsoft.com.

### 9. Controlla l'ambiente e fai il commit

**Perché:** `/env` mostra tutto ciò che Copilot ha caricato; confrontalo con il Lab 0.

**Dove:** nel prompt di Copilot.

```text
> /env
```

**Cosa dovresti vedere:** le istruzioni, l'agente `revisore-sicurezza`, la skill `test-junit4` e, se hai fatto i passi facoltativi, l'hook `preToolUse` e il server `microsoft-learn`. Poi salva:

```text
> !git add .github src/test
```

Solo se hai fatto il passo 8:

```text
> !git add .mcp.json
```

```text
> !git commit -m "Personalizzazioni Copilot del team"
```

### 10. Prova un plugin locale (facoltativo)

**Perché:** un plugin raccoglie più personalizzazioni. `--plugin-dir` lo carica per un solo processo, senza installarlo o copiare i file nella `.github/` del repository.

**Dove:** dopo `/exit`, nel terminale, su Windows o Codespaces.

```powershell
PS> copilot --plugin-dir ./lab-assets/esempi/plugin-banca-demo plugin list
PS> copilot --plugin-dir ./lab-assets/esempi/plugin-banca-demo skill list
PS> copilot --plugin-dir ./lab-assets/esempi/plugin-banca-demo
```

**Cosa dovresti vedere:** `banca-demo` nell'elenco dei plugin e `diagnosi-test` tra le skill. Nella nuova sessione `/agent` mostra l'agente del plugin e `/skills` la skill. Prova:

```text
> /agent banca-demo:analista-bonifici
> Descrivi il flusso di un giroconto, citando codice e test.
```

Esci con `/exit`: senza ripetere `--plugin-dir`, il plugin non viene più montato. Il [catalogo completo](../docs/esempi-personalizzazione-copilot.md) spiega anche la skill `/banca-demo:diagnosi-test`, la precedenza delle copie locali, l'installazione persistente e la rimozione.

## Verifica finale

- [ ] Hai eseguito direttamente `copilot -p`, letto un flusso JSONL e usato `--agent`.
- [ ] Sai spiegare `-p` rispetto a `-i`, `-s`, `--available-tools` e `--share`.
- [ ] `/env` mostra istruzioni, agente e skill (hook e server MCP solo se configurati).
- [ ] Se hai fatto il passo 7, hai osservato la conferma dell'hook su un comando innocuo.
- [ ] Se hai fatto il passo 10, sai distinguere `--plugin-dir` da un'installazione persistente.
- [ ] I file di `.github/` sono nel commit.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| **ogni** comando di shell viene negato con "hook errored" | il comando dell'hook non parte, ad esempio perché manca `pwsh` | verifica `pwsh --version` e `.github/hooks/conferma-shell.json`; per tornare alla situazione precedente rimuovi solo il file copiato per questo esercizio |
| l'hook alternativo `sicurezza.json` dà `Permission denied` in Codespaces | script `.sh` non eseguibile | `chmod +x tools/hooks/*.sh` |
| l'agente `revisore-sicurezza` non compare | CLI non riavviata o file nella cartella sbagliata | `.github/agents/revisore-sicurezza.agent.md`, poi riavvia |
| il comando del passo 5 segnala un permesso negato | in modalità `-p` nessuno approva | controlla tool visibili e regole; in alternativa usa `/agent revisore-sicurezza` in una sessione interattiva |
| `/mcp` mostra il server non connesso | rete o policy MCP | il passo è facoltativo: saltalo |
| `/skills` non mostra `test-junit4` | cartella copiata male | deve esistere `.github/skills/test-junit4/SKILL.md` |

## Se sei rimasto indietro

I file pronti sono in `lab-assets/lab5/`: copia quelli dei passi 3, 4 e 6, riavvia Copilot e controlla con `/env`. Poi esegui almeno il comando del passo 1: copiare configurazioni non sostituisce la pratica con la CLI.

Gli esempi in `scripts/copilot/` restano facoltativi: aprili solo dopo aver eseguito i comandi direttamente, per riconoscere le stesse opzioni in un'automazione.

## Per approfondire

- [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- [Esempi: istruzioni, agenti, skill, hook e plugin](../docs/esempi-personalizzazione-copilot.md)
- [Riferimento comandi della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Microsoft Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

- Confronta l'hook di conferma con l'esempio `lab-assets/lab5/github/hooks/sicurezza.json`: quali tool intercetta ciascuno, quale analizza il comando e quali sono i limiti?
- Modifica l'agente per usare un modello specifico (`model:` nell'intestazione) e confronta il costo con `/usage`.
