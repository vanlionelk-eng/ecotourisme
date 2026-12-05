package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.dto.ParticipantForm;
import com.inptic.ecotourisme.dto.ReservationForm;
import com.inptic.ecotourisme.entity.Reservation;
import com.inptic.ecotourisme.entity.Role;
import com.inptic.ecotourisme.entity.Utilisateur;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.service.DepartService;
import com.inptic.ecotourisme.service.ReservationService;
import com.inptic.ecotourisme.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** F3 + F5 : réservations de groupe et paiement d'acompte. */
@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final DepartService departService;
    private final UtilisateurService utilisateurService;

    public ReservationController(ReservationService reservationService, DepartService departService,
                                 UtilisateurService utilisateurService) {
        this.reservationService = reservationService;
        this.departService = departService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public String liste(Authentication auth, Model model) {
        Utilisateur u = utilisateurService.parUsername(auth.getName());
        model.addAttribute("reservations", reservationService.lister(u));
        return "reservations/liste";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(@RequestParam Long departId, @RequestParam(defaultValue = "1") int n,
                           Authentication auth, Model model) {
        ReservationForm form = new ReservationForm();
        form.setDepartId(departId);
        int nb = Math.max(1, Math.min(n, 30));
        for (int i = 0; i < nb; i++) form.getParticipants().add(new ParticipantForm());
        model.addAttribute("form", form);
        preparer(model, departId, nb, auth);
        return "reservations/form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") ReservationForm form, BindingResult br,
                        Authentication auth, Model model, RedirectAttributes ra) {
        int nb = Math.max(1, form.getParticipants().size());
        if (br.hasErrors()) {
            preparer(model, form.getDepartId(), nb, auth);
            return "reservations/form";
        }
        try {
            Utilisateur u = utilisateurService.parUsername(auth.getName());
            Utilisateur client = u.getRole() == Role.CLIENT ? u : utilisateurService.parId(form.getClientId());
            Reservation r = reservationService.creer(client, form);
            ra.addFlashAttribute("succes", "Réservation créée. Payez l'acompte pour la confirmer.");
            return "redirect:/reservations/" + r.getId();
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            preparer(model, form.getDepartId(), nb, auth);
            return "reservations/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication auth, Model model) {
        Utilisateur u = utilisateurService.parUsername(auth.getName());
        model.addAttribute("r", reservationService.trouverPourUtilisateur(id, u));
        return "reservations/detail";
    }

    @PostMapping("/{id}/acompte")
    public String payerAcompte(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            Utilisateur u = utilisateurService.parUsername(auth.getName());
            reservationService.payerAcompte(id, u);
            ra.addFlashAttribute("succes", "Acompte enregistré : la réservation est confirmée.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/reservations/" + id;
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            Utilisateur u = utilisateurService.parUsername(auth.getName());
            reservationService.annuler(id, u);
            ra.addFlashAttribute("succes", "Réservation annulée.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/reservations/" + id;
    }

    private void preparer(Model model, Long departId, int n, Authentication auth) {
        Utilisateur u = utilisateurService.parUsername(auth.getName());
        model.addAttribute("depart", departService.trouver(departId));
        model.addAttribute("places", departService.placesRestantes(departService.trouver(departId)));
        model.addAttribute("n", n);
        if (u.getRole() != Role.CLIENT) {
            model.addAttribute("clients", utilisateurService.clients());
        }
    }
}
