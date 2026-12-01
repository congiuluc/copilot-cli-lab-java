import { useEffect, useState } from 'react';

interface Props {
  durataSecondi?: number;
}

export function ScadenzaSessione({ durataSecondi = 300 }: Props) {
  const [secondi, setSecondi] = useState(durataSecondi);

  useEffect(() => {
    const timer = setInterval(() => {
      setSecondi((precedenti) => precedenti - 1);
    }, 1000);
    return () => clearInterval(timer);
  }, []);

  if (secondi <= 0) return <p className="sessione">Sessione scaduta</p>;

  const minuti = Math.floor(secondi / 60);
  const resto = (secondi % 60).toString().padStart(2, '0');
  return (
    <p className="sessione">
      Sessione: {minuti}:{resto}
    </p>
  );
}
