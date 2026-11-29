package it.workshop.banca;

import it.workshop.banca.errori.BancaException;
import it.workshop.banca.model.Conto;
import it.workshop.banca.model.EsitoBonifico;
import it.workshop.banca.model.Movimento;
import it.workshop.banca.model.RichiestaBonifico;
import it.workshop.banca.repository.CaricatoreDatiCsv;
import it.workshop.banca.repository.ContoRepository;
import it.workshop.banca.repository.InMemoryContoRepository;
import it.workshop.banca.repository.InMemoryMovimentoRepository;
import it.workshop.banca.repository.MovimentoRepository;
import it.workshop.banca.servizi.BonificoService;
import it.workshop.banca.servizi.CalcolatoreCommissioni;
import it.workshop.banca.servizi.IbanValidator;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Piccola interfaccia a riga di comando della Banca Demo.
 * I dati sono in memoria: ogni esecuzione riparte dai file in src/main/resources/dati.
 *
 * Esempi:
 *   java -jar target/banca-demo-1.0.0-SNAPSHOT.jar conti
 *   java -jar target/banca-demo-1.0.0-SNAPSHOT.jar movimenti IT69X9999901600100000000001
 *   java -jar target/banca-demo-1.0.0-SNAPSHOT.jar bonifico IT69X9999901600100000000001 IT60X0542811101000000123456 150.00 "Affitto"
 */
public final class BancaDemoApp {

    private final ContoRepository conti;
    private final MovimentoRepository movimenti;
    private final BonificoService bonifici;
    private final PrintStream out;

    public BancaDemoApp(ContoRepository conti, MovimentoRepository movimenti, BonificoService bonifici, PrintStream out) {
        this.conti = conti;
        this.movimenti = movimenti;
        this.bonifici = bonifici;
        this.out = out;
    }

    public static void main(String[] args) {
        ContoRepository conti = new InMemoryContoRepository();
        MovimentoRepository movimenti = new InMemoryMovimentoRepository();
        CaricatoreDatiCsv.carica(conti, movimenti);
        BonificoService bonifici = new BonificoService(conti, movimenti, new IbanValidator(),
                new CalcolatoreCommissioni(), Clock.systemDefaultZone());
        int codiceUscita = new BancaDemoApp(conti, movimenti, bonifici, System.out).esegui(args);
        if (codiceUscita != 0) {
            System.exit(codiceUscita);
        }
    }

    public int esegui(String[] args) {
        if (args == null || args.length == 0) {
            stampaAiuto();
            return 1;
        }
        String comando = args[0].toLowerCase(Locale.ROOT);
        List<String> parametri = Arrays.asList(args).subList(1, args.length);
        try {
            if ("conti".equals(comando)) {
                return elencaConti();
            }
            if ("movimenti".equals(comando) && parametri.size() == 1) {
                return elencaMovimenti(parametri.get(0));
            }
            if ("bonifico".equals(comando) && parametri.size() >= 3) {
                return eseguiBonifico(parametri);
            }
            stampaAiuto();
            return 1;
        } catch (BancaException e) {
            out.println("Errore [" + e.getCodice() + "]: " + e.getMessage());
            return 2;
        } catch (NumberFormatException e) {
            out.println("Errore: importo non numerico");
            return 2;
        }
    }

    private int elencaConti() {
        for (Conto conto : conti.tutti()) {
            out.println(conto.getIban() + "  " + conto.getTipo() + "  " + conto.getIntestatario()
                    + "  saldo " + formatta(conto.getSaldo()));
        }
        return 0;
    }

    private int elencaMovimenti(String iban) {
        List<Movimento> elenco = movimenti.perIban(iban);
        if (elenco.isEmpty()) {
            out.println("Nessun movimento per " + iban);
            return 0;
        }
        for (Movimento m : elenco) {
            out.println(m.getData() + "  " + m.getTipo() + "  " + formatta(m.getImporto()) + "  " + m.getDescrizione());
        }
        return 0;
    }

    private int eseguiBonifico(List<String> parametri) {
        boolean istantaneo = parametri.contains("--istantaneo");
        String causale = parametri.size() >= 4 && !"--istantaneo".equals(parametri.get(3)) ? parametri.get(3) : "";
        RichiestaBonifico richiesta = new RichiestaBonifico(parametri.get(0), parametri.get(1), null,
                new BigDecimal(parametri.get(2)), causale, istantaneo);
        EsitoBonifico esito = bonifici.esegui(richiesta);
        out.println("Bonifico eseguito (movimento " + esito.getIdMovimento() + ")"
                + (esito.isGiroconto() ? " - giroconto" : "")
                + ", commissione " + formatta(esito.getCommissione())
                + ", saldo residuo " + formatta(esito.getSaldoResiduo()));
        return 0;
    }

    private void stampaAiuto() {
        out.println("Uso: conti | movimenti <iban> | bonifico <iban-ordinante> <iban-beneficiario> <importo> [causale] [--istantaneo]");
    }

    private static String formatta(BigDecimal importo) {
        return String.format(Locale.ITALY, "%,.2f EUR", importo);
    }
}
