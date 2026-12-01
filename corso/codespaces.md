# Lavorare in GitHub Codespaces

Questa guida serve a chi fa il workshop **senza installare nulla** sul proprio PC: tutto gira in un ambiente di sviluppo nel cloud, aperto nel browser. Comandi e scorciatoie di Copilot: [cheatsheet](cheatsheet-copilot-cli.md).

## Che cos'è

Un **codespace** è un ambiente di sviluppo che GitHub crea per te su una macchina virtuale nel cloud: dentro c'è una copia del repository (in `/workspaces/NOME-REPOSITORY`), un terminale Linux con bash e l'editor VS Code nel browser. Gli strumenti presenti nel codespace li decide il **dev container** del repository, cioè la configurazione in `.devcontainer/devcontainer.json`. Il codespace consuma ore di calcolo mentre è acceso e spazio disco finché esiste: per questo va fermato quando non lo usi ed eliminato a fine corso.

## Quando sceglierlo per il workshop

| Scegli Codespaces se… | Resta su Windows se… |
|---|---|
| non puoi installare JDK, Maven, Node o Copilot CLI sul tuo PC | hai già l'ambiente pronto (Lab 0 / J7-0 / R-0 superati) |
| il proxy aziendale blocca Maven Central o il registry npm dal tuo PC | vuoi usare IBM RAD per il percorso B (in Codespaces RAD non c'è) |
| vuoi partire in pochi minuti con un ambiente identico per tutti | la tua organizzazione non consente Codespaces |

Il dev container del repository prepara tutto (percorsi A e B; per il percorso C vedi sotto):

| Componente | Da dove arriva |
|---|---|
| JDK 17 | immagine `mcr.microsoft.com/devcontainers/java:17` |
| Maven | feature `ghcr.io/devcontainers/features/java:1` con `version: none` (usa il JDK dell'immagine) e `installMaven: true` |
| GitHub Copilot CLI | feature `ghcr.io/devcontainers/features/copilot-cli:1` |
| GitHub CLI (`gh`) | feature `ghcr.io/devcontainers/features/github-cli:1` |
| Python | feature `ghcr.io/devcontainers/features/python:1` (serve solo per generare il sito del corso in locale) |
| Node.js 22 (solo configurazione predefinita) | feature `ghcr.io/devcontainers/features/node:1` |
| Dipendenze del percorso | `postCreateCommand`: `bash scripts/codespaces/post-create.sh a` (o `b`, `c`; senza argomento tutti), eseguito una volta alla creazione: Maven scarica le dipendenze, nel percorso C `npm ci` installa quelle di `react-web` |
| Macchina consigliata | 2 core (minimo del dev container); 4 core se paga l'organizzazione |

Ci sono quattro configurazioni. Quella del percorso C usa l'immagine `mcr.microsoft.com/devcontainers/typescript-node:22` (Node 22 e npm, senza JDK né Maven) e inoltra la porta 5173 di `npm run dev`:

| Configurazione | Nome in GitHub | Prepara | File aperto all'avvio |
|---|---|---|---|
| `.devcontainer/percorso-a/devcontainer.json` | Percorso A · Java 8 dal terminale | progetto nella root (Java 8) | `labs/00-setup.md` |
| `.devcontainer/percorso-b/devcontainer.json` | Percorso B · Java 7 legacy (Feedback distinta) | modulo `java7-rad` (release 7) | `labs/java7-rad/00-ambiente-rad.md` |
| `.devcontainer/percorso-c/devcontainer.json` | Percorso C · React dal terminale (Banca Demo Web) | progetto `react-web` (`npm ci`) | `labs/react/00-setup.md` |
| `.devcontainer/devcontainer.json` (predefinita) | Workshop GitHub Copilot CLI (Java e React) | tutti e tre i percorsi | `labs/README.md` |

> [!NOTE]
> Il JDK 17 va bene anche per il percorso B: il modulo `java7-rad` viene compilato a livello Java 7 (opzione `release 7` di Maven). Dal JDK 20 in poi non sarebbe più possibile.

## Prerequisiti

- [ ] Un account GitHub con accesso al repository del workshop (il trainer ti dice quale).
- [ ] Sai **chi paga** il codespace. Sul repository pubblico del workshop, o sul tuo repository creato dal template, paga il tuo account personale: GitHub Free include ogni mese 120 ore di calcolo (con la macchina a 2 core il moltiplicatore è 2, quindi 60 ore) e 15 GB-mese di spazio ([GitHub Codespaces billing](https://docs.github.com/en/billing/concepts/product-billing/github-codespaces)). Sul repository di un'organizzazione può pagare l'organizzazione, se lo consente (budget diverso da zero).
- [ ] Una licenza GitHub Copilot e, se Copilot ti arriva dall'organizzazione, la policy **Copilot CLI** abilitata nelle impostazioni dell'organizzazione.
- [ ] Un browser aggiornato. Non serve altro.

> [!IMPORTANT]
> Quando crei il codespace, in fondo alla finestra GitHub mostra **chi pagherà**. Se compare il tuo account personale e non è quello che ti aspetti, fermati e chiedi al trainer: per i repository dell'organizzazione è l'organizzazione che sceglie se pagare.

## Passi

### 1. Apri il repository su GitHub

**Perché:** il codespace si crea a partire da un repository e da un branch.
**Dove:** nel browser.

Apri l'indirizzo del repository del workshop (o del tuo repository creato dal template) e controlla che il menu dei branch indichi `main`.

**Cosa dovresti vedere:** la pagina del repository con il pulsante verde **Code**.

### 2. Crea il codespace

**Perché:** GitHub prepara la macchina e il dev container del tuo percorso con tutti gli strumenti.
**Dove:** nel browser.

Il modo più rapido è il pulsante del tuo percorso (sul repository pubblico del workshop):

| Percorso A · Java 8 dal terminale | Percorso B · Java 7 legacy | Percorso C · React dal terminale |
|---|---|---|
| [![Open in GitHub Codespaces · percorso A](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-a%2Fdevcontainer.json) | [![Open in GitHub Codespaces · percorso B](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-b%2Fdevcontainer.json) | [![Open in GitHub Codespaces · percorso C](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-c%2Fdevcontainer.json) |

Nella pagina che si apre controlla branch `main`, configurazione e tipo di macchina, poi **Create codespace**. Se hai già un codespace con la stessa configurazione, GitHub ti propone di riprenderlo.

Su un altro repository (il tuo creato dal template o la copia dell'organizzazione): **Code** → scheda **Codespaces** → tre puntini in alto → **New with options** → in **Dev container configuration** scegli **Percorso A · Java 8 dal terminale** o **Percorso B · Java 7 legacy (Feedback distinta)** o **Percorso C · React dal terminale (Banca Demo Web)** → tipo di macchina **2-core** (o **4-core** se paga l'organizzazione) → **Create codespace**. Con **Create codespace on main** ottieni la configurazione predefinita, che prepara tutti e tre i percorsi.

**Cosa dovresti vedere:** una nuova scheda del browser che mostra l'avanzamento della creazione e poi VS Code nel browser con i file del repository a sinistra.

> [!TIP]
> Se il tipo di macchina 4-core non compare, la tua organizzazione può averlo limitato: va bene la macchina a 2 core, la prima build sarà solo più lenta.

### 3. Attendi la fine del comando post-creazione

**Perché:** lo script `scripts/codespaces/post-create.sh` scarica in anticipo le dipendenze Maven (o npm, nel percorso C) del tuo percorso, così i lab partono subito.
**Dove:** nel terminale che VS Code apre da solo durante la creazione.

Non chiudere il terminale e attendi qualche minuto.

**Cosa dovresti vedere:** alla fine, un riepilogo simile a questo:

```text
Copilot CLI installata: ...
Pronto. Apri labs/00-setup.md e parti dal Lab 0 (percorso A).
```

Nel percorso B l'ultima riga indica `labs/java7-rad/00-ambiente-rad.md` e il Lab J7-0, nel percorso C `labs/react/00-setup.md` e il Lab R-0; con la configurazione predefinita indica `labs/README.md`.

Se invece leggi "Preparazione parziale", la rete non era disponibile: rilancia lo script come indicato nella tabella [Se qualcosa va storto](#se-qualcosa-va-storto).

### 4. Apri un nuovo terminale

**Perché:** lavorerai sempre da un terminale bash nella root del repository.
**Dove:** in VS Code nel browser.

Menu **Terminal** → **New Terminal** (oppure `` Ctrl+Shift+` ``).

**Cosa dovresti vedere:** un prompt che termina con il nome del repository, per esempio `/workspaces/copilot-cli-lab-java`.

### 5. Controlla Maven e Copilot CLI

**Perché:** verifichi che il dev container abbia installato gli strumenti giusti.
**Dove:** nel terminale.

```bash
$ mvn -v
$ copilot version
```

**Cosa dovresti vedere:** `mvn -v` stampa la versione di Maven e, nelle righe successive, `Java version: 17...`; `copilot version` stampa la versione della CLI (il corso è verificato con la 1.0.95: se la tua è più recente va bene).

### 6. Avvia Copilot e fai l'accesso con il device code

**Perché:** in Codespaces il browser non può raggiungere il terminale, quindi la CLI usa il flusso **device code**: ti mostra un codice da inserire su GitHub.
**Dove:** nel terminale, poi nel prompt di Copilot.

```bash
$ copilot
```

Alla domanda sulla fiducia nella cartella rispondi che la consideri attendibile (serve per caricare istruzioni, hook, agenti e skill del repository). Poi, se non hai ancora fatto l'accesso:

```text
> /login
```

Apri l'indirizzo che la CLI mostra (su GitHub.com è `https://github.com/login/device`), incolla il codice e autorizza. Infine controlla l'account:

```text
> /user
```

**Cosa dovresti vedere:** `/user` mostra il tuo account. Esci con `/exit` per il passo successivo.

> [!IMPORTANT]
> Se la tua azienda usa **GHE.com** (data residency), esci dalla CLI e fai l'accesso indicando l'host: `copilot login --host https://SUBDOMAIN.ghe.com`. Segui l'indirizzo che la CLI ti mostra.

### 7. Fai la prima build del percorso A

**Perché:** verifichi che Maven compili e che i test partano.
**Dove:** nel terminale, nella root del repository.

```bash
$ mvn test
```

**Cosa dovresti vedere:** `BUILD FAILURE` con **solo i 5 test falliti** elencati nel [Lab 0](../labs/00-setup.md): sono i bug BUG-101, BUG-102 e BUG-103, non errori di compilazione. È voluto: li correggerai nel Lab 3. Poi prosegui dal passo dell'avvio di Copilot.

### 8. Fai la prima build del percorso B

**Perché:** se segui il percorso B verifichi che il modulo Java 7 compili con il JDK 17 del codespace.
**Dove:** nel terminale, nella root del repository.

```bash
$ mvn -f java7-rad/pom.xml test
```

**Cosa dovresti vedere:** la build del modulo `java7-rad` e i test che falliscono per i bug voluti BUG-J7-01 e BUG-J7-02 (li correggerai nel Lab J7-3). Poi prosegui con il [Lab J7-0](../labs/java7-rad/00-ambiente-rad.md), seguendo le istruzioni per Codespaces.

### 9. Fai la prima prova del percorso C

**Perché:** se segui il percorso C verifichi che le dipendenze npm siano installate e che i test partano.
**Dove:** nel terminale, nella root del repository.

```bash
$ npm --prefix react-web test
```

**Cosa dovresti vedere:** 51 test, di cui **3 falliti** (i bug BUG-R-01..03, li correggerai nel Lab R-3), 32 superati e 16 saltati. Con `npm --prefix react-web run dev` l'app parte sulla porta 5173: VS Code mostra la notifica della porta inoltrata, apri **Open in Browser**. Poi prosegui con il [Lab R-0](../labs/react/00-setup.md).

## Fermare, riprendere ed eliminare il codespace

Un codespace acceso consuma ore di calcolo; uno fermo consuma solo spazio disco; uno eliminato non costa più nulla.

| Voglio… | Come | Da sapere |
|---|---|---|
| fermarlo (pausa pranzo, fine giornata) | [github.com/codespaces](https://github.com/codespaces) → `...` accanto al codespace → **Stop codespace**; oppure in VS Code `Ctrl+Shift+P` → **Codespaces: Stop Codespace** | chiudere la scheda del browser **non** lo ferma; se non lo fermi si spegne da solo dopo 30 minuti di inattività (valore predefinito) |
| riprenderlo | [github.com/codespaces](https://github.com/codespaces) → fai clic sul nome del codespace | i file salvati ci sono ancora; un codespace dura al massimo 12 ore di seguito, poi va riavviato |
| eliminarlo (fine corso) | [github.com/codespaces](https://github.com/codespaces) → `...` → **Delete** | prima fai commit e push di ciò che vuoi tenere: con il codespace si perde tutto. Se non lo elimini, un codespace fermo viene cancellato dopo 30 giorni (valore predefinito) |
| farlo da terminale | `gh codespace stop`, `gh codespace delete` (dal tuo PC, con GitHub CLI) | |

> [!WARNING]
> Nel percorso B la cartella privata `~/hb-privato` sta **fuori** da `/workspaces` e fuori dal repository: se ricostruisci il container ("Rebuild Container") le modifiche fuori da `/workspaces` vengono cancellate, e con l'eliminazione del codespace sparisce tutto. Se ti serve, copiala altrove prima.

## Differenze rispetto a Windows

| Aspetto | Windows (aula) | Codespaces |
|---|---|---|
| shell | PowerShell 7, prefisso `PS> ` | bash, prefisso `$ ` |
| comandi principali | `copilot`, Maven e npm | stessi comandi; cambiano assegnazione delle variabili e comandi di shell |
| helper facoltativi del trainer | `./scripts/NOME.ps1 ARG` | `./scripts/NOME.sh ARG` (stessi argomenti) |
| JDK | quello che hai installato (percorso B: 8, 11 o 17) | 17, già pronto |
| accesso a Copilot | `copilot login` apre il browser | `/login` con device code |
| percorso A | identico | identico |
| percorso B | IBM RAD 9.6 per leggere, eseguire e fare debug; Copilot nel terminale | **niente RAD**: lavori da terminale e usi VS Code nel browser come editor; i passi su RAD (import del progetto, strumenti esterni, debug) si leggono ma non si eseguono |
| percorso C | `npm run dev` su http://localhost:5173 | stesso comando; la porta 5173 è inoltrata e si apre con **Open in Browser** dalla scheda **Ports** |
| cartella privata (percorso B) | `C:\progetti\hb-privato` | `~/hb-privato` |
| file modificati da Copilot | RAD li ricarica con `F5` | VS Code li mostra subito |

## Codespaces su GHE.com

Con GitHub Enterprise Cloud con data residency (GHE.com) Codespaces è disponibile in tutte le regioni di data residency. Per aprire un codespace dal **VS Code desktop** (non dal browser) con un'enterprise su GHE.com servono due impostazioni di VS Code: `Github-enterprise: Uri` (l'indirizzo della tua enterprise, per esempio `https://SUBDOMAIN.ghe.com`) e `Github > Codespaces: Auth Provider`. Fonte: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

Su GHE.com tutti gli account sono *managed user accounts* (EMU) e Codespaces non è disponibile per i repository di proprietà di un account EMU. Gli account EMU non possono nemmeno creare codespace su repository esterni alla propria organizzazione, quindi **non sul repository pubblico** del workshop ([Abilities and restrictions of managed user accounts](https://docs.github.com/en/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/abilities-and-restrictions-of-managed-user-accounts)): usa la copia interna che il trainer ha importato nell'organizzazione, non una copia nel tuo spazio personale ([GitHub Codespaces billing](https://docs.github.com/en/billing/concepts/product-billing/github-codespaces)). Dentro il codespace, l'accesso a Copilot si fa con `copilot login --host https://SUBDOMAIN.ghe.com`.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| nella scheda **Codespaces** non c'è il pulsante per creare, o compare un errore di permessi | l'organizzazione non ha abilitato Codespaces per te, o non hai accesso in scrittura (o fork consentito) al repository | chiedi al trainer o all'amministratore dell'organizzazione |
| la creazione si blocca per limite di spesa | budget di Codespaces esaurito o pari a zero | l'amministratore deve impostare un budget diverso da zero; nel frattempo usa l'ambiente Windows |
| il codespace parte in "recovery mode" | errore nella configurazione del dev container | fai clic su **View creation log** nel messaggio di errore, avvisa il trainer, poi `Ctrl+Shift+P` → **Codespaces: Rebuild Container** |
| "Preparazione parziale" alla fine della creazione, o Maven non scarica | rete lenta o momentaneamente assente durante la creazione | `bash scripts/codespaces/post-create.sh a` (o `b`, `c`; senza argomento prepara tutti i percorsi) |
| `copilot: command not found` | feature non installata (creazione non completata) | controlla il log di creazione; ricrea il codespace |
| `/login` fallisce o parla di policy | nessuna licenza Copilot o policy Copilot CLI disattivata nell'organizzazione | chiedi all'amministratore di assegnare la licenza o abilitare la policy |
| la pagina del device code accetta il codice ma `/user` mostra l'account sbagliato | eri collegato a un altro account nel browser | `/logout`, esci dal browser con quell'account, ripeti `/login` |
| `Permission denied` lanciando `./scripts/...sh` | permesso di esecuzione mancante | `bash ./scripts/verifica-lab.sh 0` (stesso per gli altri script) |
| il codespace si è fermato da solo | 30 minuti di inattività o 12 ore di vita | riaprilo da [github.com/codespaces](https://github.com/codespaces) |
| `verifica-lab-j7.sh` dice che il JDK non compila per Java 7 | stai usando un JDK 20 o successivo (non è quello del dev container) | `mvn -v` deve indicare Java 17; ricrea il codespace dal branch `main` |

## Disponibilità

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| GitHub Codespaces | ✓ | ✓ in tutte le regioni di data residency | [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |
| Codespaces da VS Code desktop | ✓ | ✓ con le impostazioni `Github-enterprise: Uri` e `Github > Codespaces: Auth Provider` | [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |
| Codespace di un account personale sul repository pubblico del workshop | ✓ pagato dall'account personale (quota gratuita mensile) | ✗ gli account EMU creano codespace solo su repository della propria organizzazione ([Abilities and restrictions of managed user accounts](https://docs.github.com/en/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/abilities-and-restrictions-of-managed-user-accounts)) | [Codespaces billing](https://docs.github.com/en/billing/concepts/product-billing/github-codespaces) |
| Codespaces su repository di proprietà di un account EMU | ✗ | ✗ (su GHE.com tutti gli account sono EMU) | [Codespaces billing](https://docs.github.com/en/billing/concepts/product-billing/github-codespaces) · [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |
| Copilot CLI dentro il codespace | ✓ | ✓ (funzioni GA di Copilot) | [Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency) |
| Accesso alla CLI con device code | ✓ predefinito in Codespaces | non documentato | [Command reference · login](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Feature del dev container da `ghcr.io` | ✓ | non documentato | [Introduction to dev containers](https://docs.github.com/en/codespaces/setting-up-your-project-for-codespaces/adding-a-dev-container-configuration/introduction-to-dev-containers) |

Dettagli e fonti per tutte le funzioni del corso: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md).

## Per approfondire

- [Panoramica di GitHub Codespaces](https://docs.github.com/en/codespaces/overview) · [Quickstart](https://docs.github.com/en/codespaces/quickstart)
- [Creare un codespace per un repository](https://docs.github.com/en/codespaces/developing-in-a-codespace/creating-a-codespace-for-a-repository) · [Fermare e riavviare](https://docs.github.com/en/codespaces/developing-in-a-codespace/stopping-and-starting-a-codespace) · [Eliminare](https://docs.github.com/en/codespaces/developing-in-a-codespace/deleting-a-codespace) · [Ciclo di vita (timeout, 12 ore, rebuild)](https://docs.github.com/en/codespaces/about-codespaces/understanding-the-codespace-lifecycle)
- Per le organizzazioni: [Abilitare Codespaces](https://docs.github.com/en/codespaces/managing-codespaces-for-your-organization/enabling-or-disabling-github-codespaces-for-your-organization) · [Chi possiede e paga i codespace](https://docs.github.com/en/codespaces/managing-codespaces-for-your-organization/choosing-who-owns-and-pays-for-codespaces-in-your-organization) · [Costi di Codespaces](https://docs.github.com/en/billing/concepts/product-billing/github-codespaces)
- [Introduzione ai dev container](https://docs.github.com/en/codespaces/setting-up-your-project-for-codespaces/adding-a-dev-container-configuration/introduction-to-dev-containers) · [Codespaces in VS Code desktop](https://docs.github.com/en/codespaces/developing-in-a-codespace/using-github-codespaces-in-visual-studio-code)
