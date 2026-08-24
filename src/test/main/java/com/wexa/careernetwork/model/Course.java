package com.wexa.careernetwork.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Course node in the graph.
 * Graph label: Course
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    private String id;
    private String name;
    private String provider;
    private String level;      // Beginner, Intermediate, Advanced
    private String duration;   // e.g., "8 hours", "12 weeks"
}
