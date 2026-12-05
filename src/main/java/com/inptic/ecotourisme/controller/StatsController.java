package com.inptic.ecotourisme.controller;

import com.inptic.ecotourisme.dto.StatParc;
import com.inptic.ecotourisme.service.StatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/** E2 : statistiques de fréquentation par parc. */
@Controller
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/admin/stats")
    public String stats(Model model) {
        List<StatParc> stats = statsService.parParc();
        long max = stats.stream().mapToLong(StatParc::getParticipants).max().orElse(1);
        model.addAttribute("stats", stats);
        model.addAttribute("max", Math.max(max, 1));
        model.addAttribute("totalParticipants", stats.stream().mapToLong(StatParc::getParticipants).sum());
        model.addAttribute("totalReservations", stats.stream().mapToLong(StatParc::getReservations).sum());
        return "admin/stats";
    }
}
