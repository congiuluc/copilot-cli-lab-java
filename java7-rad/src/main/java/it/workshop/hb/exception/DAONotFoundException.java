package it.workshop.hb.exception;

/**
 * Eccezione lanciata da un DAO quando il record cercato non esiste.
 */
public class DAONotFoundException extends Exception {

	private static final long serialVersionUID = 1L;

	/**
	 * @param messaggio descrizione del record non trovato
	 */
	public DAONotFoundException(String messaggio) {
		super(messaggio);
	}
}
