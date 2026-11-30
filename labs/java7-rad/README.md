# Percorso B · Java 7 legacy con RAD: il caso Feedback distinta

Per chi sviluppa applicazioni **Java 7 su WebSphere** con **IBM RAD 9.6** (o Eclipse) e vuole usare **GitHub Copilot CLI** in un terminale accanto all'IDE, su un codice che somiglia a quello di tutti i giorni: EJB, JDBC con SQL scritto a mano, configurazione per ambiente, nessun test automatico.

Si lavora anche da **GitHub Codespaces** (terminale bash, JDK 17 che compila per Java 7): vedi la [guida Codespaces](../../corso/codespaces.md). [![Open in GitHub Codespaces · percorso B](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-b%2Fdevcontainer.json) Comandi e scorciatoie della CLI: [cheatsheet](../../corso/cheatsheet-copilot-cli.md).

## Prima i comandi, poi le comodità dell'IDE

Avvii **direttamente `copilot`** e impari a combinare nome della sessione, contesto e permessi. `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` indica dove cercare l'AGENTS.md privato; `--add-dir` aggiunge la cartella ai percorsi accessibili; `--available-tools` limita gli strumenti visibili al modello. Il Lab J7-0 spiega impostazione e durata della variabile per PowerShell e bash.

Gli helper `avvia-copilot-j7` e `verifica-lab-j7` rimangono comodità facoltative per trainer e integrazione RAD, non il percorso didattico principale. Gli script degli **hook** rimangono perché implementano un controllo automatico: impari a riconoscerne gli effetti senza doverli riscrivere. Prima di ogni verifica distingui fra comando eseguito da te (`!` o terminale) e comando affidato all'agente, che può leggerne l'output.

## Lo scenario

*Banca Demo Home Banking* ha in produzione la funzione **"feedback distinta"**: dopo un bonifico l'App chiede al cliente un voto, alcune etichette e un commento. Il codice è nel modulo [`java7-rad`](../../java7-rad/README.md) (progetto RAD `hb-feedback-j7`).

Nei laboratori fai quello che fa il team ogni settimana:

1. capisci il codice legacy e dai a Copilot il **contesto** giusto, tenendo privato quello che è privato;
2. trasformi una richiesta del Business ([FR-J7-01 · campagne di rilevazione](../../docs/richieste/FR-J7-01-campagne-feedback.md) e la sua [analisi tecnica](../../docs/richieste/FR-J7-01-analisi-tecnica.md)) in un **piano**;
3. correggi due **bug realistici**: [BUG-J7-01](../../docs/issues/BUG-J7-01-config-ambiente-mancante.md) "funziona in locale, non in collaudo" e [BUG-J7-02](../../docs/issues/BUG-J7-02-sql-concatenato.md) "query costruita per concatenazione";
4. metti **guardrail** (permessi, hook) e strumenti di team (agente revisore, skill);
5. implementi la richiesta dall'inizio alla fine, con lo script per i DBA e la verifica manuale.

## Architettura del modulo

```text
App ──► /appws/rest/feedback/configurazione | /inserisci
          │
          ▼
rest.ws.Feedback                 controller REST (solo canale App)
          │ @EJB
          ▼
ejb.view.FeedbackService ──► ejb.FeedbackServiceBean    interfaccia + Bean @Stateless: guscio sottile, CMT REQUIRES_NEW
          │
          ▼
bo.FeedbackBO                    logica: validazioni, distinta, configurazione, cache
          │
          ├──► feedback.dao.*DAO ──► AbstractHbDAO (JNDI jdbc/demotx, SQL in costanti con ?)
          │         └── RowMapper ──► feedback.dto.*DTO
          ├──► ConfigurazioneHb  ──► config/<ambiente>/config.properties
          └──► CacheHb           ──► config/<ambiente>/ehcache.xml
                                     config/<ambiente>/log4j.properties (logger FeedbackDistinta)

ambienti: local · svil · svil-b · coll · coll-b · prod
```

## I laboratori

| Lab | Modulo del deck | Durata | Criterio di successo | Verifica |
|---|---|---|---|---|
| [J7-0 · Ambiente: RAD, Copilot CLI e cartella privata](00-ambiente-rad.md) | 1 · Fondamenti e setup | 15' | progetto in RAD (o Codespaces), 2 test falliti, cartella privata, `Nested AGENTS.md` caricato | `mvn -f java7-rad/pom.xml test`, `/instructions` |
| [J7-1 · Capire il codice legacy e dare il contesto](01-capire-e-dare-contesto.md) | 2 · Capire il codebase | 25' | mappa nella cartella privata, AGENTS.md completato, istruzioni Java 7 attive | `copilot instruction list` |
| [J7-2 · Dal requisito al piano](02-dal-requisito-al-piano.md) | 3 · Metodo di lavoro | 20' | piano verificato con la checklist, nel documento di sviluppo privato | indice di AGENTS.md |
| [J7-3 · Sessione interattiva: due bug realistici](03-sessione-interattiva-bug.md) | 4 · Sessione interattiva | 20' | BUG-J7-01 e BUG-J7-02 corretti, 0 test falliti | `mvn -f java7-rad/pom.xml verify` |
| [J7-4 · Permessi, sicurezza e guardrail](04-permessi-e-sicurezza.md) | 5 · Permessi e sicurezza | 20' | `git push` negato, security review, i due hook negano | `/env` |
| [J7-5 · Agente revisore, skill e Copilot dentro RAD](05-agenti-skill-e-rad.md) | 6 · Automazione e personalizzazione | 20' | agente e skill caricati, comandi `-p` e `-i` confrontati; RAD facoltativo | `/agent`, `/skills`, comando diretto |
| [J7-6 · Lab integrato: campagne di rilevazione](06-lab-integrato-campagne.md) | 7 · Lab integrato e chiusura | 40' | FR-J7-01 implementata, revisione, commit senza file privati | Maven `clean verify` con `-Dj7lab6=true` |

## Le regole del progetto (valgono per te e per Copilot)

| Regola | Perché |
|---|---|
| **Java 7, sempre**: niente lambda, stream, `Optional`, `java.time` | in produzione gira WebSphere 8.5.5 con Java 7 ([vincoli](../../docs/java7-vincoli.md)) |
| Pattern **Interfaccia → Bean → BO → DAO** con DTO e RowMapper | il codice esistente è fatto così: niente stili nuovi |
| SQL in costanti `SQL_*` con **soli parametri `?`** | SQL injection (BUG-J7-02) |
| Chiavi, logger e cache in **tutte** le cartelle di `config/` | "funziona in locale, non in collaudo" (BUG-J7-01) |
| Modifiche di schema con uno **script per i DBA** in `java7-rad/sql/dba/` | il database lo aggiornano i DBA, a mano |
| Nomi e Javadoc in **italiano**, indentazione con **tab** | convenzioni del team |
| **Nessun test automatico** in un progetto legacy come questo: verifica **in debug locale** | non c'è una rete di sicurezza: modifiche piccole e verificabili |
| **AGENTS.md e documenti di sviluppo sono privati**: vivono fuori dal repository e non si committano mai | contengono note interne del team |
| Branch `feature/<data>_<descrizione>` | flusso `master` ← `develop` ← `feature/...` |

## Come si verifica

I comandi sono identici in PowerShell e bash. `-f` seleziona il modulo; `verify` arriva al controllo API di Animal Sniffer, mentre `test` esegue soltanto le fasi fino ai test:

| Comando | Quando | Risultato atteso |
|---|---|---|
| `mvn -f java7-rad/pom.xml test` | Lab J7-0 | 18 test, **2 falliti** (i due bug), `BUILD FAILURE` atteso solo qui |
| `mvn -f java7-rad/pom.xml verify` | dopo il Lab J7-3 | 18 test, 0 falliti, API Java 7 verificate |
| `mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true"` | dopo il Lab J7-6 | 29 test (con gli 11 di accettazione di FR-J7-01), 0 falliti, API Java 7 verificate |

Non fermarti a `BUILD SUCCESS`: controlla il numero dei test e quelli saltati. Senza `-Dj7lab6=true` i test della nuova richiesta non vengono nemmeno aggiunti alla compilazione.

> [!NOTE]
> In molti progetti legacy come questo non ci sono test automatici. Qui i test JUnit servono al workshop per controllare i lab; la prova "vera" resta quella manuale, in debug locale, con `DebugLocaleFeedback`.

## Documenti del percorso

- Richiesta: [FR-J7-01 · requisiti utente](../../docs/richieste/FR-J7-01-campagne-feedback.md) · [analisi tecnica](../../docs/richieste/FR-J7-01-analisi-tecnica.md)
- Bug: [BUG-J7-01](../../docs/issues/BUG-J7-01-config-ambiente-mancante.md) · [BUG-J7-02](../../docs/issues/BUG-J7-02-sql-concatenato.md)
- Modelli della cartella privata e della configurazione `.github/`: [lab-assets/java7](../../lab-assets/java7/README.md)
- [Java 7: cosa si può usare](../../docs/java7-vincoli.md) · [Disponibilità GitHub.com / GHE.com](../../docs/disponibilita-piattaforme.md)

## Prerequisiti specifici

| Cosa | Perché |
|---|---|
| IBM RAD 9.6 (o Eclipse) **oppure** GitHub Codespaces | aprire il progetto, eseguire test e debug |
| JDK **8, 11 o 17** per Maven (`JAVA_HOME`) | dal JDK 20 `javac` non compila più per Java 7; Microsoft Build of OpenJDK 17: `winget install Microsoft.OpenJDK.17` |
| Maven 3 con accesso a Maven Central (o al mirror aziendale) | build e download dei jar per RAD |
| PowerShell 7 (`pwsh`) su Windows | gli hook del Lab J7-4 |
| GitHub Copilot CLI con accesso effettuato | tutti i lab |
