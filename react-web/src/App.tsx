import { useState } from 'react';
import { DettaglioConto } from './componenti/DettaglioConto';
import { ListaConti } from './componenti/ListaConti';
import { PaginaBonifico } from './componenti/PaginaBonifico';
import { ScadenzaSessione } from './componenti/ScadenzaSessione';

type Vista = { nome: 'conti' } | { nome: 'conto'; iban: string } | { nome: 'bonifico'; iban: string };

export default function App() {
  const [vista, setVista] = useState<Vista>({ nome: 'conti' });

  return (
    <div className="app">
      <header>
        <h1>Banca Demo Web</h1>
        <ScadenzaSessione />
      </header>
      <main>
        {vista.nome === 'conti' && <ListaConti onApri={(iban) => setVista({ nome: 'conto', iban })} />}
        {vista.nome === 'conto' && (
          <DettaglioConto
            iban={vista.iban}
            onCambiaConto={(iban) => setVista({ nome: 'conto', iban })}
            onNuovoBonifico={() => setVista({ nome: 'bonifico', iban: vista.iban })}
            onIndietro={() => setVista({ nome: 'conti' })}
          />
        )}
        {vista.nome === 'bonifico' && (
          <PaginaBonifico iban={vista.iban} onIndietro={() => setVista({ nome: 'conto', iban: vista.iban })} />
        )}
      </main>
      <footer>Dati di fantasia · solo per il workshop</footer>
    </div>
  );
}
