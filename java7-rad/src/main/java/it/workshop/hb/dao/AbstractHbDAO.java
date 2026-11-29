package it.workshop.hb.dao;

import it.workshop.hb.common.Costanti;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Classe base dei DAO di Banca Demo Home Banking.
 * <p>
 * Ottiene le connessioni dal datasource JNDI (di default {@code jdbc/demotx}, transazionale)
 * ed esegue SQL scritto a mano. Le sottoclassi dichiarano lo SQL in costanti
 * {@code private static final String SQL_*} con SOLI parametri {@code ?}: i valori si passano
 * sempre come parametri, mai concatenati nella stringa SQL.
 * <p>
 * Il datasource viene cercato solo quando serve una connessione: creare un DAO non richiede JNDI.
 */
public abstract class AbstractHbDAO {

	private final String nomeDataSource;

	/**
	 * DAO sul datasource transazionale {@code jdbc/demotx}.
	 */
	protected AbstractHbDAO() {
		this(Costanti.JNDI_DATASOURCE_TX);
	}

	/**
	 * @param nomeDataSource nome JNDI del datasource (es. {@code jdbc/demo} per le letture massive)
	 */
	protected AbstractHbDAO(String nomeDataSource) {
		this.nomeDataSource = nomeDataSource;
	}

	/**
	 * Ottiene una connessione dal datasource JNDI.
	 *
	 * @return una connessione del pool, da chiudere con {@link JdbcRisorse#chiudi}
	 * @throws SQLException datasource non disponibile o connessione non ottenuta
	 */
	protected Connection apriConnessione() throws SQLException {
		InitialContext contesto = null;
		try {
			contesto = new InitialContext();
			DataSource dataSource = (DataSource) contesto.lookup(nomeDataSource);
			return dataSource.getConnection();
		} catch (NamingException e) {
			throw new SQLException("Datasource " + nomeDataSource + " non disponibile", e);
		} finally {
			if (contesto != null) {
				try {
					contesto.close();
				} catch (NamingException e) {
					// chiusura del contesto JNDI: nessuna azione possibile
				}
			}
		}
	}

	/**
	 * Esegue una query e converte ogni riga con il RowMapper.
	 *
	 * @param sql istruzione SELECT con parametri {@code ?}
	 * @param mapper conversione da riga a DTO
	 * @param parametri valori dei {@code ?}, nell'ordine
	 * @param <T> tipo del DTO
	 * @return le righe lette (lista vuota se nessuna)
	 * @throws SQLException errore di accesso al database
	 */
	protected <T> List<T> eseguiQuery(String sql, RowMapper<T> mapper, Object... parametri) throws SQLException {
		Connection connessione = null;
		PreparedStatement istruzione = null;
		ResultSet risultato = null;
		try {
			connessione = apriConnessione();
			istruzione = connessione.prepareStatement(sql);
			impostaParametri(istruzione, parametri);
			risultato = istruzione.executeQuery();
			List<T> righe = new ArrayList<T>();
			while (risultato.next()) {
				righe.add(mapper.mappaRiga(risultato));
			}
			return righe;
		} finally {
			JdbcRisorse.chiudi(risultato, istruzione, connessione);
		}
	}

	/**
	 * Esegue un'istruzione INSERT, UPDATE o DELETE.
	 *
	 * @param sql istruzione con parametri {@code ?}
	 * @param parametri valori dei {@code ?}, nell'ordine
	 * @return numero di righe modificate
	 * @throws SQLException errore di accesso al database
	 */
	protected int eseguiAggiornamento(String sql, Object... parametri) throws SQLException {
		Connection connessione = null;
		PreparedStatement istruzione = null;
		try {
			connessione = apriConnessione();
			istruzione = connessione.prepareStatement(sql);
			impostaParametri(istruzione, parametri);
			return istruzione.executeUpdate();
		} finally {
			JdbcRisorse.chiudi(null, istruzione, connessione);
		}
	}

	/**
	 * Esegue una SELECT COUNT(*) e restituisce il conteggio.
	 *
	 * @param sql istruzione SELECT COUNT(*) con parametri {@code ?}
	 * @param parametri valori dei {@code ?}, nell'ordine
	 * @return il valore della prima colonna della prima riga (0 se non ci sono righe)
	 * @throws SQLException errore di accesso al database
	 */
	protected int eseguiConteggio(String sql, Object... parametri) throws SQLException {
		Connection connessione = null;
		PreparedStatement istruzione = null;
		ResultSet risultato = null;
		try {
			connessione = apriConnessione();
			istruzione = connessione.prepareStatement(sql);
			impostaParametri(istruzione, parametri);
			risultato = istruzione.executeQuery();
			return risultato.next() ? risultato.getInt(1) : 0;
		} finally {
			JdbcRisorse.chiudi(risultato, istruzione, connessione);
		}
	}

	private static void impostaParametri(PreparedStatement istruzione, Object[] parametri) throws SQLException {
		if (parametri == null) {
			return;
		}
		for (int i = 0; i < parametri.length; i++) {
			int posizione = i + 1;
			Object valore = parametri[i];
			if (valore == null) {
				istruzione.setNull(posizione, Types.VARCHAR);
			} else if (valore instanceof java.sql.Date) {
				istruzione.setDate(posizione, (java.sql.Date) valore);
			} else if (valore instanceof Timestamp) {
				istruzione.setTimestamp(posizione, (Timestamp) valore);
			} else if (valore instanceof Date) {
				istruzione.setTimestamp(posizione, new Timestamp(((Date) valore).getTime()));
			} else if (valore instanceof BigDecimal) {
				istruzione.setBigDecimal(posizione, (BigDecimal) valore);
			} else {
				istruzione.setObject(posizione, valore);
			}
		}
	}
}
