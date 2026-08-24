package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.exception.NotFoundException;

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
 * MVC controller for job listing and job detail pages.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class JobController {

    private final JobService jobService;
    private final StudentService studentService;

    @GetMapping("/jobs")
    public String jobsList(Model model) {
        try {
            List<Map<String, Object>> jobs = jobService.getAllJobsWithCompany();
            model.addAttribute("jobs", jobs);
            model.addAttribute("dbConnected", true);
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "jobs";
    }

    @GetMapping("/jobs/{jobId}")
    public String jobDetail(@PathVariable String jobId, Model model) {
        try {
            Map<String, Object> jobData = jobService.getJobWithCompanyById(jobId);
            model.addAttribute("job", jobData.get("job"));
            model.addAttribute("company", jobData.get("company"));
            model.addAttribute("students", studentService.getAllStudents());
            model.addAttribute("dbConnected", true);
        } catch (NotFoundException e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "job-detail";
    }
}
