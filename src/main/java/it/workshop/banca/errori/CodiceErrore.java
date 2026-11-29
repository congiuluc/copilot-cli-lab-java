package it.workshop.banca.errori;

/**
 * Codici di errore funzionali restituiti dai servizi.
 */
public enum CodiceErrore {
    IBAN_NON_VALIDO,
    CONTO_NON_TROVATO,
    STESSO_CONTO,
    SALDO_INSUFFICIENTE,
    IMPORTO_NON_VALIDO
}
