import { useState } from 'react';
import type { Movimento } from '../api/tipi';
import { formattaData } from '../utilita/date';
import { formattaImporto } from '../utilita/importi';

interface Props {
  movimento: Movimento;
}

export function RigaMovimento({ movimento }: Props) {
  const [espansa, setEspansa] = useState(false);
  const classe = movimento.importoCentesimi < 0 ? 'uscita' : 'entrata';

  return (
    <>
      <tr>
        <td>{formattaData(movimento.data)}</td>
        <td dangerouslySetInnerHTML={{ __html: movimento.descrizione }} />
        <td className={classe}>{formattaImporto(Math.abs(movimento.importoCentesimi))}</td>
        <td>
          <button type="button" onClick={() => setEspansa(!espansa)}>
            Dettagli
          </button>
        </td>
      </tr>
      {espansa && (
        <tr className="dettaglio">
          <td colSpan={4}>
            Movimento n. {movimento.id} · {movimento.tipo} · {formattaData(movimento.data)}
          </td>
        </tr>
      )}
    </>
  );
}
