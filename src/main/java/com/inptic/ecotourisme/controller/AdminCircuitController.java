package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.dto.CircuitForm;
import com.inptic.ecotourisme.entity.Parc;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.service.CircuitService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** F1 + F4 : gestion des circuits et des tarifs (administrateur). */
@Controller
@RequestMapping("/admin/circuits")
public class AdminCircuitController {

    private final CircuitService circuitService;

    public AdminCircuitController(CircuitService circuitService) {
        this.circuitService = circuitService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("circuits", circuitService.lister());
        return "admin/circuits";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new CircuitForm());
        model.addAttribute("parcs", Parc.values());
        return "admin/circuit-form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", circuitService.versForm(circuitService.trouver(id)));
        model.addAttribute("parcs", Parc.values());
        return "admin/circuit-form";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("form") CircuitForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("parcs", Parc.values());
            return "admin/circuit-form";
        }
        try {
            circuitService.enregistrer(form);
            ra.addFlashAttribute("succes", "Circuit enregistré.");
            return "redirect:/admin/circuits";
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("parcs", Parc.values());
            return "admin/circuit-form";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            circuitService.supprimer(id);
            ra.addFlashAttribute("succes", "Circuit supprimé.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/circuits";
    }
}
