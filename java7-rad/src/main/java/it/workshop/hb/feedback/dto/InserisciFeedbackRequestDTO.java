package it.workshop.hb.feedback.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Richiesta di inserimento del feedback su una distinta, inviata dall'App
 * al servizio REST {@code POST /feedback/inserisci}.
 */
public class InserisciFeedbackRequestDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String codContratto;
	private Long numDistinta;
	private Integer rating;
	private List<String> tags = new ArrayList<String>();
	private String commento;
	private String tipoCanale;
	private String codServizio;
	private String tipoDisposizione;
	private String codUtente;
	private String tipoNdg;
	private String userAgent;

	public String getCodContratto() {
		return codContratto;
	}

	public void setCodContratto(String codContratto) {
		this.codContratto = codContratto;
	}

	public Long getNumDistinta() {
		return numDistinta;
	}

	public void setNumDistinta(Long numDistinta) {
		this.numDistinta = numDistinta;
	}

	public Integer getRating() {
		return rating;
	}

	public void setRating(Integer rating) {
		this.rating = rating;
	}

	public List<String> getTags() {
		return tags;
	}

	public void setTags(List<String> tags) {
		this.tags = tags;
	}

	public String getCommento() {
		return commento;
	}

	public void setCommento(String commento) {
		this.commento = commento;
	}

	public String getTipoCanale() {
		return tipoCanale;
	}

	public void setTipoCanale(String tipoCanale) {
		this.tipoCanale = tipoCanale;
	}

	public String getCodServizio() {
		return codServizio;
	}

	public void setCodServizio(String codServizio) {
		this.codServizio = codServizio;
	}

	public String getTipoDisposizione() {
		return tipoDisposizione;
	}

	public void setTipoDisposizione(String tipoDisposizione) {
		this.tipoDisposizione = tipoDisposizione;
	}

	public String getCodUtente() {
		return codUtente;
	}

	public void setCodUtente(String codUtente) {
		this.codUtente = codUtente;
	}

	public String getTipoNdg() {
		return tipoNdg;
	}

	public void setTipoNdg(String tipoNdg) {
		this.tipoNdg = tipoNdg;
	}

	public String getUserAgent() {
		return userAgent;
	}

	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}
}
