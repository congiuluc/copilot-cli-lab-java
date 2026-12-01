# Programma del corso

**GitHub Copilot CLI · workshop pratico per developer · 4 ore**

Dalla comprensione del codebase all'automazione: GitHub Copilot direttamente dal terminale, accanto all'ambiente di sviluppo che usate oggi (IBM RAD 9.6) oppure in **GitHub Codespaces**, senza installare nulla. Il workshop è soprattutto **pratico**: ogni modulo ha una parte di teoria breve e un laboratorio guidato passo passo.

Tenete sempre aperta la [cheatsheet di Copilot CLI](cheatsheet-copilot-cli.md): comandi, scorciatoie, permessi e file di personalizzazione in una pagina.

## Agenda

| Orario | Modulo | Contenuti principali | Formato | Lab percorso A | Lab percorso B | Lab percorso C |
|---|---|---|---|---|---|---|
| 0:00 – 0:20 | [1 · Fondamenti e setup](01-fondamenti-e-setup.md) | prerequisiti, installazione o Codespaces, accesso, policy, avvio dalla root del repository | teoria + demo | [Lab 0](../labs/00-setup.md) | [J7-0](../labs/java7-rad/00-ambiente-rad.md) | [R-0](../labs/react/00-setup.md) |
| 0:20 – 0:45 | [2 · Capire il codebase](02-capire-il-codebase.md) | contesto con `@`, `#` e `!`, prompt efficaci, scelta del modello | demo | [Lab 1](../labs/01-capire-il-codebase.md) | [J7-1](../labs/java7-rad/01-capire-e-dare-contesto.md) | [R-1](../labs/react/01-capire-il-codebase.md) |
| 0:45 – 1:20 | [3 · Metodo di lavoro](03-metodo-di-lavoro.md) | agent loop, Plan → Implement → Verify → Review, istruzioni del repository | demo + esercizio | [Lab 2](../labs/02-plan-implement-verify-review.md) | [J7-2](../labs/java7-rad/02-dal-requisito-al-piano.md) | [R-2](../labs/react/02-plan-implement-verify-review.md) |
| 1:20 – 1:30 | Pausa | | | | | |
| 1:30 – 2:10 | [4 · Sessione interattiva](04-sessione-interattiva.md) | comandi, modalità, sessioni, diff, review, `/rewind` | demo + lab | [Lab 3](../labs/03-sessione-interattiva-bugfix.md) | [J7-3](../labs/java7-rad/03-sessione-interattiva-bug.md) | [R-3](../labs/react/03-sessione-interattiva-bugfix.md) |
| 2:10 – 2:40 | [5 · Permessi e sicurezza](05-permessi-e-sicurezza.md) | richieste di permesso, allow/deny, sola lettura, segreti, hook di garanzia | demo + lab | [Lab 4](../labs/04-permessi-e-sicurezza.md) | [J7-4](../labs/java7-rad/04-permessi-e-sicurezza.md) | [R-4](../labs/react/04-permessi-e-sicurezza.md) |
| 2:40 – 2:50 | Pausa | | | | | |
| 2:50 – 3:25 | [6 · Automazione e personalizzazione](06-automazione-e-personalizzazione.md) | `copilot -p`, JSONL, agenti personalizzati, skill, hook, MCP | demo + lab | [Lab 5](../labs/05-automazione-e-personalizzazione.md) | [J7-5](../labs/java7-rad/05-agenti-skill-e-rad.md) | [R-5](../labs/react/05-automazione-e-personalizzazione.md) |
| 3:25 – 4:00 | [7 · Lab integrato e chiusura](07-lab-integrato-e-chiusura.md) | compito completo, best practice, costi, risorse, domande | pratica | [Lab 6](../labs/06-lab-integrato.md) | [J7-6](../labs/java7-rad/06-lab-integrato-campagne.md) | [R-6](../labs/react/06-lab-integrato.md) |

I tempi dei laboratori sono indicativi: se il gruppo è veloce si può anticipare il modulo 5, quello con più valore per i team.

## Due ambienti, tre percorsi, lo stesso metodo

Prima scegliete **dove** lavorare, poi **su quale progetto**.

| Ambiente | Per chi | Come si parte |
|---|---|---|
| **Windows** (PC aziendale) | chi ha già JDK, Maven e PowerShell, e per il percorso B vuole usare IBM RAD | [Lab 0](../labs/00-setup.md), [Lab J7-0](../labs/java7-rad/00-ambiente-rad.md) o, con Node 22, [Lab R-0](../labs/react/00-setup.md) |
| **GitHub Codespaces** (browser) | chi non può installare nulla o ha problemi di rete con Maven | [Lavorare in GitHub Codespaces](codespaces.md), poi Lab 0, J7-0 o R-0 |

<div class="schede">
<a class="scheda" href="../labs/README.md"><strong>Percorso A · Java 8 dal terminale</strong><span>Progetto Maven "Banca Demo": bug, nuove funzioni, sicurezza e personalizzazione con Copilot CLI.</span></a>
<a class="scheda" href="../labs/java7-rad/README.md"><strong>Percorso B · Java 7 legacy con RAD: il caso Feedback distinta</strong><span>Modulo Java 7 / Java EE 6 "Banca Demo Home Banking": si aggiungono le campagne di rilevazione a tempo rispettando le regole del progetto.</span></a>
<a class="scheda" href="../labs/react/README.md"><strong>Percorso C · React dal terminale: Banca Demo Web</strong><span>Front-end React + TypeScript con test Testing Library e API simulate: bug di React, accessibilità, sicurezza del front-end e verifica nel browser con MCP.</span></a>
</div>

