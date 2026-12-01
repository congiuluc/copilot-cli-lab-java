import { useState } from 'react';
import type { Movimento } from '../api/tipi';
import { RigaMovimento } from './RigaMovimento';

interface Props {
  movimenti: Movimento[];
}

function confronta(a: Movimento, b: Movimento): number {
  return a.data === b.data ? a.id - b.id : a.data.localeCompare(b.data);
}

export function TabellaMovimenti({ movimenti }: Props) {
  const [crescente, setCrescente] = useState(false);

  if (movimenti.length === 0) return <p>Nessun movimento.</p>;

  const ordinati = [...movimenti].sort((a, b) => (crescente ? confronta(a, b) : confronta(b, a)));

  return (
    <table className="movimenti">
      <thead>
        <tr>
          <th>
            Data{' '}
            <button type="button" onClick={() => setCrescente(!crescente)}>
              {crescente ? '↑' : '↓'}
            </button>
          </th>
          <th>Descrizione</th>
          <th>Importo</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {ordinati.map((movimento, indice) => (
          <RigaMovimento key={indice} movimento={movimento} />
        ))}
      </tbody>
    </table>
  );
}
