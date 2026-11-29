package it.workshop.banca.repository;

import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.TipoMovimento;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static it.workshop.banca.DatiDiProva.IBAN_ROSSI;
import static it.workshop.banca.AssertImporti.assertImporto;
import static org.junit.Assert.assertEquals;

public class CaricatoreDatiCsvTest {

    @Test
    public void caricaContiEMovimentiDimostrativi() {
        InMemoryContoRepository conti = new InMemoryContoRepository();
        InMemoryMovimentoRepository movimenti = new InMemoryMovimentoRepository();

        CaricatoreDatiCsv.carica(conti, movimenti);

        assertEquals(3, conti.tutti().size());
        assertImporto("5000.00", conti.trova(IBAN_ROSSI).get().getSaldo());
        assertEquals(7, movimenti.perIban(IBAN_ROSSI).size());

        Movimento nuovo = movimenti.registra(IBAN_ROSSI, LocalDate.of(2026, 4, 15), new BigDecimal("-10.00"),
                TipoMovimento.ADDEBITO, "Prova");
        assertEquals("Il nuovo id segue l'ultimo caricato", 12L, nuovo.getId());
    }
}
