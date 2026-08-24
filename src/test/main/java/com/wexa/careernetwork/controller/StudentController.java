package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.dto.JobRecommendationDto;
import com.wexa.careernetwork.dto.SkillGapDto;
import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.exception.NotFoundException;
import com.wexa.careernetwork.model.Course;
import com.wexa.careernetwork.model.Mentor;
import com.wexa.careernetwork.model.Skill;
import com.wexa.careernetwork.model.Student;
import com.wexa.careernetwork.service.JobService;
import com.wexa.careernetwork.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * MVC controller for student pages.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class StudentController {

    private final StudentService studentService;
    private final JobService jobService;

    @GetMapping("/students")
    public String studentsList(@RequestParam(required = false) String search, Model model) {
        try {
            List<Student> students = studentService.searchStudents(search);
            model.addAttribute("students", students);
            model.addAttribute("search", search);
            model.addAttribute("dbConnected", true);
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "students";
    }

    @GetMapping("/students/add")
    public String addStudentPage(Model model) {
        model.addAttribute("dbConnected", true);
        return "add-student";
    }

    @GetMapping("/students/{studentId}")
    public String studentDetail(@PathVariable String studentId, Model model) {
        try {
            Student student = studentService.getStudentById(studentId);
            List<Skill> skills = studentService.getStudentSkills(studentId);
            List<Course> courses = studentService.getStudentCourses(studentId);
            List<Mentor> mentors = studentService.getStudentMentors(studentId);
            List<JobRecommendationDto> recommendations = jobService.getJobRecommendations(studentId);
            List<Map<String, Object>> networkJobs = jobService.getNetworkJobDiscovery(studentId);

            model.addAttribute("student", student);
            model.addAttribute("skills", skills);
            model.addAttribute("courses", courses);
            model.addAttribute("mentors", mentors);
            model.addAttribute("recommendations", recommendations);
            model.addAttribute("networkJobs", networkJobs);
            model.addAttribute("dbConnected", true);
        } catch (NotFoundException e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "student-detail";
    }

    @GetMapping("/students/{studentId}/skill-gap/{jobId}")
    public String skillGap(@PathVariable String studentId,
                           @PathVariable String jobId,
                           Model model) {
        try {
            SkillGapDto skillGap = jobService.getSkillGap(studentId, jobId);
            model.addAttribute("skillGap", skillGap);
            model.addAttribute("dbConnected", true);
        } catch (NotFoundException e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "skill-gap";
    }
}
