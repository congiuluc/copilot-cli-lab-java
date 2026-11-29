package it.workshop.hb.exception;

/**
 * Eccezione applicativa della logica di business.
 * <p>
 * Il messaggio e' pensato per essere mostrato al cliente: il controller REST lo riporta
 * nella lista degli errori della risposta. Se l'errore riguarda un campo della richiesta,
 * {@link #getIdCampo()} ne indica il nome.
 */
public class GenericException extends Exception {

	private static final long serialVersionUID = 1L;

	private final String idCampo;

	/**
	 * Crea un errore generico, non legato a un campo.
	 *
	 * @param messaggio descrizione dell'errore
	 */
	public GenericException(String messaggio) {
		this(messaggio, (String) null);
	}

	/**
	 * Crea un errore legato a un campo della richiesta.
	 *
	 * @param messaggio descrizione dell'errore
	 * @param idCampo nome del campo errato (es. "rating")
	 */
	public GenericException(String messaggio, String idCampo) {
		super(messaggio);
		this.idCampo = idCampo;
	}

	/**
	 * Crea un errore generico con la causa tecnica.
	 *
	 * @param messaggio descrizione dell'errore
	 * @param causa eccezione originale
	 */
	public GenericException(String messaggio, Throwable causa) {
		super(messaggio, causa);
		this.idCampo = null;
	}

	/**
	 * @return il nome del campo errato, oppure null se l'errore e' generico
	 */
	public String getIdCampo() {
		return idCampo;
	}
}
