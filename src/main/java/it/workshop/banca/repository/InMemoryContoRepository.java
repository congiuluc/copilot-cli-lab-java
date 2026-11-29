package it.workshop.banca.repository;

import it.workshop.banca.model.Conto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementazione in memoria, sufficiente per la demo e per i test.
 */
public class InMemoryContoRepository implements ContoRepository {

    private final Map<String, Conto> conti = new LinkedHashMap<String, Conto>();

    @Override
    public Optional<Conto> trova(String iban) {
        if (iban == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(conti.get(iban));
    }

    @Override
    public List<Conto> tutti() {
        return new ArrayList<Conto>(conti.values());
    }

    @Override
    public void salva(Conto conto) {
        conti.put(conto.getIban(), conto);
    }
}
