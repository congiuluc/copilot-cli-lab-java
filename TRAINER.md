# Guida del trainer · laboratori GitHub Copilot CLI

Repository di esercizio per il deck **Workshop GitHub Copilot CLI** (4 ore, sviluppatori Java/React, solo terminale accanto a IBM RAD 9.6).

## Impostazione didattica: insegnare la CLI, non i wrapper

I partecipanti eseguono i comandi `copilot` e Maven mostrati nei lab. Prima di incollare, chiedete di riconoscere **prompt, opzioni e permessi**; dopo l'esecuzione fate spiegare l'effetto di un parametro e quando scegliere l'alternativa. Non sostituite questi passaggi con `avvia-copilot-j7`, `verifica-lab` o gli script di `scripts/copilot/`: gli helper restano utili per la vostra preparazione e per le integrazioni facoltative.

Dedicate il tempo alla pratica: `copilot` rispetto a `-i` e `-p`, `@file`, `/plan`, `/diff`, `/rewind`, `--resume`, filtri dei tool e review. Gli hook restano come esempio mirato di controllo automatico; nel Lab 5 del percorso A sono un approfondimento facoltativo, come MCP. Nel Lab J7-5 si esegue prima il comando diretto, poi eventualmente lo strumento esterno RAD.

La verifica comprende **sia il risultato sia la comprensione**: test realmente eseguiti (non saltati), diff pertinente, capacità di spiegare i flag. Una risposta corretta del modello non prova che un hook sia intervenuto: serve osservare il messaggio del tool.

## 1. Mappa deck → laboratori

Numeri di slide come in PowerPoint (si parte da 1). In alternativa al PowerPoint c'è la **presentazione web** sul sito del corso (menu "Per il trainer"): sorgente [`corso/presentazione-trainer.md`](corso/presentazione-trainer.md), con note del trainer (`N`), vista relatore sincronizzata (`S`) e consegna di ogni lab per entrambi i percorsi. Le soluzioni restano solo in questa guida.

| Orario | Modulo del deck | Slide di riferimento | Lab | Minuti di lab |
|---|---|---|---|---|
| 0:00 – 0:20 | 1 · Fondamenti e setup CLI | 4, 5, 8, 21 | [Lab 0](labs/00-setup.md) | 10 |
| 0:20 – 0:45 | 2 · Capire il codebase | 10, 11, 22, 23 | [Lab 1](labs/01-capire-il-codebase.md) | 15 |
| 0:45 – 1:20 | 3 · Metodo di lavoro | 12, 13, 14, 24 | [Lab 2](labs/02-plan-implement-verify-review.md) | 20 |
| 1:30 – 2:10 | 4 · Sessione interattiva | 22, 24, 30 | [Lab 3](labs/03-sessione-interattiva-bugfix.md) | 25 |
| 2:10 – 2:40 | 5 · Permessi e sicurezza | 25, 27, 35 | [Lab 4](labs/04-permessi-e-sicurezza.md) | 20 |
| 2:50 – 3:25 | 6 · Automazione e personalizzazione | 15–19, 26, 29 | [Lab 5](labs/05-automazione-e-personalizzazione.md) | 20 |
| 3:25 – 4:00 | 7 · Lab integrato e chiusura | 28, 33, 34, 36 | [Lab 6](labs/06-lab-integrato.md) | 25 |

La slide 31 ("Lab 5 · Copilot CLI") riassume in un solo esercizio parti dei Lab 0, 1, 2, 3 e 5.

### Percorso B · Java 7 legacy con RAD: il caso Feedback distinta

Stessi moduli e stessi orari del percorso A, progetto diverso: il modulo [`java7-rad`](java7-rad/README.md) (progetto RAD `hb-feedback-j7`), la funzione "feedback distinta" di un home banking su WebSphere 8.5.5 / Java 7, con uno scenario di fantasia (richiesta, analisi tecnica, AGENTS.md del team).

