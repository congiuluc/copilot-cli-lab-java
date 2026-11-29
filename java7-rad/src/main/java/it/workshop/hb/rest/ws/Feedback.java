package it.workshop.hb.rest.ws;

import it.workshop.hb.common.Costanti;
import it.workshop.hb.ejb.view.FeedbackService;
import it.workshop.hb.exception.ServizioEJBException;
import it.workshop.hb.exception.GenericException;
import it.workshop.hb.feedback.dto.ConfigFeedbackDTO;
import it.workshop.hb.feedback.dto.InserisciFeedbackRequestDTO;
import it.workshop.hb.rest.dto.RispostaRest;

import javax.ejb.EJB;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

/**
 * Controller REST dedicato al feedback distinta, esposto SOLO dal modulo mobile
 * ({@code /appws/rest/feedback}). Il canale Web non espone questi servizi.
 */
@Path("/feedback")
public class Feedback {

	private static final Logger logFeedbackDistinta = LogManager.getLogger(Costanti.LOGGER_HB_FEEDBACK_OPERAZIONE);

	private static final String MSG_ERRORE_TECNICO = "Servizio momentaneamente non disponibile, riprova piu' tardi";

	@EJB
	private FeedbackService feedBack;

	/**
	 * {@code GET /feedback/configurazione}: configurazione del servizio di feedback.
	 *
	 * @return risposta con la configurazione in {@code result}
	 */
	@GET
	@Path("/configurazione")
	@Produces(MediaType.APPLICATION_JSON)
	public RispostaRest<ConfigFeedbackDTO> parametri() {
		RispostaRest<ConfigFeedbackDTO> risposta = new RispostaRest<ConfigFeedbackDTO>();
		try {
			risposta.setResult(feedBack.recuperaConfig());
			risposta.setValido(true);
		} catch (ServizioEJBException e) {
			gestisciErrore(risposta, e);
		}
		return risposta;
	}

	/**
	 * {@code POST /feedback/inserisci}: inserimento del feedback su una distinta.
	 *
	 * @param richiesta corpo JSON della richiesta
	 * @return risposta valida senza risultato, oppure con la lista degli errori
	 */
	@POST
	@Path("/inserisci")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public RispostaRest<Object> inserisci(InserisciFeedbackRequestDTO richiesta) {
		RispostaRest<Object> risposta = new RispostaRest<Object>();
		try {
			feedBack.inserisciFeedback(richiesta);
			risposta.setValido(true);
		} catch (ServizioEJBException e) {
			gestisciErrore(risposta, e);
		}
		return risposta;
	}

	/**
	 * Gli errori applicativi del BO arrivano al cliente con il loro messaggio;
	 * gli errori tecnici finiscono nel log e il cliente riceve un messaggio generico.
	 */
	private static void gestisciErrore(RispostaRest<?> risposta, ServizioEJBException e) {
		Throwable causa = e.getCause();
		if (causa instanceof GenericException) {
			GenericException errore = (GenericException) causa;
			if (errore.getIdCampo() != null) {
				risposta.aggiungiErroreCampo(errore.getMessage(), errore.getIdCampo());
			} else {
				risposta.aggiungiErroreGenerico(errore.getMessage());
			}
		} else {
			logFeedbackDistinta.error(e.getMessage(), e);
			risposta.aggiungiErroreGenerico(MSG_ERRORE_TECNICO);
		}
	}
}
