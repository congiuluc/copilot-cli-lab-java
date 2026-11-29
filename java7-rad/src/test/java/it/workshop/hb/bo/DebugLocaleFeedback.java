package it.workshop.hb.bo;

import it.workshop.hb.cache.CacheHb;
import it.workshop.hb.common.Costanti;
import it.workshop.hb.config.ConfigurazioneHb;
import it.workshop.hb.exception.GenericException;
import it.workshop.hb.feedback.dto.ConfigFeedbackDTO;
import it.workshop.hb.feedback.dto.FeedbackDistintaDTO;
import it.workshop.hb.feedback.dto.InserisciFeedbackRequestDTO;

import java.io.File;
import java.util.Arrays;

import org.apache.log4j.PropertyConfigurator;

/**
 * Prova manuale in debug locale del feedback distinta, senza WebSphere e senza database.
 * <p>
 * Usa i file VERI dell'ambiente indicato da {@code -Dhb.config.dir} (config.properties, log4j.properties,
 * ehcache.xml) e DAO in memoria con la distinta di esempio 184562 del contratto 0000000DEMO.
 * In RAD: Run &gt; Debug Configurations &gt; Java Application &gt; "Debug locale feedback (config local)",
 * con i breakpoint in {@link FeedbackBO}. Per provare un altro ambiente: {@code -Dhb.config.dir=config/coll-b}.
 */
public final class DebugLocaleFeedback {

	private DebugLocaleFeedback() {
	}

	/**
	 * @param argomenti non usati
	 * @throws Exception errore tecnico non previsto
	 */
	public static void main(String[] argomenti) throws Exception {
		String cartella = System.getProperty(Costanti.PROPRIETA_CARTELLA_CONFIG, Costanti.CARTELLA_CONFIG_PREDEFINITA);
		if (System.getProperty("hb.log.dir") == null) {
			System.setProperty("hb.log.dir", "target/log");
		}
		PropertyConfigurator.configure(new File(cartella, "log4j.properties").getPath());
		System.out.println("Ambiente di configurazione: " + cartella + " (hb.log.dir=" + System.getProperty("hb.log.dir") + ")");

		DaoDiProva.FeedbackDistintaDAOInMemoria feedBackDistintaDAO = new DaoDiProva.FeedbackDistintaDAOInMemoria();
		FeedbackBO bo = new FeedbackBO(feedBackDistintaDAO,
				new DaoDiProva.DistintaDAOInMemoria(DaoDiProva.distintaDemo()),
				new DaoDiProva.TipoDisposizioneDAOInMemoria("BONIFICI", "BONIFICI_RICORRENTI", "GIROCONTO"),
				ConfigurazioneHb.getIstanza(), CacheHb.getIstanza());

		ConfigFeedbackDTO config = bo.recuperaConfig();
		System.out.println("GET /feedback/configurazione -> enabled=" + config.isEnabled()
				+ ", giorniMinimiTraRichieste=" + config.getGiorniMinimiTraRichieste()
				+ ", operazioniMinimeTraRichieste=" + config.getOperazioniMinimeTraRichieste());

		prova(bo, "distinta esistente", richiesta(DaoDiProva.NUM_DISTINTA, DaoDiProva.COD_UTENTE));
		prova(bo, "stesso utente, subito dopo", richiesta(DaoDiProva.NUM_DISTINTA, DaoDiProva.COD_UTENTE));
		prova(bo, "distinta inesistente", richiesta(Long.valueOf(999999L), "UTENTE.DEMO.02"));

		for (FeedbackDistintaDTO feedback : feedBackDistintaDAO.getInseriti()) {
			System.out.println("HB_FEEDBACK_OPERAZIONE <- contratto " + feedback.getCodContratto() + ", distinta " + feedback.getNumDistinta()
					+ ", voto " + feedback.getFeedback() + ", tags " + feedback.getTags()
					+ ", importo " + feedback.getTotaleImporto() + " " + feedback.getDivisa());
		}
		System.exit(0);
	}

	private static void prova(FeedbackBO bo, String descrizione, InserisciFeedbackRequestDTO richiesta) throws Exception {
		try {
			bo.inserisciFeedback(richiesta);
			System.out.println("POST /feedback/inserisci (" + descrizione + ") -> valido");
		} catch (GenericException e) {
			System.out.println("POST /feedback/inserisci (" + descrizione + ") -> errore: " + e.getMessage());
		}
	}

	private static InserisciFeedbackRequestDTO richiesta(Long numDistinta, String codUtente) {
		InserisciFeedbackRequestDTO richiesta = new InserisciFeedbackRequestDTO();
		richiesta.setCodContratto(DaoDiProva.COD_CONTRATTO);
		richiesta.setNumDistinta(numDistinta);
		richiesta.setRating(Integer.valueOf(4));
		richiesta.setTags(Arrays.asList(Costanti.TAG_INTUITIVA, Costanti.TAG_RAPIDA));
		richiesta.setCommento("Operazione rapida, nessun problema riscontrato");
		richiesta.setTipoCanale(Costanti.TIPO_CANALE_MOBILE);
		richiesta.setCodServizio("BON");
		richiesta.setTipoDisposizione("BONIFICI");
		richiesta.setCodUtente(codUtente);
		richiesta.setTipoNdg("PF");
		richiesta.setUserAgent(DaoDiProva.USER_AGENT);
		return richiesta;
	}
}
