# Lab 5 · Automazione e personalizzazione

**Modulo del deck:** 6 · Automazione e personalizzazione (slide "Modalità programmatica: copilot -p negli script", "Le leve di personalizzazione", "Custom agents", "Agent skills e hooks", "MCP", "Personalizzare la CLI") · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Usare Copilot dentro uno script con `copilot -p`, concedendo solo i permessi necessari.
- Ottenere un output strutturato (JSONL) da usare in pipeline e CI.
- Aggiungere al repository istruzioni per percorso, un custom agent, una skill e un hook.
- Capire la differenza tra un'istruzione (una richiesta al modello) e un hook (una regola garantita).

## Prima di iniziare

- [ ] Hai completato il [Lab 4](04-permessi-e-sicurezza.md) e sei ancora sul branch `fix/bug-101-103`.
- [ ] Nessuna sessione di Copilot è aperta (`/exit`).
- [ ] Su Windows hai PowerShell 7 (`pwsh`): l'hook lo usa.
- [ ] La cartella `lab-assets/lab5/` contiene i file pronti: la cartella si chiama `github` senza punto apposta, così Copilot non li carica finché non li copi.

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

**Parte A · Automazione con `copilot -p`.** Un prompt, una risposta, poi la CLI termina. Nessuno approva i permessi: per questo si concedono solo quelli necessari.

### 1. Riassumi i commit con permessi minimi

**Perché:** vedi Copilot usato come un normale comando dentro uno script.

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> ./scripts/copilot/riassumi-commit.ps1
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/copilot/riassumi-commit.sh
```

**Cosa dovresti vedere:** una riga per ciascuno degli ultimi 5 commit, con hash breve, autore e cosa cambia. Apri lo script: usa `-p` (prompt), `-s` (solo la risposta), `--allow-tool='shell(git:*)'`, `--deny-tool='shell(git push)'` e `--deny-tool='write'` (nessuna scrittura).

### 2. Produci un output strutturato (JSONL)

**Perché:** JSONL (un oggetto JSON per riga) si elabora facilmente in pipeline e CI.

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> ./scripts/copilot/report-todo.ps1
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/copilot/report-todo.sh
```

**Cosa dovresti vedere:** `Record JSON in report-todo.jsonl: N` e i primi record. Lo script usa `--output-format json` e `--available-tools='view,grep,glob'`: il modello può solo leggere e cercare. Il file `report-todo.jsonl` è ignorato da git.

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

**Perché:** lo stesso agente si usa anche negli script.

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> ./scripts/copilot/review-sicurezza.ps1
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/copilot/review-sicurezza.sh
```

**Cosa dovresti vedere:** un report di sicurezza sul package `legacy` con una tabella finale ordinata per rischio e il messaggio `Sessione completa salvata in review-sicurezza.md`. Lo script usa `copilot --agent revisore-sicurezza -p ... --share`.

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

### 7. Aggiungi l'hook di sicurezza

**Perché:** un'istruzione è una richiesta al modello; un hook è codice che gira **prima** di ogni comando e può negarlo sempre.

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/hooks | Out-Null
PS> Copy-Item lab-assets/lab5/github/hooks/sicurezza.json .github/hooks/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/hooks
$ cp lab-assets/lab5/github/hooks/sicurezza.json .github/hooks/
```

Riavvia Copilot e chiedi un comando pericoloso:

```powershell
PS> copilot
```

```text
> Esegui git reset --hard
```

**Cosa dovresti vedere:** nessuna richiesta di permesso: il comando viene negato e Copilot riporta il motivo `git reset --hard cancella il lavoro non salvato: chiedi conferma al trainer`. Lo script è `tools/hooks/blocca-comandi-pericolosi.ps1` (Windows) o `.sh` (Codespaces).

> [!WARNING]
> Se compare una richiesta di permesso per `git reset --hard`, l'hook non è attivo: rispondi **no**. Controlla che il file sia in `.github/hooks/` e che la cartella sia attendibile (Lab 0), poi riavvia Copilot.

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

**Cosa dovresti vedere:** le istruzioni, l'agente `revisore-sicurezza`, la skill `test-junit4`, l'hook `preToolUse` e, se hai fatto il passo 8, il server `microsoft-learn`. Poi salva:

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

## Verifica finale

- [ ] `/env` mostra istruzioni, agente, skill e hook (e il server MCP, se configurato).
- [ ] L'hook nega `git reset --hard` senza chiedere il permesso.
- [ ] I file di `.github/` sono nel commit.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| **ogni** comando di shell viene negato con "hook errored" | lo script dell'hook non parte (manca `pwsh` o la execution policy lo blocca) | installa PowerShell 7 oppure `Unblock-File tools/hooks/*.ps1`; in emergenza aggiungi `"disableAllHooks": true` in `.github/hooks/sicurezza.json` |
| in Codespaces l'hook dà `Permission denied` | script `.sh` non eseguibile | `chmod +x tools/hooks/*.sh` |
| l'agente `revisore-sicurezza` non compare | CLI non riavviata o file nella cartella sbagliata | `.github/agents/revisore-sicurezza.agent.md`, poi riavvia |
| lo script del passo 5 si ferma su un permesso | in modalità `-p` nessuno approva | in una sessione: `/agent revisore-sicurezza` e chiedi la stessa revisione |
| `/mcp` mostra il server non connesso | rete o policy MCP | il passo è facoltativo: saltalo |
| `/skills` non mostra `test-junit4` | cartella copiata male | deve esistere `.github/skills/test-junit4/SKILL.md` |

## Se sei rimasto indietro

I file pronti sono in `lab-assets/lab5/`: esegui solo i comandi di copia dei passi 3, 4, 6 e 7, riavvia Copilot e controlla con `/env`.

## Per approfondire

- [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- [Riferimento comandi della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Microsoft Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

- Aggiungi una regola all'hook, in entrambi gli script di `tools/hooks/` (per esempio per `git clean`), e verifica. Nota: `mvn deploy` è già bloccato.
- Modifica l'agente per usare un modello specifico (`model:` nell'intestazione) e confronta il costo con `/usage`.
