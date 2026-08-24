package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.dto.DashboardStatsDto;
import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * MVC controller for the dashboard page.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping({"/dashboard"})
    public String dashboard(Model model) {
        try {
            DashboardStatsDto stats = dashboardService.getDashboardStats();
            model.addAttribute("stats", stats);
            model.addAttribute("dbConnected", true);
        } catch (DatabaseException e) {
            log.warn("Database unavailable for dashboard: {}", e.getMessage());
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to CognoDB. Please check your configuration.");
        }
        return "dashboard";
    }
}
