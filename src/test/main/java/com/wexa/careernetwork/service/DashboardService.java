package com.wexa.careernetwork.service;

import com.wexa.careernetwork.dto.DashboardStatsDto;
import com.wexa.careernetwork.repository.CourseRepository;
import com.wexa.careernetwork.repository.GraphRepository;
import com.wexa.careernetwork.repository.JobRepository;
import com.wexa.careernetwork.repository.SkillRepository;
import com.wexa.careernetwork.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service for dashboard statistics and summary data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final CourseRepository courseRepository;
    private final GraphRepository graphRepository;

    /**
     * Aggregates all dashboard statistics in one call.
     */
    public DashboardStatsDto getDashboardStats() {
        long students = studentRepository.count();
        long jobs = jobRepository.count();
        long skills = skillRepository.count();
        long courses = courseRepository.count();
        long companies = graphRepository.countCompanies();
        long mentors = courseRepository.countMentors();

        List<Map<String, Object>> topSkills = skillRepository.findTopSkills(8);
        List<Map<String, Object>> recentStudents = studentRepository.findAll()
                .stream()
                .limit(6)
                .map(s -> Map.<String, Object>of(
                        "id", s.getId(),
                        "name", s.getName(),
                        "college", s.getCollege(),
                        "branch", s.getBranch(),
                        "graduationYear", s.getGraduationYear()
                ))
                .toList();

        return DashboardStatsDto.builder()
                .totalStudents(students)
                .totalJobs(jobs)
                .totalSkills(skills)
                .totalCourses(courses)
                .totalCompanies(companies)
                .totalMentors(mentors)
                .topSkills(topSkills)
                .recentStudents(recentStudents)
                .build();
    }
}
