package it.workshop.banca.repository;

import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.TipoMovimento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Archivio dei movimenti contabili.
 */
public interface MovimentoRepository {

    /**
     * Crea un nuovo movimento assegnandogli il prossimo identificativo disponibile.
     */
    Movimento registra(String iban, LocalDate data, BigDecimal importo, TipoMovimento tipo, String descrizione);

    /**
     * Aggiunge un movimento gia' esistente (ad esempio caricato da file).
     */
    void aggiungi(Movimento movimento);

    /**
     * Restituisce i movimenti del conto nell'ordine in cui sono stati inseriti (nessun ordinamento).
     */
    List<Movimento> perIban(String iban);
}
