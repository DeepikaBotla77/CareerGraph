package com.wexa.careernetwork.dto;

import com.wexa.careernetwork.model.Company;
import com.wexa.careernetwork.model.Job;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for job recommendation results.
 * Includes the job, its company, match count, and matched skill names.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobRecommendationDto {
    private Job job;
    private Company company;
    private long matchingSkillCount;
    private int totalRequiredSkills;
    private List<String> matchingSkillNames;
    private int matchPercentage;
}
