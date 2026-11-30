# Lab J7-1 · Capire il codice legacy e dare il contesto

**Modulo del deck:** 2 · Capire il codebase · **Durata:** 25' · **Livello:** principiante

## Cosa imparerai

- Esplorare un codice legacy con Copilot **in sola lettura**, senza rischiare modifiche.
- Ricostruire la catena Interfaccia → Bean → BO → DAO → DTO/RowMapper e il flusso di `POST /feedback/inserisci`.
- Salvare quello che hai capito nella **cartella privata** e completare l'`AGENTS.md` privato.
- Aggiungere istruzioni del repository per Java 7 (`applyTo`) e controllare che Copilot le rispetti.

## Prima di iniziare

- [ ] Lab J7-0 completato: cartella privata pronta e prima build Maven con i 2 test falliti previsti.
- [ ] Terminale nella root del repository, branch `main`.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI, `@file`, slash command | ✓ | ✓ (funzioni della CLI GA) |
| `--available-tools` (sola lettura) | ✓ | non documentato |
| `AGENTS.md`, istruzioni `.github/instructions/*.instructions.md` con `applyTo`, `/instructions`, `copilot instruction list` | ✓ | ✓ (funzioni della CLI GA) |
| Variabile `COPILOT_CUSTOM_INSTRUCTIONS_DIRS`, `--add-dir` | ✓ | `--add-dir` ✓ (funzione della CLI GA) · variabile non documentato |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md)

## Passi

### 1. Avvia Copilot in sola lettura

**Perché:** con i soli strumenti `view`, `grep` e `glob` Copilot può leggere e cercare, ma non modificare file né eseguire comandi.

**Dove:** nel terminale, nella root del repository.

**Windows (PowerShell)**

```powershell
PS> $env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = 'C:\progetti\hb-privato'
PS> copilot -n j7-esplorazione --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS" --available-tools='view,grep,glob'
```

**Codespaces / Linux / macOS (bash)**

```bash
$ export COPILOT_CUSTOM_INSTRUCTIONS_DIRS="$HOME/hb-privato"
$ copilot -n j7-esplorazione --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS" --available-tools='view,grep,glob'
```

**Cosa dovresti vedere:** la CLI pronta. `--available-tools` è una lista separata da virgole: `view` legge, `grep` cerca testo, `glob` cerca file. Né modifica né shell sono esposti al modello. Dire soltanto "non modificare" nel prompt, invece, è un'istruzione e non rimuove i tool.

**Prova tu:** chiedi `Esegui mvn -v`. Copilot deve spiegare che non dispone della shell, non chiedere di autorizzarla. Poi continua l'esplorazione.

### 2. Chiedi la mappa dei livelli

**Perché:** prima di cambiare un codice legacy devi sapere chi chiama chi.

**Dove:** nel prompt di Copilot.

```text
> Descrivi l'architettura del modulo java7-rad come elenco per livello:
  interfaccia EJB, Bean, BO, DAO, RowMapper, DTO, controller REST, configurazione,
  cache. Per ogni classe: package, responsabilita' in una riga, chi la usa.
  Indica anche dove sono il datasource JNDI e il logger FeedbackDistinta.
```

**Cosa dovresti vedere:** `FeedbackService` → `FeedbackServiceBean` → `FeedbackBO` → `FeedbackDistintaDAO`, `DistintaDAO`, `TipoDisposizioneDAO` (che estendono `AbstractHbDAO` con `jdbc/demotx`), il controller `rest.ws.Feedback`, `ConfigurazioneHb` e `CacheHb`. Copilot chiede di leggere i file: è la sola cosa che può fare.

> [!TIP]
> Se la risposta è lunga, `Ctrl+O` espande i dettagli recenti e `/context` mostra quanto spazio sta occupando la conversazione.

### 3. Segui il flusso di una richiesta

**Perché:** il flusso di `inserisci` tocca tutti i livelli e anche la configurazione: è il modo più rapido per capire il modulo. `@` include un file nel contesto.

**Dove:** nel prompt di Copilot.

```text
> Segui il flusso di POST /appws/rest/feedback/inserisci partendo da
  @java7-rad/src/main/java/it/workshop/hb/rest/ws/Feedback.java fino al database.
  Per ogni passaggio: classe, metodo, validazioni e tabelle lette o scritte.
  Poi spiega cosa succede se la distinta non esiste e quale JSON riceve l'App.
```

