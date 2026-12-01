import { act, render, screen } from '@testing-library/react';
import { ScadenzaSessione } from '../src/componenti/ScadenzaSessione';

describe('ScadenzaSessione', () => {
  beforeEach(() => vi.useFakeTimers());
  afterEach(() => vi.useRealTimers());

  it('parte da 5:00', () => {
    render(<ScadenzaSessione />);

    expect(screen.getByText('Sessione: 5:00')).toBeInTheDocument();
  });

  it('BUG-R-03 · il conto alla rovescia scende di un secondo ogni secondo', () => {
    render(<ScadenzaSessione />);

    act(() => {
      vi.advanceTimersByTime(3000);
    });

    expect(screen.getByText('Sessione: 4:57')).toBeInTheDocument();
  });
});
