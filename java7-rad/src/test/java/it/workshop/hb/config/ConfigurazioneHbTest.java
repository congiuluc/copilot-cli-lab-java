package it.workshop.hb.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Properties;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Test della lettura della configurazione e del refresh senza riavvio.
 */
public class ConfigurazioneHbTest {

	@Rule
	public TemporaryFolder cartellaTemporanea = new TemporaryFolder();

	@Test
	public void leggeIValoriEUsaIlPredefinitoSeLaChiaveMancaOENonValida() {
		Properties proprieta = new Properties();
		proprieta.setProperty("feedback.enabled", " TRUE ");
		proprieta.setProperty("feedback.giorniMinimiTraRichieste", "7");
		proprieta.setProperty("feedback.operazioniMinimeTraRichieste", "cinque");
		ConfigurazioneHb configurazione = new ConfigurazioneHb(proprieta);

		assertTrue(configurazione.getBooleano("feedback.enabled", false));
		assertEquals(7, configurazione.getIntero("feedback.giorniMinimiTraRichieste", 0));
		assertEquals(3, configurazione.getIntero("feedback.operazioniMinimeTraRichieste", 3));
		assertEquals("predefinito", configurazione.getStringa("chiave.assente", "predefinito"));
		assertFalse(configurazione.getBooleano("chiave.assente", false));
	}

	@Test
	public void ricaricaApplicaLeModificheDelFileSenzaRiavvio() throws IOException {
		File file = cartellaTemporanea.newFile("config.properties");
		scrivi(file, "feedback.giorniMinimiTraRichieste", "7");
		ConfigurazioneHb configurazione = new ConfigurazioneHb(file);
		assertEquals(7, configurazione.getIntero("feedback.giorniMinimiTraRichieste", 0));

		scrivi(file, "feedback.giorniMinimiTraRichieste", "14");
		assertEquals(7, configurazione.getIntero("feedback.giorniMinimiTraRichieste", 0));
		configurazione.ricarica();

		assertEquals(14, configurazione.getIntero("feedback.giorniMinimiTraRichieste", 0));
	}

	private static void scrivi(File file, String chiave, String valore) throws IOException {
		Properties proprieta = new Properties();
		proprieta.setProperty(chiave, valore);
		OutputStream uscita = new FileOutputStream(file);
		try {
			proprieta.store(uscita, null);
		} finally {
			uscita.close();
		}
	}
}
