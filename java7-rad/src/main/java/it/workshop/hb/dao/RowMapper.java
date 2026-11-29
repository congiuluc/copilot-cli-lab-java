package it.workshop.hb.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Converte la riga corrente di un {@link ResultSet} in un DTO.
 *
 * @param <T> tipo del DTO
 */
public interface RowMapper<T> {

	/**
	 * @param risultato result set posizionato sulla riga da leggere
	 * @return il DTO valorizzato
	 * @throws SQLException errore di lettura delle colonne
	 */
	T mappaRiga(ResultSet risultato) throws SQLException;
}
