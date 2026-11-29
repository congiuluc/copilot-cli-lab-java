package it.workshop.hb.common;

/**
 * Costanti applicative condivise di Banca Demo Home Banking.
 * <p>
 * Contiene le chiavi di configurazione, i nomi delle cache e dei logger e i valori ammessi
 * dai servizi. Le stringhe usate in piu' classi vanno aggiunte qui, non ripetute nel codice.
 */
public final class Costanti {

	/** Proprieta' di sistema con la cartella di configurazione dell'ambiente (es. config/coll). */
	public static final String PROPRIETA_CARTELLA_CONFIG = "hb.config.dir";

	/** Cartella di configurazione usata quando la proprieta' di sistema non e' impostata. */
	public static final String CARTELLA_CONFIG_PREDEFINITA = "config/local";

	/** Nome del file di configurazione applicativa nella cartella dell'ambiente. */
	public static final String FILE_CONFIGURAZIONE = "config.properties";

	/** Nome del file di configurazione delle cache nella cartella dell'ambiente. */
	public static final String FILE_EHCACHE = "ehcache.xml";

	/** Datasource JNDI transazionale. */
	public static final String JNDI_DATASOURCE_TX = "jdbc/demotx";

	/** Datasource JNDI non transazionale, per letture massive e cursori. */
	public static final String JNDI_DATASOURCE_LETTURE = "jdbc/demo";

	/** Logger della funzionalita' feedback distinta (va configurato in tutti gli ambienti). */
	public static final String LOGGER_HB_FEEDBACK_OPERAZIONE = "FeedbackDistinta";

	/** Chiave di configurazione: servizio di feedback attivo. */
	public static final String CHIAVE_FEEDBACK_ENABLED = "feedback.enabled";

	/** Chiave di configurazione: giorni minimi tra due richieste di feedback allo stesso cliente. */
	public static final String CHIAVE_FEEDBACK_MIN_GIORNI = "feedback.giorniMinimiTraRichieste";

	/** Chiave di configurazione: operazioni minime tra due richieste di feedback allo stesso cliente. */
	public static final String CHIAVE_FEEDBACK_MIN_OPERAZIONI = "feedback.operazioniMinimeTraRichieste";

	/** Cache della lista dei tipi di disposizione abilitati al feedback. */
	public static final String CACHE_TIPI_DISPOSIZIONE = "TipiDisposizione";

	/** Chiave unica della lista dei tipi di disposizione nella cache. */
	public static final String CHIAVE_CACHE_TIPI_DISPOSIZIONE = "tipiDisposizioneAbilitati";

	/** Canale di provenienza App: unico valore ammesso per il feedback. */
	public static final String TIPO_CANALE_MOBILE = "A";

	/** Voto minimo del feedback. */
	public static final int RATING_MINIMO = 1;

	/** Voto massimo del feedback. */
	public static final int RATING_MASSIMO = 5;

	/** Tag predefinito: operazione percepita come semplice. */
	public static final String TAG_INTUITIVA = "INTUITIVA";

	/** Tag predefinito: operazione percepita come veloce. */
	public static final String TAG_RAPIDA = "RAPIDA";

	/** Tag predefinito: operazione percepita come lenta. */
	public static final String TAG_LENTO = "LENTO";

	/** Tag predefinito: passaggi poco chiari. */
	public static final String TAG_DA_CHIARIRE = "DA_CHIARIRE";

	/** Separatore dei valori salvati in formato CSV (tag, operazioni). */
	public static final String SEPARATORE_CSV = ",";

	private Costanti() {
	}
}
