const CHIAVE_TOKEN = 'banca-demo-token';

export function salvaToken(token: string): void {
  localStorage.setItem(CHIAVE_TOKEN, token);
}

export function leggiToken(): string | null {
  return localStorage.getItem(CHIAVE_TOKEN);
}

/** Simula il login: nella demo non c'è un vero server di autenticazione. */
export function avviaSessioneDemo(): void {
  if (!leggiToken()) {
    salvaToken(`demo-token-${Date.now()}`);
  }
}
