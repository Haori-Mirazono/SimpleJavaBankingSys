package com.banking.model;

/**
 * OOP — Extends BaseModel (inherits id, createdAt, updatedAt).
 * Represents the authentication record for a client.
 */
public class User extends BaseModel {

    private String username;
    private String password;
    private int failedAttempts;
    private boolean isLocked;

    public User() {}

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.failedAttempts = 0;
        this.isLocked = false;
    }

    @Override
    public String toAuditJson() {
        return String.format("{\"username\":\"%s\",\"is_locked\":%b,\"failed_attempts\":%d}",
                username, isLocked, failedAttempts);
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }
}
