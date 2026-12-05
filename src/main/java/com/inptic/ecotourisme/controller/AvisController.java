package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.dto.AvisForm;
import com.inptic.ecotourisme.entity.Reservation;
import com.inptic.ecotourisme.entity.Utilisateur;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.service.AvisService;
import com.inptic.ecotourisme.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** F7 : avis des clients après le circuit. */
@Controller
@RequestMapping("/avis")
public class AvisController {

    private final AvisService avisService;
    private final UtilisateurService utilisateurService;

    public AvisController(AvisService avisService, UtilisateurService utilisateurService) {
        this.avisService = avisService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/nouveau")
    public String nouveau(@RequestParam Long reservationId, Authentication auth,
                          Model model, RedirectAttributes ra) {
        try {
            Utilisateur u = utilisateurService.parUsername(auth.getName());
            Reservation r = avisService.reservationPourAvis(u, reservationId);
            AvisForm form = new AvisForm();
            form.setReservationId(reservationId);
            model.addAttribute("form", form);
            model.addAttribute("r", r);
            return "avis/form";
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/reservations";
        }
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("form") AvisForm form, BindingResult br,
                              Authentication auth, Model model, RedirectAttributes ra) {
        Utilisateur u = utilisateurService.parUsername(auth.getName());
        try {
            if (br.hasErrors()) {
                model.addAttribute("r", avisService.reservationPourAvis(u, form.getReservationId()));
                return "avis/form";
            }
            avisService.ajouter(u, form);
            ra.addFlashAttribute("succes", "Merci pour votre avis !");
            return "redirect:/reservations/" + form.getReservationId();
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/reservations";
        }
    }
}
