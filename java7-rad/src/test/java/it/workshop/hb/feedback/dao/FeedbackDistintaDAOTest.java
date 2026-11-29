package it.workshop.hb.feedback.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import it.workshop.hb.feedback.dto.FeedbackDistintaDTO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.junit.Test;

/**
 * Lo SQL del DAO deve usare solo parametri {@code ?}: nessun valore concatenato (CWE-89).
 * Il DAO viene provato senza database: una sottoclasse registra lo SQL e i parametri.
 */
public class FeedbackDistintaDAOTest {

	private static final String COD_UTENTE_MALEVOLO = "UTENTE.DEMO.01' OR '1'='1";

	private final List<String> sqlEseguiti = new ArrayList<String>();

	private final List<Object> parametriPassati = new ArrayList<Object>();

	private final FeedbackDistintaDAO dao = new FeedbackDistintaDAO() {
		@Override
		protected int eseguiConteggio(String sql, Object... parametri) {
			sqlEseguiti.add(sql);
			parametriPassati.addAll(Arrays.asList(parametri));
			return 0;
		}

		@Override
		protected int eseguiAggiornamento(String sql, Object... parametri) {
			sqlEseguiti.add(sql);
			parametriPassati.addAll(Arrays.asList(parametri));
			return 1;
		}
	};

	@Test
	public void contaFeedbackUtentePassaIlCodiceUtenteComeParametro() throws Exception {
		dao.contaFeedbackUtente(COD_UTENTE_MALEVOLO, new Date());

		assertEquals(1, sqlEseguiti.size());
		String sql = sqlEseguiti.get(0);
		assertTrue("Lo SQL deve usare parametri ?", sql.contains("?"));
		assertFalse("Il codice utente non deve essere concatenato nello SQL: " + sql, sql.contains("UTENTE.DEMO.01"));
		assertTrue("Il codice utente deve essere passato come parametro", parametriPassati.contains(COD_UTENTE_MALEVOLO));
	}

	@Test
	public void inserisciPassaTuttiIValoriComeParametri() throws Exception {
		FeedbackDistintaDTO feedback = new FeedbackDistintaDTO();
		feedback.setCodContratto("0000000DEMO");
		feedback.setNumDistinta(Long.valueOf(184562L));
		feedback.setFeedback(Integer.valueOf(4));
		feedback.setTotaleImporto(new BigDecimal("1250.00"));
		feedback.setDataInserimento(new Date());
		feedback.setTipoLogin("A");
		feedback.setCodUtente("UTENTE.DEMO.01");

		dao.inserisci(feedback);

		String sql = sqlEseguiti.get(0);
		assertFalse("Nessun valore concatenato nello SQL: " + sql, sql.contains("0000000DEMO") || sql.contains("UTENTE.DEMO.01"));
		assertEquals("Un parametro per ogni ?", contaSegnaposto(sql), parametriPassati.size());
		assertTrue(parametriPassati.contains("UTENTE.DEMO.01"));
	}

	private static int contaSegnaposto(String sql) {
		int conteggio = 0;
		for (int i = 0; i < sql.length(); i++) {
			if (sql.charAt(i) == '?') {
				conteggio++;
			}
		}
		return conteggio;
	}
}
