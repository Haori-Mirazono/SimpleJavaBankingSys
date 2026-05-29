package com.banking.exception;

import java.math.BigDecimal;

/**
 * Thrown when a withdraw or transfer exceeds the available balance.
 */
public class InsufficientFundsException extends BankingException {

    private final BigDecimal available;
    private final BigDecimal requested;

    public InsufficientFundsException(BigDecimal available, BigDecimal requested) {
        super(String.format("Insufficient funds. Available: %.2f, Requested: %.2f",
                available, requested));
        this.available = available;
        this.requested = requested;
    }

    public BigDecimal getAvailable() { return available; }
    public BigDecimal getRequested() { return requested; }
}
