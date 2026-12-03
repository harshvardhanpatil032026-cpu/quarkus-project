package com.my.proj.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row per role assignment or removal: who changed whose role, and when. */
@Entity
@Table(name = "user_role_audit")
public class UserRoleAudit {

    public enum Action {
        ASSIGNED, REMOVED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "role_code", nullable = false)
    private String roleCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Action action;

    @Column(name = "performed_by", nullable = false)
    private Long performedBy;

    @Column(name = "performed_at", nullable = false)
    private Instant performedAt;

    public static UserRoleAudit of(Long userId, String roleCode, Action action, Long performedBy) {
        UserRoleAudit audit = new UserRoleAudit();
        audit.userId = userId;
        audit.roleCode = roleCode;
        audit.action = action;
        audit.performedBy = performedBy;
        audit.performedAt = Instant.now();
        return audit;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public Action getAction() {
        return action;
    }

    public Long getPerformedBy() {
        return performedBy;
    }

    public Instant getPerformedAt() {
        return performedAt;
    }
}
