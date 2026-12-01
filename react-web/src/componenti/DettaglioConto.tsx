import { useConti } from '../hook/useConti';
import { useConto } from '../hook/useConto';
import { useFiltroMovimenti } from '../hook/useFiltroMovimenti';
import { useMovimenti } from '../hook/useMovimenti';
import { formattaIban } from '../utilita/iban';
import { formattaImporto } from '../utilita/importi';
import { FiltroMovimenti } from './FiltroMovimenti';
import { TabellaMovimenti } from './TabellaMovimenti';

interface Props {
  iban: string;
  onCambiaConto: (iban: string) => void;
  onNuovoBonifico?: () => void;
  onIndietro?: () => void;
}

export function DettaglioConto({ iban, onCambiaConto, onNuovoBonifico, onIndietro }: Props) {
  const { conti } = useConti();
  const { conto, errore: erroreConto } = useConto(iban);
  const { movimenti, caricamento, errore } = useMovimenti(iban);
  const filtro = useFiltroMovimenti(movimenti);

  if (erroreConto) return <p role="alert">Impossibile caricare il conto: {erroreConto}</p>;
  if (!conto) return <p>Caricamento del conto…</p>;

  return (
    <section>
      <h2>Conto di {conto.intestatario}</h2>
      <p>
        <span className="iban">{formattaIban(conto.iban)}</span> · {conto.profilo} · Saldo:{' '}
        {formattaImporto(conto.saldoCentesimi)}
      </p>
      <div className="azioni">
        <label>
          Conto{' '}
          <select value={iban} onChange={(e) => onCambiaConto(e.target.value)}>
            {conti.map((c) => (
              <option key={c.iban} value={c.iban}>
                {c.intestatario}
              </option>
            ))}
          </select>
        </label>
        {onNuovoBonifico && (
          <button type="button" onClick={onNuovoBonifico}>
            Nuovo bonifico
          </button>
        )}
        {onIndietro && (
          <button type="button" onClick={onIndietro}>
            Torna ai conti
          </button>
        )}
      </div>
      <h3>Movimenti</h3>
      {caricamento && <p>Caricamento dei movimenti…</p>}
      {errore && <p role="alert">Impossibile caricare i movimenti: {errore}</p>}
      {!caricamento && !errore && (
        <>
          <FiltroMovimenti {...filtro} />
          <TabellaMovimenti movimenti={filtro.risultato} />
        </>
      )}
    </section>
  );
}
