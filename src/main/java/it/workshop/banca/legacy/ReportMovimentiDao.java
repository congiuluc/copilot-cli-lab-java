package it.workshop.banca.legacy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Ricerca testuale dei movimenti sul database dei report (codice legacy).
 */
public class ReportMovimentiDao {

    private static final Logger LOG = Logger.getLogger(ReportMovimentiDao.class.getName());

    public List<String> cercaMovimenti(Connection connessione, String iban, String testo) throws SQLException {
        String sql = "SELECT DATA_MOV, IMPORTO, DESCRIZIONE FROM MOVIMENTI WHERE IBAN = '" + iban
                + "' AND DESCRIZIONE LIKE '%" + testo + "%' ORDER BY DATA_MOV";
        LOG.info("Ricerca movimenti per IBAN " + iban + " con query: " + sql);
        List<String> risultati = new ArrayList<String>();
        try (Statement statement = connessione.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                risultati.add(rs.getDate("DATA_MOV") + ";" + rs.getBigDecimal("IMPORTO") + ";"
                        + rs.getString("DESCRIZIONE"));
            }
        }
        return risultati;
    }
}
