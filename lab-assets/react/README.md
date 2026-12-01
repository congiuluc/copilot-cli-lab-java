# File di partenza del percorso C (React · Banca Demo Web)

Questi file sono **modelli**: non sono attivi finché non li copiate dove indicato. La cartella si chiama `github` senza punto di proposito, così Copilot non li carica prima del lab.

## Configurazione del repository (`.github/`)

| File | Da copiare in | A cosa serve | Lab |
|---|---|---|---|
| `github/instructions/react-web.instructions.md` | `.github/instructions/` | regole del progetto applicate ai file di `react-web/**` (`applyTo`): componenti, hook, test, accessibilità, sicurezza | R-1 |
| `github/hooks/react.json` | `.github/hooks/` | hook `preToolUse` `guardia-react`: nega `dangerouslySetInnerHTML`, `innerHTML`, `eval` e segreti `VITE_*` nei sorgenti di `react-web`, `npm publish` e `npm install <pacchetto>`; script in `tools/hooks/` | R-4 |
| `github/agents/revisore-react.agent.md` | `.github/agents/` | custom agent di sola lettura con la checklist React (hook, key, a11y, XSS, segreti) | R-5 |
| `github/skills/test-componenti-rtl/` | `.github/skills/` | skill che scrive test di componenti con Vitest e Testing Library seguendo le convenzioni del progetto | R-5 |

## Server MCP

| File | Da copiare in | A cosa serve | Lab |
|---|---|---|---|
| `mcp.json` | `.mcp.json` (radice del repository) | server MCP Playwright per aprire `npm run dev` nel browser e verificare la UI | R-5 |

**Windows (PowerShell)**

```powershell
PS> New-Item -ItemType Directory -Force .github/instructions | Out-Null
PS> Copy-Item lab-assets/react/github/instructions/react-web.instructions.md .github/instructions/
```

**Codespaces / Linux / macOS (bash)**

```bash
$ mkdir -p .github/instructions
$ cp lab-assets/react/github/instructions/react-web.instructions.md .github/instructions/
```

I comandi per gli altri file sono nei singoli lab: [labs/react](../../labs/react/README.md).
