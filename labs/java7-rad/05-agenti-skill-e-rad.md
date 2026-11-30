# Lab J7-5 · Agente revisore, skill e Copilot dentro RAD

**Modulo del deck:** 6 · Automazione e personalizzazione · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Aggiungere al repository un **custom agent** di sola lettura, `revisore-java7`, con la checklist del progetto.
- Aggiungere una **skill**, `verifica-manuale-j7`, che prepara i passi di verifica manuale in debug locale.
- Eseguire direttamente `copilot --agent` e `copilot -p`, comprendendo le opzioni prima dell'integrazione facoltativa in RAD.
- Eseguire la prova manuale in debug locale con `DebugLocaleFeedback`.

## Prima di iniziare

- [ ] Lab J7-4 completato: istruzioni e hook committati sul branch `feature/20260115_correzioni_feedback`.
- [ ] Windows: progetto `hb-feedback-j7` aperto in RAD (Lab J7-0, passo 3).
- [ ] Terminale nella root del repository.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI | ✓ | ✓ |
| Custom agent (`.github/agents/*.agent.md`), `/agent` | ✓ | ✓ (funzioni della CLI GA) |
| Skill (`.github/skills/NOME/SKILL.md`), `/skills` | ✓ | ✓ (funzioni della CLI GA) |
| Modalità programmatica `copilot -p` con `-s` (strumenti esterni di RAD) | ✓ | ✓ (funzioni della CLI GA) |
| `--available-tools`, `--allow-all-tools` | ✓ | non documentato |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md)

## Passi

### 1. Aggiungi agente e skill al repository

**Perché:** un **agente** è un Copilot specializzato con le sue istruzioni e i suoi strumenti; una **skill** è una procedura che Copilot carica quando serve ([cheatsheet](../../corso/cheatsheet-copilot-cli.md)).

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/agents, .github/skills | Out-Null
PS> Copy-Item lab-assets/java7/github/agents/revisore-java7.agent.md .github/agents/
PS> Copy-Item -Recurse lab-assets/java7/github/skills/verifica-manuale-j7 .github/skills/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/agents .github/skills
$ cp lab-assets/java7/github/agents/revisore-java7.agent.md .github/agents/
$ cp -r lab-assets/java7/github/skills/verifica-manuale-j7 .github/skills/
```

**Cosa dovresti vedere:** `.github/agents/revisore-java7.agent.md` e `.github/skills/verifica-manuale-j7/SKILL.md`. Apri l'agente: ha solo gli strumenti `read` e `search` e una checklist in 9 punti.

### 2. Controlla che siano caricati

**Perché:** agenti e skill, come gli hook, si caricano all'avvio della sessione.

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
> /agent
> /skills
```

**Cosa dovresti vedere:** `revisore-java7` nell'elenco degli agenti (premi `Esc` per non selezionarlo ancora) e `verifica-manuale-j7` tra le skill.

### 3. Fai rivedere le correzioni del Lab J7-3

**Perché:** il revisore applica sempre la stessa checklist del progetto e non può modificare nulla.

**Dove:** nel prompt di Copilot.

```text
> /agent revisore-java7
> Rivedi java7-rad/src/main/java/it/workshop/hb/feedback/dao/FeedbackDistintaDAO.java
  e i file di java7-rad/config/coll-b corretti per BUG-J7-01 e BUG-J7-02.
```

**Cosa dovresti vedere:** l'analisi punto per punto e la tabella finale con i 9 punti (`ok`, `da correggere`, `non applicabile`). Per queste correzioni ti aspetti tutti `ok` o `non applicabile`. Se il revisore propone di aggiungere test JUnit, la sua checklist (punto 8) è stata ignorata: faglielo notare.

**Alternativa:** `copilot --agent revisore-java7` seleziona il ruolo all'avvio; `/agent revisore-java7` lo cambia nella sessione corrente. In entrambi i casi conserva il contesto privato con variabile e `--add-dir` se serve alla richiesta. L'agente è un ruolo; la skill del passo successivo è invece una procedura.

### 4. Prepara la verifica manuale con la skill

**Perché:** in un progetto legacy come questo non ci sono test automatici: prima del rilascio qualcuno prova a mano, e i passi vanno scritti.

**Dove:** nel prompt di Copilot, in una sessione nuova senza l'agente revisore: `/exit` e ripeti il comando `copilot --add-dir ...` del passo 2. Non passare `--agent`.

