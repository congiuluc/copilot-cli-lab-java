package it.workshop.banca.export;

import it.workshop.banca.LabAbilitati;
import it.workshop.banca.model.EstrattoConto;
import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.TipoMovimento;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static it.workshop.banca.DatiDiProva.IBAN_ROSSI;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Test di accettazione di FR-002 (Lab 6). Saltati finche' non si esegue: mvn test "-Dlab6=true"
 */
public class EsportatoreCsvEstrattoTest {

    private final EsportatoreCsvEstratto esportatore = new EsportatoreCsvEstratto();

    @BeforeClass
    public static void soloSeIlLabEAbilitato() {
        Assume.assumeTrue("Test di accettazione del Lab 6: eseguire con -Dlab6=true", LabAbilitati.abilitato("lab6"));
    }

    private static Movimento mov(long id, String data, String importo, TipoMovimento tipo, String descrizione) {
        return new Movimento(id, IBAN_ROSSI, LocalDate.parse(data), new BigDecimal(importo), tipo, descrizione);
    }

    private static EstrattoConto estrattoDiMarzo() {
        List<Movimento> movimenti = Arrays.asList(
                mov(4, "2026-03-02", "-45.90", TipoMovimento.ADDEBITO, "Bolletta luce"),
                mov(3, "2026-03-05", "-350.00", TipoMovimento.BONIFICO_USCITA, "Bonifico affitto; marzo"),
                mov(5, "2026-03-05", "-1.00", TipoMovimento.COMMISSIONE, "Commissione bonifico"),
                mov(2, "2026-03-27", "2500.00", TipoMovimento.ACCREDITO, "Stipendio marzo"),
                mov(6, "2026-03-31", "-120.00", TipoMovimento.ADDEBITO, "Spesa \"Supermercato\""));
        return new EstrattoConto(IBAN_ROSSI, "Mario Rossi", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31),
                new BigDecimal("3097.00"), new BigDecimal("5080.10"),
                new BigDecimal("2500.00"), new BigDecimal("516.90"), movimenti);
    }

    @Test
    public void esportaLEstrattoNelFormatoConcordato() {
        String atteso = "# Estratto conto " + IBAN_ROSSI + " dal 01/03/2026 al 31/03/2026\n"
                + "data;descrizione;tipo;importo\n"
                + "02/03/2026;Bolletta luce;ADDEBITO;-45,90\n"
                + "05/03/2026;\"Bonifico affitto; marzo\";BONIFICO_USCITA;-350,00\n"
                + "05/03/2026;Commissione bonifico;COMMISSIONE;-1,00\n"
                + "27/03/2026;Stipendio marzo;ACCREDITO;2500,00\n"
                + "31/03/2026;\"Spesa \"\"Supermercato\"\"\";ADDEBITO;-120,00\n"
                + ";Saldo iniziale;;3097,00\n"
                + ";Saldo finale;;5080,10\n";

        assertEquals(atteso, esportatore.esporta(estrattoDiMarzo()));
    }

    @Test
    public void importiSenzaSeparatoreDelleMigliaia() {
        List<Movimento> movimenti = new ArrayList<Movimento>();
        movimenti.add(mov(1, "2026-03-10", "1234567.8", TipoMovimento.ACCREDITO, "Vendita immobile"));
        EstrattoConto estratto = new EstrattoConto(IBAN_ROSSI, "Mario Rossi",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31),
                new BigDecimal("0"), new BigDecimal("1234567.8"),
                new BigDecimal("1234567.8"), BigDecimal.ZERO, movimenti);

        String csv = esportatore.esporta(estratto);

        assertTrue(csv, csv.contains("10/03/2026;Vendita immobile;ACCREDITO;1234567,80\n"));
        assertTrue(csv, csv.contains(";Saldo iniziale;;0,00\n"));
    }

    @Test
    public void estrattoSenzaMovimenti() {
        EstrattoConto vuoto = new EstrattoConto(IBAN_ROSSI, "Mario Rossi",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                new BigDecimal("597.00"), new BigDecimal("597.00"),
                BigDecimal.ZERO, BigDecimal.ZERO, new ArrayList<Movimento>());

        String[] righe = esportatore.esporta(vuoto).split("\n");

        assertEquals(4, righe.length);
        assertEquals("data;descrizione;tipo;importo", righe[1]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void estrattoObbligatorio() {
        esportatore.esporta(null);
    }
}
