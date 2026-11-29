package it.workshop.hb.rest.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Busta standard delle risposte REST del modulo mobile.
 *
 * @param <T> tipo del risultato
 */
public class RispostaRest<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean valido;
	private T result;
	private List<ErroreGenerico> erroriGenerali;
	private List<ErroreGenerico> erroriCampi;
	private Transazione transazione = new Transazione();
	private String urlRedirect;

	/**
	 * Aggiunge un errore generico e marca la risposta come non valida.
	 *
	 * @param descrizione testo dell'errore
	 */
	public void aggiungiErroreGenerico(String descrizione) {
		if (erroriGenerali == null) {
			erroriGenerali = new ArrayList<ErroreGenerico>();
		}
		erroriGenerali.add(new ErroreGenerico(descrizione, null));
		valido = false;
	}

	/**
	 * Aggiunge un errore su un campo della richiesta e marca la risposta come non valida.
	 *
	 * @param descrizione testo dell'errore
	 * @param idCampo nome del campo
	 */
	public void aggiungiErroreCampo(String descrizione, String idCampo) {
		if (erroriCampi == null) {
			erroriCampi = new ArrayList<ErroreGenerico>();
		}
		erroriCampi.add(new ErroreGenerico(descrizione, idCampo));
		valido = false;
	}

	public boolean isValido() {
		return valido;
	}

	public void setValido(boolean valido) {
		this.valido = valido;
	}

	public T getResult() {
		return result;
	}

	public void setResult(T result) {
		this.result = result;
	}

	public List<ErroreGenerico> getErroriGenerali() {
		return erroriGenerali;
	}

	public void setErroriGenerali(List<ErroreGenerico> erroriGenerali) {
		this.erroriGenerali = erroriGenerali;
	}

	public List<ErroreGenerico> getErroriCampi() {
		return erroriCampi;
	}

	public void setErroriCampi(List<ErroreGenerico> erroriCampi) {
		this.erroriCampi = erroriCampi;
	}

	public Transazione getTransazione() {
		return transazione;
	}

	public void setTransazione(Transazione transazione) {
		this.transazione = transazione;
	}

	public String getUrlRedirect() {
		return urlRedirect;
	}

	public void setUrlRedirect(String urlRedirect) {
		this.urlRedirect = urlRedirect;
	}
}
