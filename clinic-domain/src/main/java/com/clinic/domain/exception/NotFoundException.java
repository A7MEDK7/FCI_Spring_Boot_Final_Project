package com.clinic.domain.exception;

/**
 * Thrown when a requested row does not exist. The API layer turns it into a 404.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
