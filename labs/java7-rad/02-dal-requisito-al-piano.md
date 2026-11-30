# Lab J7-2 · Dal requisito al piano

**Modulo del deck:** 3 · Metodo di lavoro · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Leggere con Copilot una richiesta del Business e la sua analisi tecnica, e far emergere i punti aperti.
- Chiedere un piano con `/plan` dando i **vincoli** del progetto.
- Valutare il piano con una checklist, prima di scrivere una riga di codice.
- Salvare il piano nel **documento di sviluppo privato** e registrarlo nell'indice di `AGENTS.md`.

## Prima di iniziare

- [ ] Lab J7-1 completato: AGENTS.md privato completato e `.github/instructions/java7.instructions.md` presente.
- [ ] Terminale nella root del repository.
- [ ] In questo lab **non si scrive codice**: alla fine `git status` deve essere uguale a prima.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI, `@file`, `/plan`, plan mode (`Shift+Tab`) | ✓ | ✓ (funzioni della CLI GA) |
| `#numero` (issue nel contesto) | ✓ | non documentato |
| `AGENTS.md` letto a ogni sessione | ✓ | ✓ (funzioni della CLI GA) |
| Variabile `COPILOT_CUSTOM_INSTRUCTIONS_DIRS`, `--add-dir` | ✓ | `--add-dir` ✓ (funzione della CLI GA) · variabile non documentato |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md)

## Passi

### 1. Avvia Copilot

**Perché:** ti servono il contesto privato (AGENTS.md) e il permesso di scrivere nella cartella privata.

**Dove:** nel terminale, nella root del repository.

**Windows (PowerShell)**

```powershell
PS> $env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = 'C:\progetti\hb-privato'
PS> copilot -n j7-piano --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Codespaces / Linux / macOS (bash)**

```bash
$ export COPILOT_CUSTOM_INSTRUCTIONS_DIRS="$HOME/hb-privato"
$ copilot -n j7-piano --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS"
```

**Cosa dovresti vedere:** la CLI pronta, avviata nella root del repository.

### 2. Fai riassumere la richiesta e trova i punti aperti

**Perché:** i requisiti del Business e l'analisi tecnica non dicono sempre la stessa cosa: meglio scoprirlo ora.

**Dove:** nel prompt di Copilot.

```text
> Leggi @docs/richieste/FR-J7-01-campagne-feedback.md e
  @docs/richieste/FR-J7-01-analisi-tecnica.md. Riassumi in 10 righe cosa cambia
  nel modulo java7-rad. Poi elenca le differenze tra requisiti e analisi
  e le domande da fare al Business o ai DBA. Non modificare file.
```

**Cosa dovresti vedere:** il riassunto (nuova tabella `HB_CAMPAGNA_FEEDBACK`, colonna `ID_CAMPAGNA`, cache `CampagneFeedback`, campagne in `configurazione`, `idCampagna` in `inserisci`) e almeno la differenza sul perimetro: i requisiti citano App e Web, l'analisi v1.1 limita lo sviluppo al **solo canale App**.

> [!TIP]
> Se il repository è su GitHub e il trainer ha creato le issue, al posto di `@docs/...` puoi scrivere `#8`: è la richiesta FR-J7-01.

### 3. Chiedi il piano con i vincoli

**Perché:** `/plan` fa ragionare Copilot sui passi prima di toccare il codice; i vincoli evitano un piano "da progetto moderno" ([cheatsheet](../../corso/cheatsheet-copilot-cli.md)).

**Dove:** nel prompt di Copilot.

```text
> /plan Implementare FR-J7-01 (campagne di rilevazione) nel modulo java7-rad, seguendo
  l'analisi tecnica e la sezione "Contratto per i test di accettazione". Vincoli:
  Java 7; pattern Interfaccia -> Bean -> BO -> DAO/DTO/RowMapper esistente; SQL con soli
  parametri ?; script per i DBA in java7-rad/sql/dba con la convenzione di LEGGIMI.md;
  cache CampagneFeedback con chiave per giorno e lettura best-effort; configurazione
  in tutti gli ambienti di java7-rad/config; nessuna modifica al canale Web; nessun
  test automatico nuovo, ma passi di verifica manuale in debug locale.
  Organizza il piano per livello e indica i file da creare o modificare.
```

**Cosa dovresti vedere:** un piano a passi, per livello, con l'elenco dei file. Copilot può farti qualche domanda prima di proporlo: rispondi usando l'analisi tecnica.

> [!NOTE]
> In alternativa puoi passare in **plan mode** con `Shift+Tab` (il ciclo è standard → plan → autopilot) e scrivere il prompt senza `/plan`. Per uscire dal plan mode premi di nuovo `Shift+Tab` fino a tornare in standard.

**Parametri e alternative:** `copilot --plan -n j7-piano` partirebbe già in plan mode, ma nel percorso B devi mantenere anche variabile e `--add-dir`. `/plan` è invece un comando della sessione corrente. In questo lab non scegliere l'implementazione automatica del piano: devi solo analizzarlo e documentarlo.

### 4. Valuta il piano con la checklist

**Perché:** il piano è tuo, non di Copilot: lo approvi solo se rispetta le regole del progetto.

**Dove:** in questa pagina, leggendo il piano nel terminale.

