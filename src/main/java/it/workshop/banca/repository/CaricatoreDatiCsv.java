package it.workshop.banca.repository;

import it.workshop.banca.model.Conto;
import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.TipoConto;
import it.workshop.banca.model.TipoMovimento;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Carica i dati dimostrativi da src/main/resources/dati (separatore ';').
 */
public final class CaricatoreDatiCsv {

    private CaricatoreDatiCsv() {
    }

    public static void carica(ContoRepository conti, MovimentoRepository movimenti) {
        for (String[] campi : leggi("/dati/conti.csv")) {
            conti.salva(new Conto(campi[0], campi[1], TipoConto.valueOf(campi[2]), new BigDecimal(campi[3])));
        }
        for (String[] campi : leggi("/dati/movimenti.csv")) {
            movimenti.aggiungi(new Movimento(Long.parseLong(campi[0]), campi[1], LocalDate.parse(campi[2]),
                    new BigDecimal(campi[3]), TipoMovimento.valueOf(campi[4]), campi[5]));
        }
    }

    static List<String[]> leggi(String risorsa) {
        InputStream in = CaricatoreDatiCsv.class.getResourceAsStream(risorsa);
        if (in == null) {
            throw new IllegalStateException("Risorsa non trovata: " + risorsa);
        }
        List<String[]> righe = new ArrayList<String[]>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String riga;
            boolean intestazione = true;
            while ((riga = reader.readLine()) != null) {
                if (intestazione) {
                    intestazione = false;
                    continue;
                }
                if (riga.trim().isEmpty() || riga.startsWith("#")) {
                    continue;
                }
                righe.add(riga.split(";", -1));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return righe;
    }
}
