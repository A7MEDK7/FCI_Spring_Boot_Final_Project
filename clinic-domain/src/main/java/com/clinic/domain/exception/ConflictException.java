package com.clinic.domain.exception;

/**
 * Thrown when a request breaks a business rule or would leave orphan rows.
 * The API layer turns it into a 409.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
