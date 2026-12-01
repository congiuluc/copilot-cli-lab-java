# Laboratori GitHub Copilot CLI · progetti Java e React "Banca Demo"

Repository di esercizio per il workshop **GitHub Copilot CLI – workshop pratico per developer (4 ore)**.
Tutti i laboratori si fanno **dal terminale**, accanto all'IDE che usate ogni giorno (ad esempio IBM RAD 9.6), oppure in **GitHub Codespaces** senza installare nulla.

**Sei alle prime armi con GitHub Copilot?** Parti da qui:

1. scegli dove lavorare: Windows (PowerShell) oppure [GitHub Codespaces](corso/codespaces.md);
2. tieni aperta la [cheatsheet di Copilot CLI](corso/cheatsheet-copilot-cli.md) (tutti i comandi con descrizione nella [cheatsheet completa](docs/cheatsheet-completa-copilot-cli.md));
3. segui il [Lab 0](labs/00-setup.md) (percorso A), il [Lab J7-0](labs/java7-rad/00-ambiente-rad.md) (percorso B) o il [Lab R-0](labs/react/00-setup.md) (percorso C): ogni passo dice perché, dove scrivere, cosa copiare e cosa dovresti vedere;
4. quando arrivi alla personalizzazione, esplora gli [esempi di istruzioni, agenti, skill, hook e plugin](docs/esempi-personalizzazione-copilot.md).

