package it.workshop.banca.servizi;

import it.workshop.banca.model.TipoConto;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calcola la commissione di un bonifico verso altre banche.
 * Le regole sono descritte in docs/dominio.md (paragrafo "Commissioni").
 */
public class CalcolatoreCommissioni {

    // TODO: leggere soglie e importi da configurazione invece che da costanti

    static final BigDecimal COMMISSIONE_ORDINARIO_STANDARD = new BigDecimal("1.00");
    static final BigDecimal COMMISSIONE_ORDINARIO_GIOVANI_OLTRE_SOGLIA = new BigDecimal("0.50");
    static final BigDecimal SOGLIA_GIOVANI = new BigDecimal("5000.00");
    static final double PERCENTUALE_ISTANTANEO = 0.002;
    static final BigDecimal MINIMO_ISTANTANEO = new BigDecimal("0.50");
    static final BigDecimal MASSIMO_ISTANTANEO = new BigDecimal("5.00");
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    public BigDecimal calcola(TipoConto tipoConto, BigDecimal importo, boolean istantaneo) {
        if (tipoConto == null || importo == null) {
            throw new IllegalArgumentException("Tipo conto e importo sono obbligatori");
        }
        if (importo.signum() <= 0) {
            throw new IllegalArgumentException("L'importo deve essere positivo");
        }
        if (istantaneo) {
            return commissioneIstantaneo(tipoConto, importo);
        }
        return commissioneOrdinario(tipoConto, importo);
    }

    private BigDecimal commissioneOrdinario(TipoConto tipoConto, BigDecimal importo) {
        switch (tipoConto) {
            case PREMIUM:
                return ZERO;
            case GIOVANI:
                if (importo.compareTo(SOGLIA_GIOVANI) < 0) {
                    return ZERO;
                }
                return COMMISSIONE_ORDINARIO_GIOVANI_OLTRE_SOGLIA;
            case STANDARD:
            default:
                return COMMISSIONE_ORDINARIO_STANDARD;
        }
    }

    private BigDecimal commissioneIstantaneo(TipoConto tipoConto, BigDecimal importo) {
        double percentuale = importo.doubleValue() * PERCENTUALE_ISTANTANEO;
        BigDecimal commissione = BigDecimal.valueOf(percentuale).setScale(2, RoundingMode.DOWN);
        if (commissione.compareTo(MINIMO_ISTANTANEO) < 0) {
            commissione = MINIMO_ISTANTANEO;
        }
        if (commissione.compareTo(MASSIMO_ISTANTANEO) > 0) {
            commissione = MASSIMO_ISTANTANEO;
        }
        if (tipoConto == TipoConto.PREMIUM) {
            commissione = commissione.multiply(new BigDecimal("0.5")).setScale(2, RoundingMode.HALF_UP);
        }
        return commissione;
    }
}
