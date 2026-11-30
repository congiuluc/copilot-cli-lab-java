# Banca Demo Home Banking · contesto di progetto (PRIVATO)

> Documento di contesto per le sessioni con GitHub Copilot CLI: fatti verificati sul codice e
> conoscenza operativa del team. Vive nella **cartella privata** (Windows `C:\progetti\hb-privato`,
> Codespaces `~/hb-privato`), FUORI dal repository: **non va mai committato**.
> Copilot lo carica con la variabile `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` impostata prima
> dell'avvio; `copilot --add-dir` rende accessibile la cartella privata.
> Aggiornalo quando cambia qualcosa di strutturale.

---

## 1. Cos'è

Modulo **hb-feedback-j7** di Banca Demo Home Banking: la funzione "feedback distinta" del modulo
mobile (l'App chiede al cliente un giudizio dopo una disposizione di pagamento). Il codice sta nella
cartella `java7-rad/` del repository del workshop, package radice `it.workshop.hb`.
Applicazione legacy, in produzione, ancora in evoluzione.

## 2. Stack tecnico

| Elemento | Valore |
|---|---|
| Linguaggio | **Java 7** (compliance 1.7 nel progetto Eclipse/RAD) |
| App server | **WebSphere Application Server 8.5.5** |
| Piattaforma | Java EE 6: EJB `@Stateless`, JAX-RS (modulo mobile, contesto `/appws`) |
| Persistenza | **JDBC diretto**, SQL scritto a mano; datasource JNDI `jdbc/demotx` (transazionale) e `jdbc/demo` (letture massive) |
| Database | **Oracle** (con note per **DB2** negli script) |
| Logging | **log4j 1.x**, logger nominati per funzionalità |
| Cache | **ehcache 2.x** (`ehcache.xml` per ambiente) |
| IDE | **IBM RAD 9.6** (o Eclipse); Maven serve solo per i test del workshop |

⚠️ **Vincoli duri**: tutto il codice deve compilare ed eseguire su **Java 7** (niente lambda,
method reference, stream, `Optional`, `java.time`, `var`, `List.of`, metodi `default`).
Elenco completo: `docs/java7-vincoli.md` del repository. Niente nuove dipendenze esterne senza discuterne.

## 3. Struttura del repository (parte che ci riguarda)

| Percorso | Contenuto |
|---|---|
| `java7-rad/src/main/java/it/workshop/hb/` | codice della funzione (vedi §4) |
| `java7-rad/config/<ambiente>/` | configurazione per ambiente: `config.properties`, `log4j.properties`, `ehcache.xml` |
| `java7-rad/sql/ddl/` | schema attuale (solo riferimento) |
| `java7-rad/sql/dba/` | script da consegnare ai DBA (`AAAAMMGG_<descrizione>.sql`) |
| `java7-rad/rad/` | configurazioni di avvio di RAD (strumenti esterni Copilot, JUnit, debug locale) |
| `docs/richieste/`, `docs/issues/` | richieste (FR-J7-*) e bug (BUG-J7-*) |
| `.github/` | istruzioni, hook, agenti e skill del repository (condivisi con il team) |

## 4. Architettura applicativa (pattern da rispettare)

**Logica di business**, sempre in quest'ordine:

```
Interfaccia (view)  ->  Bean (@Stateless)  ->  BO (logica)
it.workshop.hb.ejb.view.FeedbackService
                        it.workshop.hb.ejb.FeedbackServiceBean
                                              it.workshop.hb.bo.FeedbackBO
```

- Il **Bean** è un guscio sottile: annotazioni EJB, transazioni **CMT** (`REQUIRES_NEW` sulla classe)
  e conversione degli errori in `ServizioEJBException` con messaggio esplicito
  (`"Errore in chiamata FeedbackBO.xxx"`). Non contiene logica.
- Il **BO** contiene la logica e usa direttamente i DAO.
- Il **controller REST** `it.workshop.hb.rest.ws.Feedback` (`@Path("/feedback")`) chiama l'EJB e
  costruisce la busta `RispostaRest` (valido, result, erroriGenerali, erroriCampi, transazione, urlRedirect).

**Accesso ai dati**, tre artefatti:

```
DAO         estende AbstractHbDAO, SQL in costanti String con placeholder ?
DTO         oggetto di trasporto, un campo per colonna
RowMapper   mappatura ResultSet -> DTO
```

- SQL in costanti `private static final String SQL_*`, su più righe con le keyword allineate.
  **Sempre parametri `?`**, mai concatenazione di valori (SQL injection).
- Risorse JDBC chiuse nel `finally` (`JdbcRisorse.chiudi`).

**Liste di configurazione in cache**: `CacheHb.leggiLista(nomeCache, chiave, caricatore)`, best-effort
(se la cache o il caricatore falliscono: log e lista vuota). Esempio: cache `TipiDisposizione`.

**Logging**: logger log4j per funzionalità, costante statica:

```java
private static final Logger logFeedbackDistinta = LogManager.getLogger(Costanti.LOGGER_HB_FEEDBACK_OPERAZIONE);
```

Componenti della funzione feedback distinta:
<!-- DA COMPLETARE nel Lab J7-1: elenco delle classi per livello, con una riga ciascuna
     (riassunto della mappa in docs/mappa-feedback-distinta.md di questa cartella privata). -->

## 5. Configurazione e ambienti

La configurazione **non sta nell'EAR**: è su file system, una cartella per ambiente, letta a runtime
dalla cartella indicata dalla proprietà di sistema `hb.config.dir`. Il refresh (`ConfigurazioneHb.ricarica()`)
applica le modifiche **senza riavviare**.

| Cartella | Ambiente |
|---|---|
| `local` | sviluppo in locale (RAD, debug) |
| `svil` | sviluppo |
| `svil-b` | sviluppo parallelo |
| `coll` | collaudo |
| `coll-b` | collaudo parallelo |
| `prod` | produzione |

> ⚠️ **Regola**: aggiungendo una chiave di configurazione, un logger o una cache, vanno replicati in
> **tutte** le cartelle ambiente, non solo in `local`. È una fonte ricorrente di bug
> "funziona in locale, non in collaudo".

## 6. Build, deploy e test

- **Build e deploy** in un progetto legacy come questo: sistema proprietario con script Ant che compila e installa
  l'EAR su WebSphere di sviluppo o collaudo.
- **Test**: in un progetto legacy come questo **non esistono test automatici**; la verifica si fa **in debug locale**.
  Nel repository del workshop ci sono test JUnit di esercizio che il trainer usa per controllare i lab
  (`mvn -f java7-rad/pom.xml verify`, con `"-Dj7lab6=true"` per l'accettazione): eseguili se servono, ma **non aggiungere test nuovi al
  progetto** e non proporre test automatici come soluzione. Ogni modifica deve indicare i passi di
  verifica manuale (classe `DebugLocaleFeedback`, configurazione di RAD "Debug locale feedback").
- **Database**: gli script DDL/DML li scrive il team **a mano** e li consegna ai **DBA**.
  Ogni modifica di schema richiede uno script in `java7-rad/sql/dba/`; non dare per scontato che una
  colonna nuova esista già in tutti gli ambienti.

## 7. Convenzioni di codice

- **Nomi in italiano** (classi, metodi, variabili, colonne): `leggiCampagneAttive`, `cod_contratto`.
- **Javadoc sempre in italiano**, su classi e metodi di rilievo.
- Commenti inline solo dove servono davvero.
- Stringhe ripetute in costanti `private static final`; costanti condivise in `it.workshop.hb.common.Costanti`.
- Eccezioni: `GenericException` (messaggio per il cliente), `ServizioEJBException`, `DAONotFoundException`
  (package `it.workshop.hb.exception`).
- Indentazione con **tab**.

## 8. Git e branching

Flusso: `master` ← `develop` ← `feature/<data>_<descrizione>` (es. `feature/20260115_feedback_campagne`).
Nel workshop il ramo principale si chiama `main`.

> 🧹 File generati dall'IDE (`bin/`, `target/`, `java7-rad/lib/*.jar`) vanno esclusi dai commit funzionali.

## 9. Documenti per singolo sviluppo

> 🔒 **Regola vincolante: questi documenti NON devono mai essere committati.**
> Sono materiale di lavoro privato e vivono nella cartella `docs/` **di questa cartella privata**,
> fuori dal repository: git non li vede. Non spostarli dentro il repository, non aggiungerli a un
> commit, non crearne copie nelle cartelle del repository.

- Modello: `docs/_TEMPLATE.md`
- Nome: `docs/<data>_<nome-sviluppo>.md` (es. `docs/20260115_feedback_campagne.md`), allineato al nome del branch feature.
- Ogni documento va **registrato nell'indice qui sotto**: questo file viene letto a ogni sessione,
  i file in `docs/` no. L'indice è ciò che li rende reperibili.

Il documento raccoglie obiettivo, decisioni con motivazione, componenti toccati, script DDL per i DBA,
chiavi di configurazione e ambienti, passi di verifica manuale e punti aperti.

### Indice degli sviluppi

| Documento | Sviluppo | Branch | Stato |
|---|---|---|---|

_(nessuno sviluppo registrato)_

## 10. Come lavorare su questo progetto

1. **Java 7, sempre.** Verifica mentalmente la compatibilità di ogni costrutto proposto.
2. **Segui i pattern esistenti** (Interfaccia → Bean → BO; DAO/DTO/RowMapper). Non introdurre framework, ORM o stili nuovi.
3. **Nomi e Javadoc in italiano**, indentazione con tab.
4. **Niente test automatici nuovi**: modifiche minime e verificabili in debug, con i passi da provare a mano.
5. **Modifiche di schema** → sempre lo script SQL per i DBA in `java7-rad/sql/dba/`.
6. **Nuove configurazioni, logger o cache** → in tutte le cartelle di `java7-rad/config/`.
7. Il codice è vecchio e disomogeneo: **non rifattorizzare spontaneamente** ciò che non è richiesto.
8. Se lo sviluppo in corso ha un documento in `docs/` (indice §9), **leggilo prima di iniziare** e **aggiornalo** man mano.
9. **Mai committare `AGENTS.md` né i file in `docs/`**, e mai crearne copie dentro il repository.
