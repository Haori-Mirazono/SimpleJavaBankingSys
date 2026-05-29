package com.banking.exception;

/**
 * OOP — Custom exception hierarchy for the banking system.
 * Using specific exceptions makes controller error-handling expressive and clean.
 */
public class BankingException extends RuntimeException {
    public BankingException(String message) { super(message); }
}
