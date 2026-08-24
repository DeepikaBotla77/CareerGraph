package com.wexa.careernetwork.service;

import com.wexa.careernetwork.dto.GraphDataDto;
import com.wexa.careernetwork.dto.GraphEdgeDto;
import com.wexa.careernetwork.dto.GraphNodeDto;
import com.wexa.careernetwork.exception.NotFoundException;
import com.wexa.careernetwork.repository.GraphRepository;
import com.wexa.careernetwork.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service for the Graph Explorer feature.
 * Assembles subgraph data for Cytoscape.js visualization.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GraphService {

    private final GraphRepository graphRepository;
    private final StudentRepository studentRepository;

    /**
     * Returns all student IDs and names for the graph explorer dropdown.
     */
    public List<Map<String, String>> getAllStudentNamesAndIds() {
        return graphRepository.findAllStudentNamesAndIds();
    }

    /**
     * Returns the graph subgraph centered on a student.
     * The result is formatted for Cytoscape.js rendering.
     */
    @SuppressWarnings("unchecked")
    public GraphDataDto getStudentSubgraph(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID must not be blank.");
        }

        var student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));

        Map<String, Object> subgraph = graphRepository.getStudentSubgraph(studentId);
        List<GraphNodeDto> nodes = (List<GraphNodeDto>) subgraph.get("nodes");
        List<GraphEdgeDto> edges = (List<GraphEdgeDto>) subgraph.get("edges");

        return GraphDataDto.builder()
                .nodes(nodes)
                .edges(edges)
                .centerStudentName(student.getName())
                .build();
    }
}
