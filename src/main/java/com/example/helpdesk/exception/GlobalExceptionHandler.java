package com.example.helpdesk.exception;

import com.example.helpdesk.exception.customexceptions.BusinessLogicException;
import com.example.helpdesk.exception.customexceptions.ConflictException;
import com.example.helpdesk.exception.customexceptions.EntityNotFoundException;
import com.example.helpdesk.exception.customexceptions.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // доменные исключения

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex) {
        log.debug("Entity not found: {}", ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ErrorResponse.from(ex));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex) {
        log.debug("Validation error: {}", ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ErrorResponse.from(ex));
    }

    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ErrorResponse> handleBusinessLogicException(BusinessLogicException ex) {
        log.debug("Business logic error: {}", ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ErrorResponse.from(ex));
    }
    
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflictException(ConflictException ex) {
        log.debug("Conflict error: {}", ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ErrorResponse.from(ex));
    }

    // валидация запросов Spring
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.debug("Validation error: {}", ex.getMessage());
        
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });
        
        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.VALIDATION_ERROR.getCode())
                .message("Validation failed")
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(LocalDateTime.now())
                .fieldErrors(fieldErrors)
                .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        log.debug("HTTP message not readable: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(ErrorCode.INVALID_FORMAT, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        log.debug("Method argument type mismatch: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(ErrorCode.INVALID_INPUT, ex.getMessage()));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        log.debug("Missing request parameter: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(ErrorCode.MISSING_REQUIRED_FIELD, ex.getMessage()));
    }

    // ошибки сортировки
    
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handlePropertyReferenceException(PropertyReferenceException ex) {
        log.debug("Property reference error: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(ErrorCode.INVALID_SORT_PARAMETER, ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.debug("Illegal argument: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(ErrorCode.INVALID_INPUT, ex.getMessage()));
    }

    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedOperationException(UnsupportedOperationException ex) {
        log.debug("Unsupported operation: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(ErrorCode.INVALID_INPUT, ex.getMessage()));
    }

    // ошибки бд
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.debug("Data integrity violation: {}", ex.getMessage());
        
        Throwable cause = ex.getCause();
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErrorCode errorCode = ErrorCode.VALIDATION_ERROR;
        String message = ex.getMessage();
        
        if (cause instanceof ConstraintViolationException) {
            ConstraintViolationException cve = (ConstraintViolationException) cause;
            SQLException sqlException = cve.getSQLException();
            String sqlState = sqlException.getSQLState();
            
            // P0001 - RAISE EXCEPTION из PL/pgSQL (триггеры) -> 400 Bad Request
            if ("P0001".equals(sqlState)) {
                errorCode = ErrorCode.BUSINESS_LOGIC_ERROR;
                String sqlMessage = sqlException.getMessage();
                if (sqlMessage != null && sqlMessage.contains("ERROR:")) {
                    int start = sqlMessage.indexOf("ERROR:") + 7;
                    int end = sqlMessage.indexOf("\n", start);
                    if (end == -1) end = sqlMessage.length();
                    message = sqlMessage.substring(start, end).trim();
                } else {
                    message = sqlMessage != null ? sqlMessage : message;
                }
            }
            // 23505 - unique violation -> 409 Conflict
            else if ("23505".equals(sqlState)) {
                status = HttpStatus.CONFLICT;
                errorCode = ErrorCode.DUPLICATE_ENTRY;
            }
            // 23503 - foreign key violation -> 400 Bad Request
            else if ("23503".equals(sqlState)) {
                errorCode = ErrorCode.FOREIGN_KEY_VIOLATION;
            }
            // 23502 - not null violation -> 400 Bad Request
            else if ("23502".equals(sqlState)) {
                errorCode = ErrorCode.NOT_NULL_VIOLATION;
            }
            // 23514 - check constraint violation -> 400 Bad Request
            else if ("23514".equals(sqlState)) {
                String sqlMessage = sqlException.getMessage();
                if (sqlMessage != null && sqlMessage.contains("внутренние комментарии")) {
                    errorCode = ErrorCode.INSUFFICIENT_PERMISSIONS;
                    message = "Only agents and administrators can create internal comments";
                } else {
                    errorCode = ErrorCode.CHECK_CONSTRAINT_VIOLATION;
                    if (sqlMessage != null && sqlMessage.contains("ERROR:")) {
                        int start = sqlMessage.indexOf("ERROR:") + 7;
                        int end = sqlMessage.indexOf("\n", start);
                        if (end == -1) end = sqlMessage.length();
                        message = sqlMessage.substring(start, end).trim();
                    } else {
                        message = sqlMessage != null ? sqlMessage : message;
                    }
                }
            }
            // 22001 - string data right truncated -> 400 Bad Request
            else if ("22001".equals(sqlState)) {
                errorCode = ErrorCode.FIELD_TOO_LONG;
            }
        }
        
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(errorCode, message));
    }

    @ExceptionHandler(SQLException.class)
    public ResponseEntity<ErrorResponse> handleSQLException(SQLException ex) {
        log.debug("SQL error: {}", ex.getMessage());
        
        // P0001 - RAISE EXCEPTION из PL/pgSQL -> 400 Bad Request
        if ("P0001".equals(ex.getSQLState())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.of(ErrorCode.DATABASE_ERROR, ex.getMessage()));
        }
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(ErrorCode.DATABASE_ERROR, ex.getMessage()));
    }

    // общий обработчик
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error: ", ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(ErrorCode.INTERNAL_ERROR, ex.getMessage()));
    }
}
