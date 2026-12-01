/** Formatta centesimi come `1.234,56 €` (segno meno per i negativi). */
export function formattaImporto(centesimi: number): string {
  const segno = centesimi < 0 ? '-' : '';
  const assoluto = Math.abs(centesimi);
  const euro = Math.floor(assoluto / 100)
    .toString()
    .replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  const cent = (assoluto % 100).toString().padStart(2, '0');
  return `${segno}${euro},${cent} €`;
}

const FORMATO_ITALIANO = /^(\d{1,3}(\.\d{3})+|\d+)(,\d{1,2})?$/;
const FORMATO_PUNTO = /^\d+\.\d{1,2}$/;

/**
 * Converte il testo scritto dall'utente in centesimi.
 * Accetta `1234,56`, `1.234,56`, `1234.56` e `1234`; restituisce `null` se il formato non è valido.
 */
export function analizzaImporto(testo: string): number | null {
  const pulito = testo.replace(/[\s€]/g, '');
  let euro: string;
  let decimali = '';
  if (FORMATO_ITALIANO.test(pulito)) {
    [euro, decimali = ''] = pulito.replace(/\./g, '').split(',');
  } else if (FORMATO_PUNTO.test(pulito)) {
    [euro, decimali] = pulito.split('.');
  } else {
    return null;
  }
  return Number(euro) * 100 + Number(decimali.padEnd(2, '0'));
}
