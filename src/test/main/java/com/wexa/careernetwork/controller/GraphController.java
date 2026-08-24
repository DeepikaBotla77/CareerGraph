package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.dto.GraphDataDto;
import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.exception.NotFoundException;
import com.wexa.careernetwork.service.GraphService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for the Graph Explorer page (MVC) and REST data endpoint.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class GraphController {

    private final GraphService graphService;

    @GetMapping({"/career-network", "/graph"})
    public String graphExplorer(Model model) {
        try {
            List<Map<String, String>> students = graphService.getAllStudentNamesAndIds();
            model.addAttribute("students", students);
            model.addAttribute("dbConnected", true);
        } catch (DatabaseException e) {
            model.addAttribute("dbConnected", false);
            model.addAttribute("dbError", "Cannot connect to the database.");
        }
        return "career-network";
    }

    /**
     * REST endpoint — returns JSON graph data for Cytoscape.js rendering.
     */
    @GetMapping("/api/graph/students/{studentId}")
    @ResponseBody
    public ResponseEntity<?> getStudentGraph(@PathVariable String studentId) {
        try {
            GraphDataDto graphData = graphService.getStudentSubgraph(studentId);
            return ResponseEntity.ok(graphData);
        } catch (NotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (DatabaseException e) {
            return ResponseEntity.status(503).body(Map.of(
                    "error", "Database unavailable",
                    "message", "Cannot load graph data at this time."
            ));
        }
    }
}
