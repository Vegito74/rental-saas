package com.winterhold.rental_saas.model;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import com.winterhold.rental_saas.enums.AuditLogsAction;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Log toàn bộ hành động trong hệ thống.
 * <p>
 * Quy tắc bất biến:
 * <ul>
 *   <li>Không bao giờ UPDATE hoặc DELETE bản ghi này.</li>
 *   <li>Application user chỉ có quyền INSERT.</li>
 *   <li>{@code tenantId} = NULL nếu là hành động của system admin.</li>
 * </ul>
 */
@Entity
@Table(
        name = "audit_logs",
        indexes = {
                @Index(name = "idx_audit_tenant_date",  columnList = "tenant_id, created_at DESC"),
                @Index(name = "idx_audit_entity",        columnList = "entity_type, entity_id"),
                @Index(name = "idx_audit_user_date",     columnList = "user_id, created_at DESC")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    // ----------------------------------------------------------------
    // Multi-tenancy — nullable (system admin action)
    // ----------------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    // ----------------------------------------------------------------
    // Ai thực hiện
    // ----------------------------------------------------------------

    /** NULL nếu là hành động tự động của hệ thống. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // ----------------------------------------------------------------
    // Hành động
    // ----------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 50)
    private AuditLogsAction action;

    // ----------------------------------------------------------------
    // Đối tượng bị tác động
    // ----------------------------------------------------------------

    /** Tên entity bị tác động, ví dụ: "Invoice", "Contract". */
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    /** ID bản ghi bị tác động — NULL nếu không liên quan đến entity cụ thể. */
    @Column(name = "entity_id")
    private UUID entityId;

    // ----------------------------------------------------------------
    // Snapshot dữ liệu (JSONB)
    // ----------------------------------------------------------------

    /**
     * Snapshot trạng thái trước khi thay đổi.
     * NULL với action CREATE hoặc LOGIN/LOGOUT.
     */
    @Type(JsonBinaryType.class)
    @Column(name = "old_values", columnDefinition = "jsonb")
    private Map<String, Object> oldValues;

    /**
     * Snapshot trạng thái sau khi thay đổi.
     * NULL với action DELETE.
     */
    @Type(JsonBinaryType.class)
    @Column(name = "new_values", columnDefinition = "jsonb")
    private Map<String, Object> newValues;

    // ----------------------------------------------------------------
    // Thông tin kỹ thuật
    // ----------------------------------------------------------------

    /** IPv4 hoặc IPv6 — tối đa 45 ký tự. */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    // ----------------------------------------------------------------
    // Timestamps — chỉ có created_at, không có updated_at
    // ----------------------------------------------------------------

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    private void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }
}
