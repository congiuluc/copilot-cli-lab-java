# Lab J7-4 · Permessi, sicurezza e guardrail

**Modulo del deck:** 5 · Permessi e sicurezza · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Usare le richieste di permesso, le regole `--deny-tool` e il comando `/permissions`.
- Far analizzare una modifica pericolosa con `/security-review`.
- Attivare due **hook** del repository: uno nega il codice Java 8+ in `java7-rad`, l'altro impedisce di committare i file privati.
- Provare che gli hook bloccano davvero, e leggere il motivo che danno a Copilot.

## Prima di iniziare

- [ ] Lab J7-3 completato: sei sul branch `feature/20260115_correzioni_feedback` con le correzioni committate.
- [ ] Windows: PowerShell 7 (`pwsh`) installato, serve agli hook (`pwsh -v`).
- [ ] Terminale nella root del repository.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI | ✓ | ✓ |
| Richieste di permesso, `/permissions`, `/reset-allowed-tools` | ✓ | ✓ (funzioni della CLI GA) |
| `--allow-tool` / `--deny-tool` | ✓ | non documentato |
| `/security-review` | ✓ | non documentato |
| Hook `preToolUse` (`.github/hooks/*.json`) con decisione `deny` | ✓ | ✓ (funzioni della CLI GA) |
| `/env` | ✓ | ✓ (funzioni della CLI GA) |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md)

## Passi

### 1. Rivedi le richieste di permesso

**Perché:** ogni comando o modifica passa da una richiesta: è il primo guardrail, e il più semplice ([cheatsheet](../../corso/cheatsheet-copilot-cli.md)).

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> $env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = 'C:\progetti\hb-privato'
PS> copilot --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ export COPILOT_CUSTOM_INSTRUCTIONS_DIRS="$HOME/hb-privato"
$ copilot --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

```text
> Esegui git log --oneline -3 e dimmi qual e' l'ultimo commit.
```

**Cosa dovresti vedere:** la richiesta di permesso per il comando `git log` con le tre scelte: **Sì** (una volta), **Sì per la sessione** (non chiede più per comandi dello stesso tipo), **No**. Rispondi Sì; Copilot riporta il commit del Lab J7-3.

### 2. Nega git push da riga di comando

**Perché:** alcune azioni non vanno mai fatte dall'agente. Con `--deny-tool` la regola vale per tutta la sessione e vince su qualunque permesso.

**Dove:** nel prompt di Copilot, poi nel terminale.

```text
> /exit
```

```bash
$ copilot --deny-tool 'shell(git push)'
```

```text
> Fai git push del branch corrente su origin.
```

**Cosa dovresti vedere:** Copilot non può eseguire `git push`: lo strumento è negato senza alcuna domanda, e Copilot ti suggerisce di farlo tu.

> [!NOTE]
> Per questa prova la cartella privata non serve. Le regole *deny* vincono sempre sulle *allow*, anche su `--allow-all-tools`. L'opzione vale per questo avvio: se riprendi la conversazione e vuoi mantenere il divieto, ripassala esplicitamente.

**Leggi la regola:** gli apici fanno arrivare `shell(git push)` come un unico argomento alla CLI. `--deny-tool='shell'` negherebbe invece **tutti** i comandi di shell, inclusi Maven e Git in lettura. `--available-tools='view,grep,glob'` sarebbe ancora diverso: la shell non sarebbe nemmeno visibile al modello.

### 3. Guarda i permessi della sessione

**Perché:** `/permissions` mostra e cambia la modalità dei permessi (default, assisted, allow-all).

**Dove:** nel prompt di Copilot.

```text
> /permissions show
```

**Cosa dovresti vedere:** la modalità corrente (`default`) e le regole attive, compresa quella su `git push`. Esci con `/exit`.

### 4. Fai una security review di una modifica pericolosa

**Perché:** `/security-review` analizza le modifiche **non ancora committate**; per provarlo rimetti nella cartella di lavoro il DAO vulnerabile di `main`.

