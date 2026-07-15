package fr.eni.tp.filmotheque.controller.contexte;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;

import fr.eni.tp.filmotheque.bll.contexte.ContexteService;
import fr.eni.tp.filmotheque.bo.Membre;

@Controller
@RequestMapping("/contexte")
//Injection de la liste des attributs en session : utilisateurSession
@SessionAttributes({ "membreSession" })
public class ContexteController {
	
	private final ContexteService contexteService;
	
	
	
	public ContexteController(ContexteService contexteService) {
		this.contexteService = contexteService;
	}



	@ModelAttribute("membreSession")
	public Membre charger() {
		System.out.println("charger un membre en session");
		return new Membre();
	}
	
	@GetMapping("/session")
	public String connection(
			@RequestParam(name="email",
				required = false,
				defaultValue="jtrillard@campus-eni.fr")String email,
			@ModelAttribute("membreSession")Membre mEnSession) {
		final Membre aCharger = contexteService.charger(email);
		if(aCharger != null) {
			mEnSession.setId(aCharger.getId());
			mEnSession.setNom(aCharger.getNom());
			mEnSession.setPrenom(aCharger.getPrenom());
			mEnSession.setPseudo(aCharger.getPseudo());
			mEnSession.setAdmin(aCharger.isAdmin());
		}else {
			mEnSession.setId(0);
			mEnSession.setNom(null);
			mEnSession.setPrenom(null);
			mEnSession.setPseudo(null);
			mEnSession.setAdmin(false);
		}
		System.out.println(mEnSession);		
		return "redirect:/films";
	}
	
	@GetMapping("/cloture")
	public String finSession(SessionStatus status) {
		status.setComplete();
		return "redirect:/films";
	}
	
	@GetMapping
	public String choixContexte() {
		return "contexte/view-contexte";
	}
	
}
