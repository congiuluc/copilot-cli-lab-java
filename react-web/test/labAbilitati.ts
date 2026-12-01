/**
 * I test di accettazione dei lab sono saltati finché non vengono abilitati con una variabile d'ambiente:
 *   PowerShell:  $env:LAB_R2 = "true"; npm test
 *   bash:        LAB_R2=true npm test
 */
export function labAbilitato(nomeLab: string): boolean {
  return (process.env[nomeLab.toUpperCase()] ?? '').toLowerCase() === 'true';
}
