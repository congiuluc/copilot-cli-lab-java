package it.workshop.hb.feedback.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Dati essenziali di una distinta di pagamento, letti dalla tabella DISTINTA.
 */
public class DistintaDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String codContratto;
	private Long numDistinta;
	private String tipoDistinta;
	private BigDecimal totaleImporto;
	private String divisa;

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

	public String getDivisa() {
		return divisa;
	}

	public void setDivisa(String divisa) {
		this.divisa = divisa;
	}
}
