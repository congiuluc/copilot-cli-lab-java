package it.workshop.hb.bo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import it.workshop.hb.CacheDiProva;
import it.workshop.hb.cache.CacheHb;
import it.workshop.hb.common.Costanti;
import it.workshop.hb.config.ConfigurazioneHb;
import it.workshop.hb.feedback.dao.CampagnaRilevazioneDAO;
import it.workshop.hb.feedback.dto.CampagnaRilevazioneDTO;
import it.workshop.hb.feedback.dto.ConfigFeedbackDTO;
import it.workshop.hb.feedback.dto.FeedbackDistintaDTO;
import it.workshop.hb.feedback.dto.InserisciFeedbackRequestDTO;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import net.sf.ehcache.CacheManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test di accettazione FR-J7-01 (campagne di rilevazione): logica del BO.
 * Si eseguono con {@code -Dj7lab6=true} (Lab J7-6). Non modificarli per farli passare.
 */
public class FeedbackBOCampagneTest {

	private CacheManager cacheManager;

	private DaoDiProva.FeedbackDistintaDAOInMemoria feedBackDistintaDAO;

	private final List<CampagnaRilevazioneDTO> campagneSulDatabase = new ArrayList<CampagnaRilevazioneDTO>();

	private int lettureCampagne;

	private boolean databaseCampagneInErrore;

	private FeedbackBO bo;

	@Before
	public void preparaBO() {
		cacheManager = CacheDiProva.creaCacheManager(Costanti.CACHE_TIPI_DISPOSIZIONE, Costanti.CACHE_CAMPAGNE_FEEDBACK);
		feedBackDistintaDAO = new DaoDiProva.FeedbackDistintaDAOInMemoria();
		CampagnaRilevazioneDAO campagnaFeedbackDAO = new CampagnaRilevazioneDAO() {
			@Override
			public List<CampagnaRilevazioneDTO> leggiCampagneAttive(Date oggi) {
				lettureCampagne++;
				if (databaseCampagneInErrore) {
					throw new IllegalStateException("HB_CAMPAGNA_FEEDBACK non raggiungibile");
				}
				return new ArrayList<CampagnaRilevazioneDTO>(campagneSulDatabase);
			}
		};
		Properties proprieta = new Properties();
		proprieta.setProperty(Costanti.CHIAVE_FEEDBACK_ENABLED, "true");
		proprieta.setProperty(Costanti.CHIAVE_FEEDBACK_MIN_GIORNI, "7");
		proprieta.setProperty(Costanti.CHIAVE_FEEDBACK_MIN_OPERAZIONI, "5");
		bo = new FeedbackBO(feedBackDistintaDAO,
				new DaoDiProva.DistintaDAOInMemoria(DaoDiProva.distintaDemo()),
				new DaoDiProva.TipoDisposizioneDAOInMemoria("BONIFICI", "BONIFICI_RICORRENTI", "GIROCONTO"),
				campagnaFeedbackDAO,
				new ConfigurazioneHb(proprieta),
				new CacheHb(cacheManager));
	}

	@After
	public void chiudiCache() {
		cacheManager.shutdown();
	}

	@Test
	public void recuperaConfigRestituisceLeCampagneAttiveLetteDalDAO() {
		campagneSulDatabase.add(campagna(12L, "Campagna novembre 2026 bonifici", "BONIFICI", "BONIFICI_RICORRENTI"));
		campagneSulDatabase.add(campagna(13L, "Campagna novembre 2026 giroconti", "GIROCONTO"));

		ConfigFeedbackDTO config = bo.recuperaConfig();

		assertTrue(config.isEnabled());
		assertEquals(7, config.getGiorniMinimiTraRichieste());
		assertEquals(5, config.getOperazioniMinimeTraRichieste());
		assertEquals(2, config.getCampagne().size());
		assertEquals(Long.valueOf(12L), config.getCampagne().get(0).getIdCampagna());
		assertEquals(Arrays.asList("BONIFICI", "BONIFICI_RICORRENTI"), config.getCampagne().get(0).getOperazioniAbilitate());
		assertEquals(Long.valueOf(13L), config.getCampagne().get(1).getIdCampagna());
	}

