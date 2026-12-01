import { useRef, useState, type FormEvent } from 'react';
import { api } from '../api/client';
import type { Conto, EsitoBonifico } from '../api/tipi';
import { ibanValido, normalizzaIban } from '../utilita/iban';
import { analizzaImporto, formattaImporto } from '../utilita/importi';

export interface PropsFormBonifico {
  conto: Conto;
  onEseguito?: (esito: EsitoBonifico) => void;
}

type NomeCampo = 'iban' | 'intestatario' | 'importo' | 'causale';
type Errori = Partial<Record<NomeCampo, string>>;

const CAMPI_VUOTI = { iban: '', intestatario: '', importo: '', causale: '', istantaneo: false };
const ORDINE: NomeCampo[] = ['iban', 'intestatario', 'importo', 'causale'];

function valida(valori: typeof CAMPI_VUOTI, ibanOrdinante: string): Errori {
  const errori: Errori = {};
  if (!ibanValido(valori.iban)) {
    errori.iban = 'IBAN non valido';
  } else if (normalizzaIban(valori.iban) === ibanOrdinante) {
    errori.iban = "Il beneficiario deve essere diverso dall'ordinante";
  }
  if (!valori.intestatario.trim()) errori.intestatario = 'Intestatario obbligatorio';
  const importo = analizzaImporto(valori.importo);
  if (importo === null || importo <= 0) errori.importo = 'Importo non valido';
  if (!valori.causale.trim()) {
    errori.causale = 'Causale obbligatoria';
  } else if (valori.causale.trim().length > 140) {
    errori.causale = 'Causale troppo lunga (max 140 caratteri)';
  }
  return errori;
}

/** FR-R-02 · vedi docs/richieste/FR-R-02-form-bonifico.md (Lab R-6). */
export function FormBonifico({ conto, onEseguito }: PropsFormBonifico) {
  const [valori, setValori] = useState(CAMPI_VUOTI);
  const [errori, setErrori] = useState<Errori>({});
  const [invioInCorso, setInvioInCorso] = useState(false);
  const [esito, setEsito] = useState<string | null>(null);
  const [erroreServer, setErroreServer] = useState<string | null>(null);
  const riferimenti = useRef<Partial<Record<NomeCampo, HTMLInputElement | null>>>({});

  async function invia(evento: FormEvent) {
    evento.preventDefault();
    setEsito(null);
    setErroreServer(null);
    const nuoviErrori = valida(valori, conto.iban);
    setErrori(nuoviErrori);
    const primo = ORDINE.find((campo) => nuoviErrori[campo]);
    if (primo) {
      riferimenti.current[primo]?.focus();
      return;
    }

    setInvioInCorso(true);
    try {
      const risposta = await api.inviaBonifico({
        ibanOrdinante: conto.iban,
        ibanBeneficiario: normalizzaIban(valori.iban),
        intestatarioBeneficiario: valori.intestatario.trim(),
        importoCentesimi: analizzaImporto(valori.importo)!,
        causale: valori.causale.trim(),
        istantaneo: valori.istantaneo,
      });
      setEsito(`Bonifico eseguito: commissione ${formattaImporto(risposta.commissioneCentesimi)}`);
      setValori(CAMPI_VUOTI);
      onEseguito?.(risposta);
    } catch (e) {
      setErroreServer((e as Error).message);
    } finally {
      setInvioInCorso(false);
    }
  }

  function campo(nome: NomeCampo, etichetta: string) {
    const idErrore = `bonifico-${nome}-errore`;
    return (
      <div className="campo">
        <label htmlFor={`bonifico-${nome}`}>{etichetta}</label>
        <input
          id={`bonifico-${nome}`}
          ref={(el) => {
            riferimenti.current[nome] = el;
          }}
          value={valori[nome]}
          onChange={(e) => setValori({ ...valori, [nome]: e.target.value })}
          aria-invalid={errori[nome] ? true : undefined}
          aria-describedby={errori[nome] ? idErrore : undefined}
        />
        {errori[nome] && (
          <p id={idErrore} className="errore">
            {errori[nome]}
          </p>
        )}
      </div>
    );
  }

  return (
    <form onSubmit={invia} noValidate>
      {campo('iban', 'IBAN beneficiario')}
      {campo('intestatario', 'Intestatario beneficiario')}
      {campo('importo', 'Importo (€)')}
      {campo('causale', 'Causale')}
      <label>
        <input
          type="checkbox"
          checked={valori.istantaneo}
          onChange={(e) => setValori({ ...valori, istantaneo: e.target.checked })}
        />{' '}
        Bonifico istantaneo
      </label>
      <button type="submit" disabled={invioInCorso}>
        {invioInCorso ? 'Invio in corso…' : 'Invia bonifico'}
      </button>
      {esito && <p role="status">{esito}</p>}
      {erroreServer && <p role="alert">{erroreServer}</p>}
    </form>
  );
}
