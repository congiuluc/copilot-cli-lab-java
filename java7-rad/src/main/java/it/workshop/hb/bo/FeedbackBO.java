package it.workshop.hb.bo;

import it.workshop.hb.cache.CacheHb;
import it.workshop.hb.cache.CaricatoreLista;
import it.workshop.hb.common.Costanti;
import it.workshop.hb.config.ConfigurazioneHb;
import it.workshop.hb.exception.DAONotFoundException;
import it.workshop.hb.exception.GenericException;
import it.workshop.hb.feedback.dao.DistintaDAO;
import it.workshop.hb.feedback.dao.FeedbackDistintaDAO;
import it.workshop.hb.feedback.dao.TipoDisposizioneDAO;
import it.workshop.hb.feedback.dto.ConfigFeedbackDTO;
import it.workshop.hb.feedback.dto.DistintaDTO;
import it.workshop.hb.feedback.dto.FeedbackDistintaDTO;
import it.workshop.hb.feedback.dto.InserisciFeedbackRequestDTO;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

/**
 * Logica di business della funzionalita' feedback distinta (canale App).
 * <p>
 * Valida il feedback ricevuto, verifica che la distinta esista, copia dalla distinta tipo,
 * importo e divisa e inserisce il feedback. Fornisce all'App la configurazione del servizio.
 */
public class FeedbackBO {

	private static final Logger logFeedbackDistinta = LogManager.getLogger(Costanti.LOGGER_HB_FEEDBACK_OPERAZIONE);

	/** Messaggio restituito all'App quando la distinta indicata non esiste. */
	static final String MSG_DISTINTA_NON_TROVATA = "Distinta non trovata per codContratto/numDistinta indicati";

	private static final List<String> TAG_AMMESSI = Collections.unmodifiableList(Arrays.asList(
			Costanti.TAG_INTUITIVA, Costanti.TAG_RAPIDA, Costanti.TAG_LENTO, Costanti.TAG_DA_CHIARIRE));

	private static final int PREDEFINITO_MIN_GIORNI = 0;

	private static final int PREDEFINITO_MIN_OPERAZIONI = 0;

	private final FeedbackDistintaDAO feedBackDistintaDAO;

	private final DistintaDAO distintaDAO;

	private final TipoDisposizioneDAO tipoDisposizioneDAO;

	private final ConfigurazioneHb configurazione;

	private final CacheHb cache;

	/**
	 * Costruttore usato dal Bean: DAO reali, configurazione e cache dell'ambiente.
	 */
	public FeedbackBO() {
		this(new FeedbackDistintaDAO(), new DistintaDAO(), new TipoDisposizioneDAO(),
				ConfigurazioneHb.getIstanza(), CacheHb.getIstanza());
	}

	/**
	 * Costruttore con le dipendenze esplicite (usato dai test e dalla prova in debug locale).
	 */
	FeedbackBO(FeedbackDistintaDAO feedBackDistintaDAO, DistintaDAO distintaDAO, TipoDisposizioneDAO tipoDisposizioneDAO,
			ConfigurazioneHb configurazione, CacheHb cache) {
		this.feedBackDistintaDAO = feedBackDistintaDAO;
		this.distintaDAO = distintaDAO;
		this.tipoDisposizioneDAO = tipoDisposizioneDAO;
		this.configurazione = configurazione;
		this.cache = cache;
	}

	/**
	 * Inserisce il feedback del cliente su una distinta.
	 *
	 * @param richiesta dati del feedback inviati dall'App
	 * @throws GenericException dati non validi, feedback troppo ravvicinato o distinta non trovata
	 *             (il messaggio e' destinato al cliente)
	 * @throws SQLException errore tecnico di accesso al database
	 */
	public void inserisciFeedback(InserisciFeedbackRequestDTO richiesta) throws GenericException, SQLException {
		if (richiesta == null) {
			throw new GenericException("Richiesta di feedback assente");
		}
		logFeedbackDistinta.info("Inserimento feedback: contratto " + richiesta.getCodContratto()
				+ ", distinta " + richiesta.getNumDistinta());

		obbligatorio(richiesta.getCodContratto(), "codContratto");
		obbligatorio(richiesta.getNumDistinta(), "numDistinta");
		obbligatorio(richiesta.getCodUtente(), "codUtente");
		validaRating(richiesta.getRating());
		validaTipoCanale(richiesta.getTipoCanale());
		String tagsCsv = componiTag(richiesta.getTags());
		validaTipoDisposizione(richiesta.getTipoDisposizione());
		verificaFrequenza(richiesta.getCodUtente());

		DistintaDTO distinta;
		try {
			distinta = distintaDAO.leggiDistinta(richiesta.getCodContratto(), richiesta.getNumDistinta());
		} catch (DAONotFoundException e) {
			logFeedbackDistinta.warn(e.getMessage());
			throw new GenericException(MSG_DISTINTA_NON_TROVATA);
		}

		FeedbackDistintaDTO feedback = new FeedbackDistintaDTO();
		feedback.setCodContratto(richiesta.getCodContratto());
		feedback.setNumDistinta(richiesta.getNumDistinta());
		feedback.setFeedback(richiesta.getRating());
		feedback.setNote(richiesta.getCommento());
		feedback.setTipoDistinta(distinta.getTipoDistinta());
		feedback.setTotaleImporto(distinta.getTotaleImporto());
		feedback.setDivisa(distinta.getDivisa());
		feedback.setDataInserimento(new Date());
		feedback.setTipoLogin(richiesta.getTipoCanale());
		feedback.setTags(tagsCsv);
		feedback.setCodUtente(richiesta.getCodUtente());
		feedback.setCodServizio(richiesta.getCodServizio());
		feedback.setTipoDisposizione(richiesta.getTipoDisposizione());
		feedback.setUserAgent(richiesta.getUserAgent());
		feedBackDistintaDAO.inserisci(feedback);

		logFeedbackDistinta.info("Feedback inserito: contratto " + feedback.getCodContratto()
				+ ", distinta " + feedback.getNumDistinta() + ", voto " + feedback.getFeedback());
	}

