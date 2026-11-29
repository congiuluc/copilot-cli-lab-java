package it.workshop.hb;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.config.CacheConfiguration;
import net.sf.ehcache.config.Configuration;

/**
 * Crea un CacheManager ehcache in memoria per i test, con le cache indicate
 * (stessi parametri di ehcache.xml: 10 elementi, 3600 secondi).
 * Ricordarsi di chiamare {@code shutdown()} in un metodo {@code @After}.
 */
public final class CacheDiProva {

	private static int contatore;

	private CacheDiProva() {
	}

	/**
	 * @param nomiCache nomi delle cache da creare
	 * @return un CacheManager con nome univoco
	 */
	public static synchronized CacheManager creaCacheManager(String... nomiCache) {
		contatore++;
		Configuration configurazione = new Configuration();
		configurazione.setName("cache-di-prova-" + contatore + "-" + System.nanoTime());
		configurazione.setUpdateCheck(false);
		CacheManager cacheManager = new CacheManager(configurazione);
		for (String nome : nomiCache) {
			cacheManager.addCache(new Cache(new CacheConfiguration(nome, 10).timeToLiveSeconds(3600).timeToIdleSeconds(3600)));
		}
		return cacheManager;
	}
}
