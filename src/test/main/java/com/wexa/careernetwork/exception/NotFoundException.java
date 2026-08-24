package com.wexa.careernetwork.exception;

/**
 * Thrown when a requested entity (student, job, etc.) is not found in the graph.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String entityType, String id) {
        super(entityType + " not found with id: " + id);
    }
}
