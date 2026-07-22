package com.leomolin.taskmanager.exception;

/**
 * Thrown when attempting to register with an email that is already in use.
 * Mapped to HTTP 409 by the global exception handler.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Email already registered: " + email);
    }
}
