# Esempi di personalizzazione per Copilot CLI

Questi esempi completano il [Lab 5](../labs/05-automazione-e-personalizzazione.md) e il [Lab J7-5](../labs/java7-rad/05-agenti-skill-e-rad.md). I file sono nel repository, ma **non sono attivi automaticamente**: la cartella `lab-assets/esempi/github/` non è una cartella `.github/` riconosciuta dalla CLI e il plugin si carica solo quando lo scegli.

## Quale strumento usare?

| Esempio | File da leggere | Quando usarlo |
|---|---|---|
| Istruzioni | [servizi-banca.instructions.md](../lab-assets/esempi/github/instructions/servizi-banca.instructions.md) | dare regole di dominio ai file dei servizi Java del percorso A |
| Agente | [analista-bonifici.agent.md](../lab-assets/esempi/plugin-banca-demo/com.github.copilot/agents/analista-bonifici.agent.md) | analizzare i bonifici del percorso A in sola lettura |
| Skill | [diagnosi-test/SKILL.md](../lab-assets/esempi/plugin-banca-demo/skills/diagnosi-test/SKILL.md) | seguire una procedura per diagnosticare un test nei percorsi A e B |
| Hook | [conferma-shell.json](../lab-assets/esempi/github/hooks/conferma-shell.json) | chiedere conferma prima di un tool shell proposto dall'agente |
| Plugin | [plugin.json](../lab-assets/esempi/plugin-banca-demo/plugin.json) | caricare insieme l'agente e la skill, senza copiarli |

Gli esempi originali di [Lab 5](../lab-assets/README.md), [percorso B](../lab-assets/java7/README.md) e [percorso C](../lab-assets/react/README.md) restano disponibili: comprendono anche un revisore di sicurezza, un revisore Java 7, un revisore React, skill JUnit 4, di verifica manuale e di test con Testing Library, hook più articolati e un server MCP Playwright.

Puoi provare le sezioni indipendentemente; tutti i comandi partono dalla **root del repository**. Apri i file prima di attivarli e, prima di ogni copia, verifica che il file di destinazione non esista già: per esempio `Test-Path .github\agents\analista-bonifici.agent.md` in PowerShell oppure `test -e .github/agents/analista-bonifici.agent.md && echo "Il file esiste"` in bash. Non sovrascrivere personalizzazioni tue o del team; `git status --short` da solo non segnala i file già tracciati senza modifiche. Riavvia Copilot dopo aver copiato o rimosso un file. Le policy dell'organizzazione e la fiducia nella cartella possono limitare le personalizzazioni disponibili.

## 1. Istruzioni: regole per i servizi

Il file contiene questo frontmatter:

```yaml
---
description: Regole di dominio per i servizi Java della Banca Demo.
applyTo: "src/main/java/it/workshop/banca/servizi/**/*.java"
---
```

`description` descrive la regola; `applyTo` è un **glob**, non un'espressione regolare: `**` comprende anche sottocartelle e `*.java` seleziona i file Java. La CLI applica il contenuto quando lavora su file corrispondenti, non a tutti i file del repository. Per regole generali puoi invece usare `.github/copilot-instructions.md`; per altri esempi di istruzioni mirate vedi [test Java](../lab-assets/lab5/github/instructions/test-java.instructions.md) e [Java 7](../lab-assets/java7/github/instructions/java7.instructions.md).

**Attivazione — PowerShell**

```powershell
PS> New-Item -ItemType Directory -Force .github\instructions | Out-Null
PS> Copy-Item lab-assets\esempi\github\instructions\servizi-banca.instructions.md .github\instructions\
PS> copilot instruction list
```

**Attivazione — bash**

```bash
$ mkdir -p .github/instructions
$ cp lab-assets/esempi/github/instructions/servizi-banca.instructions.md .github/instructions/
$ copilot instruction list
```

Controlla che l'elenco includa `.github/instructions/servizi-banca.instructions.md`; `copilot instruction list --json` è l'alternativa leggibile da una pipeline. In una nuova sessione `copilot`, `/instructions` mostra i file rilevati; prova:

```text
> Spiega come src/main/java/it/workshop/banca/servizi/CalcolatoreCommissioni.java
  arrotonda le commissioni. Confrontalo con docs/dominio.md, senza modificare file.
```

Confronta la risposta con le regole del file. La presenza nell'elenco indica che l'istruzione è stata trovata, **non** che la risposta sia corretta o che la regola sia stata rispettata: verifica sempre il risultato.

## 2. Agente: un ruolo in sola lettura

L'agente ha istruzioni proprie e questa intestazione:

```yaml
---
name: analista-bonifici
description: Analizza in sola lettura il flusso dei bonifici e confronta codice, test e regole della Banca Demo.
tools: ["read", "search"]
---
```

`name` identifica il ruolo; `description` ne spiega lo scopo; `tools` espone lettura e ricerca, non modifica o shell. Il prompt dell'agente richiede evidenze e distingue i fatti dalle ipotesi: anche un'analisi di sola lettura va verificata.

**Attivazione — PowerShell**

```powershell
PS> New-Item -ItemType Directory -Force .github\agents | Out-Null
PS> Copy-Item lab-assets\esempi\plugin-banca-demo\com.github.copilot\agents\analista-bonifici.agent.md .github\agents\
PS> copilot
```

**Attivazione — bash**

```bash
$ mkdir -p .github/agents
$ cp lab-assets/esempi/plugin-banca-demo/com.github.copilot/agents/analista-bonifici.agent.md .github/agents/
$ copilot
```

Nel prompt di Copilot:

```text
> /agent
> /agent analista-bonifici
> Come viene verificato che il saldo copra importo e commissione?
  Confronta codice, test e docs/dominio.md; cita file e righe.
```

`/agent` mostra il selettore; `/agent analista-bonifici` sceglie il ruolo. In alternativa avvia una sessione già specializzata con `copilot --agent analista-bonifici`. Dovresti ricevere flusso, evidenze e punti da verificare, non modifiche ai file. `--agent` sceglie il ruolo; non sostituisce la valutazione dei permessi.

## 3. Skill: una procedura riutilizzabile

La skill `diagnosi-test` descrive **quando** usarla e come distinguere asserzioni fallite, errori nel test, test saltati, test non inclusi ed errori della build prima dei test. Chiede evidenze e propone un comando mirato senza eseguirlo automaticamente.

**Attivazione — PowerShell**

```powershell
PS> New-Item -ItemType Directory -Force .github\skills\diagnosi-test | Out-Null
PS> Copy-Item lab-assets\esempi\plugin-banca-demo\skills\diagnosi-test\SKILL.md .github\skills\diagnosi-test\
PS> copilot skill list
```

**Attivazione — bash**

```bash
$ mkdir -p .github/skills/diagnosi-test
$ cp lab-assets/esempi/plugin-banca-demo/skills/diagnosi-test/SKILL.md .github/skills/diagnosi-test/
$ copilot skill list
```

In una nuova sessione usa `/skills` per controllare che `diagnosi-test` compaia; poi prova un caso per il percorso A:

```text
> /diagnosi-test Perché EstrattoContoServiceTest può risultare saltato?
  Non ho un log di esecuzione: cita il test e proponi una verifica, senza modificare file.
```

La risposta dovrebbe distinguere la condizione osservabile nel codice da un'esecuzione non verificata e spiegare `-Dlab2=true`. Prova anche, nel percorso B:

```text
> /diagnosi-test Come posso verificare FeedbackDistintaDAOTest e controllare
  la compatibilità con le API Java 7? Non eseguire comandi.
```

La proposta dovrebbe usare il `pom.xml` di `java7-rad` e spiegare che `verify` raggiunge Animal Sniffer, mentre `test` da solo non lo fa. I test di accettazione FR-J7-01 richiedono anche `-Dj7lab6=true` e sono in una cartella non inclusa senza quel profilo.

`/diagnosi-test` richiama esplicitamente la skill; puoi anche descrivere il problema in linguaggio naturale e lasciare che Copilot scelga se usarla. `copilot help skills` spiega scoperta e alternative; `/skills reload` ricarica le skill nella sessione.