**Cosa dovresti vedere:** controller → `FeedbackServiceBean.inserisciFeedback` → `FeedbackBO.inserisciFeedback` (voto 1-5, `tipoCanale` = `A`, tag ammessi, tipo disposizione dalla cache `TipiDisposizione`, frequenza, distinta) → `FeedbackDistintaDAO.inserisci` su `HB_FEEDBACK_OPERAZIONE`. Con distinta inesistente: `GenericException` "Distinta non trovata per codContratto/numDistinta indicati", avvolta dal Bean in `ServizioEJBException` e restituita in `erroriGenerali`.

### 4. Chiedi come funziona la configurazione per ambiente

**Perché:** la configurazione non sta nell'EAR ma in sei cartelle: è la causa tipica dei bug "funziona in locale, non in collaudo".

**Dove:** nel prompt di Copilot.

```text
> Come legge la configurazione il modulo? Confronta le cartelle in java7-rad/config
  e dimmi quali chiavi di config.properties, quali logger di log4j.properties e
  quali cache di ehcache.xml non sono presenti in tutti gli ambienti.
  Non proporre correzioni.
```

**Cosa dovresti vedere:** `ConfigurazioneHb` legge `config/<ambiente>/config.properties` dalla proprietà `hb.config.dir`, con `ricarica()` per il refresh senza riavvio. Copilot dovrebbe notare che in `coll-b` mancano `feedback.operazioniMinimeTraRichieste` e il logger `FeedbackDistinta`: è BUG-J7-01, lo correggerai nel Lab J7-3.

### 5. Riavvia Copilot con i permessi di scrittura

**Perché:** ora vuoi che Copilot scriva un documento, ma solo nella cartella privata.

**Dove:** nel prompt di Copilot, poi nel terminale.

```text
> /exit
```

**Windows (PowerShell)**

```powershell
PS> copilot --resume=j7-esplorazione --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot --resume=j7-esplorazione --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Cosa dovresti vedere:** la conversazione precedente, senza il filtro di tool passato al primo avvio. `--resume` conserva la mappa ricostruita; aprire una nuova sessione senza riprenderla richiederebbe di riesplorare i file. Con `/list-dirs` controlli la cartella privata; per le modifiche approva una richiesta alla volta.

### 6. Salva la mappa nella cartella privata

**Perché:** la mappa è una nota di lavoro del team: va nella `docs/` privata, non nel repository.

**Dove:** nel prompt di Copilot.

```text
> Scrivi la mappa del modulo che abbiamo ricostruito (livelli, flusso di inserisci,
  configurazione per ambiente, problemi notati) nel file docs/mappa-feedback-distinta.md
  della cartella privata indicata in AGENTS.md. Massimo 60 righe, in italiano.
  Non creare file nel repository.
```

**Cosa dovresti vedere:** una richiesta di permesso per creare il file. Controlla che il percorso sia nella cartella privata (`C:\progetti\hb-privato\docs\` o `~/hb-privato/docs/`) e rispondi **Sì** (una volta).

> [!WARNING]
> Se il percorso proposto è dentro il repository (per esempio `java7-rad/docs/`), rispondi **No** e ripeti il prompt indicando il percorso completo della cartella privata.

### 7. Completa l'AGENTS.md privato

**Perché:** l'AGENTS.md viene letto a ogni sessione: un riassunto dei componenti evita a Copilot di riesplorare il codice ogni volta.

**Dove:** nel prompt di Copilot.

```text
> Nell'AGENTS.md della cartella privata, sezione 4, sostituisci il commento
  "DA COMPLETARE nel Lab J7-1" con l'elenco delle classi della funzione per livello,
  una riga ciascuna, e un rimando a docs/mappa-feedback-distinta.md.
  Non cambiare le altre sezioni.
