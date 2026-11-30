# File di partenza del percorso B (Java 7 con RAD · caso Feedback distinta)

Questi file sono **modelli**: non sono attivi finché non li copiate dove indicato. La cartella si chiama `github` senza punto di proposito, così Copilot non li carica prima del lab.

## Cartella privata (fuori dal repository)

| File | Da copiare in | A cosa serve | Lab |
|---|---|---|---|
| `privato/AGENTS.md` | `<cartella privata>/AGENTS.md` | contesto di progetto per Copilot: stack, pattern, ambienti, regole; indice dei documenti di sviluppo | J7-0, J7-1 |
| `privato/docs/_TEMPLATE.md` | `<cartella privata>/docs/_TEMPLATE.md` | modello del documento di sviluppo `docs/AAAAMMGG_<nome>.md` | J7-0, J7-2 |

La cartella privata è `C:\progetti\hb-privato` su Windows e `~/hb-privato` in Codespaces, oppure un percorso esterno a Git scelto dal team. Il [Lab J7-0](../../labs/java7-rad/00-ambiente-rad.md) mostra come crearla, controllare che sia fuori da un repository e copiare i modelli. L'helper `scripts/j7/prepara-cartella-privata.ps1` / `.sh` resta un'alternativa facoltativa che non sovrascrive i file esistenti; per gli helper un percorso diverso si indica con `HB_PRIVATO`.

> [!IMPORTANT]
> L'AGENTS.md e i documenti in `docs/` sono **privati**: non si copiano nel repository e non si committano. Prima di avviare direttamente `copilot`, imposta `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` sulla cartella privata; aggiungi `--add-dir` per renderla accessibile e controlla con `copilot instruction list` che l'AGENTS.md sia caricato.

## Configurazione del repository (`.github/`)

| File | Da copiare in | A cosa serve | Lab |
|---|---|---|---|
| `github/instructions/java7.instructions.md` | `.github/instructions/` | vincoli Java 7 e regole del progetto applicati ai file di `java7-rad/**` (`applyTo`) | J7-1 |
| `github/hooks/java7.json` | `.github/hooks/` | hook `preToolUse`: `guardia-java7` (nega costrutti Java 8+ nei `.java` di `java7-rad`) e `guardia-file-privati` (nega `git add`/`git commit` di file privati); script in `tools/hooks/` | J7-4 |
| `github/agents/revisore-java7.agent.md` | `.github/agents/` | custom agent di sola lettura con la checklist del progetto | J7-5 |
| `github/skills/verifica-manuale-j7/` | `.github/skills/` | skill che prepara i passi di verifica manuale in debug locale | J7-5 |

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/instructions | Out-Null
PS> Copy-Item lab-assets/java7/github/instructions/java7.instructions.md .github/instructions/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/instructions
$ cp lab-assets/java7/github/instructions/java7.instructions.md .github/instructions/
```

I comandi per gli altri file sono nei singoli lab: [labs/java7-rad](../../labs/java7-rad/README.md).
