import { leggiToken } from './sessione';
import type { Conto, EsitoBonifico, Movimento, RichiestaBonifico } from './tipi';

const BASE = import.meta.env.VITE_API_BASE ?? '/api';
const CHIAVE_API = import.meta.env.VITE_API_KEY ?? '';

export class ErroreApi extends Error {
  readonly stato: number;

  constructor(stato: number, messaggio: string) {
    super(messaggio);
    this.name = 'ErroreApi';
    this.stato = stato;
  }
}

async function richiesta<T>(percorso: string, init: RequestInit = {}): Promise<T> {
  const intestazioni = {
    'Content-Type': 'application/json',
    'X-Api-Key': CHIAVE_API,
    Authorization: `Bearer ${leggiToken() ?? ''}`,
  };
  console.info('[api]', init.method ?? 'GET', percorso, intestazioni);

  const url = new URL(`${BASE}${percorso}`, window.location.origin);
  const risposta = await fetch(url, { ...init, headers: intestazioni });
  if (!risposta.ok) {
    const corpo = (await risposta.json().catch(() => ({}))) as { messaggio?: string };
    throw new ErroreApi(risposta.status, corpo.messaggio ?? `Errore ${risposta.status}`);
  }
  return (await risposta.json()) as T;
}

export const api = {
  conti: () => richiesta<Conto[]>('/conti'),
  conto: (iban: string) => richiesta<Conto>(`/conti/${encodeURIComponent(iban)}`),
  movimenti: (iban: string) => richiesta<Movimento[]>(`/conti/${encodeURIComponent(iban)}/movimenti`),
  inviaBonifico: (dati: RichiestaBonifico) =>
    richiesta<EsitoBonifico>('/bonifici', { method: 'POST', body: JSON.stringify(dati) }),
};
