package it.workshop.banca.repository;

import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.TipoMovimento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementazione in memoria dei movimenti.
 */
public class InMemoryMovimentoRepository implements MovimentoRepository {

    private final List<Movimento> movimenti = new ArrayList<Movimento>();
    private final AtomicLong sequenza = new AtomicLong();

    @Override
    public Movimento registra(String iban, LocalDate data, BigDecimal importo, TipoMovimento tipo, String descrizione) {
        Movimento movimento = new Movimento(sequenza.incrementAndGet(), iban, data, importo, tipo, descrizione);
        movimenti.add(movimento);
        return movimento;
    }

    @Override
    public void aggiungi(Movimento movimento) {
        movimenti.add(movimento);
        if (movimento.getId() > sequenza.get()) {
            sequenza.set(movimento.getId());
        }
    }

    @Override
    public List<Movimento> perIban(String iban) {
        List<Movimento> risultato = new ArrayList<Movimento>();
        for (Movimento movimento : movimenti) {
            if (movimento.getIban().equals(iban)) {
                risultato.add(movimento);
            }
        }
        return risultato;
    }
}
