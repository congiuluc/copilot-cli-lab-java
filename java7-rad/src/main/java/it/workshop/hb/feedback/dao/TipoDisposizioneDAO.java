package it.workshop.hb.feedback.dao;

import it.workshop.hb.dao.AbstractHbDAO;
import it.workshop.hb.dao.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Lettura dei tipi di disposizione abilitati al feedback (tabella HB_FEEDBACK_TIPO_OPERAZIONE).
 * <p>
 * La lista cambia raramente: il BO la legge attraverso la cache "TipiDisposizione".
 */
public class TipoDisposizioneDAO extends AbstractHbDAO {

	private static final String FLAG_ABILITATO = "S";

	private static final String SQL_LEGGI_TIPI_ABILITATI =
			"SELECT TIPO_DISPOSIZIONE "
			+ "  FROM HB_FEEDBACK_TIPO_OPERAZIONE "
			+ " WHERE ABILITATO = ? "
			+ " ORDER BY TIPO_DISPOSIZIONE";

	private static final RowMapper<String> MAPPER_TIPO = new RowMapper<String>() {
		@Override
		public String mappaRiga(ResultSet risultato) throws SQLException {
			return risultato.getString("TIPO_DISPOSIZIONE");
		}
	};

	/**
	 * @return i codici dei tipi di disposizione abilitati (es. BONIFICI, GIROCONTO)
	 * @throws SQLException errore di accesso al database
	 */
	public List<String> leggiTipiAbilitati() throws SQLException {
		return eseguiQuery(SQL_LEGGI_TIPI_ABILITATI, MAPPER_TIPO, FLAG_ABILITATO);
	}
}
