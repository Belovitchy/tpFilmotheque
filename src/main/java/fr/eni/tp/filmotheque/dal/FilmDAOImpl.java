package fr.eni.tp.filmotheque.dal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;


import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.eni.tp.filmotheque.bo.Film;
import fr.eni.tp.filmotheque.bo.Genre;
import fr.eni.tp.filmotheque.bo.Participant;


@Repository
public class FilmDAOImpl implements FilmDao {
	
	private final NamedParameterJdbcTemplate jdbcTemplate;
	
	private final String INSERT =
			"INSERT INTO film (titre, annee, duree, synopsis, id_realisateur, id_genre) "
			+ "VALUES (:titre, :annee, :duree, :synopsis, :idRealisateur, :idGenre)";
	private final String FIND_BY_ID =
			"SELECT id, titre, annee, duree, synopsis, id_realisateur, id_genre FROM film "
			+ "WHERE id= :id";
	private final String FIND_ALL =
			"SELECT id, titre, annee, duree, synopsis, id_realisateur, id_genre FROM film";
	private final String FIND_TITLE =
			"SELECT titre From film Where id = :id";
	private final String FIND_UNIQUE_TITRE =
			"SELECT count(titre) FROM FILM WHERE  titre like :titre";
	
	public FilmDAOImpl(NamedParameterJdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public void create(Film film) {
		//pour pouvoir recuperer l'idFilm ceer pas la bdd
		KeyHolder keyHolder = new GeneratedKeyHolder();
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("titre", film.getTitre());
		namedParameters.addValue("annee", film.getAnnee());
		namedParameters.addValue("duree", film.getDuree());
		namedParameters.addValue("synopsis", film.getSynopsis());
		namedParameters.addValue("idRealisateur", film.getRealisateur().getId());
		namedParameters.addValue("idGenre", film.getGenre().getId());
		
		jdbcTemplate.update(INSERT, namedParameters, keyHolder);
		
		if(keyHolder != null && keyHolder.getKey() != null ) {
			film.setId(keyHolder.getKey().longValue());
		}
		
	}

	@Override
	public Film read(long id) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("id", id);
		return jdbcTemplate.queryForObject(
				FIND_BY_ID, namedParameters, new FilmRowMapper());
	}

	@Override
	public List<Film> findAll() {
		return jdbcTemplate.query(FIND_ALL, new FilmRowMapper());
	}

	@Override
	public String findTitre(long id) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("id", id);
		return jdbcTemplate.queryForObject(FIND_TITLE, namedParameters, String.class);
	}
	
	@Override
	public boolean findTitre(String titre) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("titre", titre);
		int count = jdbcTemplate.queryForObject(
				FIND_UNIQUE_TITRE, namedParameters, Integer.class);
		return count >=1;
	}
	
	class FilmRowMapper implements RowMapper<Film>{
		
		//transformer une ligne en un objet
		@Override
		public Film mapRow(ResultSet rs, int rowNum) throws SQLException {
			Film film = new Film();
			
			film.setId(rs.getLong("id"));
			film.setTitre(rs.getString("titre"));
			film.setAnnee(rs.getInt("annee"));
			film.setDuree(rs.getInt("duree"));
			film.setSynopsis(rs.getString("synopsis"));
			
			Participant realisateur = new Participant();
			realisateur.setId(rs.getLong("id_realisateur"));
			film.setRealisateur(realisateur);
			
			Genre genre = new Genre();
			genre.setId(rs.getLong("id_genre"));
			film.setGenre(genre);
			return film;
		}
		
	}

	

}
