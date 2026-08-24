package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.exception.DatabaseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the public-facing landing page at /.
 * The dashboard is now at /dashboard.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class LandingController {

    @GetMapping("/")
    public String landing(Model model) {
        model.addAttribute("pageTitle", "CareerGraph — Student Career Network");
        return "landing";
    }
}
