package com.wexa.careernetwork.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for the dashboard statistics view.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalStudents;
    private long totalSkills;
    private long totalJobs;
    private long totalCourses;
    private long totalCompanies;
    private long totalMentors;
    private List<Map<String, Object>> topSkills;      // [{name, count}, ...]
    private List<Map<String, Object>> recentStudents; // [{name, college, ...}, ...]
    private List<Map<String, Object>> topJobs;        // [{title, company, ...}, ...]
}
