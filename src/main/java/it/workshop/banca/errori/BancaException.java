package it.workshop.banca.errori;

/**
 * Errore funzionale (non tecnico) con un codice leggibile dai chiamanti.
 */
public class BancaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final CodiceErrore codice;

    public BancaException(CodiceErrore codice, String messaggio) {
        super(messaggio);
        this.codice = codice;
    }

    public CodiceErrore getCodice() {
        return codice;
    }
}
