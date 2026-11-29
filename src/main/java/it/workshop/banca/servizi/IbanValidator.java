package it.workshop.banca.servizi;

/**
 * Validazione degli IBAN italiani secondo ISO 13616 (cifre di controllo mod 97).
 * Il CIN nazionale non viene verificato.
 */
public class IbanValidator {

    private static final int LUNGHEZZA_IBAN_IT = 27;

    public boolean isValido(String iban) {
        if (iban == null) {
            return false;
        }
        if (iban.length() != LUNGHEZZA_IBAN_IT || !iban.startsWith("IT")) {
            return false;
        }
        for (int i = 0; i < iban.length(); i++) {
            char c = iban.charAt(i);
            boolean cifra = c >= '0' && c <= '9';
            boolean lettera = c >= 'A' && c <= 'Z';
            if (!cifra && !lettera) {
                return false;
            }
        }
        return resto97(iban) == 1;
    }

    private int resto97(String iban) {
        String riordinato = iban.substring(4) + iban.substring(0, 4);
        int resto = 0;
        for (int i = 0; i < riordinato.length(); i++) {
            int valore = Character.digit(riordinato.charAt(i), 36);
            if (valore < 10) {
                resto = (resto * 10 + valore) % 97;
            } else {
                resto = (resto * 100 + valore) % 97;
            }
        }
        return resto;
    }
}
