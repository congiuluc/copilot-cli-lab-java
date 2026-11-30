# Lab J7-6 · Lab integrato: campagne di rilevazione

**Modulo del deck:** 7 · Lab integrato e chiusura · **Durata:** 40' · **Livello:** principiante

## Cosa imparerai

- Implementare una richiesta realistica ([FR-J7-01](../../docs/richieste/FR-J7-01-campagne-feedback.md)) **seguendo il piano** del Lab J7-2, un livello alla volta.
- Consegnare insieme al codice lo **script per i DBA** e la configurazione di **tutti** gli ambienti.
- Verificare con i test di accettazione e con la prova manuale in debug locale.
- Far rivedere il lavoro all'agente e fare un commit **senza file privati**.

## Prima di iniziare

- [ ] Lab J7-2 completato: piano in `docs/20260115_feedback_campagne.md` della cartella privata, registrato nell'indice di AGENTS.md.
- [ ] Lab J7-3, J7-4 e J7-5 completati: sei sul branch `feature/20260115_correzioni_feedback`, con correzioni, istruzioni, hook, agente e skill committati.
- [ ] `git status --short` non mostra file modificati.
- [ ] Tieni aperta l'[analisi tecnica](../../docs/richieste/FR-J7-01-analisi-tecnica.md), sezione "Contratto per i test di accettazione".

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI, `@file`, `!comando`, `/diff`, `/rewind`, `/review` | ✓ | ✓ (funzioni della CLI GA) |
| Istruzioni, `AGENTS.md`, hook, custom agent, skill | ✓ | ✓ (funzioni della CLI GA) |
| Variabile `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` | ✓ | non documentato |
| `/pr` (pull request facoltativa) | ✓ | non documentato |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md)

## Passi

### 1. Crea il branch della richiesta

**Perché:** il nome del branch segue la convenzione ed è lo stesso del documento di sviluppo.

**Dove:** nel terminale.

```bash
$ git switch -c feature/20260115_feedback_campagne
```

**Cosa dovresti vedere:**

```text
Switched to a new branch 'feature/20260115_feedback_campagne'
```

> [!NOTE]
> Parti dal branch delle correzioni per avere anche BUG-J7-01 e BUG-J7-02 risolti. In un progetto legacy come questo partiresti da `develop`, dopo il merge delle correzioni.

### 2. Riparti dal piano

**Perché:** Copilot trova il documento di sviluppo grazie all'indice di AGENTS.md: niente da rispiegare ([cheatsheet](../../corso/cheatsheet-copilot-cli.md)).

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> $env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = 'C:\progetti\hb-privato'
PS> copilot -n j7-campagne --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ export COPILOT_CUSTOM_INSTRUCTIONS_DIRS="$HOME/hb-privato"
$ copilot -n j7-campagne --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

```text
> Lavoriamo su FR-J7-01. Leggi il documento di sviluppo dell'indice di AGENTS.md e la
  sezione "Contratto per i test di accettazione" di
  @docs/richieste/FR-J7-01-analisi-tecnica.md. Aggiorna lo stato del documento a
  "in corso" e riassumi i passi che faremo, uno per livello. Non scrivere codice ora.
```

**Cosa dovresti vedere:** i passi del piano, nell'ordine DDL → DTO, RowMapper e DAO → cache → BO → controller → configurazione → verifica. Accetta la modifica del documento privato.

### 3. Scrivi lo script per i DBA

**Perché:** prima lo schema: tabella e colonna nuove non esistono finché i DBA non eseguono lo script.

**Dove:** nel prompt di Copilot.

```text
> Crea java7-rad/sql/dba/20260115_campagna_feedback.sql seguendo
  @java7-rad/sql/dba/LEGGIMI.md e il modello dati dell'analisi: CREATE TABLE
  HB_CAMPAGNA_FEEDBACK con chiave primaria ID_CAMPAGNA, ALTER TABLE HB_FEEDBACK_OPERAZIONE ADD
  ID_CAMPAGNA, COMMENT ON per tabella e colonne, nota DB2, rollback commentato in fondo.
```

