# Come seguire il corso

Questo sito raccoglie la teoria del workshop (un capitolo per modulo del deck) e i laboratori da fare **passo passo**. Tutto il contenuto viene dai file Markdown del repository: quello che leggete qui è lo stesso materiale che trovate in `corso/`, `labs/` e `docs/`.

## Inizia in 3 passi

1. **Scegli l'ambiente**: il tuo PC Windows (PowerShell, e IBM RAD per il percorso B o Node 22 per il percorso C) oppure [GitHub Codespaces](codespaces.md), che non richiede installazioni.
2. **Apri la [cheatsheet di Copilot CLI](cheatsheet-copilot-cli.md)** in una scheda a parte: la userai in tutti i lab. Per l'elenco di **tutti** i comandi con descrizione c'è la [cheatsheet completa](../docs/cheatsheet-completa-copilot-cli.md) (menu *Riferimenti*).
3. **Parti dal primo lab del tuo percorso**: [Lab 0](../labs/00-setup.md) (percorso A) oppure [Lab J7-0](../labs/java7-rad/00-ambiente-rad.md) (percorso B) oppure [Lab R-0](../labs/react/00-setup.md) (percorso C).

## In aula

1. Il trainer presenta il modulo con il deck.
2. Aprite il capitolo del modulo (menu **Il corso**) per ritrovare concetti, comandi e fonti.
3. Passate al laboratorio del vostro percorso e seguite i passi nell'ordine.
4. Alla fine del lab controllate la **verifica finale** con i comandi indicati e spiegate un parametro o un'alternativa: l'obiettivo è imparare a usare la CLI, non solo ottenere codice funzionante.

## Scegliere il percorso

| Se lavorate… | Percorso | Progetto |
|---|---|---|
| con Java 8 o successivo, build Maven da terminale | [A · Java 8 dal terminale](../labs/README.md) | root del repository (`pom.xml`) |
| su applicazioni Java 7 / Java EE con IBM RAD o Eclipse | [B · Java 7 legacy con RAD: il caso Feedback distinta](../labs/java7-rad/README.md) | cartella `java7-rad/` |
| su front-end React o TypeScript | [C · React dal terminale: Banca Demo Web](../labs/react/README.md) | cartella `react-web/` (`package.json`) |

Tutti i percorsi si possono fare su Windows o in Codespaces. In Codespaces il percorso B si fa da terminale, con VS Code nel browser come editor: RAD non è disponibile.

## Strumenti del sito

| Strumento | Come si usa |
|---|---|
| **Fatto** accanto a ogni passo | spuntatelo quando avete completato il passo: la barra in alto mostra l'avanzamento e il menu segna i lab completati. Lo stato resta solo nel vostro browser |
| **Copia** sui blocchi di codice | copia i comandi senza il prefisso `PS> ` o `$ ` e i prompt senza `> `, pronti da incollare nel terminale o in Copilot. Le righe di commento non vengono copiate |
| **Ricerca** (tasto `/`) | cerca in tutte le pagine: comandi (`/plan`), funzioni (`hook`), richieste (`FR-J7-01`) |
| **Tema** (pulsante in alto) | alterna tema scuro e chiaro |
| **Vedi il file Markdown sul repository** | apre la stessa pagina su GitHub, per proporre correzioni con una pull request |

## Convenzioni dei laboratori

| Nel testo | Significa |
|---|---|
| blocco `powershell` con righe `PS> ` | comando da eseguire nel terminale di **Windows** (PowerShell 7) |
| blocco `bash` con righe `$ ` | comando da eseguire nel terminale di **Codespaces**, Linux o macOS |
| **Windows (PowerShell)** e **Codespaces / Linux / macOS (bash)** | eseguite solo la variante del vostro ambiente. Se il comando è identico (per esempio `copilot --help` o `mvn test`), trovate un solo blocco con `PS>`, valido anche in bash |
| blocco `text` con righe `> ` | prompt o slash command da scrivere **dentro** Copilot CLI (le righe che iniziano con due spazi sono il seguito dello stesso prompt) |
| blocco `text` senza prefissi | output atteso, da confrontare: non va copiato |
| `### 1.`, `### 2.`… | i passi del lab, ognuno con **Perché**, **Dove**, il comando e **Cosa dovresti vedere** |

Ogni lab indica anche il **modulo del deck**, la **durata**, la **disponibilità** delle funzioni su GitHub.com e GHE.com, la **verifica finale**, una tabella **Se qualcosa va storto** e come recuperare se restate indietro.

I comandi importanti includono spiegazioni dei parametri e alternative da confrontare. Gli script di avvio e verifica rimangono helper facoltativi del trainer; gli hook, invece, restano esempi mirati di controllo automatico degli strumenti di Copilot.

I lab dei tre percorsi non dipendono l'uno dall'altro. All'interno di un percorso ogni lab parte dal risultato del precedente: se restate indietro, ogni lab indica il branch di recupero.

## Disponibilità su GitHub.com e GHE.com

Per ogni funzione di Copilot usata nei lab trovate se è disponibile su **GitHub.com** e su **GHE.com** (GitHub Enterprise Cloud con data residency), con la fonte ufficiale. Quando la documentazione non lo dice esplicitamente la tabella riporta **non documentato**: non lo deduciamo. Tabella completa: [Disponibilità GitHub.com / GHE.com](../docs/disponibilita-piattaforme.md).

## Dopo il workshop

Il sito resta disponibile: potete rifare i lab da soli, anche in Codespaces. Ricordatevi di [eliminare il codespace](codespaces.md#fermare-riprendere-ed-eliminare-il-codespace) quando avete finito. Percorsi di approfondimento su Microsoft Learn: [GitHub Copilot Fundamentals, parte 1](https://learn.microsoft.com/en-us/training/paths/copilot/) e [parte 2](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/).
