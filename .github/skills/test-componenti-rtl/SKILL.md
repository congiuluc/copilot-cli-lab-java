---
name: test-componenti-rtl
description: Scrive o aggiorna test Vitest + Testing Library per componenti e hook React di react-web seguendo le convenzioni del progetto. Usala quando ti viene chiesto di aggiungere, completare o correggere test del front-end.
---

# Test di componenti e hook con Testing Library

1. Leggi il componente o l'hook da testare e, se esiste, la richiesta in `docs/richieste/`; non modificare il codice di produzione.
2. Crea il test in `react-web/test/` con nome `<Componente>.test.tsx` (o `<hook>.test.ts`); non toccare `test/accettazione/`.
3. Convenzioni:
   - `describe` con il nome del componente, `it` in italiano che descrive il comportamento visto dall'utente;
   - query in quest'ordine: `getByRole` (con `name`), `getByLabelText`, `getByText`; mai `container.querySelector` né `data-testid` se esiste un ruolo;
   - interazioni con `userEvent` (`await userEvent.click(...)`), attese con `findBy...` o `waitFor`;
   - dati da `src/mocks/dati.ts`; le API sono già simulate da MSW (`test/setup.ts`): per un caso particolare usa `server.use(http.get(...))` nel singolo test;
   - hook con `renderHook` e `act`; timer con `vi.useFakeTimers()` e `vi.advanceTimersByTime(...)` dentro `act`;
   - un comportamento per test, struttura prepara / esegui / verifica.
4. Copri: caso normale, casi limite, errori (anche dell'API) e almeno un controllo di accessibilità (`toHaveAccessibleDescription`, `aria-invalid`, focus).
5. Esegui `npm test -- <NomeFile>` nella cartella `react-web` e riporta il risultato; se un test fallisce, spiega se il problema è nel test o nel codice.