**Cosa dovresti vedere:** la richiesta di creare il file e, con `/diff`, uno script Oracle con intestazione, `CREATE TABLE`, `ALTER TABLE ... ADD (ID_CAMPAGNA NUMBER(10))`, commenti e rollback commentato.

### 4. Crea DTO, RowMapper e DAO delle campagne

**Perché:** il livello di accesso ai dati segue il pattern del modulo: DTO + RowMapper + DAO che estende `AbstractHbDAO`, SQL in costante con `?`.

**Dove:** nel prompt di Copilot.

```text
> Crea CampagnaRilevazioneDTO, CampagnaRilevazioneRowMapper (con dividiOperazioni) e
  CampagnaRilevazioneDAO.leggiCampagneAttive(Date oggi) esattamente come nel contratto
  dell'analisi. Prendi come modello DistintaDAO e DistintaRowMapper. Campagna attiva:
  oggi tra DATA_INIZIO e DATA_FINE estremi inclusi, confronto sulla sola data, data
  passata come parametro. Poi aggiungi idCampagna (Long) a InserisciFeedbackRequestDTO
  e a FeedbackDistintaDTO, e la colonna ID_CAMPAGNA all'INSERT di FeedbackDistintaDAO.
```

**Cosa dovresti vedere:** tre file nuovi in `feedback/dto` e `feedback/dao` e tre file modificati, con Javadoc in italiano e indentazione a tab. Se Copilot prova una lambda o `java.time`, l'hook `guardia-java7` lo ferma e Copilot riscrive in Java 7.

> [!TIP]
> Controlla nel `/diff` la costante SQL: deve avere `<= ?` e `>= ?` (o `BETWEEN ? ...`), mai la data concatenata.

### 5. Aggiungi la cache in tutti gli ambienti

**Perché:** la regola "configurazione in tutti gli ambienti" vale anche per le cache: una cache che manca in `ehcache.xml` di un ambiente fa restituire liste vuote (best-effort) senza errori visibili.

**Dove:** nel prompt di Copilot.

```text
> Aggiungi Costanti.CACHE_CAMPAGNE_FEEDBACK = "CampagneFeedback" e, in TUTTE le cartelle
  di java7-rad/config, la cache CampagneFeedback in ehcache.xml con
  maxElementsInMemory 10, timeToIdleSeconds 3600, timeToLiveSeconds 3600, nello stile
  della cache TipiDisposizione.
```

Poi controlla tu, con un comando che non passa da Copilot:

**Windows (PowerShell)**

```text
> !Select-String -Path java7-rad/config/*/ehcache.xml -Pattern CampagneFeedback -List
```

**Codespaces / Linux / macOS (bash)**

```text
> !grep -c CampagneFeedback java7-rad/config/*/ehcache.xml
```

**Cosa dovresti vedere:** sei file, uno per ambiente (`local`, `svil`, `svil-b`, `coll`, `coll-b`, `prod`), ciascuno con la cache.

### 6. Aggiorna il BO

**Perché:** la logica sta nel BO: legge le campagne dalla cache con una chiave per giorno e, se qualcosa va storto, restituisce comunque la configurazione.

**Dove:** nel prompt di Copilot.

```text
> In FeedbackBO: aggiungi il costruttore package-private a 6 argomenti del contratto
  (lascia quello a 5, che usera' new CampagnaRilevazioneDAO()); in recuperaConfig leggi
  le campagne attive con cache.leggiLista sulla cache CampagneFeedback, chiave con la
  data del giorno yyyyMMdd, e mettile in ConfigFeedbackDTO.setCampagne; in
  inserisciFeedback copia idCampagna nel FeedbackDistintaDTO. Best-effort: un errore
  sulle campagne non deve far fallire recuperaConfig.
```

**Cosa dovresti vedere:** un diff limitato a `FeedbackBO.java` e `ConfigFeedbackDTO.java`, con una classe anonima `CaricatoreLista<CampagnaRilevazioneDTO>` (niente lambda).

### 7. Controlla Bean, interfaccia e controller REST

**Perché:** la regola è "niente modifiche non richieste": il nuovo dato viaggia già dentro `ConfigFeedbackDTO` e `InserisciFeedbackRequestDTO`.

