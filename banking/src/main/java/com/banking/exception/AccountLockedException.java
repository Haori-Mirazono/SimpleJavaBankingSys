package com.banking.exception;

/**
 * Thrown when a login is attempted on a locked account.
 */
public class AccountLockedException extends BankingException {
    public AccountLockedException() {
        super("Account is locked due to too many failed login attempts. Please contact support.");
    }
}
