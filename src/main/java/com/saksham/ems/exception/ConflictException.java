package com.saksham.ems.exception;

/**
 * Thrown when a request conflicts with existing data, for example a duplicate email
 * or deleting a department that still has employees. Converted to HTTP 409.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