**Dove:** nel prompt di Copilot.

```text
> Servono modifiche a FeedbackService, FeedbackServiceBean o al controller rest.ws.Feedback perche'
  parametri restituisca le campagne e inserisci accetti idCampagna? Rispondi prima di
  modificare. Aggiorna al massimo il Javadoc. Nessuna modifica al canale Web.
```

**Cosa dovresti vedere:** Copilot conclude che bastano i DTO; al massimo aggiorna il Javadoc di `FeedbackService.recuperaConfig` e di `Feedback.parametri`.

### 8. Esegui i test di accettazione

**Perché:** gli 11 test di accettazione controllano il contratto: nomi, cache, best-effort, SQL, configurazione degli ambienti e script per i DBA.

**Dove:** in un secondo terminale (oppure in Copilot con `!`).

```powershell
PS> mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true"
```

**Cosa dovresti vedere:** **29 test eseguiti**, nessun fallimento, nessun test saltato e `BUILD SUCCESS`, incluso il controllo API di Animal Sniffer.

**Leggi i parametri:** `-f` seleziona il modulo; `clean` elimina i suoi risultati precedenti per evitare classi o report residui; `verify` esegue test e controllo API; `-Dj7lab6=true` attiva il profilo che aggiunge `src/test-accettazione/java`. Senza questa proprietà, una build verde non verifica FR-J7-01. Le virgolette sono adatte sia a PowerShell sia a bash.

**Alternativa con output nel contesto:** chiedi a Copilot `Esegui mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true". Riporta numero di test, fallimenti ed esito del controllo API. Non modificare i test.` Approva il comando dopo averlo letto. Se usi `!`, invece, devi riportargli tu l'eventuale errore.

> [!IMPORTANT]
> Se un test fallisce, incolla a Copilot il nome del test e il messaggio: correggi il **codice**, mai i test in `src/test-accettazione`.

### 9. Prepara ed esegui la verifica manuale

**Perché:** i test del workshop non sostituiscono la prova in debug locale di un progetto legacy come questo; i passi vanno nel documento privato.

**Dove:** nel prompt di Copilot, poi in RAD o nel terminale.

```text
> Usa la skill verifica-manuale-j7 per FR-J7-01 e scrivi la tabella nella sezione
  "Passi di verifica manuale" del documento di sviluppo privato. Poi aggiorna
  DebugLocaleFeedback (src/test/java) per usare il costruttore a 6 argomenti con un
  CampagnaRilevazioneDAO in memoria: una campagna 12 sui BONIFICI valida per il mese
  corrente; la richiesta di prova deve avere idCampagna 12.
```

Esegui la prova come nel Lab J7-5, passo 5 (in RAD: **Debug locale feedback (config local)**).

**Cosa dovresti vedere:** tra le righe della Console la campagna 12 in `configurazione` e il feedback salvato con `campagna 12`:

```text
  campagna 12 "Campagna del mese sui bonifici" -> [BONIFICI, BONIFICI_RICORRENTI]
HB_FEEDBACK_OPERAZIONE <- contratto 0000000DEMO, distinta 184562, voto 4, tags INTUITIVA,RAPIDA, importo 1250.00 EUR, campagna 12
```

### 10. Fai rivedere tutto all'agente

**Perché:** una revisione con la checklist del progetto prima del commit trova quello che i test non vedono (italiano, tab, Web, script).

**Dove:** nel prompt di Copilot.

```text
> /agent revisore-java7
> Rivedi tutte le modifiche di FR-J7-01 su questo branch: i file elencati nella sezione
  "Componenti toccati" del documento di sviluppo, lo script in java7-rad/sql/dba e gli
  ehcache.xml di tutti gli ambienti.
```

