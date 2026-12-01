export type Profilo = 'STANDARD' | 'GIOVANI' | 'PREMIUM';

export interface Conto {
  iban: string;
  intestatario: string;
  profilo: Profilo;
  saldoCentesimi: number;
}

export type TipoMovimento = 'ACCREDITO' | 'ADDEBITO' | 'BONIFICO_ENTRATA' | 'BONIFICO_USCITA' | 'COMMISSIONE';

export const TIPI_MOVIMENTO: TipoMovimento[] = [
  'ACCREDITO',
  'ADDEBITO',
  'BONIFICO_ENTRATA',
  'BONIFICO_USCITA',
  'COMMISSIONE',
];

export interface Movimento {
  id: number;
  iban: string;
  /** Data ISO `AAAA-MM-GG`. */
  data: string;
  /** Positivo per le entrate, negativo per le uscite. */
  importoCentesimi: number;
  tipo: TipoMovimento;
  descrizione: string;
}

export interface RichiestaBonifico {
  ibanOrdinante: string;
  ibanBeneficiario: string;
  intestatarioBeneficiario: string;
  importoCentesimi: number;
  causale: string;
  istantaneo: boolean;
}

export interface EsitoBonifico {
  id: number;
  commissioneCentesimi: number;
  giroconto: boolean;
}
