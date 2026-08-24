package com.wexa.careernetwork.dto;

import com.wexa.careernetwork.model.Course;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for the skill gap analysis feature.
 * Shows matching skills, missing skills, and recommended courses
 * for a given student + job combination.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillGapDto {
    private String studentId;
    private String studentName;
    private String jobId;
    private String jobTitle;
    private String companyName;
    private List<String> matchingSkills;
    private List<String> missingSkills;
    private List<CourseRecommendationDto> recommendedCourses;
    private int matchPercentage;
    private int totalRequiredSkills;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CourseRecommendationDto {
        private Course course;
        private String teachesSkill;
    }
}
