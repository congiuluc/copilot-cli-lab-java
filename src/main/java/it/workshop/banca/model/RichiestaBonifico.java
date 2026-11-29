package it.workshop.banca.model;

import java.math.BigDecimal;

/**
 * Dati inseriti dal cliente per disporre un bonifico.
 */
public final class RichiestaBonifico {

    private final String ibanOrdinante;
    private final String ibanBeneficiario;
    private final String nomeBeneficiario;
    private final BigDecimal importo;
    private final String causale;
    private final boolean istantaneo;

    public RichiestaBonifico(String ibanOrdinante, String ibanBeneficiario, String nomeBeneficiario,
                             BigDecimal importo, String causale, boolean istantaneo) {
        this.ibanOrdinante = ibanOrdinante;
        this.ibanBeneficiario = ibanBeneficiario;
        this.nomeBeneficiario = nomeBeneficiario;
        this.importo = importo;
        this.causale = causale;
        this.istantaneo = istantaneo;
    }

    public String getIbanOrdinante() {
        return ibanOrdinante;
    }

    public String getIbanBeneficiario() {
        return ibanBeneficiario;
    }

    public String getNomeBeneficiario() {
        return nomeBeneficiario;
    }

    public BigDecimal getImporto() {
        return importo;
    }

    public String getCausale() {
        return causale;
    }

    public boolean isIstantaneo() {
        return istantaneo;
    }
}
