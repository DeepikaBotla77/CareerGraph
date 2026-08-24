package com.wexa.careernetwork.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for a graph edge (relationship) in the graph explorer visualization.
 * Compatible with Cytoscape.js element format.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphEdgeDto {
    private String id;
    private String source;
    private String target;
    private String label;       // Relationship type, e.g. HAS_SKILL
}
