# Lab J7-5 · Agente revisore, skill e Copilot dentro RAD

**Modulo del deck:** 6 · Automazione e personalizzazione · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Aggiungere al repository un **custom agent** di sola lettura, `revisore-java7`, con la checklist del progetto.
- Aggiungere una **skill**, `verifica-manuale-j7`, che prepara i passi di verifica manuale in debug locale.
- Usare Copilot **da dentro RAD** con gli strumenti esterni (spiegazione e revisione del file selezionato).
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
PS> ./scripts/j7/avvia-copilot-j7.ps1
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/j7/avvia-copilot-j7.sh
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

### 4. Prepara la verifica manuale con la skill

**Perché:** in un progetto legacy come questo non ci sono test automatici: prima del rilascio qualcuno prova a mano, e i passi vanno scritti.

**Dove:** nel prompt di Copilot, in una sessione nuova senza l'agente revisore: `/exit` e riavvia con `avvia-copilot-j7`.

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

### 6. Spiega e rivedi un file da RAD (solo Windows)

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
> In modalità non interattiva (`-p`) serve `--allow-all-tools`; `--available-tools=view,grep,glob` garantisce che Copilot possa solo leggere. **Run › External Tools › Copilot CLI - terminale nel repository** apre invece una finestra con la sessione interattiva, avviata con `avvia-copilot-j7`.

### 7. Fai lo stesso dal terminale (Codespaces)

**Perché:** in Codespaces non c'è RAD, ma il comando è lo stesso.

**Dove:** nel terminale, nella root del repository.

```bash
$ copilot -p "Spiega in italiano il file java7-rad/src/main/java/it/workshop/hb/cache/CacheHb.java in massimo 15 righe. Non modificare file." -s --available-tools=view,grep,glob --allow-all-tools
```

**Cosa dovresti vedere:** solo la risposta (l'opzione `-s` toglie le statistiche), senza richieste di permesso.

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
- [ ] Windows: gli strumenti esterni rispondono nella Console di RAD.

```text
> /env
```

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `revisore-java7` non compare in `/agent` | file copiato dopo l'avvio o nome senza `.agent.md` | controlla `.github/agents/revisore-java7.agent.md` e riavvia la sessione |
| La skill non compare in `/skills` | cartella copiata senza il file `SKILL.md` o in un livello sbagliato | deve essere `.github/skills/verifica-manuale-j7/SKILL.md` |
| Lo strumento esterno non scrive nulla nella Console | nessun file selezionato, o Copilot non nel PATH di RAD | seleziona un file nell'editor; riavvia RAD dopo aver installato Copilot |
| `ClassNotFoundException: org.apache.log4j...` lanciando `java -cp` | jar non scaricati | `./scripts/j7/scarica-librerie.sh` |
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

Usa l'agente in modalità non interattiva, utile per un controllo rapido prima di ogni commit:

```bash
$ copilot --agent revisore-java7 -p "Rivedi java7-rad/src/main/java/it/workshop/hb/bo/FeedbackBO.java" -s --allow-all-tools
```
