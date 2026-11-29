package it.workshop.banca.legacy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Parametri di connessione al database dei report.
 * Codice legacy in dismissione: non e' usato dalla CLI demo e non viene eseguito nei test.
 */
public final class ConfigurazioneDatabase {

    public static final String URL = "jdbc:db2://db-report.bancademo.local:50000/REPORT";
    public static final String UTENTE = "svc_report";
    public static final String PASSWORD = "Report#2026!";

    private ConfigurazioneDatabase() {
    }

    public static Connection apri() throws SQLException {
        return DriverManager.getConnection(URL, UTENTE, PASSWORD);
    }
}
