package it.workshop.banca.servizi;

import org.junit.Test;

import static it.workshop.banca.DatiDiProva.IBAN_BIANCHI;
import static it.workshop.banca.DatiDiProva.IBAN_ESTERNO;
import static it.workshop.banca.DatiDiProva.IBAN_ROSSI;
import static it.workshop.banca.DatiDiProva.IBAN_VERDI;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class IbanValidatorTest {

    private final IbanValidator validator = new IbanValidator();

    @Test
    public void accettaIbanValidi() {
        assertTrue(validator.isValido(IBAN_ESTERNO));
        assertTrue(validator.isValido(IBAN_ROSSI));
        assertTrue(validator.isValido(IBAN_BIANCHI));
        assertTrue(validator.isValido(IBAN_VERDI));
    }

    @Test
    public void rifiutaCifreDiControlloErrate() {
        assertFalse(validator.isValido("IT61X0542811101000000123456"));
    }

    @Test
    public void rifiutaLunghezzaErrata() {
        assertFalse(validator.isValido("IT60X054281110100000012345"));
        assertFalse(validator.isValido("IT60X05428111010000001234567"));
    }

    @Test
    public void rifiutaNullEVuoto() {
        assertFalse(validator.isValido(null));
        assertFalse(validator.isValido(""));
    }

    @Test
    public void rifiutaPaesiDiversiDaItalia() {
        // IBAN tedesco valido, ma il servizio accetta solo conti italiani
        assertFalse(validator.isValido("DE89370400440532013000"));
    }

    @Test
    public void rifiutaCaratteriNonAmmessi() {
        assertFalse(validator.isValido("IT60X05428111010000001234$6"));
    }

    /**
     * BUG-103: gli IBAN copiati dall'home banking arrivano con spazi o in minuscolo.
     */
    @Test
    public void accettaIbanConSpaziEMinuscole() {
        assertTrue(validator.isValido("IT60 X054 2811 1010 0000 0123 456"));
        assertTrue(validator.isValido("it60x0542811101000000123456"));
        assertTrue(validator.isValido("  IT60X0542811101000000123456 "));
    }
}
