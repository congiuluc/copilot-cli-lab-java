package it.workshop.banca.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estratto conto di un periodo (vedi docs/richieste/FR-001-estratto-conto.md).
 */
public final class EstrattoConto {

    private final String iban;
    private final String intestatario;
    private final LocalDate dal;
    private final LocalDate al;
    private final BigDecimal saldoIniziale;
    private final BigDecimal saldoFinale;
    private final BigDecimal totaleEntrate;
    private final BigDecimal totaleUscite;
    private final List<Movimento> movimenti;

    public EstrattoConto(String iban, String intestatario, LocalDate dal, LocalDate al,
                         BigDecimal saldoIniziale, BigDecimal saldoFinale,
                         BigDecimal totaleEntrate, BigDecimal totaleUscite,
                         List<Movimento> movimenti) {
        this.iban = iban;
        this.intestatario = intestatario;
        this.dal = dal;
        this.al = al;
        this.saldoIniziale = saldoIniziale;
        this.saldoFinale = saldoFinale;
        this.totaleEntrate = totaleEntrate;
        this.totaleUscite = totaleUscite;
        this.movimenti = Collections.unmodifiableList(new ArrayList<Movimento>(movimenti));
    }

    public String getIban() {
        return iban;
    }

    public String getIntestatario() {
        return intestatario;
    }

    public LocalDate getDal() {
        return dal;
    }

    public LocalDate getAl() {
        return al;
    }

    public BigDecimal getSaldoIniziale() {
        return saldoIniziale;
    }

    public BigDecimal getSaldoFinale() {
        return saldoFinale;
    }

    public BigDecimal getTotaleEntrate() {
        return totaleEntrate;
    }

    public BigDecimal getTotaleUscite() {
        return totaleUscite;
    }

    public List<Movimento> getMovimenti() {
        return movimenti;
    }
}
