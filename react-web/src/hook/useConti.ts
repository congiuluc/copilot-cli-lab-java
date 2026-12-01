import { useEffect, useState } from 'react';
import { api } from '../api/client';
import type { Conto } from '../api/tipi';

export function useConti() {
  const [conti, setConti] = useState<Conto[]>([]);
  const [caricamento, setCaricamento] = useState(true);
  const [errore, setErrore] = useState<string | null>(null);

  useEffect(() => {
    let annullato = false;
    api
      .conti()
      .then((dati) => {
        if (!annullato) setConti(dati);
      })
      .catch((e: Error) => {
        if (!annullato) setErrore(e.message);
      })
      .finally(() => {
        if (!annullato) setCaricamento(false);
      });
    return () => {
      annullato = true;
    };
  }, []);

  return { conti, caricamento, errore };
}
