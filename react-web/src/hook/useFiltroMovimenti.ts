import { useMemo, useState } from 'react';
import type { Movimento, TipoMovimento } from '../api/tipi';

export interface FiltroMovimenti {
  /** Data ISO iniziale inclusa; vuota = nessun limite. */
  dal: string;
  /** Data ISO finale inclusa; vuota = nessun limite. */
  al: string;
  tipo: TipoMovimento | 'TUTTI';
  /** Cerca nella descrizione, senza distinguere maiuscole e minuscole. */
  testo: string;
}

export const FILTRO_VUOTO: FiltroMovimenti = { dal: '', al: '', tipo: 'TUTTI', testo: '' };

export interface RisultatoFiltroMovimenti {
  filtro: FiltroMovimenti;
  aggiorna: (modifiche: Partial<FiltroMovimenti>) => void;
  azzera: () => void;
  risultato: Movimento[];
  totali: { entrateCentesimi: number; usciteCentesimi: number };
  errore: string | null;
}

/** FR-R-01 · vedi docs/richieste/FR-R-01-filtro-movimenti.md (Lab R-2). */
export function useFiltroMovimenti(movimenti: Movimento[]): RisultatoFiltroMovimenti {
  const [filtro, setFiltro] = useState<FiltroMovimenti>(FILTRO_VUOTO);

  const errore =
    filtro.dal && filtro.al && filtro.dal > filtro.al
      ? 'La data iniziale non può essere successiva alla data finale'
      : null;

  const risultato = useMemo(() => {
    if (errore) return [];
    const testo = filtro.testo.trim().toLowerCase();
    return movimenti.filter(
      (m) =>
        (!filtro.dal || m.data >= filtro.dal) &&
        (!filtro.al || m.data <= filtro.al) &&
        (filtro.tipo === 'TUTTI' || m.tipo === filtro.tipo) &&
        (!testo || m.descrizione.toLowerCase().includes(testo)),
    );
  }, [movimenti, filtro, errore]);

  const totali = useMemo(
    () =>
      risultato.reduce(
        (somma, m) =>
          m.importoCentesimi >= 0
            ? { ...somma, entrateCentesimi: somma.entrateCentesimi + m.importoCentesimi }
            : { ...somma, usciteCentesimi: somma.usciteCentesimi - m.importoCentesimi },
        { entrateCentesimi: 0, usciteCentesimi: 0 },
      ),
    [risultato],
  );

  return {
    filtro,
    aggiorna: (modifiche) => setFiltro((attuale) => ({ ...attuale, ...modifiche })),
    azzera: () => setFiltro(FILTRO_VUOTO),
    risultato,
    totali,
    errore,
  };
}
