package it.workshop.banca.servizi;

import it.workshop.banca.LabAbilitati;
import it.workshop.banca.errori.BancaException;
import it.workshop.banca.errori.CodiceErrore;
import it.workshop.banca.model.Conto;
import it.workshop.banca.model.EstrattoConto;
import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.TipoConto;
import it.workshop.banca.model.TipoMovimento;
import it.workshop.banca.repository.InMemoryContoRepository;
import it.workshop.banca.repository.InMemoryMovimentoRepository;
import org.junit.Assume;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static it.workshop.banca.DatiDiProva.IBAN_ROSSI;
import static it.workshop.banca.DatiDiProva.IBAN_SENZA_CONTO;
import static it.workshop.banca.AssertImporti.assertImporto;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Test di accettazione di FR-001 (Lab 2). Saltati finche' non si esegue: mvn test "-Dlab2=true"
 */
public class EstrattoContoServiceTest {

    private EstrattoContoService service;

    @BeforeClass
    public static void soloSeIlLabEAbilitato() {
        Assume.assumeTrue("Test di accettazione del Lab 2: eseguire con -Dlab2=true", LabAbilitati.abilitato("lab2"));
    }

    @Before
    public void prepara() {
        InMemoryContoRepository conti = new InMemoryContoRepository();
        InMemoryMovimentoRepository movimenti = new InMemoryMovimentoRepository();
        conti.salva(new Conto(IBAN_ROSSI, "Mario Rossi", TipoConto.STANDARD, new BigDecimal("5000.00")));
        // inseriti volutamente in ordine sparso
        movimenti.aggiungi(mov(1, "2026-02-27", "2500.00", TipoMovimento.ACCREDITO, "Stipendio febbraio"));
        movimenti.aggiungi(mov(2, "2026-03-27", "2500.00", TipoMovimento.ACCREDITO, "Stipendio marzo"));
        movimenti.aggiungi(mov(3, "2026-03-05", "-350.00", TipoMovimento.BONIFICO_USCITA, "Bonifico affitto; marzo"));
        movimenti.aggiungi(mov(4, "2026-03-02", "-45.90", TipoMovimento.ADDEBITO, "Bolletta luce"));
        movimenti.aggiungi(mov(5, "2026-03-05", "-1.00", TipoMovimento.COMMISSIONE, "Commissione bonifico"));
        movimenti.aggiungi(mov(6, "2026-03-31", "-120.00", TipoMovimento.ADDEBITO, "Spesa \"Supermercato\""));
        movimenti.aggiungi(mov(7, "2026-04-02", "-80.10", TipoMovimento.ADDEBITO, "Carburante"));
        service = new EstrattoContoService(conti, movimenti);
    }

    private static Movimento mov(long id, String data, String importo, TipoMovimento tipo, String descrizione) {
        return new Movimento(id, IBAN_ROSSI, LocalDate.parse(data), new BigDecimal(importo), tipo, descrizione);
    }

    @Test
    public void estrattoDelMeseDiMarzo() {
        EstrattoConto estratto = service.genera(IBAN_ROSSI, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));

        assertEquals(IBAN_ROSSI, estratto.getIban());
        assertEquals("Mario Rossi", estratto.getIntestatario());
        assertEquals(5, estratto.getMovimenti().size());
        assertImporto("3097.00", estratto.getSaldoIniziale());
        assertImporto("2500.00", estratto.getTotaleEntrate());
        assertImporto("516.90", estratto.getTotaleUscite());
        assertImporto("5080.10", estratto.getSaldoFinale());
    }

    @Test
    public void movimentiOrdinatiPerDataEPoiPerId() {
        EstrattoConto estratto = service.genera(IBAN_ROSSI, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));

        long[] attesi = {4, 3, 5, 2, 6};
        for (int i = 0; i < attesi.length; i++) {
            assertEquals("posizione " + i, attesi[i], estratto.getMovimenti().get(i).getId());
        }
    }

    @Test
    public void estremiDelPeriodoInclusi() {
        EstrattoConto estratto = service.genera(IBAN_ROSSI, LocalDate.of(2026, 3, 5), LocalDate.of(2026, 3, 5));

        assertEquals(2, estratto.getMovimenti().size());
        assertImporto("3051.10", estratto.getSaldoIniziale());
        assertImporto("2700.10", estratto.getSaldoFinale());
    }

    @Test
    public void periodoSenzaMovimenti() {
        EstrattoConto estratto = service.genera(IBAN_ROSSI, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertTrue(estratto.getMovimenti().isEmpty());
        assertImporto("597.00", estratto.getSaldoIniziale());
        assertImporto("597.00", estratto.getSaldoFinale());
        assertImporto("0.00", estratto.getTotaleEntrate());
        assertImporto("0.00", estratto.getTotaleUscite());
    }

    @Test
    public void rifiutaPeriodoInvertito() {
        assertThrows(IllegalArgumentException.class,
                () -> service.genera(IBAN_ROSSI, LocalDate.of(2026, 3, 31), LocalDate.of(2026, 3, 1)));
    }

    @Test
    public void rifiutaPeriodoOltreUnAnno() {
        assertThrows(IllegalArgumentException.class,
                () -> service.genera(IBAN_ROSSI, LocalDate.of(2025, 1, 1), LocalDate.of(2026, 3, 1)));
    }

    @Test
    public void contoInesistente() {
        BancaException errore = assertThrows(BancaException.class,
                () -> service.genera(IBAN_SENZA_CONTO, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)));
        assertEquals(CodiceErrore.CONTO_NON_TROVATO, errore.getCodice());
    }
}
