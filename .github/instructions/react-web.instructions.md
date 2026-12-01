---
applyTo: "react-web/**"
description: "Regole del front-end React Banca Demo Web (percorso C): TypeScript, hook, test, accessibilità e sicurezza"
---

# react-web: regole del progetto

Front-end **React 18 + TypeScript (strict) + Vite**, API simulate con **MSW** (`src/mocks/`), test con **Vitest + Testing Library**. Tutti i comandi si eseguono nella cartella `react-web/`.

## Codice

- Componenti funzione in `src/componenti/` (un componente per file, nome in PascalCase), custom hook in `src/hook/` (`useNome`), chiamate HTTP solo tramite `api` di `src/api/client.ts`, utilità pure in `src/utilita/`.
- Nomi, testi dell'interfaccia e commenti in **italiano**. Niente `any`; tipi condivisi in `src/api/tipi.ts`.
- Importi sempre **interi in centesimi**; per mostrarli usa `formattaImporto`, per leggerli `analizzaImporto`. Mai `parseFloat` sugli importi.
- Hook: dipendenze di `useEffect`/`useMemo`/`useCallback` **complete** (mai `eslint-disable` di `react-hooks/exhaustive-deps`); aggiornamenti di stato che dipendono dal valore precedente con la forma funzionale `setX(x => ...)`; annulla le richieste obsolete nella funzione di cleanup.
- Liste: `key` stabile e univoca (l'`id` del dato), mai l'indice dell'array.

## Accessibilità

- Ogni campo ha un'etichetta (`<label>`); errori collegati con `aria-describedby` e `aria-invalid`; messaggi di esito con `role="status"`, errori con `role="alert"`.
- Pulsanti con un nome accessibile (testo o `aria-label`); stato di apertura con `aria-expanded`; il significato non è affidato al solo colore.

## Sicurezza

- Mai `dangerouslySetInnerHTML`, `innerHTML`, `eval` o `new Function`: React già esegue l'escape del testo.
- Le variabili `VITE_*` finiscono nel bundle pubblico: **mai** segreti, chiavi o token in `.env`.
- Non salvare token in `localStorage` e non scriverli nei log.
- Nessuna dipendenza nuova senza richiesta esplicita.

## Verifica

- Dopo ogni modifica: `npm run typecheck`, `npm run lint` e `npm test`.
- Test con Testing Library: query per ruolo ed etichetta (`getByRole`, `getByLabelText`), `userEvent` per le interazioni, nomi dei test in italiano.
- I test di accettazione in `test/accettazione/` non si modificano per farli passare; si abilitano con `LAB_R2=true` o `LAB_R6=true`.
