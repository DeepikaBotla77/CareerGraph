package com.wexa.careernetwork.service;

import com.wexa.careernetwork.dto.JobRecommendationDto;
import com.wexa.careernetwork.dto.SkillGapDto;
import com.wexa.careernetwork.exception.NotFoundException;
import com.wexa.careernetwork.model.Company;
import com.wexa.careernetwork.model.Course;
import com.wexa.careernetwork.model.Job;
import com.wexa.careernetwork.repository.CourseRepository;
import com.wexa.careernetwork.repository.JobRepository;
import com.wexa.careernetwork.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Business logic for job recommendations, skill gap analysis,
 * and career network discovery.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobRepository jobRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    /**
     * Returns all jobs with their companies.
     */
    public List<Map<String, Object>> getAllJobsWithCompany() {
        return jobRepository.findAllWithCompany();
    }

    /**
     * Returns a job with its company by ID.
     */
    public Map<String, Object> getJobWithCompanyById(String jobId) {
        validateId(jobId, "Job");
        return jobRepository.findByIdWithCompany(jobId)
                .orElseThrow(() -> new NotFoundException("Job", jobId));
    }

    /**
     * Returns job recommendations for a student (multi-hop graph traversal).
     */
    public List<JobRecommendationDto> getJobRecommendations(String studentId) {
        validateId(studentId, "Student");
        studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));

        List<Map<String, Object>> raw = jobRepository.findJobRecommendationsForStudent(studentId);
        return raw.stream().map(this::mapToJobRecommendationDto).toList();
    }

    /**
     * Returns skill gap analysis for a student targeting a specific job.
     */
    public SkillGapDto getSkillGap(String studentId, String jobId) {
        validateId(studentId, "Student");
        validateId(jobId, "Job");

        var student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));
        var jobData = jobRepository.findByIdWithCompany(jobId)
                .orElseThrow(() -> new NotFoundException("Job", jobId));

        Job job = (Job) jobData.get("job");
        Company company = (Company) jobData.get("company");

        Map<String, Object> gapData = courseRepository.findSkillGap(studentId, jobId);

        @SuppressWarnings("unchecked")
        List<String> matchingSkills = (List<String>) gapData.get("matchingSkills");
        @SuppressWarnings("unchecked")
        List<String> missingSkills = (List<String>) gapData.get("missingSkills");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rawCourses = (List<Map<String, Object>>) gapData.get("recommendedCourses");
        long totalRequired = (long) gapData.get("totalRequired");

        List<SkillGapDto.CourseRecommendationDto> recommendedCourses = rawCourses.stream()
                .map(rc -> SkillGapDto.CourseRecommendationDto.builder()
                        .course((Course) rc.get("course"))
                        .teachesSkill((String) rc.get("skillName"))
                        .build())
                .toList();

        int matchPct = totalRequired > 0
                ? (int) Math.round((matchingSkills.size() * 100.0) / totalRequired)
                : 0;

        return SkillGapDto.builder()
                .studentId(studentId)
                .studentName(student.getName())
                .jobId(jobId)
                .jobTitle(job.getTitle())
                .companyName(company.getName())
                .matchingSkills(matchingSkills)
                .missingSkills(missingSkills)
                .recommendedCourses(recommendedCourses)
                .matchPercentage(matchPct)
                .totalRequiredSkills((int) totalRequired)
                .build();
    }

    /**
     * Returns peer-based job discoveries (the "awkward in SQL" query).
     */
    public List<Map<String, Object>> getNetworkJobDiscovery(String studentId) {
        validateId(studentId, "Student");
        studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));
        return jobRepository.findNetworkJobDiscovery(studentId);
    }

    @SuppressWarnings("unchecked")
    private JobRecommendationDto mapToJobRecommendationDto(Map<String, Object> raw) {
        Job job = (Job) raw.get("job");
        Company company = (Company) raw.get("company");
        long matching = (long) raw.get("matchingSkills");
        long total = (long) raw.get("totalRequired");
        List<String> matchedNames = (List<String>) raw.get("matchedSkillNames");

        int matchPct = total > 0 ? (int) Math.round((matching * 100.0) / total) : 0;

        return JobRecommendationDto.builder()
                .job(job)
                .company(company)
                .matchingSkillCount(matching)
                .totalRequiredSkills((int) total)
                .matchingSkillNames(matchedNames)
                .matchPercentage(matchPct)
                .build();
    }

    private void validateId(String id, String entityType) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(entityType + " ID must not be blank.");
        }
    }
}
