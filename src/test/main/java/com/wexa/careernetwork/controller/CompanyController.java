package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CompanyController {

    private final JobRepository jobRepository;

    @GetMapping("/companies")
    public String companiesPage(Model model) {
        try {
            List<Map<String, Object>> companies = jobRepository.findAllCompaniesWithJobCount();
            model.addAttribute("companies", companies);
            model.addAttribute("dbConnected", true);
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "companies";
    }
}
