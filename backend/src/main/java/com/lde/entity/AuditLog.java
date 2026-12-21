package com.lde.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "AuditLogs", schema = "dbo")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AuditLogId")
    private Long auditLogId;

    @Column(name = "EntityName", nullable = false)
    private String entityName;

    @Column(name = "EntityId", nullable = false)
    private Long entityId;

    @Column(name = "Action", nullable = false)
    private String action;

    @Column(name = "OldValues")
    private String oldValues;

    @Column(name = "NewValues")
    private String newValues;

    @Column(name = "ChangedBy", nullable = false)
    private String changedBy;

    @Column(name = "CreatedAt", nullable = false)
    private LocalDateTime createdAt;

    public AuditLog() {}

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getAuditLogId() { return auditLogId; }
    public String getEntityName() { return entityName; }
    public void setEntityName(String entityName) { this.entityName = entityName; }
    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getOldValues() { return oldValues; }
    public void setOldValues(String oldValues) { this.oldValues = oldValues; }
    public String getNewValues() { return newValues; }
    public void setNewValues(String newValues) { this.newValues = newValues; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}