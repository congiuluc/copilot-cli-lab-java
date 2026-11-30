# Cheatsheet completa di GitHub Copilot CLI

**Riferimento del repository** · pubblicata anche sul sito del corso (GitHub Pages) in *Riferimenti › Cheatsheet completa Copilot CLI*. Stampabile: ogni sezione è una tabella comando → descrizione.

Tutti i comandi della CLI con una descrizione: comandi da terminale, opzioni di avvio, slash command, scorciatoie, pattern dei permessi, variabili d'ambiente e argomenti di aiuto. Per i comandi più usati nei lab, con esempi e ricette, parti dalla [cheatsheet sintetica](../corso/cheatsheet-copilot-cli.md).

> [!NOTE]
> Slash command e alias aggiornati alla **CLI 1.0.118-2**, verificati sull'aiuto della build e su `copilot help commands`. Le altre sezioni mantengono il riferimento alla versione 1.0.95 (`copilot --help`, `copilot help environment`, `copilot <comando> --help`) e al [Command reference ufficiale](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference). La CLI si aggiorna spesso: `copilot help` e `/help` restano la fonte più aggiornata.

## Disponibilità GitHub.com / GHE.com

| Ambito | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| Comandi e opzioni di Copilot CLI (funzione GA) | ✓ | ✓ tutte le funzioni GA di Copilot, CLI compresa, con la policy di data residency | [Changelog CLI GA](https://github.blog/changelog/2026-02-25-github-copilot-cli-is-now-generally-available/) · [Changelog data residency](https://github.blog/changelog/2026-04-13-copilot-data-residency-in-us-eu-and-fedramp-compliance-now-available/) |
| Funzioni sperimentali o in anteprima (`--experimental`, `/experimental`, `/search`, `--assisted-approval`) | ✓ quando abilitate | non documentato (le anteprime possono non essere disponibili fino alla GA) | [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |
| Accesso a GHE.com | — | ✓ `copilot login --host https://SUBDOMAIN.ghe.com` oppure `GH_HOST` / `COPILOT_GH_HOST` | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Gist (`--share-gist`, `/share` su gist) | ✓ | ✗ gli account EMU non possono creare gist | [Managed user accounts](https://docs.github.com/en/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/abilities-and-restrictions-of-managed-user-accounts) |

Per le singole funzioni usate nei lab vedi [Disponibilità GitHub.com / GHE.com](disponibilita-piattaforme.md).

## Indice

1. [Comandi da terminale](#1-comandi-da-terminale)
2. [Opzioni di avvio](#2-opzioni-di-avvio)
3. [Slash command](#3-slash-command)
4. [Scorciatoie da tastiera](#4-scorciatoie-da-tastiera)
5. [Pattern dei permessi](#5-pattern-dei-permessi)
6. [Variabili d'ambiente](#6-variabili-dambiente)
7. [Argomenti di aiuto](#7-argomenti-di-aiuto)

## 1. Comandi da terminale

Si scrivono nel terminale, fuori dalla sessione. Dettagli: `copilot <comando> --help`.

### Sessioni e uso

| Comando | Descrizione |
|---|---|
| `copilot` | Avvia una sessione interattiva nella cartella corrente (avviala dalla root del repository). |
| `copilot help [argomento]` | Mostra l'aiuto. Argomenti: billing, commands, config, environment, limits, logging, monitoring, permissions, providers, sandbox. |
| `copilot login` | Accesso OAuth: flusso web sul desktop, device code in SSH, Codespaces, dev container e CI. Opzioni: --host, --device-code, --web-flow, --with-token. |
| `copilot init` | Analizza il codice in sola lettura e crea .github/copilot-instructions.md con build, test, convenzioni e struttura. |
| `copilot app` | Apre l'app GitHub Copilot nella cartella corrente. |
| `copilot version` | Mostra la versione installata e controlla se esiste una versione più recente. |
| `copilot update [stable\|prerelease]` | Scarica l'ultima versione dal canale scelto (predefinito: stable). |
| `copilot completion bash\|zsh\|fish` | Genera lo script di completamento automatico di comandi e opzioni per bash, zsh o fish. |

### Configurazione

| Comando | Descrizione |
|---|---|
| `copilot config [chiave] [valore]` | Legge (solo chiave) o imposta (chiave e valore) un'impostazione in notazione puntata, per esempio footer.showQuota. |
| `copilot config --list [--json]` | Elenca le impostazioni come chiave=valore, o in JSON. |
| `copilot config --rm chiave [valore]` | Rimuove la chiave, o un solo elemento da un'impostazione a lista. |
| `copilot config … --repo \| --local` | --repo usa .github/copilot/settings.json; --local usa .github/copilot/settings.local.json; --global (predefinito) il file utente. |

### Istruzioni, skill e linguaggi

| Comando | Descrizione |
|---|---|
| `copilot instruction list [--json]` | Elenca le fonti di istruzioni (repository, cartella, personali, plugin) che una sessione qui caricherebbe. |
| `copilot skill list [--json]` | Elenca le skill disponibili raggruppate per origine (progetto, personali, plugin, cartelle aggiunte). |
| `copilot skill add <sorgente> [--project]` | Aggiunge una skill da file SKILL.md, URL o cartella; con --project la installa in .github/skills. |
| `copilot skill remove \| enable \| disable` | Rimuove una skill o una cartella di skill; abilita o disabilita una skill. |
| `copilot lsp list [--json]` | Elenca i language server configurati e le estensioni che gestiscono. |

### Server MCP

| Comando | Descrizione |
|---|---|
| `copilot mcp list [--json]` | Elenca i server MCP di tutte le origini: utente, workspace (.mcp.json, .github/mcp.json), plugin, integrati. |
| `copilot mcp get <nome>` | Mostra la configurazione di un server; --show-secrets mostra i valori mascherati, --json in JSON. |
| `copilot mcp add <nome> -- <comando>` | Aggiunge un server stdio alla configurazione utente; --env KEY=VALUE ripetibile, --tools filtra gli strumenti, --timeout in ms. |
| `copilot mcp add --transport http <nome> <url>` | Aggiunge un server HTTP o SSE; --header ripetibile per le intestazioni. |
| `copilot mcp remove \| enable \| disable <nome>` | Rimuove un server della configurazione utente; abilita o disabilita un server. |

### Plugin

| Comando | Descrizione |
|---|---|
| `copilot plugin install <sorgente>` | Installa da marketplace (plugin@marketplace), da owner/repo, da owner/repo:percorso o da URL git. |
| `copilot plugin list` | Elenca i plugin installati e quelli caricati con --plugin-dir. |
| `copilot plugin update \| uninstall` | Aggiorna o disinstalla un plugin. |
| `copilot plugin enable \| disable` | Abilita o disabilita un plugin installato. |
| `copilot plugin marketplace add \| remove \| list` | Aggiunge, rimuove o elenca i marketplace (repository con marketplace.json); awesome-copilot è incluso. |
| `copilot plugin marketplace browse \| update` | Mostra i plugin di un marketplace o aggiorna i cataloghi. |

### Automazione e strumenti avanzati

| Comando | Descrizione |
|---|---|
| `copilot workflow run <nome>` | Esegue un workflow registrato senza un turno dell'agente; --args JSON o @file, --result-file, -s, --output-format json. |
| `copilot sessions import <file.jsonl>` | Importa una sessione da JSONL; --dry-run per validare, --name e --working-directory per sovrascrivere. |
| `copilot memories import <file.jsonl>` | Importa memorie da JSONL; --dry-run, --on-conflict skip\|error. |
| `copilot sandbox ca status \| create \| trust` | Gestisce la CA del proxy che maschera le credenziali nei comandi in sandbox: stato, creazione, attendibilità nel sistema. |
| `copilot sandbox ca rotate \| remove` | Sostituisce la CA o la rimuove dall'attendibilità del sistema operativo. |

## 2. Opzioni di avvio

Si aggiungono a `copilot` (per esempio `copilot --model auto --plan`). Fonte: `copilot --help`.

### Sessione

| Opzione | Descrizione |
|---|---|
| `-i, --interactive <prompt>` | Avvia la modalità interattiva ed esegue subito il prompt. |
| `-r, --resume [valore]` | Riprende una sessione: selettore, oppure ID, ID task, prefisso o nome. |
| `--continue` | Riprende la sessione più recente. |
| `-n, --name <nome>` | Dà un nome alla nuova sessione. |
| `--session-id <id>` | Riprende una sessione o un task per ID, o fissa l'UUID di una nuova sessione. |
| `--connect [id]` | Si collega direttamente a una sessione remota. |
| `-C <cartella>` | Cambia cartella di lavoro prima di tutto il resto. |
| `--add-dir <cartella>` | Consente una cartella in più e carica le sue .github/skills e .github/agents come attendibili (ripetibile). |
| `--disallow-temp-dir` | Impedisce l'accesso automatico alla cartella temporanea di sistema. |
| `--max-ai-credits <n>` | Limite di AI credits per la sessione. |
| `--enable-memory` | Abilita la memoria in modalità prompt (disattivata per default). |

### Modello e modalità

| Opzione | Descrizione |
|---|---|
| `--model <modello>` | Sceglie il modello ('auto' per la scelta automatica). |
| `--reasoning-effort <livello>` | Profondità del ragionamento: none, minimal, low, medium, high, xhigh, max. |
| `--context <livello>` | Finestra di contesto: default o long_context. |
| `--auto-tier <profilo>` | Profilo di instradamento del modello Auto. |
| `--agent <agente>` | Usa un agente personalizzato. |
| `--mode <modalità>` | Modalità iniziale: interactive, plan, autopilot. |
| `--plan` | Parte in plan mode (con --mode autopilot approva il piano e lo implementa). |
| `--autopilot` | Parte in autopilot. |
| `--max-autopilot-continues <n>` | Numero massimo di continuazioni in autopilot (predefinito 5). |
| `--fleet` | Esegue il prompt in modalità fleet (subagenti in parallelo); con -i, -p o stdin. |
| `--experimental · --no-experimental` | Abilita o disabilita le funzioni sperimentali. |

### Modalità non interattiva (script e CI)

| Opzione | Descrizione |
|---|---|
| `-p, --prompt <testo>` | Esegue il prompt ed esce. |
| `-s, --silent` | Stampa solo la risposta, senza statistiche. |
| `--output-format text\|json` | Output testuale o JSONL (un oggetto JSON per riga). |
| `--stream on\|off` | Attiva o disattiva lo streaming. |
| `--share [percorso]` | Salva la sessione in Markdown alla fine (con -p). |
| `--share-gist` | Salva la sessione in un gist segreto alla fine (con -p). |
| `--attachment <percorso>` | Allega un file (immagine o documento) al prompt iniziale; solo con -p, ripetibile. |
| `--usage-output-file <file>` | Scrive le statistiche finali d'uso in JSON. |
| `--no-ask-user` | Disattiva le domande all'utente: l'agente lavora da solo. |

### Permessi, percorsi e URL

| Opzione | Descrizione |
|---|---|
| `--allow-tool [tool…]` | Tool consentiti senza conferma, per esempio 'shell(git:*)', 'write', 'MyMCP(tool)'. |
| `--deny-tool [tool…]` | Tool sempre negati; prevale su ogni regola allow, anche --allow-all-tools. |
| `--available-tools [tool…]` | Il modello vede solo questi tool. |
| `--excluded-tools [tool…]` | Il modello non vede questi tool. |
| `--allow-all-tools` | Nessuna conferma per i tool; necessario con -p (variabile COPILOT_ALLOW_ALL). |
| `--allow-all-paths` | Disattiva la verifica dei percorsi. |
| `--allow-url [url…] · --deny-url [url…]` | Domini o URL consentiti o negati; --deny-url prevale. |
| `--allow-all-urls` | Tutti gli URL senza conferma. |
| `--allow-all · --yolo` | Equivale a --allow-all-tools --allow-all-paths --allow-all-urls. |
| `--secret-env-vars [var…]` | Toglie le variabili da shell e server MCP e le oscura nell'output. |
| `--assisted-approval` | Fa valutare le richieste di permesso a un giudice di sicurezza (richiede --experimental). |

### Istruzioni, MCP e plugin

| Opzione | Descrizione |
|---|---|
| `--no-custom-instructions` | Non carica AGENTS.md e gli altri file di istruzioni. |
| `--plugin-dir <cartella>` | Carica un plugin da una cartella locale (ripetibile). |
| `--additional-mcp-config <json\|@file>` | Server MCP in più per questa sessione. |
| `--disable-mcp-server <nome>` | Disattiva un server MCP (ripetibile). |
| `--enable-mcp-server <nome>` | Attiva per questa esecuzione un server disattivato nelle impostazioni. |
| `--disable-builtin-mcps` | Disattiva i server MCP integrati (github-mcp-server, githubiq). |
| `--enable-all-github-mcp-tools` | Abilita tutti i tool del server MCP di GitHub. |
| `--add-github-mcp-toolset <toolset>` | Aggiunge un toolset del server MCP di GitHub ('all' per tutti). |
| `--add-github-mcp-tool <tool>` | Aggiunge un tool del server MCP di GitHub ('*' per tutti). |
| `--mcp-github-auth <server=origine>` | Invia la credenziale GitHub solo a quel server MCP e a quell'origine (HTTPS). |
| `--allow-all-mcp-server-instructions` | Include le istruzioni di inizializzazione di tutti i server MCP. |
| `--dynamic-retrieval <categoria=on\|off>` | Recupero dinamico basato su embedding (categoria: skills). |

### Remoto e integrazioni

| Opzione | Descrizione |
|---|---|
| `--remote · --no-remote` | Abilita o disabilita il controllo remoto da GitHub web e mobile. |
| `--remote-export · --no-remote-export` | Esporta la sessione in sola lettura su GitHub web e mobile, o lo impedisce. |
| `--acp` | Avvia come server Agent Client Protocol. |
| `--extension-sdk-path <cartella>` | Usa una copia locale dell'SDK per le estensioni. |

### Interfaccia, log e aggiornamenti

| Opzione | Descrizione |
|---|---|
| `--banner` | Mostra il banner di avvio. |
| `--screen-reader` | Ottimizzazioni per screen reader. |
| `--plain-diff` | Diff senza evidenziazione avanzata. |
| `--no-color` | Nessun colore (console che non li interpretano, come quella di RAD). |
| `--mouse on\|off · --no-mouse` | Supporto del mouse nello schermo alternativo. |
| `--bash-env on\|off · --no-bash-env` | Supporto di BASH_ENV per le shell bash. |
| `--no-eager-powershell-resolution` | Disattiva la risoluzione anticipata del prompt di PowerShell su Windows. |
| `--log-dir <cartella>` | Cartella dei log (predefinita ~/.copilot/logs/). |
| `--log-level <livello>` | Livello di log: none, error, warning, info, debug, all, default. |
| `--no-auto-update` | Non scarica aggiornamenti automatici. |
| `-v, --version` | Mostra la versione. |
| `-h, --help` | Aiuto. |

## 3. Slash command

Si scrivono nella sessione; digita `/` per l'elenco disponibile. Fonte: `copilot help commands` e aiuto dei singoli comandi della **CLI 1.0.118-2**. Gli alias indicati eseguono lo stesso comando; `/new` e `/clear`, `/agent` e `/agents`, `/config` e `/settings` non sono coppie di alias.

L'elenco copre i comandi integrati documentati dalla build, incluso `/code` sperimentale. Skill, plugin e comandi personalizzati aggiungono altre voci: vedi [Comandi dinamici](#comandi-dinamici). Le funzioni sperimentali possono cambiare; abilitarle con `/settings experimental on` richiede un riavvio (oppure avvia con `copilot --experimental`).

### Ambiente dell'agente

| Comando | Descrizione |
|---|---|
| `/init` | Crea o aggiorna .github/copilot-instructions.md per il repository. |
| `/agent [nome]` | Sfoglia e sceglie un agente personalizzato. |
| `/skills` (alias `/skill`) | Gestisce le skill: list, get, add, remove, reload; una skill si usa con /NOME-SKILL. |
| `/mcp` | Gestisce la configurazione dei server MCP. |
| `/plugin` | Gestisce plugin e marketplace di plugin. |

### Agenti e subagenti

| Comando | Descrizione |
|---|---|
| `/model` (alias `/models`) | Sceglie il modello della sessione ('auto' lascia scegliere a Copilot); /config model imposta il predefinito; /model plan sceglie quello per il piano. |
| `/delegate [prompt]` | Invia la sessione a GitHub: Copilot crea una pull request; --base sceglie il branch di destinazione. |
| `/fleet [prompt]` | Attiva la modalità fleet: parti indipendenti del compito eseguite in parallelo da subagenti. |
| `/autopilot [obiettivo]` (alias `/goal`) | Attiva/disattiva l'autopilot o imposta un obiettivo, con limite --max-ai-credits N. |
| `/tasks` | Mostra subagenti, shell in background e workflow disponibili, con stato e dettagli. |

### Codice

| Comando | Descrizione |
|---|---|
| `/ide` | Collega la sessione a un workspace dell'IDE. |
| `/code` | Continua la sessione in VS Code Chat (sperimentale). Non è un alias di /ide. |
| `/diff` | Rivede le modifiche nella cartella corrente, con commenti riga per riga. |
| `/pr` | Lavora sulla pull request del branch corrente (/pr create, /pr view…). |
| `/review [prompt]` | Avvia l'agente di code review sulle modifiche. |
| `/security-review [istruzioni]` | Analizza le modifiche in stage e non in stage alla ricerca di vulnerabilità; con working tree pulito analizza il diff del branch. |
| `/rubber-duck` | Chiede una critica indipendente del lavoro corrente all'agente rubber duck. |
| `/lsp` | Gestisce i language server: logs, list, test, reload, help. |
| `/terminal-setup` | Configura il terminale per andare a capo con Shift+Enter. |

### Permessi

| Comando | Descrizione |
|---|---|
| `/permissions [manual\|assisted\|allow-all\|show]` | Cambia o mostra la modalità dei permessi. |
| `/allow-all [on\|off\|show]` (alias `/yolo`) | Concede tool, percorsi e URL: solo in ambienti usa e getta. |
| `/sandbox` | Gestisce sandbox e permessi; enable/disable persistono per le nuove sessioni, salvo obblighi di policy. Aggiungi session per limitare la modifica alla sessione corrente. |
| `/add-dir <percorso>` | Consente l'accesso a una cartella e carica le sue skill e agenti .github come attendibili. |
| `/list-dirs` | Mostra le cartelle consentite e i permessi su percorsi esatti della sessione. |
| `/cwd [percorso]` (alias `/cd`) | Mostra o cambia la cartella di lavoro. |
| `/reset-allowed-tools` | Azzera le approvazioni di tool e percorsi esatti della sessione, disattiva allow-all e cancella le approvazioni salvate per questa posizione. |

### Sessione

| Comando | Descrizione |
|---|---|
| `/new` | Avvia una nuova conversazione (/new worktree in un nuovo worktree). |
| `/clear [prompt]` (alias `/reset`) | Abbandona la sessione corrente e riparte da zero. |
| `/resume` (alias `/continue`) | Passa a un'altra sessione per ID locale o cloud, ID task o nome. |
| `/rename [nome]` | Rinomina la sessione o genera un nome dalla conversazione. |
| `/fork [nome]` (alias `/branch`) | Copia la sessione in una nuova e ci passa; l'originale resta attiva in background. /fork worktree usa un nuovo worktree. |
| `/worktree` | Crea un worktree dal ramo di base e ci passa, lasciando indietro le modifiche non salvate. |
| `/move` | Sposta le modifiche non committate in un nuovo worktree e ci passa. |
| `/context` | Mostra quanti token del contesto stai usando, con una visualizzazione. |
| `/usage` | Mostra metriche e statistiche d'uso della sessione. |
| `/session` (alias `/sessions`) | Mostra e gestisce le sessioni (sottocomandi per i dettagli). |
| `/compact [focus]` | Riassume la conversazione per liberare contesto, con istruzioni facoltative. |
| `/share` (alias `/export`) | Apre le azioni di condivisione; esporta sessione o ricerca con file, html, gist, research o link. |
| `/remote` | Condivide la sessione: controllo da GitHub web e mobile o da un'altra CLI. |
| `/copy` | Copia negli appunti l'ultima risposta. |
| `/undo` (alias `/rewind`) | Sceglie un turno precedente: ripristina solo la conversazione oppure anche i file modificati da Copilot. Elimina i turni successivi e non si annulla: prima fai /fork per conservarli. |

### Aiuto e impostazioni

| Comando | Descrizione |
|---|---|
| `/help` | Mostra l'aiuto dei comandi interattivi. |
| `/changelog [summarize\|last\|since]` (alias `/release-notes`) | Mostra il changelog della CLI; summarize chiede un riassunto. |
| `/feedback` (alias `/bug`) | Segnala un problema o suggerimento come issue pubblica su GitHub oppure invia feedback privato; i log restano locali finché non li alleghi. |
| `/diagnose [prompt]` | Analizza il log della sessione corrente. |
| `/theme` | Apre il selettore dei colori; /theme <modalità> è deprecato, usa /settings theme <modalità>. |
| `/statusline` (alias `/footer`) | Configura gli elementi della barra di stato. |
| `/update [stable\|prerelease]` (alias `/upgrade`) | Aggiorna la CLI all'ultima versione del canale scelto. |
| `/version` | Mostra la versione e controlla gli aggiornamenti. |
| `/experimental` | Mostra le funzioni sperimentali; on/off sono deprecati, usa /settings experimental on oppure off. |
| `/memory` | Mostra lo stato della memoria o la attiva/disattiva. |
| `/instructions` | Mostra e attiva/disattiva i file di istruzioni caricati. |
| `/app` | Propone l'app desktop GitHub Copilot. |

### Altri comandi

| Comando | Descrizione |
|---|---|
| `/after [ritardo] [prompt]` | Pianifica una sola esecuzione nella sessione di un prompt, una skill o uno slash command pianificabile; esempio: /after 10m ricontrolla i test. |
| `/ahp` | Gestisce host e sessioni tramite Agent Host Protocol (sessions, attach, hosts, connect, status…). |
| `/ask [domanda]` (alias `/btw`) | Domanda a lato che non entra nella cronologia; senza domanda può riaprire una risposta recente in cache. |
| `/chronicle` | Strumenti e statistiche sulla cronologia delle sessioni. |
| `/collect-debug-logs` | Raccoglie i log in un .tgz locale, da condividere con GitHub previo consenso o in un gist segreto. |
| `/computer` | Mostra o attiva/disattiva Computer Use. |
| `/config [area]` | Apre la configurazione o un'area (per esempio /config mcp); gli altri argomenti funzionano come /settings. |
| `/env` | Mostra istruzioni, server MCP, skill, agenti, hook, plugin, LSP ed estensioni caricati. |
| `/environments` | Apre la gestione delle connessioni in ingresso e in uscita. |
| `/every [intervallo] [prompt]` (alias `/loop`) | Pianifica esecuzioni ricorrenti nella sessione; esempio: /every 5m controlla i test. Senza intervallo il modello decide quando rieseguire. |
| `/exit [print]` (alias `/quit`) | Esce dalla CLI; /exit print stampa la sessione all'uscita dallo schermo alternativo. |
| `/index` | Ispeziona e gestisce l'indice di ricerca condiviso del worktree (sperimentale). |
| `/keep-alive [on\|off\|busy\|durata]` (alias `/caffeinate`) | Impedisce lo standby per questa esecuzione; durata come 30m, 2h, 1d; senza argomenti mostra lo stato. |
| `/limits` | Mostra o modifica i limiti; quello di AI credits è indicativo. |
| `/login` | Accede a Copilot. |
| `/logout` | Disconnette un account aggiunto con /login e cancella le credenziali salvate; non disconnette token d'ambiente né l'accesso di gh. |
| `/user` | Gestisce gli account collegati (show, list, switch). |
| `/plan [prompt]` | Crea un piano di implementazione prima di scrivere codice. |
| `/refine` | Riscrive un prompt confuso in uno chiaro da rivedere (Ctrl+X poi /refine sul testo in corso). |
| `/research <argomento>` | Ricerca approfondita su GitHub e sul web. |
| `/restart` | Riavvia la CLI ripristinando le sessioni attive supportate. |
| `/search [testo]` (alias `/find`) | Cerca nella timeline della conversazione (sperimentale). |
| `/settings` | Apre le impostazioni o mostra, imposta, rimuove un valore; --repo/--local per il repository. |
| `/subagents` (alias `/agents`) | Configura modello e impostazioni dei subagenti, oppure li abilita/disabilita. Non seleziona un agente come /agent. |
| `/vim` | Attiva/disattiva i comandi Vim nell'input. |
| `/voice` | Gestisce la modalità voce (trascrizione con Foundry Local). |

### Comandi dinamici

| Forma | Descrizione |
|---|---|
| `/NOME-SKILL [argomenti]` | Esegue una skill disponibile; scoprila con /skills list. Non è un comando integrato uguale per tutti. |
| `/PLUGIN:SKILL [argomenti]` | Esegue una skill di un plugin; se skill e plugin hanno lo stesso nome basta /PLUGIN. |
| `/NOME-COMANDO [argomenti]` | Esegue un prompt Markdown in .claude/commands/NOME-COMANDO.md; in caso di collisione prevale il comando integrato. I file .github/prompts/*.prompt.md di VS Code non vengono caricati come slash command. |

## 4. Scorciatoie da tastiera

Fonte: [Command reference · Global shortcuts](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference).

### Nel prompt

| Tasto | Effetto |
|---|---|
| `@ FILE` | Include il contenuto di un file nel contesto. |
| `# NUMERO` | Include una issue o una pull request di GitHub. |
| `!COMANDO` | Esegue il comando nella shell locale senza passare da Copilot; non entra nel contesto. |
| `$` | Su prompt vuoto: shell interattiva vera; exit per tornare. |
| `?` | Su prompt vuoto: aiuto rapido. |
| `Shift+Enter · Alt+Enter` | Va a capo; dopo /terminal-setup anche Ctrl+Enter; oppure \ a fine riga. |

### Controllo

| Tasto | Effetto |
|---|---|
| `Esc` | Annulla l'operazione in corso; due volte interrompe il turno. |
| `Ctrl+C` | Annulla o pulisce l'input; due volte esce. |
| `Shift+Tab` | Cicla standard → plan → autopilot. |
| `Ctrl+R` | Ricerca all'indietro nei comandi digitati. |
| `Ctrl+L` | Pulisce lo schermo. |
| `Ctrl+Q` | Mette in coda un messaggio mentre l'agente lavora. |
| `Ctrl+T` | Mostra o nasconde il ragionamento. |
| `Ctrl+O` | Su prompt vuoto: espande i dettagli recenti. |
| `Ctrl+X poi /` | Esegue uno slash command senza perdere il prompt. |

Nel diff (`/diff`): frecce per muoverti, `c` commenta la riga, `Enter` invia i commenti, `b` alterna modifiche non in stage e diff del branch, `Esc` esce.

## 5. Pattern dei permessi

Usati da `--allow-tool` e `--deny-tool`. Le regole deny prevalgono sempre sulle allow, anche su `--allow-all-tools`. Fonte: `copilot help permissions`.

| Pattern | Cosa copre |
|---|---|
| `shell(comando)` | Un comando esatto; senza argomento tutti i comandi. Con :* vale come prefisso: 'shell(git:*)' vale per 'git push' ma non per 'gitea'. |
| `write(percorso)` | Creazione e modifica di file (non le redirezioni della shell). Un percorso relativo vale in ogni cartella: 'write(.env)'; uno assoluto solo lì. |
| `NomeServerMCP(tool)` | Un tool di un server MCP, o tutti i tool del server se omesso. |
| `url(dominio-o-url)` | Accesso a URL dai tool shell e web-fetch; senza argomento tutti gli URL. |

## 6. Variabili d'ambiente

Fonte: `copilot help environment`. Non scrivere mai un token in un file del repository o in un prompt.

### Accesso e host

| Variabile | Descrizione |
|---|---|
| `COPILOT_GITHUB_TOKEN · GH_TOKEN · GITHUB_TOKEN` | Token di autenticazione, in quest'ordine di precedenza (PAT fine-grained con 'Copilot Requests'; non i classici ghp_). |
| `GH_HOST` | Host GitHub per Copilot CLI e GitHub CLI, per esempio azienda.ghe.com. |
| `COPILOT_GH_HOST` | Host usato solo da Copilot CLI; prevale su GH_HOST. |
| `HTTP_PROXY · HTTPS_PROXY · NO_PROXY` | Proxy per le connessioni in uscita e host esclusi. |

### Comportamento

| Variabile | Descrizione |
|---|---|
| `COPILOT_ALLOW_ALL` | Consente tutti i tool senza conferma; il valore esatto 'true' rende anche attendibile la cartella. |
| `COPILOT_MODEL` | Modello predefinito (prevalgono --model e /model). |
| `COPILOT_AUTO_TIER` | Profilo di Auto: efficiency, balance, intelligence. |
| `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` | Cartelle aggiuntive (separate da virgola) con file di istruzioni, per esempio un AGENTS.md privato. |
| `COPILOT_HOME` | Cartella di configurazione e stato (predefinita ~/.copilot). |
| `COPILOT_EDITOR · VISUAL · EDITOR` | Editor per modificare un file, per esempio il piano. |
| `COPILOT_AUTO_UPDATE` | 'false' disattiva gli aggiornamenti automatici (già disattivati in CI). |
| `COPILOT_OFFLINE` | 'true' disattiva ogni accesso di rete; richiede un provider di modelli locale. |
| `COPILOT_MULTIPLEXER` | Forza il multiplexer rilevato: tmux, herdr, none. |
| `NO_COLOR · PLAIN_DIFF` | Nessun colore · diff senza evidenziazione. |
| `USE_BUILTIN_RIPGREP · USE_TGREP · TGREP_FILE_COUNT_THRESHOLD · USE_TGREP_WARM_START` | Motore di ricerca nel codice: ripgrep integrato o indice tgrep e relative soglie. |

### Modelli personalizzati (BYOK)

| Variabile | Descrizione |
|---|---|
| `COPILOT_PROVIDER_BASE_URL · COPILOT_PROVIDER_TYPE` | Endpoint e tipo (openai, azure, anthropic) di un provider di modelli personalizzato. |
| `COPILOT_PROVIDER_API_KEY · …_API_KEY_COMMAND · …_BEARER_TOKEN` | Credenziali del provider. |
| `COPILOT_PROVIDER_WIRE_API · …_TRANSPORT · …_AZURE_API_VERSION` | Formato API, trasporto e versione Azure. |
| `COPILOT_PROVIDER_MODEL_ID · …_WIRE_MODEL · …_MAX_PROMPT_TOKENS · …_MAX_OUTPUT_TOKENS · …_HEADERS` | Modello, limiti di token e intestazioni per il provider. |

### Monitoraggio (OpenTelemetry)

| Variabile | Descrizione |
|---|---|
| `COPILOT_OTEL_ENABLED · OTEL_EXPORTER_OTLP_ENDPOINT` | Attiva OpenTelemetry; impostare l'endpoint lo attiva da solo. |
| `COPILOT_OTEL_EXPORTER_TYPE · COPILOT_OTEL_FILE_EXPORTER_PATH · COPILOT_OTEL_SOURCE_NAME` | Tipo di esportatore, file di destinazione e nome della sorgente. |
| `OTEL_EXPORTER_OTLP_* · OTEL_SERVICE_NAME · OTEL_RESOURCE_ATTRIBUTES · OTEL_LOG_LEVEL` | Impostazioni OTLP standard (protocollo, intestazioni, certificati, servizio, attributi, log). |
| `OTEL_INSTRUMENTATION_GENAI_CAPTURE_MESSAGE_CONTENT` | Include il contenuto dei messaggi nella telemetria. |

## 7. Argomenti di aiuto

`copilot help <argomento>` approfondisce un tema.

| Argomento | Contenuto |
|---|---|
| `billing` | Uso degli AI credits. |
| `commands` | Comandi interattivi (slash command). |
| `config` | Impostazioni disponibili. |
| `environment` | Variabili d'ambiente. |
| `limits` | Limiti della sessione. |
| `logging` | Log. |
| `monitoring` | OpenTelemetry. |
| `permissions` | Permessi e pattern. |
| `providers` | Provider di modelli personalizzati (BYOK). |
| `sandbox` | Sandbox dei comandi. |

## Fonti ufficiali

- [GitHub Copilot CLI command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Installare Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli)
- [Usare Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/use-copilot-cli)
- [Programmatic reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-programmatic-reference)
- [Cartella di configurazione](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-config-dir-reference)
- [Istruzioni personalizzate per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions)
- [Plugin di Copilot CLI](https://docs.github.com/copilot/concepts/agents/copilot-cli/about-cli-plugins)
- [GitHub Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency)
