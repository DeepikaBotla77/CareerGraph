package com.wexa.careernetwork.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for the graph explorer response containing
 * nodes and edges for Cytoscape.js rendering.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphDataDto {
    private List<GraphNodeDto> nodes;
    private List<GraphEdgeDto> edges;
    private String centerStudentName;
}
