/** `2026-03-05` → `05/03/2026`. */
export function formattaData(dataIso: string): string {
  const [anno, mese, giorno] = dataIso.split('-');
  return `${giorno}/${mese}/${anno}`;
}
