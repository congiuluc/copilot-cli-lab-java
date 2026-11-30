# Cheatsheet di GitHub Copilot CLI

Una pagina da tenere aperta (o stampata) durante i laboratori. **Slash command e alias aggiornati alla CLI 1.0.118-2**, verificati sull'aiuto della build e su `copilot help commands`. Le altre sezioni mantengono il riferimento alla **CLI 1.0.95** (`copilot help`, `copilot help permissions`) e al [riferimento ufficiale dei comandi](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference).

> [!NOTE]
> La CLI si aggiorna spesso e i comandi evolvono. Per la tua versione: `copilot version`, `copilot help`, `copilot <comando> --help`; dentro una sessione `/help` e `/changelog` (aggiungi `summarize` per un riassunto).

Questa pagina raccoglie i comandi usati nei lab e tutti gli slash command integrati documentati dalla build, con i loro alias. Anche tutti i comandi da terminale, le opzioni e le variabili d'ambiente, con una descrizione, sono nella [cheatsheet completa](../docs/cheatsheet-completa-copilot-cli.md).

Convenzioni: `PS> ` = comando PowerShell (Windows), `$ ` = comando bash (Codespaces, Linux, macOS), `> ` = testo da scrivere **dentro** Copilot. Ambiente in cloud: [Lavorare in GitHub Codespaces](codespaces.md).

## Parole chiave

| Parola | Significato in una riga |
|---|---|
| sessione | una conversazione con Copilot nel terminale, con la sua cronologia; si può riprendere |
| prompt | il testo che scrivi a Copilot: compito, vincoli, come verificare |
| contesto | ciò che il modello "vede" in quel momento: prompt, file citati, istruzioni, risultati dei tool |
| tool (strumento) | azione che l'agente può fare: leggere (`view`), cercare (`grep`, `glob`), modificare (`edit`, `create`), eseguire comandi (`bash`/`powershell`) |
| richiesta di permesso | domanda che la CLI ti fa prima di usare un tool che modifica o esegue |
| cartella attendibile (trust) | conferma, al primo avvio in una cartella, che ti fidi dei file lì dentro: serve per caricare hook, MCP e configurazioni del repository |
| slash command | comando di sessione che inizia con `/`, per esempio `/plan` o `/diff` |
| modalità | standard, plan, autopilot: si cambiano con `Shift+Tab` |
| istruzioni personalizzate | file Markdown con regole che Copilot riceve sempre (`AGENTS.md`, `copilot-instructions.md`) |
| agente personalizzato | un "ruolo" con istruzioni e tool propri (file `.agent.md`) |
| skill | una procedura con passi, script e risorse (cartella con `SKILL.md`) |
| hook | comando che la CLI esegue in un momento preciso (per esempio prima di ogni tool) e che può negarlo |
| MCP | protocollo per collegare a Copilot strumenti e dati esterni (server MCP) |

## 1. Avvio e opzioni da riga di comando

Fonte: [Command reference · Command-line options](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)

