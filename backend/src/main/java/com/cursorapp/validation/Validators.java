package com.cursorapp.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.List;

/**
 * Utility class for custom validation annotations and validators.
 */
public class Validators {
    
    /**
     * Custom annotation to validate file extensions.
     */
    @Target({ElementType.FIELD, ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Constraint(validatedBy = FileExtensionValidator.class)
    @Documented
    public @interface ValidFileExtension {
        String message() default "Invalid file extension";
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
        String[] allowedExtensions() default {};
    }
    
    /**
     * Validator for file extensions.
     */
    public static class FileExtensionValidator implements ConstraintValidator<ValidFileExtension, String> {
        private List<String> allowedExtensions;
        
        @Override
        public void initialize(ValidFileExtension constraintAnnotation) {
            allowedExtensions = Arrays.asList(constraintAnnotation.allowedExtensions());
        }
        
        @Override
        public boolean isValid(String fileName, ConstraintValidatorContext context) {
            if (fileName == null || fileName.isEmpty()) {
                return true; // Let @NotNull handle null/empty
            }
            
            if (allowedExtensions.isEmpty()) {
                return true; // No restrictions
            }
            
            String extension = getFileExtension(fileName);
            return allowedExtensions.contains(extension.toLowerCase());
        }
        
        private String getFileExtension(String fileName) {
            int lastDot = fileName.lastIndexOf('.');
            return lastDot > 0 ? fileName.substring(lastDot + 1) : "";
        }
    }
    
    /**
     * Custom annotation to validate file size.
     */
    @Target({ElementType.FIELD, ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Constraint(validatedBy = FileSizeValidator.class)
    @Documented
    public @interface ValidFileSize {
        String message() default "File size exceeds maximum allowed size";
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
        long maxSize() default 10 * 1024 * 1024; // 10MB default
    }
    
    /**
     * Validator for file size.
     */
    public static class FileSizeValidator implements ConstraintValidator<ValidFileSize, Long> {
        private long maxSize;
        
        @Override
        public void initialize(ValidFileSize constraintAnnotation) {
            maxSize = constraintAnnotation.maxSize();
        }
        
        @Override
        public boolean isValid(Long fileSize, ConstraintValidatorContext context) {
            if (fileSize == null) {
                return true; // Let @NotNull handle null
            }
            return fileSize <= maxSize;
        }
    }
}

