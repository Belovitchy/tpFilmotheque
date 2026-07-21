package fr.eni.tp.filmotheque.dal;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;

import org.springframework.stereotype.Repository;

import fr.eni.tp.filmotheque.bo.Participant;

@Repository
public class ParticipantDAOImpl implements ParticipantDAO {
	
	private final NamedParameterJdbcTemplate jdbcTemplate;
	
	private final String FIND_BY_ID =
			"SELECT id, nom, prenom FROM participant "
			+ "Where id = :id";
	
	private final String FIND_ALL =
			"SELECT id, nom, prenom FROM participant";
	
	private final String INSERT = 
			"INSERT INTO acteurs(id_film, id_participant) "
			+ "VALUES(:idFilm, :idParticipant)";

	public ParticipantDAOImpl(NamedParameterJdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public Participant read(long id) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("id", id);
		return jdbcTemplate.queryForObject(
				FIND_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Participant.class));
	}

	@Override
	public List<Participant> findAll() {
		return jdbcTemplate.query(FIND_ALL, new BeanPropertyRowMapper<>(Participant.class));
	}

	@Override
	public List<Participant> findActeurs(long idFilm) {
		
		//utiliser la procedure de la bdd
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate.getJdbcTemplate())
				.withProcedureName("FindActeurs")
				.returningResultSet("acteurs", new BeanPropertyRowMapper<>(Participant.class));
		
		//en entree de la procedure
		MapSqlParameterSource in = new MapSqlParameterSource();
		in.addValue("idFilm", idFilm);
		
		//en sortie
		Map<String, @Nullable Object> out = jdbcCall.execute(in);
		
		if(out.get("acteurs") != null) {
			List<Participant> acteurs = (List<Participant>) out.get("acteurs");
			return acteurs;
		}
		return null;
	}

	@Override
	public void createActeur(long idParticipant, long idFilm) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("idFilm", idFilm);
		namedParameters.addValue("idParticipant", idParticipant);
		jdbcTemplate.update(INSERT, namedParameters);
		
	
	}

}
