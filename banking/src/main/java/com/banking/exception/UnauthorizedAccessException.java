package com.banking.exception;

/**
 * Thrown when a client tries to act on an account they do not own.
 */
public class UnauthorizedAccessException extends BankingException {
    public UnauthorizedAccessException() {
        super("Access denied: you do not own this account.");
    }
}
