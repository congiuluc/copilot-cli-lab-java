<div class="eroe">
<span class="etichetta">Workshop pratico · 4 ore</span>

# GitHub Copilot CLI per developer Java e React

<p>Benvenuto. In mezza giornata impari a usare GitHub Copilot direttamente dal terminale, accanto a IBM RAD oppure in GitHub Codespaces: capire un codebase, pianificare, correggere bug, lavorare in sicurezza e automatizzare. Poca teoria, molti laboratori da seguire passo passo.</p>
</div>

Nei lab esegui direttamente i **comandi di Copilot CLI**, capisci i parametri e confronti le alternative: sessione interattiva o `-p`, piano o autopilot, permessi puntuali o tool in sola lettura. Gli script di avvio e verifica sono comodità facoltative, non il centro del percorso.

## Come iniziare in 3 passi

1. **Scegli l'ambiente.** Sul tuo PC **Windows** (PowerShell, JDK, Maven e Copilot CLI installati; IBM RAD per il percorso B; Node 22 per il percorso C) oppure in **[GitHub Codespaces](../corso/codespaces.md)**, che apre nel browser un ambiente già pronto con JDK 17, Maven, Node 22, Copilot CLI e GitHub CLI.
2. **Apri la [cheatsheet di Copilot CLI](../corso/cheatsheet-copilot-cli.md)** in una scheda a parte: comandi, scorciatoie, permessi e ricette in una pagina; tutti i comandi con descrizione nella [cheatsheet completa](../docs/cheatsheet-completa-copilot-cli.md).
3. **Parti dal primo lab** del tuo percorso: [Lab 0 · Setup e primo avvio](../labs/00-setup.md) (percorso A) oppure [Lab J7-0 · Ambiente: RAD, Copilot CLI e cartella privata](../labs/java7-rad/00-ambiente-rad.md) (percorso B) oppure [Lab R-0 · Setup e primo avvio](../labs/react/00-setup.md) (percorso C).

| Codespace del percorso A | Codespace del percorso B | Codespace del percorso C |
|---|---|---|
| [![Open in GitHub Codespaces · percorso A](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-a%2Fdevcontainer.json) | [![Open in GitHub Codespaces · percorso B](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-b%2Fdevcontainer.json) | [![Open in GitHub Codespaces · percorso C](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-c%2Fdevcontainer.json) |

## I tre percorsi

<div class="schede">
<a class="scheda" href="../labs/README.md"><strong>Percorso A · Java 8 dal terminale</strong><span>7 laboratori sul progetto Maven "Banca Demo": capire il codice, piano e implementazione, bug, permessi, automazione, pull request.</span></a>
<a class="scheda" href="../labs/java7-rad/README.md"><strong>Percorso B · Java 7 legacy con RAD: il caso Feedback distinta</strong><span>7 laboratori su un modulo Java 7 / Java EE 6: si aggiungono le campagne di rilevazione rispettando pattern, configurazione per ambiente e regole del progetto.</span></a>
<a class="scheda" href="../labs/react/README.md"><strong>Percorso C · React dal terminale: Banca Demo Web</strong><span>7 laboratori su un front-end React + TypeScript: bug di React, accessibilità, sicurezza del front-end, test con Testing Library e verifica nel browser.</span></a>
</div>

| | Percorso A | Percorso B | Percorso C |
|---|---|---|---|
| **Progetto** | "Banca Demo", Maven, Java 8, JUnit 4 | "Banca Demo Home Banking", Java 7 / Java EE 6 (WebSphere 8.5.5) | "Banca Demo Web", React 18, TypeScript, Vite, Vitest + Testing Library, API simulate con MSW |
| **Compito** | bug e due nuove funzioni (estratto conto, export CSV) | due bug realistici e le campagne di rilevazione a tempo (tabella, cache ehcache, servizio REST `/feedback/configurazione`) | tre bug di React, XSS e segreti nel bundle, filtro movimenti e form del bonifico accessibile |
| **Strumenti** | terminale | terminale e IBM RAD (in Codespaces: terminale e VS Code nel browser) | terminale e browser (MCP Playwright) |
| **Primo lab** | [Lab 0](../labs/00-setup.md) | [Lab J7-0](../labs/java7-rad/00-ambiente-rad.md) | [Lab R-0](../labs/react/00-setup.md) |

## Da tenere a portata di mano

<div class="schede">
<a class="scheda" href="../corso/cheatsheet-copilot-cli.md"><strong>Cheatsheet di Copilot CLI</strong><span>Avvio, accesso, scorciatoie, slash command, permessi, personalizzazione, script e ricette.</span></a>
<a class="scheda" href="../docs/cheatsheet-completa-copilot-cli.md"><strong>Cheatsheet completa</strong><span>Tutti i comandi da terminale, le opzioni, gli slash command con alias, le scorciatoie e le variabili d'ambiente, ognuno con la sua descrizione.</span></a>
<a class="scheda" href="../corso/codespaces.md"><strong>Lavorare in GitHub Codespaces</strong><span>Creare il codespace, fare l'accesso con il device code, fermarlo ed eliminarlo.</span></a>
<a class="scheda" href="../corso/README.md"><strong>Il corso</strong><span>Agenda e 7 moduli: concetti, comandi, disponibilità e fonti ufficiali.</span></a>
<a class="scheda" href="../corso/come-usare-il-sito.md"><strong>Come seguire il corso</strong><span>Convenzioni dei lab, avanzamento dei passi, copia dei comandi, ricerca.</span></a>
</div>

## Il workshop in breve

| | |
|---|---|
| **Strumento** | GitHub Copilot CLI, dal terminale, accanto all'ambiente di sviluppo che usate oggi (IBM RAD 9.6) o in GitHub Codespaces |
| **Per chi** | sviluppatori Java/React, anche alla prima esperienza con GitHub Copilot |
| **Formato** | mezza giornata, soprattutto pratica |
| **Metodo** | Plan → Implement → Verify → Review, con permessi minimi e revisione del diff |

## Prima del workshop

1. Licenza GitHub Copilot assegnata e policy **Copilot CLI** abilitata nell'organizzazione.
2. **Windows**: PowerShell 7, Git, JDK e Maven da riga di comando, Copilot CLI installata (`winget install GitHub.Copilot`) e accesso già fatto (`copilot login`); per il percorso B anche IBM RAD (o Eclipse) e un JDK 8, 11 o 17; per il percorso C Node.js 22 LTS con npm (`winget install OpenJS.NodeJS.LTS`). Controlli diretti e primo `copilot --help` nel [Lab 0](../labs/00-setup.md).
3. **Codespaces**: accesso al repository e organizzazione che consente Codespaces. Non serve installare nulla.

> [!NOTE]
> Per ogni funzione di Copilot usata nel corso indichiamo la disponibilità su **GitHub.com** e su **GHE.com** (data residency), con la fonte ufficiale; se la documentazione non lo dice scriviamo "non documentato". Vedi la [tabella completa](../docs/disponibilita-piattaforme.md).
