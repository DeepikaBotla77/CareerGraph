package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.model.Skill;
import com.wexa.careernetwork.repository.SkillRepository;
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
public class SkillController {

    private final SkillRepository skillRepository;

    @GetMapping("/skills")
    public String skillsPage(Model model) {
        try {
            List<Map<String, Object>> skillStats = skillRepository.findSkillStats();
            model.addAttribute("skillStats", skillStats);
            model.addAttribute("dbConnected", true);
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "skills";
    }
}