Corso e laboratori sono pubblicati anche come **sito GitHub Pages** (vedi [Sito del corso](#sito-del-corso-github-pages)).

**Metodo dei lab:** prima i comandi di Copilot CLI, con spiegazione dei parametri e confronto fra alternative; poi, solo dove utile, l'automazione. Gli script di avvio e verifica rimangono helper facoltativi per il trainer. I partecipanti usano direttamente `copilot`, gli slash command e Maven (o npm nel percorso C), distinguendo le operazioni affidate all'agente da quelle eseguite nella propria shell.

## I tre percorsi

- **Percorso A · Java 8 dal terminale**: una piccola applicazione bancaria fittizia (conti, bonifici, commissioni, estratto conto) in **Java 8 + Maven + JUnit 4**, nella root del repository ([labs/](labs/README.md)).
- **Percorso B · Java 7 legacy con RAD, il caso Feedback distinta**: il modulo [`java7-rad/`](java7-rad/README.md) riproduce in piccolo un home banking Java 7 / Java EE 6 su WebSphere (EJB Interfaccia → Bean → BO → DAO, JDBC con SQL scritto a mano, log4j, ehcache, configurazione per ambiente, script SQL per i DBA, nessun test automatico in un progetto legacy come questo). Si parte dalla funzione "feedback sulle distinte" già in produzione e si aggiungono le **campagne di rilevazione a tempo**, con Copilot vincolato a Java 7 e con il contesto di progetto (`AGENTS.md` e documenti di sviluppo) tenuto **privato, fuori dal repository** ([labs/java7-rad/](labs/java7-rad/README.md)).
- **Percorso C · React dal terminale, Banca Demo Web**: il front-end [`react-web/`](react-web/README.md) della stessa banca fittizia (conti, movimenti, bonifico) in **React 18 + TypeScript + Vite**, con test **Vitest + Testing Library** e API simulate da **MSW**, senza back-end. Bug tipici di React, accessibilità, sicurezza del front-end, agente e skill React, server MCP Playwright per vedere la UI nel browser ([labs/react/](labs/react/README.md)).

> I dati, gli IBAN (ABI 99999), i codici, le password e le regole economiche sono **inventati** per il workshop. Anche lo scenario del percorso B è **di fantasia**: azienda, prodotto, persone, package, tabelle, ambienti e server sono inventati e ogni somiglianza con sistemi esistenti è casuale. Il repository è pubblico: non aggiungere dati, nomi o documenti di progetti reali (vedi [Contribuire](#contribuire)).

## Struttura

```
src/main/java/it/workshop/banca   percorso A: model, servizi, repository, export, legacy, BancaDemoApp
java7-rad/                        percorso B: progetto RAD hb-feedback-j7 (Java 7), config per ambiente, sql, strumenti esterni in rad/
react-web/                        percorso C: front-end React + TypeScript (Vite, Vitest, Testing Library, MSW)
corso/                            il corso: un capitolo per modulo del deck, cheatsheet sintetica della CLI, guida Codespaces
labs/                             laboratori passo passo: 0-6 (percorso A), java7-rad/ J7-0..J7-6 (percorso B), react/ R-0..R-6 (percorso C)
docs/                             cheatsheet completa della CLI, dominio, vincoli Java 7, richieste (FR-001, FR-002, FR-J7-01, FR-R-01/02), segnalazioni (BUG-101..103, BUG-J7-01/02, BUG-R-01..03), disponibilità
lab-assets/                       file di partenza inattivi (agenti, skill, istruzioni, hook, plugin, MCP, modello di AGENTS.md privato)
scripts/                          prerequisiti, verifica dei lab (verifica-lab, verifica-lab-j7, verifica-lab-react), script con copilot -p, Codespaces, trainer
tools/hooks/                      script degli hook: comandi pericolosi (Lab 5), guardia Java 7 e file privati (Lab J7-4), guardia React (Lab R-4)
sito/                             generatore del sito GitHub Pages (Python)
.devcontainer/                    ambiente Codespaces: JDK 17, Maven, Node 22, Copilot CLI, GitHub CLI, Python
```

## Avvio rapido

**Percorso A · Windows (PowerShell 7) e Codespaces (bash)**

```powershell
PS> copilot --version
PS> copilot --help
PS> mvn test
PS> copilot
```

La prima build termina con `BUILD FAILURE`: sono attesi **solo i 5 test falliti** elencati nel [Lab 0](labs/00-setup.md), non errori di compilazione. `--help` mostra le opzioni di avvio; `/help`, dentro la sessione, mostra i comandi interattivi. Il [Lab J7-0](labs/java7-rad/00-ambiente-rad.md) mostra invece l'avvio diretto del percorso B con contesto privato e `--add-dir`.

**Percorso C · Windows (PowerShell 7) e Codespaces (bash)**

```powershell
PS> npm ci --prefix react-web
PS> npm --prefix react-web test
PS> npm --prefix react-web run dev
PS> copilot
```

Sono attesi **3 test falliti** (i bug del Lab R-3); `run dev` apre l'app su http://localhost:5173 (lascialo acceso in un secondo terminale). Dettagli nel [Lab R-0](labs/react/00-setup.md).

In Codespaces l'accesso si fa con `/login` e un codice da inserire su https://github.com/login/device ([guida](corso/codespaces.md)).

**Apri direttamente il codespace del tuo percorso**

| Percorso A · Java 8 dal terminale | Percorso B · Java 7 legacy | Percorso C · React dal terminale |
|---|---|---|
| [![Open in GitHub Codespaces · percorso A](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-a%2Fdevcontainer.json) | [![Open in GitHub Codespaces · percorso B](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-b%2Fdevcontainer.json) | [![Open in GitHub Codespaces · percorso C](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-c%2Fdevcontainer.json) |

## Percorso A · Java 8 dal terminale

| Lab | Modulo del deck | Durata | Cosa fate |
|---|---|---|---|
| [0 · Setup e primo avvio](labs/00-setup.md) | 1 · Fondamenti e setup | 10' | ambiente (Windows o Codespaces), login, prima sessione |
| [1 · Capire il codebase](labs/01-capire-il-codebase.md) | 2 · Capire il codebase | 15' | `@` file, `#` issue, `/model`, `/init`, documentazione |
| [2 · Plan → Implement → Verify → Review](labs/02-plan-implement-verify-review.md) | 3 · Metodo di lavoro | 20' | nuova funzionalità FR-001 con test JUnit |
| [3 · Sessione interattiva: bug, diff, rewind](labs/03-sessione-interattiva-bugfix.md) | 4 · Sessione interattiva | 25' | 3 bug, `/diff`, `/rewind`, `/ask`, `--resume`, `/review` |
| [4 · Permessi e sicurezza](labs/04-permessi-e-sicurezza.md) | 5 · Permessi e sicurezza | 20' | allow/deny, segreti, sandbox, security review |
| [5 · Automazione e personalizzazione](labs/05-automazione-e-personalizzazione.md) | 6 · Automazione e personalizzazione | 20' | `copilot -p`, JSONL, agente, skill, hook, MCP |
| [6 · Lab integrato](labs/06-lab-integrato.md) | 7 · Lab integrato e chiusura | 25' | FR-002 dal piano alla pull request |

Verifica con i comandi Maven riportati nei lab: `mvn test`, oppure selezione mirata con `"-Dlab2=true"` / `"-Dlab6=true"` e `"-Dtest=NomeClasse"`. Controllare anche test eseguiti e saltati, non solo il codice di uscita.

## Percorso B · Java 7 legacy con RAD: il caso Feedback distinta

| Lab | Modulo del deck | Durata | Cosa fate |
|---|---|---|---|
| [J7-0 · Ambiente, Copilot CLI e cartella privata](labs/java7-rad/00-ambiente-rad.md) | 1 · Fondamenti e setup | 15' | RAD o Codespaces, cartella privata per AGENTS.md e documenti, primo avvio |
| [J7-1 · Capire il codice legacy e dare il contesto](labs/java7-rad/01-capire-e-dare-contesto.md) | 2 · Capire il codebase | 25' | mappa dei livelli in sola lettura, AGENTS.md privato, istruzioni Java 7 |
| [J7-2 · Dal requisito al piano](labs/java7-rad/02-dal-requisito-al-piano.md) | 3 · Metodo di lavoro | 20' | FR-J7-01 campagne: `/plan`, checklist, documento di sviluppo privato |
| [J7-3 · Sessione interattiva: due bug realistici](labs/java7-rad/03-sessione-interattiva-bug.md) | 4 · Sessione interattiva | 20' | configurazione mancante in un ambiente, SQL concatenato |
| [J7-4 · Permessi, sicurezza e guardrail](labs/java7-rad/04-permessi-e-sicurezza.md) | 5 · Permessi e sicurezza | 20' | permessi, `/security-review`, hook Java 7 e file privati |
| [J7-5 · Agente revisore, skill e Copilot dentro RAD](labs/java7-rad/05-agenti-skill-e-rad.md) | 6 · Automazione e personalizzazione | 20' | agente di revisione, skill di verifica manuale, strumenti esterni RAD |
| [J7-6 · Lab integrato: campagne di rilevazione](labs/java7-rad/06-lab-integrato-campagne.md) | 7 · Lab integrato e chiusura | 40' | DDL, DAO, cache, BO, REST, config in tutti gli ambienti, review e commit |

Verifica: `mvn -f java7-rad/pom.xml verify`; dopo l'implementazione di FR-J7-01, `mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true"`. La baseline del Lab J7-0 usa `test` e ha due fallimenti attesi. Il modulo si compila con un JDK **8, 11 o 17** (dal JDK 20 `javac` non supporta più la release 7); la fase `verify` controlla con Animal Sniffer che si usino solo API di Java 7.

## Percorso C · React dal terminale: Banca Demo Web

| Lab | Modulo del deck | Durata | Cosa fate |
|---|---|---|---|
| [R-0 · Setup e primo avvio](labs/react/00-setup.md) | 1 · Fondamenti e setup | 15' | Node o Codespaces, `npm ci`, test e app nel browser, prima sessione |
| [R-1 · Capire il codebase React](labs/react/01-capire-il-codebase.md) | 2 · Capire il codebase | 20' | sola lettura, mappa di componenti e hook, istruzioni `applyTo` |
| [R-2 · Plan → Implement → Verify → Review](labs/react/02-plan-implement-verify-review.md) | 3 · Metodo di lavoro | 20' | FR-R-01 filtro movimenti con un custom hook e test Testing Library |
| [R-3 · Sessione interattiva: tre bug di React](labs/react/03-sessione-interattiva-bugfix.md) | 4 · Sessione interattiva | 25' | `key`, dipendenze di `useEffect`, stale closure; `/rewind`, `--resume` |
| [R-4 · Permessi e sicurezza nel front-end](labs/react/04-permessi-e-sicurezza.md) | 5 · Permessi e sicurezza | 20' | allow/deny, XSS, segreti `VITE_*` nel bundle, hook `guardia-react` |
| [R-5 · Automazione e personalizzazione per React](labs/react/05-automazione-e-personalizzazione.md) | 6 · Automazione e personalizzazione | 20' | audit a11y con `-p`, agente, skill di test, MCP Playwright |
| [R-6 · Lab integrato](labs/react/06-lab-integrato.md) | 7 · Lab integrato e chiusura | 30' | FR-R-02 form del bonifico dal piano alla pull request |

Verifica: `npm --prefix react-web test`, `run lint` e `run build`; i test di accettazione si abilitano con `LAB_R2=true` / `LAB_R6=true` (helper facoltativo `scripts/verifica-lab-react.ps1` / `.sh`). Serve **Node 22 LTS** o successivo.

## GitHub Codespaces

Il repository contiene quattro dev container con Copilot CLI, GitHub CLI e Python, che differiscono per gli strumenti (JDK 17 e Maven per i percorsi A e B, Node 22 per il percorso C), per le dipendenze scaricate alla creazione e per il primo lab aperto:

| Configurazione | Prepara | Apre | Pulsante |
|---|---|---|---|
| [`percorso-a`](.devcontainer/percorso-a/devcontainer.json) | progetto nella root (Java 8) | Lab 0 | [![Open in GitHub Codespaces · percorso A](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-a%2Fdevcontainer.json) |
| [`percorso-b`](.devcontainer/percorso-b/devcontainer.json) | modulo `java7-rad` (release 7) | Lab J7-0 | [![Open in GitHub Codespaces · percorso B](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-b%2Fdevcontainer.json) |
| [`percorso-c`](.devcontainer/percorso-c/devcontainer.json) | progetto `react-web` (Node 22, porta 5173) | Lab R-0 | [![Open in GitHub Codespaces · percorso C](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-c%2Fdevcontainer.json) |
| [predefinita](.devcontainer/devcontainer.json) | tutti e tre i percorsi | `labs/README.md` | **Code › Codespaces › Create codespace on main** |

I pulsanti puntano a `congiuluc/copilot-cli-lab-java`: nella copia della tua organizzazione usa **Code › Codespaces › … › New with options** e scegli la configurazione in **Dev container configuration**. Guida passo passo, costi e differenze rispetto a Windows: [corso/codespaces.md](corso/codespaces.md). Codespaces è disponibile su GitHub.com e su GHE.com (tutte le regioni di data residency), sui repository di organizzazione ([Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency)).

## Sito del corso (GitHub Pages)

Il workflow [`.github/workflows/pages.yml`](.github/workflows/pages.yml) genera il sito dai Markdown di `corso/`, `labs/` e `docs/` (generatore in [`sito/`](sito/README.md)) e lo pubblica su GitHub Pages a ogni push su `main`. Il sito aggiunge navigazione tra moduli e lab, ricerca, pulsanti per copiare i comandi e la spunta **Fatto** su ogni passo dei laboratori, con l'avanzamento salvato nel browser.

- **Attivazione**: Settings › Pages › Source = **GitHub Actions**, oppure `./scripts/trainer/pubblica-repository.ps1 -Organizzazione <org> -AbilitaPages`.
- **Anteprima locale**: `pip install -r sito/requirements.txt`, `python sito/costruisci.py`, `python -m http.server 8000 --directory _site`.
- **Disponibilità**: su GitHub.com GitHub Pages è disponibile per i repository pubblici anche con GitHub Free, e per quelli privati con Pro, Team ed Enterprise Cloud ([What is GitHub Pages?](https://docs.github.com/en/pages/getting-started-with-github-pages/what-is-github-pages)). Su GHE.com le organizzazioni possono avere solo repository privati e interni: il repository pubblico non è possibile, serve una copia interna ([Abilities and restrictions of managed user accounts](https://docs.github.com/en/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/abilities-and-restrictions-of-managed-user-accounts)); dettagli in [docs/disponibilita-piattaforme.md](docs/disponibilita-piattaforme.md).

## Branch

| Branch | Contenuto |
|---|---|
| `main` | punto di partenza dei partecipanti |
| `checkpoint/lab2` | `main` + FR-001 già implementata (per chi vuole ripartire dal Lab 3 o dal Lab 6) |
| `soluzioni` | tutte le soluzioni di riferimento (percorsi A, B e C), le personalizzazioni `.github/` e `SOLUZIONI.md` (un commit per lab) |

## Disponibilità su GitHub.com e GHE.com

Copilot CLI è utilizzabile sia su **GitHub.com** sia su **GHE.com** (GitHub Enterprise Cloud con data residency): su GHE.com l'accesso si fa con `copilot login --host https://SUBDOMAIN.ghe.com` ([CLI command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)). La tabella completa, funzione per funzione e con le fonti ufficiali, è in [docs/disponibilita-piattaforme.md](docs/disponibilita-piattaforme.md).

## Documentazione ufficiale

- [Installare GitHub Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli) · [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference) · [Custom agents configuration](https://docs.github.com/en/copilot/reference/custom-agents-configuration)
- [Microsoft Build of OpenJDK – installazione](https://learn.microsoft.com/en-us/java/openjdk/install) · [Installare PowerShell su Windows](https://learn.microsoft.com/en-us/powershell/scripting/install/installing-powershell-on-windows) · [WinGet](https://learn.microsoft.com/en-us/windows/package-manager/winget/)
- [Microsoft Learn MCP Server](https://learn.microsoft.com/en-us/training/support/mcp) · [GitHub Copilot Fundamentals su Microsoft Learn](https://learn.microsoft.com/en-us/training/paths/copilot/)
- [Custom instructions per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) · [GitHub Pages con workflow personalizzati](https://docs.github.com/en/pages/getting-started-with-github-pages/using-custom-workflows-with-github-pages)

## Uso del repository pubblico

| Come lo usi | GitHub.com | GHE.com | Fonte |
|---|---|---|---|
| Leggere il sito e clonare il repository | ✓ chiunque | ✓ in sola lettura dagli account EMU su GitHub.com; su GHE.com il repository pubblico non esiste | [Abilities and restrictions of managed user accounts](https://docs.github.com/en/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/abilities-and-restrictions-of-managed-user-accounts) |
| Creare il proprio repository con **Use this template** o con un fork | ✓ nel proprio account o in un'organizzazione | ✗ gli account EMU non possono fare fork di repository esterni all'enterprise: il trainer importa il repository in un'organizzazione interna con `scripts/trainer/pubblica-repository.ps1 -Visibilita internal` | [Abilities and restrictions of managed user accounts](https://docs.github.com/en/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/abilities-and-restrictions-of-managed-user-accounts) |
| Aprire un codespace | ✓ pagato dal tuo account personale (quota gratuita mensile) o dall'organizzazione che lo consente | ✓ solo su repository dell'organizzazione, pagati dall'organizzazione | [GitHub Codespaces billing](https://docs.github.com/en/billing/concepts/product-billing/github-codespaces) |

## Contribuire

- Tutti i contenuti sono di fantasia: **non** aggiungere codice, documenti, nomi di persone, clienti, server o dati di progetti reali, nemmeno in forma anonimizzata.
- `AGENTS.md` e documenti di sviluppo del percorso B restano nella **cartella privata** fuori dal repository; il file `.gitignore` e l'hook `guardia-file-privati` aiutano, ma la responsabilità resta di chi fa il commit.
- Prima di una pull request esegui `python sito/costruisci.py --controlla` e `bash scripts/trainer/prova-hook.sh`.

