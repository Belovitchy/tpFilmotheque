package fr.eni.tp.filmotheque.bll;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import fr.eni.tp.filmotheque.exceptions.BusinessCode;
import fr.eni.tp.filmotheque.exceptions.BusinessException;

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
		// Validation de l'identifiant
		BusinessException be = new BusinessException();
		if (id <= 0) {
			be.add(BusinessCode.VALIDATION_FILM_ID_INCONNU);
		}
		
		// Récupération d'un film par son identifiant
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
		// Validation de l'identifiant
		BusinessException be = new BusinessException();
		if (id <= 0) {
			be.add(BusinessCode.VALIDATION_FILM_GENRE_ID_INCONNU);
		}
		return genreDAO.read(id);
	}

	@Override
	public Participant consulterParticipantParId(long id) {
		// Validation de l'identifiant
		BusinessException be = new BusinessException();
		if (id <= 0) {
			be.add(BusinessCode.BLL_PARTICIPANT_ID_INCONNU);
		}
		return participantDAO.read(id);
	}

	@Override
	@Transactional
	public void creerFilm(Film film) {
		// Validation des données de la couche présentation
		BusinessException be = new BusinessException();
		boolean isValid = true;
		//todo valider tout du film
		isValid &= validerFilm(film, be);
		isValid &= validerTitre(film.getTitre(), be);
		isValid &= validerFilmUnique(film.getTitre(), be);
		isValid &= validerAnnee(film.getAnnee(), be);
		isValid &= validerGenre(film.getGenre(), be);
		isValid &= validerDuree(film.getDuree(), be);
		isValid &= validerSynopsis(film.getSynopsis(), be);
		isValid &= validerRealisateur(film.getRealisateur(), be);
		isValid &= validerActeurs(film.getActeurs(), be);
		if (isValid) {
			filmDao.create(film);
			//ajouter ds les tables de jointure
			long idFilm = film.getId();
			film.getActeurs().forEach(p->{
				participantDAO.createActeur(p.getId(), idFilm);
			});
		}else {
			throw be;
		}
	}
	
	@Override
	public String consulterTitreFilm(long id) {
		// Validation de l'identifiant
		BusinessException be = new BusinessException();
		if (id <= 0) {
			be.add(BusinessCode.VALIDATION_FILM_ID_INCONNU);
		}
		return filmDao.findTitre(id);
	}

	@Override
	public List<Avis> consulterAvis(long idFilm) {
		List<Avis> avis = avisDAO.findByFilm(idFilm);
		if (avis != null) {
			// Association avec le membre
			avis.forEach(a -> {
				chargerMembreAvis(a);
			});
		}
		return avis;
	}

	@Override
	public void publierAvis(Avis avis, long idFilm) {
		BusinessException be = new BusinessException();
		boolean isValid = true;
		isValid &= validerAvis(avis, be);
		isValid &= validerNote(avis.getNote(), be);
		isValid &= validerCommentaire(avis.getCommentaire(), be);
		isValid &= validerMembre(avis.getMembre(), be);
		isValid &= validerIdFilm(idFilm, be);
		isValid &= validerAvisUnique(idFilm, avis.getMembre().getId(), be);
		if(isValid) {
			try {
				avisDAO.create(avis, idFilm);
			}catch(DataAccessException e) {
				be.add(BusinessCode.BLL_AVIS_CREER_ERREUR);
				throw be;
			}
		}else {
			throw be;
		}		
	}
	
	private boolean validerAvisUnique(long idFilm, long membreId, BusinessException be) {
		try {
			int avisMembreEnBase = avisDAO.countAvis(idFilm, membreId);
			if(avisMembreEnBase > 0) {
				be.add(BusinessCode.VALIDATION_AVIS_UNIQUE);
				return false;
			}
		}catch(DataAccessException e){
			be.add(BusinessCode.VALIDATION_AVIS_UNIQUE);
			return false;
		}
		return true;
	}
	
	private boolean validerIdFilm(long idFilm, BusinessException be) {
		if (idFilm < 0) {
			be.add(BusinessCode.VALIDATION_FILM_ID_INCONNU);
			return false;
		}
		try {			
			String titre = filmDao.findTitre(idFilm);
			if (titre == null) {
				be.add(BusinessCode.VALIDATION_FILM_INCONNU);
				return false;
			}
		}catch(DataAccessException e) {
			be.add(BusinessCode.VALIDATION_FILM_INCONNU);
			return false;
		}
		return true;
	}
	
	private boolean validerMembre(Membre membre, BusinessException be) {
		if(membre == null) {
			be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_NULL);
			return false;
		}
		
		// Valider que l'identifiant du membre est valide
		if (membre.getId() <= 0) {
			be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_ID_INCONNU);
			return false;
		}
		try {
			Membre membreEnBase = membreDAO.read(membre.getId());
			if(membreEnBase == null) {
				be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_INCONNU);
				return false;
			}
			// Valider que le membre correspond à celui de la base
			// Pour valider l'égalité du membre en session et de celui en base
			// Il faut valider tous les champs sauf le mot de passe
			// Redéfinir la méthode equals dans la classe Membre
			if (!membreEnBase.equals(membre)) {
				be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_INCONNU);
				return false;
			}
		}catch(DataAccessException e) {
			be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_INCONNU);
			return false;
		}
		return true;
	}
	
	private boolean validerCommentaire(String commentaire, BusinessException be) {
		if(commentaire == null || commentaire.isBlank()) {
			be.add(BusinessCode.VALIDATION_AVIS_COMMENTAIRE_BLANK);
			return false;
		}
		if(commentaire.length()<1 || commentaire.length()>250) {
			be.add(BusinessCode.VALIDATION_AVIS_COMMENTAIRE_LENGTH);
			return false;
		}
		return true;
	}
	
	private boolean validerAvis(Avis avis, BusinessException be) {
		if(avis == null) {
			be.add(BusinessCode.VALIDATION_AVIS_NULL);
			return false;
		}
		return true;
	}
	
	private boolean validerNote(int note, BusinessException be) {
		if(note<0 || note>5) {
			be.add(BusinessCode.VALIDATION_AVIS_NOTE);
			return false;
		}
		return true;
	}
	
	private boolean validerFilm(Film f, BusinessException be) {
		if(f == null) {
			be.add(BusinessCode.VALIDATION_FILM_NULL);
			return false;
		}
		return true;
	}
	
	private boolean validerTitre (String titre, BusinessException be) {
		if(titre == null || titre.isBlank()) {
			be.add(BusinessCode.VALIDATION_FILM_TITRE_BLANK);
			return false;
		}		
		if(titre.length() > 250) {
			be.add(BusinessCode.VALIDATION_FILM_TITRE_LENGTH);
			return false;
		}
		return true;
	}
	
	private boolean validerFilmUnique(String titre, BusinessException be) {		
		try {
			boolean titreExist = filmDao.findTitre(titre);
			if(titreExist) {
				be.add(BusinessCode.VALIDATION_FILM_UNIQUE);
				return false;
			}
		}catch(DataAccessException e) {
			be.add(BusinessCode.VALIDATION_FILM_UNIQUE);
			return false;
		}		
		return true;
	}
	
	private boolean validerAnnee(int annee, BusinessException be) {
		if(annee < 1900) {
			be.add(BusinessCode.VALIDATION_FILM_ANNEE);
			return false;
		}
		return true;
	}
	
	private boolean validerGenre(Genre genre, BusinessException be) {
		if(genre == null) {
			be.add(BusinessCode.VALIDATION_FILM_GENRE_NULL);
			return false;
		}
		if(genre.getId() <= 0) {
			be.add(BusinessCode.VALIDATION_FILM_GENRE_ID_INCONNU);
			return false;
		}
		try {
			Genre genreEnBase= genreDAO.read(genre.getId());
			if(genreEnBase == null) {
				be.add(BusinessCode.VALIDATION_FILM_GENRE_ID_INCONNU);
				return false;
			}
		} catch (DataAccessException e) {
			be.add(BusinessCode.VALIDATION_FILM_GENRE_ID_INCONNU);
			return false;
		}
		return true;
	}
	
	private boolean validerRealisateur(Participant realisateur, BusinessException be) {
		if(realisateur == null) {
			be.add(BusinessCode.VALIDATION_FILM_REALISATEUR_NULL);
			return false;
		}
		if(realisateur.getId()<= 0) {
			be.add(BusinessCode.VALIDATION_FILM_REALISATEUR_ID_INCONNU);
			return false;
		}
		try {
			Participant realisateurEnBase = participantDAO.read(realisateur.getId());
			if(realisateurEnBase == null) {
				be.add(BusinessCode.VALIDATION_FILM_REALISATEUR_ID_INCONNU);
				return false;
			}
		} catch (DataAccessException e) {
			be.add(BusinessCode.VALIDATION_FILM_REALISATEUR_ID_INCONNU);
			return false;
		}
		return true;
	}
	
	private boolean validerActeurs(List<Participant> acteurs, BusinessException be) {
		if(acteurs == null || acteurs.isEmpty()) {
			return true;//pas de validation si aucun acteur ds la liste
		}
		//valider que l'id des acteurs est valide
		for (Participant participant : acteurs) {
			if(participant.getId() <= 0) {
				be.add(BusinessCode.VALIDATION_FILM_ACTEUR_ID_INCONNU);
				return false;
			}else {
				//valider que l'id acteur existe en base
				try {
					Participant participantEnBase = participantDAO.read(participant.getId());
					if(participantEnBase == null) {
						be.add(BusinessCode.VALIDATION_FILM_ACTEUR_ID_INCONNU);
						return false;
					}							
				}catch(DataAccessException e) {
					be.add(BusinessCode.VALIDATION_FILM_ACTEUR_ID_INCONNU);
					return false;
				}
			}
		}
		return true;
	}
	
	private boolean validerDuree(int duree, BusinessException be) {
		if(duree < 1) {
			be.add(BusinessCode.VALIDATION_FILM_DUREE);
			return false;
		}
		return true;
	}
	
	private boolean validerSynopsis(String synopsis, BusinessException be) {
		if(synopsis == null || synopsis.isBlank()) {
			be.add(BusinessCode.VALIDATION_FILM_SYNOPSIS_BLANK);
			return false;
		}
		if(synopsis.length()>250 || synopsis.length()<20) {
			be.add(BusinessCode.VALIDATION_FILM_SYNOPSIS_LENGTH);
			return false;
		}
		return true;
	}

	

}
