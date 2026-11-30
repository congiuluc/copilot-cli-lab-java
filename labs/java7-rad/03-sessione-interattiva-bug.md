# Lab J7-3 · Sessione interattiva: due bug realistici

**Modulo del deck:** 4 · Sessione interattiva · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Lavorare in una sessione interattiva con `@file`, `!comando`, `/diff` e `/rewind`.
- Correggere un bug di **configurazione per ambiente** (BUG-J7-01) e una **SQL injection** (BUG-J7-02) senza toccare altro.
- Rispondere alle richieste di permesso con giudizio (Sì una volta, Sì per la sessione, No).
- Verificare con i test e committare **per nome** solo i file corretti.

## Prima di iniziare

- [ ] Lab J7-0 completato: prima build Maven con i 2 test falliti previsti.
- [ ] Terminale nella root del repository, branch `main` aggiornato.
- [ ] Hai letto [BUG-J7-01](../../docs/issues/BUG-J7-01-config-ambiente-mancante.md) e [BUG-J7-02](../../docs/issues/BUG-J7-02-sql-concatenato.md).

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI, `@file`, `!comando`, `/diff`, `/rewind` | ✓ | ✓ (funzioni della CLI GA) |
| `#numero` (issue nel contesto) | ✓ | non documentato |
| Richieste di permesso (Sì una volta / Sì per la sessione / No) | ✓ | ✓ (funzioni della CLI GA) |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md)

## Passi

### 1. Crea il branch delle correzioni

**Perché:** nel progetto ogni lavoro sta su un branch `feature/<data>_<descrizione>`.

**Dove:** nel terminale.

```bash
$ git switch -c feature/20260115_correzioni_feedback
```

**Cosa dovresti vedere:**

```text
Switched to a new branch 'feature/20260115_correzioni_feedback'
```

### 2. Avvia Copilot e riproduci BUG-J7-01

**Perché:** prima di correggere, conferma il bug. `!` esegue un comando nella shell locale senza passare da Copilot: l'output **non** entra nel contesto ([cheatsheet](../../corso/cheatsheet-copilot-cli.md)).

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> $env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = 'C:\progetti\hb-privato'
PS> copilot -n j7-bugfix --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ export COPILOT_CUSTOM_INSTRUCTIONS_DIRS="$HOME/hb-privato"
$ copilot -n j7-bugfix --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

Nel prompt di Copilot:

```text
> !mvn -f java7-rad/pom.xml test "-Dtest=ConfigurazioneAmbientiTest"
```

**Cosa dovresti vedere:** il test fallisce e il messaggio elenca i problemi di `coll-b`.

```text
coll-b/config.properties: manca la chiave feedback.operazioniMinimeTraRichieste
coll-b/log4j.properties: manca il logger log4j.logger.FeedbackDistinta
```

### 3. Fai analizzare e correggere BUG-J7-01

**Perché:** chiedi prima la causa e poi la correzione minima: niente modifiche in altri ambienti né "migliorie".

**Dove:** nel prompt di Copilot.

```text
> Leggi @docs/issues/BUG-J7-01-config-ambiente-mancante.md. Confronta
  java7-rad/config/coll-b con java7-rad/config/coll e correggi solo coll-b:
  aggiungi la chiave mancante con lo stesso valore degli altri ambienti e il logger
  FeedbackDistinta con il suo appender, nello stile del file. Non toccare altri file.
```

**Cosa dovresti vedere:** due richieste di permesso, una per file. Per la prima rispondi **Sì** (una volta); leggi la seconda prima di accettare.

> [!TIP]
> "Sì per la sessione" evita le domande successive per lo stesso tipo di operazione: comodo, ma in un codice legacy preferisci vedere ogni modifica. Le regole si azzerano con `/reset-allowed-tools`.

### 4. Controlla le modifiche con /diff

**Perché:** `/diff` mostra tutte le modifiche della cartella di lavoro: è la tua revisione prima di andare avanti.

**Dove:** nel prompt di Copilot.

```text
> /diff
```

