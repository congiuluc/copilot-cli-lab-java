import { useEffect, useState } from 'react';
import { api } from '../api/client';
import type { Movimento } from '../api/tipi';

export function useMovimenti(iban: string) {
  const [movimenti, setMovimenti] = useState<Movimento[]>([]);
  const [caricamento, setCaricamento] = useState(true);
  const [errore, setErrore] = useState<string | null>(null);

  useEffect(() => {
    let annullato = false;
    setCaricamento(true);
    api
      .movimenti(iban)
      .then((dati) => {
        if (!annullato) {
          setMovimenti(dati);
          setErrore(null);
        }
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
    // I movimenti si caricano una volta sola all'apertura della pagina.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return { movimenti, caricamento, errore };
}
