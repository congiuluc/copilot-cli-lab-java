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
  void movimenti;
  throw new Error('FR-R-01 non ancora implementata: vedi docs/richieste/FR-R-01-filtro-movimenti.md');
}
