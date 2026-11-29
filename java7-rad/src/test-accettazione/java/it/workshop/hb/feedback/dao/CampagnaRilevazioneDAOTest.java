package it.workshop.hb.feedback.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import it.workshop.hb.dao.RowMapper;
import it.workshop.hb.feedback.dto.CampagnaRilevazioneDTO;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.Test;

/**
 * Test di accettazione FR-J7-01 (campagne di rilevazione): DAO e RowMapper.
 * Si eseguono con {@code -Dj7lab6=true} (Lab J7-6). Non modificarli per farli passare.
 */
public class CampagnaRilevazioneDAOTest {

	@Test
	public void leggiCampagneAttiveUsaParametriEConfrontoInclusivoSullaData() throws Exception {
		final List<String> sqlEseguiti = new ArrayList<String>();
		final List<Object> parametriPassati = new ArrayList<Object>();
		CampagnaRilevazioneDAO dao = new CampagnaRilevazioneDAO() {
			@Override
			protected <T> List<T> eseguiQuery(String sql, RowMapper<T> mapper, Object... parametri) {
				sqlEseguiti.add(sql);
				parametriPassati.addAll(Arrays.asList(parametri));
				return new ArrayList<T>();
			}
		};
		Calendar oggi = Calendar.getInstance();
		oggi.clear();
		oggi.set(2026, Calendar.NOVEMBER, 15, 10, 30);

		List<CampagnaRilevazioneDTO> campagne = dao.leggiCampagneAttive(oggi.getTime());

		assertTrue(campagne.isEmpty());
		assertEquals("Una sola query su HB_CAMPAGNA_FEEDBACK tramite eseguiQuery", 1, sqlEseguiti.size());
		String sql = sqlEseguiti.get(0).toUpperCase().replaceAll("\\s+", "");
		assertTrue("Tabella HB_CAMPAGNA_FEEDBACK: " + sql, sql.contains("HB_CAMPAGNA_FEEDBACK"));
		assertTrue("Estremi inclusi: BETWEEN oppure <= ? e >= ? : " + sql,
				sql.contains("BETWEEN") || (sql.contains("<=?") && sql.contains(">=?")));
		assertFalse("La data non va concatenata nello SQL: " + sql, sql.contains("2026"));
		assertEquals("Un parametro per ogni ?", contaSegnaposto(sql), parametriPassati.size());
		int date = 0;
		for (Object parametro : parametriPassati) {
			if (parametro instanceof Date) {
				assertEquals("Il parametro deve essere la data di oggi", "20261115",
						new SimpleDateFormat("yyyyMMdd").format((Date) parametro));
				date++;
			}
		}
		assertTrue("La data di oggi deve essere passata come parametro", date > 0);
	}

	@Test
	public void dividiOperazioniTogliSpaziEIgnoraGliElementiVuoti() {
		assertEquals(Arrays.asList("BONIFICI", "BONIFICI_RICORRENTI", "GIROCONTO"),
				CampagnaRilevazioneRowMapper.dividiOperazioni(" BONIFICI , BONIFICI_RICORRENTI,,GIROCONTO, "));
		assertEquals(Collections.singletonList("F24"), CampagnaRilevazioneRowMapper.dividiOperazioni("F24"));
	}

	@Test
	public void dividiOperazioniConValoreNulloOVuotoRestituisceUnaListaVuota() {
		assertTrue(CampagnaRilevazioneRowMapper.dividiOperazioni(null).isEmpty());
		assertTrue(CampagnaRilevazioneRowMapper.dividiOperazioni("").isEmpty());
		assertTrue(CampagnaRilevazioneRowMapper.dividiOperazioni("  ").isEmpty());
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
