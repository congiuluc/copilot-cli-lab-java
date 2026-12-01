# Modulo 5 · Permessi e sicurezza

**Orario:** 2:10 – 2:40 · **Formato:** demo + lab · **Laboratori:** [Lab 4 · Permessi e sicurezza](../labs/04-permessi-e-sicurezza.md) (percorso A) · [Lab J7-4 · Permessi, sicurezza e guardrail](../labs/java7-rad/04-permessi-e-sicurezza.md) (percorso B) · [Lab R-4 · Permessi e sicurezza nel front-end](../labs/react/04-permessi-e-sicurezza.md) (percorso C)

## Obiettivi

- Rispondere in modo consapevole alle richieste di permesso.
- Controllare che cosa l'agente può fare: tool, file, comandi, URL.
- Tenere segreti e credenziali fuori dalla portata dell'agente.
- Trasformare una regola che non si negozia in un **hook** che la garantisce.

## Parole nuove

| Parola | In una frase |
|---|---|
| richiesta di permesso | la domanda che la CLI fa prima di usare un tool che modifica file, esegue comandi o accede a URL |
| regola allow/deny | regola, scritta all'avvio, che consente o nega un tool senza chiedere |
| sola lettura | sessione in cui il modello vede solo strumenti che leggono e cercano |
| hook | comando eseguito dalla CLI in un momento preciso; un hook `preToolUse` può negare un tool prima che venga usato |
| sandbox | ambiente che limita file system e rete dei comandi eseguiti dall'agente |

## Rispondere a una richiesta di permesso

Quando Copilot vuole, per esempio, eseguire `mvn test` o modificare un file, la CLI si ferma e chiede. Le scelte tipiche:

| Scelta | Tasto | Quando usarla |
|---|---|---|
| Sì (una volta) | `y` | comandi che volete vedere ogni volta (modifiche, `git`) |
| Sì per il resto della sessione | `!` | comandi innocui e ripetitivi (`mvn test`): attenzione, vale per **tutto** quel comando, con qualsiasi argomento |
| No, e di' a Copilot cosa fare invece | `n` / `Esc` | il comando non vi convince: spiegate l'alternativa |
| Dettagli | `?` | volete vedere esattamente cosa verrebbe eseguito |

I comandi di sola lettura come `cat` e `ls` sono approvati automaticamente. `/permissions` cambia la modalità della sessione (`default`, `assisted`, `allow-all`, `show`); `/reset-allowed-tools` azzera le approvazioni date. `/allow-all` (alias `/yolo`) concede tutto: solo in ambienti usa-e-getta.

## Le regole da riga di comando

- Le regole hanno la forma `tipo(argomento)`: `shell(...)`, `write(...)`, `url(...)` o il nome di un server MCP.
- Le regole **deny vincono sempre** su quelle allow, anche con `--allow-all-tools`.
- Il suffisso `:*` in `shell(git:*)` indica il prefisso del comando: vale per `git push` ma non per `gitea`.
- Di default l'accesso ai file è limitato alla cartella di avvio e alle sue sottocartelle (più la cartella temporanea di sistema); `--add-dir` aggiunge una cartella.

**Windows (PowerShell)**

```powershell
PS> copilot --allow-tool='shell(git:*)' --deny-tool='shell(git push)'
PS> copilot --allow-tool='shell(mvn:*)' --deny-tool='write(pom.xml)'
PS> copilot --allow-url=learn.microsoft.com
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot --allow-tool='shell(git:*)' --deny-tool='shell(git push)'
$ copilot --allow-tool='shell(mvn:*)' --deny-tool='write(pom.xml)'
$ copilot --allow-url=learn.microsoft.com
```

Il primo comando consente tutti i `git` tranne il push; il secondo consente Maven senza conferme e rende intoccabile `pom.xml`; il terzo consente un solo dominio.

## Ridurre ciò che il modello vede

| Opzione | Effetto |
|---|---|
| `--available-tools='view,grep,glob'` | il modello vede **solo** questi tool: audit e spiegazioni in sola lettura (anche negli strumenti esterni di RAD) |
| `--excluded-tools='bash,powershell'` | toglie questi tool, gli altri restano |
| `--secret-env-vars=NOME` | toglie la variabile dalle shell e dai server MCP e la oscura nell'output |

