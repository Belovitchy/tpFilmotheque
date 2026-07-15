package fr.eni.tp.filmotheque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


import fr.eni.tp.filmotheque.bll.FilmService;
import fr.eni.tp.filmotheque.bo.Avis;

@Controller
@RequestMapping("/avis")
public class AvisController {
	
	private FilmService filmService;
	
	
	public AvisController(FilmService filmService) {
		this.filmService = filmService;
	}

	//afficher creer un avis
	@GetMapping("/creer")
	public String creerAvis(@RequestParam("idFilm") long idFilm, Model model) {
		Avis avis = new Avis();
		String titreFilm = filmService.consulterTitreFilm(idFilm);
		model.addAttribute("titreFilm", titreFilm);
		model.addAttribute("idFilm", idFilm);
		model.addAttribute("avis", avis);
		return "view-avis-form";
	}
	
	@PostMapping("/creer")
	public String posterAvis(
			@RequestParam(name ="idFilm", required = true)String idFilm,
			@ModelAttribute("avis")Avis avis) {
		return "redirect:/films";
	}

}
