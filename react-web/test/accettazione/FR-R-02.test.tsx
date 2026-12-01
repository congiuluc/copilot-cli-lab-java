import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import type { RichiestaBonifico } from '../../src/api/tipi';
import { FormBonifico } from '../../src/componenti/FormBonifico';
import { conti } from '../../src/mocks/dati';
import { server } from '../../src/mocks/server';
import { labAbilitato } from '../labAbilitati';

// FR-R-02 · Form del bonifico (Lab R-6): docs/richieste/FR-R-02-form-bonifico.md
const mario = conti[0];
const IBAN_ESTERNO = 'IT60X0542811101000000123456';

function campi() {
  return {
    iban: screen.getByLabelText('IBAN beneficiario'),
    intestatario: screen.getByLabelText('Intestatario beneficiario'),
    importo: screen.getByLabelText('Importo (€)'),
    causale: screen.getByLabelText('Causale'),
    istantaneo: screen.getByLabelText('Bonifico istantaneo'),
    invia: screen.getByRole('button', { name: 'Invia bonifico' }),
  };
}

async function compila(valori: { iban?: string; intestatario?: string; importo?: string; causale?: string }) {
  const c = campi();
  if (valori.iban) await userEvent.type(c.iban, valori.iban);
  if (valori.intestatario) await userEvent.type(c.intestatario, valori.intestatario);
  if (valori.importo) await userEvent.type(c.importo, valori.importo);
  if (valori.causale) await userEvent.type(c.causale, valori.causale);
}

const VALIDO = { iban: IBAN_ESTERNO, intestatario: 'Ferramenta Bianchi', importo: '100,00', causale: 'Fattura 12' };

describe.skipIf(!labAbilitato('LAB_R6'))('FR-R-02 · FormBonifico', () => {
  let chiamate = 0;
  const conta = () => {
    chiamate++;
  };
  beforeEach(() => {
    chiamate = 0;
    server.events.on('request:start', conta);
  });
  afterEach(() => {
    server.events.removeListener('request:start', conta);
  });

  it('segnala tutti i campi obbligatori, sposta il focus sul primo errore e non invia', async () => {
    render(<FormBonifico conto={mario} />);

    await userEvent.click(campi().invia);

    const { iban } = campi();
    expect(iban).toHaveAttribute('aria-invalid', 'true');
    expect(iban).toHaveAccessibleDescription('IBAN non valido');
    expect(iban).toHaveFocus();
    expect(campi().intestatario).toHaveAccessibleDescription('Intestatario obbligatorio');
    expect(campi().importo).toHaveAccessibleDescription('Importo non valido');
    expect(campi().causale).toHaveAccessibleDescription('Causale obbligatoria');
    expect(chiamate).toBe(0);
  });

  it('rifiuta un bonifico verso lo stesso conto', async () => {
    render(<FormBonifico conto={mario} />);
    await compila({ ...VALIDO, iban: mario.iban });

    await userEvent.click(campi().invia);

    expect(campi().iban).toHaveAccessibleDescription("Il beneficiario deve essere diverso dall'ordinante");
    expect(chiamate).toBe(0);
  });

  it('rifiuta importi non validi e causali troppo lunghe', async () => {
    render(<FormBonifico conto={mario} />);
    await compila({ ...VALIDO, importo: '0', causale: undefined });
    await userEvent.click(campi().causale);
    await userEvent.paste('a'.repeat(141));

    await userEvent.click(campi().invia);

    expect(campi().importo).toHaveAccessibleDescription('Importo non valido');
    expect(campi().causale).toHaveAccessibleDescription('Causale troppo lunga (max 140 caratteri)');
    expect(campi().importo).toHaveFocus();
    expect(chiamate).toBe(0);
  });

  it('invia i dati normalizzati, mostra la commissione e svuota il form', async () => {
    let inviato: RichiestaBonifico | undefined;
    server.use(
      http.post('*/api/bonifici', async ({ request }) => {
        inviato = (await request.json()) as RichiestaBonifico;
        return HttpResponse.json({ id: 1001, commissioneCentesimi: 100, giroconto: false }, { status: 201 });
      }),
    );
    const onEseguito = vi.fn();
    render(<FormBonifico conto={mario} onEseguito={onEseguito} />);
    await compila({ ...VALIDO, iban: 'it60 x054 2811 1010 0000 0123 456', importo: '1.234,56' });

    await userEvent.click(campi().invia);

    expect(await screen.findByRole('status')).toHaveTextContent('Bonifico eseguito: commissione 1,00 €');
    expect(inviato).toEqual({
      ibanOrdinante: mario.iban,
      ibanBeneficiario: IBAN_ESTERNO,
      intestatarioBeneficiario: 'Ferramenta Bianchi',
      importoCentesimi: 123456,
      causale: 'Fattura 12',
      istantaneo: false,
    });
    expect(onEseguito).toHaveBeenCalledWith({ id: 1001, commissioneCentesimi: 100, giroconto: false });
    expect(campi().iban).toHaveValue('');
    expect(campi().importo).toHaveValue('');
  });

  it('mostra la commissione del bonifico istantaneo calcolata dall’API', async () => {
    render(<FormBonifico conto={mario} />);
    await compila({ ...VALIDO, importo: '1234,56' });
    await userEvent.click(campi().istantaneo);

    await userEvent.click(campi().invia);

    expect(await screen.findByRole('status')).toHaveTextContent('Bonifico eseguito: commissione 2,47 €');
  });

  it('mostra l’errore del server e non chiama onEseguito', async () => {
    const onEseguito = vi.fn();
    render(<FormBonifico conto={mario} onEseguito={onEseguito} />);
    await compila({ ...VALIDO, importo: '6000' });

    await userEvent.click(campi().invia);

    expect(await screen.findByRole('alert')).toHaveTextContent('Saldo insufficiente');
    expect(onEseguito).not.toHaveBeenCalled();
    expect(campi().importo).toHaveValue('6000');
  });

  it('disabilita il pulsante durante l’invio', async () => {
    let rispondi: () => void = () => {};
    server.use(
      http.post('*/api/bonifici', async () => {
        await new Promise<void>((r) => {
          rispondi = r;
        });
        return HttpResponse.json({ id: 1002, commissioneCentesimi: 100, giroconto: false }, { status: 201 });
      }),
    );
    render(<FormBonifico conto={mario} />);
    await compila(VALIDO);

    await userEvent.click(campi().invia);

    const inCorso = await screen.findByRole('button', { name: 'Invio in corso…' });
    expect(inCorso).toBeDisabled();
    rispondi();
    await waitFor(() => expect(screen.getByRole('button', { name: 'Invia bonifico' })).toBeEnabled());
  });
});
