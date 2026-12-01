import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import { avviaSessioneDemo } from './api/sessione';
import './stile.css';

async function avvia() {
  // Non c'è un back-end: le API sono simulate da MSW anche nella build di anteprima.
  const { worker } = await import('./mocks/browser');
  await worker.start({ onUnhandledRequest: 'bypass', quiet: true });
  avviaSessioneDemo();

  createRoot(document.getElementById('root')!).render(
    <StrictMode>
      <App />
    </StrictMode>,
  );
}

void avvia();
