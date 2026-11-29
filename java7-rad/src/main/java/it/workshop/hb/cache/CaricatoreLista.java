package it.workshop.hb.cache;

import java.util.List;

/**
 * Carica una lista da mettere in cache quando la cache non la contiene (o e' scaduta).
 *
 * @param <T> tipo degli elementi della lista
 */
public interface CaricatoreLista<T> {

	/**
	 * Legge la lista dalla fonte originale (di solito un DAO).
	 *
	 * @return la lista letta
	 * @throws Exception qualunque errore di lettura: {@link CacheHb} lo registra nel log
	 */
	List<T> carica() throws Exception;
}
