package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.entity.Depart;
import com.inptic.ecotourisme.entity.Utilisateur;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.service.DepartService;
import com.inptic.ecotourisme.service.UtilisateurService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/** F6 : le guide consulte son planning. */
@Controller
public class GuidePlanningController {

    private final DepartService departService;
    private final UtilisateurService utilisateurService;

    public GuidePlanningController(DepartService departService, UtilisateurService utilisateurService) {
        this.departService = departService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/guide/planning")
    public String planning(Authentication auth, Model model) {
        Utilisateur u = utilisateurService.parUsername(auth.getName());
        if (u.getGuide() == null) {
            throw new BusinessException("Aucun profil de guide n'est associé à ce compte.");
        }
        List<Depart> departs = departService.duGuide(u.getGuide().getId());
        model.addAttribute("guide", u.getGuide());
        model.addAttribute("departs", departs);
        model.addAttribute("inscrits", departService.inscrits(departs));
        return "guide/planning";
    }
}
