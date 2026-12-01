import { http, HttpResponse } from 'msw';
import type { EsitoBonifico, RichiestaBonifico } from '../api/tipi';
import { calcolaCommissione } from './commissioni';
import { conti, movimenti } from './dati';

let prossimoIdBonifico = 1000;

export const handlers = [
  http.get('*/api/conti', () => HttpResponse.json(conti)),

  http.get('*/api/conti/:iban', ({ params }) => {
    const conto = conti.find((c) => c.iban === params.iban);
    return conto ? HttpResponse.json(conto) : HttpResponse.json({ messaggio: 'Conto non trovato' }, { status: 404 });
  }),

  http.get('*/api/conti/:iban/movimenti', ({ params }) => {
    if (!conti.some((c) => c.iban === params.iban)) {
      return HttpResponse.json({ messaggio: 'Conto non trovato' }, { status: 404 });
    }
    return HttpResponse.json(movimenti.filter((m) => m.iban === params.iban));
  }),

  // Simulazione senza stato: calcola la commissione e controlla il saldo, ma non registra movimenti.
  http.post('*/api/bonifici', async ({ request }) => {
    const dati = (await request.json()) as RichiestaBonifico;
    const ordinante = conti.find((c) => c.iban === dati.ibanOrdinante);
    if (!ordinante) {
      return HttpResponse.json({ messaggio: 'Conto ordinante non trovato' }, { status: 404 });
    }
    if (!Number.isInteger(dati.importoCentesimi) || dati.importoCentesimi <= 0) {
      return HttpResponse.json({ messaggio: 'Importo non valido' }, { status: 400 });
    }
    const giroconto = conti.some((c) => c.iban === dati.ibanBeneficiario);
    const commissioneCentesimi = calcolaCommissione(ordinante.profilo, dati.importoCentesimi, dati.istantaneo, giroconto);
    if (ordinante.saldoCentesimi < dati.importoCentesimi + commissioneCentesimi) {
      return HttpResponse.json({ messaggio: 'Saldo insufficiente' }, { status: 422 });
    }
    const esito: EsitoBonifico = { id: prossimoIdBonifico++, commissioneCentesimi, giroconto };
    return HttpResponse.json(esito, { status: 201 });
  }),
];