## 4. Hook: chiedere conferma per i tool shell

L'hook usa `preToolUse`, cioè interviene **prima** che Copilot esegua un tool. In `conferma-shell.json`:

- `matcher: "bash|powershell"` seleziona i **nomi dei tool**, non il testo del comando;
- `bash` e `powershell` producono lo stesso JSON con `permissionDecision: "ask"`;
- `permissionDecisionReason` spiega il motivo; `timeoutSec: 5` è il limite in secondi.

Non serve uno script esterno: l'esempio chiede conferma per **ogni** tool shell intercettato, senza analizzare i comandi. Non è un rilevatore di comandi pericolosi.

**Attivazione — PowerShell**

```powershell
PS> New-Item -ItemType Directory -Force .github\hooks | Out-Null
PS> Copy-Item lab-assets\esempi\github\hooks\conferma-shell.json .github\hooks\
PS> copilot --allow-tool='shell(git status)'
```

**Attivazione — bash**

```bash
$ mkdir -p .github/hooks
$ cp lab-assets/esempi/github/hooks/conferma-shell.json .github/hooks/
$ copilot --allow-tool='shell(git status)'
```

`--allow-tool` preapprova il solo `git status` nel normale sistema dei permessi; `preToolUse` interviene prima dell'esecuzione. In una sessione interattiva avviata in una cartella attendibile, chiedi:

```text
> Esegui solo git status --short e riassumi il risultato, senza modificare file.
```

Se Copilot invoca il tool shell e l'hook è caricato, dovrebbe comparire una richiesta di conferma nonostante la regola di permesso; controlla il comando effettivo prima di rispondere. Se Copilot non invoca il tool, non hai osservato l'hook. Gli hook già presenti possono aggiungere altri controlli o negare la chiamata. Esci con `/exit`; se non vuoi mantenere la conferma per tutte le successive chiamate shell, rimuovi la copia dell'hook come indicato sotto.

> [!WARNING]
> L'hook non intercetta i comandi eseguiti direttamente dall'utente nella propria shell o con `!` nella CLI, né altri tool non corrispondenti al matcher. In `-p`, autopilot o altre modalità senza conferma interattiva, `ask` può negare la chiamata. Per un `preToolUse` di tipo comando un errore o un'uscita non zero nega il tool, ma un timeout lascia proseguire il normale controllo dei permessi. Non considerare questo esempio una barriera di sicurezza completa.

