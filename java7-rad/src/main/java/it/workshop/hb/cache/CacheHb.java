package it.workshop.hb.cache;

import it.workshop.hb.common.Costanti;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

/**
 * Accesso alle cache ehcache della piattaforma per le liste di configurazione a lettura frequente.
 * <p>
 * Le cache sono definite nel file {@code ehcache.xml} della cartella dell'ambiente: una cache nuova
 * va aggiunta in TUTTE le cartelle ambiente. La lettura e' best-effort: se la cache non esiste o il
 * caricatore fallisce, l'errore finisce nel log e il chiamante riceve una lista vuota.
 */
public class CacheHb {

	private static final Logger logCache = LogManager.getLogger(CacheHb.class);

	private static CacheHb istanza;

	private final CacheManager cacheManager;

	/**
	 * @param cacheManager gestore delle cache da usare
	 */
	public CacheHb(CacheManager cacheManager) {
		this.cacheManager = cacheManager;
	}

	/**
	 * Restituisce le cache dell'ambiente corrente, create alla prima chiamata da {@code ehcache.xml}.
	 *
	 * @return l'istanza condivisa
	 */
	public static synchronized CacheHb getIstanza() {
		if (istanza == null) {
			String cartella = System.getProperty(Costanti.PROPRIETA_CARTELLA_CONFIG, Costanti.CARTELLA_CONFIG_PREDEFINITA);
			File fileEhcache = new File(cartella, Costanti.FILE_EHCACHE);
			istanza = new CacheHb(CacheManager.newInstance(fileEhcache.getPath()));
		}
		return istanza;
	}

	/**
	 * Legge una lista dalla cache; se manca la carica con il caricatore e la mette in cache.
	 *
	 * @param nomeCache nome della cache in {@code ehcache.xml}
	 * @param chiave chiave dell'elemento nella cache
	 * @param caricatore chi legge la lista quando non e' in cache
	 * @param <T> tipo degli elementi
	 * @return una copia della lista; lista vuota (mai null) in caso di errore
	 */
	@SuppressWarnings("unchecked")
	public <T> List<T> leggiLista(String nomeCache, String chiave, CaricatoreLista<T> caricatore) {
		try {
			Cache cache = cacheManager.getCache(nomeCache);
			if (cache == null) {
				logCache.error("Cache " + nomeCache + " non definita in ehcache.xml: restituisco una lista vuota");
				return new ArrayList<T>();
			}
			Element elemento = cache.get(chiave);
			if (elemento != null) {
				return new ArrayList<T>((List<T>) elemento.getObjectValue());
			}
			List<T> lista = caricatore.carica();
			List<T> daSalvare = lista != null ? new ArrayList<T>(lista) : new ArrayList<T>();
			cache.put(new Element(chiave, daSalvare));
			return new ArrayList<T>(daSalvare);
		} catch (Exception e) {
			logCache.error("Lettura della cache " + nomeCache + " (chiave " + chiave + ") non riuscita: restituisco una lista vuota", e);
			return new ArrayList<T>();
		}
	}
}
