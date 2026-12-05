package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.entity.Avis;
import com.inptic.ecotourisme.entity.Circuit;
import com.inptic.ecotourisme.entity.Depart;
import com.inptic.ecotourisme.service.AvisService;
import com.inptic.ecotourisme.service.CircuitService;
import com.inptic.ecotourisme.service.DepartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/** E1 : pages publiques de présentation des circuits. */
@Controller
public class HomeController {

    private final CircuitService circuitService;
    private final DepartService departService;
    private final AvisService avisService;

    public HomeController(CircuitService circuitService, DepartService departService, AvisService avisService) {
        this.circuitService = circuitService;
        this.departService = departService;
        this.avisService = avisService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Depart> departs = departService.prochains();
        model.addAttribute("circuits", circuitService.lister());
        model.addAttribute("departs", departs);
        model.addAttribute("places", departService.placesRestantes(departs));
        return "index";
    }

    @GetMapping("/circuits/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Circuit c = circuitService.trouver(id);
        List<Depart> departs = departService.prochainsDuCircuit(id);
        List<Avis> avis = avisService.listerParCircuit(id);
        model.addAttribute("circuit", c);
        model.addAttribute("departs", departs);
        model.addAttribute("places", departService.placesRestantes(departs));
        model.addAttribute("avis", avis);
        model.addAttribute("moyenne", avisService.moyenne(avis));
        return "circuit-detail";
    }
}
