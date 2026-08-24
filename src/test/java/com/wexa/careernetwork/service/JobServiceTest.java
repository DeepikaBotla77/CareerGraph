package com.wexa.careernetwork.service;

import com.wexa.careernetwork.dto.JobRecommendationDto;
import com.wexa.careernetwork.dto.SkillGapDto;
import com.wexa.careernetwork.exception.NotFoundException;
import com.wexa.careernetwork.model.Company;
import com.wexa.careernetwork.model.Job;
import com.wexa.careernetwork.model.Student;
import com.wexa.careernetwork.repository.CourseRepository;
import com.wexa.careernetwork.repository.JobRepository;
import com.wexa.careernetwork.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for JobService.
 */
@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock private JobRepository jobRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private StudentRepository studentRepository;

    @InjectMocks private JobService jobService;

    private Student student;
    private Job job;
    private Company company;

    @BeforeEach
    void setUp() {
        student = Student.builder()
                .id("student-01").name("Deepika").email("d@example.com")
                .college("IIT").branch("CS").graduationYear(2025).location("Hyd")
                .build();

        job = Job.builder()
                .id("job-01").title("Java Backend Developer")
                .level("Mid").location("Bengaluru").salaryRange("INR 12L - 20L")
                .build();

        company = Company.builder()
                .id("company-01").name("Infosys").industry("IT").location("Bengaluru")
                .build();
    }

    @Test
    @DisplayName("getJobRecommendations returns mapped DTOs")
    void getJobRecommendations_returnsDtos() {
        when(studentRepository.findById("student-01")).thenReturn(Optional.of(student));
        when(jobRepository.findJobRecommendationsForStudent("student-01")).thenReturn(
                List.of(Map.of(
                        "job", job,
                        "company", company,
                        "matchingSkills", 3L,
                        "matchedSkillNames", List.of("Java", "SQL", "Git"),
                        "totalRequired", 4L
                ))
        );

        List<JobRecommendationDto> results = jobService.getJobRecommendations("student-01");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getJob().getTitle()).isEqualTo("Java Backend Developer");
        assertThat(results.get(0).getMatchingSkillCount()).isEqualTo(3L);
        assertThat(results.get(0).getMatchPercentage()).isEqualTo(75); // 3/4 = 75%
    }

    @Test
    @DisplayName("getJobRecommendations throws NotFoundException for unknown student")
    void getJobRecommendations_unknownStudent() {
        when(studentRepository.findById("bad")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobService.getJobRecommendations("bad"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("getSkillGap computes correct match percentage")
    void getSkillGap_matchPercentage() {
        when(studentRepository.findById("student-01")).thenReturn(Optional.of(student));
        when(jobRepository.findByIdWithCompany("job-01")).thenReturn(
                Optional.of(Map.of("job", job, "company", company))
        );
        when(courseRepository.findSkillGap("student-01", "job-01")).thenReturn(
                Map.of(
                        "matchingSkills", List.of("Java", "SQL"),
                        "missingSkills", List.of("Spring Boot", "Git"),
                        "recommendedCourses", new ArrayList<>(),
                        "totalRequired", 4L
                )
        );

        SkillGapDto result = jobService.getSkillGap("student-01", "job-01");

        assertThat(result.getMatchingSkills()).containsExactly("Java", "SQL");
        assertThat(result.getMissingSkills()).containsExactly("Spring Boot", "Git");
        assertThat(result.getMatchPercentage()).isEqualTo(50); // 2/4 = 50%
        assertThat(result.getStudentName()).isEqualTo("Deepika");
        assertThat(result.getJobTitle()).isEqualTo("Java Backend Developer");
    }

    @Test
    @DisplayName("getSkillGap throws IllegalArgumentException for blank IDs")
    void getSkillGap_blankIds() {
        assertThatThrownBy(() -> jobService.getSkillGap("", "job-01"))
                .isInstanceOf(java.lang.IllegalArgumentException.class);

        assertThatThrownBy(() -> jobService.getSkillGap("student-01", ""))
                .isInstanceOf(java.lang.IllegalArgumentException.class);
    }

    @Test
    @DisplayName("getSkillGap shows 100% when no skills are missing")
    void getSkillGap_perfectMatch() {
        when(studentRepository.findById("student-01")).thenReturn(Optional.of(student));
        when(jobRepository.findByIdWithCompany("job-01")).thenReturn(
                Optional.of(Map.of("job", job, "company", company))
        );
        when(courseRepository.findSkillGap("student-01", "job-01")).thenReturn(
                Map.of(
                        "matchingSkills", List.of("Java", "SQL", "Git", "Spring Boot"),
                        "missingSkills", List.of(),
                        "recommendedCourses", new ArrayList<>(),
                        "totalRequired", 4L
                )
        );

        SkillGapDto result = jobService.getSkillGap("student-01", "job-01");

        assertThat(result.getMatchPercentage()).isEqualTo(100);
        assertThat(result.getMissingSkills()).isEmpty();
    }
}
