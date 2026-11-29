package it.workshop.banca.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Conto corrente di un cliente della Banca Demo.
 */
public class Conto {

    private final String iban;
    // TODO: gestire i conti cointestati (piu' intestatari)
    private final String intestatario;
    private final TipoConto tipo;
    private BigDecimal saldo;

    public Conto(String iban, String intestatario, TipoConto tipo, BigDecimal saldo) {
        this.iban = Objects.requireNonNull(iban, "iban");
        this.intestatario = Objects.requireNonNull(intestatario, "intestatario");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.saldo = Objects.requireNonNull(saldo, "saldo");
    }

    public String getIban() {
        return iban;
    }

    public String getIntestatario() {
        return intestatario;
    }

    public TipoConto getTipo() {
        return tipo;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void addebita(BigDecimal importo) {
        saldo = saldo.subtract(importo);
    }

    public void accredita(BigDecimal importo) {
        saldo = saldo.add(importo);
    }

    @Override
    public String toString() {
        return "Conto{" + iban + ", " + intestatario + ", " + tipo + ", saldo=" + saldo.toPlainString() + "}";
    }
}