**Cosa dovresti vedere:** solo `java7-rad/config/coll-b/config.properties` (una riga `feedback.operazioniMinimeTraRichieste=5`) e `java7-rad/config/coll-b/log4j.properties` (le righe del logger `FeedbackDistinta`). Muoviti con le frecce, `c` aggiunge un commento su una riga, `Esc` esce.

### 5. Prova /rewind

**Perché:** `/rewind` annulla l'ultimo turno **e ripristina i file**: è la tua rete di sicurezza quando Copilot fa più del richiesto (non esiste un comando di annullamento separato).

**Dove:** nel prompt di Copilot.

```text
> Aggiungi un commento "// TODO rivedere" in cima a
  java7-rad/src/main/java/it/workshop/hb/feedback/dao/FeedbackDistintaDAO.java
```

Accetta la modifica, poi:

```text
> /rewind
> /diff
```

**Cosa dovresti vedere:** dopo `/rewind` il commento sparisce e `/diff` mostra di nuovo solo le due modifiche di `coll-b`.

### 6. Fai analizzare BUG-J7-02

**Perché:** una SQL injection si corregge alla radice (parametri `?`), non filtrando i caratteri "pericolosi".

**Dove:** nel prompt di Copilot.

```text
> Leggi @docs/issues/BUG-J7-02-sql-concatenato.md e
  @java7-rad/src/main/java/it/workshop/hb/feedback/dao/FeedbackDistintaDAO.java.
  Spiega da dove arriva codUtente (segui la chiamata fino al controller REST) e
  perche' e' pericoloso. Non modificare ancora niente.
```

**Cosa dovresti vedere:** `codUtente` arriva dal corpo JSON di `POST /feedback/inserisci`, passa da `FeedbackBO.verificaFrequenza` e finisce concatenato in `SQL_CONTA_FEEDBACK_UTENTE`; con `' OR '1'='1` la condizione è sempre vera.

### 7. Correggi BUG-J7-02

**Perché:** la regola del progetto è "SQL in costanti con soli parametri `?`".

**Dove:** nel prompt di Copilot.

```text
> Correggi contaFeedbackUtente: la costante SQL_CONTA_FEEDBACK_UTENTE deve finire con
  "AND COD_UTENTE = ?" e codUtente va passato come parametro a eseguiConteggio, dopo
  la data. Non cambiare la firma del metodo e non toccare altri metodi.
```

**Cosa dovresti vedere:** un diff di poche righe in `FeedbackDistintaDAO.java`: la costante termina con `= ?` e la chiamata diventa `eseguiConteggio(SQL_CONTA_FEEDBACK_UTENTE, new Timestamp(dal.getTime()), codUtente)`. In RAD premi **F5** sul progetto per vedere il file aggiornato.

### 8. Verifica con i test

**Perché:** ora tutti i test devono passare, e Animal Sniffer conferma che il codice usa solo API di Java 7.

**Dove:** in un secondo terminale nella root del repository (oppure in Copilot con `!` davanti).

```powershell
PS> mvn -f java7-rad/pom.xml verify
```

**Cosa dovresti vedere:** 18 test, nessun fallimento e `BUILD SUCCESS`. `verify` esegue anche Animal Sniffer, mentre `test` si ferma prima del controllo API. `-f` mantiene il terminale nella root e seleziona il modulo giusto.

**Prova l'alternativa:** chiedi a Copilot `Esegui mvn -f java7-rad/pom.xml verify e distingui esito dei test e controllo API Java 7`. Rispetto a `!mvn`, stavolta l'output entra nel contesto e può guidare una correzione.

### 9. Fai il commit dei soli file corretti

**Perché:** si aggiungono a git i file **per nome**: niente `git add -A`, che potrebbe raccogliere file che non vuoi (nel Lab J7-4 un hook lo impedirà).

**Dove:** nel terminale.

```bash
$ git add java7-rad/config/coll-b/config.properties java7-rad/config/coll-b/log4j.properties java7-rad/src/main/java/it/workshop/hb/feedback/dao/FeedbackDistintaDAO.java
$ git commit -m "BUG-J7-01 configurazione coll-b allineata; BUG-J7-02 SQL con parametri"
$ git status --short
```

**Cosa dovresti vedere:** il commit con 3 file; `git status` mostra solo `.github/instructions/` del Lab J7-1, ancora da committare.

