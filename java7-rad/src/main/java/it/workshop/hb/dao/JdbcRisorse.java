package it.workshop.hb.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

/**
 * Chiusura silenziosa delle risorse JDBC, da chiamare nel blocco finally.
 */
public final class JdbcRisorse {

	private static final Logger logJdbc = LogManager.getLogger(JdbcRisorse.class);

	private JdbcRisorse() {
	}

	/**
	 * Chiude, nell'ordine, result set, statement e connessione. I parametri possono essere null;
	 * gli errori di chiusura finiscono nel log e non vengono rilanciati.
	 *
	 * @param risultato result set da chiudere
	 * @param istruzione statement da chiudere
	 * @param connessione connessione da restituire al pool
	 */
	public static void chiudi(ResultSet risultato, Statement istruzione, Connection connessione) {
		if (risultato != null) {
			try {
				risultato.close();
			} catch (SQLException e) {
				logJdbc.warn("Chiusura del ResultSet non riuscita", e);
			}
		}
		if (istruzione != null) {
			try {
				istruzione.close();
			} catch (SQLException e) {
				logJdbc.warn("Chiusura dello Statement non riuscita", e);
			}
		}
		if (connessione != null) {
			try {
				connessione.close();
			} catch (SQLException e) {
				logJdbc.warn("Chiusura della Connection non riuscita", e);
			}
		}
	}
}
