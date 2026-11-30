# Lab J7-0 · Ambiente: RAD, Copilot CLI e cartella privata

**Modulo del deck:** 1 · Fondamenti e setup · **Durata:** 15' · **Livello:** principiante

## Cosa imparerai

- Aprire il progetto Java 7 `hb-feedback-j7` in RAD (o lavorare da Codespaces) e compilarlo a livello Java 7.
- Creare la **cartella privata** con `AGENTS.md` e `docs/`, fuori dal repository.
- Avviare Copilot CLI dalla root del repository con lo script `avvia-copilot-j7`, che carica anche l'AGENTS.md privato.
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
```

**Codespaces / Linux / macOS (bash)**

```bash
$ java -version
$ mvn -v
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

**Windows (PowerShell)**

```powershell
PS> ./scripts/j7/scarica-librerie.ps1
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/j7/scarica-librerie.sh
```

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
PS> ./scripts/j7/prepara-cartella-privata.ps1
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/j7/prepara-cartella-privata.sh
```

**Cosa dovresti vedere:** la cartella creata dal modello `lab-assets/java7/privato` (Windows `C:\progetti\hb-privato`, Codespaces `~/hb-privato`).

```text
Creato: /home/codespace/hb-privato/AGENTS.md
Creato: /home/codespace/hb-privato/docs/_TEMPLATE.md

Cartella privata pronta: /home/codespace/hb-privato
```

> [!IMPORTANT]
> Lo script rifiuta una cartella che sta dentro un repository git. Se vuoi un'altra cartella, passala come argomento e imposta la variabile `HB_PRIVATO` (Windows: `$env:HB_PRIVATO = 'D:\hb-privato'`; bash: `export HB_PRIVATO=~/altra-cartella`).

> [!WARNING]
> In Codespaces la cartella `~/hb-privato` è fuori da `/workspaces`: sopravvive a stop e riavvio del codespace, ma viene cancellata se ricostruisci il container (*Rebuild Container*) o elimini il codespace. Copia altrove quello che vuoi tenere ([guida Codespaces](../../corso/codespaces.md)).

### 5. Esegui la prima build

**Perché:** controlli che il modulo compili per Java 7 e vedi i due test che falliscono di proposito (i bug del Lab J7-3).

**Dove:** nel terminale.

**Windows (PowerShell)**

```powershell
PS> ./scripts/verifica-lab-j7.ps1 0
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/verifica-lab-j7.sh 0
```

**Cosa dovresti vedere:** prima l'errore di Maven sui test falliti (normale), poi il riepilogo.

```text
Test eseguiti: 18, falliti: 2, saltati: 0
Test falliti:
  - it.workshop.hb.config.ConfigurazioneAmbientiTest.ogniAmbienteHaLeChiaviDiLocalEIlLoggerFeedbackDistinta
  - it.workshop.hb.feedback.dao.FeedbackDistintaDAOTest.contaFeedbackUtentePassaIlCodiceUtenteComeParametro
Cartella privata: /home/codespace/hb-privato (AGENTS.md e docs/ presenti)

Lab J7-0 OK: i 2 test falliti sono quelli di BUG-J7-01 e BUG-J7-02 (Lab J7-3).
```

### 6. Guarda quali istruzioni legge Copilot

**Perché:** Copilot legge le istruzioni del repository (`.github/`) solo se parte **dentro** il repository git; l'AGENTS.md privato lo legge solo se glielo indichi con la variabile `COPILOT_CUSTOM_INSTRUCTIONS_DIRS`.

**Dove:** nel terminale, nella root del repository. `copilot instruction list` elenca le istruzioni senza aprire una sessione ([cheatsheet](../../corso/cheatsheet-copilot-cli.md)).

**Windows (PowerShell)**

```powershell
PS> copilot instruction list
PS> $env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = 'C:\progetti\hb-privato'; copilot instruction list; Remove-Item Env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot instruction list
$ COPILOT_CUSTOM_INSTRUCTIONS_DIRS=~/hb-privato copilot instruction list
```

**Cosa dovresti vedere:** senza variabile l'AGENTS.md privato non c'è (se il repository non ha ancora istruzioni, il messaggio è `No instruction sources found.`); con la variabile compare la voce **Nested AGENTS.md**:

```text
Working directory instructions:
  • Nested AGENTS.md
      from nested AGENTS.md