```text
> Usa la skill verifica-manuale-j7 per preparare i passi di verifica manuale delle
  correzioni BUG-J7-01 e BUG-J7-02 (ultimo commit del branch). Non modificare file.
```

**Cosa dovresti vedere:** una tabella `# | Passo | Dove | Atteso | Esito` con, per esempio: avvio di "Debug locale feedback" con `-Dhb.config.dir=config/coll-b`, `operazioniMinimeTraRichieste=5` in Console, breakpoint in `FeedbackDistintaDAO.contaFeedbackUtente` con lo SQL che termina con `COD_UTENTE = ?`, e una tabella degli ambienti con chiave e logger presenti ovunque.

### 5. Esegui la prova in debug locale

**Perché:** è la verifica che il team fa davvero, senza WebSphere né database: `DebugLocaleFeedback` usa i file veri dell'ambiente e DAO in memoria.

**Dove:** in RAD/Eclipse (Windows) oppure nel terminale (Codespaces).

**Windows, in RAD:** apri `FeedbackBO.java`, metti un breakpoint nella prima riga di `recuperaConfig()`, poi **Run › Debug Configurations › Java Application › Debug locale feedback (config local) › Debug**. Ispeziona `config` con **F6** (step over) e premi **F8** per continuare.

**Codespaces / Linux / macOS (bash)**

```bash
$ cd java7-rad && mvn -q test-compile && java -cp "target/classes:target/test-classes:lib/*" -Dhb.config.dir=config/local it.workshop.hb.bo.DebugLocaleFeedback; cd ..
```

**Cosa dovresti vedere:** nella Console (RAD) o nel terminale:

```text
Ambiente di configurazione: config/local (hb.log.dir=target/log)
GET /feedback/configurazione -> enabled=true, giorniMinimiTraRichieste=7, operazioniMinimeTraRichieste=5
POST /feedback/inserisci (distinta esistente) -> valido
POST /feedback/inserisci (stesso utente, subito dopo) -> errore: Feedback gia' registrato negli ultimi 7 giorni
POST /feedback/inserisci (distinta inesistente) -> errore: Distinta non trovata per codContratto/numDistinta indicati
HB_FEEDBACK_OPERAZIONE <- contratto 0000000DEMO, distinta 184562, voto 4, tags INTUITIVA,RAPIDA, importo 1250.00 EUR
```

Tra queste righe compaiono anche i messaggi del logger `FeedbackDistinta`.

### 6. Spiega un file direttamente dal terminale

**Perché:** prima di affidarti a uno strumento esterno di RAD, devi saper leggere ed eseguire il comando che usa.

**Dove:** nel terminale, nella root del repository, su Windows o Codespaces.

```powershell
PS> copilot -p "Spiega in italiano java7-rad/src/main/java/it/workshop/hb/cache/CacheHb.java in massimo 15 righe. Non modificare file." -s --no-color --available-tools='view,grep,glob' --allow-all-tools
```

| Opzione | Perché è qui | Alternativa |
|---|---|---|
| `-p` / `--prompt` | una richiesta e poi termina | `-i` lascia aperta la conversazione per approfondire |
| `-s` / `--silent` | stampa solo la risposta | omettila per vedere anche le statistiche |
| `--no-color` | testo senza colori, utile nella Console RAD | omettila nel tuo terminale |
| `--available-tools` | limita il modello a lettura e ricerca | senza filtro devi valutare anche i permessi di modifica e shell |
| `--allow-all-tools` | approva i soli strumenti esposti dal filtro precedente | non usarlo da solo come scorciatoia per tutti i permessi |

**Cosa dovresti vedere:** la spiegazione, poi di nuovo il prompt del terminale. Questo comando non necessita della cartella privata perché legge solo il file del repository.

**Prova tu:** sostituisci `-p` con `-i`, mantieni il filtro e chiedi `Quale metodo gestisce gli errori della cache? Cita il codice`. Esci con `/exit`. Per una review rapida puoi aggiungere `--agent revisore-java7` al comando non interattivo e cambiare il prompt da spiegazione a revisione.

### 7. Ripeti da RAD (facoltativo, solo Windows)

**Perché:** gli strumenti esterni di RAD chiamano `copilot -p` in sola lettura sul file selezionato e mostrano la risposta nella Console, senza lasciare l'IDE.

