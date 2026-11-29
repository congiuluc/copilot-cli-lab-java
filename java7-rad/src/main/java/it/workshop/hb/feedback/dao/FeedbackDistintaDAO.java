package it.workshop.hb.feedback.dao;

import it.workshop.hb.dao.AbstractHbDAO;
import it.workshop.hb.feedback.dto.FeedbackDistintaDTO;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Accesso alla tabella HB_FEEDBACK_OPERAZIONE.
 */
public class FeedbackDistintaDAO extends AbstractHbDAO {

	private static final String SQL_INSERISCI =
			"INSERT INTO HB_FEEDBACK_OPERAZIONE "
			+ "       (COD_CONTRATTO, NUM_DISTINTA, FEEDBACK, NOTE, TIPO_DISTINTA, TOTALE_IMPORTO, DATA_INSERIMENTO, "
			+ "        DIVISA, TIPO_LOGIN, TAGS, COD_UTENTE, COD_SERVIZIO, TIPO_DISPOSIZIONE, USER_AGENT) "
			+ "VALUES (?, ?, ?, ?, ?, ?, ?, "
			+ "        ?, ?, ?, ?, ?, ?, ?)";

	private static final String SQL_CONTA_FEEDBACK_UTENTE =
			"SELECT COUNT(*) "
			+ "  FROM HB_FEEDBACK_OPERAZIONE "
			+ " WHERE DATA_INSERIMENTO >= ? "
			+ "   AND COD_UTENTE = '";

	/**
	 * Inserisce un feedback.
	 *
	 * @param feedback riga da inserire
	 * @throws SQLException errore di accesso al database (es. feedback gia' presente per la distinta)
	 */
	public void inserisci(FeedbackDistintaDTO feedback) throws SQLException {
		eseguiAggiornamento(SQL_INSERISCI,
				feedback.getCodContratto(),
				feedback.getNumDistinta(),
				feedback.getFeedback(),
				feedback.getNote(),
				feedback.getTipoDistinta(),
				feedback.getTotaleImporto(),
				feedback.getDataInserimento(),
				feedback.getDivisa(),
				feedback.getTipoLogin(),
				feedback.getTags(),
				feedback.getCodUtente(),
				feedback.getCodServizio(),
				feedback.getTipoDisposizione(),
				feedback.getUserAgent());
	}

	/**
	 * Conta i feedback inseriti da un utente a partire da una data.
	 *
	 * @param codUtente codice dell'utente
	 * @param dal data e ora di inizio del conteggio (inclusa)
	 * @return numero di feedback dell'utente dal giorno indicato
	 * @throws SQLException errore di accesso al database
	 */
	public int contaFeedbackUtente(String codUtente, Date dal) throws SQLException {
		String sql = SQL_CONTA_FEEDBACK_UTENTE + codUtente + "'";
		return eseguiConteggio(sql, new Timestamp(dal.getTime()));
	}
}
