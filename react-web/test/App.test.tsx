import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import App from '../src/App';

describe('App', () => {
  it('dalla lista dei conti apre il dettaglio e torna indietro', async () => {
    render(<App />);

    await userEvent.click(await screen.findByRole('button', { name: 'Apri il conto di Mario Rossi' }));
    expect(await screen.findByRole('heading', { name: 'Conto di Mario Rossi' })).toBeInTheDocument();

    await userEvent.click(screen.getByRole('button', { name: 'Torna ai conti' }));
    expect(await screen.findByRole('heading', { name: 'I tuoi conti' })).toBeInTheDocument();
  });
});
