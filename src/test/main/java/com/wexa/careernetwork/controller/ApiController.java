package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.dto.JobRecommendationDto;
import com.wexa.careernetwork.dto.SkillGapDto;
import com.wexa.careernetwork.model.Course;
import com.wexa.careernetwork.model.Mentor;
import com.wexa.careernetwork.model.Skill;
import com.wexa.careernetwork.model.Student;
import com.wexa.careernetwork.service.JobService;
import com.wexa.careernetwork.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API Controller — all /api/* endpoints.
 * Returns JSON for use by frontend JS or external clients.
 * Uses proper HTTP status codes and validates all inputs.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final StudentService studentService;
    private final JobService jobService;
    private final com.wexa.careernetwork.repository.SkillRepository skillRepository;

    // =========================================================================
    // Student Endpoints
    // =========================================================================

    /** GET /api/students — Returns all students */
    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents(
            @RequestParam(required = false) String search) {
        List<Student> students = studentService.searchStudents(search);
        return ResponseEntity.ok(students);
    }

    @lombok.Data
    public static class CreateStudentRequest {
        private String name;
        private String email;
        private String college;
        private String branch;
        private Integer graduationYear;
        private String location;
        private List<String> skillIds;
    }

    /** POST /api/students — Manually creates a student node with skills in CognoDB */
    @PostMapping("/students")
    public ResponseEntity<?> createStudent(@RequestBody CreateStudentRequest req) {
        try {
            Student student = Student.builder()
                    .name(req.getName())
                    .email(req.getEmail())
                    .college(req.getCollege())
                    .branch(req.getBranch())
                    .graduationYear(req.getGraduationYear())
                    .location(req.getLocation())
                    .build();
            Student created = studentService.createStudent(student, req.getSkillIds());
            return ResponseEntity.status(201).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create student: " + e.getMessage()));
        }
    }

    /** GET /api/skills — Returns all available skills for multi-select picker */
    @GetMapping("/skills")
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillRepository.findAll());
    }

    /** GET /api/students/{id} — Returns a student by ID */
    @GetMapping("/students/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable String id) {
        Student student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    /** GET /api/students/{id}/skills — Returns skills for a student */
    @GetMapping("/students/{id}/skills")
    public ResponseEntity<List<Skill>> getStudentSkills(@PathVariable String id) {
        List<Skill> skills = studentService.getStudentSkills(id);
        return ResponseEntity.ok(skills);
    }

    /** GET /api/students/{id}/courses — Returns courses a student is enrolled in */
    @GetMapping("/students/{id}/courses")
    public ResponseEntity<List<Course>> getStudentCourses(@PathVariable String id) {
        List<Course> courses = studentService.getStudentCourses(id);
        return ResponseEntity.ok(courses);
    }

    /** GET /api/students/{id}/mentors — Returns mentors of a student */
    @GetMapping("/students/{id}/mentors")
    public ResponseEntity<List<Mentor>> getStudentMentors(@PathVariable String id) {
        List<Mentor> mentors = studentService.getStudentMentors(id);
        return ResponseEntity.ok(mentors);
    }

    /**
     * GET /api/students/{id}/jobs — Returns job recommendations for a student.
     * Uses the 3-hop graph traversal: Student → Skill ← Job ← Company
     */
    @GetMapping("/students/{id}/jobs")
    public ResponseEntity<List<JobRecommendationDto>> getJobRecommendations(@PathVariable String id) {
        List<JobRecommendationDto> recommendations = jobService.getJobRecommendations(id);
        return ResponseEntity.ok(recommendations);
    }

    /**
     * GET /api/students/{id}/skill-gap/{jobId} — Returns skill gap analysis.
     * Shows matching skills, missing skills, and course recommendations.
     */
    @GetMapping("/students/{id}/skill-gap/{jobId}")
    public ResponseEntity<SkillGapDto> getSkillGap(@PathVariable String id,
                                                    @PathVariable String jobId) {
        SkillGapDto skillGap = jobService.getSkillGap(id, jobId);
        return ResponseEntity.ok(skillGap);
    }

    /**
     * GET /api/students/{id}/network-jobs — Returns peer-network job discoveries.
     * The "awkward in SQL" multi-hop query.
     */
    @GetMapping("/students/{id}/network-jobs")
    public ResponseEntity<List<Map<String, Object>>> getNetworkJobDiscovery(@PathVariable String id) {
        List<Map<String, Object>> discoveries = jobService.getNetworkJobDiscovery(id);
        return ResponseEntity.ok(discoveries);
    }

    // =========================================================================
    // Job Endpoints
    // =========================================================================

    /** GET /api/jobs — Returns all jobs with companies */
    @GetMapping("/jobs")
    public ResponseEntity<List<Map<String, Object>>> getAllJobs() {
        List<Map<String, Object>> jobs = jobService.getAllJobsWithCompany();
        return ResponseEntity.ok(jobs);
    }

    /** GET /api/jobs/{id} — Returns a job with its company by ID */
    @GetMapping("/jobs/{id}")
    public ResponseEntity<Map<String, Object>> getJob(@PathVariable String id) {
        Map<String, Object> job = jobService.getJobWithCompanyById(id);
        return ResponseEntity.ok(job);
    }

    // =========================================================================
    // Health / Info
    // =========================================================================

    /** GET /api/health — Returns application health status */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "application", "Student Career Network",
                "version", "1.0.0"
        ));
    }
}
