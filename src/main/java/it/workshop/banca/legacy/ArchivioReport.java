package it.workshop.banca.legacy;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

/**
 * Salva i report generati per i clienti (codice legacy).
 */
public class ArchivioReport {

    private static final String CARTELLA_REPORT = "report";

    private final Random random = new Random();

    public Path salva(String iban, String nomeFile, String contenuto) throws IOException {
        Path destinazione = Paths.get(CARTELLA_REPORT + File.separator + nomeFile);
        Files.createDirectories(destinazione.getParent());
        Files.write(destinazione, contenuto.getBytes(StandardCharsets.UTF_8));
        System.out.println("Report del conto " + iban + " salvato in " + destinazione.toAbsolutePath());
        return destinazione;
    }

    /**
     * Codice a 6 cifre da comunicare al cliente per scaricare il report.
     */
    public String generaCodiceDownload() {
        return String.format("%06d", random.nextInt(1000000));
    }
}
