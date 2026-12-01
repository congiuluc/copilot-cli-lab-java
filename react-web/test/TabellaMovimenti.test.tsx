import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { TabellaMovimenti } from '../src/componenti/TabellaMovimenti';
import { movimenti } from '../src/mocks/dati';

const MARIO = 'IT69X9999901600100000000001';
const movimentiMario = movimenti.filter((m) => m.iban === MARIO);

function righeDati() {
  return screen.getAllByRole('row').filter((riga) => within(riga).queryByRole('button', { name: 'Dettagli' }));
}

function pulsanteOrdinamento() {
  return within(screen.getByRole('columnheader', { name: /data/i })).getByRole('button');
}

describe('TabellaMovimenti', () => {
  it('mostra i movimenti dal più recente', () => {
    render(<TabellaMovimenti movimenti={movimentiMario} />);

    const righe = righeDati();
    expect(righe).toHaveLength(7);
    expect(righe[0]).toHaveTextContent('Carburante');
    expect(righe[6]).toHaveTextContent('Stipendio febbraio');
  });

  it('a parità di data ordina per numero di movimento', async () => {
    render(<TabellaMovimenti movimenti={movimentiMario} />);
    await userEvent.click(pulsanteOrdinamento());

    const descrizioni = righeDati().map((riga) => riga.textContent ?? '');
    const affitto = descrizioni.findIndex((d) => d.includes('affitto marzo'));
    const commissione = descrizioni.findIndex((d) => d.includes('Commissione bonifico'));
    expect(affitto).toBeLessThan(commissione);
  });

  it('inverte l’ordine con il pulsante nell’intestazione', async () => {
    render(<TabellaMovimenti movimenti={movimentiMario} />);
    await userEvent.click(pulsanteOrdinamento());

    expect(righeDati()[0]).toHaveTextContent('Stipendio febbraio');
  });

  it('mostra il dettaglio della riga', async () => {
    render(<TabellaMovimenti movimenti={movimentiMario} />);
    const riga = righeDati().find((r) => r.textContent?.includes('Spesa supermercato'))!;

    await userEvent.click(within(riga).getByRole('button', { name: 'Dettagli' }));

    expect(screen.getByText(/Movimento n\. 6 /)).toBeInTheDocument();
  });

  it('BUG-R-01 · la riga espansa resta la stessa dopo il cambio di ordinamento', async () => {
    render(<TabellaMovimenti movimenti={movimentiMario} />);
    const riga = righeDati().find((r) => r.textContent?.includes('Spesa supermercato'))!;
    await userEvent.click(within(riga).getByRole('button', { name: 'Dettagli' }));

    await userEvent.click(pulsanteOrdinamento());

    expect(screen.getByText(/Movimento n\. 6 /)).toBeInTheDocument();
  });
});
