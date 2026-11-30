# Lab 0 · Setup e primo avvio

**Modulo del deck:** 1 · Fondamenti e setup (slide "Prerequisiti per i laboratori", "Setup di GitHub Copilot CLI in 4 passi") · **Durata:** 10' · **Livello:** principiante

## Cosa imparerai

- Scegliere dove lavorare: Windows con PowerShell oppure GitHub Codespaces.
- Controllare i prerequisiti ed eseguire la prima build del progetto, con 5 test che falliscono di proposito.
- Avviare Copilot CLI, considerare attendibile la cartella e fare l'accesso con il tuo account.
- Scrivere il primo prompt in sola lettura e controllare cosa ha caricato Copilot.

## Prima di iniziare

- [ ] Hai una licenza GitHub Copilot e la tua organizzazione ha attivato la policy **Copilot CLI**.
- [ ] Hai ricevuto dal trainer l'indirizzo del repository (o del template) del workshop.
- [ ] Hai letto la sezione "Prima volta con Copilot? Parti da qui" della [guida ai laboratori](README.md).

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| Accesso alla CLI | ✓ `copilot login` | ✓ `copilot login --host https://SUBDOMAIN.ghe.com` |
| Accesso con Microsoft Entra | ✓ solo Windows e macOS | non documentato |
| GitHub Codespaces | ✓ (repository di organizzazione) | ✓ (repository di organizzazione) |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md). Codespaces su GHE.com: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

## Passi

### 1. Scegli dove lavorare

**Perché:** tutti i lab funzionano in due ambienti; decidi ora quale usare per tutta la giornata.

**Dove:** nel browser o sul tuo PC.

