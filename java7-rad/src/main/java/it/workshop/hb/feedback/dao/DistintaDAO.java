package it.workshop.hb.feedback.dao;

import it.workshop.hb.dao.AbstractHbDAO;
import it.workshop.hb.exception.DAONotFoundException;
import it.workshop.hb.feedback.dto.DistintaDTO;

import java.sql.SQLException;
import java.util.List;

/**
 * Lettura delle distinte di pagamento (tabella DISTINTA, gestita dalla piattaforma dispositiva).
 */
public class DistintaDAO extends AbstractHbDAO {

	private static final String SQL_LEGGI_DISTINTA =
			"SELECT COD_CONTRATTO, NUM_DISTINTA, TIPO_DISTINTA, TOTALE_IMPORTO, DIVISA "
			+ "  FROM DISTINTA "
			+ " WHERE COD_CONTRATTO = ? "
			+ "   AND NUM_DISTINTA = ?";

	/**
	 * Legge una distinta.
	 *
	 * @param codContratto contratto a cui appartiene la distinta
	 * @param numDistinta numero della distinta
	 * @return la distinta trovata
	 * @throws DAONotFoundException la distinta non esiste
	 * @throws SQLException errore di accesso al database
	 */
	public DistintaDTO leggiDistinta(String codContratto, Long numDistinta) throws SQLException, DAONotFoundException {
		List<DistintaDTO> distinte = eseguiQuery(SQL_LEGGI_DISTINTA, new DistintaRowMapper(), codContratto, numDistinta);
		if (distinte.isEmpty()) {
			throw new DAONotFoundException("Distinta " + numDistinta + " del contratto " + codContratto + " non trovata");
		}
		return distinte.get(0);
	}
}