| # | Il piano contiene… | Dove guardare |
|---|---|---|
| 1 | componenti **per livello**: DTO `CampagnaRilevazioneDTO`, `CampagnaRilevazioneRowMapper`, `CampagnaRilevazioneDAO`, modifiche a `FeedbackBO`, `ConfigFeedbackDTO`, `InserisciFeedbackRequestDTO`, `FeedbackDistintaDTO`, `FeedbackDistintaDAO` | elenco dei file |
| 2 | uno **script DDL per i DBA** `java7-rad/sql/dba/20260115_campagna_feedback.sql` con `CREATE TABLE HB_CAMPAGNA_FEEDBACK`, `ALTER TABLE HB_FEEDBACK_OPERAZIONE ADD ID_CAMPAGNA`, commenti e rollback | passo sul database |
| 3 | la **cache** `CampagneFeedback` con **chiave che contiene la data del giorno** e lettura **best-effort** (errore → lista vuota, servizio valido) | passo sulla cache |
| 4 | la cache in `ehcache.xml` di **tutte** e sei le cartelle ambiente | passo sulla configurazione |
| 5 | **nessun impatto sul canale Web** e nessuna modifica superflua a Bean, interfaccia e controller | ambito |
| 6 | **verifica manuale** in debug locale (non "scrivere test JUnit") | ultimo passo |

**Cosa dovresti vedere:** sei punti su sei. Se ne manca uno, chiedi la correzione:

```text
> Il piano non rispetta il punto "chiave della cache con la data del giorno":
  aggiornalo. Ricontrolla anche gli altri vincoli che ti ho dato.
```

### 5. Crea il documento di sviluppo privato

**Perché:** il piano approvato diventa il documento dello sviluppo: lo leggerai (e lo leggerà Copilot) nel Lab J7-6.

**Dove:** nel prompt di Copilot.

Torna in modalità standard con `Shift+Tab` **senza approvare l'implementazione**. Devi consentire soltanto la scrittura del documento privato:

```text
> Crea docs/20260115_feedback_campagne.md nella cartella privata partendo da
  docs/_TEMPLATE.md della stessa cartella. Compila: richiesta FR-J7-01, branch
  feature/20260115_feedback_campagne, stato "in analisi", obiettivo, decisioni con
  motivazione, componenti toccati, script DDL, tabella di configurazione per ambiente
  e i passi del piano. Lascia vuoti "Passi di verifica manuale" e "Diario".
  Non creare file nel repository.
```

**Cosa dovresti vedere:** la richiesta di permesso per creare il file **nella cartella privata**. Controlla il percorso e rispondi **Sì**.

### 6. Registra il documento nell'indice di AGENTS.md

**Perché:** l'AGENTS.md si legge a ogni sessione, i file in `docs/` no: l'indice è ciò che rende il documento reperibile.

**Dove:** nel prompt di Copilot.

```text
> Aggiungi all'indice degli sviluppi dell'AGENTS.md privato (sezione 9) la riga per
  docs/20260115_feedback_campagne.md: sviluppo "Campagne di rilevazione feedback
  (tabella HB_CAMPAGNA_FEEDBACK + cache)", branch feature/20260115_feedback_campagne,
  stato "in analisi". Togli la riga "(nessuno sviluppo registrato)".
```

**Cosa dovresti vedere:** il diff della sola tabella dell'indice.

### 7. Controlla che il piano sia reperibile

**Perché:** una sessione nuova deve trovare lo sviluppo in corso senza che tu lo ricordi a Copilot.

**Dove:** nel prompt di Copilot.

```text
> /clear
> Quali sviluppi sono in corso su questo progetto e qual e' il prossimo passo del piano?
```

**Cosa dovresti vedere:** Copilot cita `docs/20260115_feedback_campagne.md`, lo legge e riassume il primo passo (di solito lo script DDL). Esci con `/exit`.

## Verifica finale

- [ ] Il piano soddisfa i sei punti della checklist.
- [ ] Hai corretto almeno un punto del piano o spiegato perché la prima proposta soddisfa tutti i vincoli.
- [ ] `docs/20260115_feedback_campagne.md` esiste nella cartella privata.
- [ ] L'indice di AGENTS.md contiene la riga dello sviluppo.
- [ ] Il repository non è cambiato rispetto alla fine del Lab J7-1.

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
| Il piano propone JPA, Spring, Lombok o test JUnit | vincoli non letti o ignorati | ripeti `/plan` incollando i vincoli; controlla con `/instructions` che le istruzioni siano attive |
| Il piano modifica anche il modulo Web o crea un nuovo controller | perimetro non chiaro | chiedi di rispettare "solo canale App, controller `/feedback` esistente" |
| Copilot vuole iniziare a scrivere codice | plan mode non attivo o prompt ambiguo | rispondi **No** alla richiesta di permesso e ricorda "nessun codice in questo passo" |
| Il documento è stato creato nel repository | percorso relativo interpretato sulla root del repository | cancellalo e ripeti il passo 5 con il percorso completo della cartella privata |
| Dopo `/clear` Copilot non trova lo sviluppo | indice di AGENTS.md non aggiornato o sessione senza variabile | ripeti il passo 6 e il comando di avvio del passo 1 |

## Se sei rimasto indietro

Copia l'esempio di piano del branch `soluzioni` nella cartella privata, poi fai il passo 6:

**Windows (PowerShell)**

```powershell
PS> git fetch origin soluzioni
PS> git show origin/soluzioni:docs/soluzioni-j7/J7-2-piano-esempio.md | Set-Content -Encoding utf8 C:\progetti\hb-privato\docs\20260115_feedback_campagne.md
```

**Codespaces / Linux / macOS (bash)**

```bash
$ git fetch origin soluzioni
$ git show origin/soluzioni:docs/soluzioni-j7/J7-2-piano-esempio.md > ~/hb-privato/docs/20260115_feedback_campagne.md
```

## Per approfondire

- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Istruzioni personalizzate per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions)
- [Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

Chiedi un secondo parere sul piano con `/rubber-duck`: Copilot critica il proprio lavoro con un agente indipendente. Riporta nel documento di sviluppo, sezione "Punti aperti", quello che ti sembra utile.
