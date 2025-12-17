package com.example.helpdesk.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;


@Getter
public enum ErrorCode {
    // 404 Not Found
    ENTITY_NOT_FOUND("ENTITY_NOT_FOUND", "Entity not found", HttpStatus.NOT_FOUND),
    
    // 400 Bad Request - Validation
    VALIDATION_ERROR("VALIDATION_ERROR", "Validation error", HttpStatus.BAD_REQUEST),
    INVALID_INPUT("INVALID_INPUT", "Invalid input data", HttpStatus.BAD_REQUEST),
    MISSING_REQUIRED_FIELD("MISSING_REQUIRED_FIELD", "Required field is missing", HttpStatus.BAD_REQUEST),
    INVALID_FORMAT("INVALID_FORMAT", "Invalid data format", HttpStatus.BAD_REQUEST),
    FIELD_TOO_LONG("FIELD_TOO_LONG", "Field value exceeds maximum length", HttpStatus.BAD_REQUEST),
    INVALID_SORT_PARAMETER("INVALID_SORT_PARAMETER", "Invalid sort parameter", HttpStatus.BAD_REQUEST),
    
    // 400 Bad Request - Business Logic
    BUSINESS_LOGIC_ERROR("BUSINESS_LOGIC_ERROR", "Business logic error", HttpStatus.BAD_REQUEST),
    INVALID_OPERATION("INVALID_OPERATION", "Invalid operation", HttpStatus.BAD_REQUEST),
    CIRCULAR_DEPENDENCY("CIRCULAR_DEPENDENCY", "Circular dependency detected", HttpStatus.BAD_REQUEST),
    INVALID_STATE_TRANSITION("INVALID_STATE_TRANSITION", "Invalid state transition", HttpStatus.BAD_REQUEST),
    
    // 409 Conflict
    DUPLICATE_ENTRY("DUPLICATE_ENTRY", "Duplicate entry", HttpStatus.CONFLICT),
    EMAIL_ALREADY_EXISTS("EMAIL_ALREADY_EXISTS", "Email already exists", HttpStatus.CONFLICT),
    CATEGORY_NAME_ALREADY_EXISTS("CATEGORY_NAME_ALREADY_EXISTS", "Category name already exists", HttpStatus.CONFLICT),
    
    // 403 Forbidden
    FORBIDDEN("FORBIDDEN", "Access forbidden", HttpStatus.FORBIDDEN),
    INSUFFICIENT_PERMISSIONS("INSUFFICIENT_PERMISSIONS", "Insufficient permissions", HttpStatus.FORBIDDEN),
    
    // 400 Bad Request - Database Constraints
    FOREIGN_KEY_VIOLATION("FOREIGN_KEY_VIOLATION", "Foreign key violation", HttpStatus.BAD_REQUEST),
    NOT_NULL_VIOLATION("NOT_NULL_VIOLATION", "Not null violation", HttpStatus.BAD_REQUEST),
    CHECK_CONSTRAINT_VIOLATION("CHECK_CONSTRAINT_VIOLATION", "Check constraint violation", HttpStatus.BAD_REQUEST),
    
    // 500 Internal Server Error
    DATABASE_ERROR("DATABASE_ERROR", "Database error", HttpStatus.INTERNAL_SERVER_ERROR),
    INTERNAL_ERROR("INTERNAL_ERROR", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);
    
    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;
    
    ErrorCode(String code, String defaultMessage, HttpStatus httpStatus) {
        this.code = code;
        this.defaultMessage = defaultMessage;
        this.httpStatus = httpStatus;
    }
}
