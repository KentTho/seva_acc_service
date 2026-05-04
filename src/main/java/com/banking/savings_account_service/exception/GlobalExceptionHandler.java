package com.banking.savings_account_service.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Global Exception Handler for REST API.
 * Handles all custom exceptions and Spring validation exceptions.
 * Ensures consistent error response format across API.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle AccountNotFoundException - 404 Not Found
     */
    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAccountNotFound(AccountNotFoundException ex) {
        return buildErrorResponse(
            HttpStatus.NOT_FOUND,
            "Account Not Found",
            ex.getMessage()
        );
    }

    /**
     * Handle UserNotFoundException - 404 Not Found
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex) {
        return buildErrorResponse(
            HttpStatus.NOT_FOUND,
            "User Not Found",
            ex.getMessage()
        );
    }

    /**
     * Handle DuplicateAccountException - 409 Conflict
     */
    @ExceptionHandler(DuplicateAccountException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateAccount(DuplicateAccountException ex) {
        return buildErrorResponse(
            HttpStatus.CONFLICT,
            "Duplicate Account",
            ex.getMessage()
        );
    }

    /**
     * Handle DuplicateUserException - 409 Conflict
     */
    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateUser(DuplicateUserException ex) {
        return buildErrorResponse(
            HttpStatus.CONFLICT,
            "Duplicate User",
            ex.getMessage()
        );
    }

    /**
     * Handle Data Integrity Violations - 409 Conflict
     * Triggered when database unique constraints are violated.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        return buildErrorResponse(
            HttpStatus.CONFLICT,
            "Data Integrity Violation",
            "An account with this information already exists. Please check account number, email, or other unique fields."
        );
    }

    /**
     * Handle InsufficientBalanceException - 400 Bad Request
     */
    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientBalance(InsufficientBalanceException ex) {
        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Bad Request",
            ex.getMessage()
        );
    }

    /**
     * Handle Bean Validation errors - 400 Bad Request
     * Triggered when @Valid validation fails on DTO fields.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, Object> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage())
        );

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation Failed");
        body.put("message", "Input validation failed");
        body.put("errors", errors);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle all other unexpected exceptions - 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        return buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal Server Error",
            "An unexpected error occurred. Please contact support."
        );
    }

    /**
     * Helper method to build consistent error response format
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(
        HttpStatus status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);

        return new ResponseEntity<>(body, status);
    }
}
