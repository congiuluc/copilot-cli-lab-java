package it.workshop.banca.model;

import java.math.BigDecimal;

/**
 * Risultato di un bonifico eseguito con successo.
 */
public final class EsitoBonifico {

    private final long idMovimento;
    private final BigDecimal commissione;
    private final BigDecimal saldoResiduo;
    private final boolean giroconto;

    public EsitoBonifico(long idMovimento, BigDecimal commissione, BigDecimal saldoResiduo, boolean giroconto) {
        this.idMovimento = idMovimento;
        this.commissione = commissione;
        this.saldoResiduo = saldoResiduo;
        this.giroconto = giroconto;
    }

    public long getIdMovimento() {
        return idMovimento;
    }

    public BigDecimal getCommissione() {
        return commissione;
    }

    public BigDecimal getSaldoResiduo() {
        return saldoResiduo;
    }

    public boolean isGiroconto() {
        return giroconto;
    }
}
