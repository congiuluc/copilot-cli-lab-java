# Banca Demo Web (`react-web`)

Front-end di fantasia del percorso C del workshop: **React 18 + TypeScript + Vite**, API simulate con **MSW**, test con **Vitest + Testing Library**. Laboratori: [labs/react](../labs/react/README.md).

> [!WARNING]
> Il progetto contiene **bug e vulnerabilità volute** per i laboratori (vedi [labs/react](../labs/react/README.md)). La chiave in `.env` è finta e serve al Lab R-4: non usare questo codice come modello per un'applicazione reale.

## Comandi

Richiede Node.js 22 o successivo. Dalla cartella `react-web/` (oppure dalla root con `npm --prefix react-web ...`):

| Comando | Cosa fa |
|---|---|
| `npm ci` | installa le dipendenze fissate in `package-lock.json` |
| `npm run dev` | avvia l'app su http://localhost:5173 con le API simulate nel browser |
| `npm test` | esegue i test una volta (`npm run test:watch` per la modalità continua) |
| `npm run lint` | ESLint con le regole `react-hooks` e `jsx-a11y` |
| `npm run typecheck` | controllo dei tipi TypeScript |
| `npm run build` | controllo dei tipi e build di produzione in `dist/` |

I test di accettazione delle richieste sono saltati finché non li attivi con `LAB_R2=true` (FR-R-01) o `LAB_R6=true` (FR-R-02).

## Struttura

| Cartella | Contenuto |
|---|---|
| `src/componenti/` | componenti funzione, uno per file |
| `src/hook/` | custom hook (`useConti`, `useMovimenti`, `useFiltroMovimenti`, ...) |
| `src/api/` | client HTTP, tipi condivisi, sessione |
| `src/mocks/` | API simulate con MSW: dati, handler, avvio nel browser e nei test |
| `src/utilita/` | funzioni pure per importi in centesimi, IBAN e date |
| `test/` | test di base e `accettazione/` |
