# Lab J7-0 · Ambiente: RAD, Copilot CLI e cartella privata

**Modulo del deck:** 1 · Fondamenti e setup · **Durata:** 15' · **Livello:** principiante

## Cosa imparerai

- Aprire il progetto Java 7 `hb-feedback-j7` in RAD (o lavorare da Codespaces) e compilarlo a livello Java 7.
- Creare la **cartella privata** con `AGENTS.md` e `docs/`, fuori dal repository.
- Avviare direttamente Copilot CLI dalla root del repository, caricando l'AGENTS.md privato con una variabile e `--add-dir`.
- Controllare quali istruzioni legge Copilot con `copilot instruction list`.

## Prima di iniziare

- [ ] GitHub Copilot CLI installata e accesso fatto (`copilot login`; su GHE.com `copilot login --host https://SUBDOMAIN.ghe.com`).
- [ ] Repository del workshop clonato (Windows) oppure codespace del percorso B aperto ([guida Codespaces](../../corso/codespaces.md)): [![Open in GitHub Codespaces · percorso B](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-b%2Fdevcontainer.json)
- [ ] Un terminale aperto nella **root del repository**, sul branch `main`.
- [ ] Windows: IBM RAD 9.6 (o Eclipse) e PowerShell 7 (`pwsh`).

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI | ✓ | ✓ |
| Accesso alla CLI | ✓ `copilot login` | ✓ `copilot login --host https://SUBDOMAIN.ghe.com` |
| `AGENTS.md` e istruzioni personalizzate, `copilot instruction list` | ✓ | ✓ (funzioni della CLI GA) |
| `--add-dir` | ✓ | ✓ (funzioni della CLI GA) |
| Variabile `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` | ✓ | non documentato |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../../docs/disponibilita-piattaforme.md)

## Passi

### 1. Controlla JDK e Maven

**Perché:** il modulo si compila a livello Java 7 e serve un JDK 8, 11 o 17 (dal JDK 20 `javac` non accetta più Java 7).

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> java -version
PS> mvn -v
PS> copilot --version
PS> copilot --help
```

**Codespaces / Linux / macOS (bash)**

```bash
$ java -version
$ mvn -v
$ copilot --version
$ copilot --help
```

**Cosa dovresti vedere:** una versione di Java **1.8**, **11** o **17** (in Codespaces di solito 17) e Maven 3.

```text
openjdk version "17.0.13" 2024-10-15 LTS
Apache Maven 3.9.9
```

> [!TIP]
> Su Windows, se hai solo un JDK 21 o più recente: `winget install Microsoft.OpenJDK.17`, poi imposta `JAVA_HOME` sulla cartella del JDK 17 e riapri il terminale.

### 2. Scarica le librerie del progetto

**Perché:** RAD compila con i jar elencati in `java7-rad/.classpath` (Java EE 6, log4j, ehcache, JUnit), che non sono nel repository.

**Dove:** nel terminale, nella root del repository.

```powershell
PS> mvn -f java7-rad/pom.xml dependency:copy-dependencies "-DoutputDirectory=lib" "-DincludeScope=test"
```

**Leggi i parametri:** `-f` sceglie il POM del modulo senza cambiare directory; `dependency:copy-dependencies` copia le dipendenze; `outputDirectory=lib` è relativo al modulo; `includeScope=test` include anche JUnit e le dipendenze necessarie alla prova locale. È un comando Maven, non un'opzione di Copilot. Funziona anche in bash.

**Cosa dovresti vedere:** l'elenco dei jar copiati in `java7-rad/lib`.

```text
javaee-api-6.0.jar
log4j-1.2.17.jar
ehcache-core-2.6.11.jar
slf4j-api-1.6.6.jar
slf4j-nop-1.6.6.jar
junit-4.13.2.jar
hamcrest-core-1.3.jar
```

### 3. Importa il progetto in RAD (solo Windows)

**Perché:** RAD e Copilot devono lavorare sugli **stessi file** su disco.

**Dove:** in RAD/Eclipse.

1. **File › Import › General › Existing Projects into Workspace**, *Select root directory*: la cartella `java7-rad` del repository. Il progetto si chiama **`hb-feedback-j7`**.
2. **Non** spuntare *Copy projects into workspace*.
3. **Project › Properties › Java Compiler**: *Compiler compliance level* **1.7**.
4. **Window › Preferences › Java › Installed JREs › Execution Environments › JavaSE-1.7**: scegli un JRE 7 se lo hai (per esempio quello di WebSphere), altrimenti il JDK installato.
5. **Window › Preferences › General › Workspace**: spunta **Refresh using native hooks or polling**, così RAD vede subito i file modificati da Copilot.

**Cosa dovresti vedere:** il progetto `hb-feedback-j7` senza errori di compilazione nella vista *Problems*.

> [!NOTE]
> In Codespaces non c'è RAD: usi l'editor e il terminale del codespace. Le configurazioni di RAD (cartella `java7-rad/rad/`) le userai nel Lab J7-5.

### 4. Crea la cartella privata

**Perché:** `AGENTS.md` e i documenti di sviluppo sono note **private** del team: devono stare **fuori** dal repository, così non finiscono mai in un commit.

**Dove:** nel terminale, nella root del repository.

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Path C:\progetti\hb-privato
PS> git -C C:\progetti\hb-privato rev-parse --show-toplevel
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p ~/hb-privato
$ git -C ~/hb-privato rev-parse --show-toplevel
```