- **Opzione A · Windows locale.** Usi PowerShell 7 sul tuo PC. Ti servono Git, JDK 8 o successivo con `JAVA_HOME`, Maven 3 e Copilot CLI. Apri PowerShell e prosegui dal passo 2.
- **Opzione B · GitHub Codespaces.** Lavori in un computer Linux nel cloud, dal browser. Fai clic su [![Open in GitHub Codespaces · percorso A](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-a%2Fdevcontainer.json) (oppure, nella copia della tua organizzazione, **Code › Codespaces › … › New with options** e configurazione **Percorso A**). Il dev container installa già JDK 17, Maven e Copilot CLI e scarica le dipendenze Maven. Segui la [guida a Codespaces](../corso/codespaces.md), poi apri il terminale (bash) in basso.

> [!NOTE]
> In Codespaces il JDK è il 17, ma il progetto viene compilato per Java 8: i risultati attesi sono gli stessi di Windows.

**Cosa dovresti vedere:** un terminale aperto. In Codespaces il terminale è già nella cartella del repository (`/workspaces/...`).

### 2. Prendi il repository

**Perché:** ti serve una copia tua del progetto su cui lavorare.

**Dove:** nel terminale. Solo Windows: in Codespaces il repository è già presente, passa al passo 3.

- **Con un'organizzazione GitHub per la formazione** (consigliato): crea il tuo repository dal template indicato dal trainer e clonalo. Avrai issue e pull request per i lab 1 e 6.
- **Senza account GitHub**: clona l'indirizzo fornito dal trainer oppure estrai lo zip.

```powershell
PS> git clone URL-DEL-TUO-REPOSITORY
PS> cd copilot-cli-lab-java
```

**Cosa dovresti vedere:** la cartella `copilot-cli-lab-java` con dentro `pom.xml`, `src/`, `labs/` e `scripts/`. Il nome della cartella può cambiare se il tuo repository ha un altro nome.

### 3. Verifica i prerequisiti

**Perché:** riconosci gli strumenti che userai e impari a consultare l'aiuto della CLI installata.

**Dove:** nel terminale, nella root del repository.

```powershell
PS> git --version
PS> java -version
PS> javac -version
PS> mvn -v
PS> copilot --version
PS> copilot --help
```

**Cosa dovresti vedere:** le versioni dei cinque strumenti e l'elenco di comandi e opzioni di Copilot. Un comando non trovato indica cosa manca nel `PATH`. I comandi sono identici anche in Codespaces.

**Parametri e alternative:** `--version` mostra la versione senza aprire una sessione; `--help` elenca le opzioni di avvio. Per l'aiuto su un sottocomando usa `copilot login --help`; per gli slash command usa `copilot help commands` dal terminale oppure `/help` nella sessione. Non sono prompt da inviare al modello e non richiedono una risposta generata.

> [!TIP]
> Mancano strumenti su Windows? [Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli) (`winget install GitHub.Copilot`), [Microsoft Build of OpenJDK](https://learn.microsoft.com/en-us/java/openjdk/install), [PowerShell 7](https://learn.microsoft.com/en-us/powershell/scripting/install/installing-powershell-on-windows). Dopo l'installazione chiudi e riapri il terminale.

### 4. Crea le issue del workshop (facoltativo)

**Perché:** con una issue su GitHub potrai citarla in Copilot con `#numero` nel Lab 1. Puoi anche saltare questo passo e usare `@file`.

**Dove:** nel terminale. Serve il tuo repository su GitHub e la GitHub CLI (`gh`) autenticata. Non creare duplicati se il trainer ha già preparato le issue.

```powershell
PS> gh issue create --title "BUG-103: IBAN formattato" --body-file docs/issues/BUG-103-iban-formattato.md
```

**Cosa dovresti vedere:** l'URL della issue creata: annota il **numero effettivo**, non presumere che sia #3. `--title` imposta il titolo, `--body-file` prende il testo dal Markdown. Questo è un comando di **GitHub CLI**, non di Copilot CLI. Per creare tutte le issue nell'ordine convenzionale, il trainer può usare gli helper `scripts/crea-issue.ps1` o `.sh`.

### 5. Esegui la prima build

**Perché:** controlli che Maven compili il progetto e conosci lo stato di partenza dei test.

**Dove:** nel terminale.

```powershell
PS> mvn test
```

**Cosa dovresti vedere:** il riepilogo di Maven con **5 test falliti** e `BUILD FAILURE`, quindi un codice di uscita diverso da zero. È voluto solo in questa baseline: confronta i nomi con l'elenco sotto, non ignorare errori di compilazione o dipendenze. Sono i bug che correggerai nel Lab 3.

**Parametri e alternative:** `test` compila ed esegue i test; `mvn -q test` riduce i messaggi, ma all'inizio conviene vedere il riepilogo completo. Dal prossimo lab chiederai anche a Copilot di eseguire Maven: così potrà leggerne l'output.

```text
CalcolatoreCommissioniTest.ordinarioGiovaniGratuitoEsattamenteAllaSoglia
CalcolatoreCommissioniTest.istantaneoArrotondaAlCentesimo
CalcolatoreCommissioniTest.istantaneoArrotondaMetaCentesimoPerEccesso
IbanValidatorTest.accettaIbanConSpaziEMinuscole
BonificoServiceTest.accettaIbanOrdinanteFormattato
```

> [!NOTE]
> La prima volta su Windows Maven scarica JUnit: serve accesso a Maven Central o al mirror aziendale. I test dei lab 2 e 6 risultano saltati finché non li attivi.

### 6. Avvia Copilot CLI

**Perché:** apri la tua prima **sessione**, cioè una conversazione con Copilot legata a questa cartella.

**Dove:** nel terminale, nella root del repository.

```powershell
PS> copilot
```

**Cosa dovresti vedere:** la prima volta Copilot chiede se ti fidi dei file di questa cartella. Le opzioni sono in inglese: procedere solo ora, procedere e ricordare la cartella, oppure uscire. Scegli di procedere e ricordare la cartella. Una cartella attendibile permette a Copilot di caricare istruzioni, hook, skill e server MCP del repository: li userai nei lab 1 e 5.

> [!TIP]
> Su un prompt vuoto scrivi `?` per l'aiuto rapido. Scorciatoie e slash command sono riassunti nella [cheatsheet](../corso/cheatsheet-copilot-cli.md).

**Prova un'alternativa:** dopo `/exit`, avvia `copilot -i "Leggi pom.xml e descrivi lo stack senza modificare file"`. `-i` (forma lunga `--interactive`) invia un primo prompt e lascia aperta la conversazione. `copilot` senza opzioni, invece, aspetta la tua prima richiesta. Nel Lab 5 confronterai entrambi con `-p`, che termina dopo la risposta.

### 7. Accedi con il tuo account

**Perché:** Copilot deve sapere con quale licenza lavori.

**Dove:** nel prompt di Copilot.

Se Copilot ti segnala che non hai ancora fatto l'accesso, scrivi:

```text
> /login
```

**Cosa dovresti vedere:** un codice di una sola volta (device code) e l'indirizzo https://github.com/login/device. Apri l'indirizzo nel browser, incolla il codice, autorizza e torna al terminale. In Codespaces è sempre questo il flusso.

Su **GHE.com** esci con `/exit` e accedi dal terminale indicando il tuo sottodominio:

```powershell
PS> copilot login --host https://SUBDOMAIN.ghe.com
```

Poi riavvia `copilot` e controlla account e versione:

```text
> /user
```

```text
> /version
```

**Cosa dovresti vedere:** `/user` mostra il tuo account (aziendale, se usi GHE.com); `/version` mostra la versione della CLI.

### 8. Scrivi il primo prompt in sola lettura

**Perché:** provi un prompt che non tocca nessun file.

**Dove:** nel prompt di Copilot.

```text
> Descrivi in 5 righe a cosa serve questo progetto, come si compila e come si lanciano i test. Non modificare file.
```

**Cosa dovresti vedere:** una risposta che cita Maven e JUnit 4. Copilot può chiederti il permesso di leggere file o eseguire comandi: le opzioni sono sì una volta, sì per tutta la sessione, oppure no. Per ora rispondi sì una volta. Il testo cambia da persona a persona: è normale.

> [!TIP]
> Se la risposta non ti convince, premi `Esc` per fermarla e prova con un prompt più preciso:
> `Leggi @pom.xml e @README.md e dimmi quale versione di Java e quale framework di test usa il progetto.`

### 9. Controlla l'ambiente caricato

**Perché:** vedi cosa Copilot ha caricato dal repository; lo confronterai con il Lab 5.

**Dove:** nel prompt di Copilot.

```text
> /env
```

**Cosa dovresti vedere:** nessuna istruzione, agente, skill o hook del repository. Li aggiungerai nei lab 1 e 5. Puoi uscire con `/exit` oppure lasciare la sessione aperta.

## Verifica finale

- [ ] `mvn test` fallisce solo con i 5 test elencati, senza errori di compilazione.
- [ ] Copilot risponde dalla root del repository citando Maven e JUnit 4.
- [ ] `/user` mostra il tuo account.
- [ ] Sai trovare un'opzione con `copilot --help` e distinguere `copilot`, `-i` e uno slash command.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `copilot` non trovato | PATH non aggiornato | chiudi e riapri il terminale dopo l'installazione; in Codespaces ricrea il codespace |
| errore di accesso o di policy all'avvio | policy Copilot CLI disattivata | chiedi all'amministratore di attivarla (AI controls › Copilot) |
| il device code è scaduto | sono passati troppi minuti | ripeti `/login` e inserisci subito il nuovo codice |
| Maven non scarica le dipendenze | proxy o mirror | configura `~/.m2/settings.xml` come indicato dall'IT |
| `JAVA_HOME` non impostata | JRE invece di JDK | installa un JDK e imposta `JAVA_HOME` |

## Se sei rimasto indietro

Questo lab non ha un branch di recupero: chiedi aiuto al trainer. Se il PC locale non collabora, passa a Codespaces (passo 1, opzione B): l'ambiente è già pronto.

## Per approfondire

- [Installare GitHub Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli)
- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Panoramica di GitHub Codespaces](https://docs.github.com/en/codespaces/overview)
- [Microsoft Learn: GitHub Copilot](https://learn.microsoft.com/en-us/training/paths/copilot/)
