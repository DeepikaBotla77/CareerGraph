package com.wexa.careernetwork.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Job node in the graph.
 * Graph label: Job
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Job {
    private String id;
    private String title;
    private String level;       // Junior, Mid, Senior
    private String location;
    private String salaryRange; // e.g., "₹8L - ₹15L"
}
