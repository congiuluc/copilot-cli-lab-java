package it.workshop.banca;

import it.workshop.banca.repository.CaricatoreDatiCsv;
import it.workshop.banca.repository.InMemoryContoRepository;
import it.workshop.banca.repository.InMemoryMovimentoRepository;
import it.workshop.banca.servizi.BonificoService;
import it.workshop.banca.servizi.CalcolatoreCommissioni;
import it.workshop.banca.servizi.IbanValidator;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static it.workshop.banca.DatiDiProva.IBAN_BIANCHI;
import static it.workshop.banca.DatiDiProva.IBAN_ROSSI;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BancaDemoAppTest {

    private ByteArrayOutputStream buffer;
    private BancaDemoApp app;

    @Before
    public void prepara() throws UnsupportedEncodingException {
        InMemoryContoRepository conti = new InMemoryContoRepository();
        InMemoryMovimentoRepository movimenti = new InMemoryMovimentoRepository();
        CaricatoreDatiCsv.carica(conti, movimenti);
        Clock clock = Clock.fixed(Instant.parse("2026-04-15T09:00:00Z"), ZoneOffset.UTC);
        BonificoService bonifici = new BonificoService(conti, movimenti, new IbanValidator(),
                new CalcolatoreCommissioni(), clock);
        buffer = new ByteArrayOutputStream();
        app = new BancaDemoApp(conti, movimenti, bonifici, new PrintStream(buffer, true, "UTF-8"));
    }

    private String output() throws UnsupportedEncodingException {
        return buffer.toString("UTF-8");
    }

    @Test
    public void elencaIConti() throws Exception {
        assertEquals(0, app.esegui(new String[] {"conti"}));
        assertTrue(output().contains("Mario Rossi"));
        assertTrue(output().contains("Studio Verdi srl"));
    }

    @Test
    public void senzaArgomentiMostraLAiuto() throws Exception {
        assertEquals(1, app.esegui(new String[0]));
        assertTrue(output().startsWith("Uso:"));
    }

    @Test
    public void esegueUnGiroconto() throws Exception {
        assertEquals(0, app.esegui(new String[] {"bonifico", IBAN_ROSSI, IBAN_BIANCHI, "100.00", "Regalo"}));
        assertTrue(output(), output().contains("giroconto"));
    }

    @Test
    public void segnalaGliErroriFunzionali() throws Exception {
        assertEquals(2, app.esegui(new String[] {"bonifico", IBAN_ROSSI, IBAN_ROSSI, "100.00"}));
        assertTrue(output(), output().contains("STESSO_CONTO"));
    }
}