**Cosa dovresti vedere:** Git risponde `fatal: not a git repository`: **qui è il risultato desiderato**, conferma che la cartella non appartiene a un repository. Se stampa una root Git, fermati e scegli un'altra cartella. Se la cartella esiste già, controllane il contenuto e riusa i documenti senza sovrascriverli.

Solo per una cartella nuova e vuota, copia il modello:

**Windows (PowerShell)**

```powershell
PS> Copy-Item -Recurse lab-assets/java7/privato/* C:\progetti\hb-privato
```

**Codespaces / Linux / macOS (bash)**

```bash
$ cp -R -i lab-assets/java7/privato/. ~/hb-privato/
```

> [!IMPORTANT]
> Devono esserci `AGENTS.md` e `docs/_TEMPLATE.md`. I comandi di copia non sostituiscono il controllo Git appena fatto. L'helper `scripts/j7/prepara-cartella-privata.ps1` (o `.sh`) resta un'alternativa facoltativa: controlla il percorso e non sovrascrive i file esistenti. Se scegli un altro percorso, usalo in **tutti** i comandi successivi.

> [!WARNING]
> In Codespaces la cartella `~/hb-privato` è fuori da `/workspaces`: sopravvive a stop e riavvio del codespace, ma viene cancellata se ricostruisci il container (*Rebuild Container*) o elimini il codespace. Copia altrove quello che vuoi tenere ([guida Codespaces](../../corso/codespaces.md)).

### 5. Esegui la prima build

**Perché:** controlli che il modulo compili per Java 7 e vedi i due test che falliscono di proposito (i bug del Lab J7-3).

**Dove:** nel terminale.

```powershell
PS> mvn -f java7-rad/pom.xml test
```

**Cosa dovresti vedere:** 18 test, **2 falliti**, `BUILD FAILURE` e un codice di uscita diverso da zero. Confronta i due nomi con quelli sotto: errori di compilazione o dipendenze non sono fallimenti attesi. Non aspettarti un messaggio `Lab J7-0 OK`: era aggiunto dal wrapper, non da Maven.

```text
ConfigurazioneAmbientiTest.ogniAmbienteHaLeChiaviDiLocalEIlLoggerFeedbackDistinta
FeedbackDistintaDAOTest.contaFeedbackUtentePassaIlCodiceUtenteComeParametro
```

**Alternativa:** dopo le correzioni userai `mvn -f java7-rad/pom.xml verify`: oltre ai test arriva alla fase `verify`, alla quale è associato il controllo API di Animal Sniffer. Il solo `test` non arriva a quella fase.

### 6. Guarda quali istruzioni legge Copilot

**Perché:** Copilot legge le istruzioni del repository (`.github/`) solo se parte **dentro** il repository git; l'AGENTS.md privato lo legge solo se glielo indichi con la variabile `COPILOT_CUSTOM_INSTRUCTIONS_DIRS`.

**Dove:** nel terminale, nella root del repository. `copilot instruction list` elenca le istruzioni senza aprire una sessione ([cheatsheet](../../corso/cheatsheet-copilot-cli.md)).

**Windows (PowerShell)**

```powershell
PS> copilot instruction list
PS> $env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = 'C:\progetti\hb-privato'
PS> copilot instruction list
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot instruction list
$ export COPILOT_CUSTOM_INSTRUCTIONS_DIRS="$HOME/hb-privato"
$ copilot instruction list
```

**Cosa dovresti vedere:** senza variabile l'AGENTS.md privato non c'è (se il repository non ha ancora istruzioni, il messaggio è `No instruction sources found.`); con la variabile compare la voce **Nested AGENTS.md**:

```text
Working directory instructions:
  • Nested AGENTS.md
      from nested AGENTS.md
```

> [!NOTE]
> Perché non avviare Copilot dalla cartella "workspace" che contiene tutti i repository, come si fa spesso con RAD? Verificato con Copilot CLI 1.0.95 e `copilot instruction list`: partendo da una cartella **non git** che contiene un `AGENTS.md` e alcuni repository, Copilot carica l'AGENTS.md della cartella, ma **non** le `.github/instructions`, gli hook, gli agenti e le skill dei repository sottostanti. Partendo dalla root del repository con la variabile, li carica tutti.