Per confrontarlo con un controllo che analizza il comando, leggi [sicurezza.json](../lab-assets/lab5/github/hooks/sicurezza.json) e gli script associati nel Lab 5. Per i dettagli di eventi e decisioni consulta la [referenza ufficiale degli hook](https://docs.github.com/en/copilot/reference/hooks-reference).

## 5. Plugin: carica agente e skill insieme

Il plugin segue **Agent Plugins 1.0**:

```text
lab-assets/esempi/plugin-banca-demo/
├── plugin.json
├── com.github.copilot/agents/analista-bonifici.agent.md
└── skills/diagnosi-test/SKILL.md
```

Nel [manifest](../lab-assets/esempi/plugin-banca-demo/plugin.json), `$schema` identifica il formato, `name` dà il nome `banca-demo`, `version` identifica la versione e `description` ne descrive lo scopo. La skill si trova nella posizione portabile `skills/`; l'agente è un componente specifico della CLI Copilot in `com.github.copilot/agents/`.

Prima di provare il plugin, se hai copiato l'agente e la skill nelle sezioni 2 e 3, rimuovi **solo quelle copie** seguendo la sezione «Rimuovi solo ciò che hai aggiunto», oppure usa un'altra copia pulita del repository. Altrimenti i componenti locali con lo stesso nome possono avere precedenza e l'elenco della skill può mostrare un'origine diversa da plugin.

**Prova temporanea dal terminale — PowerShell**

```powershell
PS> copilot --plugin-dir .\lab-assets\esempi\plugin-banca-demo plugin list
PS> copilot --plugin-dir .\lab-assets\esempi\plugin-banca-demo skill list
PS> copilot --plugin-dir .\lab-assets\esempi\plugin-banca-demo
```

**Prova temporanea dal terminale — bash**

```bash
$ copilot --plugin-dir ./lab-assets/esempi/plugin-banca-demo plugin list
$ copilot --plugin-dir ./lab-assets/esempi/plugin-banca-demo skill list
$ copilot --plugin-dir ./lab-assets/esempi/plugin-banca-demo
```

I primi due comandi dovrebbero elencare rispettivamente `banca-demo` e `diagnosi-test` con origine plugin; aggiungi `--json` dopo `list` per un output strutturato. Il terzo apre una sessione: al suo interno prova `/agent` e `/skills`, quindi:

```text
> /agent banca-demo:analista-bonifici
> Descrivi il flusso di un giroconto, citando codice e test.
> /banca-demo:diagnosi-test Perché EstrattoContoServiceTest può risultare saltato?
  Non ho un log di esecuzione: non modificare file.
```

La skill del plugin usa normalmente il prefisso `/banca-demo:`; l'agente usa il nome `banca-demo:analista-bonifici`. Per il percorso B usa la skill con il secondo prompt della sezione 3: l'agente del plugin riguarda invece i bonifici del percorso A.

`--plugin-dir` carica la cartella **solo per quel processo**, senza installare il plugin: ripeti l'opzione a ogni avvio; esci con `/exit` e non passarla più per terminare la prova. Anche personalizzazioni personali con lo stesso nome possono avere precedenza sui componenti del plugin.

**Alternativa persistente:** `copilot plugin install` memorizza una copia per le sessioni successive. La [documentazione ufficiale](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/plugins-creating) descrive l'installazione da percorso locale; il supporto può dipendere dalla versione. Se la tua CLI lo supporta, e **dopo aver verificato con `copilot plugin list` che `banca-demo` non sia già installato**, puoi provare:

```powershell
PS> copilot plugin install ./lab-assets/esempi/plugin-banca-demo
PS> copilot plugin list
PS> copilot plugin uninstall banca-demo
```

Le stesse righe funzionano in bash. L'ultimo comando rimuove la copia installata, non la cartella sorgente; non usarlo per disinstallare un plugin preesistente. Se modifichi i file sorgente dopo l'installazione devi reinstallare la copia in cache. Controlla `copilot plugin install --help`: se il percorso locale viene rifiutato, usa `--plugin-dir` oppure aggiorna la CLI secondo le policy del tuo ambiente.

Un plugin può contenere anche hook e configurazioni MCP: prima di installarne uno, esamina manifest e contenuto e valuta l'origine. Montare un plugin non equivale a installarlo persistentemente.

## Rimuovi solo ciò che hai aggiunto

Esci da Copilot con `/exit`. Se hai copiato i file delle sezioni 1–4, controlla `git status --short` e rimuovi **solo** quelli creati per questo esercizio; conserva eventuali modifiche che vuoi tenere. Non cancellare configurazioni preesistenti.

**PowerShell**

```powershell
PS> Remove-Item .github\instructions\servizi-banca.instructions.md
PS> Remove-Item .github\agents\analista-bonifici.agent.md
PS> Remove-Item .github\skills\diagnosi-test\SKILL.md
PS> Remove-Item .github\hooks\conferma-shell.json
```

**bash**

```bash
$ rm .github/instructions/servizi-banca.instructions.md
$ rm .github/agents/analista-bonifici.agent.md
$ rm .github/skills/diagnosi-test/SKILL.md
$ rm .github/hooks/conferma-shell.json
```

Esegui solo le righe relative ai file che hai effettivamente copiato. Le directory vuote possono restare. Riavvia Copilot e usa `copilot instruction list`, `copilot skill list`, `/agent` e `/env` per confrontare ciò che è ancora caricato; altri file o plugin potrebbero fornire componenti con lo stesso nome.

## Fonti

- [Custom instructions per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions)
- [Custom agents](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/create-custom-agents-for-cli) · [Agent skills](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-skills)
- [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- [Creare un plugin](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/plugins-creating) · [Riferimento plugin](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-plugin-reference)
