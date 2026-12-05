package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.dto.DepartForm;
import com.inptic.ecotourisme.entity.Depart;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.service.CircuitService;
import com.inptic.ecotourisme.service.DepartService;
import com.inptic.ecotourisme.service.GuideService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/** F2 (calendrier des départs) et F6 (affectation des guides) : administrateur et agent. */
@Controller
@RequestMapping("/departs")
public class DepartController {

    private final DepartService departService;
    private final CircuitService circuitService;
    private final GuideService guideService;

    public DepartController(DepartService departService, CircuitService circuitService, GuideService guideService) {
        this.departService = departService;
        this.circuitService = circuitService;
        this.guideService = guideService;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) String mois, Model model) {
        YearMonth ym = null;
        if (mois != null && !mois.isBlank()) {
            try {
                ym = YearMonth.parse(mois);
            } catch (DateTimeParseException e) {
                model.addAttribute("erreur", "Mois invalide.");
            }
        }
        List<Depart> departs = departService.lister(ym);
        model.addAttribute("departs", departs);
        model.addAttribute("places", departService.placesRestantes(departs));
        model.addAttribute("mois", mois);
        return "departs/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new DepartForm());
        preparer(model);
        return "departs/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", departService.versForm(departService.trouver(id)));
        preparer(model);
        return "departs/form";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("form") DepartForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            preparer(model);
            return "departs/form";
        }
        try {
            departService.enregistrer(form);
            ra.addFlashAttribute("succes", "Départ enregistré.");
            return "redirect:/departs";
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            preparer(model);
            return "departs/form";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            departService.supprimer(id);
            ra.addFlashAttribute("succes", "Départ supprimé.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/departs";
    }

    private void preparer(Model model) {
        model.addAttribute("circuits", circuitService.lister());
        model.addAttribute("guides", guideService.lister());
    }
}
