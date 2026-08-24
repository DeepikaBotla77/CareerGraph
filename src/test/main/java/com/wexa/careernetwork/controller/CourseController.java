package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.model.Course;
import com.wexa.careernetwork.repository.CourseRepository;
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
public class CourseController {

    private final CourseRepository courseRepository;

    @GetMapping("/courses")
    public String coursesPage(Model model) {
        try {
            List<Map<String, Object>> coursesWithSkills = courseRepository.findAllWithSkills();
            model.addAttribute("courses", coursesWithSkills);
            model.addAttribute("dbConnected", true);
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "courses";
    }
}
