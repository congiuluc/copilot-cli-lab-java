# Soluzioni dei laboratori

Questo branch (`soluzioni`) contiene una soluzione di riferimento per ogni laboratorio. Non è l'unica possibile: serve al trainer per confrontare e a chi è rimasto indietro per ripartire. Ogni laboratorio ha un commit proprio (`git log --oneline main..soluzioni`).

> Le soluzioni dei percorsi A e B non sono ancora in questo branch. La CI esegue i loro test di accettazione solo quando qui compaiono le sezioni `## Percorso A` e `## Percorso B`.

## Percorso C · React dal terminale

Verifica completa, dalla root del repository:

```powershell
PS> $env:LAB_R2='true'; $env:LAB_R6='true'; npm --prefix react-web test
PS> npm --prefix react-web run lint -- --max-warnings=0
PS> npm --prefix react-web run build
```

```bash
$ LAB_R2=true LAB_R6=true npm --prefix react-web test
$ npm --prefix react-web run lint -- --max-warnings=0
$ npm --prefix react-web run build
```

Risultato atteso: **51 test superati**, nessun warning del lint, build completata.

| Lab | Che cosa cambia | File |
|---|---|---|
| R-1 | Istruzioni del progetto con `applyTo: "react-web/**"` | `.github/instructions/react-web.instructions.md` |
| R-2 | FR-R-01: hook `useFiltroMovimenti` (dal/al, tipo, testo, totali in centesimi) e componente `FiltroMovimenti` collegato al dettaglio del conto | `react-web/src/hook/useFiltroMovimenti.ts`, `react-web/src/componenti/FiltroMovimenti.tsx`, `react-web/src/componenti/DettaglioConto.tsx` |
| R-3 | BUG-R-01: `key={movimento.id}` invece dell'indice · BUG-R-02: dipendenza `[iban]` nell'effetto, senza `eslint-disable` · BUG-R-03: aggiornamento funzionale `setSecondi((precedenti) => precedenti - 1)` | `TabellaMovimenti.tsx`, `hook/useMovimenti.ts`, `ScadenzaSessione.tsx` |
| R-4 | XSS: la descrizione diventa testo semplice nel `<td>` (niente `dangerouslySetInnerHTML`, niente sanitizzazione a mano) · hook `guardia-react` attivo | `react-web/src/componenti/RigaMovimento.tsx`, `.github/hooks/react.json` |
| R-5 | Agente `revisore-react`, skill `test-componenti-rtl`, server MCP Playwright | `.github/agents/`, `.github/skills/test-componenti-rtl/`, `.mcp.json` |
| R-6 | FR-R-02: form del bonifico con validazione di IBAN, importo e causale, messaggi accessibili (`aria-invalid`, `aria-describedby`), focus sul primo errore, conferma e invio | `react-web/src/componenti/FormBonifico.tsx` |

Note per il trainer:

- **R-4**: la chiave `VITE_API_KEY` nel bundle, il token in `localStorage` e il `console.info` con dati restano di proposito. Il lab chiede di correggere solo l'XSS e di annotare gli altri problemi nel report: la correzione vera è sul back-end (chiave dietro un proxy, sessione in un cookie `HttpOnly`).
- **R-3**: con la correzione di BUG-R-03 sparisce anche il warning `react-hooks/exhaustive-deps`, per questo il lint passa con `--max-warnings=0`.
- **R-1**: `/init` produce un `.github/copilot-instructions.md` diverso per ogni partecipante, per questo non è incluso.
