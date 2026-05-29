package com.banking.model;

import java.time.LocalDateTime;

public class AuditTrail {

    public enum Action { INSERT, UPDATE, DELETE }

    private Long id;
    private String tableName;
    private Long recordId;
    private Action action;
    private String oldValue;
    private String newValue;
    private Long performedBy;
    private String performedByRole;
    private LocalDateTime createdAt;

    public AuditTrail() {}

    public AuditTrail(String tableName, Long recordId, Action action,
                      String oldValue, String newValue,
                      Long performedBy, String performedByRole) {
        this.tableName      = tableName;
        this.recordId       = recordId;
        this.action         = action;
        this.oldValue       = oldValue;
        this.newValue       = newValue;
        this.performedBy    = performedBy;
        this.performedByRole = performedByRole;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

    public Action getAction() { return action; }
    public void setAction(Action action) { this.action = action; }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    public Long getPerformedBy() { return performedBy; }
    public void setPerformedBy(Long performedBy) { this.performedBy = performedBy; }

    public String getPerformedByRole() { return performedByRole; }
    public void setPerformedByRole(String performedByRole) { this.performedByRole = performedByRole; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
