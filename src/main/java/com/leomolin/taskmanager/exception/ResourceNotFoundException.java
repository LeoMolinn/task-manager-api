package com.leomolin.taskmanager.exception;

/**
 * Thrown when a requested resource does not exist or is not visible to the current user.
 * Mapped to HTTP 404 by the global exception handler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException task(Long id) {
        return new ResourceNotFoundException("Task not found with id " + id);
    }
}
