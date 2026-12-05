package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.dto.GuideForm;
import com.inptic.ecotourisme.exception.BusinessException;
import com.inptic.ecotourisme.service.GuideService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/guides")
public class AdminGuideController {

    private final GuideService guideService;

    public AdminGuideController(GuideService guideService) {
        this.guideService = guideService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("guides", guideService.lister());
        return "admin/guides";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new GuideForm());
        return "admin/guide-form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") GuideForm form, BindingResult br,
                        Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return "admin/guide-form";
        try {
            guideService.creer(form);
            ra.addFlashAttribute("succes", "Guide créé avec son compte de connexion.");
            return "redirect:/admin/guides";
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "admin/guide-form";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            guideService.supprimer(id);
            ra.addFlashAttribute("succes", "Guide supprimé.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/guides";
    }
}