### 7. Avvia Copilot indicando esplicitamente la cartella privata

**Perché:** la variabile del passo 6 carica le istruzioni; `--add-dir` aggiunge il percorso alle cartelle accessibili. Sono due scopi diversi: autorizzare il percorso non sostituisce la verifica delle istruzioni.

**Dove:** nel terminale, nella root del repository.

**Windows (PowerShell)**

```powershell
PS> copilot --add-dir "$env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS" -n j7-setup
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot --add-dir "$COPILOT_CUSTOM_INSTRUCTIONS_DIRS" -n j7-setup
```

**Cosa dovresti vedere:** la CLI. Alla domanda sulla **fiducia nella cartella** rispondi di sì dopo averne esaminato la configurazione. In Codespaces, se non hai ancora fatto l'accesso, usa `/login` e il codice da inserire su github.com/login/device. Poi controlla:

```text
> /list-dirs
> /instructions
```

**Parametri e alternative:** `--add-dir` concede accesso a una cartella aggiuntiva e ne considera attendibili eventuali agenti e skill; non usarlo su directory non esaminate. `-n` / `--name` assegna un nome per `--resume=j7-setup`. `/add-dir` aggiunge un percorso a sessione aperta, ma per caricare l'AGENTS.md privato imposta la variabile **prima** dell'avvio.

La variabile resta nel terminale corrente, non negli altri: se ne apri uno nuovo, ripeti l'assegnazione del passo 6. Per toglierla dopo il percorso: `Remove-Item Env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS` in PowerShell, `unset COPILOT_CUSTOM_INSTRUCTIONS_DIRS` in bash. Non servono `--allow-all-paths` o `--allow-all`.

### 8. Fai il primo prompt in sola lettura

**Perché:** controlli che Copilot abbia letto l'AGENTS.md privato: deve conoscere stack, ambienti e regole senza aprire i file.

**Dove:** nel prompt di Copilot.

```text
> Senza leggere file e senza modificare niente: su quale versione di Java e quale
  application server gira il modulo java7-rad? Quali sono le cartelle ambiente
  di configurazione e dove devo scrivere i documenti di sviluppo?
```

**Cosa dovresti vedere:** Java 7 e WebSphere 8.5.5, le sei cartelle `local`, `svil`, `svil-b`, `coll`, `coll-b`, `prod`, e la cartella `docs/` **della cartella privata** (non del repository). Poi scrivi `/exit` per uscire.

## Verifica finale

- [ ] `mvn -f java7-rad/pom.xml test` riporta 18 test e solo i 2 fallimenti previsti.
- [ ] La cartella privata contiene `AGENTS.md` e `docs/_TEMPLATE.md` ed è fuori da qualsiasi repository Git.
- [ ] Windows: il progetto `hb-feedback-j7` è in RAD senza errori di compilazione.
- [ ] `copilot instruction list` con la variabile mostra **Nested AGENTS.md**.
- [ ] Copilot risponde citando Java 7 e i sei ambienti.
- [ ] Sai spiegare la differenza tra variabile delle istruzioni, `--add-dir` e `-n`.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `Source option 7 is no longer supported` oppure `JDK 21 trovato` | JDK 20 o successivo | installa un JDK 8, 11 o 17 e imposta `JAVA_HOME` |
| In RAD: *Project 'hb-feedback-j7' is missing required library: 'lib/...jar'* | jar non scaricati | passo 2, poi tasto destro sul progetto › **Refresh** |
| In RAD: *Unbound classpath container JRE System Library [JavaSE-1.7]* | nessun JRE associato a JavaSE-1.7 | **Window › Preferences › Java › Installed JREs › Execution Environments** → JavaSE-1.7 → scegli un JDK installato |
| Cartella privata assente o vuota | passo 4 incompleto o percorso diverso | controlla cartella e modello prima di avviare Copilot |
| Copilot non nomina i sei ambienti | variabile non impostata nel terminale di avvio | `/exit`, ripeti i passi 6-7 e controlla `copilot instruction list` |

## Se sei rimasto indietro

Questo lab non modifica i sorgenti del repository: ripeti i passi 2, 4, 6 e 7. Se la cartella privata contiene già documenti, non cancellarli e non ricopiare il modello sopra di essi: confronta i soli file mancanti con il modello.

## Per approfondire

- [Installare GitHub Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli)
- [Istruzioni personalizzate per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions)
- [Microsoft Build of OpenJDK: installazione](https://learn.microsoft.com/en-us/java/openjdk/install)
- [GitHub Codespaces: panoramica](https://docs.github.com/en/codespaces/overview)

## Extra per chi finisce prima

In RAD aggiungi ai preferiti i tre strumenti Copilot: **Run › External Tools › Organize Favorites… › Add**. Li userai nel Lab J7-5.
