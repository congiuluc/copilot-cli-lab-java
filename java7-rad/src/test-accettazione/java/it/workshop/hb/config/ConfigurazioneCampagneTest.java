package it.workshop.hb.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileFilter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Test di accettazione FR-J7-01 (campagne di rilevazione): configurazione e script per i DBA.
 * Si eseguono con {@code -Dj7lab6=true} (Lab J7-6). Non modificarli per farli passare.
 */
public class ConfigurazioneCampagneTest {

	private static final File CARTELLA_CONFIG = new File("config");

	private static final File CARTELLA_DBA = new File("sql/dba");

	@Test
	public void ogniAmbienteHaLaCacheCampagneFeedbackConIParametriDellAnalisi() throws Exception {
		File[] cartelle = CARTELLA_CONFIG.listFiles(new FileFilter() {
			@Override
			public boolean accept(File file) {
				return file.isDirectory();
			}
		});
		assertTrue("Cartella config/ non trovata: eseguire i test dalla cartella java7-rad", cartelle != null && cartelle.length > 0);
		Arrays.sort(cartelle);
		StringBuilder problemi = new StringBuilder();

		for (File cartella : cartelle) {
			File ehcache = new File(cartella, "ehcache.xml");
			Element cache = cercaCache(ehcache, "CampagneFeedback");
			if (cache == null) {
				problemi.append(cartella.getName()).append("/ehcache.xml: manca la cache CampagneFeedback\n");
				continue;
			}
			controlla(problemi, cartella, cache, "maxElementsInMemory", "10");
			controlla(problemi, cartella, cache, "timeToIdleSeconds", "3600");
			controlla(problemi, cartella, cache, "timeToLiveSeconds", "3600");
		}

		assertEquals("Cache CampagneFeedback non allineata tra gli ambienti", "", problemi.toString());
	}

	@Test
	public void esisteLoScriptPerIDbaConTabellaCampagneEColonnaIdCampagna() throws Exception {
		File[] script = CARTELLA_DBA.listFiles(new FileFilter() {
			@Override
			public boolean accept(File file) {
				String nome = file.getName().toLowerCase(Locale.ROOT);
				return file.isFile() && nome.contains("campagna_feedback") && nome.endsWith(".sql");
			}
		});
		assertTrue("Manca lo script sql/dba/AAAAMMGG_campagna_feedback.sql", script != null && script.length > 0);

		StringBuilder testo = new StringBuilder();
		for (File file : script) {
			testo.append(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).append('\n');
		}
		String sql = testo.toString().replaceAll("--[^\\n]*", "").toLowerCase(Locale.ROOT);

		assertTrue("Manca CREATE TABLE HB_CAMPAGNA_FEEDBACK",
				Pattern.compile("create\\s+table\\s+campagna_feedback\\b").matcher(sql).find());
		assertTrue("Manca ALTER TABLE HB_FEEDBACK_OPERAZIONE ADD ... ID_CAMPAGNA",
				Pattern.compile("alter\\s+table\\s+feedback_operazione\\s+add\\b[^;]*id_campagna").matcher(sql).find());
	}

	private static Element cercaCache(File ehcache, String nome) throws Exception {
		if (!ehcache.isFile()) {
			return null;
		}
		Document documento = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ehcache);
		NodeList cache = documento.getElementsByTagName("cache");
		for (int i = 0; i < cache.getLength(); i++) {
			Element elemento = (Element) cache.item(i);
			if (nome.equals(elemento.getAttribute("name"))) {
				return elemento;
			}
		}
		return null;
	}

	private static void controlla(StringBuilder problemi, File cartella, Element cache, String attributo, String atteso) {
		String valore = cache.getAttribute(attributo);
		if (!atteso.equals(valore)) {
			problemi.append(cartella.getName()).append("/ehcache.xml: CampagneFeedback ").append(attributo)
					.append("=\"").append(valore).append("\" (atteso ").append(atteso).append(")\n");
		}
	}
}
