package com.banking.model;

import java.math.BigDecimal;

/**
 * OOP — Extends BaseModel (inherits id, createdAt, updatedAt).
 * Represents a bank account belonging to a Client.
 */
public class Account extends BaseModel {

    private Long clientId;
    private String number;
    private String name;
    private BigDecimal balance;

    public Account() {}

    @Override
    public String toAuditJson() {
        return String.format("{\"number\":\"%s\",\"name\":\"%s\",\"balance\":%s}",
                number, name, balance);
    }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
