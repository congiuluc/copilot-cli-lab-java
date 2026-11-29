package it.workshop.banca.servizi;

import it.workshop.banca.errori.BancaException;
import it.workshop.banca.errori.CodiceErrore;
import it.workshop.banca.model.Conto;
import it.workshop.banca.model.EsitoBonifico;
import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.RichiestaBonifico;
import it.workshop.banca.model.TipoMovimento;
import it.workshop.banca.repository.ContoRepository;
import it.workshop.banca.repository.MovimentoRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Esegue i bonifici: verifica i dati, calcola la commissione, aggiorna i saldi e registra i movimenti.
 * Se il beneficiario e' un cliente della Banca Demo si tratta di un giroconto (sempre gratuito).
 */
public class BonificoService {

    private final ContoRepository conti;
    private final MovimentoRepository movimenti;
    private final IbanValidator ibanValidator;
    private final CalcolatoreCommissioni calcolatore;
    private final Clock clock;

    public BonificoService(ContoRepository conti, MovimentoRepository movimenti, IbanValidator ibanValidator,
                           CalcolatoreCommissioni calcolatore, Clock clock) {
        this.conti = conti;
        this.movimenti = movimenti;
        this.ibanValidator = ibanValidator;
        this.calcolatore = calcolatore;
        this.clock = clock;
    }

    public EsitoBonifico esegui(RichiestaBonifico richiesta) {
        if (richiesta == null) {
            throw new IllegalArgumentException("La richiesta di bonifico e' obbligatoria");
        }
        BigDecimal importo = richiesta.getImporto();
        if (importo == null || importo.signum() <= 0 || importo.scale() > 2) {
            throw new BancaException(CodiceErrore.IMPORTO_NON_VALIDO,
                    "Importo non valido: deve essere positivo e avere al massimo 2 decimali");
        }
        final String ibanOrdinante = richiesta.getIbanOrdinante();
        final String ibanBeneficiario = richiesta.getIbanBeneficiario();
        if (!ibanValidator.isValido(ibanOrdinante)) {
            throw new BancaException(CodiceErrore.IBAN_NON_VALIDO, "IBAN ordinante non valido: " + ibanOrdinante);
        }
        if (!ibanValidator.isValido(ibanBeneficiario)) {
            throw new BancaException(CodiceErrore.IBAN_NON_VALIDO, "IBAN beneficiario non valido: " + ibanBeneficiario);
        }
        if (ibanOrdinante.equals(ibanBeneficiario)) {
            throw new BancaException(CodiceErrore.STESSO_CONTO, "Ordinante e beneficiario coincidono");
        }
        Conto ordinante = conti.trova(ibanOrdinante).orElseThrow(
                () -> new BancaException(CodiceErrore.CONTO_NON_TROVATO, "Conto non trovato: " + ibanOrdinante));

        Optional<Conto> contoBeneficiario = conti.trova(ibanBeneficiario);
        boolean giroconto = contoBeneficiario.isPresent();
        BigDecimal commissione = giroconto
                ? new BigDecimal("0.00")
                : calcolatore.calcola(ordinante.getTipo(), importo, richiesta.isIstantaneo());

        BigDecimal totale = importo.add(commissione);
        if (ordinante.getSaldo().compareTo(totale) < 0) {
            throw new BancaException(CodiceErrore.SALDO_INSUFFICIENTE,
                    "Saldo insufficiente: disponibile " + ordinante.getSaldo().toPlainString()
                            + ", richiesto " + totale.toPlainString());
        }

        LocalDate oggi = LocalDate.now(clock);
        String causale = richiesta.getCausale() == null ? "" : richiesta.getCausale().trim();
        String nomeBeneficiario = richiesta.getNomeBeneficiario() == null ? ibanBeneficiario : richiesta.getNomeBeneficiario();

        ordinante.addebita(importo);
        Movimento uscita = movimenti.registra(ibanOrdinante, oggi, importo.negate(), TipoMovimento.BONIFICO_USCITA,
                descrizione("Bonifico a " + nomeBeneficiario, causale));
        if (commissione.signum() > 0) {
            ordinante.addebita(commissione);
            movimenti.registra(ibanOrdinante, oggi, commissione.negate(), TipoMovimento.COMMISSIONE,
                    richiesta.isIstantaneo() ? "Commissione bonifico istantaneo" : "Commissione bonifico");
        }
        if (giroconto) {
            Conto beneficiario = contoBeneficiario.get();
            beneficiario.accredita(importo);
            movimenti.registra(ibanBeneficiario, oggi, importo, TipoMovimento.BONIFICO_ENTRATA,
                    descrizione("Bonifico da " + ordinante.getIntestatario(), causale));
        }
        return new EsitoBonifico(uscita.getId(), commissione, ordinante.getSaldo(), giroconto);
    }

    private static String descrizione(String base, String causale) {
        return causale.isEmpty() ? base : base + " - " + causale;
    }
}
