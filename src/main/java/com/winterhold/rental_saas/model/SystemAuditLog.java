package com.winterhold.rental_saas.model;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import com.winterhold.rental_saas.enums.system.SystemAuditAction;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Log toàn bộ hành động của System Admin trên platform.
 * <p>
 * Tách biệt hoàn toàn với {@code AuditLog} của tenant vì:
 * <ul>
 *   <li>Tenant không được phép đọc bảng này.</li>
 *   <li>Cần kiểm soát độc lập cho compliance (GDPR / ISO 27001).</li>
 *   <li>Tránh bảng audit_logs của tenant bị scan khi admin query.</li>
 * </ul>
 * <p>
 * Quy tắc bất biến: không bao giờ UPDATE hoặc DELETE bản ghi này.
 */
@Entity
@Table(
        name = "system_audit_logs",
        indexes = {
                @Index(name = "idx_sys_audit_actor_date",  columnList = "system_user_id, created_at DESC"),
                @Index(name = "idx_sys_audit_tenant_date", columnList = "target_tenant_id, created_at DESC"),
                @Index(name = "idx_sys_audit_entity",      columnList = "entity_type, entity_id"),
                @Index(name = "idx_sys_audit_action",      columnList = "action, created_at DESC")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemAuditLog {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    // ----------------------------------------------------------------
    // Ai thực hiện
    // ----------------------------------------------------------------

    /**
     * System admin thực hiện hành động.
     * NULL nếu là hành động tự động của hệ thống (scheduler, webhook...).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "system_user_id")
    private SystemUser systemUser;

    // ----------------------------------------------------------------
    // Tác động lên tenant nào (nếu có)
    // ----------------------------------------------------------------

    /**
     * Tenant bị tác động — NULL nếu hành động không liên quan đến tenant cụ thể.
     * Ví dụ: tạo plan mới thì targetTenant = NULL,
     * còn suspend tenant X thì targetTenant = X.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_tenant_id")
    private Tenant targetTenant;

    // ----------------------------------------------------------------
    // Hành động
    // ----------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 50)
    private SystemAuditAction action;

    // ----------------------------------------------------------------
    // Đối tượng bị tác động
    // ----------------------------------------------------------------

    /**
     * Tên entity bị tác động.
     * Ví dụ: "Tenant", "Plan", "Subscription", "SystemUser"
     */
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    /** ID bản ghi bị tác động. */
    @Column(name = "entity_id")
    private UUID entityId;

    // ----------------------------------------------------------------
    // Snapshot dữ liệu (JSONB)
    // ----------------------------------------------------------------

    /** Snapshot trước khi thay đổi — NULL với action CREATE. */
    @Type(JsonBinaryType.class)
    @Column(name = "old_values", columnDefinition = "jsonb")
    private Map<String, Object> oldValues;

    /** Snapshot sau khi thay đổi — NULL với action DELETE. */
    @Type(JsonBinaryType.class)
    @Column(name = "new_values", columnDefinition = "jsonb")
    private Map<String, Object> newValues;

    // ----------------------------------------------------------------
    // Metadata kỹ thuật
    // ----------------------------------------------------------------

    /** IPv4 hoặc IPv6 — tối đa 45 ký tự. */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    /**
     * Lý do thực hiện hành động — bắt buộc với các action nhạy cảm
     * như SUSPEND_TENANT, DELETE_TENANT, IMPERSONATE.
     */
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    // ----------------------------------------------------------------
    // Timestamps — chỉ có created_at
    // ----------------------------------------------------------------

    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMPTZ DEFAULT NOW()")
    private Instant createdAt;

    @PrePersist
    private void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }
}
