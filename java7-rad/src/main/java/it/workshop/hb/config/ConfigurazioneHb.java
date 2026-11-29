package it.workshop.hb.config;

import it.workshop.hb.common.Costanti;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

/**
 * Configurazione applicativa letta dal file system dell'ambiente.
 * <p>
 * La configurazione non sta nell'EAR: il file {@code config.properties} si trova nella cartella
 * dell'ambiente indicata dalla proprieta' di sistema {@code hb.config.dir}
 * (in locale {@code config/local}). Il meccanismo di refresh della piattaforma chiama
 * {@link #ricarica()} per applicare le modifiche senza riavviare l'applicazione.
 * <p>
 * Regola: una chiave nuova va aggiunta in TUTTE le cartelle ambiente, non solo in {@code local}.
 */
public class ConfigurazioneHb {

	private static final Logger logConfigurazione = LogManager.getLogger(ConfigurazioneHb.class);

	private static ConfigurazioneHb istanza;

	private final File fileConfigurazione;

	private volatile Properties proprieta;

	/**
	 * Crea una configurazione a partire da proprieta' gia' caricate (usato dai test).
	 *
	 * @param proprieta valori di configurazione
	 */
	public ConfigurazioneHb(Properties proprieta) {
		this.fileConfigurazione = null;
		this.proprieta = copia(proprieta);
	}

	/**
	 * Crea una configurazione che legge il file indicato.
	 *
	 * @param fileConfigurazione percorso di {@code config.properties}
	 */
	ConfigurazioneHb(File fileConfigurazione) {
		this.fileConfigurazione = fileConfigurazione;
		this.proprieta = new Properties();
		ricarica();
	}

	/**
	 * Restituisce la configurazione dell'ambiente corrente, letta alla prima chiamata.
	 *
	 * @return l'istanza condivisa
	 */
	public static synchronized ConfigurazioneHb getIstanza() {
		if (istanza == null) {
			String cartella = System.getProperty(Costanti.PROPRIETA_CARTELLA_CONFIG, Costanti.CARTELLA_CONFIG_PREDEFINITA);
			istanza = new ConfigurazioneHb(new File(cartella, Costanti.FILE_CONFIGURAZIONE));
		}
		return istanza;
	}

	/**
	 * Rilegge il file di configurazione. Se la lettura fallisce restano validi i valori precedenti.
	 */
	public synchronized void ricarica() {
		if (fileConfigurazione == null) {
			return;
		}
		Properties nuove = new Properties();
		InputStream ingresso = null;
		try {
			ingresso = new FileInputStream(fileConfigurazione);
			nuove.load(ingresso);
			proprieta = nuove;
			logConfigurazione.info("Configurazione caricata da " + fileConfigurazione.getPath());
		} catch (IOException e) {
			logConfigurazione.error("Impossibile leggere " + fileConfigurazione.getPath() + ": restano validi i valori precedenti", e);
		} finally {
			if (ingresso != null) {
				try {
					ingresso.close();
				} catch (IOException e) {
					logConfigurazione.warn("Chiusura di " + fileConfigurazione.getPath() + " non riuscita", e);
				}
			}
		}
	}

	/**
	 * Legge una stringa di configurazione.
	 *
	 * @param chiave nome della chiave
	 * @param predefinito valore restituito se la chiave manca
	 * @return il valore senza spazi iniziali e finali, oppure il predefinito
	 */
	public String getStringa(String chiave, String predefinito) {
		String valore = leggi(chiave);
		return valore != null ? valore : predefinito;
	}

	/**
	 * Legge un intero di configurazione.
	 *
	 * @param chiave nome della chiave
	 * @param predefinito valore restituito se la chiave manca o non e' un numero
	 * @return il valore letto oppure il predefinito
	 */
	public int getIntero(String chiave, int predefinito) {
		String valore = leggi(chiave);
		if (valore == null) {
			return predefinito;
		}
		try {
			return Integer.parseInt(valore);
		} catch (NumberFormatException e) {
			logConfigurazione.warn("Valore non numerico per " + chiave + ": " + valore + ", uso " + predefinito);
			return predefinito;
		}
	}

	/**
	 * Legge un booleano di configurazione ("true" o "false", senza distinzione tra maiuscole e minuscole).
	 *
	 * @param chiave nome della chiave
	 * @param predefinito valore restituito se la chiave manca
	 * @return il valore letto oppure il predefinito
	 */
	public boolean getBooleano(String chiave, boolean predefinito) {
		String valore = leggi(chiave);
		if (valore == null) {
			return predefinito;
		}
		return Boolean.parseBoolean(valore);
	}

	private String leggi(String chiave) {
		String valore = proprieta.getProperty(chiave);
		if (valore == null) {
			logConfigurazione.warn("Chiave di configurazione assente: " + chiave + " (controlla config.properties dell'ambiente)");
			return null;
		}
		return valore.trim();
	}

	private static Properties copia(Properties origine) {
		Properties copia = new Properties();
		if (origine != null) {
			for (String chiave : origine.stringPropertyNames()) {
				copia.setProperty(chiave, origine.getProperty(chiave));
			}
		}
		return copia;
	}
}
