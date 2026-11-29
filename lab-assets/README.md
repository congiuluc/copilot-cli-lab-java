# File di partenza per il Lab 5

| File | Da copiare in | A cosa serve |
|---|---|---|
| `lab5/github/instructions/test-java.instructions.md` | `.github/instructions/` | istruzioni applicate solo ai file di test (`applyTo`) |
| `lab5/github/agents/revisore-sicurezza.agent.md` | `.github/agents/` | custom agent di sola lettura per la security review |
| `lab5/github/skills/test-junit4/` | `.github/skills/` | skill per scrivere test JUnit 4 con le convenzioni del progetto |
| `lab5/github/hooks/sicurezza.json` | `.github/hooks/` | hook `preToolUse` che nega comandi distruttivi (script in `tools/hooks/`) |
| `lab5/mcp.json` | `.mcp.json` (root) | server MCP Microsoft Learn (facoltativo, serve Internet) |

La cartella si chiama `github` senza punto di proposito: così Copilot non carica questi file finché non li copiate.

# File di partenza per il percorso B (Java 7 con RAD)

I modelli del percorso B (AGENTS.md privato, modello del documento di sviluppo, istruzioni Java 7, hook, agente e skill) sono descritti in [java7/README.md](java7/README.md), con i comandi di copia per Windows e Codespaces.
