package it.workshop.hb.feedback.dao;

import it.workshop.hb.dao.RowMapper;
import it.workshop.hb.feedback.dto.DistintaDTO;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Converte una riga della tabella DISTINTA in {@link DistintaDTO}.
 */
public class DistintaRowMapper implements RowMapper<DistintaDTO> {

	@Override
	public DistintaDTO mappaRiga(ResultSet risultato) throws SQLException {
		DistintaDTO distinta = new DistintaDTO();
		distinta.setCodContratto(risultato.getString("COD_CONTRATTO"));
		distinta.setNumDistinta(Long.valueOf(risultato.getLong("NUM_DISTINTA")));
		distinta.setTipoDistinta(risultato.getString("TIPO_DISTINTA"));
		distinta.setTotaleImporto(risultato.getBigDecimal("TOTALE_IMPORTO"));
		distinta.setDivisa(risultato.getString("DIVISA"));
		return distinta;
	}
}