> [!WARNING]
> Non incollate credenziali o dati personali nei prompt. Se un segreto è nel codice (come nel package `legacy` del percorso A), la correzione è toglierlo dal codice, non "chiedere a Copilot di non guardarlo".

## Hook: la regola garantita

Un'istruzione è una **richiesta** al modello; un hook è un **controllo** che la CLI esegue sempre. Un hook `preToolUse` riceve in ingresso un JSON con `toolName` (`bash`, `powershell`, `edit`, `create`…) e `toolArgs` e può rispondere con `"permissionDecision": "deny"` e un motivo che Copilot legge. I file stanno in `.github/hooks/*.json` e vengono caricati solo se la cartella è attendibile.

Nel percorso B (Lab J7-4) ci sono due hook:

| Hook | Che cosa nega |
|---|---|
| `guardia-java7` | modifiche ai `.java` di `java7-rad/` che introducono costrutti Java 8 o successivi (lambda, stream, `java.time`, `Optional`…) |
| `guardia-file-privati` | comandi `git add`/`git commit` che includerebbero `AGENTS.md` o i documenti di sviluppo privati |

Nel percorso B usate anche `/security-review` sul DAO corretto nel Lab J7-3: è una revisione di sicurezza delle modifiche in corso, non un audit dell'intero repository.

## Sicurezza e responsabilità

- **Rivedete sempre**: siete responsabili di ciò che entra nel codebase. Leggete il diff prima di commit e merge.
- **Testate**: includete la verifica nel prompt; se l'agente non la esegue, eseguitela voi.
- **Cercate vulnerabilità**: injection, segreti nel codice, validazione mancante; `/security-review` e un agente di sola lettura sono gli strumenti giusti.
- **Riducete i privilegi**: avvio dalla root del repository (mai dalla home), permessi manuali, sola lettura quando basta, sandbox (`/sandbox enable`) quando concedete molto.

## Disponibilità

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| Richieste di permesso, `/permissions`, `/reset-allowed-tools` | ✓ | ✓ (funzioni della CLI GA) | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| `--allow-tool` / `--deny-tool`, `--secret-env-vars`, `--available-tools` | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Sandbox locale `/sandbox` | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| `/security-review` | ✓ | ✓ (funzioni della CLI GA) | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Hook `preToolUse` con decisione `deny` | ✓ | ✓ (funzioni della CLI GA) | [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference) |

## Verifica rapida

<details>
<summary>Ho lanciato <code>--allow-all-tools</code> e <code>--deny-tool='shell(git push)'</code>. Copilot può fare push?</summary>

No: le regole deny vincono sempre, anche su allow-all.

</details>

<details>
<summary>Ho risposto "Sì per il resto della sessione" a <code>rm ./file.txt</code>. Che cosa ho concesso?</summary>

Qualsiasi comando `rm` per il resto della sessione, anche `rm -rf`. Per i comandi distruttivi rispondete sempre "Sì" una volta, oppure negateli con `--deny-tool`.

</details>

<details>
<summary>Perché negli strumenti esterni di RAD si usa <code>--allow-all-tools</code> insieme a <code>--available-tools='view,grep,glob'</code>?</summary>

In modalità `-p` nessuno può rispondere alle richieste di permesso. Con `--available-tools` il modello vede solo strumenti di lettura, quindi `--allow-all-tools` non concede nulla di pericoloso.

</details>

<details>
<summary>Un hook <code>preToolUse</code> va in errore. Il tool viene eseguito?</summary>

No: se il comando dell'hook termina con un codice diverso da 0 il tool viene negato. Un **timeout** invece lo lascia passare. Per questo gli script degli hook del corso escono sempre con 0 e decidono solo tramite il JSON.

</details>

## Fonti ufficiali

- [Command reference: permessi, sandbox, tool](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [GitHub Copilot CLI: sicurezza e permessi](https://docs.github.com/en/copilot/concepts/copilot-surfaces/copilot-cli) · [Hooks reference](https://docs.github.com/en/copilot/reference/hooks-reference)
- Microsoft Learn: [Responsible AI with GitHub Copilot (percorso GitHub Copilot Fundamentals)](https://learn.microsoft.com/en-us/training/paths/copilot/)

Comandi del modulo: [cheatsheet · Permessi](cheatsheet-copilot-cli.md#6-permessi).
