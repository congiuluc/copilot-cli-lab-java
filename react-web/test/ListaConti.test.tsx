import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ListaConti } from '../src/componenti/ListaConti';

describe('ListaConti', () => {
  it('mostra i tre conti dimostrativi con il saldo', async () => {
    render(<ListaConti onApri={() => {}} />);

    expect(await screen.findByRole('heading', { name: 'I tuoi conti' })).toBeInTheDocument();
    expect(screen.getAllByRole('listitem')).toHaveLength(3);
    expect(screen.getByText(/Saldo: 5\.000,00 €/)).toBeInTheDocument();
  });

  it('apre il conto scelto', async () => {
    const onApri = vi.fn();
    render(<ListaConti onApri={onApri} />);

    await userEvent.click(await screen.findByRole('button', { name: 'Apri il conto di Giulia Bianchi' }));

    expect(onApri).toHaveBeenCalledWith('IT87K9999901600100000000002');
  });
});