	/**
	 * Restituisce la configurazione del servizio di feedback letta da {@code config.properties}.
	 * Se una chiave manca nell'ambiente si usa il valore predefinito (servizio spento, frequenze a 0).
	 *
	 * @return configurazione corrente
	 */
	public ConfigFeedbackDTO recuperaConfig() {
		ConfigFeedbackDTO config = new ConfigFeedbackDTO();
		config.setEnabled(configurazione.getBooleano(Costanti.CHIAVE_FEEDBACK_ENABLED, false));
		config.setGiorniMinimiTraRichieste(configurazione.getIntero(Costanti.CHIAVE_FEEDBACK_MIN_GIORNI, PREDEFINITO_MIN_GIORNI));
		config.setOperazioniMinimeTraRichieste(
				configurazione.getIntero(Costanti.CHIAVE_FEEDBACK_MIN_OPERAZIONI, PREDEFINITO_MIN_OPERAZIONI));
		logFeedbackDistinta.debug("Configurazione feedback: enabled " + config.isEnabled()
				+ ", minGiorni " + config.getGiorniMinimiTraRichieste()
				+ ", minOperazioni " + config.getOperazioniMinimeTraRichieste());
		return config;
	}

	private static void obbligatorio(Object valore, String campo) throws GenericException {
		if (valore == null || valore.toString().trim().isEmpty()) {
			throw new GenericException("Campo obbligatorio: " + campo, campo);
		}
	}

	private static void validaRating(Integer rating) throws GenericException {
		if (rating == null || rating.intValue() < Costanti.RATING_MINIMO || rating.intValue() > Costanti.RATING_MASSIMO) {
			throw new GenericException("Il voto deve essere compreso tra " + Costanti.RATING_MINIMO
					+ " e " + Costanti.RATING_MASSIMO, "rating");
		}
	}

	private static void validaTipoCanale(String tipoCanale) throws GenericException {
		if (!Costanti.TIPO_CANALE_MOBILE.equals(tipoCanale)) {
			throw new GenericException("Il feedback si raccoglie solo da App (tipoCanale " + Costanti.TIPO_CANALE_MOBILE + ")", "tipoCanale");
		}
	}

	/**
	 * Controlla i tag e li unisce in formato CSV.
	 *
	 * @return i tag separati da virgola, oppure null se non ce ne sono
	 */
	private static String componiTag(List<String> tags) throws GenericException {
		if (tags == null || tags.isEmpty()) {
			return null;
		}
		StringBuilder csv = new StringBuilder();
		for (String tag : tags) {
			if (!TAG_AMMESSI.contains(tag)) {
				throw new GenericException("Tag non ammesso: " + tag, "tags");
			}
			if (csv.length() > 0) {
				csv.append(Costanti.SEPARATORE_CSV);
			}
			csv.append(tag);
		}
		return csv.toString();
	}

	private void validaTipoDisposizione(String tipoDisposizione) throws GenericException {
		List<String> abilitati = cache.leggiLista(Costanti.CACHE_TIPI_DISPOSIZIONE, Costanti.CHIAVE_CACHE_TIPI_DISPOSIZIONE,
				new CaricatoreLista<String>() {
					@Override
					public List<String> carica() throws Exception {
						return tipoDisposizioneDAO.leggiTipiAbilitati();
					}
				});
		if (tipoDisposizione == null || !abilitati.contains(tipoDisposizione)) {
			throw new GenericException("Tipo disposizione non abilitato al feedback: " + tipoDisposizione, "tipoDisposizione");
		}
	}

	/**
	 * Rifiuta un secondo feedback dello stesso utente prima di {@code feedback.giorniMinimiTraRichieste} giorni.
	 */
	private void verificaFrequenza(String codUtente) throws GenericException, SQLException {
		int minGiorni = configurazione.getIntero(Costanti.CHIAVE_FEEDBACK_MIN_GIORNI, PREDEFINITO_MIN_GIORNI);
		if (minGiorni <= 0) {
			return;
		}
		Calendar dal = Calendar.getInstance();
		dal.add(Calendar.DAY_OF_MONTH, -minGiorni);
		if (feedBackDistintaDAO.contaFeedbackUtente(codUtente, dal.getTime()) > 0) {
			throw new GenericException("Feedback gia' registrato negli ultimi " + minGiorni + " giorni");
		}
	}
}
