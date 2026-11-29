package it.workshop.hb.bo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import it.workshop.hb.CacheDiProva;
import it.workshop.hb.cache.CacheHb;
import it.workshop.hb.common.Costanti;
import it.workshop.hb.config.ConfigurazioneHb;
import it.workshop.hb.exception.GenericException;
import it.workshop.hb.feedback.dto.ConfigFeedbackDTO;
import it.workshop.hb.feedback.dto.FeedbackDistintaDTO;
import it.workshop.hb.feedback.dto.InserisciFeedbackRequestDTO;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Properties;

import net.sf.ehcache.CacheManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test della logica del feedback distinta (situazione in produzione, senza campagne).
 */
public class FeedbackBOTest {

	private CacheManager cacheManager;

	private DaoDiProva.FeedbackDistintaDAOInMemoria feedBackDistintaDAO;

	private FeedbackBO bo;

	@Before
	public void preparaBO() {
		cacheManager = CacheDiProva.creaCacheManager(Costanti.CACHE_TIPI_DISPOSIZIONE);
		feedBackDistintaDAO = new DaoDiProva.FeedbackDistintaDAOInMemoria();
		bo = new FeedbackBO(feedBackDistintaDAO,
				new DaoDiProva.DistintaDAOInMemoria(DaoDiProva.distintaDemo()),
				new DaoDiProva.TipoDisposizioneDAOInMemoria("BONIFICI", "BONIFICI_RICORRENTI", "GIROCONTO"),
				new ConfigurazioneHb(configurazioneCompleta()),
				new CacheHb(cacheManager));
	}

	@After
	public void chiudiCache() {
		cacheManager.shutdown();
	}

	@Test
	public void inserisceIlFeedbackCopiandoTipoImportoEDivisaDallaDistinta() throws Exception {
		bo.inserisciFeedback(richiestaValida());

		assertEquals(1, feedBackDistintaDAO.getInseriti().size());
		FeedbackDistintaDTO salvato = feedBackDistintaDAO.getInseriti().get(0);
		assertEquals(DaoDiProva.COD_CONTRATTO, salvato.getCodContratto());
		assertEquals(DaoDiProva.NUM_DISTINTA, salvato.getNumDistinta());
		assertEquals(Integer.valueOf(4), salvato.getFeedback());
		assertEquals("Operazione rapida, nessun problema riscontrato", salvato.getNote());
		assertEquals("SEPA", salvato.getTipoDistinta());
		assertEquals(0, new BigDecimal("1250.00").compareTo(salvato.getTotaleImporto()));
		assertEquals("EUR", salvato.getDivisa());
		assertEquals("INTUITIVA,RAPIDA", salvato.getTags());
		assertEquals("A", salvato.getTipoLogin());
		assertEquals(DaoDiProva.COD_UTENTE, salvato.getCodUtente());
		assertEquals("BON", salvato.getCodServizio());
		assertEquals("BONIFICI", salvato.getTipoDisposizione());
		assertEquals(DaoDiProva.USER_AGENT, salvato.getUserAgent());
		assertNotNull(salvato.getDataInserimento());
	}

	@Test
	public void distintaAssenteRestituisceLErrorePrevistoENonInserisce() throws Exception {
		InserisciFeedbackRequestDTO richiesta = richiestaValida();
		richiesta.setNumDistinta(Long.valueOf(999999L));
		try {
			bo.inserisciFeedback(richiesta);
			fail("Attesa GenericException per distinta inesistente");
		} catch (GenericException e) {
			assertEquals("Distinta non trovata per codContratto/numDistinta indicati", e.getMessage());
		}
		assertTrue(feedBackDistintaDAO.getInseriti().isEmpty());
	}

	@Test
	public void votoFuoriDallIntervalloDaUnoACinqueRifiutato() throws Exception {
		verificaErroreSulCampo(conRating(0), "rating");
		verificaErroreSulCampo(conRating(6), "rating");
		assertTrue(feedBackDistintaDAO.getInseriti().isEmpty());
	}

	@Test
	public void canaleWebRifiutato() throws Exception {
		InserisciFeedbackRequestDTO richiesta = richiestaValida();
		richiesta.setTipoCanale("W");
		verificaErroreSulCampo(richiesta, "tipoCanale");
		assertTrue(feedBackDistintaDAO.getInseriti().isEmpty());
	}

	@Test
	public void tagNonAmmessoRifiutato() throws Exception {
		InserisciFeedbackRequestDTO richiesta = richiestaValida();
		richiesta.setTags(Arrays.asList("INTUITIVA", "COSTOSO"));
		verificaErroreSulCampo(richiesta, "tags");
		assertTrue(feedBackDistintaDAO.getInseriti().isEmpty());
	}

	@Test
	public void tipoDisposizioneNonAbilitatoRifiutato() throws Exception {
		InserisciFeedbackRequestDTO richiesta = richiestaValida();
		richiesta.setTipoDisposizione("F24");
		verificaErroreSulCampo(richiesta, "tipoDisposizione");
		assertTrue(feedBackDistintaDAO.getInseriti().isEmpty());
	}

	@Test
	public void secondoFeedbackDelloStessoUtenteEntroIGiorniMinimiRifiutato() throws Exception {
		bo.inserisciFeedback(richiestaValida());
		try {
			bo.inserisciFeedback(richiestaValida());
			fail("Attesa GenericException: feedback troppo ravvicinato");
		} catch (GenericException e) {
			assertEquals("Feedback gia' registrato negli ultimi 7 giorni", e.getMessage());
		}
		assertEquals(1, feedBackDistintaDAO.getInseriti().size());
	}

	@Test
	public void recuperaConfigLeggeLeTreChiaviDiConfigurazione() {
		ConfigFeedbackDTO config = bo.recuperaConfig();

		assertTrue(config.isEnabled());
		assertEquals(7, config.getGiorniMinimiTraRichieste());
		assertEquals(5, config.getOperazioniMinimeTraRichieste());
	}

	@Test
	public void recuperaConfigSenzaChiaviUsaIValoriPredefiniti() {
		FeedbackBO boSenzaConfigurazione = new FeedbackBO(feedBackDistintaDAO,
				new DaoDiProva.DistintaDAOInMemoria(), new DaoDiProva.TipoDisposizioneDAOInMemoria(),
				new ConfigurazioneHb(new Properties()), new CacheHb(cacheManager));

		ConfigFeedbackDTO config = boSenzaConfigurazione.recuperaConfig();

		assertFalse(config.isEnabled());
		assertEquals(0, config.getGiorniMinimiTraRichieste());
		assertEquals(0, config.getOperazioniMinimeTraRichieste());
	}

	private void verificaErroreSulCampo(InserisciFeedbackRequestDTO richiesta, String campoAtteso) throws Exception {
		try {
			bo.inserisciFeedback(richiesta);
			fail("Attesa GenericException sul campo " + campoAtteso);
		} catch (GenericException e) {
			assertEquals(campoAtteso, e.getIdCampo());
		}
	}

	private static InserisciFeedbackRequestDTO conRating(int rating) {
		InserisciFeedbackRequestDTO richiesta = richiestaValida();
		richiesta.setRating(Integer.valueOf(rating));
		return richiesta;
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

	private static Properties configurazioneCompleta() {
		Properties proprieta = new Properties();
		proprieta.setProperty(Costanti.CHIAVE_FEEDBACK_ENABLED, "true");
		proprieta.setProperty(Costanti.CHIAVE_FEEDBACK_MIN_GIORNI, "7");
		proprieta.setProperty(Costanti.CHIAVE_FEEDBACK_MIN_OPERAZIONI, "5");
		return proprieta;
	}
}
