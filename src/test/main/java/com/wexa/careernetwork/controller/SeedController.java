package com.wexa.careernetwork.controller;

import com.wexa.careernetwork.exception.DatabaseException;
import com.wexa.careernetwork.service.SeedDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST endpoint to trigger seed data loading.
 * POST /api/admin/seed  — loads schema constraints and seed data into CognoDB.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class SeedController {

    private final SeedDataService seedDataService;

    @PostMapping("/seed")
    public ResponseEntity<Map<String, String>> seed() {
        try {
            log.info("Seed data requested via API.");
            seedDataService.seedAll();
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Database seeded successfully with sample data."
            ));
        } catch (DatabaseException e) {
            log.error("Seed failed: {}", e.getMessage());
            return ResponseEntity.status(503).body(Map.of(
                    "status", "error",
                    "message", "Failed to seed database: " + e.getMessage()
            ));
        }
    }
}