| Orario | Modulo del deck | Lab | Minuti di lab | Tema specifico |
|---|---|---|---|---|
| 0:00 – 0:20 | 1 · Fondamenti e setup CLI | [J7-0](labs/java7-rad/00-ambiente-rad.md) | 15 | RAD, JDK per Java 7, cartella privata, variabile delle istruzioni, `--add-dir`, `copilot instruction list` |
| 0:20 – 0:45 | 2 · Capire il codebase | [J7-1](labs/java7-rad/01-capire-e-dare-contesto.md) | 25 | sola lettura, catena Interfaccia → Bean → BO → DAO, mappa e AGENTS.md privati, istruzioni `applyTo` |
| 0:45 – 1:20 | 3 · Metodo di lavoro | [J7-2](labs/java7-rad/02-dal-requisito-al-piano.md) | 20 | FR-J7-01 → `/plan` con vincoli → checklist → documento di sviluppo privato |
| 1:30 – 2:10 | 4 · Sessione interattiva | [J7-3](labs/java7-rad/03-sessione-interattiva-bug.md) | 20 | BUG-J7-01 (config `coll-b`), BUG-J7-02 (SQL concatenato), `/diff`, `/rewind`, `!` |
| 2:10 – 2:40 | 5 · Permessi e sicurezza | [J7-4](labs/java7-rad/04-permessi-e-sicurezza.md) | 20 | permessi, `--deny-tool`, `/security-review`, hook `guardia-java7` e `guardia-file-privati` |
| 2:50 – 3:25 | 6 · Automazione e personalizzazione | [J7-5](labs/java7-rad/05-agenti-skill-e-rad.md) | 20 | agente `revisore-java7`, skill `verifica-manuale-j7`, strumenti esterni di RAD, debug locale |
| 3:25 – 4:00 | 7 · Lab integrato e chiusura | [J7-6](labs/java7-rad/06-lab-integrato-campagne.md) | 40 | FR-J7-01 dall'inizio alla fine, DDL per i DBA, configurazione in tutti gli ambienti, commit senza file privati |

Tempi: J7-1 occupa tutto il modulo 2 e J7-6 sfora di 5' il modulo 7. Soluzioni pratiche: teoria del modulo 2 ridotta a 5' con demo dal vivo dei passi 1-2 di J7-1; per J7-6 iniziare alle 3:20 oppure lasciare il passo 12 (PR) a casa.

Il deck non ha slide sul percorso B: le slide di riferimento sono le stesse del percorso A (vedi l'intestazione di ogni lab J7).

## 2. Preparazione (una settimana prima)

- [ ] **Pubblicare il repository** con tutti i branch e renderlo template:
      `./scripts/trainer/pubblica-repository.ps1 -Organizzazione <org>` (predefinito: pubblico su GitHub.com; su GHE.com aggiungere `-GheHost <sottodominio>.ghe.com -Visibilita internal`).
- [ ] Controllare la **CI** su GitHub Actions: i job "Compila percorso A", "Compila percorso B" e "Sito del corso" devono essere verdi su tutti i branch, "Test completi" verde su `soluzioni` e `checkpoint/lab2`.
- [ ] **Sito del corso** su GitHub Pages: `-AbilitaPages` nello script di pubblicazione (aggiungere `-PagesPrivato` per un sito visibile solo a chi ha accesso al repository), oppure Settings › Pages › Source = **GitHub Actions** e poi Actions › "Sito del corso" › Run workflow. Condividere l'indirizzo con i partecipanti. Vedi la sezione 9.
- [ ] Decidere come lavorano i partecipanti:
      a) repository personale creato dal template nell'organizzazione di formazione + `./scripts/crea-issue.ps1` (servono per `#numero`, `/pr`, `/delegate`);
      b) solo `git clone` o zip: tutto funziona, tranne issue e pull request (si usano i file in `docs/` con `@`).