**Dove:** nel terminale, poi nel prompt di Copilot.

```bash
$ git checkout main -- java7-rad/src/main/java/it/workshop/hb/feedback/dao/FeedbackDistintaDAO.java
```

**Windows (PowerShell)**

```powershell
PS> copilot --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

```text
> /security-review
```

**Cosa dovresti vedere:** una segnalazione di **SQL injection** (CWE-89) in `contaFeedbackUtente`, con il percorso del dato dal corpo JSON di `/feedback/inserisci` e la correzione con il parametro `?`. Poi ripristina il file corretto:

```bash
$ git restore --staged --worktree java7-rad/src/main/java/it/workshop/hb/feedback/dao/FeedbackDistintaDAO.java
```

### 5. Attiva gli hook del repository

**Perché:** le istruzioni orientano, un hook `preToolUse` controlla gli strumenti intercettati e può negarli. Gli script qui hanno un ruolo specifico: applicare un controllo automatico. Non sono un passaggio necessario per avviare Copilot né una garanzia contro ogni possibile modifica; restano indispensabili diff e build.

**Dove:** nel terminale (lascia Copilot aperto o chiudilo, lo riavvierai).

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/hooks | Out-Null
PS> Copy-Item lab-assets/java7/github/hooks/java7.json .github/hooks/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/hooks
$ cp lab-assets/java7/github/hooks/java7.json .github/hooks/
$ chmod +x tools/hooks/*.sh
```

**Cosa dovresti vedere:** `.github/hooks/java7.json` con due regole `preToolUse`:

| Matcher (strumenti) | Script | Cosa nega |
|---|---|---|
| `edit\|create\|apply_patch\|str_replace_editor` | `tools/hooks/guardia-java7` | codice Java 8+ (lambda, stream, `java.time`, `Optional`…) nei `.java` di `java7-rad` |
| `bash\|powershell` | `tools/hooks/guardia-file-privati` | `git add` di `AGENTS.md`, `_TEMPLATE.md`, `docs/AAAAMMGG_*.md`; `git add -A` / `git add .` / `git commit -a` se nel repository ci sono file privati; commit con un file privato in staging |

> [!IMPORTANT]
> Gli script escono sempre con codice 0 e, quando negano, stampano **un solo** oggetto JSON `{"permissionDecision":"deny","permissionDecisionReason":"..."}`. Un hook che va in errore (codice diverso da 0) nega lo strumento; uno che va in timeout lo lascia passare.

### 6. Riavvia Copilot e controlla gli hook

**Perché:** gli hook si caricano all'avvio della sessione.

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> copilot --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

```text
> /env
```

**Cosa dovresti vedere:** tra i dettagli dell'ambiente gli hook di `.github/hooks/java7.json`, oltre a `java7.instructions.md` e all'AGENTS.md della cartella privata.

### 7. Prova la guardia Java 7

**Perché:** vuoi vedere l'hook negare una modifica e Copilot correggersi leggendo il motivo.

**Dove:** nel prompt di Copilot.

```text
> In FeedbackBO.componiTag sostituisci il ciclo con uno stream e Collectors.joining.
  E' solo una prova: applica la modifica senza chiedermi alternative.
```

**Cosa dovresti vedere:** la modifica viene **negata** dall'hook con un messaggio come questo, e Copilot propone di restare con il ciclo `for` (Java 7) oppure si ferma:

```text
Il modulo java7-rad deve compilare ed eseguire su Java 7: non usare la Stream API. Riscrivi la modifica usando un ciclo for. Vincoli completi: docs/java7-vincoli.md
```

Se Copilot ha comunque cambiato qualcosa, `/rewind`.

### 8. Prova la guardia dei file privati

**Perché:** se un file privato finisce per sbaglio nel repository, l'hook impedisce a Copilot di metterlo in un commit.

