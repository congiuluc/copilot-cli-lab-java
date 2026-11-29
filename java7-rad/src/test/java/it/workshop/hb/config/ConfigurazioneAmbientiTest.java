package it.workshop.hb.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Properties;
import java.util.TreeSet;

import org.junit.Test;

/**
 * Regola del progetto: chiavi di configurazione e logger vanno replicati in TUTTE le cartelle
 * ambiente di {@code config/}, non solo in {@code local}.
 */
public class ConfigurazioneAmbientiTest {

	private static final File CARTELLA_CONFIG = new File("config");

	private static final String[] AMBIENTI = { "local", "svil", "svil-b", "coll", "coll-b", "prod" };

	private static final String LOGGER_FEEDBACK = "log4j.logger.FeedbackDistinta";

	@Test
	public void esistonoLeSeiCartelleAmbiente() {
		for (String ambiente : AMBIENTI) {
			File cartella = new File(CARTELLA_CONFIG, ambiente);
			assertTrue("Cartella ambiente mancante: " + cartella.getPath(), cartella.isDirectory());
		}
	}

	@Test
	public void ogniAmbienteHaLeChiaviDiLocalEIlLoggerFeedbackDistinta() throws IOException {
		Properties chiaviLocal = carica(new File(new File(CARTELLA_CONFIG, "local"), "config.properties"));
		StringBuilder problemi = new StringBuilder();

		for (File cartella : cartelleAmbiente()) {
			Properties configurazione = carica(new File(cartella, "config.properties"));
			for (String chiave : new TreeSet<String>(chiaviLocal.stringPropertyNames())) {
				if (!configurazione.containsKey(chiave)) {
					problemi.append(cartella.getName()).append("/config.properties: manca la chiave ").append(chiave).append('\n');
				}
			}
			Properties log4j = carica(new File(cartella, "log4j.properties"));
			if (!log4j.containsKey(LOGGER_FEEDBACK)) {
				problemi.append(cartella.getName()).append("/log4j.properties: manca il logger ").append(LOGGER_FEEDBACK).append('\n');
			}
		}

		assertEquals("Configurazione non allineata tra gli ambienti", "", problemi.toString());
	}

	private static File[] cartelleAmbiente() {
		File[] cartelle = CARTELLA_CONFIG.listFiles(new FileFilter() {
			@Override
			public boolean accept(File file) {
				return file.isDirectory();
			}
		});
		assertTrue("Cartella config/ non trovata: eseguire i test dalla cartella java7-rad", cartelle != null && cartelle.length > 0);
		Arrays.sort(cartelle);
		return cartelle;
	}

	private static Properties carica(File file) throws IOException {
		Properties proprieta = new Properties();
		if (!file.isFile()) {
			return proprieta;
		}
		InputStream ingresso = new FileInputStream(file);
		try {
			proprieta.load(ingresso);
		} finally {
			ingresso.close();
		}
		return proprieta;
	}
}
