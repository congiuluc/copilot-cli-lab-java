# Modulo `hb-feedback-j7` · Java 7 con IBM RAD

Modulo di esercizio del **percorso B** del workshop: la funzione **"feedback distinta"** di *Banca Demo Home Banking* (l'App chiede al cliente un giudizio dopo una disposizione di pagamento), scritta come un'applicazione legacy reale: **Java 7, Java EE 6, WebSphere 8.5.5**, EJB, JDBC con SQL scritto a mano, log4j 1.x, ehcache 2.x, configurazione su file per ambiente.

Guida passo passo: [labs/java7-rad](../labs/java7-rad/README.md) · Vincoli di linguaggio e regole: [docs/java7-vincoli.md](../docs/java7-vincoli.md)

## Architettura

```text
App ──► POST /appws/rest/feedback/inserisci     GET /appws/rest/feedback/configurazione
          │
          ▼
rest.ws.Feedback            controller JAX-RS (solo modulo mobile), busta RispostaRest
          │ @EJB
          ▼
ejb.view.FeedbackService ──► ejb.FeedbackServiceBean      interfaccia + Bean @Stateless (CMT REQUIRES_NEW, ServizioEJBException)
          │
          ▼
bo.FeedbackBO               logica: validazioni, distinta, configurazione, cache, inserimento
          │
          ├──► feedback.dao.FeedbackDistintaDAO   ─┐
          ├──► feedback.dao.DistintaDAO            ├─ estendono dao.AbstractHbDAO (JNDI jdbc/demotx, SQL con ?)
          ├──► feedback.dao.TipoDisposizioneDAO   ─┘   + RowMapper e DTO in feedback.dto
          ├──► config.ConfigurazioneHb   config/<ambiente>/config.properties
          └──► cache.CacheHb             config/<ambiente>/ehcache.xml (cache TipiDisposizione)
```

| Package (`it.workshop.hb.`) | Contenuto |
|---|---|
| `ejb.view`, `ejb` | interfaccia EJB `FeedbackService` e Bean `FeedbackServiceBean` |
| `bo` | `FeedbackBO`, la logica della funzione |
| `feedback.dao`, `feedback.dto` | DAO, RowMapper e DTO della funzione |
| `dao` | `AbstractHbDAO`, `RowMapper`, `JdbcRisorse` |
| `rest.ws`, `rest.dto` | controller REST `Feedback`, `RispostaRest`, `ErroreGenerico`, `Transazione` |
| `config`, `cache`, `common`, `exception` | configurazione per ambiente, cache, costanti, eccezioni |

| Cartella | Contenuto |
|---|---|
| `config/<ambiente>/` | `config.properties`, `log4j.properties`, `ehcache.xml` per `local`, `svil`, `svil-b`, `coll`, `coll-b`, `prod` |
| `sql/ddl/` | schema attuale delle tabelle (riferimento) |
| `sql/dba/` | script da consegnare ai DBA ([convenzione](sql/dba/LEGGIMI.md)) |
| `rad/` | configurazioni di avvio di RAD |
| `lib/` | jar per RAD, scaricati con Maven `dependency:copy-dependencies` ([istruzioni](lib/LEGGIMI.md)) |
| `src/test/java` | test JUnit di esercizio e `DebugLocaleFeedback` (prova manuale in debug) |
| `src/test-accettazione/java` | test di accettazione di [FR-J7-01](../docs/richieste/FR-J7-01-campagne-feedback.md), attivi solo con `-Dj7lab6=true` |

Difetti voluti per i lab: [BUG-J7-01](../docs/issues/BUG-J7-01-config-ambiente-mancante.md) (configurazione mancante in `coll-b`) e [BUG-J7-02](../docs/issues/BUG-J7-02-sql-concatenato.md) (SQL concatenato).

> [!NOTE]
> In un progetto legacy come questo da cui nasce l'esercizio **non ci sono test automatici**: si verifica in debug locale. Qui i test JUnit servono al workshop per controllare i lab; la prova manuale si fa con `DebugLocaleFeedback`.

## Aprirlo in RAD (o Eclipse)

1. Scarica i jar in `lib/` (una volta sola, dalla root del repository): `mvn -f java7-rad/pom.xml dependency:copy-dependencies "-DoutputDirectory=lib" "-DincludeScope=test"`, identico in PowerShell e bash.
2. **File › Import › General › Existing Projects into Workspace**, cartella `java7-rad`: il progetto si chiama **`hb-feedback-j7`** ed è già configurato per Java 7 (compliance 1.7, codifica UTF-8, output in `bin/`). Non spuntare *Copy projects into workspace*.
3. Nella cartella `rad/` ci sono le configurazioni di avvio condivise, che RAD trova da solo:
   - **Run › External Tools**: `Copilot CLI - terminale nel repository`, `Copilot CLI - spiega il file selezionato`, `Copilot CLI - revisione Java 7 del file selezionato`;
   - **Run › Run Configurations › JUnit**: `Test J7 (fuso Europe-Rome)`;
   - **Run › Debug Configurations › Java Application**: `Debug locale feedback (config local)`.

## Build da riga di comando

**PowerShell e bash**, dalla root del repository:

```powershell
PS> mvn -f java7-rad/pom.xml test
```

Il primo comando ha i due fallimenti attesi di `main`. Dopo le correzioni del Lab J7-3:

```powershell
PS> mvn -f java7-rad/pom.xml verify
```

Solo dopo l'implementazione di FR-J7-01:

```powershell
PS> mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true"
```

- Su `main`: 18 test, **2 falliscono di proposito** (BUG-J7-01 e BUG-J7-02). Con `-Dj7lab6=true` la compilazione dei test di accettazione fallisce finché FR-J7-01 non è implementata.
- **JDK**: per compilare a livello 7 serve un JDK **8, 11 o 17** (dal JDK 20 `javac` non accetta più la release 7). Con JDK 9–19 la build usa `--release 7`.
- **Controllo delle API**: nella fase `verify`, Animal Sniffer confronta il bytecode con le API di Java 7 e fa fallire la build se il codice usa, per esempio, `java.time` o `Comparator.comparing`, che con un JDK 8 compilerebbero senza errori. Il solo `test` non arriva a questo controllo.
- I test girano con il fuso `Europe/Rome` e leggono `config/` dalla cartella del modulo.
