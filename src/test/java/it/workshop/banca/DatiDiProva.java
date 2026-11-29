package it.workshop.banca;

/**
 * IBAN usati nei test. Sono sintatticamente validi ma fittizi (ABI 99999 non esiste).
 */
public final class DatiDiProva {

    /** Mario Rossi, conto STANDARD. */
    public static final String IBAN_ROSSI = "IT69X9999901600100000000001";
    /** Giulia Bianchi, conto GIOVANI. */
    public static final String IBAN_BIANCHI = "IT87K9999901600100000000002";
    /** Studio Verdi srl, conto PREMIUM. */
    public static final String IBAN_VERDI = "IT20A9999901600100000000003";
    /** IBAN valido della Banca Demo ma senza conto associato. */
    public static final String IBAN_SENZA_CONTO = "IT94B9999901600100000000004";
    /** IBAN di esempio di un'altra banca. */
    public static final String IBAN_ESTERNO = "IT60X0542811101000000123456";

    private DatiDiProva() {
    }
}