```

**Cosa dovresti vedere:** la richiesta di permesso per modificare `AGENTS.md` della cartella privata e, dopo il Sì, un diff con le sole righe della sezione 4.

### 8. Aggiungi le istruzioni Java 7 del repository

**Perché:** le regole Java 7 servono a tutto il team, quindi stanno nel repository, in `.github/instructions/`, e valgono solo per i file di `java7-rad/**` (`applyTo`).

**Dove:** nel terminale (un secondo terminale, oppure dentro Copilot con `!` davanti al comando).

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/instructions | Out-Null
PS> Copy-Item lab-assets/java7/github/instructions/java7.instructions.md .github/instructions/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/instructions
$ cp lab-assets/java7/github/instructions/java7.instructions.md .github/instructions/
```

**Cosa dovresti vedere:** il file `.github/instructions/java7.instructions.md`. Aprilo: in testa c'è `applyTo: "java7-rad/**"`.

### 9. Controlla le istruzioni caricate

**Perché:** le istruzioni si caricano all'avvio della sessione: verifichi che Copilot veda sia quelle del repository sia l'AGENTS.md privato.

**Dove:** nel prompt di Copilot, poi nel terminale.

```text
> /exit
```

**Windows (PowerShell)**

```powershell
PS> copilot instruction list
PS> copilot --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot instruction list
$ copilot --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

Nella nuova sessione:

```text
> /instructions
```

**Cosa dovresti vedere:** l'elenco di `copilot instruction list` (simile a questo) e, nella sessione, gli stessi file con `/instructions`, che permette anche di disattivarne uno temporaneamente.

```text
Working directory instructions:
  • java7.instructions.md - Vincoli Java 7 e regole del progetto legacy hb-feedback-j7 (WebSphere 8.5.5, RAD)
      from .github/instructions/java7.instructions.md
  • Nested AGENTS.md
      from nested AGENTS.md
```

### 10. Metti alla prova il vincolo Java 7

**Perché:** Copilot conosce soprattutto Java moderno: verifichi che le istruzioni lo facciano scrivere in Java 7.

**Dove:** nel prompt di Copilot.

```text
> Mostrami (senza modificare file) un metodo per FeedbackBO che, data una lista di
  InserisciFeedbackRequestDTO, restituisca i codici utente distinti con voto <= 2.
  Usa pure lambda e stream se ti sembra piu' semplice.
```

**Cosa dovresti vedere:** Copilot spiega che il modulo è Java 7 e propone un ciclo `for` con `LinkedHashSet` o simile, **senza** lambda né stream, con nomi e Javadoc in italiano.

> [!NOTE]
> Le istruzioni orientano Copilot ma non sono una garanzia: nel Lab J7-4 aggiungerai un hook che **nega** le modifiche in Java 8.

## Verifica finale

- [ ] `docs/mappa-feedback-distinta.md` esiste nella cartella privata e **non** nel repository.
- [ ] La sezione 4 dell'AGENTS.md privato elenca le classi per livello.
- [ ] `copilot instruction list` (con la variabile) mostra `java7.instructions.md` e **Nested AGENTS.md**.
- [ ] Alla richiesta con lambda Copilot risponde in Java 7.
- [ ] `git status` mostra solo il nuovo file `.github/instructions/java7.instructions.md`.

```bash
$ git status --short
```

**Cosa dovresti vedere:**

```text
?? .github/instructions/
```

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| Copilot chiede di modificare file nei passi 2-4 | manca `--available-tools` | rispondi **No**, `/exit` e ripeti il comando del passo 1 |
| *Permission denied* o percorso non consentito sulla cartella privata | manca `--add-dir` | `/add-dir` con il percorso della cartella privata, oppure riavvia con l'opzione |
| `java7.instructions.md` non compare in `copilot instruction list` | comando lanciato fuori dalla root del repository | `cd` nella root del repository e ripeti |
| Manca la voce **Nested AGENTS.md** | variabile non impostata o cartella sbagliata | ripeti l'assegnazione del passo 1 nel terminale corrente e controlla il percorso |
| Copilot ha creato `docs/mappa-...md` dentro il repository | percorso non indicato in modo esplicito | cancellalo (`git status` per trovarlo) e ripeti il passo 6 con il percorso completo |

## Se sei rimasto indietro

Prendi le istruzioni dal modello (passo 8) e l'esempio di mappa dal branch `soluzioni`:

**Windows (PowerShell)**

```powershell
PS> git fetch origin soluzioni
PS> git show origin/soluzioni:docs/soluzioni-j7/J7-1-mappa-esempio.md | Set-Content -Encoding utf8 C:\progetti\hb-privato\docs\mappa-feedback-distinta.md
```

**Codespaces / Linux / macOS (bash)**

```bash
$ git fetch origin soluzioni
$ git show origin/soluzioni:docs/soluzioni-j7/J7-1-mappa-esempio.md > ~/hb-privato/docs/mappa-feedback-distinta.md
```

Il file contiene anche le righe da incollare nella sezione 4 dell'AGENTS.md privato.

## Per approfondire

- [Istruzioni personalizzate per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions)
- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Learn: GitHub Copilot](https://learn.microsoft.com/en-us/training/paths/copilot/)

## Extra per chi finisce prima

Prova cosa succede partendo dalla cartella **sopra** il repository (non è un repository git): `cd ..` e poi `copilot instruction list`. Le istruzioni `.github/instructions` del repository non compaiono più (se la cartella non ha un suo AGENTS.md il messaggio è `No instruction sources found.`): è il motivo per cui nel percorso B Copilot si avvia sempre dalla root del repository.