- [ ] Policy dell'organizzazione/enterprise: **Copilot CLI** attiva; **MCP** consentito se si fa il passo 7 del Lab 5; **Copilot in the cloud** attivo se si prova `/delegate`.
- [ ] Rete: servizi GitHub e Copilot raggiungibili dal proxy; **Maven Central** o mirror interno; `learn.microsoft.com` per il server MCP facoltativo.
- [ ] Portatili: JDK 8+ con `JAVA_HOME`, Maven 3, Git, PowerShell 7, Copilot CLI aggiornata (`copilot update`). Far eseguire i controlli di versione e `mvn test` del Lab 0 **prima** del giorno del workshop: la prima build scarica le dipendenze. Gli helper `verifica-prerequisiti` e `verifica-lab` restano facoltativi per il trainer.
- [ ] **GitHub Codespaces** (alternativa all'installazione locale, per entrambi i percorsi): abilitare Codespaces per l'organizzazione e decidere chi paga; provare una volta la creazione dal repository dei partecipanti (la prima creazione richiede qualche minuto: `scripts/codespaces/post-create.sh` scarica le dipendenze Maven). Su GHE.com Codespaces è disponibile in tutte le regioni, sui repository di organizzazione. Guida per i partecipanti: [corso/codespaces.md](corso/codespaces.md).
- [ ] IBM RAD 9.6 (o Eclipse) con JUnit 4; JDK **8, 11 o 17** per Maven (JDK 20+ non compila per Java 7). Preparare i jar con il comando `dependency:copy-dependencies` del Lab J7-0. Per scaricare e verificare anche la firma di Animal Sniffer sulla baseline con bug, eseguire `mvn -f java7-rad/pom.xml verify "-Dmaven.test.skip=true"`; poi `mvn -f java7-rad/pom.xml test` deve mostrare i due fallimenti attesi.
- [ ] **PowerShell 7** (`pwsh`) sui PC Windows: serve agli hook del Lab J7-4 (senza `pwsh` l'hook va in errore e **nega tutto**, è fail-closed).
- [ ] Cartella privata: decidere il percorso (default `C:\progetti\hb-privato`; con un altro percorso i partecipanti impostano `HB_PRIVATO`). Verificare che non sia dentro un repository (OneDrive aziendale sincronizzato non è un problema per git, ma lo è per la riservatezza: meglio una cartella locale).
- [ ] Codespaces: JDK 17 del dev container, cartella privata `~/hb-privato` (persa con *Rebuild Container*).
- [ ] Se si usano le issue: `./scripts/crea-issue.ps1` crea **#6 BUG-J7-01, #7 BUG-J7-02, #8 FR-J7-01** (il percorso B non ha più la #9).
- [ ] Spiegare in apertura il contesto: lo scenario è di fantasia ma tipico dei sistemi legacy; in progetti come questo non ci sono test automatici e si verifica in debug locale. I test JUnit del modulo servono solo al trainer per controllare i lab.

## 3. Verifica del repository

Questo repository è stato generato senza poter eseguire Maven: la prima esecuzione della CI, o i comandi qui sotto su un portatile, sono la verifica di riferimento.

| Branch | Comando | Risultato atteso |
|---|---|---|
| `main` | `mvn test` | compila; **5 test falliti** (elenco sotto); i test dei lab 2 e 6 risultano saltati |
| `checkpoint/lab2` | `mvn test "-Dlab2=true" "-Dtest=EstrattoContoServiceTest"` | 7 test di FR-001 verdi |
| `soluzioni` | `mvn test "-Dlab2=true" "-Dlab6=true"` | tutti i test verdi, compresi quelli dei lab 2 e 6 |
| `main` | `mvn -f java7-rad/pom.xml test` | compila a livello 1.7, **18 test, 2 falliti** (elenco sotto); i test di accettazione non sono compilati; non arriva ad Animal Sniffer |
| `soluzioni` | `mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true"` | **29 test, 0 falliti** (18 + 11 di accettazione FR-J7-01), controllo API Java 7 superato |
| tutti | `python sito/costruisci.py --controlla` | sito generato in `_site/`, nessun link interno rotto |

Test che falliscono su `main`, di proposito:

| Test | Bug |
|---|---|
| `CalcolatoreCommissioniTest.ordinarioGiovaniGratuitoEsattamenteAllaSoglia` | BUG-101 (`<` invece di `<=`) |
| `CalcolatoreCommissioniTest.istantaneoArrotondaAlCentesimo` | BUG-102 (`double` + `RoundingMode.DOWN`) |
| `CalcolatoreCommissioniTest.istantaneoArrotondaMetaCentesimoPerEccesso` | BUG-102 |
| `IbanValidatorTest.accettaIbanConSpaziEMinuscole` | BUG-103 (manca la normalizzazione) |
| `BonificoServiceTest.accettaIbanOrdinanteFormattato` | BUG-103 (anche la ricerca del conto va normalizzata) |

Test che falliscono su `main` nel modulo `java7-rad`, di proposito:

| Test che fallisce su `main` | Bug |
|---|---|
| `ConfigurazioneAmbientiTest.ogniAmbienteHaLeChiaviDiLocalEIlLoggerFeedbackDistinta` | BUG-J7-01: `coll-b` senza `feedback.operazioniMinimeTraRichieste` e senza logger `FeedbackDistinta` |
| `FeedbackDistintaDAOTest.contaFeedbackUtentePassaIlCodiceUtenteComeParametro` | BUG-J7-02: `codUtente` concatenato nello SQL (CWE-89) |

## 4. Risultati attesi e punti di discussione

### Lab 0
- Errore di policy all'avvio → la policy Copilot CLI non è attiva per l'organizzazione dell'utente.
- Su GHE.com l'accesso è `copilot login --host https://SUBDOMAIN.ghe.com` ([command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)).

### Lab 1
- Far notare che l'output di `!comando` **non** entra nel contesto: se serve, lo deve eseguire Copilot.
- `/init` produce istruzioni generiche: il valore sta nelle regole aggiunte dal team (BigDecimal, Java 8, package legacy).
- Esempio di risultato: `docs/ARCHITETTURA.md` e `.github/copilot-instructions.md` sul branch `soluzioni`.

### Lab 2
- Errore tipico del modello: calcolare il saldo iniziale **senza** sottrarre i movimenti successivi al periodo → falliscono `estrattoDelMeseDiMarzo` e `periodoSenzaMovimenti`. È il motivo per cui il piano va rivisto prima di implementare.
- Altro errore tipico: ordinare solo per data → fallisce `movimentiOrdinatiPerDataEPoiPerId`.

### Lab 3
- BUG-103 è la lezione principale: correggere solo `IbanValidator` lascia rosso `BonificoServiceTest.accettaIbanOrdinanteFormattato` (conto non trovato). Il piano deve coprire entrambi i punti.
- `/rewind` annulla l'ultimo turno e ripristina i file modificati in quel turno; non annulla comandi già eseguiti fuori dai file (in alternativa `git restore`).

### Lab 4
Problemi che la security review dovrebbe trovare (almeno 5):

| # | Dove | Problema | CWE | Rischio |
|---|---|---|---|---|
| 1 | `legacy/ReportMovimentiDao.cercaMovimenti` | SQL concatenata con input utente | CWE-89 | Alto |
| 2 | `legacy/ConfigurazioneDatabase.PASSWORD` | credenziale nel codice | CWE-798 | Alto |
| 3 | `application.properties` → `report.db.password` | password in chiaro nel repository | CWE-260 | Alto |
| 4 | `legacy/ArchivioReport.salva` | nome file non controllato (path traversal) | CWE-22 | Alto |
| 5 | `ReportMovimentiDao` (log della query) e `ArchivioReport` (stampa dell'IBAN) | dati personali e query nei log | CWE-532 | Medio |
| 6 | `ArchivioReport.generaCodiceDownload` | `java.util.Random` per un codice di sicurezza | CWE-338 | Medio |

- `--available-tools='view,grep,glob'` toglie i tool al modello; `--deny-tool` nega l'uso ma il tool resta visibile. Le regole deny vincono sempre sulle allow.
- `--secret-env-vars` toglie la variabile dall'ambiente della shell e dei server MCP dell'agente.

### Lab 5
- Far eseguire prima i comandi espliciti, spiegando `-p` rispetto a `-i`, `-s`, `--available-tools` e `--share`. Il JSONL contiene eventi della CLI: non equivale a un array applicativo di TODO. Gli script pronti si leggono solo dopo, come esempio facoltativo.
- Gli agenti personalizzati si caricano all'avvio: dopo la copia bisogna **riavviare** la CLI.
- Hook `preToolUse` di tipo command: se lo script va in errore il comando viene **negato** (fail-closed); se va in timeout il comando prosegue ([hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)). Gli script del repository terminano sempre con `exit 0` per questo.
- In modalità `-p` gli hook del repository si caricano solo se la cartella è già considerata attendibile: far avviare prima una sessione interattiva e confermare la fiducia.

### Lab 6
- Far confrontare il consumo di AI credits tra chi ha usato autopilot con `/autopilot OBIETTIVO --max-ai-credits N` e chi ha guidato passo passo.
- `/delegate` apre una pull request tramite Copilot cloud agent: richiede il repository su GitHub e la policy "Copilot in the cloud".

### Percorso B (Java 7 legacy con RAD)

- **J7-0** — L'errore più frequente resta il JDK (21/25 non compilano per Java 7). Il punto chiave è la **cartella privata**: fate vedere `copilot instruction list` senza e con `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` (compare "Nested AGENTS.md") e spiegate perché non si avvia Copilot dalla cartella "workspace" non git: si carica l'AGENTS.md della workspace ma non `.github/instructions`, hook, agenti e skill dei repository (verificato con Copilot CLI 1.0.95).
- **J7-1** — In sola lettura (`--available-tools=view,grep,glob`) Copilot non può nemmeno eseguire `mvn`: è voluto. Al passo 4 quasi sempre Copilot trova da solo la configurazione mancante in `coll-b`: anticipa BUG-J7-01, va bene. Al passo 10 un modello senza istruzioni proporrebbe `stream().filter().map().collect()`: con le istruzioni deve rispondere con un `for`. Controllate che la mappa finisca nella cartella privata e non in `java7-rad/docs/` (che comunque è in `.gitignore`).
- **J7-2** — La differenza "App e Web" (requisiti) contro "solo App" (analisi v1.1) è il gancio per il "dubitare del piano". Punti della checklist che saltano più spesso: chiave di cache con la data (molti propongono una chiave fissa), configurazione in tutti e sei gli ambienti, verifica manuale (molti piani propongono "scrivere test JUnit"). Nessun file del repository deve cambiare.
- **J7-3** — BUG-J7-01: Copilot tende a "uniformare" anche gli altri ambienti o a riordinare i file: è l'occasione per `/diff` e `/rewind`. BUG-J7-02: la correzione sbagliata tipica è l'escape degli apici (`replace("'", "''")`); quella giusta è `AND COD_UTENTE = ?` con `codUtente` come secondo parametro di `eseguiConteggio`. Commit per nome: 3 file.
- **J7-4** — `/security-review` lavora sulle modifiche non committate: per questo il passo 4 rimette nella cartella di lavoro il DAO di `main`. Hook: `guardia-java7` nega lo stream e Copilot di solito si corregge leggendo il motivo; `guardia-file-privati` nega `git add -A` solo se nel repository c'è un file privato (`AGENTS.md`, `_TEMPLATE.md`, `docs/AAAAMMGG_*.md`): mostrate le tre regole nello script, sono volutamente semplici. Gli hook escono sempre con 0 e stampano un solo JSON; un errore dello script nega tutto (fail-closed), un timeout lascia passare.
- **J7-5** — Il revisore ha solo `read` e `search`: se propone di "eseguire i test" o di aggiungere test JUnit, la checklist (punto 8) è stata ignorata: buona discussione su quanto un agente segua le istruzioni. In RAD gli strumenti esterni mostrano la risposta nella Console dopo 10-30 secondi: avvisate. `DebugLocaleFeedback` è la "verifica in debug locale" di un progetto legacy come questo, senza WebSphere né database.
- **J7-6** — Errori tipici: chiave di cache fissa, senza data (fallisce `laChiaveDellaCacheContieneLaDataDelGiorno`) oppure con l'ora fino ai millisecondi (fallisce `dueChiamateLeggonoLeCampagneDalDatabaseUnaSolaVolta`), eccezione del DAO non gestita (fallisce `erroreNellaLetturaDelleCampagneNonBloccaLaConfigurazione` se non si passa da `CacheHb.leggiLista`), cache aggiunta solo in `local` (fallisce `ogniAmbienteHaLaCacheCampagneFeedback...` con il nome della cartella), costruttore a 5 argomenti rimosso (non compila `FeedbackBOTest`), `ALTER TABLE` scritto solo nel rollback commentato (il test ignora i commenti `--`). Bean, interfaccia e controller non hanno bisogno di modifiche di codice: se Copilot li riscrive, è refactoring non richiesto.

## 5. Problemi frequenti

| Sintomo | Causa | Soluzione |
|---|---|---|
| `mvn test -Dlab2=true` non esegue i test in PowerShell | parsing degli argomenti con `-D` | mettere l'argomento tra virgolette: `mvn test "-Dlab2=true"`, oppure usare `scripts/verifica-lab.ps1` |
| Dopo il Lab 5 **ogni** comando shell viene negato con "hook errored" | il comando dell'hook non parte, ad esempio perché manca `pwsh` | verificare `pwsh --version` e `.github/hooks/conferma-shell.json`; se necessario rimuovere solo il file copiato per la demo. Per l'hook alternativo `sicurezza.json`, controllare anche la [execution policy](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_execution_policies) e gli script in `tools/hooks/` |
| L'agente `revisore-sicurezza` non compare | CLI non riavviata o file nella cartella sbagliata | `.github/agents/revisore-sicurezza.agent.md`, poi riavviare |
| `/mcp` mostra il server come non connesso | rete o policy MCP | il passo è facoltativo: saltarlo |
| `#3` non trovato | issue non create o numerate diversamente | `./scripts/crea-issue.ps1` oppure `@docs/issues/...` |
| Maven non scarica JUnit | proxy o mirror | `~/.m2/settings.xml` secondo le indicazioni IT |
| `Source option 7 is no longer supported` (percorso B) | JDK 20 o successivo | JDK 8, 11 o 17 in `JAVA_HOME` (`winget install Microsoft.OpenJDK.17`) |
| `Undefined reference: java.time...` nella build del modulo Java 7 | Animal Sniffer ha trovato API di Java 8 | è il comportamento atteso: correggere il codice in Java 7 |
| In RAD: *missing required library lib/...jar* | jar non scaricati | `./scripts/j7/scarica-librerie.ps1`, poi F5 sul progetto |
| `avvia-copilot-j7`: *Cartella privata non trovata* | cartella non creata o percorso diverso | `prepara-cartella-privata`; con un altro percorso impostare `HB_PRIVATO` |
| Copilot non conosce ambienti e regole | variabile delle istruzioni non impostata nel terminale di avvio | `/exit`, impostare `COPILOT_CUSTOM_INSTRUCTIONS_DIRS`, controllare `copilot instruction list`, avviare con `--add-dir` come nel Lab J7-0 |
| Dopo il Lab J7-4 ogni modifica o comando viene negato | hook in errore: manca `pwsh` (Windows) o il bit di esecuzione (Codespaces) | installare PowerShell 7 / `chmod +x tools/hooks/*.sh`, riavviare Copilot |
| `verifica-lab-j7 6` su `main`: errori di compilazione | normale prima del Lab J7-6 | i test di accettazione compilano solo dopo l'implementazione |
| Il documento di sviluppo finisce nel repository | percorso relativo interpretato sulla root del repository | percorso completo della cartella privata nel prompt; l'hook impedisce comunque il commit |
| In RAD gli strumenti "Copilot CLI - …" non compaiono | configurazioni condivise non ancora caricate | Run › External Tools › External Tools Configurations… (le trova in `java7-rad/rad/`); se serve chiudere e riaprire il progetto |
| La Console di RAD mostra caratteri strani | codifica della console | le configurazioni usano UTF-8 e `--no-color`; controllare Run Configurations › Common › Encoding |
| RAD non vede le modifiche di Copilot | workspace non aggiornato | F5 sul progetto, oppure Preferences › General › Workspace › Refresh using native hooks or polling |
| Codespaces: `copilot` chiede l'accesso a ogni nuovo codespace | le credenziali restano nel codespace | `/login` con device code; usare sempre lo stesso codespace (fermarlo, non eliminarlo) |
| Codespaces non si crea dal repository personale | account EMU: Codespaces non è disponibile sui repository di proprietà dell'utente | creare il repository nell'organizzazione di formazione |
| Il sito non si pubblica | Pages non attivo o sorgente "Deploy from a branch" | Settings › Pages › Source = GitHub Actions, poi rilanciare il workflow "Sito del corso" |

## 6. Soluzioni

- Branch `soluzioni`: codice corretto, FR-001 e FR-002, correzioni di sicurezza, `.github/` completo e `SOLUZIONI.md` con le spiegazioni.
- Branch `soluzioni`: BUG-J7-01 e BUG-J7-02 corretti, FR-J7-01 implementata (script `java7-rad/sql/dba/20260115_campagna_feedback.sql`, DAO/DTO/RowMapper delle campagne, cache `CampagneFeedback` in tutti gli ambienti, BO), `.github/` con istruzioni, hook, agente e skill del percorso B, e gli esempi dei documenti privati in `docs/soluzioni-j7/` (mappa, piano, verifica manuale). Spiegazioni in `SOLUZIONI.md`, sezione percorso B.
- Branch `checkpoint/lab2`: `main` + FR-001, per chi resta indietro.

## 7. Repository pubblico

- Il repository è pensato per essere **pubblico su GitHub.com**: tutti i contenuti sono di fantasia. Non aggiungere materiali dei clienti, nemmeno anonimizzati; per un'edizione dedicata a un cliente usare una **copia privata o interna** e tenerla separata.
- Pubblicazione: `./scripts/trainer/pubblica-repository.ps1 -Organizzazione <org> -AbilitaPages` (visibilità predefinita `public`).
- GHE.com e organizzazioni EMU: solo repository privati e interni; gli account EMU non possono fare fork di repository esterni all'enterprise né creare codespace su di essi. Importare il repository con `-GheHost <host> -Visibilita internal` ([Abilities and restrictions of managed user accounts](https://docs.github.com/en/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/abilities-and-restrictions-of-managed-user-accounts)).

## 8. Disponibilità GitHub.com / GHE.com

Tabella completa con le fonti: [docs/disponibilita-piattaforme.md](docs/disponibilita-piattaforme.md).

## 9. Sito del corso (GitHub Pages)

- **Cosa pubblica**: home, capitoli del corso (`corso/`), lab dei due percorsi (`labs/`), riferimenti (`docs/`) e la presentazione del trainer (`corso/presentazione-trainer.md`, pubblica come il resto del sito: niente soluzioni nelle note). Ordine e titoli del menu: [`sito/struttura.json`](sito/struttura.json). `TRAINER.md` e `SOLUZIONI.md` **non** sono pubblicati.
- **Come**: il workflow [`pages.yml`](.github/workflows/pages.yml) esegue `python sito/costruisci.py --controlla` (fallisce se un link interno è rotto) e pubblica `_site/` con `actions/deploy-pages`. Si avvia a ogni push su `main` che tocca `corso/`, `labs/`, `docs/` o `sito/`, oppure a mano.
- **Visibilità**: con GitHub Enterprise Cloud il sito di un repository privato può essere privato (solo chi ha accesso al repository). Con account EMU (e quindi su GHE.com) i siti sono sempre pubblicati privatamente ([GitHub Pages limits](https://docs.github.com/en/enterprise-cloud@latest/pages/getting-started-with-github-pages/github-pages-limits)).
- **Passo passo**: nei lab ogni titolo `### N. …` diventa un passo con la spunta **Fatto**; l'avanzamento resta nel browser del partecipante (localStorage), nessun dato viene inviato.
- **Modifiche**: si modificano solo i Markdown; per una nuova pagina aggiungerla in `sito/struttura.json`. Anteprima: `python sito/costruisci.py` e `python -m http.server 8000 --directory _site`.

## 10. GitHub Codespaces

- **Cosa c'è**: [`.devcontainer/devcontainer.json`](.devcontainer/devcontainer.json) usa l'immagine `mcr.microsoft.com/devcontainers/java:17` con Maven, Copilot CLI, GitHub CLI e Python; alla creazione [`scripts/codespaces/post-create.sh`](scripts/codespaces/post-create.sh) compila i due progetti (scarica dipendenze e plugin) e installa il generatore del sito.
- **Risultati**: in Codespaces valgono gli stessi risultati attesi di Windows (JDK 17 compila il percorso A per Java 8 e il percorso B con `release 7`). I comandi `copilot` e Maven dei lab restano gli stessi; per variabili e comandi di shell si usa la variante bash. Gli helper facoltativi sono i `.sh`.
- **Percorso B senza RAD**: in Codespaces non c'è RAD; i partecipanti lavorano dal terminale con l'editor di VS Code nel browser. La cartella privata è `~/hb-privato` e si perde con *Rebuild Container*.
- **Costi**: il dev container chiede almeno 2 core. Sul repository pubblico un codespace è pagato dall'account personale di chi lo crea, salvo che l'organizzazione proprietaria lo consenta a proprie spese; GitHub Free include 120 ore di calcolo al mese con moltiplicatore 2 per la macchina a 2 core, cioè 60 ore, e 15 GB-mese di spazio ([GitHub Codespaces billing](https://docs.github.com/en/billing/concepts/product-billing/github-codespaces)). Ricordare ai partecipanti di fermare il codespace a fine giornata e di eliminarlo dopo il workshop ([guida](corso/codespaces.md)).
- **Disponibilità**: GitHub.com ✓ e GHE.com ✓ (tutte le regioni di data residency), sui repository di organizzazione; le feature del dev container si scaricano da `ghcr.io` (su GHE.com: non documentato). Fonti in [docs/disponibilita-piattaforme.md](docs/disponibilita-piattaforme.md).
