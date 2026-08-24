package com.wexa.careernetwork.exception;

/**
 * Thrown when a database/CognoDB operation fails.
 * Wraps low-level Neo4j driver exceptions into a domain-level exception
 * so that credentials and stack traces are never exposed to the frontend.
 */
public class DatabaseException extends RuntimeException {
    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
