# Modulo 1 · Fondamenti e setup della CLI

**Orario:** 0:00 – 0:20 · **Formato:** teoria + demo · **Laboratori:** [Lab 0 · Setup e primo avvio](../labs/00-setup.md) (percorso A) · [Lab J7-0 · Ambiente: RAD, Copilot CLI e cartella privata](../labs/java7-rad/00-ambiente-rad.md) (percorso B) · [Lab R-0 · Setup e primo avvio](../labs/react/00-setup.md) (percorso C)

## Obiettivi

- Capire che cos'è GitHub Copilot CLI e perché si usa **accanto** all'IDE che avete già (IBM RAD), senza cambiare ambiente.
- Preparare l'ambiente: installazione su Windows **oppure** GitHub Codespaces già pronto.
- Fare l'accesso con l'account aziendale (GitHub.com o GHE.com) e avviare la CLI dalla root del repository.
- Sapere che cosa controllare prima di inviare codice di lavoro a un modello.

## Parole nuove

| Parola | In una frase |
|---|---|
| CLI | *command-line interface*: un programma che si usa scrivendo comandi nel terminale |
| agente | un assistente che non si limita a rispondere: legge i file, li modifica ed esegue comandi, chiedendo il permesso |
| sessione | la conversazione con Copilot nel terminale; ha una cronologia e si può riprendere |
| cartella attendibile | al primo avvio in una cartella la CLI chiede se ti fidi dei suoi file: serve per caricare istruzioni, hook, skill e server MCP del repository |
| policy Copilot CLI | impostazione dell'organizzazione che consente (o no) l'uso della CLI |

Altre parole nella [cheatsheet](cheatsheet-copilot-cli.md#parole-chiave).

## Perché Copilot CLI

| Caratteristica | Che cosa significa per voi |
|---|---|
| **Accanto al vostro IDE** | lavora nel terminale: RAD resta l'ambiente di sviluppo, Copilot lavora sugli stessi file del disco |
| **Agente nel repository** | legge il codebase, modifica file, propone ed esegue comandi (build, test), mantiene la cronologia della sessione |
| **Automazione** | con `copilot -p` dà una risposta singola, anche in JSON, utilizzabile in script, CI e strumenti esterni dell'IDE |
| **Controllo esplicito** | richieste di permesso, regole allow/deny, `/diff`, `/review` e `/rewind` tengono il developer nel ciclo decisionale |

## Setup in 4 passi

1. **Prepara l'ambiente**
   - Windows: installa la CLI con `winget install GitHub.Copilot` (oppure `npm install -g @github/copilot`, che richiede Node.js 22 o superiore). Per aggiornare: `copilot update`.
   - Codespaces: niente da installare. Il dev container del repository fornisce JDK 17, Maven, Copilot CLI e GitHub CLI: segui [Lavorare in GitHub Codespaces](codespaces.md).
2. **Accedi**
   - Windows: `copilot login` (o `/login` dentro la CLI) apre il browser.
   - Codespaces, SSH, dev container: la CLI usa da sola il flusso **device code**: mostra un codice da inserire nella pagina che indica (su GitHub.com `https://github.com/login/device`).
   - GHE.com: `copilot login --host https://SUBDOMAIN.ghe.com`.
   - Evitate i token personali non governati: se servono per l'automazione, solo token *fine-grained* con il permesso "Copilot Requests" (i token classici non sono supportati).
3. **Avvia dalla root del repository**: posizionatevi nella cartella principale del progetto ed eseguite `copilot`; rispondete alla domanda sulla fiducia nella cartella.
4. **Verifica**: chiedete di descrivere architettura, build e test **senza modificare file**; controllate account e versione con `/user` e `/version`.

**Windows (PowerShell)**

```powershell
PS> cd C:\progetti\copilot-cli-lab-java
PS> copilot version
PS> copilot
```

**Codespaces / Linux / macOS (bash)**

```bash
$ cd /workspaces/copilot-cli-lab-java
$ copilot version
$ copilot
```

Primo prompt, dentro Copilot:

```text
> Descrivi in 5 righe a cosa serve questo progetto, come si compila e come si lanciano i test. Non modificare file.
> /user
```

> [!IMPORTANT]
> In azienda la policy **Copilot CLI** deve essere abilitata nelle impostazioni dell'organizzazione (o dell'enterprise) da cui ricevete Copilot. Installazione, aggiornamenti e accesso seguono le procedure IT, incluso il proxy verso i servizi GitHub.

