package it.workshop.hb.ejb;

import it.workshop.hb.bo.FeedbackBO;
import it.workshop.hb.ejb.view.FeedbackService;
import it.workshop.hb.exception.ServizioEJBException;
import it.workshop.hb.feedback.dto.ConfigFeedbackDTO;
import it.workshop.hb.feedback.dto.InserisciFeedbackRequestDTO;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;

/**
 * Bean EJB della funzionalita' feedback distinta.
 * <p>
 * Guscio sottile: transazioni gestite dal container (REQUIRES_NEW) e conversione di ogni errore
 * del BO in {@link ServizioEJBException}. La logica sta in {@link FeedbackBO}.
 */
@Stateless
@TransactionManagement(TransactionManagementType.CONTAINER)
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public class FeedbackServiceBean implements FeedbackService {

	private FeedbackBO feedBackBO;

	@Override
	public void inserisciFeedback(InserisciFeedbackRequestDTO richiesta) throws ServizioEJBException {
		try {
			getFeedbackBO().inserisciFeedback(richiesta);
		} catch (Exception e) {
			throw new ServizioEJBException("Errore in chiamata FeedbackBO.inserisciFeedback", e);
		}
	}

	@Override
	public ConfigFeedbackDTO recuperaConfig() throws ServizioEJBException {
		try {
			return getFeedbackBO().recuperaConfig();
		} catch (Exception e) {
			throw new ServizioEJBException("Errore in chiamata FeedbackBO.recuperaConfig", e);
		}
	}

	private FeedbackBO getFeedbackBO() {
		if (feedBackBO == null) {
			feedBackBO = new FeedbackBO();
		}
		return feedBackBO;
	}
}
