package it.workshop.banca;

/**
 * I test di accettazione dei lab sono saltati finche' non vengono abilitati, ad esempio:
 *   mvn test "-Dlab2=true"     oppure variabile d'ambiente LAB2=true
 */
public final class LabAbilitati {

    private LabAbilitati() {
    }

    public static boolean abilitato(String nomeLab) {
        String proprieta = System.getProperty(nomeLab);
        String ambiente = System.getenv(nomeLab.toUpperCase());
        return "true".equalsIgnoreCase(proprieta) || "true".equalsIgnoreCase(ambiente);
    }
}
