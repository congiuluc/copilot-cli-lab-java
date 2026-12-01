import { formattaIban } from '../utilita/iban';
import { formattaImporto } from '../utilita/importi';
import { useConti } from '../hook/useConti';

interface Props {
  onApri: (iban: string) => void;
}

export function ListaConti({ onApri }: Props) {
  const { conti, caricamento, errore } = useConti();

  if (caricamento) return <p>Caricamento dei conti…</p>;
  if (errore) return <p role="alert">Impossibile caricare i conti: {errore}</p>;

  return (
    <section>
      <h2>I tuoi conti</h2>
      <ul className="lista-conti">
        {conti.map((conto) => (
          <li key={conto.iban}>
            <strong>{conto.intestatario}</strong> · {conto.profilo}
            <br />
            <span className="iban">{formattaIban(conto.iban)}</span>
            <br />
            Saldo: {formattaImporto(conto.saldoCentesimi)}{' '}
            <button type="button" onClick={() => onApri(conto.iban)} aria-label={`Apri il conto di ${conto.intestatario}`}>
              Apri
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
