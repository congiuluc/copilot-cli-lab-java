package it.workshop.hb.rest.dto;

import java.io.Serializable;

/**
 * Stato dell'autorizzazione dell'operazione, presente in ogni risposta REST del modulo mobile.
 * Per i servizi di feedback non serve alcuna autorizzazione: tutti i flag restano false.
 */
public class Transazione implements Serializable {

	private static final long serialVersionUID = 1L;

	private String token;
	private boolean richiestaToken;
	private boolean richiestaSca;
	private boolean richiestaScaTimeout;
	private boolean richiestaScaPending;
	private boolean richiestaScaStop;

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public boolean isRichiestaToken() {
		return richiestaToken;
	}

	public void setRichiestaToken(boolean richiestaToken) {
		this.richiestaToken = richiestaToken;
	}

	public boolean isRichiestaSca() {
		return richiestaSca;
	}

	public void setRichiestaSca(boolean richiestaSca) {
		this.richiestaSca = richiestaSca;
	}

	public boolean isRichiestaScaTimeout() {
		return richiestaScaTimeout;
	}

	public void setRichiestaScaTimeout(boolean richiestaScaTimeout) {
		this.richiestaScaTimeout = richiestaScaTimeout;
	}

	public boolean isRichiestaScaPending() {
		return richiestaScaPending;
	}

	public void setRichiestaScaPending(boolean richiestaScaPending) {
		this.richiestaScaPending = richiestaScaPending;
	}

	public boolean isRichiestaScaStop() {
		return richiestaScaStop;
	}

	public void setRichiestaScaStop(boolean richiestaScaStop) {
		this.richiestaScaStop = richiestaScaStop;
	}
}
