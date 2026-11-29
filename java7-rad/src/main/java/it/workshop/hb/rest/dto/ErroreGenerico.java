package it.workshop.hb.rest.dto;

import java.io.Serializable;

/**
 * Errore restituito all'App nella risposta REST.
 */
public class ErroreGenerico implements Serializable {

	private static final long serialVersionUID = 1L;

	private String descrizione;
	private String idCampo;
	private String msgAV;

	public ErroreGenerico() {
	}

	/**
	 * @param descrizione testo dell'errore da mostrare al cliente
	 * @param idCampo campo della richiesta a cui si riferisce l'errore (null se generico)
	 */
	public ErroreGenerico(String descrizione, String idCampo) {
		this.descrizione = descrizione;
		this.idCampo = idCampo;
	}

	public String getDescrizione() {
		return descrizione;
	}

	public void setDescrizione(String descrizione) {
		this.descrizione = descrizione;
	}

	public String getIdCampo() {
		return idCampo;
	}

	public void setIdCampo(String idCampo) {
		this.idCampo = idCampo;
	}

	public String getMsgAV() {
		return msgAV;
	}

	public void setMsgAV(String msgAV) {
		this.msgAV = msgAV;
	}
}
