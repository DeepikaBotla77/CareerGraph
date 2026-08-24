package com.wexa.careernetwork.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for a graph node in the graph explorer visualization.
 * Compatible with Cytoscape.js element format.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphNodeDto {
    private String id;
    private String label;
    private String type;        // Student, Skill, Job, Course, Company, Mentor
    private Map<String, Object> properties;
}