	@Test
	public void dueChiamateLeggonoLeCampagneDalDatabaseUnaSolaVolta() {
		campagneSulDatabase.add(campagna(12L, "Campagna novembre 2026 bonifici", "BONIFICI"));

		bo.recuperaConfig();
		ConfigFeedbackDTO seconda = bo.recuperaConfig();

		assertEquals("La seconda chiamata deve usare la cache CampagneFeedback", 1, lettureCampagne);
		assertEquals(1, seconda.getCampagne().size());
	}

	@Test
	public void laChiaveDellaCacheContieneLaDataDelGiorno() {
		campagneSulDatabase.add(campagna(12L, "Campagna novembre 2026 bonifici", "BONIFICI"));

		bo.recuperaConfig();

		String oggi = new SimpleDateFormat("yyyyMMdd").format(new Date());
		List<?> chiavi = cacheManager.getCache(Costanti.CACHE_CAMPAGNE_FEEDBACK).getKeys();
		assertEquals(1, chiavi.size());
		assertTrue("La chiave " + chiavi.get(0) + " deve contenere la data del giorno " + oggi,
				String.valueOf(chiavi.get(0)).contains(oggi));
	}

	@Test
	public void erroreNellaLetturaDelleCampagneNonBloccaLaConfigurazione() {
		databaseCampagneInErrore = true;

		ConfigFeedbackDTO config = bo.recuperaConfig();

		assertTrue(config.isEnabled());
		assertEquals(7, config.getGiorniMinimiTraRichieste());
		assertEquals(5, config.getOperazioniMinimeTraRichieste());
		assertTrue("Con errore le campagne devono essere una lista vuota", config.getCampagne().isEmpty());
	}

	@Test
	public void inserimentoSalvaLaCampagnaDelFeedback() throws Exception {
		InserisciFeedbackRequestDTO richiesta = richiestaValida();
		richiesta.setIdCampagna(Long.valueOf(12L));

		bo.inserisciFeedback(richiesta);

		FeedbackDistintaDTO salvato = feedBackDistintaDAO.getInseriti().get(0);
		assertEquals(Long.valueOf(12L), salvato.getIdCampagna());
	}

	@Test
	public void inserimentoSenzaCampagnaAccettato() throws Exception {
		InserisciFeedbackRequestDTO richiesta = richiestaValida();
		richiesta.setIdCampagna(null);

		bo.inserisciFeedback(richiesta);

		assertEquals(1, feedBackDistintaDAO.getInseriti().size());
		assertNull(feedBackDistintaDAO.getInseriti().get(0).getIdCampagna());
	}

	private static CampagnaRilevazioneDTO campagna(long id, String descrizione, String... operazioni) {
		CampagnaRilevazioneDTO campagna = new CampagnaRilevazioneDTO();
		campagna.setIdCampagna(Long.valueOf(id));
		campagna.setDescrizione(descrizione);
		campagna.setOperazioniAbilitate(new ArrayList<String>(Arrays.asList(operazioni)));
		campagna.setDataInizio(new Date());
		campagna.setDataFine(new Date());
		return campagna;
	}

	private static InserisciFeedbackRequestDTO richiestaValida() {
		InserisciFeedbackRequestDTO richiesta = new InserisciFeedbackRequestDTO();
		richiesta.setCodContratto(DaoDiProva.COD_CONTRATTO);
		richiesta.setNumDistinta(DaoDiProva.NUM_DISTINTA);
		richiesta.setRating(Integer.valueOf(4));
		richiesta.setTags(Arrays.asList("INTUITIVA", "RAPIDA"));
		richiesta.setCommento("Operazione rapida, nessun problema riscontrato");
		richiesta.setTipoCanale("A");
		richiesta.setCodServizio("BON");
		richiesta.setTipoDisposizione("BONIFICI");
		richiesta.setCodUtente(DaoDiProva.COD_UTENTE);
		richiesta.setTipoNdg("PF");
		richiesta.setUserAgent(DaoDiProva.USER_AGENT);
		return richiesta;
	}
}
