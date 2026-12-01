# Modulo 6 · Automazione e personalizzazione

**Orario:** 2:50 – 3:25 · **Formato:** demo + lab · **Laboratori:** [Lab 5 · Automazione e personalizzazione](../labs/05-automazione-e-personalizzazione.md) (percorso A) · [Lab J7-5 · Agente revisore, skill e Copilot dentro RAD](../labs/java7-rad/05-agenti-skill-e-rad.md) (percorso B) · [Lab R-5 · Automazione e personalizzazione per React](../labs/react/05-automazione-e-personalizzazione.md) (percorso C)

## Obiettivi

- Usare direttamente `copilot -p` e confrontarlo con `-i`, prima di integrarlo in script, CI o strumenti dell'IDE.
- Conoscere le leve di personalizzazione (istruzioni, agenti, skill, hook, plugin, MCP) e quando usarle.
- Creare un agente revisore in sola lettura e una skill con una procedura del team.

## Parole nuove

| Parola | In una frase |
|---|---|
| modalità non interattiva | `copilot -p "PROMPT"`: un prompt, una risposta, poi la CLI termina |
| JSONL | output con un oggetto JSON per riga, facile da elaborare in uno script |
| agente personalizzato | un ruolo con istruzioni e tool propri, in un file `.agent.md` |
| skill | una procedura (passi, script, risorse) in una cartella con `SKILL.md`, che Copilot carica quando serve |
| plugin | un pacchetto di personalizzazioni, caricabile o installabile come insieme |
| server MCP | un programma che espone a Copilot strumenti e dati esterni (documentazione, ticket, database) |

## Modalità non interattiva: `copilot -p`

| Opzione | A cosa serve |
|---|---|
| `-p "PROMPT"` | esegue un prompt e termina: per script, CI e strumenti esterni dell'IDE |
| `-s` | stampa solo la risposta, senza statistiche |
| `--output-format json` | output JSONL, un oggetto per riga |
| `--share=FILE.md` | salva la sessione in Markdown alla fine |
| `--agent NOME` | usa un agente personalizzato |
| `--no-color` | niente colori (console di RAD) |
| `--no-ask-user` | l'agente non si ferma a fare domande |
| `--max-ai-credits N` | tetto ai crediti AI |

In modalità `-p` **nessuno può approvare i permessi**: concedete in anticipo solo quelli necessari (`--allow-tool`, `--allow-url`) oppure limitate i tool visibili (`--available-tools`) e aggiungete `--allow-all-tools`. La CLI termina con un codice diverso da 0 se l'esecuzione viene interrotta o la risposta finale è vuota: controllatelo negli script.

**Windows (PowerShell)**

```powershell
PS> copilot -p "Elenca i TODO del progetto con file e riga" -s --available-tools='view,grep,glob' --allow-all-tools
PS> copilot -p "Rivedi le modifiche non committate" --allow-tool='shell(git:*)' --deny-tool='shell(git push)' --share=./revisione.md
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot -p 'Elenca i TODO del progetto con file e riga' -s --available-tools='view,grep,glob' --allow-all-tools
$ copilot -p 'Rivedi le modifiche non committate' --allow-tool='shell(git:*)' --deny-tool='shell(git push)' --share=./revisione.md
```

