# Percorso C · React dal terminale: Banca Demo Web

Per chi sviluppa **front-end React con TypeScript** e vuole usare **GitHub Copilot CLI** nel terminale accanto all'editor: componenti, custom hook, form accessibili, test con Testing Library e i bug tipici di React (key nelle liste, dipendenze di `useEffect`, stale closure), più la sicurezza del front-end.

Si lavora su Windows (PowerShell 7) oppure in **GitHub Codespaces** (terminale bash, Node 22 già installato): vedi la [guida Codespaces](../../corso/codespaces.md). [![Open in GitHub Codespaces · percorso C](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-c%2Fdevcontainer.json) Comandi e scorciatoie della CLI: [cheatsheet](../../corso/cheatsheet-copilot-cli.md).

## Prima i comandi, poi l'automazione

Come negli altri percorsi, avvii **direttamente `copilot`** dalla root del repository e impari a combinare contesto (`@file`, `#numero`), permessi (`--allow-tool`, `--deny-tool`, `--available-tools`) e sessioni con nome. Solo dopo aggiungi istruzioni, hook, agenti, skill e un server MCP.

I comandi npm si lanciano dalla root con `--prefix react-web` (per esempio `npm --prefix react-web test`): funzionano uguali in PowerShell e bash, anche dentro Copilot con `!`. Cambiano solo le variabili d'ambiente che attivano i test di accettazione: ogni lab mostra entrambe le forme.

## Lo scenario

*Banca Demo Web* è il front-end dell'home banking di fantasia usato in tutto il workshop: elenco dei conti, dettaglio con i movimenti, bonifico. Il codice è nel progetto [`react-web`](../../react-web/README.md); le API sono **simulate con MSW** nel browser e nei test, quindi non serve nessun back-end. Dati e regole: [dominio.md](../../docs/dominio.md).

Nei laboratori fai quello che fa un team front-end ogni settimana:

1. capisci il progetto e scrivi le **istruzioni** per Copilot;
2. implementi una richiesta con un **custom hook** ([FR-R-01 · filtro dei movimenti](../../docs/richieste/FR-R-01-filtro-movimenti.md));
3. correggi tre **bug tipici di React**: [BUG-R-01](../../docs/issues/BUG-R-01-dettaglio-dopo-ordinamento.md) (key), [BUG-R-02](../../docs/issues/BUG-R-02-movimenti-cambio-conto.md) (dipendenze di `useEffect`), [BUG-R-03](../../docs/issues/BUG-R-03-sessione-bloccata.md) (stale closure);
4. trovi le vulnerabilità del front-end (XSS, segreti nel bundle, token) e metti **guardrail**;
5. automatizzi controlli di accessibilità e verifichi la UI **nel browser** con il server MCP Playwright;
6. implementi un **form accessibile** dal piano al commit ([FR-R-02 · form del bonifico](../../docs/richieste/FR-R-02-form-bonifico.md)).

## Architettura

```text
index.html ─► src/main.tsx ─► avvia MSW nel browser ─► <App />
                                                         │
src/componenti/   ListaConti · DettaglioConto · TabellaMovimenti · RigaMovimento
                  PaginaBonifico · FormBonifico · ScadenzaSessione
        │ usano
        ▼
src/hook/         useConti · useConto · useMovimenti · useFiltroMovimenti
        │ chiamano
        ▼
src/api/client.ts ──fetch──► /api/... ──► src/mocks/handlers.ts (MSW) ──► src/mocks/dati.ts
src/utilita/      importi (centesimi) · iban · date

test/             Vitest + Testing Library (jsdom); MSW in modalità node (test/setup.ts)
test/accettazione FR-R-01 (LAB_R2) · FR-R-02 (LAB_R6)
```

## I laboratori

| Lab | Modulo del deck | Durata | Criterio di successo | Verifica |
|---|---|---|---|---|
| [R-0 · Setup e primo avvio](00-setup.md) | 1 · Fondamenti e setup | 15' | `npm ci` riuscito, 3 test falliti attesi, app aperta, accesso a Copilot | `npm --prefix react-web test`, `/user` |
| [R-1 · Capire il codebase React](01-capire-il-codebase.md) | 2 · Capire il codebase | 20' | istruzioni `react-web.instructions.md` e `ARCHITETTURA.md` nel commit | `copilot instruction list` |
| [R-2 · Plan → Implement → Verify → Review (FR-R-01)](02-plan-implement-verify-review.md) | 3 · Metodo di lavoro | 20' | custom hook e filtri, 9 test di accettazione verdi | `LAB_R2=true` + `npm test -- FR-R-01` |
| [R-3 · Sessione interattiva: tre bug di React](03-sessione-interattiva-bugfix.md) | 4 · Sessione interattiva | 25' | BUG-R-01..03 corretti, 0 test falliti, lint senza warning | `npm --prefix react-web test` |
| [R-4 · Permessi e sicurezza nel front-end](04-permessi-e-sicurezza.md) | 5 · Permessi e sicurezza | 20' | report di sicurezza, XSS corretta, hook `guardia-react` attivo | `/diff`, `/env` |
| [R-5 · Automazione e personalizzazione per React](05-automazione-e-personalizzazione.md) | 6 · Automazione e personalizzazione | 20' | audit a11y con `-p`, agente e skill caricati, UI verificata con MCP | `/agent`, `/skills`, `/mcp` |
| [R-6 · Lab integrato: FR-R-02 dal piano alla pull request](06-lab-integrato.md) | 7 · Lab integrato e chiusura | 30' | FR-R-02 implementata, review, commit o pull request | `LAB_R6=true` + test, lint, build |

## Le regole del progetto (valgono per te e per Copilot)

| Regola | Perché |
|---|---|
| Componenti in `src/componenti/`, custom hook in `src/hook/`, HTTP solo tramite `src/api/client.ts` | separare interfaccia, stato e dati rende i componenti testabili |
| Importi **interi in centesimi**, mostrati con `formattaImporto` | niente errori di arrotondamento dei numeri in virgola mobile |
| `key` = id del dato, mai l'indice dell'array | BUG-R-01 |
| Dipendenze di `useEffect` complete, niente `eslint-disable` di `exhaustive-deps` | BUG-R-02 |
| Aggiornamenti di stato basati sul valore precedente con `setX(x => ...)` | BUG-R-03 |
| Etichette, `aria-*`, `role="alert"`/`"status"`, significato non affidato al solo colore | accessibilità (Lab R-5 e R-6) |
| Niente `dangerouslySetInnerHTML`, `eval`, segreti in `VITE_*`, token in `localStorage` | sicurezza del front-end (Lab R-4) |
| Nessuna dipendenza npm nuova senza approvazione | catena di fornitura e dimensione del bundle |
| Test con Testing Library: query per ruolo ed etichetta, nomi in italiano | i test descrivono ciò che vede l'utente |

Le stesse regole sono in [react-web.instructions.md](../../lab-assets/react/github/instructions/react-web.instructions.md), il modello che userai nel Lab R-1.

## Come si verifica

Dalla root del repository (PowerShell e bash):

| Comando | Quando | Risultato atteso |
|---|---|---|
| `npm --prefix react-web test` | Lab R-0 | 51 test: **3 falliti** (i bug), 32 superati, 16 saltati |
| `npm --prefix react-web run lint` | Lab R-0 | nessun errore, **1 warning** `react-hooks/exhaustive-deps` (indizio per BUG-R-03) |
| `npm --prefix react-web test` | dopo il Lab R-3 | 35 superati, 16 saltati, 0 falliti |
| test con `LAB_R2=true` | dopo il Lab R-2 | i 9 test di FR-R-01 eseguiti e verdi |
| test con `LAB_R6=true`, `run lint`, `run build` | dopo il Lab R-6 | i 7 test di FR-R-02 verdi, lint pulito, build riuscita |

I test di accettazione si attivano con una variabile d'ambiente:

**Windows (PowerShell)**

```powershell
PS> $env:LAB_R2 = "true"; npm --prefix react-web test -- FR-R-01; Remove-Item Env:LAB_R2
```

**Codespaces / Linux / macOS (bash)**

```bash
$ LAB_R2=true npm --prefix react-web test -- FR-R-01
```

Non fermarti a "tutto verde": leggi la riga `Tests` di Vitest e controlla quanti test sono **saltati** (`skipped`). Senza la variabile i test della richiesta non vengono eseguiti. L'helper facoltativo `scripts/verifica-lab-react.ps1` / `.sh` esegue il controllo di un lab (`pwsh scripts/verifica-lab-react.ps1 2` oppure `bash scripts/verifica-lab-react.sh 2`).

## Documenti del percorso

- Richieste: [FR-R-01 · filtro dei movimenti](../../docs/richieste/FR-R-01-filtro-movimenti.md) · [FR-R-02 · form del bonifico](../../docs/richieste/FR-R-02-form-bonifico.md)
- Bug: [BUG-R-01](../../docs/issues/BUG-R-01-dettaglio-dopo-ordinamento.md) · [BUG-R-02](../../docs/issues/BUG-R-02-movimenti-cambio-conto.md) · [BUG-R-03](../../docs/issues/BUG-R-03-sessione-bloccata.md)
- Modelli della configurazione `.github/` e del server MCP: [lab-assets/react](../../lab-assets/react/README.md)
- [Dominio Banca Demo](../../docs/dominio.md) · [Disponibilità GitHub.com / GHE.com](../../docs/disponibilita-piattaforme.md)

## Prerequisiti specifici

| Cosa | Perché |
|---|---|
| **Node.js 22 LTS** o successivo con npm (`winget install OpenJS.NodeJS.LTS`) **oppure** GitHub Codespaces | installare le dipendenze, eseguire test, lint, build e `npm run dev`; Node 20 non è più supportato |
| Accesso al registry npm (o al mirror aziendale) | `npm ci` scarica alcune centinaia di pacchetti la prima volta |
| Un browser | vedere l'app su http://localhost:5173 |
| PowerShell 7 (`pwsh`) su Windows | l'hook del Lab R-4 |
| Accesso a Internet per `npx` (facoltativo) | server MCP Playwright del Lab R-5 |
| GitHub Copilot CLI con accesso effettuato | tutti i lab |
