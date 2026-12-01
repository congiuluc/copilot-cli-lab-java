import type { Profilo } from '../api/tipi';

/** Regole di docs/dominio.md, in centesimi. Il giroconto (beneficiario della Banca Demo) è gratuito. */
export function calcolaCommissione(
  profilo: Profilo,
  importoCentesimi: number,
  istantaneo: boolean,
  giroconto: boolean,
): number {
  if (giroconto) {
    return 0;
  }
  if (istantaneo) {
    // 0,2% arrotondato HALF_UP, minimo 0,50 € e massimo 5,00 €.
    const base = Math.min(500, Math.max(50, Math.floor((importoCentesimi * 2 + 500) / 1000)));
    return profilo === 'PREMIUM' ? Math.floor((base + 1) / 2) : base;
  }
  switch (profilo) {
    case 'PREMIUM':
      return 0;
    case 'GIOVANI':
      return importoCentesimi <= 500000 ? 0 : 50;
    default:
      return 100;
  }
}