**Prima la pratica, poi gli script:** eseguite il primo comando senza `-s` per vedere anche le statistiche, poi sostituite `-p` con `-i` e fate una domanda di approfondimento. `-p` termina dopo la risposta, `-i` mantiene la conversazione aperta. Solo dopo confrontate le opzioni con gli esempi facoltativi in `scripts/copilot/` e nella [cheatsheet](cheatsheet-copilot-cli.md#8-modalità-non-interattiva-per-script).

`--output-format json` produce il flusso JSONL degli **eventi della CLI**, non uno schema applicativo garantito per i dati richiesti al modello. `>` redirige l'output dalla vostra shell; `--share=FILE.md` esporta invece la sessione. Non sono due nomi per la stessa funzione.

> [!NOTE]
> In modalità `-p` gli hook del repository vengono caricati se la cartella è già stata dichiarata attendibile (in una sessione interattiva); i server MCP del repository invece no, a meno di impostare `GITHUB_COPILOT_PROMPT_MODE_WORKSPACE_MCP=true`.

## Le leve di personalizzazione

| Funzione | Dove vive | Come si attiva | Ideale per |
|---|---|---|---|
| Istruzioni | `.github/copilot-instructions.md`, `.github/instructions/*.instructions.md`, `AGENTS.md` | automatico | standard e convenzioni sempre valide |
| Agente personalizzato | `.github/agents/NOME.agent.md` (personali: `~/.copilot/agents/`) | `/agent`, `--agent NOME`, oppure Copilot lo sceglie dalla descrizione | ruoli con istruzioni e tool propri (revisione in sola lettura) |
| Skill | `.github/skills/NOME/SKILL.md` (personali: `~/.copilot/skills/`) | automatico se pertinente, o `/NOME` | procedure a più passi con script e risorse |
| Hook | `.github/hooks/*.json` | eventi del ciclo di vita (`preToolUse`…) | controlli sugli eventi intercettati, soggetti a permessi e limiti |
| Server MCP | `.mcp.json` nel repository, `~/.copilot/mcp-config.json` | automatico o per nome del tool; `/mcp` | sistemi esterni, documentazione, dati live |
| Plugin | cartella con `plugin.json`; gestione con `copilot plugin` o `/plugin` | `--plugin-dir` per una prova temporanea oppure installazione persistente | insiemi di personalizzazioni pronti |

`/env` mostra che cosa è caricato nella sessione; `copilot instruction list`, `copilot skill list` e `copilot mcp list` lo mostrano da terminale. Un agente nuovo si vede dopo aver riavviato la CLI; le skill si ricaricano con `/skills reload`.

Il [catalogo di esempi](../docs/esempi-personalizzazione-copilot.md) mostra i file completi, i comandi PowerShell e bash, la verifica e la rimozione. Il plugin locale raggruppa un agente e una skill: provalo con `copilot --plugin-dir ./lab-assets/esempi/plugin-banca-demo` senza installarlo.

Un agente personalizzato è un file Markdown con un'intestazione: `description` è obbligatoria, `tools` limita gli strumenti.

```markdown
---
name: revisore-java7
description: Rivede le modifiche al modulo java7-rad rispetto alle regole del progetto. Non modifica file.
tools: ["view", "grep", "glob"]
---
Controlla: solo Java 7, SQL solo nei DAO con parametri ?, nomi e Javadoc in italiano, indentazione con tab,
configurazione aggiornata in tutti gli ambienti, script SQL per i DBA presente. Riporta i problemi con file e riga.
```

## Percorso B: revisore, skill e RAD

| Artefatto (Lab J7-5) | Che cosa fa |
|---|---|
| agente `revisore-java7` | revisione in sola lettura con la checklist del progetto |
| skill `verifica-manuale-j7` | produce i passi di verifica manuale in debug locale (un progetto legacy come questo non ha test automatici) |
| strumenti esterni di RAD (`java7-rad/rad/*.launch`) | aprono un terminale con Copilot nella root del repository, oppure spiegano o rivedono il file selezionato con `copilot -p ... -s --no-color --available-tools='view,grep,glob' --allow-all-tools` |

## Disponibilità

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| `copilot -p`, `--output-format json`, `--share` su file | ✓ | ✓ (funzioni della CLI GA) | [Programmatic reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-programmatic-reference) |
| `--share-gist` | ✓ | ✗ i gist non sono disponibili su GHE.com | [Running Copilot CLI programmatically](https://docs.github.com/en/copilot/how-tos/copilot-cli/automate-copilot-cli/run-cli-programmatically) |
| Istruzioni, agenti personalizzati, skill, hook, server MCP, plugin | ✓ | ✓ (funzioni della CLI GA) | [Changelog CLI GA](https://github.blog/changelog/2026-02-25-github-copilot-cli-is-now-generally-available/) · [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference) · [Custom agents configuration](https://docs.github.com/en/copilot/reference/custom-agents-configuration) |
| `--available-tools` negli strumenti esterni di RAD | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Server MCP Microsoft Learn (servizio esterno) | ✓ se la policy MCP lo consente | non documentato | [Microsoft Learn MCP Server](https://learn.microsoft.com/en-us/training/support/mcp) |

## Verifica rapida

<details>
<summary>Istruzione o hook: quale uso per "mai Java 8 nel modulo java7-rad"?</summary>

Entrambi possono aiutare: l'istruzione orienta il modello fin dal piano; un hook può controllare e negare le operazioni intercettate. Nessuno dei due sostituisce la verifica: i comandi eseguiti direttamente dall'utente non passano dall'hook e un timeout può far proseguire il normale controllo dei permessi. Usa anche `mvn -f java7-rad/pom.xml verify` per compilazione e controllo delle API.

</details>

<details>
<summary>Che differenza c'è tra un agente personalizzato e una skill?</summary>

Un agente è un **ruolo** (istruzioni e tool propri, per esempio un revisore in sola lettura); una skill è una **procedura** con passi, script e risorse che Copilot carica quando serve.

</details>

<details>
<summary>Uno script con <code>copilot -p</code> resta fermo o fallisce sui permessi. Perché?</summary>

In modalità non interattiva nessuno risponde alle richieste: concedete in anticipo i tool necessari con `--allow-tool` (o limitate i tool con `--available-tools` e aggiungete `--allow-all-tools`).

</details>

## Fonti ufficiali

- [Running Copilot CLI programmatically](https://docs.github.com/en/copilot/how-tos/copilot-cli/automate-copilot-cli/run-cli-programmatically) · [Programmatic reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-programmatic-reference)
- [Custom agents per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/create-custom-agents-for-cli) · [Agent skills per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-skills) · [Server MCP per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-mcp-servers) · [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- Microsoft Learn: [Microsoft Learn MCP Server](https://learn.microsoft.com/en-us/training/support/mcp) · [GitHub Copilot Fundamentals, parte 2](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

Comandi del modulo: [cheatsheet · Modalità non interattiva](cheatsheet-copilot-cli.md#8-modalità-non-interattiva-per-script) e [File di personalizzazione](cheatsheet-copilot-cli.md#7-file-di-personalizzazione).
