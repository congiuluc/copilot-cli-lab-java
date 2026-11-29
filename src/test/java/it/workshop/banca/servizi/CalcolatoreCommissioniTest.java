package it.workshop.banca.servizi;

import it.workshop.banca.model.TipoConto;
import org.junit.Test;

import java.math.BigDecimal;

import static it.workshop.banca.AssertImporti.assertImporto;

/**
 * Regole in docs/dominio.md, paragrafo "Commissioni".
 */
public class CalcolatoreCommissioniTest {

    private final CalcolatoreCommissioni calcolatore = new CalcolatoreCommissioni();

    private BigDecimal ordinario(TipoConto tipo, String importo) {
        return calcolatore.calcola(tipo, new BigDecimal(importo), false);
    }

    private BigDecimal istantaneo(TipoConto tipo, String importo) {
        return calcolatore.calcola(tipo, new BigDecimal(importo), true);
    }

    @Test
    public void ordinarioStandardCostaUnEuro() {
        assertImporto("1.00", ordinario(TipoConto.STANDARD, "250.00"));
    }

    @Test
    public void ordinarioPremiumGratuito() {
        assertImporto("0.00", ordinario(TipoConto.PREMIUM, "25000.00"));
    }

    @Test
    public void ordinarioGiovaniGratuitoSottoSoglia() {
        assertImporto("0.00", ordinario(TipoConto.GIOVANI, "4999.99"));
    }

    /** BUG-101: la soglia di 5.000,00 euro e' inclusa nella gratuita'. */
    @Test
    public void ordinarioGiovaniGratuitoEsattamenteAllaSoglia() {
        assertImporto("0.00", ordinario(TipoConto.GIOVANI, "5000.00"));
    }

    @Test
    public void ordinarioGiovaniOltreSoglia() {
        assertImporto("0.50", ordinario(TipoConto.GIOVANI, "5000.01"));
    }

    /** BUG-102: 1234,56 x 0,2% = 2,46912 -> arrotondato al centesimo (HALF_UP) = 2,47. */
    @Test
    public void istantaneoArrotondaAlCentesimo() {
        assertImporto("2.47", istantaneo(TipoConto.STANDARD, "1234.56"));
    }

    /** BUG-102: 1002,50 x 0,2% = 2,005 -> 2,01 (meta' centesimo arrotondata per eccesso). */
    @Test
    public void istantaneoArrotondaMetaCentesimoPerEccesso() {
        assertImporto("2.01", istantaneo(TipoConto.STANDARD, "1002.50"));
    }

    @Test
    public void istantaneoApplicaIlMinimo() {
        assertImporto("0.50", istantaneo(TipoConto.STANDARD, "100.00"));
    }

    @Test
    public void istantaneoApplicaIlMassimo() {
        assertImporto("5.00", istantaneo(TipoConto.GIOVANI, "10000.00"));
    }

    @Test
    public void istantaneoPremiumHaLoScontoDelCinquantaPerCento() {
        assertImporto("2.50", istantaneo(TipoConto.PREMIUM, "10000.00"));
        assertImporto("0.25", istantaneo(TipoConto.PREMIUM, "100.00"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void importoZeroNonAmmesso() {
        ordinario(TipoConto.STANDARD, "0.00");
    }

    @Test(expected = IllegalArgumentException.class)
    public void tipoContoObbligatorio() {
        calcolatore.calcola(null, new BigDecimal("10.00"), false);
    }
}