**Cosa dovresti vedere:** la tabella dei 9 punti. Correggi gli eventuali `da correggere` (fuori dall'agente, che è di sola lettura) e ripeti il comando Maven del passo 8.

### 11. Committa senza file privati

**Perché:** nel commit va solo il lavoro del repository; documento di sviluppo e AGENTS.md restano nella cartella privata. L'hook `guardia-file-privati` è la rete di sicurezza.

**Dove:** nel prompt di Copilot (sessione normale, non l'agente).

```text
> Mostrami git status. Poi aggiungi a git, per nome o con la cartella java7-rad, solo i
  file di FR-J7-01 e fai commit con il messaggio
  "FR-J7-01 campagne di rilevazione del feedback". Niente git add -A.
```

**Cosa dovresti vedere:** le richieste di permesso per `git add` e `git commit` e un commit con circa 20 file, tutti sotto `java7-rad/`. Nessun `AGENTS.md` né `docs/2026...md`.

Aggiorna infine il documento privato: stato "in collaudo" e una riga nel "Diario".

### 12. Apri la pull request (facoltativo)

**Perché:** se il repository è su GitHub, la PR porta il lavoro in revisione al team.

**Dove:** nel terminale, poi nel prompt di Copilot.

```bash
$ git push -u origin feature/20260115_feedback_campagne
```

```text
> /pr
```

**Cosa dovresti vedere:** Copilot propone titolo e descrizione della PR per il branch corrente; controlla che la descrizione citi lo script per i DBA e la verifica manuale. La PR include anche i commit dei lab precedenti.

## Verifica finale

- [ ] `mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true"`: 29 test, 0 falliti, controllo API superato.
- [ ] `java7-rad/sql/dba/20260115_campagna_feedback.sql` esiste con tabella, colonna, commenti e rollback.
- [ ] La cache `CampagneFeedback` è in tutti e sei gli `ehcache.xml`.
- [ ] La prova in debug locale mostra la campagna 12.
- [ ] Il revisore non segnala punti `da correggere`.
- [ ] Il commit non contiene file privati; il documento di sviluppo privato è aggiornato.

```powershell
PS> git show --stat HEAD
```

**Prova finale senza wrapper:** spiega al collega come avvieresti la sessione con nome, contesto privato e sola lettura per una review; poi quale opzione toglieresti per implementare. Devi saper motivare `--add-dir`, `--available-tools` e `--resume`, non solo copiare il comando.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `cannot find symbol ... CampagnaRilevazioneDAO` compilando i test | nomi o package diversi dal contratto | confronta con la tabella "Contratto per i test di accettazione" e chiedi a Copilot di allinearli |
| `dueChiamateLeggonoLeCampagneDalDatabaseUnaSolaVolta` o `laChiaveDellaCacheContieneLaDataDelGiorno` fallisce | cache non usata, chiave senza data o chiave diversa a ogni chiamata (per esempio con l'ora) | chiave = prefisso + data `yyyyMMdd` |
| `erroreNellaLetturaDelleCampagneNonBloccaLaConfigurazione` fallisce | l'eccezione del DAO non è gestita | leggere le campagne con `cache.leggiLista`, che è best-effort |
| `ogniAmbienteHaLaCacheCampagneFeedback...` fallisce | cache mancante o con parametri diversi in un ambiente | il messaggio del test dice quale cartella: correggila |
| `FeedbackBOTest` (test esistenti) non compila | costruttore a 5 argomenti rimosso | ripristinalo, deve delegare a quello a 6 |
| `git add -A` negato dall'hook | c'è un file privato nel repository | spostalo nella cartella privata e aggiungi i file per nome |

## Se sei rimasto indietro

Prendi l'implementazione completa dal branch `soluzioni` (codice, configurazione, script e configurazione `.github/`):

```bash
$ git fetch origin soluzioni
$ git checkout origin/soluzioni -- java7-rad .github
$ git commit -m "FR-J7-01 dalle soluzioni"
```

Il documento di sviluppo d'esempio, con i passi di verifica manuale, è in `docs/soluzioni-j7/` del branch `soluzioni`: copialo nella cartella privata come nel Lab J7-2.

## Per approfondire

- [Riferimento comandi della CLI (`/pr`, `/review`, `/diff`)](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- [Custom agents: configurazione](https://docs.github.com/en/copilot/reference/custom-agents-configuration)
- [Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

Prova `/review` sulle modifiche prima del commit (o sull'ultimo commit con `git diff HEAD~1`) e confronta i suoi commenti con quelli del revisore: `/review` è generico, `revisore-java7` conosce le regole del progetto.
