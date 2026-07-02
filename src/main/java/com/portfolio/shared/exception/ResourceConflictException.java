package com.portfolio.shared.exception;

/**
 * Thrown when a resource already exists and the operation requires it to be unique.
 */
public class ResourceConflictException extends BusinessException {

    public ResourceConflictException(String resourceName) {
        super(com.portfolio.shared.response.ApiError.CONFLICT,
              resourceName + " already exists");
    }

    public ResourceConflictException(String resourceName, String field, Object value) {
        super(com.portfolio.shared.response.ApiError.CONFLICT,
              resourceName + " with " + field + " [" + value + "] already exists");
    }
}
