package com.wexa.careernetwork;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Basic context load test.
 * Uses test properties to avoid connecting to a real CognoDB instance during CI.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.neo4j.uri=bolt://localhost:7687",
        "spring.neo4j.authentication.username=test",
        "spring.neo4j.authentication.password=test"
})
class StudentCareerNetworkApplicationTests {

    @Test
    void contextLoads() {
        // If Spring context loads successfully, basic wiring is correct.
        // Note: database connectivity is not tested here because CognoDB
        // credentials are not available in the test environment.
        // The Neo4jDriverConfig handles connection failure gracefully.
    }
}