> [!NOTE]
> Se il repository è su GitHub e il trainer ha creato le issue, BUG-J7-01 e BUG-J7-02 sono la **#6** e la **#7**: puoi scrivere `#6` nel prompt al posto di `@docs/issues/...` e chiudere le issue nel messaggio di commit (`Fixes #6, fixes #7`) quando il branch arriva su `main`.

## Verifica finale

- [ ] `mvn -f java7-rad/pom.xml verify`: 18 test, 0 falliti, controllo API superato.
- [ ] Il commit contiene solo i due file di `coll-b` e `FeedbackDistintaDAO.java`.
- [ ] In `FeedbackDistintaDAO.java` nessun valore è concatenato nello SQL.

```powershell
PS> git show --stat HEAD
```

Per riprendere la conversazione dopo `/exit`, usa `copilot --resume=j7-bugfix` con `--add-dir` come al passo 2, nello stesso terminale con la variabile impostata. `--continue` è più breve, ma riprende la sessione più recente, non necessariamente quella dei bug.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| Copilot modifica anche `local`, `coll` o altri ambienti | prompt troppo generico | `/rewind` e ripeti il passo 3 con "correggi solo coll-b" |
| Copilot "sanifica" `codUtente` con `replace("'", "''")` | correzione superficiale | rifiuta (**No**) o `/rewind`; chiedi esplicitamente il parametro `?` |
| `ConfigurazioneAmbientiTest` fallisce ancora | chiave scritta con un nome diverso (maiuscole, spazi) o logger senza il prefisso `log4j.logger.` | confronta con `!git diff` e con il file di `coll` |
| `Undefined reference` di Animal Sniffer | è stata usata un'API di Java 8 | `/rewind` e chiedi la stessa modifica in Java 7 |
| RAD non mostra le modifiche | refresh del workspace non attivo | **F5** sul progetto oppure attiva *Refresh using native hooks or polling* |

## Se sei rimasto indietro

Prendi le correzioni dal branch `soluzioni` (il DTO serve perché il DAO delle soluzioni salva già anche la campagna del Lab J7-6):

```bash
$ git fetch origin soluzioni
$ git checkout origin/soluzioni -- java7-rad/config/coll-b/config.properties java7-rad/config/coll-b/log4j.properties java7-rad/src/main/java/it/workshop/hb/feedback/dao/FeedbackDistintaDAO.java java7-rad/src/main/java/it/workshop/hb/feedback/dto/FeedbackDistintaDTO.java
$ git commit -m "BUG-J7-01 e BUG-J7-02 dalle soluzioni"
```

## Per approfondire

- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Learn: GitHub Copilot](https://learn.microsoft.com/en-us/training/paths/copilot/)

## Extra per chi finisce prima

Guarda BUG-J7-01 come lo vede il collaudo, con la prova in debug locale (`DebugLocaleFeedback`) e la configurazione di `coll-b`: prima su `main`, poi sul tuo branch.

**Windows (PowerShell)**

```powershell
PS> git switch main
PS> cd java7-rad; mvn -q test-compile; java -cp "target/classes;target/test-classes;lib/*" "-Dhb.config.dir=config/coll-b" it.workshop.hb.bo.DebugLocaleFeedback; cd ..
PS> git switch feature/20260115_correzioni_feedback
```

**Codespaces / Linux / macOS (bash)**

```bash
$ git switch main
$ cd java7-rad && mvn -q test-compile && java -cp "target/classes:target/test-classes:lib/*" -Dhb.config.dir=config/coll-b it.workshop.hb.bo.DebugLocaleFeedback; cd ..
$ git switch feature/20260115_correzioni_feedback
```

**Cosa dovresti vedere:** su `main` la riga `GET /feedback/configurazione -> enabled=true, giorniMinimiTraRichieste=7, operazioniMinimeTraRichieste=0`; ripetendo il comando `java` sul tuo branch, `operazioniMinimeTraRichieste=5`. In RAD puoi fare la stessa prova duplicando la configurazione **Run › Debug Configurations › Java Application › Debug locale feedback (config local)** con il VM argument `-Dhb.config.dir=config/coll-b`.