| Comando | A cosa serve | Esempio |
|---|---|---|
| `copilot` | sessione interattiva nella cartella corrente (avviala dalla **root del repository**) | `copilot` |
| `-n NOME` / `--name` | dà un nome alla nuova sessione | `copilot -n bug-103` |
| `--continue` | riprende la sessione più recente | `copilot --continue` |
| `--resume[=VALORE]` / `-r` | riprende una sessione: senza valore apre il selettore; con nome, ID o prefisso dell'ID la apre direttamente | `copilot --resume=bug-103` |
| `-i "PROMPT"` | avvia la sessione interattiva ed esegue subito il prompt | `copilot -i "Descrivi il progetto"` |
| `-p "PROMPT"` | modalità non interattiva: esegue e termina (script, CI, strumenti esterni dell'IDE) | vedi [sezione 8](#8-modalità-non-interattiva-per-script) |
| `-s` / `--silent` | con `-p`: stampa solo la risposta, senza statistiche | `copilot -p "..." -s` |
| `--plan` | parte in modalità plan (abbreviazione di `--mode plan`) | `copilot --plan` |
| `--mode MODALITÀ` | modalità iniziale: `interactive`, `plan`, `autopilot` | `copilot --mode plan` |
| `--autopilot` | parte in modalità autopilot | `copilot --autopilot` |
| `--plan --mode autopilot` | prima il piano, poi l'implementazione senza attendere la tua approvazione | solo per compiti piccoli e permessi limitati |
| `--model MODELLO` | sceglie il modello; `auto` lo lascia scegliere a Copilot | `copilot --model auto` |
| `--reasoning-effort LIVELLO` | profondità del ragionamento (`low`, `medium`, `high`…): più alto = più crediti | `copilot --reasoning-effort high` |
| `-C CARTELLA` | cambia cartella di lavoro prima di partire | `copilot -C java7-rad` |
| `--add-dir CARTELLA` | permette l'accesso a una cartella in più e carica le sue `.github/skills` e `.github/agents` come attendibili (ripetibile) | `copilot --add-dir ~/hb-privato` |
| `--agent NOME` | usa un agente personalizzato | `copilot --agent revisore-java7` |
| `--share[=PERCORSO]` | con `-p`: salva la sessione in Markdown alla fine | `--share=./revisione.md` |
| `--no-color` | niente colori (console che non li interpreta, come quella di RAD) | `copilot -p "..." -s --no-color` |
| `--output-format json` | output JSONL (un oggetto JSON per riga), per elaborarlo in uno script | `copilot -p "..." --output-format json` |
| `--no-custom-instructions` | non carica `AGENTS.md` e gli altri file di istruzioni | utile per confronti |
| `--no-ask-user` | l'agente non si ferma a fare domande (automazione) | con `-p` |
| `copilot version` · `copilot update` | versione installata · aggiornamento | |
| `copilot init` | crea o aggiorna `.github/copilot-instructions.md` | come `/init` |
| `copilot instruction list` | elenca le istruzioni che una sessione in questa cartella caricherebbe, senza aprirla | |

## 2. Accesso

Fonte: [Command reference · copilot login options](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [Installare Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli)

| Situazione | Cosa fai |
|---|---|
| primo accesso su GitHub.com | dentro la CLI: `/login`; da terminale: `copilot login` |
| enterprise su **GHE.com** (data residency) | `copilot login --host https://SUBDOMAIN.ghe.com` (sostituisci `SUBDOMAIN`) |
| Codespaces, SSH, dev container, CI | la CLI usa da sola il flusso **device code**: mostra un codice e un indirizzo (su GitHub.com `https://github.com/login/device`); apri l'indirizzo nel browser, incolla il codice e autorizza |
| forzare il flusso | `copilot login --device-code` oppure `copilot login --web-flow` |
| controllare o cambiare account | `/user` (`show`, `list`, `switch`); uscire: `/logout` |
| automazione senza browser | variabili d'ambiente, in quest'ordine di precedenza: `COPILOT_GITHUB_TOKEN`, `GH_TOKEN`, `GITHUB_TOKEN`; token supportati: personal access token *fine-grained* con permesso "Copilot Requests" (i token classici `ghp_` non sono supportati) |
| host di default | `--host` vince; altrimenti `COPILOT_GH_HOST` (solo per Copilot CLI), poi `GH_HOST` (anche per GitHub CLI), poi `https://github.com` |

> [!WARNING]
> Non scrivere mai un token in un file del repository o in un prompt. In Codespaces il `GITHUB_TOKEN` iniettato automaticamente non prevale su un account con cui hai fatto `/login`.

## 3. Scorciatoie da tastiera

Fonte: [Command reference · Global shortcuts](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)

| Tasto | Effetto |
|---|---|
| `@ FILE` | include il contenuto di un file nel contesto (`@src/.../BonificoService.java`) |
| `# NUMERO` | include una issue o una pull request di GitHub nel contesto |
| `!COMANDO` | esegue il comando nella shell locale **senza** passare da Copilot; comando e output **non** entrano nel contesto. `!` da solo su prompt vuoto apre la modalità shell (esci con `Esc`) |
| `$` | da solo su prompt vuoto: passa a una shell interattiva vera; `exit` per tornare |
| `?` | su prompt vuoto: aiuto rapido |
| `Esc` | annulla l'operazione in corso; due volte interrompe il turno dell'agente |
| `Ctrl+C` | annulla o pulisce l'input; due volte esce |
| `Shift+Tab` | cicla le modalità: standard → plan → autopilot |
| `Ctrl+R` | ricerca all'indietro nella cronologia dei comandi |
| `Ctrl+L` | pulisce lo schermo |
| `Ctrl+Q` | mette in coda un messaggio mentre l'agente lavora |
| `Ctrl+T` | mostra/nasconde il ragionamento nelle risposte |
| `Ctrl+O` | su prompt vuoto: espande i dettagli recenti nella timeline |
| `Ctrl+X` poi `/` | esegue uno slash command senza perdere il prompt che stai scrivendo |
| `Shift+Enter` · `Alt+Enter` | va a capo nel prompt (dopo `/terminal-setup` anche `Ctrl+Enter`); in alternativa termina la riga con `\` |

Nel diff (`/diff`): frecce per muoverti, `c` commenta la riga, `Enter` invia i commenti, `b` alterna modifiche non in stage e diff del branch, `Esc` esce.

## 4. Slash command

Digita `/` in sessione per l'elenco disponibile. Fonte: `copilot help commands` e aiuto dei singoli comandi della **CLI 1.0.118-2**. Gli alias indicati eseguono lo stesso comando; le altre voci raggruppate nella stessa riga sono comandi distinti.

**Sessione**

| Comando | Effetto |
|---|---|
| `/new [PROMPT]` | nuova conversazione; `/new worktree` la apre in un nuovo worktree |
| `/clear [PROMPT]` (alias `/reset`) | abbandona la sessione attuale e riparte da zero; non è un alias di `/new` |
| `/resume` (alias `/continue`) | passa a un'altra sessione (selettore, nome, ID locale/cloud o ID task) |
| `/rename [NOME]` | rinomina la sessione |
| `/fork [NOME]` (alias `/branch`) | copia la sessione e ci passa; l'originale resta attiva in background. `/fork worktree` usa un nuovo worktree |
| `/worktree` | crea un worktree dal ramo di base e ci passa, lasciando indietro le modifiche non committate |
| `/move` | sposta le modifiche non committate in un nuovo worktree e ci passa |
| `/session` (alias `/sessions`) | informazioni e gestione delle sessioni |
| `/share` (alias `/export`) | condivisione o esportazione di sessione/ricerca (file Markdown o HTML, gist, link) |
| `/remote [on\|off\|share\|unshare\|show]` | stato e controllo remoto da GitHub web e mobile |
| `/copy` | copia l'ultima risposta negli appunti |
| `/usage` | consumo della sessione |
| `/login` · `/logout` · `/user` | accesso e account |
| `/exit [print]` (alias `/quit`) | esce dalla CLI; `print` stampa la sessione all'uscita dallo schermo alternativo |
| `/restart` | riavvia la CLI ripristinando le sessioni attive supportate |

**Contesto**

| Comando | Effetto |
|---|---|
| `/context` | quanto contesto stai usando |
| `/compact [FOCUS]` | riassume la cronologia per liberare contesto (`/compact focus sui bug corretti`) |
| `/ask [DOMANDA]` (alias `/btw`) | domanda a lato, **non** aggiunta alla cronologia; può riaprire una risposta recente |
| `/add-dir PERCORSO` · `/list-dirs` | aggiunge una cartella consentita · elenca le cartelle consentite |
| `/cwd [PERCORSO]` (alias `/cd`) | mostra o cambia la cartella di lavoro |
| `/research ARGOMENTO` | ricerca approfondita su GitHub e sul web |
| `/search [TESTO]` (alias `/find`) | cerca nella timeline della conversazione (sperimentale) |
| `/index` | gestisce l'indice di ricerca condiviso del worktree (sperimentale) |
| `/chronicle` | cronologia e statistiche: standup, search, tips, cost-tips, improve, reindex |
| `/memory [on\|off\|show]` | stato e attivazione/disattivazione della memoria tra sessioni |

**Codice e revisione**

| Comando | Effetto |
|---|---|
| `/plan PROMPT` | piano di implementazione prima di scrivere codice |
| `/diff` | rivede le modifiche nella cartella corrente |
| `/review [PROMPT]` | agente di code review sulle modifiche |
| `/security-review [ISTRUZIONI]` | revisione di sicurezza delle modifiche in stage e non in stage; con working tree pulito analizza il diff del branch, non l'intero repository |
| `/rubber-duck` | critica indipendente del lavoro corrente |
| `/undo` (alias `/rewind`) | sceglie un turno precedente e ripristina solo la conversazione oppure anche i file modificati da Copilot. Elimina i turni successivi e non si annulla: prima fai `/fork` |
| `/autopilot [OBIETTIVO]` (alias `/goal`) | attiva/disattiva l'autopilot, anche con obiettivo e limite `--max-ai-credits N` |
| `/fleet [PROMPT]` | parti indipendenti del compito in parallelo con subagenti |
| `/tasks` | stato e dettagli di subagenti, shell in background e workflow disponibili |
| `/pr` | pull request del branch corrente (`/pr create`, `/pr view`…) |
| `/delegate [PROMPT]` | passa il lavoro a Copilot in the cloud, che apre una pull request |
| `/ide` | collega la sessione a un workspace dell'IDE |
| `/code` | continua la sessione in VS Code Chat (sperimentale); non è un alias di `/ide` |

**Permessi**

| Comando | Effetto |
|---|---|
| `/permissions [manual\|assisted\|allow-all\|show]` | cambia o mostra la modalità dei permessi |
| `/allow-all [on\|off\|show]` (alias `/yolo`) | concede tutto (tool, percorsi, URL): solo in ambienti usa-e-getta |
| `/reset-allowed-tools` | azzera le approvazioni di tool e percorsi esatti della sessione, disattiva allow-all e cancella le approvazioni salvate per questa posizione |
| `/sandbox` | gestisce la sandbox (`enable`, `disable`, `status`…); enable/disable persistono salvo obblighi di policy, aggiungi `session` per la sola sessione corrente |

**Personalizzazione**

| Comando | Effetto |
|---|---|
| `/init` | crea o aggiorna `.github/copilot-instructions.md` |
| `/instructions` | mostra e attiva/disattiva i file di istruzioni caricati |
| `/env` | tutto ciò che è caricato: istruzioni, MCP, skill, agenti, hook, plugin |
| `/agent [NOME]` | sfoglia e sceglie un agente personalizzato |
| `/subagents` (alias `/agents`) | configura modello e impostazioni dei subagenti o li abilita/disabilita; non è `/agent` |
| `/skills` (alias `/skill`) | gestisce le skill (list, get, add, remove, reload); una skill si usa con `/NOME-SKILL` |
| `/mcp` | gestisce i server MCP |
| `/plugin` | gestisce i plugin |
| `/model` (alias `/models`) | sceglie il modello della sessione; `/model plan` quello per il piano |
| `/config [AREA]` | apre la configurazione o un'area (`/config mcp`); gli altri argomenti funzionano come `/settings` |
| `/settings` | impostazioni (`--repo` per quelle di repository) |
| `/theme` | selettore colori; `/theme MODALITÀ` è deprecato, usa `/settings theme MODALITÀ` |
| `/statusline` (alias `/footer`) | configura gli elementi della barra di stato |
| `/lsp` | language server: logs, list, test, reload, help |
| `/terminal-setup` | abilita l'input su più righe nel terminale |
| `/vim` | attiva/disattiva Vim nell'input |
| `/voice [on\|off\|models\|devices]` | dettatura con Foundry Local |
| `/computer [on\|off\|show]` | stato e attivazione/disattivazione di Computer Use |
| `/app` | propone l'app desktop GitHub Copilot |
| `/refine [TESTO]` | riscrive un prompt confuso per fartelo rivedere; `Ctrl+X` poi `/` e `/refine` lavora sull'input corrente |

**Pianificazione e connessioni**

| Comando | Effetto |
|---|---|
| `/after [RITARDO] [PROMPT]` | una sola esecuzione nella sessione; esempio: `/after 10m ricontrolla i test` |
| `/every [INTERVALLO] [PROMPT]` (alias `/loop`) | esecuzioni ricorrenti nella sessione; esempio: `/every 5m controlla i test`; senza intervallo decide il modello |
| `/keep-alive [on\|off\|busy\|DURATA]` (alias `/caffeinate`) | impedisce lo standby per questa esecuzione; durata come `30m`, `2h`, `1d`; senza argomenti mostra lo stato |
| `/limits` | mostra o modifica i limiti della sessione; quello di AI credits è indicativo |
| `/ahp` | gestisce host e sessioni tramite Agent Host Protocol (sessions, attach, hosts, connect, status…) |
| `/environments` | gestione delle connessioni in ingresso e in uscita |

**Aiuto**

| Comando | Effetto |
|---|---|
| `/help` | aiuto sui comandi interattivi |
| `/changelog [summarize\|last\|since]` (alias `/release-notes`) | novità delle versioni della CLI |
| `/version` | versione e verifica aggiornamenti |
| `/update [stable\|prerelease]` (alias `/upgrade`) | aggiorna la CLI |
| `/feedback` (alias `/bug`) | issue pubblica o feedback privato; i log non vengono caricati automaticamente |
| `/diagnose` | analizza il log della sessione corrente |
| `/collect-debug-logs` | raccoglie log in un .tgz locale, da condividere previo consenso o in un gist segreto |
| `/experimental` | mostra le funzioni sperimentali; on/off sono deprecati, usa `/settings experimental on` oppure `off` |

Le funzioni **sperimentali** possono cambiare: `/settings experimental on` richiede un riavvio, oppure avvia con `copilot --experimental`. `/logout` cancella le credenziali di un account aggiunto con `/login`, non i token d'ambiente né l'accesso di `gh`.

**Comandi dinamici**: `/NOME-SKILL [ARGOMENTI]` esegue una skill disponibile (`/skills list`); `/PLUGIN:SKILL` una skill di plugin (basta `/PLUGIN` se i nomi coincidono). Un file `.claude/commands/NOME.md` aggiunge `/NOME`; in caso di collisione prevale il comando integrato. I prompt VS Code `.github/prompts/*.prompt.md` non vengono caricati come slash command. Queste voci dipendono dall'ambiente e si aggiungono all'elenco integrato.

## 5. Modalità

`Shift+Tab` cicla: **standard → plan → autopilot**. Fonte: [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [GitHub Copilot CLI (concetti)](https://docs.github.com/en/copilot/concepts/copilot-surfaces/copilot-cli)

| Modalità | Cosa fa | Come ci entri | Quando |
|---|---|---|---|
| standard | chiede, risponde, modifica file ed esegue comandi chiedendo i permessi | `copilot` | lavoro quotidiano, passo per passo |
| plan | analizza, fa domande e scrive un piano; le modifiche ai file del progetto sono bloccate (è una rete di sicurezza, non una garanzia assoluta) | `Shift+Tab`, `/plan PROMPT`, `copilot --plan` | prima di ogni modifica su più file |
| autopilot | continua da solo fino al completamento del compito | `Shift+Tab`, `/autopilot`, `copilot --autopilot` | compiti piccoli e ben definiti, con permessi già limitati |

## 6. Permessi

Fonte: `copilot help permissions` (1.0.95) · [Command reference · Permission approval responses](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [GitHub Copilot CLI · Allowed tools](https://docs.github.com/en/copilot/concepts/copilot-surfaces/copilot-cli)

**Quando la CLI chiede un permesso** le scelte tipiche sono:

| Scelta | Tasto | Effetto |
|---|---|---|
| Sì (una volta) | `y` | consente solo questa richiesta |
| Sì per il resto della sessione | `!` | consente tutte le richieste simili fino alla fine della sessione: se approvi `rm` per la sessione, Copilot può eseguire **qualsiasi** `rm` |
| No, e di' a Copilot cosa fare invece | `n` / `Esc` | nega e ti lascia scrivere come procedere |
| No per il resto della sessione | `#` | nega tutte le richieste simili |
| Dettagli | `?` | mostra cosa verrebbe eseguito |

Nella finestra completa puoi anche salvare l'approvazione per **questa cartella** (resta su disco) o **sempre** (file di configurazione).

**Regole da riga di comando** (forma `tipo(argomento)`):

| Regola | Esempio | Effetto |
|---|---|---|
| `--allow-tool` | `--allow-tool='shell(git:*)'` | tutti i comandi `git` senza conferma (`:*` = prefisso: vale per `git push`, non per `gitea`) |
| `--deny-tool` | `--deny-tool='shell(git push)'` | `git push` sempre negato |
| | `--allow-tool='write'` | tutte le modifiche ai file (non i comandi shell) senza conferma |
| | `--deny-tool='write(pom.xml)'` | nessuna modifica a file di nome `pom.xml` |
| | `--allow-tool='url(https://*.github.com)'` | accesso agli URL indicati |
| | `--allow-tool='MyMCP(create_issue)'` | uno strumento di un server MCP |
| `--allow-url` · `--deny-url` | `--allow-url=learn.microsoft.com` | domini consentiti/negati; senza protocollo vale `https://`; `--deny-url` prevale |
| `--available-tools` | `--available-tools='view,grep,glob'` | il modello vede **solo** questi tool (sola lettura) |
| `--excluded-tools` | `--excluded-tools='bash,powershell'` | toglie questi tool, gli altri restano |
| `--secret-env-vars` | `--secret-env-vars=NOME_VAR` | rimuove la variabile da shell e server MCP e la oscura nell'output |
| `--allow-all-tools` | | nessuna conferma per i tool (necessario in `-p` se non concedi i tool uno per uno) |
| `--allow-all` · `--yolo` | | equivale a `--allow-all-tools --allow-all-paths --allow-all-urls` |

- **Le regole deny vincono sempre** sulle allow, anche su `--allow-all-tools`.
- `--available-tools`/`--excluded-tools` decidono quali tool il modello **vede**; `--allow-tool`/`--deny-tool` decidono quali **chiedono conferma**.
- **Percorsi**: di default l'accesso ai file è limitato alla cartella corrente, alle sue sottocartelle e alla cartella temporanea di sistema. Per allargare: `--add-dir` o `/add-dir`; per togliere il controllo: `--allow-all-paths` (sconsigliato); per escludere la cartella temporanea: `--disallow-temp-dir`.
- I comandi di sola lettura come `cat` e `ls` vengono approvati automaticamente.

## 7. File di personalizzazione

Fonte: [Custom instructions per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) · [Agenti personalizzati](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/create-custom-agents-for-cli) · [Skill](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-skills) · [Hooks](https://docs.github.com/en/copilot/reference/hooks-reference) · [MCP](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-mcp-servers) · [Cartella di configurazione](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-config-dir-reference)

| File | Ambito | Nota |
|---|---|---|
| `.github/copilot-instructions.md` | tutto il repository | si genera con `/init` o `copilot init` |
| `.github/instructions/**/*.instructions.md` | solo i file che corrispondono a `applyTo` | intestazione `---` / `applyTo: "java7-rad/**"` / `---`; più pattern separati da virgola |
| `AGENTS.md` | root del repository, cartella corrente, cartelle intermedie e cartelle dei file su cui Copilot lavora | anche `CLAUDE.md` e `GEMINI.md` |
| `~/.copilot/copilot-instructions.md` · `~/.copilot/instructions/` | personali, per tutti i repository | |
| `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` | cartelle aggiuntive (separate da virgola) con `AGENTS.md` e `*.instructions.md` | utile per istruzioni private fuori dal repository |
| `.github/agents/NOME.agent.md` · `~/.copilot/agents/` | agenti di progetto · personali | si usano con `/agent` o `--agent NOME` |
| `.github/skills/NOME/SKILL.md` · `~/.copilot/skills/` | skill di progetto · personali | `name` e `description` obbligatori nell'intestazione |
| `.github/hooks/*.json` | hook del repository | `preToolUse` riceve `toolName` e `toolArgs`; un comando che esce con codice ≠ 0 **nega** il tool; un timeout lo lascia passare |
| `.mcp.json` (o `.github/mcp.json`) · `~/.copilot/mcp-config.json` | server MCP del workspace · dell'utente | quelli del workspace richiedono la cartella attendibile |
| `.github/copilot/settings.json` · `settings.local.json` | impostazioni di repository (condivise · personali) | `copilot config --repo --list`, `/settings --repo` |

Controlli rapidi: `copilot instruction list` (da terminale), `/instructions` e `/env` (in sessione). Le modifiche ai file di istruzioni valgono dalla sessione successiva: `/new`, oppure esci e riprendi con `copilot --continue`.

## 8. Modalità non interattiva per script

Fonte: [Running Copilot CLI programmatically](https://docs.github.com/en/copilot/how-tos/copilot-cli/automate-copilot-cli/run-cli-programmatically) · [Programmatic reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-programmatic-reference)

In modalità `-p` nessuno può rispondere alle richieste di permesso: concedi in anticipo **solo** ciò che serve. La CLI termina con codice diverso da 0 se l'esecuzione è interrotta o la risposta finale è vuota.

**Windows (PowerShell)**

```powershell
PS> copilot -p "Riassumi in 5 righe cosa fa @src/main/java/it/workshop/banca/servizi/BonificoService.java" -s --available-tools='view,grep,glob' --allow-all-tools
PS> copilot -p "Scrivi un messaggio di commit per le modifiche in stage" -s --allow-tool='shell(git:*)' --deny-tool='shell(git push)'
PS> copilot -p "Elenca i TODO del progetto con file e riga" --output-format json --available-tools='view,grep,glob' --allow-all-tools > todo.jsonl
PS> copilot -p "Rivedi le modifiche non committate e segnala i rischi" --allow-tool='shell(git:*)' --share=./revisione.md
PS> if ($LASTEXITCODE -ne 0) { Write-Host "Copilot non ha completato il compito" }
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot -p 'Riassumi in 5 righe cosa fa @src/main/java/it/workshop/banca/servizi/BonificoService.java' -s --available-tools='view,grep,glob' --allow-all-tools
$ messaggio=$(copilot -p 'Scrivi un messaggio di commit per le modifiche in stage' -s --allow-tool='shell(git:*)' --deny-tool='shell(git push)')
$ copilot -p 'Elenca i TODO del progetto con file e riga' --output-format json --available-tools='view,grep,glob' --allow-all-tools > todo.jsonl
$ copilot -p 'Rivedi le modifiche non committate e segnala i rischi' --allow-tool='shell(git:*)' --share=./revisione.md || echo "Copilot non ha completato il compito"
```

> [!TIP]
> In bash usa gli apici singoli attorno al prompt per evitare che la shell interpreti `$`, `!` e simili. Il repository contiene esempi pronti in `scripts/copilot/` (`.ps1` e `.sh`).

## 9. Ricette per il workshop

**Capire un codebase senza rischi** (sola lettura)

```text
> Descrivi l'architettura di questo progetto: moduli, dipendenze, come si compila e come si testa. Non modificare file.
> Traccia il percorso di un bonifico partendo da @src/main/java/it/workshop/banca/servizi/BonificoService.java fino al repository.
```

Per garantire la sola lettura avvia la CLI così: `copilot --available-tools='view,grep,glob'`.

**Piano prima del codice**

```text
> /plan Implementa @docs/richieste/FR-001-estratto-conto.md in EstrattoContoService. Non modificare i test. Verifica: ./scripts/verifica-lab.sh 2
```

Correggi il piano finché ti convince, poi approvalo. Da terminale: `copilot --plan`.

**Rivedere il diff prima del commit**

```text
> /diff
> /review controlla che nessun importo usi double
> !git diff --stat
```

**Annullare**: `/rewind` (alias di `/undo`) fa scegliere un turno precedente e se ripristinare solo la conversazione oppure anche i file modificati da Copilot. Non annulla ciò che è uscito dal tuo computer (un push, una chiamata a un servizio): per questo nega `shell(git push)`. Elimina i turni successivi e non si annulla: prima di una prova rischiosa fai `/fork`.

**Lavorare in sola lettura o con permessi minimi**

**Windows (PowerShell)**

```powershell
PS> copilot --available-tools='view,grep,glob'
PS> copilot --allow-tool='shell(mvn:*)' --deny-tool='shell(git push)' --deny-tool='write(pom.xml)'
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot --available-tools='view,grep,glob'
$ copilot --allow-tool='shell(mvn:*)' --deny-tool='shell(git push)' --deny-tool='write(pom.xml)'
```

**Java 7 (percorso B)**: metti il vincolo in un file di istruzioni con `applyTo: "java7-rad/**"` e ripetilo nel prompt quando conta.

```text
> Solo Java 7: niente lambda, method reference, stream, java.time, Optional, String.join, Map.getOrDefault, metodi default.
  Proponi la modifica, mostrami il diff e verifica con ./scripts/verifica-lab-j7.sh 3
```

Le istruzioni sono una **richiesta** al modello; la build (Animal Sniffer) e l'hook `guardia-java7` sono le **verifiche**. Elenco completo dei costrutti: [docs/java7-vincoli.md](../docs/java7-vincoli.md).

## 10. Disponibilità GitHub.com / GHE.com

Legenda: ✓ documentato · ✗ documentato come non disponibile · "non documentato" = la documentazione non lo dice (non lo deduciamo). Tabella completa del corso: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md).

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| Copilot CLI | ✓ | ✓ tutte le funzioni GA di Copilot sono supportate con la data residency; servono versioni della CLI del 2025 o successive | [GitHub Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency) |
| Accesso `copilot login` | ✓ | ✓ con `--host https://SUBDOMAIN.ghe.com` | [Command reference · login](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Flusso device code (Codespaces, SSH) | ✓ | non documentato | [Command reference · login](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| `GH_HOST` / `COPILOT_GH_HOST` | ✓ | ✓ `GH_HOST` va impostato sull'host GHE.com | [Command reference · Environment variables](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Accesso con Microsoft Entra | ✓ solo Windows e macOS | non documentato | [Installare Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli) |
| Scorciatoie, `/plan`, `/diff`, `/review`, `/rewind`, `/context`, sessioni | ✓ | ✓ (funzioni della CLI GA) | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency) |
| `#NUMERO` (issue e PR nel contesto) | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Scelta del modello `/model`, `--model` | ✓ | ✓ solo i modelli certificati per la regione se la policy di data residency è attiva (+10% di crediti) | [Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency) |
| Permessi `--allow-tool`/`--deny-tool`, `--available-tools`, `--secret-env-vars` | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Sandbox locale `/sandbox` | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Modalità `-p`, `--output-format json`, `--share` su file | ✓ | ✓ (funzioni della CLI GA) | [Programmatic reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-programmatic-reference) |
| `--share-gist`, `/share gist` | ✓ | ✗ i gist non sono disponibili su GHE.com | [Running Copilot CLI programmatically](https://docs.github.com/en/copilot/how-tos/copilot-cli/automate-copilot-cli/run-cli-programmatically) · [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |
| Istruzioni, agenti, skill, hook, MCP | ✓ | ✓ (funzioni della CLI GA) | [Custom instructions](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) · [Hooks](https://docs.github.com/en/copilot/reference/hooks-reference) · [Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency) |
| `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` | ✓ | non documentato | [Custom instructions](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) |
| `/delegate` (Copilot cloud agent) | ✓ | ✓ cloud agent supportato con la data residency | [Changelog data residency](https://github.blog/changelog/2026-04-13-copilot-data-residency-in-us-eu-and-fedramp-compliance-now-available/) |
| `/remote` | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Funzioni in anteprima (preview) | ✓ | possono non essere disponibili fino alla GA | [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |
| GitHub Codespaces | ✓ | ✓ in tutte le regioni di data residency | [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |

Ultimo controllo delle fonti: 29/11/2026.

## Fonti ufficiali

- [GitHub Copilot CLI command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [Programmatic reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-programmatic-reference) · [Configuration directory](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-config-dir-reference)
- [Installare Copilot CLI](https://docs.github.com/copilot/how-tos/set-up/install-copilot-cli) · [GitHub Copilot CLI (concetti, sicurezza, permessi)](https://docs.github.com/en/copilot/concepts/copilot-surfaces/copilot-cli)
- Microsoft Learn: [GitHub Copilot Fundamentals, parte 1](https://learn.microsoft.com/en-us/training/paths/copilot/) · [parte 2](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)
