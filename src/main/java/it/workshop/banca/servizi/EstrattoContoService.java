package it.workshop.banca.servizi;

import it.workshop.banca.model.EstrattoConto;
import it.workshop.banca.repository.ContoRepository;
import it.workshop.banca.repository.MovimentoRepository;

import java.time.LocalDate;

/**
 * Genera l'estratto conto di un periodo.
 * Requisiti e criteri di accettazione: docs/richieste/FR-001-estratto-conto.md
 */
public class EstrattoContoService {

    private final ContoRepository conti;
    private final MovimentoRepository movimenti;

    public EstrattoContoService(ContoRepository conti, MovimentoRepository movimenti) {
        this.conti = conti;
        this.movimenti = movimenti;
    }

    public EstrattoConto genera(String iban, LocalDate dal, LocalDate al) {
        // TODO [Lab 2 - FR-001] implementare secondo i criteri di accettazione
        throw new UnsupportedOperationException("FR-001 non ancora implementata (Lab 2)");
    }
}
