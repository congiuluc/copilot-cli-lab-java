import { render, screen } from '@testing-library/react';
import { DettaglioConto } from '../src/componenti/DettaglioConto';

const MARIO = 'IT69X9999901600100000000001';
const GIULIA = 'IT87K9999901600100000000002';

describe('DettaglioConto', () => {
  it('mostra intestatario, saldo e movimenti del conto', async () => {
    render(<DettaglioConto iban={MARIO} onCambiaConto={() => {}} />);

    expect(await screen.findByRole('heading', { name: 'Conto di Mario Rossi' })).toBeInTheDocument();
    expect(screen.getByText(/Saldo: 5\.000,00 €/)).toBeInTheDocument();
    expect(await screen.findByText('Stipendio marzo')).toBeInTheDocument();
  });

  it('BUG-R-02 · cambiando conto mostra i movimenti del nuovo conto', async () => {
    const { rerender } = render(<DettaglioConto iban={MARIO} onCambiaConto={() => {}} />);
    expect(await screen.findByText('Stipendio marzo')).toBeInTheDocument();

    rerender(<DettaglioConto iban={GIULIA} onCambiaConto={() => {}} />);

    expect(await screen.findByRole('heading', { name: 'Conto di Giulia Bianchi' })).toBeInTheDocument();
    expect(await screen.findByText('Borsa di studio')).toBeInTheDocument();
    expect(screen.queryByText('Stipendio marzo')).not.toBeInTheDocument();
  });
});
