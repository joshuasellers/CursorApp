package com.cursorapp.exception;

import java.util.List;
import java.util.Map;

/**
 * Exception thrown when validation fails.
 * Can contain multiple validation errors.
 */
public class ValidationException extends RuntimeException {
    
    private final Map<String, List<String>> validationErrors;
    
    public ValidationException(String message) {
        super(message);
        this.validationErrors = null;
    }
    
    public ValidationException(String message, Map<String, List<String>> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }
    
    public Map<String, List<String>> getValidationErrors() {
        return validationErrors;
    }
    
    public boolean hasValidationErrors() {
        return validationErrors != null && !validationErrors.isEmpty();
    }
}