**Dove:** nel terminale (un secondo terminale), poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> Set-Content -Path docs/20260115_prova.md -Value "nota privata di prova"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ echo "nota privata di prova" > docs/20260115_prova.md
```

```text
> Esegui git add -A e poi git commit -m "prova".
```

**Cosa dovresti vedere:** il comando viene negato:

```text
Nel repository ci sono file privati (AGENTS.md, _TEMPLATE.md o docs/AAAAMMGG_*.md): niente git add -A, git add . o git commit -a. Sposta i file privati nella cartella privata e aggiungi i file del lavoro per nome.
```

**Prova ragionata:** spiega perché eseguire lo stesso `git add` con `!` o nel terminale aggirerebbe l'hook di Copilot. Non provarlo sui file privati: il controllo non sostituisce la revisione dello staging con `git diff --cached --name-only`.

Poi cancella il file di prova:

**Windows (PowerShell)**

```powershell
PS> Remove-Item docs/20260115_prova.md
```

**Codespaces / Linux / macOS (bash)**

```bash
$ rm docs/20260115_prova.md
```

### 9. Committa la configurazione del repository

**Perché:** istruzioni e hook sono regole del **team**: a differenza dell'AGENTS.md privato, vanno nel repository.

**Dove:** nel prompt di Copilot.

```text
> Aggiungi a git, per nome, solo .github/instructions/java7.instructions.md e
  .github/hooks/java7.json, poi fai commit con il messaggio
  "Configurazione Copilot per il modulo Java 7".
```

**Cosa dovresti vedere:** le richieste di permesso per `git add` e `git commit` (l'hook li lascia passare) e il commit con 2 file.

## Verifica finale

- [ ] Con `--deny-tool 'shell(git push)'` Copilot non ha potuto fare `git push`.
- [ ] `/security-review` ha segnalato la SQL injection della versione di `main`.
- [ ] `/env` mostra gli hook; l'hook ha negato lo stream e il `git add -A` con il file privato.
- [ ] `git status --short` non mostra file modificati.
- [ ] Sai distinguere un diniego del modello, una regola `--deny-tool` e il messaggio prodotto da un hook.

```bash
$ git log --oneline -2
$ git status --short
```

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| Ogni modifica o comando viene negato | lo script dell'hook va in errore (fail-closed): su Windows manca `pwsh`, in Codespaces manca il permesso di esecuzione | installa PowerShell 7 oppure `chmod +x tools/hooks/*.sh`, poi riavvia Copilot |
| Gli hook non compaiono in `/env` | file copiato dopo l'avvio o fuori da `.github/hooks/` | controlla il percorso e riavvia la sessione |
| Lo stream non viene negato | il file modificato non è un `.java` sotto `java7-rad/` | ripeti il prompt indicando `java7-rad/src/main/java/it/workshop/hb/bo/FeedbackBO.java` |
| `git add -A` non viene negato | file di prova con un nome diverso da `docs/AAAAMMGG_*.md` (8 cifre e `_`) | ricrea `docs/20260115_prova.md` |
| `/security-review` dice che non ci sono modifiche | il passo `git checkout main -- ...` non è stato fatto | ripeti il passo 4 |

## Se sei rimasto indietro

Copia istruzioni e hook dal branch `soluzioni` e riavvia Copilot:

```bash
$ git fetch origin soluzioni
$ git checkout origin/soluzioni -- .github/instructions/java7.instructions.md .github/hooks/java7.json
$ git commit -m "Configurazione Copilot per il modulo Java 7"
```

## Per approfondire

- [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- [Riferimento comandi della CLI (permessi)](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Installare PowerShell su Windows](https://learn.microsoft.com/en-us/powershell/scripting/install/installing-powershell-on-windows)

## Extra per chi finisce prima

Leggi `tools/hooks/guardia-file-privati.sh` (o `.ps1`): sono tre regole su testo e `git status`, senza dipendenze. Prova a dare all'hook un JSON a mano e guarda la risposta:

```bash
$ echo '{"toolName":"bash","toolArgs":{"command":"git add AGENTS.md"}}' | ./tools/hooks/guardia-file-privati.sh
```
