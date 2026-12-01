import { formattaIban, ibanValido, normalizzaIban } from '../src/utilita/iban';
import { conti } from '../src/mocks/dati';

describe('iban', () => {
  it('normalizza spazi e minuscole', () => {
    expect(normalizzaIban(' it69 x999 9901 6001 0000 0000 001 ')).toBe('IT69X9999901600100000000001');
  });

  it('accetta gli IBAN dei conti dimostrativi', () => {
    for (const conto of conti) {
      expect(ibanValido(conto.iban)).toBe(true);
    }
  });

  it('accetta un IBAN scritto con spazi e minuscole', () => {
    expect(ibanValido('it69 x999 9901 6001 0000 0000 001')).toBe(true);
  });

  it('rifiuta cifre di controllo sbagliate e formati non validi', () => {
    expect(ibanValido('IT70X9999901600100000000001')).toBe(false);
    expect(ibanValido('IT69X99999')).toBe(false);
    expect(ibanValido('')).toBe(false);
  });

  it('formatta a gruppi di quattro caratteri', () => {
    expect(formattaIban('IT69X9999901600100000000001')).toBe('IT69 X999 9901 6001 0000 0000 001');
  });
});
