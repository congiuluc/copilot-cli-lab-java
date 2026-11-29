package it.workshop.hb.bo;

import it.workshop.hb.exception.DAONotFoundException;
import it.workshop.hb.feedback.dao.DistintaDAO;
import it.workshop.hb.feedback.dao.FeedbackDistintaDAO;
import it.workshop.hb.feedback.dao.TipoDisposizioneDAO;
import it.workshop.hb.feedback.dto.DistintaDTO;
import it.workshop.hb.feedback.dto.FeedbackDistintaDTO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * DAO finti, in memoria, per provare il BO senza database (test e prova in debug locale).
 */
public final class DaoDiProva {

	/** Contratto della distinta di esempio. */
	public static final String COD_CONTRATTO = "0000000DEMO";

	/** Numero della distinta di esempio. */
	public static final Long NUM_DISTINTA = Long.valueOf(184562L);

	/** Utente di esempio. */
	public static final String COD_UTENTE = "UTENTE.DEMO.01";

	/** User agent di esempio dell'App. */
	public static final String USER_AGENT = "BancaDemoApp/4.12.0 (iOS 18.1)";

	private DaoDiProva() {
	}

	/**
	 * @return la distinta di esempio: bonifico SEPA da 1250,00 EUR
	 */
	public static DistintaDTO distintaDemo() {
		DistintaDTO distinta = new DistintaDTO();
		distinta.setCodContratto(COD_CONTRATTO);
		distinta.setNumDistinta(NUM_DISTINTA);
		distinta.setTipoDistinta("SEPA");
		distinta.setTotaleImporto(new BigDecimal("1250.00"));
		distinta.setDivisa("EUR");
		return distinta;
	}

	/**
	 * HB_FEEDBACK_OPERAZIONE in memoria: registra i feedback inseriti.
	 */
	public static class FeedbackDistintaDAOInMemoria extends FeedbackDistintaDAO {

		private final List<FeedbackDistintaDTO> inseriti = new ArrayList<FeedbackDistintaDTO>();

		@Override
		public void inserisci(FeedbackDistintaDTO feedback) {
			inseriti.add(feedback);
		}

		@Override
		public int contaFeedbackUtente(String codUtente, Date dal) {
			int conteggio = 0;
			for (FeedbackDistintaDTO feedback : inseriti) {
				if (feedback.getCodUtente().equals(codUtente) && !feedback.getDataInserimento().before(dal)) {
					conteggio++;
				}
			}
			return conteggio;
		}

		/**
		 * @return i feedback inseriti, nell'ordine
		 */
		public List<FeedbackDistintaDTO> getInseriti() {
			return inseriti;
		}
	}

	/**
	 * DISTINTA in memoria: contiene solo le distinte passate al costruttore.
	 */
	public static class DistintaDAOInMemoria extends DistintaDAO {

		private final List<DistintaDTO> distinte;

		public DistintaDAOInMemoria(DistintaDTO... distinte) {
			this.distinte = Arrays.asList(distinte);
		}

		@Override
		public DistintaDTO leggiDistinta(String codContratto, Long numDistinta) throws DAONotFoundException {
			for (DistintaDTO distinta : distinte) {
				if (distinta.getCodContratto().equals(codContratto) && distinta.getNumDistinta().equals(numDistinta)) {
					return distinta;
				}
			}
			throw new DAONotFoundException("Distinta " + numDistinta + " del contratto " + codContratto + " non trovata");
		}
	}

	/**
	 * HB_FEEDBACK_TIPO_OPERAZIONE in memoria: conta le letture, per verificare la cache.
	 */
	public static class TipoDisposizioneDAOInMemoria extends TipoDisposizioneDAO {

		private final List<String> tipi;

		private int letture;

		public TipoDisposizioneDAOInMemoria(String... tipi) {
			this.tipi = Arrays.asList(tipi);
		}

		@Override
		public List<String> leggiTipiAbilitati() {
			letture++;
			return new ArrayList<String>(tipi);
		}

		/**
		 * @return quante volte e' stata letta la lista
		 */
		public int getLetture() {
			return letture;
		}
	}
}
