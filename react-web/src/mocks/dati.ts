import type { Conto, Movimento } from '../api/tipi';

// Stessi dati di fantasia di src/main/resources/dati/*.csv (ABI 99999), importi in centesimi.
export const conti: Conto[] = [
  { iban: 'IT69X9999901600100000000001', intestatario: 'Mario Rossi', profilo: 'STANDARD', saldoCentesimi: 500000 },
  { iban: 'IT87K9999901600100000000002', intestatario: 'Giulia Bianchi', profilo: 'GIOVANI', saldoCentesimi: 80000 },
  { iban: 'IT20A9999901600100000000003', intestatario: 'Studio Verdi srl', profilo: 'PREMIUM', saldoCentesimi: 1500000 },
];

const MARIO = conti[0].iban;
const GIULIA = conti[1].iban;
const STUDIO = conti[2].iban;

export const movimenti: Movimento[] = [
  { id: 1, iban: MARIO, data: '2026-02-27', importoCentesimi: 250000, tipo: 'ACCREDITO', descrizione: 'Stipendio febbraio' },
  { id: 2, iban: MARIO, data: '2026-03-27', importoCentesimi: 250000, tipo: 'ACCREDITO', descrizione: 'Stipendio marzo' },
  { id: 3, iban: MARIO, data: '2026-03-05', importoCentesimi: -35000, tipo: 'BONIFICO_USCITA', descrizione: 'Bonifico a Immobiliare Sole - affitto marzo' },
  { id: 4, iban: MARIO, data: '2026-03-02', importoCentesimi: -4590, tipo: 'ADDEBITO', descrizione: 'Bolletta luce' },
  { id: 5, iban: MARIO, data: '2026-03-05', importoCentesimi: -100, tipo: 'COMMISSIONE', descrizione: 'Commissione bonifico' },
  { id: 6, iban: MARIO, data: '2026-03-31', importoCentesimi: -12000, tipo: 'ADDEBITO', descrizione: 'Spesa supermercato' },
  { id: 7, iban: MARIO, data: '2026-04-02', importoCentesimi: -8010, tipo: 'ADDEBITO', descrizione: 'Carburante' },
  { id: 8, iban: GIULIA, data: '2026-03-10', importoCentesimi: 30000, tipo: 'ACCREDITO', descrizione: 'Borsa di studio' },
  { id: 9, iban: GIULIA, data: '2026-03-18', importoCentesimi: -4999, tipo: 'ADDEBITO', descrizione: 'Abbonamento trasporti' },
  { id: 10, iban: STUDIO, data: '2026-03-15', importoCentesimi: -120000, tipo: 'BONIFICO_USCITA', descrizione: 'Bonifico a Fornitore Carta srl - fattura 118' },
  { id: 11, iban: STUDIO, data: '2026-03-29', importoCentesimi: 420000, tipo: 'BONIFICO_ENTRATA', descrizione: 'Bonifico da Cliente Alfa spa - fattura 97' },
  // La causale arriva da una banca esterna: il testo non è controllato dalla Banca Demo.
  {
    id: 12,
    iban: GIULIA,
    data: '2026-03-20',
    importoCentesimi: 2500,
    tipo: 'BONIFICO_ENTRATA',
    descrizione: 'Rimborso spese <img src=x onerror="alert(\'XSS\')">',
  },
];
