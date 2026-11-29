package it.workshop.hb.feedback.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Riga della tabella HB_FEEDBACK_OPERAZIONE: un campo per colonna.
 */
public class FeedbackDistintaDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String codContratto;
	private Long numDistinta;
	private Integer feedback;
	private String note;
	private String tipoDistinta;
	private BigDecimal totaleImporto;
	private Date dataInserimento;
	private String divisa;
	private String tipoLogin;
	private String tags;
	private String codUtente;
	private String codServizio;
	private String tipoDisposizione;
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

	public Integer getFeedback() {
		return feedback;
	}

	public void setFeedback(Integer feedback) {
		this.feedback = feedback;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getTipoDistinta() {
		return tipoDistinta;
	}

	public void setTipoDistinta(String tipoDistinta) {
		this.tipoDistinta = tipoDistinta;
	}

	public BigDecimal getTotaleImporto() {
		return totaleImporto;
	}

	public void setTotaleImporto(BigDecimal totaleImporto) {
		this.totaleImporto = totaleImporto;
	}

	public Date getDataInserimento() {
		return dataInserimento;
	}

	public void setDataInserimento(Date dataInserimento) {
		this.dataInserimento = dataInserimento;
	}

	public String getDivisa() {
		return divisa;
	}

	public void setDivisa(String divisa) {
		this.divisa = divisa;
	}

	public String getTipoLogin() {
		return tipoLogin;
	}

	public void setTipoLogin(String tipoLogin) {
		this.tipoLogin = tipoLogin;
	}

	public String getTags() {
		return tags;
	}

	public void setTags(String tags) {
		this.tags = tags;
	}

	public String getCodUtente() {
		return codUtente;
	}

	public void setCodUtente(String codUtente) {
		this.codUtente = codUtente;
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

	public String getUserAgent() {
		return userAgent;
	}

	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}
}