**Dove:** in RAD/Eclipse.

1. Nel *Project Explorer* seleziona `src/main/java/it/workshop/hb/cache/CacheHb.java`.
2. **Run › External Tools › Copilot CLI - spiega il file selezionato**.
3. Seleziona `FeedbackDistintaDAO.java` e lancia **Copilot CLI - revisione Java 7 del file selezionato**.

**Cosa dovresti vedere:** nella Console di RAD la spiegazione di `CacheHb` (lettura best-effort, lista vuota in caso di errore) e poi la revisione del DAO, che non dovrebbe trovare problemi dopo il Lab J7-3. Il comando eseguito è nel file `java7-rad/rad/copilot-file.ps1`:

```powershell
PS> copilot -p $prompt -s --no-color '--available-tools=view,grep,glob' --allow-all-tools
```

> [!NOTE]
> In modalità `-p` i tool che richiedono approvazione devono essere autorizzati in anticipo: qui `--allow-all-tools` è abbinato al filtro di sola lettura. **Run › External Tools › Copilot CLI - terminale nel repository** usa ancora l'helper `avvia-copilot-j7` come comodità di integrazione. Non è necessario per svolgere il lab dal terminale.

### 8. Committa agente e skill

**Perché:** come istruzioni e hook, sono strumenti del team.

**Dove:** nel terminale.

```bash
$ git add .github/agents/revisore-java7.agent.md .github/skills/verifica-manuale-j7/SKILL.md
$ git commit -m "Agente revisore-java7 e skill verifica-manuale-j7"
```

**Cosa dovresti vedere:** il commit con 2 file.

## Verifica finale

- [ ] `/agent` mostra `revisore-java7` e `/skills` mostra `verifica-manuale-j7`.
- [ ] Il revisore ha prodotto la tabella dei 9 punti.
- [ ] La prova in debug locale stampa `operazioniMinimeTraRichieste=5` e i tre esiti di `inserisci`.
- [ ] Hai eseguito il comando del passo 6 e sai spiegare perché `-p` termina e `-i` resta aperto.
- [ ] Se hai fatto il passo facoltativo, gli strumenti esterni rispondono nella Console di RAD.

```text
> /env
```

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `revisore-java7` non compare in `/agent` | file copiato dopo l'avvio o nome senza `.agent.md` | controlla `.github/agents/revisore-java7.agent.md` e riavvia la sessione |
| La skill non compare in `/skills` | cartella copiata senza il file `SKILL.md` o in un livello sbagliato | deve essere `.github/skills/verifica-manuale-j7/SKILL.md` |
| Lo strumento esterno non scrive nulla nella Console | nessun file selezionato, o Copilot non nel PATH di RAD | seleziona un file nell'editor; riavvia RAD dopo aver installato Copilot |
| `ClassNotFoundException: org.apache.log4j...` lanciando `java -cp` | jar non scaricati | ripeti il comando `dependency:copy-dependencies` del Lab J7-0 |
| La prova in debug mostra `operazioniMinimeTraRichieste=0` | VM argument con un ambiente diverso da `local` o correzione BUG-J7-01 mancante | controlla `-Dhb.config.dir=config/local`; per `coll-b` serve il Lab J7-3 |

## Se sei rimasto indietro

```bash
$ git fetch origin soluzioni
$ git checkout origin/soluzioni -- .github/agents/revisore-java7.agent.md .github/skills/verifica-manuale-j7/SKILL.md
$ git commit -m "Agente revisore-java7 e skill verifica-manuale-j7"
```

## Per approfondire

- [Custom agents: configurazione](https://docs.github.com/en/copilot/reference/custom-agents-configuration)
- [Riferimento comandi della CLI (`-p`, `-s`, `--available-tools`)](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

Nel [catalogo di esempi](../../docs/esempi-personalizzazione-copilot.md) prova la skill `diagnosi-test` anche sul percorso B, caricandola da sola oppure con il plugin locale `banca-demo`. Il suo agente analizza invece i bonifici del percorso A. Confronta `test` e `verify` per il controllo delle API Java 7.

Usa l'agente in modalità non interattiva, utile per un controllo rapido prima di ogni commit:

```bash
$ copilot --agent revisore-java7 -p "Rivedi java7-rad/src/main/java/it/workshop/hb/bo/FeedbackBO.java" -s --allow-all-tools
```
