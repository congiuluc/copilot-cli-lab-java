package it.workshop.hb.exception;

/**
 * Eccezione rilanciata dai Bean EJB.
 * <p>
 * Il Bean avvolge qualunque errore del BO con un messaggio esplicito del tipo
 * "Errore in chiamata FeedbackBO.xxx"; l'errore originale resta disponibile con {@link #getCause()}.
 */
public class ServizioEJBException extends Exception {

	private static final long serialVersionUID = 1L;

	/**
	 * @param messaggio messaggio esplicito con il metodo del BO chiamato
	 * @param causa errore originale
	 */
	public ServizioEJBException(String messaggio, Throwable causa) {
		super(messaggio, causa);
	}
}
