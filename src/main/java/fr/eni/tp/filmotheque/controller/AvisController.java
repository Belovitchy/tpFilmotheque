package fr.eni.tp.filmotheque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import fr.eni.tp.filmotheque.bll.FilmService;
import fr.eni.tp.filmotheque.bo.Avis;
import fr.eni.tp.filmotheque.bo.Membre;

@Controller
@RequestMapping("/avis")
public class AvisController {
	
	private FilmService filmService;
	
	
	public AvisController(FilmService filmService) {
		this.filmService = filmService;
	}

	//afficher creer un avis
	@GetMapping("/creer")
	public String creerAvis(@RequestParam("idFilm") long idFilm,
			Model model,
			@SessionAttribute("membreSession")Membre membreAvis) {
		if (membreAvis != null && membreAvis.getId() > 0) {
			Avis avis = new Avis();
			String titreFilm = filmService.consulterTitreFilm(idFilm);
			model.addAttribute("membreSession", membreAvis);
			model.addAttribute("titreFilm", titreFilm);
			model.addAttribute("idFilm", idFilm);
			model.addAttribute("avis", avis);
			return "view-avis-form";
		}
		return "redirect:/films";
	}
	
	@PostMapping("/creer")
	public String posterAvis(
			@RequestParam(name ="idFilm", required = true) long idFilm,
			@ModelAttribute("avis")Avis avis,
			@SessionAttribute("membreSession")Membre membreAvis) {
		if (membreAvis != null && membreAvis.getId() > 0) {
			avis.setMembre(membreAvis);
			filmService.publierAvis(avis, idFilm);
			System.out.println("nouvel avis : " + avis);
		}
		return "redirect:/films";
	}

}
