import { analizzaImporto, formattaImporto } from '../src/utilita/importi';

describe('formattaImporto', () => {
  it('usa la virgola per i decimali e il punto per le migliaia', () => {
    expect(formattaImporto(123456)).toBe('1.234,56 €');
    expect(formattaImporto(1500000)).toBe('15.000,00 €');
  });

  it('mostra il segno meno per gli importi negativi', () => {
    expect(formattaImporto(-4590)).toBe('-45,90 €');
  });

  it('completa i centesimi con lo zero', () => {
    expect(formattaImporto(5)).toBe('0,05 €');
  });
});

describe('analizzaImporto', () => {
  it.each([
    ['1234,56', 123456],
    ['1.234,56', 123456],
    ['1234.56', 123456],
    ['1234', 123400],
    ['0,5', 50],
    [' 12,30 € ', 1230],
  ])('converte %s in %i centesimi', (testo, atteso) => {
    expect(analizzaImporto(testo)).toBe(atteso);
  });

  it.each(['', 'abc', '12,345', '1.23.4', '-5', '1,2,3'])('rifiuta %j', (testo) => {
    expect(analizzaImporto(testo)).toBeNull();
  });
});