```

> [!NOTE]
> Perché non avviare Copilot dalla cartella "workspace" che contiene tutti i repository, come si fa spesso con RAD? Verificato con Copilot CLI 1.0.95 e `copilot instruction list`: partendo da una cartella **non git** che contiene un `AGENTS.md` e alcuni repository, Copilot carica l'AGENTS.md della cartella, ma **non** le `.github/instructions`, gli hook, gli agenti e le skill dei repository sottostanti. Partendo dalla root del repository con la variabile, li carica tutti.

### 7. Avvia Copilot con lo script del percorso B

**Perché:** lo script imposta la variabile, aggiunge la cartella privata con `--add-dir` (così Copilot può scrivere i documenti in `docs/`) e parte dalla root del repository.

**Dove:** nel terminale, nella root del repository.

**Windows (PowerShell)**

```powershell
PS> ./scripts/j7/avvia-copilot-j7.ps1
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/j7/avvia-copilot-j7.sh
```

**Cosa dovresti vedere:** le due righe dello script, poi la CLI. Alla domanda sulla **fiducia nella cartella** rispondi di sì: serve per caricare istruzioni, hook, agenti e skill del repository. In Codespaces, se non hai ancora fatto l'accesso, la CLI mostra un codice da inserire su github.com/login/device.

```text
Copilot CLI nella root del repository: /workspaces/copilot-cli-lab-java
Cartella privata (AGENTS.md e docs/): /home/codespace/hb-privato
```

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

- [ ] `verifica-lab-j7 0` riporta 18 test, 2 falliti, e trova la cartella privata.
- [ ] Windows: il progetto `hb-feedback-j7` è in RAD senza errori di compilazione.
- [ ] `copilot instruction list` con la variabile mostra **Nested AGENTS.md**.
- [ ] Copilot, avviato con `avvia-copilot-j7`, risponde citando Java 7 e i sei ambienti.

**Windows (PowerShell)**

```powershell
PS> ./scripts/verifica-lab-j7.ps1 0
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/verifica-lab-j7.sh 0
```

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `Source option 7 is no longer supported` oppure `JDK 21 trovato` | JDK 20 o successivo | installa un JDK 8, 11 o 17 e imposta `JAVA_HOME` |
| In RAD: *Project 'hb-feedback-j7' is missing required library: 'lib/...jar'* | jar non scaricati | passo 2, poi tasto destro sul progetto › **Refresh** |
| In RAD: *Unbound classpath container JRE System Library [JavaSE-1.7]* | nessun JRE associato a JavaSE-1.7 | **Window › Preferences › Java › Installed JREs › Execution Environments** → JavaSE-1.7 → scegli un JDK installato |
| `Cartella privata non trovata` | passo 4 non eseguito o cartella diversa | esegui `prepara-cartella-privata`; se usi un'altra cartella imposta `HB_PRIVATO` |
| Lo script `.ps1` non parte: *running scripts is disabled* | criterio di esecuzione di PowerShell | `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`, oppure `pwsh -ExecutionPolicy Bypass -File ./scripts/...` |
| `Permission denied` su `./scripts/...sh` in Codespaces | file senza permesso di esecuzione | `chmod +x scripts/*.sh scripts/j7/*.sh tools/hooks/*.sh` |
| Copilot non nomina i sei ambienti | CLI avviata con `copilot` e non con lo script | esci con `/exit` e rilancia `avvia-copilot-j7` |

## Se sei rimasto indietro

Questo lab non modifica il repository: ripeti i passi 2, 4 e 7. Se la cartella privata è rovinata, cancellala e rilancia `prepara-cartella-privata` (non sovrascrive mai file esistenti).

## Per approfondire

- [Installare GitHub Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli)
- [Istruzioni personalizzate per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions)
- [Microsoft Build of OpenJDK: installazione](https://learn.microsoft.com/en-us/java/openjdk/install)
- [GitHub Codespaces: panoramica](https://docs.github.com/en/codespaces/overview)

## Extra per chi finisce prima

In RAD aggiungi ai preferiti i tre strumenti Copilot: **Run › External Tools › Organize Favorites… › Add**. Li userai nel Lab J7-5.
