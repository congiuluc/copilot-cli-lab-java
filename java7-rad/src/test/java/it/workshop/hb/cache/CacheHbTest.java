package it.workshop.hb.cache;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import it.workshop.hb.CacheDiProva;

import java.util.Arrays;
import java.util.List;

import net.sf.ehcache.CacheManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test della lettura best-effort delle liste in cache.
 */
public class CacheHbTest {

	private static final String NOME_CACHE = "TipiDisposizione";

	private CacheManager cacheManager;

	private CacheHb cache;

	@Before
	public void preparaCache() {
		cacheManager = CacheDiProva.creaCacheManager(NOME_CACHE);
		cache = new CacheHb(cacheManager);
	}

	@After
	public void chiudiCache() {
		cacheManager.shutdown();
	}

	@Test
	public void caricatoreCheFallisceRestituisceUnaListaVuota() {
		List<String> lista = cache.leggiLista(NOME_CACHE, "chiave", new CaricatoreLista<String>() {
			@Override
			public List<String> carica() throws Exception {
				throw new IllegalStateException("database non raggiungibile");
			}
		});

		assertTrue(lista.isEmpty());
	}

	@Test
	public void secondaLetturaNonRichiamaIlCaricatore() {
		final int[] chiamate = new int[1];
		CaricatoreLista<String> caricatore = new CaricatoreLista<String>() {
			@Override
			public List<String> carica() {
				chiamate[0]++;
				return Arrays.asList("BONIFICI", "GIROCONTO");
			}
		};

		List<String> prima = cache.leggiLista(NOME_CACHE, "chiave", caricatore);
		List<String> seconda = cache.leggiLista(NOME_CACHE, "chiave", caricatore);

		assertEquals(1, chiamate[0]);
		assertEquals(Arrays.asList("BONIFICI", "GIROCONTO"), prima);
		assertEquals(prima, seconda);
	}

	@Test
	public void cacheNonDefinitaInEhcacheXmlRestituisceUnaListaVuota() {
		final int[] chiamate = new int[1];
		List<String> lista = cache.leggiLista("CacheInesistente", "chiave", new CaricatoreLista<String>() {
			@Override
			public List<String> carica() {
				chiamate[0]++;
				return Arrays.asList("BONIFICI");
			}
		});

		assertTrue(lista.isEmpty());
		assertEquals(0, chiamate[0]);
	}
}
