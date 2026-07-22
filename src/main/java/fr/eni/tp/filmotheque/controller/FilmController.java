package fr.eni.tp.filmotheque.controller;


import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import fr.eni.tp.filmotheque.bll.FilmService;
import fr.eni.tp.filmotheque.bo.Film;
import fr.eni.tp.filmotheque.bo.Genre;
import fr.eni.tp.filmotheque.bo.Membre;
import fr.eni.tp.filmotheque.bo.Participant;

import fr.eni.tp.filmotheque.exceptions.BusinessException;
import jakarta.validation.Valid;


@Controller
@RequestMapping("/films")
//mise en session de la liste de genres
@SessionAttributes({"genresSession", "membreSession", "participantsSession"})
public class FilmController {
	
	private FilmService filmService;

	public FilmController(FilmService filmService) {
		this.filmService = filmService;
	}
	
	//charger la liste de genres en session
	@ModelAttribute("genresSession")
	public List<Genre> chargerGenresSession(){
		System.out.println("Chargement en session de tout les genres");
		System.out.println(filmService.consulterGenres());
		return filmService.consulterGenres();
	}
	
	//charger liste participants en session
	@ModelAttribute("participantsSession")
	public List<Participant> chargerParticipantsSession(){
		System.out.println("Chargement en session de tout les participants");
		System.out.println(filmService.consulterParticipants());
		return filmService.consulterParticipants();
	}
	
	@GetMapping("/creer")
	public String afficherCreerFilm(Model model,			
			@ModelAttribute("membreSession")Membre membre) {
		if(membre.isAdmin() && membre != null && membre.getId()>0) {
			model.addAttribute("film", new Film());			
			return "view-film-creer";
		}else {
			return "redirect:/films";
		}		
	}
	
	@PostMapping("/creer")
	public String creerFilm(
			@Valid
			@ModelAttribute("film")Film film,
			BindingResult bindingResult,
			@ModelAttribute("membreSession")Membre membre) {
		if (membre != null && membre.getId() >= 1) {
			if (bindingResult.hasErrors()) {
				// Il y a des erreurs sur le formulaire
				return "view-film-form";
			} else {
				try {
					filmService.creerFilm(film);
					return "redirect:/films";
				}catch (BusinessException e) {					
					e.getClefsExternalisations().forEach(key ->{
						ObjectError error = new ObjectError("globalError", key);
						bindingResult.addError(error);
					});
					return "view-film-form";
				}
			}
		} else {
			System.out.println("Aucun membre en session");
			return "redirect:/films";
		}		
	}
	
	@GetMapping
	public String afficherFilms(Model model) {
		List<Film> listFilms = filmService.consulterFilms();
		model.addAttribute("films", listFilms);
		return "view-films"; // condition membreSession
	}
	
	@GetMapping("/detail")
	public String afficherUnFilm(
			@RequestParam(name="id",
						required = false,
						defaultValue = "1")Long idFilm, Model model) {		
		Film film =filmService.consulterFilmParId(idFilm);
		model.addAttribute(film);
		return "view-film-detail";
	}
	
}
