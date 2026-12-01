import { useConto } from '../hook/useConto';
import { FormBonifico } from './FormBonifico';

interface Props {
  iban: string;
  onIndietro: () => void;
}

export function PaginaBonifico({ iban, onIndietro }: Props) {
  const { conto, errore } = useConto(iban);

  if (errore) return <p role="alert">Impossibile caricare il conto: {errore}</p>;
  if (!conto) return <p>Caricamento del conto…</p>;

  return (
    <section>
      <h2>Nuovo bonifico da {conto.intestatario}</h2>
      <FormBonifico conto={conto} />
      <button type="button" onClick={onIndietro}>
        Torna al conto
      </button>
    </section>
  );
}