## Da quale cartella avviare la CLI

La CLI cerca istruzioni, agenti, skill e hook nella cartella in cui la avviate e nella root del repository Git che la contiene; di default può leggere e scrivere solo nella cartella di avvio e nelle sue sottocartelle. Avviatela quindi dalla **root del repository**:

- da una sottocartella le istruzioni della root vengono comunque trovate, ma l'accesso ai file è limitato a quella sottocartella (e alle sue sottocartelle): Copilot non può leggere il resto del progetto senza chiedervi il permesso;
- da una cartella "contenitore" che non è un repository Git (una workspace con più progetti), la CLI carica l'`AGENTS.md` di quella cartella ma **non** `.github/instructions`, hook, agenti e skill dei repository sottostanti (verificato dagli autori del corso con `copilot instruction list` sulla CLI 1.0.95).

Nel percorso B questo è il motivo per cui le istruzioni private stanno in una cartella separata, caricata con la variabile `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` e con `--add-dir`, mentre la CLI parte dalla root del repository: lo vedrete nel Lab J7-0.

## Prima di inviare codice di lavoro a un modello

- **Policy aziendali**: l'organizzazione può limitare agenti, modelli, server MCP e strumenti; Copilot Business ed Enterprise rispettano le esclusioni di contenuto configurate.
- **Uso e costi**: ogni interazione consuma AI credits in base ai token e al modello; contesto esteso e ragionamento elevato consumano di più.
- **Data residency**: con GHE.com e la policy "Restrict Copilot to data residency compliant models" il selettore mostra solo i modelli certificati per la regione e le richieste costano il 10% in più di AI credits.

## Disponibilità

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| Copilot CLI | ✓ | ✓ tutte le funzioni GA di Copilot sono supportate con la data residency | [Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency) · [Changelog CLI GA](https://github.blog/changelog/2026-02-25-github-copilot-cli-is-now-generally-available/) |
| Accesso `copilot login` | ✓ | ✓ con `--host https://SUBDOMAIN.ghe.com` | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Flusso device code (Codespaces, SSH) | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Accesso con Microsoft Entra | ✓ solo Windows e macOS | non documentato | [Installare Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli) |
| GitHub Codespaces | ✓ | ✓ in tutte le regioni di data residency | [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |

## Verifica rapida

<details>
<summary>Da quale cartella conviene avviare <code>copilot</code>?</summary>

Dalla root del repository: Copilot carica istruzioni, agenti, skill e hook del repository e vede tutto il codice. Da una cartella contenitore che non è un repository Git perdereste `.github/instructions`, hook, agenti e skill.

</details>

<details>
<summary>Come fa l'accesso chi usa GHE.com? E chi lavora in Codespaces?</summary>

GHE.com: `copilot login --host https://SUBDOMAIN.ghe.com`, con l'account gestito (EMU) dell'enterprise. Codespaces: `/login` dentro la CLI; la CLI usa il flusso device code e mostra un codice da inserire nel browser.

</details>

<details>
<summary>RAD deve essere chiuso mentre Copilot modifica i file?</summary>

No. Copilot scrive sul disco; RAD ricarica i file con **F5** o automaticamente se attivate *Refresh using native hooks or polling* (Lab J7-0). Salvate i file in RAD prima di chiedere a Copilot di modificarli.

</details>

## Fonti ufficiali

- [Installare GitHub Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli) · [GitHub Copilot CLI (concetti, sicurezza)](https://docs.github.com/en/copilot/concepts/copilot-surfaces/copilot-cli) · [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Panoramica di GitHub Codespaces](https://docs.github.com/en/codespaces/overview) · [GitHub Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency)
- Microsoft Learn: [installare PowerShell su Windows](https://learn.microsoft.com/en-us/powershell/scripting/install/installing-powershell-on-windows) · [Microsoft Build of OpenJDK](https://learn.microsoft.com/en-us/java/openjdk/install) · [GitHub Copilot Fundamentals](https://learn.microsoft.com/en-us/training/paths/copilot/)

Comandi del modulo: [cheatsheet · Avvio](cheatsheet-copilot-cli.md#1-avvio-e-opzioni-da-riga-di-comando) e [Accesso](cheatsheet-copilot-cli.md#2-accesso).
