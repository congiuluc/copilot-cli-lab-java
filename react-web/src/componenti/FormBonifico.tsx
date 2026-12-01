import type { Conto, EsitoBonifico } from '../api/tipi';

export interface PropsFormBonifico {
  conto: Conto;
  onEseguito?: (esito: EsitoBonifico) => void;
}

/** FR-R-02 · vedi docs/richieste/FR-R-02-form-bonifico.md (Lab R-6). */
export function FormBonifico({ conto }: PropsFormBonifico) {
  return <p>Funzione non ancora disponibile (FR-R-02). Conto ordinante: {conto.intestatario}.</p>;
}
