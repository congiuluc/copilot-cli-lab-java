package it.workshop.hb.ejb.view;

import it.workshop.hb.exception.ServizioEJBException;
import it.workshop.hb.feedback.dto.ConfigFeedbackDTO;
import it.workshop.hb.feedback.dto.InserisciFeedbackRequestDTO;

import javax.ejb.Local;

/**
 * Interfaccia EJB della funzionalita' feedback distinta (canale App).
 */
@Local
public interface FeedbackService {

	/**
	 * Inserisce il feedback del cliente su una distinta.
	 *
	 * @param richiesta dati del feedback inviati dall'App
	 * @throws ServizioEJBException errore di validazione, distinta non trovata o errore tecnico
	 */
	void inserisciFeedback(InserisciFeedbackRequestDTO richiesta) throws ServizioEJBException;

	/**
	 * Restituisce la configurazione del servizio di feedback.
	 *
	 * @return configurazione corrente
	 * @throws ServizioEJBException errore tecnico
	 */
	ConfigFeedbackDTO recuperaConfig() throws ServizioEJBException;
}
