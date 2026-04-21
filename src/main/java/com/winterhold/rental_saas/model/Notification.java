package com.winterhold.rental_saas.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;
import java.util.UUID;

/**
 * Thông báo in-app gửi đến người dùng hoặc toàn bộ tenant.
 * <p>
 * Quy ước:
 * <ul>
 *   <li>{@code user} = NULL → broadcast cho toàn bộ user trong tenant.</li>
 *   <li>{@code entityType} + {@code entityId} → dùng để tạo deep-link điều hướng.</li>
 * </ul>
 */
@Entity
@Table(
        name = "notifications",
        indexes = {
                @Index(name = "idx_notifications_user_read",    columnList = "user_id, is_read"),
                @Index(name = "idx_notifications_tenant_date",  columnList = "tenant_id, created_at DESC")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    // ----------------------------------------------------------------
    // Multi-tenancy
    // ----------------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    // ----------------------------------------------------------------
    // Người nhận
    // ----------------------------------------------------------------

    /**
     * Người nhận thông báo.
     * NULL = broadcast toàn bộ user trong tenant.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // ----------------------------------------------------------------
    // Nội dung
    // ----------------------------------------------------------------

    /**
     * Loại thông báo — nên dùng constant hoặc enum ở tầng service.
     * Ví dụ: "INVOICE_OVERDUE", "CONTRACT_EXPIRING", "NEW_PAYMENT"
     */
    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "title", nullable = false, length = 300)
    private String title;

    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    private String body;

    // ----------------------------------------------------------------
    // Deep-link — entity liên quan
    // ----------------------------------------------------------------

    /**
     * Loại entity liên quan để tạo link điều hướng.
     * Ví dụ: "Invoice", "Contract"
     */
    @Column(name = "entity_type", length = 50)
    private String entityType;

    /** ID bản ghi liên quan để tạo link điều hướng. */
    @Column(name = "entity_id")
    private UUID entityId;

    // ----------------------------------------------------------------
    // Trạng thái đọc
    // ----------------------------------------------------------------

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = false;

    /** NULL nếu chưa đọc — set khi user mark as read. */
    @Column(name = "read_at")
    private Instant readAt;

    // ----------------------------------------------------------------
    // Timestamps
    // ----------------------------------------------------------------

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    private void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
        if (isRead == null) isRead = false;
    }

    // ----------------------------------------------------------------
    // Business method
    // ----------------------------------------------------------------

    /** Đánh dấu đã đọc. */
    public void markAsRead() {
        this.isRead = true;
    }
}
