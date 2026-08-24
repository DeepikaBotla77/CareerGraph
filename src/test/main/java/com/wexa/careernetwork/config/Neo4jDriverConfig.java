package com.wexa.careernetwork.config;

import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * CognoDB / Neo4j Driver Configuration.
 *
 * Uses the official Neo4j Java Driver directly (NOT Spring Data Neo4j).
 * Credentials are injected from environment variables via application.properties.
 * Connection failures are logged clearly without leaking credentials.
 */
@Configuration
@Slf4j
public class Neo4jDriverConfig {

    @Value("${spring.neo4j.uri}")
    private String uri;

    @Value("${spring.neo4j.authentication.username}")
    private String username;

    @Value("${spring.neo4j.authentication.password}")
    private String password;

    @Bean
    public Driver neo4jDriver() {
        log.info("Initializing CognoDB connection to: {}", maskUri(uri));
        try {
            Config config = Config.builder()
                    .withMaxConnectionPoolSize(20)
                    .withConnectionAcquisitionTimeout(30, TimeUnit.SECONDS)
                    .withConnectionTimeout(30, TimeUnit.SECONDS)
                    .withMaxTransactionRetryTime(15, TimeUnit.SECONDS)
                    .withUserAgent("student-career-network/1.0.0")
                    .build();

            Driver driver = GraphDatabase.driver(uri, AuthTokens.basic(username, password), config);

            // Verify connectivity at startup
            driver.verifyConnectivity();
            log.info("✅ Successfully connected to CognoDB.");
            return driver;

        } catch (Exception e) {
            log.error("❌ Failed to connect to CognoDB: {}. Application will start but queries will fail gracefully.", e.getMessage());
            // Return a driver that will fail gracefully on each query (not crash the app at startup)
            // This allows the error page to show instead of preventing startup entirely
            return GraphDatabase.driver(uri, AuthTokens.basic(username, password));
        }
    }

    /**
     * Masks the host portion of the URI for safe logging.
     */
    private String maskUri(String uri) {
        if (uri == null) return "null";
        int atIdx = uri.indexOf('@');
        if (atIdx > 0) return uri.substring(0, atIdx) + "@****";
        // bolt+s://xxxx.databases.cognodb.cloud -> bolt+s://****
        int schemeEnd = uri.indexOf("://");
        if (schemeEnd > 0) return uri.substring(0, schemeEnd + 3) + "****";
        return "****";
    }
}
