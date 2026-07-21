package fr.eni.tp.filmotheque.bll;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import fr.eni.tp.filmotheque.bo.Avis;
import fr.eni.tp.filmotheque.bo.Film;
import fr.eni.tp.filmotheque.bo.Genre;
import fr.eni.tp.filmotheque.bo.Membre;
import fr.eni.tp.filmotheque.bo.Participant;
import fr.eni.tp.filmotheque.dal.AvisDAO;
import fr.eni.tp.filmotheque.dal.FilmDao;
import fr.eni.tp.filmotheque.dal.GenreDAO;
import fr.eni.tp.filmotheque.dal.MembreDAO;
import fr.eni.tp.filmotheque.dal.ParticipantDAO;

@Service
@Primary
public class FilmServiceImpl implements FilmService {
	
	private FilmDao filmDao;
	private GenreDAO genreDAO;
	private ParticipantDAO participantDAO;
	private AvisDAO avisDAO;
	private MembreDAO membreDAO;
		


	
	
	public FilmServiceImpl(
			FilmDao filmDao, GenreDAO genreDAO, ParticipantDAO participantDAO, AvisDAO avisDAO,
			MembreDAO membreDAO) {
		this.filmDao = filmDao;
		this.genreDAO = genreDAO;
		this.participantDAO = participantDAO;
		this.avisDAO = avisDAO;
		this.membreDAO = membreDAO;
	}

	//reconstruire les bo
	private void chargerGenreRealisateurFilm(Film film) {
		Participant realisateur = participantDAO.read(film.getRealisateur().getId());
		Genre genre = genreDAO.read(film.getGenre().getId());
		
		film.setRealisateur(realisateur);
		film.setGenre(genre);
	}
	
	private void chargerMembreAvis(Avis avis) {
		Membre membre = membreDAO.read(avis.getMembre().getId());
		avis.setMembre(membre);
	}

	@Override
	public List<Film> consulterFilms() {
		List<Film> films = filmDao.findAll();
		if (films != null) {
			films.forEach(film ->  chargerGenreRealisateurFilm(film));
		}
		
 		return films;
	}

	@Override
	public Film consulterFilmParId(long id) {
		Film film = filmDao.read(id);
		if(film != null) {
			chargerGenreRealisateurFilm(film);
			
			List<Participant> acteurs = participantDAO.findActeurs(id);
			if(acteurs != null) {
				film.setActeurs(acteurs);
			}
			
			List<Avis> avis = avisDAO.findByFilm(id);
			if (avis != null) {
				avis.forEach(a -> chargerMembreAvis(a));
				film.setAvis(avis);
			}
		}
		
		return film;
	}

	@Override
	public List<Genre> consulterGenres() {
		return genreDAO.findAll();
	}

	@Override
	public List<Participant> consulterParticipants() {
		return participantDAO.findAll();
	}

	@Override
	public Genre consulterGenreParId(long id) {
		return genreDAO.read(id);
	}

	@Override
	public Participant consulterParticipantParId(long id) {
		return participantDAO.read(id);
	}

	@Override
	public void creerFilm(Film film) {
		filmDao.create(film);
	}

	@Override
	public List<Avis> consulterAvis(long idFilm) {
		return avisDAO.findByFilm(idFilm);
	}

	@Override
	public void publierAvis(Avis avis, long idFilm) {
		avisDAO.create(avis, idFilm);
	}

	@Override
	public String consulterTitreFilm(long id) {
		return filmDao.findTitre(id);
	}

}
