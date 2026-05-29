package com.banking.model;

import java.time.LocalDateTime;

/**
 * OOP — Abstract base for all models.
 * Provides common id + timestamps via inheritance.
 */
public abstract class BaseModel {

    protected Long id;
    protected LocalDateTime createdAt;
    protected LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    /** Subclasses describe themselves as a JSON-like string for audit snapshots. */
    public abstract String toAuditJson();
}
