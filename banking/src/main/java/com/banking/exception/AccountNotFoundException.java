package com.banking.exception;

/**
 * Thrown when a queried account does not exist.
 */
public class AccountNotFoundException extends BankingException {
    public AccountNotFoundException(String identifier) {
        super("Account not found: " + identifier);
    }
}
