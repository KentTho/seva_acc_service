package com.banking.savings_account_service.exception;

/**
 * Exception thrown when attempting to create a duplicate account.
 * Typically raised due to unique constraint violations (e.g., duplicate accountNumber, email).
 */
public class DuplicateAccountException extends RuntimeException {
    public DuplicateAccountException(String message) {
        super(message);
    }

    public DuplicateAccountException(String message, Throwable cause) {
        super(message, cause);
    }
}
