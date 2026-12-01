/** Toglie gli spazi e porta in maiuscolo. */
export function normalizzaIban(iban: string): string {
  return iban.replace(/\s+/g, '').toUpperCase();
}

/** Controllo di formato e cifre di controllo (mod 97, ISO 13616). */
export function ibanValido(iban: string): boolean {
  const normalizzato = normalizzaIban(iban);
  if (!/^[A-Z]{2}\d{2}[A-Z0-9]{11,30}$/.test(normalizzato)) {
    return false;
  }
  const riordinato = normalizzato.slice(4) + normalizzato.slice(0, 4);
  let resto = 0;
  for (const carattere of riordinato) {
    const valore = parseInt(carattere, 36).toString();
    for (const cifra of valore) {
      resto = (resto * 10 + Number(cifra)) % 97;
    }
  }
  return resto === 1;
}

/** `IT69X9999901600100000000001` → `IT69 X999 9901 6001 0000 0000 001`. */
export function formattaIban(iban: string): string {
  return normalizzaIban(iban).replace(/(.{4})(?=.)/g, '$1 ');
}