- **Percorso A**: progetto Maven Java 8 "Banca Demo" nella root del repository (conti, bonifici, commissioni, estratto conto), tutto dal terminale.
- **Percorso B**: modulo Java 7 / Java EE 6 (WebSphere 8.5.5) "Banca Demo Home Banking" nella cartella `java7-rad/`. La funzione "feedback sulle distinte di pagamento" è già in produzione; durante i lab si aggiungono le **campagne di rilevazione a tempo** (nuova tabella, cache ehcache, servizio REST `/feedback/configurazione`) seguendo il pattern Interfaccia → Bean → BO → DAO, la configurazione per ambiente e gli script SQL da consegnare ai DBA. Un progetto legacy come questo non ha test automatici e si verifica in debug locale: nel repository del corso alcuni test servono solo a controllare l'esito dei lab. `AGENTS.md` e i documenti di sviluppo sono **privati** e restano fuori dal repository.
- **Percorso C**: front-end "Banca Demo Web" nella cartella `react-web/` (React 18, TypeScript, Vite), con test Vitest e Testing Library e API simulate da MSW, senza back-end. Si correggono tre bug tipici di React (`key`, dipendenze di `useEffect`, stale closure), si cercano XSS e segreti nel bundle, si aggiungono il filtro dei movimenti (FR-R-01) e il form del bonifico accessibile (FR-R-02) e si verifica la UI nel browser con il server MCP Playwright.

Scegliete il percorso più vicino al vostro lavoro quotidiano. Chi finisce prima può fare i lab di un altro percorso: i tre progetti sono indipendenti.

## Cosa saprete fare

| Obiettivo | In pratica |
|---|---|
| Lavorare dal terminale | avviare sessioni dalla root del repository, in Windows o in Codespaces, e mantenere il contesto sul progetto |
| Comprendere il codebase | `@file`, `#issue` e prompt mirati per spiegare flussi, dipendenze e comportamento |
| Portare a termine un compito | ciclo Plan → Implement → Verify → Review su modifiche a più file |
| Personalizzare la CLI | istruzioni, agenti personalizzati, skill, hook e server MCP condivisi nel repository |
| Controllare permessi e rischio | richieste di permesso, allow/deny, sola lettura, segreti esclusi, revisione del diff |
| Automatizzare in script e CI | `copilot -p`, output JSON e permessi minimi in comandi ripetibili |

Filo conduttore: scegliere sempre **lo strumento meno autonomo che basta** per il compito e salire di livello verso gli agenti solo quando serve.

## Prerequisiti per ogni partecipante

| Cosa | Windows | Codespaces | Come verifico |
|---|---|---|---|
| Licenza GitHub Copilot con la policy **Copilot CLI** abilitata nell'organizzazione | necessaria | necessaria | `/login` riesce; in caso di errore chiedete all'amministratore |
| Accesso a GitHub Codespaces (organizzazione che lo consente e decide chi paga) | — | necessario | [Prerequisiti di Codespaces](codespaces.md#prerequisiti) |
| PowerShell | 7 consigliato (gli script del corso) | — (bash) | `$PSVersionTable.PSVersion` |
| Git con nome ed email | da configurare | già presente | `git config user.name` |
| GitHub Copilot CLI | da installare | già presente | `copilot version` |
| JDK (percorsi A e B) | 8 o superiore; percorso B: 8, 11 o 17 | 17 già presente | `mvn -v` |
| Maven 3 (percorsi A e B) | da installare | già presente | `mvn -v` |
| Node.js 22 LTS con npm (solo percorso C) | da installare | già presente nei container `percorso-c` e predefinito | `node --version` |
| IBM RAD 9.6 (solo percorso B) | facoltativo ma consigliato | non disponibile | — |
| Rete verso GitHub, Copilot e Maven Central o registry npm (o mirror) | da verificare | già presente | `./scripts/verifica-prerequisiti.ps1` · `./scripts/verifica-prerequisiti.sh` |

Installazione su Windows: [Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli) · [Microsoft Build of OpenJDK](https://learn.microsoft.com/en-us/java/openjdk/install) · [PowerShell su Windows](https://learn.microsoft.com/en-us/powershell/scripting/install/installing-powershell-on-windows) · [Node.js](https://nodejs.org/en/download)

## Riferimenti del corso

- [Cheatsheet di GitHub Copilot CLI](cheatsheet-copilot-cli.md): comandi usati nei lab, con tutti gli slash command e alias aggiornati alla CLI 1.0.118-2.
- [Cheatsheet completa](../docs/cheatsheet-completa-copilot-cli.md): tutti i comandi da terminale, le opzioni, gli slash command, le scorciatoie e le variabili d'ambiente, con descrizione.
- [Lavorare in GitHub Codespaces](codespaces.md): creare, usare, fermare ed eliminare il codespace.
- [Disponibilità GitHub.com / GHE.com](../docs/disponibilita-piattaforme.md): per ogni funzione, con la fonte ufficiale.
- [Come seguire il corso](come-usare-il-sito.md): convenzioni dei lab e strumenti del sito.
