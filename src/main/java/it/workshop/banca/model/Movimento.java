package it.workshop.banca.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Movimento contabile su un conto. Gli importi in entrata sono positivi,
 * quelli in uscita (addebiti, bonifici in uscita, commissioni) sono negativi.
 */
public final class Movimento {

    private final long id;
    private final String iban;
    private final LocalDate data;
    private final BigDecimal importo;
    private final TipoMovimento tipo;
    private final String descrizione;

    public Movimento(long id, String iban, LocalDate data, BigDecimal importo,
                     TipoMovimento tipo, String descrizione) {
        this.id = id;
        this.iban = Objects.requireNonNull(iban, "iban");
        this.data = Objects.requireNonNull(data, "data");
        this.importo = Objects.requireNonNull(importo, "importo");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.descrizione = descrizione == null ? "" : descrizione;
    }

    public long getId() {
        return id;
    }

    public String getIban() {
        return iban;
    }

    public LocalDate getData() {
        return data;
    }

    public BigDecimal getImporto() {
        return importo;
    }

    public TipoMovimento getTipo() {
        return tipo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public boolean isEntrata() {
        return importo.signum() > 0;
    }

    @Override
    public String toString() {
        return "Movimento{" + id + ", " + data + ", " + importo.toPlainString() + ", " + tipo + ", " + descrizione + "}";
    }
}
