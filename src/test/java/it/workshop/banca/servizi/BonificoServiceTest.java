package it.workshop.banca.servizi;

import it.workshop.banca.errori.BancaException;
import it.workshop.banca.errori.CodiceErrore;
import it.workshop.banca.model.Conto;
import it.workshop.banca.model.EsitoBonifico;
import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.RichiestaBonifico;
import it.workshop.banca.model.TipoConto;
import it.workshop.banca.model.TipoMovimento;
import it.workshop.banca.repository.InMemoryContoRepository;
import it.workshop.banca.repository.InMemoryMovimentoRepository;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static it.workshop.banca.DatiDiProva.IBAN_BIANCHI;
import static it.workshop.banca.DatiDiProva.IBAN_ESTERNO;
import static it.workshop.banca.DatiDiProva.IBAN_ROSSI;
import static it.workshop.banca.DatiDiProva.IBAN_SENZA_CONTO;
import static it.workshop.banca.DatiDiProva.IBAN_VERDI;
import static it.workshop.banca.AssertImporti.assertImporto;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class BonificoServiceTest {

    private static final LocalDate OGGI = LocalDate.of(2026, 4, 15);

    private InMemoryContoRepository conti;
    private InMemoryMovimentoRepository movimenti;
    private BonificoService service;

    @Before
    public void prepara() {
        conti = new InMemoryContoRepository();
        movimenti = new InMemoryMovimentoRepository();
        conti.salva(new Conto(IBAN_ROSSI, "Mario Rossi", TipoConto.STANDARD, new BigDecimal("5000.00")));
        conti.salva(new Conto(IBAN_BIANCHI, "Giulia Bianchi", TipoConto.GIOVANI, new BigDecimal("800.00")));
        conti.salva(new Conto(IBAN_VERDI, "Studio Verdi srl", TipoConto.PREMIUM, new BigDecimal("15000.00")));
        Clock clock = Clock.fixed(Instant.parse("2026-04-15T09:00:00Z"), ZoneOffset.UTC);
        service = new BonificoService(conti, movimenti, new IbanValidator(), new CalcolatoreCommissioni(), clock);
    }

    private static RichiestaBonifico bonifico(String da, String a, String importo, boolean istantaneo) {
        return new RichiestaBonifico(da, a, "Beneficiario di prova", new BigDecimal(importo), "Prova", istantaneo);
    }

    private BigDecimal saldo(String iban) {
        return conti.trova(iban).get().getSaldo();
    }

    @Test
    public void bonificoOrdinarioVersoAltraBanca() {
        EsitoBonifico esito = service.esegui(bonifico(IBAN_ROSSI, IBAN_ESTERNO, "500.00", false));

        assertFalse(esito.isGiroconto());
        assertImporto("1.00", esito.getCommissione());
        assertImporto("4499.00", esito.getSaldoResiduo());
        assertImporto("4499.00", saldo(IBAN_ROSSI));

        List<Movimento> registrati = movimenti.perIban(IBAN_ROSSI);
        assertEquals(2, registrati.size());
        assertEquals(TipoMovimento.BONIFICO_USCITA, registrati.get(0).getTipo());
        assertImporto("-500.00", registrati.get(0).getImporto());
        assertEquals(OGGI, registrati.get(0).getData());
        assertEquals(TipoMovimento.COMMISSIONE, registrati.get(1).getTipo());
        assertImporto("-1.00", registrati.get(1).getImporto());
    }

    @Test
    public void girocontoGratuitoEAccreditatoAlBeneficiario() {
        EsitoBonifico esito = service.esegui(bonifico(IBAN_ROSSI, IBAN_BIANCHI, "200.00", false));

        assertTrue(esito.isGiroconto());
        assertImporto("0.00", esito.getCommissione());
        assertImporto("4800.00", saldo(IBAN_ROSSI));
        assertImporto("1000.00", saldo(IBAN_BIANCHI));
        assertEquals(1, movimenti.perIban(IBAN_BIANCHI).size());
        assertEquals(TipoMovimento.BONIFICO_ENTRATA, movimenti.perIban(IBAN_BIANCHI).get(0).getTipo());
    }

    @Test
    public void laCommissioneConcorreAlSaldoDisponibile() {
        BancaException errore = assertThrows(BancaException.class,
                () -> service.esegui(bonifico(IBAN_ROSSI, IBAN_ESTERNO, "4999.50", false)));

        assertEquals(CodiceErrore.SALDO_INSUFFICIENTE, errore.getCodice());
        assertImporto("5000.00", saldo(IBAN_ROSSI));
        assertTrue(movimenti.perIban(IBAN_ROSSI).isEmpty());
    }

    @Test
    public void bonificoIstantaneoPremiumConSconto() {
        EsitoBonifico esito = service.esegui(bonifico(IBAN_VERDI, IBAN_ESTERNO, "10000.00", true));

        assertImporto("2.50", esito.getCommissione());
        assertImporto("4997.50", saldo(IBAN_VERDI));
    }

    @Test
    public void rifiutaIbanBeneficiarioNonValido() {
        BancaException errore = assertThrows(BancaException.class,
                () -> service.esegui(bonifico(IBAN_ROSSI, "IT61X0542811101000000123456", "10.00", false)));
        assertEquals(CodiceErrore.IBAN_NON_VALIDO, errore.getCodice());
    }

    @Test
    public void rifiutaBonificoVersoLoStessoConto() {
        BancaException errore = assertThrows(BancaException.class,
                () -> service.esegui(bonifico(IBAN_ROSSI, IBAN_ROSSI, "10.00", false)));
        assertEquals(CodiceErrore.STESSO_CONTO, errore.getCodice());
    }

    @Test
    public void rifiutaImportiNonValidi() {
        for (String importo : new String[] {"0.00", "-5.00", "10.001"}) {
            BancaException errore = assertThrows(BancaException.class,
                    () -> service.esegui(bonifico(IBAN_ROSSI, IBAN_ESTERNO, importo, false)));
            assertEquals("importo " + importo, CodiceErrore.IMPORTO_NON_VALIDO, errore.getCodice());
        }
    }

    @Test
    public void rifiutaOrdinanteSenzaConto() {
        BancaException errore = assertThrows(BancaException.class,
                () -> service.esegui(bonifico(IBAN_SENZA_CONTO, IBAN_ESTERNO, "10.00", false)));
        assertEquals(CodiceErrore.CONTO_NON_TROVATO, errore.getCodice());
    }

    /** BUG-103: l'IBAN digitato con spazi e in minuscolo deve essere accettato e normalizzato. */
    @Test
    public void accettaIbanOrdinanteFormattato() {
        EsitoBonifico esito = service.esegui(
                bonifico("it69 x999 9901 6001 0000 0000 001", IBAN_ESTERNO, "500.00", false));

        assertImporto("4499.00", esito.getSaldoResiduo());
        assertEquals("I movimenti vanno registrati sull'IBAN normalizzato",
                2, movimenti.perIban(IBAN_ROSSI).size());
    }
}
