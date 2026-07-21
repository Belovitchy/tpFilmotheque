package fr.eni.tp.filmotheque.dal;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import fr.eni.tp.filmotheque.bo.Membre;

@Repository
public class MembreDAOImpl implements MembreDAO {
	
	private final NamedParameterJdbcTemplate jdbcTemplate;
	
	private final String FIND_BY_ID =
			"SELECT id, nom, prenom, email, admin FROM membre "
			+ "WHERE id = :id";
	
	private final String FIND_BY_EMAIL =
			"SELECT id, nom, prenom, email, admin FROM membre "
			+ "WHERE email = :email";

	public MembreDAOImpl(NamedParameterJdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public Membre read(long id) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("id", id);
		
		return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new MembreRowMapper());
	}

	@Override
	public Membre read(String email) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("email", email);
		return jdbcTemplate.queryForObject(FIND_BY_EMAIL, namedParameters, new MembreRowMapper());
	}
	
	class MembreRowMapper implements RowMapper<Membre>{

		@Override
		public Membre mapRow(ResultSet rs, int rowNum) throws SQLException {
			Membre membre = new Membre();
			
			membre.setId(rs.getLong("id"));
			//mapper custum a cause de pseudo pour email
			membre.setPseudo(rs.getString("email"));
			membre.setNom(rs.getString("nom"));
			membre.setPrenom(rs.getString("prenom"));
			membre.setAdmin(rs.getBoolean("admin"));
			
			return membre;
		}
		
	}

}
