import { act, fireEvent, render, renderHook, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { DettaglioConto } from '../../src/componenti/DettaglioConto';
import { FILTRO_VUOTO, useFiltroMovimenti } from '../../src/hook/useFiltroMovimenti';
import { movimenti } from '../../src/mocks/dati';
import { labAbilitato } from '../labAbilitati';

// FR-R-01 · Filtro dei movimenti (Lab R-2): docs/richieste/FR-R-01-filtro-movimenti.md
const MARIO = 'IT69X9999901600100000000001';
const movimentiMario = movimenti.filter((m) => m.iban === MARIO);

function ids(lista: { id: number }[]): number[] {
  return lista.map((m) => m.id).sort((a, b) => a - b);
}

describe.skipIf(!labAbilitato('LAB_R2'))('FR-R-01 · useFiltroMovimenti', () => {
  it('senza filtri restituisce tutti i movimenti e i totali', () => {
    const { result } = renderHook(() => useFiltroMovimenti(movimentiMario));

    expect(result.current.filtro).toEqual(FILTRO_VUOTO);
    expect(ids(result.current.risultato)).toEqual([1, 2, 3, 4, 5, 6, 7]);
    expect(result.current.totali).toEqual({ entrateCentesimi: 500000, usciteCentesimi: 59700 });
    expect(result.current.errore).toBeNull();
  });

  it('filtra per periodo con date incluse', () => {
    const { result } = renderHook(() => useFiltroMovimenti(movimentiMario));

    act(() => result.current.aggiorna({ dal: '2026-03-05', al: '2026-03-31' }));

    expect(ids(result.current.risultato)).toEqual([2, 3, 5, 6]);
    expect(result.current.totali).toEqual({ entrateCentesimi: 250000, usciteCentesimi: 47100 });
  });

  it('una data vuota non pone limiti', () => {
    const { result } = renderHook(() => useFiltroMovimenti(movimentiMario));

    act(() => result.current.aggiorna({ dal: '2026-03-31' }));

    expect(ids(result.current.risultato)).toEqual([6, 7]);
  });

  it('filtra per tipo e per testo senza distinguere maiuscole e minuscole', () => {
    const { result } = renderHook(() => useFiltroMovimenti(movimentiMario));

    act(() => result.current.aggiorna({ tipo: 'ADDEBITO' }));
    expect(ids(result.current.risultato)).toEqual([4, 6, 7]);

    act(() => result.current.aggiorna({ tipo: 'TUTTI', testo: 'STIPENDIO' }));
    expect(ids(result.current.risultato)).toEqual([1, 2]);

    act(() => result.current.aggiorna({ tipo: 'ADDEBITO', testo: 'luce' }));
    expect(ids(result.current.risultato)).toEqual([4]);
  });

  it('segnala un periodo non valido e non mostra movimenti', () => {
    const { result } = renderHook(() => useFiltroMovimenti(movimentiMario));

    act(() => result.current.aggiorna({ dal: '2026-04-01', al: '2026-03-01' }));

    expect(result.current.risultato).toEqual([]);
    expect(result.current.errore).toBe('La data iniziale non può essere successiva alla data finale');
  });

  it('azzera riporta il filtro vuoto', () => {
    const { result } = renderHook(() => useFiltroMovimenti(movimentiMario));
    act(() => result.current.aggiorna({ tipo: 'COMMISSIONE', testo: 'x' }));

    act(() => result.current.azzera());

    expect(result.current.filtro).toEqual(FILTRO_VUOTO);
    expect(result.current.risultato).toHaveLength(7);
  });

  it('non modifica l’elenco ricevuto', () => {
    const copia = movimentiMario.map((m) => ({ ...m }));
    const { result } = renderHook(() => useFiltroMovimenti(movimentiMario));

    act(() => result.current.aggiorna({ tipo: 'ADDEBITO', dal: '2026-03-01' }));

    expect(movimentiMario).toEqual(copia);
  });
});

describe.skipIf(!labAbilitato('LAB_R2'))('FR-R-01 · filtri nel dettaglio del conto', () => {
  it('filtra la tabella e azzera i filtri', async () => {
    render(<DettaglioConto iban={MARIO} onCambiaConto={() => {}} />);
    expect(await screen.findByText('Stipendio marzo')).toBeInTheDocument();

    await userEvent.selectOptions(screen.getByLabelText('Tipo movimento'), 'ADDEBITO');
    expect(screen.queryByText('Stipendio marzo')).not.toBeInTheDocument();
    expect(screen.getByText('Carburante')).toBeInTheDocument();

    await userEvent.type(screen.getByLabelText('Cerca nella descrizione'), 'luce');
    expect(screen.queryByText('Carburante')).not.toBeInTheDocument();
    expect(screen.getByText('Bolletta luce')).toBeInTheDocument();

    await userEvent.click(screen.getByRole('button', { name: 'Azzera filtri' }));
    expect(screen.getByText('Stipendio marzo')).toBeInTheDocument();
  });

  it('mostra l’errore sul periodo in modo accessibile', async () => {
    render(<DettaglioConto iban={MARIO} onCambiaConto={() => {}} />);
    expect(await screen.findByText('Stipendio marzo')).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText('Dal'), { target: { value: '2026-04-01' } });
    fireEvent.change(screen.getByLabelText('Al'), { target: { value: '2026-03-01' } });

    expect(screen.getByRole('alert')).toHaveTextContent('La data iniziale non può essere successiva alla data finale');
  });
});
