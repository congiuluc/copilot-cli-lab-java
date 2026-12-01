import { useEffect, useState } from 'react';
import { api } from '../api/client';
import type { Conto } from '../api/tipi';

export function useConto(iban: string) {
  const [conto, setConto] = useState<Conto | null>(null);
  const [errore, setErrore] = useState<string | null>(null);

  useEffect(() => {
    let annullato = false;
    setErrore(null);
    api
      .conto(iban)
      .then((dati) => {
        if (!annullato) setConto(dati);
      })
      .catch((e: Error) => {
        if (!annullato) setErrore(e.message);
      });
    return () => {
      annullato = true;
    };
  }, [iban]);

  return { conto, errore };
}
