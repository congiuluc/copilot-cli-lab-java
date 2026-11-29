package it.workshop.hb.feedback.dto;

import java.io.Serializable;

/**
 * Configurazione del servizio di feedback restituita all'App da {@code GET /feedback/configurazione}.
 */
public class ConfigFeedbackDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean enabled;
	private int giorniMinimiTraRichieste;
	private int operazioniMinimeTraRichieste;

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public int getGiorniMinimiTraRichieste() {
		return giorniMinimiTraRichieste;
	}

	public void setGiorniMinimiTraRichieste(int giorniMinimiTraRichieste) {
		this.giorniMinimiTraRichieste = giorniMinimiTraRichieste;
	}

	public int getOperazioniMinimeTraRichieste() {
		return operazioniMinimeTraRichieste;
	}

	public void setOperazioniMinimeTraRichieste(int operazioniMinimeTraRichieste) {
		this.operazioniMinimeTraRichieste = operazioniMinimeTraRichieste;
	}
}
