package it.workshop.banca.repository;

import it.workshop.banca.model.Conto;

import java.util.List;
import java.util.Optional;

/**
 * Accesso ai conti correnti.
 */
public interface ContoRepository {

    Optional<Conto> trova(String iban);

    List<Conto> tutti();

    void salva(Conto conto);
}
