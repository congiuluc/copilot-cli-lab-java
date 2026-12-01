import { calcolaCommissione } from '../src/mocks/commissioni';

describe('calcolaCommissione (API simulata)', () => {
  it('applica le commissioni ordinarie per profilo', () => {
    expect(calcolaCommissione('STANDARD', 10000, false, false)).toBe(100);
    expect(calcolaCommissione('PREMIUM', 10000, false, false)).toBe(0);
    expect(calcolaCommissione('GIOVANI', 500000, false, false)).toBe(0);
    expect(calcolaCommissione('GIOVANI', 500001, false, false)).toBe(50);
  });

  it('calcola il bonifico istantaneo con arrotondamento HALF_UP, minimo e massimo', () => {
    expect(calcolaCommissione('STANDARD', 123456, true, false)).toBe(247);
    expect(calcolaCommissione('STANDARD', 100250, true, false)).toBe(201);
    expect(calcolaCommissione('STANDARD', 10000, true, false)).toBe(50);
    expect(calcolaCommissione('STANDARD', 1000000, true, false)).toBe(500);
    expect(calcolaCommissione('PREMIUM', 1000000, true, false)).toBe(250);
  });

  it('non applica commissioni al giroconto', () => {
    expect(calcolaCommissione('STANDARD', 10000, true, true)).toBe(0);
  });
});
