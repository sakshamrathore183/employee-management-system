package com.saksham.ems.exception;

/**
 * Thrown when a requested record does not exist. Converted to HTTP 404 by GlobalExceptionHandler.
 * It extends RuntimeException (unchecked), so methods don't need "throws" clauses.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found with id: " + id);
    }
}
