package com.banking.model;

import java.math.BigDecimal;

/**
 * OOP — Extends BaseModel (inherits id, createdAt, updatedAt).
 * Represents a banking transaction (Deposit, Withdraw, Transfer).
 */
public class Transaction extends BaseModel {

    public enum Type { DEPOSIT, WITHDRAW, TRANSFER }

    private Long clientId;
    private String transactionNumber;
    private Type type;
    private BigDecimal amount;
    private String sentFrom;
    private String sentTo;

    public Transaction() {}

    @Override
    public String toAuditJson() {
        return String.format(
            "{\"txn\":\"%s\",\"type\":\"%s\",\"amount\":%s,\"from\":\"%s\",\"to\":\"%s\"}",
            transactionNumber, type, amount, sentFrom, sentTo);
    }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public String getTransactionNumber() { return transactionNumber; }
    public void setTransactionNumber(String transactionNumber) { this.transactionNumber = transactionNumber; }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getSentFrom() { return sentFrom; }
    public void setSentFrom(String sentFrom) { this.sentFrom = sentFrom; }

    public String getSentTo() { return sentTo; }
    public void setSentTo(String sentTo) { this.sentTo = sentTo; }
}
