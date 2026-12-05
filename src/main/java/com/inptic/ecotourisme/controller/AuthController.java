package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.dto.InscriptionForm;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UtilisateurService utilisateurService;

    public AuthController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/inscription")
    public String inscription(Model model) {
        model.addAttribute("form", new InscriptionForm());
        return "inscription";
    }

    @PostMapping("/inscription")
    public String inscrire(@Valid @ModelAttribute("form") InscriptionForm form, BindingResult br,
                           Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return "inscription";
        try {
            utilisateurService.inscrire(form);
            ra.addFlashAttribute("succes", "Compte créé. Vous pouvez vous connecter.");
            return "redirect:/login";
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "inscription";
        }
    }
}
