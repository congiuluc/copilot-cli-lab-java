import { TIPI_MOVIMENTO, type TipoMovimento } from '../api/tipi';
import type { RisultatoFiltroMovimenti } from '../hook/useFiltroMovimenti';
import { formattaImporto } from '../utilita/importi';

type Props = Pick<RisultatoFiltroMovimenti, 'filtro' | 'aggiorna' | 'azzera' | 'totali' | 'errore'>;

export function FiltroMovimenti({ filtro, aggiorna, azzera, totali, errore }: Props) {
  return (
    <fieldset className="filtri">
      <legend>Filtra i movimenti</legend>
      <label>
        Dal <input type="date" value={filtro.dal} onChange={(e) => aggiorna({ dal: e.target.value })} />
      </label>
      <label>
        Al <input type="date" value={filtro.al} onChange={(e) => aggiorna({ al: e.target.value })} />
      </label>
      <label>
        Tipo movimento{' '}
        <select value={filtro.tipo} onChange={(e) => aggiorna({ tipo: e.target.value as TipoMovimento | 'TUTTI' })}>
          <option value="TUTTI">Tutti</option>
          {TIPI_MOVIMENTO.map((tipo) => (
            <option key={tipo} value={tipo}>
              {tipo}
            </option>
          ))}
        </select>
      </label>
      <label>
        Cerca nella descrizione{' '}
        <input type="search" value={filtro.testo} onChange={(e) => aggiorna({ testo: e.target.value })} />
      </label>
      <button type="button" onClick={azzera}>
        Azzera filtri
      </button>
      {errore ? (
        <p role="alert">{errore}</p>
      ) : (
        <p>
          Entrate: {formattaImporto(totali.entrateCentesimi)} · Uscite: {formattaImporto(totali.usciteCentesimi)}
        </p>
      )}
    </fieldset>
  );
}
