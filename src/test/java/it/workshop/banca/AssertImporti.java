package it.workshop.banca;

import java.math.BigDecimal;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Utilita' per confrontare importi senza dipendere dalla scala del BigDecimal (5.0 == 5.00).
 */
public final class AssertImporti {

    private AssertImporti() {
    }

    public static void assertImporto(String atteso, BigDecimal attuale) {
        assertNotNull("Importo nullo, atteso " + atteso, attuale);
        assertTrue("Atteso " + atteso + " ma era " + attuale.toPlainString(),
                new BigDecimal(atteso).compareTo(attuale) == 0);
    }
}
